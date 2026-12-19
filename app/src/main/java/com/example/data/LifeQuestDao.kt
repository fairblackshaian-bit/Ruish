package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LifeQuestDao {
    // Quests
    @Query("SELECT * FROM quests ORDER BY createdAt DESC")
    fun observeQuests(): Flow<List<QuestEntity>>

    @Query("SELECT COUNT(*) FROM quests")
    suspend fun getQuestCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuest(quest: QuestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuests(quests: List<QuestEntity>)

    @Update
    suspend fun updateQuest(quest: QuestEntity)

    @Query("DELETE FROM quests WHERE id = :id")
    suspend fun deleteQuestById(id: String)

    @Query("DELETE FROM quests")
    suspend fun clearQuests()

    // Custom Focus Timers
    @Query("SELECT * FROM custom_timers ORDER BY createdAt DESC")
    fun observeCustomTimers(): Flow<List<CustomTimerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomTimer(timer: CustomTimerEntity)

    @Query("DELETE FROM custom_timers WHERE id = :id")
    suspend fun deleteCustomTimerById(id: String)

    @Query("DELETE FROM custom_timers")
    suspend fun clearCustomTimers()

    // Rewards
    @Query("SELECT * FROM rewards ORDER BY isDefault DESC, createdAt ASC")
    fun observeRewards(): Flow<List<RewardEntity>>

    @Query("SELECT COUNT(*) FROM rewards")
    suspend fun getRewardCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReward(reward: RewardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRewards(rewards: List<RewardEntity>)

    @Query("DELETE FROM rewards WHERE id = :id")
    suspend fun deleteRewardById(id: String)

    // Purchase History
    @Query("SELECT * FROM purchase_history ORDER BY timestampMillis DESC")
    fun observePurchaseHistory(): Flow<List<PurchaseHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchase(item: PurchaseHistoryEntity)

    // Daily Moods
    @Query("SELECT * FROM daily_moods ORDER BY dateIso DESC")
    fun observeMoods(): Flow<List<DailyMoodEntity>>

    @Query("SELECT COUNT(*) FROM daily_moods")
    suspend fun getMoodCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMood(mood: DailyMoodEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMoods(moods: List<DailyMoodEntity>)

    // Completion Logs
    @Query("SELECT * FROM completion_logs ORDER BY timestampMillis DESC")
    fun observeCompletionLogs(): Flow<List<CompletionLogEntity>>

    @Query("SELECT COUNT(*) FROM completion_logs")
    suspend fun getCompletionLogCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletionLog(log: CompletionLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletionLogs(logs: List<CompletionLogEntity>)
}
