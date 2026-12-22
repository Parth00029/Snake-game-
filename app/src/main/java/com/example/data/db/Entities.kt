package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Long = 200L, // welcoming starter coins so players can try unlocking right away
    val lifetimeCoinsEarned: Long = 200L,
    val highScore: Int = 0,
    val gamesPlayed: Int = 0,
    val totalFoodCollected: Int = 0,
    val bestSurvivalSeconds: Int = 0,
    val selectedSnakeId: Int = 1,
    val selectedFoodId: Int = 1,
    val selectedThemeKey: String = "classic",
    val selectedModeKey: String = "no_wall",
    val selectedShapeKey: String = "square",
    val controlSchemeKey: String = "both",
    val difficultyKey: String = "classic",
    val musicVolume: Float = 0.35f,
    val sfxVolume: Float = 0.8f,
    val isMuted: Boolean = false,
    val moveSoundEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val dailyStreakDay: Int = 0, // 0..7
    val lastDailyClaimEpochDay: Long = -1L,
    val dailyResetEpochDay: Long = -1L,
    val dailyFoodCollected: Int = 0,
    val dailyCoinsEarned: Int = 0,
    val dailyGamesPlayed: Int = 0,
    val dailyBestScore: Int = 0,
    val dailyBestSurvivalSeconds: Int = 0,
)

@Entity(tableName = "unlocked_snakes")
data class UnlockedSnakeEntity(
    @PrimaryKey val snakeId: Int,
)

@Entity(tableName = "unlocked_foods")
data class UnlockedFoodEntity(
    @PrimaryKey val foodId: Int,
)

@Entity(tableName = "unlocked_themes")
data class UnlockedThemeEntity(
    @PrimaryKey val themeKey: String,
)

@Entity(tableName = "unlocked_shapes")
data class UnlockedShapeEntity(
    @PrimaryKey val shapeKey: String,
)

@Entity(tableName = "claimed_missions")
data class ClaimedMissionEntity(
    @PrimaryKey val missionId: String,
    val claimedEpochDay: Long,
)
