package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppThemeId
import com.example.model.NumeralFormat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lifeQuestDataStore: DataStore<Preferences> by preferencesDataStore(name = "life_quest_prefs")

data class HeroPreferences(
    val heroName: String = "آرش شکارچی سایه‌ها",
    val heroClass: String = "جنگجوی تمرکز",
    val level: Int = 12,
    val levelXp: Int = 1240,
    val maxLevelXp: Int = 1500,
    val totalXpLifetime: Int = 14850,
    val spendableXp: Int = 1240,
    val coins: Int = 640,
    val streakCurrent: Int = 7,
    val streakBest: Int = 14,
    val totalQuestsCompletedAllTime: Int = 128,
    val focusMinutesTotal: Int = 2550, // 42.5 hours
    val selectedTheme: AppThemeId = AppThemeId.ROYAL_PURPLE,
    val numeralFormat: NumeralFormat = NumeralFormat.PERSIAN,
    val soundEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val dueRemindersEnabled: Boolean = true,
    val quietStart: String = "23:00",
    val quietEnd: String = "07:00",
    val equippedEquipmentId: String = "eq_gold_frame",
    val ownedEquipmentIds: Set<String> = setOf("eq_gold_frame", "eq_shadow_cloak"),
    val bookmarkedQuoteIds: Set<String> = emptySet(),
    val lastSyncMillis: Long = System.currentTimeMillis(),
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val HERO_NAME = stringPreferencesKey("hero_name")
        val HERO_CLASS = stringPreferencesKey("hero_class")
        val LEVEL = intPreferencesKey("level")
        val LEVEL_XP = intPreferencesKey("level_xp")
        val MAX_LEVEL_XP = intPreferencesKey("max_level_xp")
        val TOTAL_XP_LIFETIME = intPreferencesKey("total_xp_lifetime")
        val SPENDABLE_XP = intPreferencesKey("spendable_xp")
        val COINS = intPreferencesKey("coins")
        val STREAK_CURRENT = intPreferencesKey("streak_current")
        val STREAK_BEST = intPreferencesKey("streak_best")
        val TOTAL_QUESTS_COMPLETED = intPreferencesKey("total_quests_completed")
        val FOCUS_MINUTES_TOTAL = intPreferencesKey("focus_minutes_total")
        val THEME_ID = stringPreferencesKey("theme_id")
        val NUMERAL_FORMAT = stringPreferencesKey("numeral_format")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DUE_REMINDERS_ENABLED = booleanPreferencesKey("due_reminders_enabled")
        val QUIET_START = stringPreferencesKey("quiet_start")
        val QUIET_END = stringPreferencesKey("quiet_end")
        val EQUIPPED_EQUIPMENT = stringPreferencesKey("equipped_equipment")
        val OWNED_EQUIPMENT = stringSetPreferencesKey("owned_equipment")
        val BOOKMARKED_QUOTES = stringSetPreferencesKey("bookmarked_quotes")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
    }

    val preferences: Flow<HeroPreferences> = context.lifeQuestDataStore.data.map { p ->
        HeroPreferences(
            heroName = p[Keys.HERO_NAME] ?: "آرش شکارچی سایه‌ها",
            heroClass = p[Keys.HERO_CLASS] ?: "جنگجوی تمرکز",
            level = p[Keys.LEVEL] ?: 12,
            levelXp = p[Keys.LEVEL_XP] ?: 1240,
            maxLevelXp = p[Keys.MAX_LEVEL_XP] ?: 1500,
            totalXpLifetime = p[Keys.TOTAL_XP_LIFETIME] ?: 14850,
            spendableXp = p[Keys.SPENDABLE_XP] ?: 1240,
            coins = p[Keys.COINS] ?: 640,
            streakCurrent = p[Keys.STREAK_CURRENT] ?: 7,
            streakBest = p[Keys.STREAK_BEST] ?: 14,
            totalQuestsCompletedAllTime = p[Keys.TOTAL_QUESTS_COMPLETED] ?: 128,
            focusMinutesTotal = p[Keys.FOCUS_MINUTES_TOTAL] ?: 2550,
            selectedTheme = AppThemeId.fromKey(p[Keys.THEME_ID] ?: "purple"),
            numeralFormat = NumeralFormat.fromKey(p[Keys.NUMERAL_FORMAT] ?: "fa"),
            soundEnabled = p[Keys.SOUND_ENABLED] ?: true,
            reducedMotion = p[Keys.REDUCED_MOTION] ?: false,
            notificationsEnabled = p[Keys.NOTIFICATIONS_ENABLED] ?: true,
            dueRemindersEnabled = p[Keys.DUE_REMINDERS_ENABLED] ?: true,
            quietStart = p[Keys.QUIET_START] ?: "23:00",
            quietEnd = p[Keys.QUIET_END] ?: "07:00",
            equippedEquipmentId = p[Keys.EQUIPPED_EQUIPMENT] ?: "eq_gold_frame",
            ownedEquipmentIds = p[Keys.OWNED_EQUIPMENT] ?: setOf("eq_gold_frame", "eq_shadow_cloak"),
            bookmarkedQuoteIds = p[Keys.BOOKMARKED_QUOTES] ?: emptySet(),
            lastSyncMillis = p[Keys.LAST_SYNC_MILLIS] ?: System.currentTimeMillis(),
        )
    }

    suspend fun update(transform: (HeroPreferences) -> HeroPreferences) {
        context.lifeQuestDataStore.edit { p ->
            val current = HeroPreferences(
                heroName = p[Keys.HERO_NAME] ?: "آرش شکارچی سایه‌ها",
                heroClass = p[Keys.HERO_CLASS] ?: "جنگجوی تمرکز",
                level = p[Keys.LEVEL] ?: 12,
                levelXp = p[Keys.LEVEL_XP] ?: 1240,
                maxLevelXp = p[Keys.MAX_LEVEL_XP] ?: 1500,
                totalXpLifetime = p[Keys.TOTAL_XP_LIFETIME] ?: 14850,
                spendableXp = p[Keys.SPENDABLE_XP] ?: 1240,
                coins = p[Keys.COINS] ?: 640,
                streakCurrent = p[Keys.STREAK_CURRENT] ?: 7,
                streakBest = p[Keys.STREAK_BEST] ?: 14,
                totalQuestsCompletedAllTime = p[Keys.TOTAL_QUESTS_COMPLETED] ?: 128,
                focusMinutesTotal = p[Keys.FOCUS_MINUTES_TOTAL] ?: 2550,
                selectedTheme = AppThemeId.fromKey(p[Keys.THEME_ID] ?: "purple"),
                numeralFormat = NumeralFormat.fromKey(p[Keys.NUMERAL_FORMAT] ?: "fa"),
                soundEnabled = p[Keys.SOUND_ENABLED] ?: true,
                reducedMotion = p[Keys.REDUCED_MOTION] ?: false,
                notificationsEnabled = p[Keys.NOTIFICATIONS_ENABLED] ?: true,
                dueRemindersEnabled = p[Keys.DUE_REMINDERS_ENABLED] ?: true,
                quietStart = p[Keys.QUIET_START] ?: "23:00",
                quietEnd = p[Keys.QUIET_END] ?: "07:00",
                equippedEquipmentId = p[Keys.EQUIPPED_EQUIPMENT] ?: "eq_gold_frame",
                ownedEquipmentIds = p[Keys.OWNED_EQUIPMENT] ?: setOf("eq_gold_frame", "eq_shadow_cloak"),
                bookmarkedQuoteIds = p[Keys.BOOKMARKED_QUOTES] ?: emptySet(),
                lastSyncMillis = p[Keys.LAST_SYNC_MILLIS] ?: System.currentTimeMillis(),
            )
            val next = transform(current)
            p[Keys.HERO_NAME] = next.heroName
            p[Keys.HERO_CLASS] = next.heroClass
            p[Keys.LEVEL] = next.level
            p[Keys.LEVEL_XP] = next.levelXp
            p[Keys.MAX_LEVEL_XP] = next.maxLevelXp
            p[Keys.TOTAL_XP_LIFETIME] = next.totalXpLifetime
            p[Keys.SPENDABLE_XP] = next.spendableXp
            p[Keys.COINS] = next.coins
            p[Keys.STREAK_CURRENT] = next.streakCurrent
            p[Keys.STREAK_BEST] = next.streakBest
            p[Keys.TOTAL_QUESTS_COMPLETED] = next.totalQuestsCompletedAllTime
            p[Keys.FOCUS_MINUTES_TOTAL] = next.focusMinutesTotal
            p[Keys.THEME_ID] = next.selectedTheme.storageKey
            p[Keys.NUMERAL_FORMAT] = next.numeralFormat.storageKey
            p[Keys.SOUND_ENABLED] = next.soundEnabled
            p[Keys.REDUCED_MOTION] = next.reducedMotion
            p[Keys.NOTIFICATIONS_ENABLED] = next.notificationsEnabled
            p[Keys.DUE_REMINDERS_ENABLED] = next.dueRemindersEnabled
            p[Keys.QUIET_START] = next.quietStart
            p[Keys.QUIET_END] = next.quietEnd
            p[Keys.EQUIPPED_EQUIPMENT] = next.equippedEquipmentId
            p[Keys.OWNED_EQUIPMENT] = next.ownedEquipmentIds
            p[Keys.BOOKMARKED_QUOTES] = next.bookmarkedQuoteIds
            p[Keys.LAST_SYNC_MILLIS] = next.lastSyncMillis
        }
    }
}
