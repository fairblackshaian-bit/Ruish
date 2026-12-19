package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String = "",
    val category: String = "یادگیری",
    val xp: Int = 50,
    val difficulty: String = "medium",
    val type: String = "normal",
    val durationMinutes: Int? = null,
    val remainingSeconds: Int? = null,
    val elapsedSeconds: Int = 0,
    val timerRunning: Boolean = false,
    val recurrence: String? = null,
    val dateIso: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val status: String = "pending",
    val xpAwarded: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "custom_timers")
data class CustomTimerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val seconds: Int,
    val iconName: String = "auto_awesome",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "rewards")
data class RewardEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val priceXp: Int,
    val iconName: String,
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "purchase_history")
data class PurchaseHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val rewardName: String,
    val priceXp: Int,
    val iconName: String,
    val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "daily_moods")
data class DailyMoodEntity(
    @PrimaryKey val dateIso: String,
    val moodKey: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "completion_logs")
data class CompletionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateIso: String,
    val xpEarned: Int,
    val questTitle: String,
    val timestampMillis: Long = System.currentTimeMillis(),
)
