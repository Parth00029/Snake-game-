package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Update
    suspend fun updateProfile(profile: PlayerProfileEntity)

    @Query("SELECT snakeId FROM unlocked_snakes")
    fun observeUnlockedSnakes(): Flow<List<Int>>

    @Query("SELECT COUNT(*) FROM unlocked_snakes WHERE snakeId = :id")
    suspend fun isSnakeUnlocked(id: Int): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedSnake(entity: UnlockedSnakeEntity)

    @Query("SELECT foodId FROM unlocked_foods")
    fun observeUnlockedFoods(): Flow<List<Int>>

    @Query("SELECT COUNT(*) FROM unlocked_foods WHERE foodId = :id")
    suspend fun isFoodUnlocked(id: Int): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedFood(entity: UnlockedFoodEntity)

    @Query("SELECT themeKey FROM unlocked_themes")
    fun observeUnlockedThemes(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM unlocked_themes WHERE themeKey = :key")
    suspend fun isThemeUnlocked(key: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedTheme(entity: UnlockedThemeEntity)

    @Query("SELECT shapeKey FROM unlocked_shapes")
    fun observeUnlockedShapes(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM unlocked_shapes WHERE shapeKey = :key")
    suspend fun isShapeUnlocked(key: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedShape(entity: UnlockedShapeEntity)

    @Query("SELECT * FROM claimed_missions")
    fun observeClaimedMissions(): Flow<List<ClaimedMissionEntity>>

    @Query("SELECT * FROM claimed_missions WHERE missionId = :missionId")
    suspend fun getClaimedMission(missionId: String): ClaimedMissionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClaimedMission(entity: ClaimedMissionEntity)

    @Query("DELETE FROM claimed_missions WHERE missionId IN (:ids)")
    suspend fun deleteClaimedMissions(ids: List<String>)

    @Query("DELETE FROM unlocked_snakes")
    suspend fun clearSnakes()

    @Query("DELETE FROM unlocked_foods")
    suspend fun clearFoods()

    @Query("DELETE FROM unlocked_themes")
    suspend fun clearThemes()

    @Query("DELETE FROM unlocked_shapes")
    suspend fun clearShapes()

    @Query("DELETE FROM claimed_missions")
    suspend fun clearClaimedMissions()

    @Transaction
    suspend fun seedDefaultsIfNeeded() {
        if (getProfileOnce() == null) {
            upsertProfile(PlayerProfileEntity())
        }
        insertUnlockedSnake(UnlockedSnakeEntity(1))
        insertUnlockedFood(UnlockedFoodEntity(1))
        insertUnlockedTheme(UnlockedThemeEntity("classic"))
        insertUnlockedShape(UnlockedShapeEntity("square"))
    }

    @Transaction
    suspend fun purchaseSnakeAtomic(snakeId: Int, price: Long): Boolean {
        val profile = getProfileOnce() ?: return false
        if (isSnakeUnlocked(snakeId) > 0) return false
        if (price < 0L || profile.coins < price) return false
        updateProfile(profile.copy(coins = profile.coins - price, selectedSnakeId = snakeId))
        insertUnlockedSnake(UnlockedSnakeEntity(snakeId))
        return true
    }

    @Transaction
    suspend fun purchaseFoodAtomic(foodId: Int, price: Long): Boolean {
        val profile = getProfileOnce() ?: return false
        if (isFoodUnlocked(foodId) > 0) return false
        if (price < 0L || profile.coins < price) return false
        updateProfile(profile.copy(coins = profile.coins - price, selectedFoodId = foodId))
        insertUnlockedFood(UnlockedFoodEntity(foodId))
        return true
    }

    @Transaction
    suspend fun purchaseThemeAtomic(themeKey: String, price: Long): Boolean {
        val profile = getProfileOnce() ?: return false
        if (isThemeUnlocked(themeKey) > 0) return false
        if (price < 0L || profile.coins < price) return false
        updateProfile(profile.copy(coins = profile.coins - price, selectedThemeKey = themeKey))
        insertUnlockedTheme(UnlockedThemeEntity(themeKey))
        return true
    }

    @Transaction
    suspend fun purchaseShapeAtomic(shapeKey: String, price: Long): Boolean {
        val profile = getProfileOnce() ?: return false
        if (isShapeUnlocked(shapeKey) > 0) return false
        if (price < 0L || profile.coins < price) return false
        updateProfile(profile.copy(coins = profile.coins - price, selectedShapeKey = shapeKey))
        insertUnlockedShape(UnlockedShapeEntity(shapeKey))
        return true
    }

    @Transaction
    suspend fun claimMissionAtomic(missionId: String, rewardCoins: Long, epochDay: Long): Boolean {
        val profile = getProfileOnce() ?: return false
        if (getClaimedMission(missionId) != null) return false
        insertClaimedMission(ClaimedMissionEntity(missionId, epochDay))
        updateProfile(
            profile.copy(
                coins = profile.coins + rewardCoins,
                lifetimeCoinsEarned = profile.lifetimeCoinsEarned + rewardCoins,
            )
        )
        return true
    }

    @Transaction
    suspend fun claimDailyRewardAtomic(epochDay: Long, nextDay: Int, rewardCoins: Long): Boolean {
        val profile = getProfileOnce() ?: return false
        if (profile.lastDailyClaimEpochDay == epochDay) return false
        updateProfile(
            profile.copy(
                coins = profile.coins + rewardCoins,
                lifetimeCoinsEarned = profile.lifetimeCoinsEarned + rewardCoins,
                dailyStreakDay = nextDay,
                lastDailyClaimEpochDay = epochDay,
            )
        )
        return true
    }

    @Transaction
    suspend fun resetAllDataAtomic() {
        clearSnakes()
        clearFoods()
        clearThemes()
        clearShapes()
        clearClaimedMissions()
        upsertProfile(PlayerProfileEntity())
        insertUnlockedSnake(UnlockedSnakeEntity(1))
        insertUnlockedFood(UnlockedFoodEntity(1))
        insertUnlockedTheme(UnlockedThemeEntity("classic"))
        insertUnlockedShape(UnlockedShapeEntity("square"))
    }
}
