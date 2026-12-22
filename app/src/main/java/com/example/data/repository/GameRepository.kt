package com.example.data.repository

import com.example.data.catalog.FoodCatalog
import com.example.data.catalog.SnakeCatalog
import com.example.data.db.GameDao
import com.example.data.db.PlayerProfileEntity
import com.example.data.model.ArenaShape
import com.example.data.model.ControlScheme
import com.example.data.model.DifficultyPreset
import com.example.data.model.GameCatalogDefaults
import com.example.data.model.GameMode
import com.example.data.model.MissionDef
import com.example.data.model.MissionMetric
import com.example.ui.theme.GameThemes
import com.example.ui.theme.ThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class MissionStatus(
    val def: MissionDef,
    val progress: Int,
    val claimed: Boolean,
) {
    val isComplete: Boolean get() = progress >= def.target
    val canClaim: Boolean get() = isComplete && !claimed
    val fraction: Float get() = (progress.toFloat() / def.target.coerceAtLeast(1)).coerceIn(0f, 1f)
}

data class PersistentGameState(
    val coins: Long = 200L,
    val lifetimeCoinsEarned: Long = 200L,
    val highScore: Int = 0,
    val gamesPlayed: Int = 0,
    val totalFoodCollected: Int = 0,
    val bestSurvivalSeconds: Int = 0,
    val selectedSnakeId: Int = 1,
    val selectedFoodId: Int = 1,
    val selectedThemeId: ThemeId = ThemeId.CLASSIC,
    val selectedMode: GameMode = GameMode.NO_WALL,
    val selectedShape: ArenaShape = ArenaShape.SQUARE,
    val controlScheme: ControlScheme = ControlScheme.BOTH,
    val difficulty: DifficultyPreset = DifficultyPreset.CLASSIC,
    val musicVolume: Float = 0.35f,
    val sfxVolume: Float = 0.8f,
    val isMuted: Boolean = false,
    val moveSoundEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val unlockedSnakes: Set<Int> = setOf(1),
    val unlockedFoods: Set<Int> = setOf(1),
    val unlockedThemes: Set<ThemeId> = setOf(ThemeId.CLASSIC),
    val unlockedShapes: Set<ArenaShape> = setOf(ArenaShape.SQUARE),
    val dailyStreakDay: Int = 0,
    val canClaimDaily: Boolean = true,
    val nextDailyDay: Int = 1,
    val missions: List<MissionStatus> = emptyList(),
)

class GameRepository(
    private val dao: GameDao,
    private val epochDayProvider: () -> Long = { System.currentTimeMillis() / 86_400_000L },
) {
    val state: Flow<PersistentGameState> = combine(
        dao.observeProfile(),
        dao.observeUnlockedSnakes(),
        dao.observeUnlockedFoods(),
        dao.observeUnlockedThemes(),
        dao.observeUnlockedShapes(),
        dao.observeClaimedMissions(),
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        val profile = (args[0] as PlayerProfileEntity?) ?: PlayerProfileEntity()
        @Suppress("UNCHECKED_CAST")
        val snakes = ((args[1] as List<Int>).toSet()).ifEmpty { setOf(1) }
        @Suppress("UNCHECKED_CAST")
        val foods = ((args[2] as List<Int>).toSet()).ifEmpty { setOf(1) }
        @Suppress("UNCHECKED_CAST")
        val themeKeys = ((args[3] as List<String>).map { ThemeId.fromKey(it) }.toSet()).ifEmpty { setOf(ThemeId.CLASSIC) }
        @Suppress("UNCHECKED_CAST")
        val shapeKeys = ((args[4] as List<String>).map { ArenaShape.fromKey(it) }.toSet()).ifEmpty { setOf(ArenaShape.SQUARE) }
        @Suppress("UNCHECKED_CAST")
        val claimedMap = (args[5] as List<com.example.data.db.ClaimedMissionEntity>).associateBy { it.missionId }

        val today = epochDayProvider()
        val canClaimDaily = profile.lastDailyClaimEpochDay != today
        val nextDay = when {
            !canClaimDaily -> profile.dailyStreakDay.coerceIn(1, 7)
            profile.lastDailyClaimEpochDay == today - 1L -> (profile.dailyStreakDay % 7) + 1
            else -> 1
        }

        val isSameDailyWindow = profile.dailyResetEpochDay == today
        val missions = GameCatalogDefaults.missions.map { def ->
            val progress = when (def.metric) {
                MissionMetric.FOOD_COLLECTED -> if (def.isDaily) (if (isSameDailyWindow) profile.dailyFoodCollected else 0) else profile.totalFoodCollected
                MissionMetric.COINS_EARNED -> if (def.isDaily) (if (isSameDailyWindow) profile.dailyCoinsEarned else 0) else profile.lifetimeCoinsEarned.toInt()
                MissionMetric.BEST_SCORE -> if (def.isDaily) (if (isSameDailyWindow) profile.dailyBestScore else 0) else profile.highScore
                MissionMetric.GAMES_PLAYED -> if (def.isDaily) (if (isSameDailyWindow) profile.dailyGamesPlayed else 0) else profile.gamesPlayed
                MissionMetric.SURVIVE_SECONDS -> if (def.isDaily) (if (isSameDailyWindow) profile.dailyBestSurvivalSeconds else 0) else profile.bestSurvivalSeconds
                MissionMetric.SNAKES_OWNED -> snakes.size
            }
            val claimEntry = claimedMap[def.id]
            val claimed = if (def.isDaily) {
                claimEntry != null && claimEntry.claimedEpochDay == today
            } else {
                claimEntry != null
            }
            MissionStatus(def = def, progress = progress, claimed = claimed)
        }

        PersistentGameState(
            coins = profile.coins.coerceAtLeast(0L),
            lifetimeCoinsEarned = profile.lifetimeCoinsEarned.coerceAtLeast(0L),
            highScore = profile.highScore,
            gamesPlayed = profile.gamesPlayed,
            totalFoodCollected = profile.totalFoodCollected,
            bestSurvivalSeconds = profile.bestSurvivalSeconds,
            selectedSnakeId = profile.selectedSnakeId,
            selectedFoodId = profile.selectedFoodId,
            selectedThemeId = ThemeId.fromKey(profile.selectedThemeKey),
            selectedMode = GameMode.fromKey(profile.selectedModeKey),
            selectedShape = ArenaShape.fromKey(profile.selectedShapeKey),
            controlScheme = ControlScheme.fromKey(profile.controlSchemeKey),
            difficulty = DifficultyPreset.fromKey(profile.difficultyKey),
            musicVolume = profile.musicVolume,
            sfxVolume = profile.sfxVolume,
            isMuted = profile.isMuted,
            moveSoundEnabled = profile.moveSoundEnabled,
            hapticsEnabled = profile.hapticsEnabled,
            unlockedSnakes = snakes,
            unlockedFoods = foods,
            unlockedThemes = themeKeys,
            unlockedShapes = shapeKeys,
            dailyStreakDay = profile.dailyStreakDay,
            canClaimDaily = canClaimDaily,
            nextDailyDay = nextDay,
            missions = missions,
        )
    }

    suspend fun initialize() {
        dao.seedDefaultsIfNeeded()
        refreshDailyWindowIfNeeded()
    }

    private suspend fun refreshDailyWindowIfNeeded() {
        val profile = dao.getProfileOnce() ?: return
        val today = epochDayProvider()
        if (profile.dailyResetEpochDay != today) {
            dao.updateProfile(
                profile.copy(
                    dailyResetEpochDay = today,
                    dailyFoodCollected = 0,
                    dailyCoinsEarned = 0,
                    dailyGamesPlayed = 0,
                    dailyBestScore = 0,
                    dailyBestSurvivalSeconds = 0,
                )
            )
            val dailyIds = GameCatalogDefaults.missions.filter { it.isDaily }.map { it.id }
            dao.deleteClaimedMissions(dailyIds)
        }
    }

    suspend fun recordGameFinished(
        score: Int,
        coinsEarned: Int,
        foodCollected: Int,
        survivalSeconds: Int,
    ) {
        refreshDailyWindowIfNeeded()
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        val today = epochDayProvider()
        val highScoreBonus = if (score > profile.highScore && score >= 30) 25L else 0L
        val totalAdded = coinsEarned.toLong().coerceAtLeast(0L) + highScoreBonus
        dao.updateProfile(
            profile.copy(
                coins = profile.coins + totalAdded,
                lifetimeCoinsEarned = profile.lifetimeCoinsEarned + totalAdded,
                highScore = maxOf(profile.highScore, score),
                gamesPlayed = profile.gamesPlayed + 1,
                totalFoodCollected = profile.totalFoodCollected + foodCollected,
                bestSurvivalSeconds = maxOf(profile.bestSurvivalSeconds, survivalSeconds),
                dailyResetEpochDay = today,
                dailyFoodCollected = profile.dailyFoodCollected + foodCollected,
                dailyCoinsEarned = profile.dailyCoinsEarned + totalAdded.toInt(),
                dailyGamesPlayed = profile.dailyGamesPlayed + 1,
                dailyBestScore = maxOf(profile.dailyBestScore, score),
                dailyBestSurvivalSeconds = maxOf(profile.dailyBestSurvivalSeconds, survivalSeconds),
            )
        )
    }

    suspend fun buySnake(snakeId: Int): Boolean {
        val snake = SnakeCatalog.byId(snakeId)
        return dao.purchaseSnakeAtomic(snake.id, snake.price)
    }

    suspend fun selectSnake(snakeId: Int) {
        if (dao.isSnakeUnlocked(snakeId) == 0) return
        val profile = dao.getProfileOnce() ?: return
        dao.updateProfile(profile.copy(selectedSnakeId = snakeId))
    }

    suspend fun buyFood(foodId: Int): Boolean {
        val food = FoodCatalog.byId(foodId)
        return dao.purchaseFoodAtomic(food.id, food.price)
    }

    suspend fun selectFood(foodId: Int) {
        if (dao.isFoodUnlocked(foodId) == 0) return
        val profile = dao.getProfileOnce() ?: return
        dao.updateProfile(profile.copy(selectedFoodId = foodId))
    }

    suspend fun buyTheme(themeId: ThemeId): Boolean {
        val theme = GameThemes.byId(themeId)
        return dao.purchaseThemeAtomic(themeId.dbKey, theme.price)
    }

    suspend fun selectTheme(themeId: ThemeId) {
        if (dao.isThemeUnlocked(themeId.dbKey) == 0) return
        val profile = dao.getProfileOnce() ?: return
        dao.updateProfile(profile.copy(selectedThemeKey = themeId.dbKey))
    }

    suspend fun buyShape(shape: ArenaShape): Boolean {
        return dao.purchaseShapeAtomic(shape.dbKey, shape.price)
    }

    suspend fun selectMode(mode: GameMode) {
        val profile = dao.getProfileOnce() ?: return
        dao.updateProfile(profile.copy(selectedModeKey = mode.dbKey))
    }

    suspend fun selectShape(shape: ArenaShape) {
        if (dao.isShapeUnlocked(shape.dbKey) == 0) return
        val profile = dao.getProfileOnce() ?: return
        dao.updateProfile(profile.copy(selectedShapeKey = shape.dbKey, selectedModeKey = GameMode.SHAPED_ARENA.dbKey))
    }

    suspend fun claimDailyReward(): Long? {
        val profile = dao.getProfileOnce() ?: return null
        val today = epochDayProvider()
        if (profile.lastDailyClaimEpochDay == today) return null
        val nextDay = if (profile.lastDailyClaimEpochDay == today - 1L) {
            (profile.dailyStreakDay % 7) + 1
        } else {
            1
        }
        val reward = GameCatalogDefaults.dailyRewards.find { it.day == nextDay }?.coins ?: 50L
        return if (dao.claimDailyRewardAtomic(today, nextDay, reward)) reward else null
    }

    suspend fun claimMission(missionId: String): Long? {
        val def = GameCatalogDefaults.missions.find { it.id == missionId } ?: return null
        val today = epochDayProvider()
        return if (dao.claimMissionAtomic(def.id, def.rewardCoins, today)) def.rewardCoins else null
    }

    suspend fun updateSettings(
        musicVolume: Float? = null,
        sfxVolume: Float? = null,
        isMuted: Boolean? = null,
        moveSoundEnabled: Boolean? = null,
        hapticsEnabled: Boolean? = null,
        controlScheme: ControlScheme? = null,
        difficulty: DifficultyPreset? = null,
    ) {
        val p = dao.getProfileOnce() ?: return
        dao.updateProfile(
            p.copy(
                musicVolume = musicVolume?.coerceIn(0f, 1f) ?: p.musicVolume,
                sfxVolume = sfxVolume?.coerceIn(0f, 1f) ?: p.sfxVolume,
                isMuted = isMuted ?: p.isMuted,
                moveSoundEnabled = moveSoundEnabled ?: p.moveSoundEnabled,
                hapticsEnabled = hapticsEnabled ?: p.hapticsEnabled,
                controlSchemeKey = controlScheme?.dbKey ?: p.controlSchemeKey,
                difficultyKey = difficulty?.dbKey ?: p.difficultyKey,
            )
        )
    }

    suspend fun resetAllProgress() {
        dao.resetAllDataAtomic()
    }
}
