package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        QuestEntity::class,
        CustomTimerEntity::class,
        RewardEntity::class,
        PurchaseHistoryEntity::class,
        DailyMoodEntity::class,
        CompletionLogEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class LifeQuestDatabase : RoomDatabase() {
    abstract fun dao(): LifeQuestDao

    companion object {
        @Volatile
        private var INSTANCE: LifeQuestDatabase? = null

        fun getInstance(context: Context): LifeQuestDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LifeQuestDatabase::class.java,
                    "life_quest.db",
                ).build().also { INSTANCE = it }
            }
    }
}
