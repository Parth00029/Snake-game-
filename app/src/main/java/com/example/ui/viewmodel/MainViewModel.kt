package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.catalog.FoodCatalog
import com.example.data.catalog.SnakeCatalog
import com.example.data.db.AppDatabase
import com.example.data.model.ArenaShape
import com.example.data.model.ControlScheme
import com.example.data.model.DifficultyPreset
import com.example.data.model.GameMode
import com.example.data.repository.GameRepository
import com.example.data.repository.PersistentGameState
import com.example.game.Direction
import com.example.game.GamePhase
import com.example.game.GameSnapshot
import com.example.game.SnakeEngine
import com.example.game.StepEvent
import com.example.ui.components.formatExact
import com.example.ui.theme.GameThemeSpec
import com.example.ui.theme.GameThemes
import com.example.ui.theme.ThemeId
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Menu : Screen
    data object Game : Screen
    data object ModeSelect : Screen
    data object Snakes : Screen
    data object Foods : Screen
    data object Themes : Screen
    data object DailyRewards : Screen
    data object Missions : Screen
    data object Settings : Screen
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    val repository = GameRepository(db.gameDao())
    val soundEngine = SoundEngine()
    private val engine = SnakeEngine()

    val persistentState: StateFlow<PersistentGameState> = repository.state
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = PersistentGameState(),
        )

    private val _screen = MutableStateFlow<Screen>(Screen.Menu)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _previewThemeId = MutableStateFlow<ThemeId?>(null)
    val previewThemeId: StateFlow<ThemeId?> = _previewThemeId.asStateFlow()

    private val _gameSnapshot = MutableStateFlow(GameSnapshot())
    val gameSnapshot: StateFlow<GameSnapshot> = _gameSnapshot.asStateFlow()

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    private var loopJob: Job? = null
    private var gameRecordedForCurrentRun = false

    init {
        viewModelScope.launch {
            repository.initialize()
        }
        viewModelScope.launch {
            persistentState.collect { st ->
                soundEngine.updatePreferences(
                    musicVol = st.musicVolume,
                    sfxVol = st.sfxVolume,
                    isMuted = st.isMuted,
                    moveSound = st.moveSoundEnabled,
                )
            }
        }
    }

    fun activeThemeSpec(state: PersistentGameState, preview: ThemeId?): GameThemeSpec {
        return GameThemes.byId(preview ?: state.selectedThemeId)
    }

    fun navigateTo(target: Screen) {
        soundEngine.playClick()
        if (target != Screen.Themes) _previewThemeId.value = null
        if (_screen.value == Screen.Game && target != Screen.Game) {
            pauseGame()
            stopLoop()
        }
        _screen.value = target
    }

    fun navigateBack() {
        soundEngine.playClick()
        _previewThemeId.value = null
        if (_screen.value == Screen.Game) {
            pauseGame()
            stopLoop()
        }
        _screen.value = Screen.Menu
    }

    fun startNewGame(
        modeOverride: GameMode? = null,
        shapeOverride: ArenaShape? = null,
    ) {
        soundEngine.playClick()
        _previewThemeId.value = null
        val st = persistentState.value
        val mode = modeOverride ?: st.selectedMode
        val shape = shapeOverride ?: st.selectedShape
        val food = FoodCatalog.byId(st.selectedFoodId)

        if (modeOverride != null || shapeOverride != null) {
            viewModelScope.launch {
                if (modeOverride != null) repository.selectMode(modeOverride)
                if (shapeOverride != null && shapeOverride in st.unlockedShapes) repository.selectShape(shapeOverride)
            }
        }

        gameRecordedForCurrentRun = false
        _gameSnapshot.value = engine.reset(
            mode = mode,
            shape = shape,
            difficulty = st.difficulty,
            foodCoinReward = food.coinReward,
            foodScoreBonus = food.scoreBonus,
            previousBest = st.highScore,
            autoStart = true,
        )
        _screen.value = Screen.Game
        startLoop()
    }

    fun onDirectionInput(direction: Direction) {
        val snap = _gameSnapshot.value
        if (snap.phase == GamePhase.PLAYING || snap.phase == GamePhase.READY) {
            engine.enqueueDirection(direction)
            soundEngine.playMove()
        }
    }

    fun togglePause() {
        soundEngine.playClick()
        val snap = _gameSnapshot.value
        if (snap.phase == GamePhase.PLAYING) {
            _gameSnapshot.value = engine.setPaused(true)
        } else if (snap.phase == GamePhase.PAUSED) {
            _gameSnapshot.value = engine.setPaused(false)
            startLoop()
        }
    }

    fun pauseGame() {
        if (_gameSnapshot.value.phase == GamePhase.PLAYING) {
            _gameSnapshot.value = engine.setPaused(true)
        }
    }

    fun onAppForegroundChanged(inForeground: Boolean) {
        soundEngine.onForegroundChanged(inForeground)
        if (!inForeground) {
            pauseGame()
        }
    }

    private fun startLoop() {
        stopLoop()
        loopJob = viewModelScope.launch {
            var lastNs = System.nanoTime()
            var stepAccMs = 0f
            var pulseSec = 0f
            while (isActive) {
                val nowNs = System.nanoTime()
                val dtSec = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNs = nowNs
                pulseSec += dtSec

                val current = _gameSnapshot.value
                engine.updateEffects(dtSec)

                if (current.phase == GamePhase.PLAYING) {
                    stepAccMs += dtSec * 1000f
                    val stepMs = engine.currentStepDurationMs().toFloat()
                    if (stepAccMs >= stepMs) {
                        stepAccMs -= stepMs
                        val food = FoodCatalog.byId(persistentState.value.selectedFoodId)
                        val (nextSnap, events) = engine.advanceStep(food.primary, Color(0xFFFFC933))
                        _gameSnapshot.value = nextSnap.copy(foodPulsePhase = pulseSec)
                        handleStepEvents(events, nextSnap)
                    } else {
                        val progress = (stepAccMs / stepMs).coerceIn(0f, 1f)
                        _gameSnapshot.value = engine.snapshot(progress, pulseSec)
                    }
                } else if (current.phase == GamePhase.GAME_OVER && current.particles.isNotEmpty()) {
                    _gameSnapshot.value = engine.snapshot(1f, pulseSec)
                }

                // ~60 FPS target frame pacing
                delay(16L)
            }
        }
    }

    private fun handleStepEvents(events: List<StepEvent>, snap: GameSnapshot) {
        for (ev in events) {
            when (ev) {
                StepEvent.ATE_FOOD -> {
                    soundEngine.playEat()
                    soundEngine.playCoin()
                }
                StepEvent.ATE_BONUS -> {
                    soundEngine.playLevelUp()
                    soundEngine.playCoin()
                }
                StepEvent.LEVEL_UP -> soundEngine.playLevelUp()
                StepEvent.CRASHED -> {
                    soundEngine.playGameOver()
                    if (!gameRecordedForCurrentRun) {
                        gameRecordedForCurrentRun = true
                        viewModelScope.launch {
                            repository.recordGameFinished(
                                score = snap.score,
                                coinsEarned = snap.coinsEarned,
                                foodCollected = snap.foodCollected,
                                survivalSeconds = (snap.elapsedMs / 1000L).toInt(),
                            )
                        }
                    }
                }
                StepEvent.MOVED -> Unit
            }
        }
    }

    private fun stopLoop() {
        loopJob?.cancel()
        loopJob = null
    }

    // ---- Store & Collection actions ----

    fun selectOrBuySnake(snakeId: Int) {
        val st = persistentState.value
        if (snakeId in st.unlockedSnakes) {
            soundEngine.playClick()
            viewModelScope.launch { repository.selectSnake(snakeId) }
        } else {
            val skin = SnakeCatalog.byId(snakeId)
            viewModelScope.launch {
                if (repository.buySnake(snakeId)) {
                    soundEngine.playPurchase()
                    _toast.tryEmit("Unlocked ${skin.name}!")
                } else {
                    _toast.tryEmit("Need ${formatExact(skin.price)} coins")
                }
            }
        }
    }

    fun selectOrBuyFood(foodId: Int) {
        val st = persistentState.value
        if (foodId in st.unlockedFoods) {
            soundEngine.playClick()
            viewModelScope.launch { repository.selectFood(foodId) }
        } else {
            val food = FoodCatalog.byId(foodId)
            viewModelScope.launch {
                if (repository.buyFood(foodId)) {
                    soundEngine.playPurchase()
                    _toast.tryEmit("Unlocked ${food.name}!")
                } else {
                    _toast.tryEmit("Need ${formatExact(food.price)} coins")
                }
            }
        }
    }

    fun previewTheme(themeId: ThemeId?) {
        soundEngine.playClick()
        _previewThemeId.value = themeId
    }

    fun selectOrBuyTheme(themeId: ThemeId) {
        val st = persistentState.value
        if (themeId in st.unlockedThemes) {
            soundEngine.playClick()
            _previewThemeId.value = null
            viewModelScope.launch { repository.selectTheme(themeId) }
        } else {
            val theme = GameThemes.byId(themeId)
            viewModelScope.launch {
                if (repository.buyTheme(themeId)) {
                    soundEngine.playUnlock()
                    _previewThemeId.value = null
                    _toast.tryEmit("${theme.title} theme unlocked!")
                } else {
                    _toast.tryEmit("Need ${formatExact(theme.price)} coins")
                }
            }
        }
    }

    fun selectMode(mode: GameMode) {
        soundEngine.playClick()
        viewModelScope.launch { repository.selectMode(mode) }
    }

    fun selectOrBuyShape(shape: ArenaShape) {
        val st = persistentState.value
        if (shape in st.unlockedShapes) {
            soundEngine.playClick()
            viewModelScope.launch { repository.selectShape(shape) }
        } else {
            viewModelScope.launch {
                if (repository.buyShape(shape)) {
                    soundEngine.playUnlock()
                    _toast.tryEmit("${shape.title} arena unlocked!")
                } else {
                    _toast.tryEmit("Need ${formatExact(shape.price)} coins")
                }
            }
        }
    }

    fun claimDailyReward() {
        viewModelScope.launch {
            val reward = repository.claimDailyReward()
            if (reward != null) {
                soundEngine.playPurchase()
                _toast.tryEmit("Claimed +${formatExact(reward)} daily coins!")
            } else {
                _toast.tryEmit("Already claimed today!")
            }
        }
    }

    fun claimMission(missionId: String) {
        viewModelScope.launch {
            val reward = repository.claimMission(missionId)
            if (reward != null) {
                soundEngine.playUnlock()
                _toast.tryEmit("Mission reward: +${formatExact(reward)} coins!")
            }
        }
    }

    fun updateMusicVolume(vol: Float) {
        viewModelScope.launch { repository.updateSettings(musicVolume = vol) }
    }

    fun updateSfxVolume(vol: Float) {
        viewModelScope.launch { repository.updateSettings(sfxVolume = vol) }
    }

    fun toggleMute() {
        val next = !persistentState.value.isMuted
        viewModelScope.launch { repository.updateSettings(isMuted = next) }
    }

    fun toggleMoveSound() {
        soundEngine.playClick()
        val next = !persistentState.value.moveSoundEnabled
        viewModelScope.launch { repository.updateSettings(moveSoundEnabled = next) }
    }

    fun toggleHaptics() {
        soundEngine.playClick()
        val next = !persistentState.value.hapticsEnabled
        viewModelScope.launch { repository.updateSettings(hapticsEnabled = next) }
    }

    fun setControlScheme(scheme: ControlScheme) {
        soundEngine.playClick()
        viewModelScope.launch { repository.updateSettings(controlScheme = scheme) }
    }

    fun setDifficulty(difficulty: DifficultyPreset) {
        soundEngine.playClick()
        viewModelScope.launch { repository.updateSettings(difficulty = difficulty) }
    }

    fun resetProgress() {
        soundEngine.playClick()
        viewModelScope.launch {
            repository.resetAllProgress()
            _previewThemeId.value = null
            _toast.tryEmit("Progress reset to fresh start")
        }
    }

    override fun onCleared() {
        stopLoop()
        soundEngine.release()
        super.onCleared()
    }
}
