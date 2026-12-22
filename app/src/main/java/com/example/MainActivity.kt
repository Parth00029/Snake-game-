package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.DailyRewardsScreen
import com.example.ui.screens.FoodCollectionScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.ModeSelectScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SnakeCollectionScreen
import com.example.ui.screens.ThemeStoreScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
        )
        setContent {
            EndlessSnakeApp(viewModel = viewModel)
        }
    }
}

@Composable
private fun EndlessSnakeApp(viewModel: MainViewModel) {
    val state by viewModel.persistentState.collectAsStateWithLifecycle()
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val previewTheme by viewModel.previewThemeId.collectAsStateWithLifecycle()
    val gameSnapshot by viewModel.gameSnapshot.collectAsStateWithLifecycle()
    val activeTheme = viewModel.activeThemeSpec(state, previewTheme)
    val snackbarHostState = remember { SnackbarHostState() }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onAppForegroundChanged(true)
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> viewModel.onAppForegroundChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.toast.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    MyApplicationTheme(gameTheme = activeTheme) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = activeTheme.bgBottom,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = screen,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
                    label = "screen_transition",
                ) { target ->
                    when (target) {
                        Screen.Menu -> MainMenuScreen(
                            state = state,
                            onPlay = { viewModel.startNewGame() },
                            onNavigate = viewModel::navigateTo,
                            onToggleMute = viewModel::toggleMute,
                        )
                        Screen.Game -> GameScreen(
                            persistentState = state,
                            snapshot = gameSnapshot,
                            onDirection = viewModel::onDirectionInput,
                            onTogglePause = viewModel::togglePause,
                            onRestart = { viewModel.startNewGame() },
                            onExitToMenu = viewModel::navigateBack,
                        )
                        Screen.ModeSelect -> ModeSelectScreen(
                            state = state,
                            onBack = viewModel::navigateBack,
                            onSelectMode = viewModel::selectMode,
                            onSelectOrBuyShape = viewModel::selectOrBuyShape,
                            onPlayMode = { mode, shape -> viewModel.startNewGame(mode, shape) },
                        )
                        Screen.Snakes -> SnakeCollectionScreen(
                            state = state,
                            onBack = viewModel::navigateBack,
                            onSelectOrBuy = viewModel::selectOrBuySnake,
                        )
                        Screen.Foods -> FoodCollectionScreen(
                            state = state,
                            onBack = viewModel::navigateBack,
                            onSelectOrBuy = viewModel::selectOrBuyFood,
                        )
                        Screen.Themes -> ThemeStoreScreen(
                            state = state,
                            previewThemeId = previewTheme,
                            onBack = viewModel::navigateBack,
                            onPreviewTheme = viewModel::previewTheme,
                            onSelectOrBuyTheme = viewModel::selectOrBuyTheme,
                        )
                        Screen.DailyRewards -> DailyRewardsScreen(
                            state = state,
                            onBack = viewModel::navigateBack,
                            onClaim = viewModel::claimDailyReward,
                        )
                        Screen.Missions -> MissionsScreen(
                            state = state,
                            onBack = viewModel::navigateBack,
                            onClaimMission = viewModel::claimMission,
                        )
                        Screen.Settings -> SettingsScreen(
                            state = state,
                            onBack = viewModel::navigateBack,
                            onMusicVolume = viewModel::updateMusicVolume,
                            onSfxVolume = viewModel::updateSfxVolume,
                            onToggleMute = viewModel::toggleMute,
                            onToggleMoveSound = viewModel::toggleMoveSound,
                            onToggleHaptics = viewModel::toggleHaptics,
                            onSelectControls = viewModel::setControlScheme,
                            onSelectDifficulty = viewModel::setDifficulty,
                            onResetProgress = viewModel::resetProgress,
                        )
                    }
                }
            }
        }
    }
}
