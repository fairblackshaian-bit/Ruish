package com.example.data

import com.example.util.isoDaysAgo
import com.example.util.todayIso
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

class LifeQuestRepository(
    private val dao: LifeQuestDao,
    private val prefsRepo: PreferencesRepository,
) {
    val quests: Flow<List<QuestEntity>> = dao.observeQuests()
    val customTimers: Flow<List<CustomTimerEntity>> = dao.observeCustomTimers()
    val rewards: Flow<List<RewardEntity>> = dao.observeRewards()
    val purchaseHistory: Flow<List<PurchaseHistoryEntity>> = dao.observePurchaseHistory()
    val moods: Flow<List<DailyMoodEntity>> = dao.observeMoods()
    val completionLogs: Flow<List<CompletionLogEntity>> = dao.observeCompletionLogs()
    val preferences: Flow<HeroPreferences> = prefsRepo.preferences

    suspend fun seedInitialDataIfNeeded() {
        val today = todayIso()
        val now = System.currentTimeMillis()

        if (dao.getQuestCount() == 0) {
            dao.upsertQuests(
                listOf(
                    QuestEntity(
                        id = "q_1",
                        title = "مطالعه زبان انگلیسی",
                        description = "تمرین لغات و گرامر با تمرکز کامل",
                        category = "یادگیری",
                        xp = 50,
                        difficulty = "medium",
                        type = "timed",
                        durationMinutes = 30,
                        remainingSeconds = 1800,
                        elapsedSeconds = 0,
                        dateIso = today,
                        startTime = "18:00",
                        endTime = "18:30",
                        status = "pending",
                        createdAt = now - 4000,
                    ),
                    QuestEntity(
                        id = "q_2",
                        title = "نوشیدن ۸ لیوان آب",
                        description = "حفظ سلامت و انرژی بدن در طول روز",
                        category = "سلامت",
                        xp = 25,
                        difficulty = "easy",
                        type = "recurring",
                        recurrence = "روزانه",
                        dateIso = today,
                        status = "pending",
                        createdAt = now - 3000,
                    ),
                    QuestEntity(
                        id = "q_3",
                        title = "تکمیل گزارش پروژه",
                        description = "نهایی‌سازی مستندات فنی و ارسال برای تیم",
                        category = "کار",
                        xp = 120,
                        difficulty = "hard",
                        type = "normal",
                        dateIso = today,
                        startTime = "10:00",
                        endTime = "12:00",
                        status = "pending",
                        createdAt = now - 2000,
                    ),
                    QuestEntity(
                        id = "q_4",
                        title = "فتح کتابخانه باستانی (مطالعه عمیق)",
                        description = "خواندن ۵۰ صفحه کتاب تخصصی بدون حواس‌پرتی",
                        category = "یادگیری",
                        xp = 250,
                        difficulty = "legendary",
                        type = "normal",
                        dateIso = today,
                        status = "completed",
                        xpAwarded = true,
                        createdAt = now - 5000,
                    ),
                    QuestEntity(
                        id = "q_5",
                        title = "تمرین ورزشی و کششی صبحگاهی",
                        description = "۲۰ دقیقه تمرین هوازی و کشش بدن",
                        category = "سلامت",
                        xp = 30,
                        difficulty = "easy",
                        type = "recurring",
                        recurrence = "روزانه",
                        dateIso = today,
                        status = "pending",
                        createdAt = now - 1000,
                    ),
                )
            )
        }

        if (dao.getRewardCount() == 0) {
            dao.upsertRewards(
                listOf(
                    RewardEntity("def_1", "یک ساعت بازی", "استراحت و بازی ویدیویی بدون عذاب وجدان", 100, "sports_esports", isDefault = true, createdAt = now - 4000),
                    RewardEntity("def_2", "تماشای فیلم", "تماشای یک فیلم یا اپیزود سریال محبوب", 200, "movie", isDefault = true, createdAt = now - 3000),
                    RewardEntity("def_3", "خرید یک خوراکی موردعلاقه", "جایزه خوشمزه برای تجدید قوا", 300, "fastfood", isDefault = true, createdAt = now - 2000),
                    RewardEntity("def_4", "خرید یک جایزه بزرگ", "یک پاداش ویژه برای دستاوردهای بزرگ", 500, "redeem", isDefault = true, createdAt = now - 1000),
                )
            )
        }

        if (dao.getMoodCount() == 0) {
            val seedMoods = listOf(
                DailyMoodEntity(isoDaysAgo(0), "great", now),
                DailyMoodEntity(isoDaysAgo(1), "good", now - 86400_000L),
                DailyMoodEntity(isoDaysAgo(2), "hard", now - 2 * 86400_000L),
                DailyMoodEntity(isoDaysAgo(3), "tired", now - 3 * 86400_000L),
                DailyMoodEntity(isoDaysAgo(4), "great", now - 4 * 86400_000L),
                DailyMoodEntity(isoDaysAgo(5), "neutral", now - 5 * 86400_000L),
                DailyMoodEntity(isoDaysAgo(6), "good", now - 6 * 86400_000L),
            )
            dao.upsertMoods(seedMoods)
        }

        if (dao.getCompletionLogCount() == 0) {
            val logs = mutableListOf<CompletionLogEntity>()
            val counts = listOf(4, 2, 1, 8, 3, 7, 5, 6, 4, 2, 5, 3, 6, 2, 0, 4, 3, 1, 5, 2, 4, 3, 0, 2, 4, 3, 1, 2)
            counts.forEachIndexed { idx, count ->
                val dayIso = isoDaysAgo(idx)
                repeat(count) { i ->
                    logs.add(
                        CompletionLogEntity(
                            dateIso = dayIso,
                            xpEarned = 35 + ((idx + i) % 4) * 15,
                            questTitle = "مأموریت روزانه",
                            timestampMillis = now - idx * 86400_000L - i * 3600_000L,
                        )
                    )
                }
            }
            dao.insertCompletionLogs(logs)
        }
    }

    suspend fun upsertQuest(quest: QuestEntity) = dao.upsertQuest(quest)

    suspend fun updateQuest(quest: QuestEntity) = dao.updateQuest(quest)

    suspend fun deleteQuest(id: String) = dao.deleteQuestById(id)

    suspend fun upsertCustomTimer(timer: CustomTimerEntity) = dao.upsertCustomTimer(timer)

    suspend fun deleteCustomTimer(id: String) = dao.deleteCustomTimerById(id)

    suspend fun upsertReward(reward: RewardEntity) = dao.upsertReward(reward)

    suspend fun insertPurchase(item: PurchaseHistoryEntity) = dao.insertPurchase(item)

    suspend fun setMood(dateIso: String, moodKey: String) {
        dao.upsertMood(DailyMoodEntity(dateIso = dateIso, moodKey = moodKey, updatedAt = System.currentTimeMillis()))
    }

    suspend fun recordCompletion(questTitle: String, xpEarned: Int) {
        dao.insertCompletionLog(
            CompletionLogEntity(
                dateIso = todayIso(),
                xpEarned = xpEarned,
                questTitle = questTitle,
                timestampMillis = System.currentTimeMillis(),
            )
        )
    }

    /** Returns new level if leveled up, else null */
    suspend fun awardXpAndCoins(xpAmount: Int, coinAmount: Int, incrementCompleted: Boolean): Int? {
        var leveledUpTo: Int? = null
        prefsRepo.update { cur ->
            var newLevel = cur.level
            var newLevelXp = cur.levelXp + xpAmount
            var newMax = cur.maxLevelXp
            while (newLevelXp >= newMax) {
                newLevelXp -= newMax
                newLevel += 1
                newMax = (newMax * 1.15f).roundToInt()
                leveledUpTo = newLevel
            }
            cur.copy(
                level = newLevel,
                levelXp = newLevelXp,
                maxLevelXp = newMax,
                totalXpLifetime = cur.totalXpLifetime + xpAmount,
                spendableXp = cur.spendableXp + xpAmount,
                coins = cur.coins + coinAmount,
                totalQuestsCompletedAllTime = if (incrementCompleted) cur.totalQuestsCompletedAllTime + 1 else cur.totalQuestsCompletedAllTime,
                lastSyncMillis = System.currentTimeMillis(),
            )
        }
        return leveledUpTo
    }

    suspend fun addFocusMinutes(minutes: Int) {
        if (minutes <= 0) return
        prefsRepo.update { it.copy(focusMinutesTotal = it.focusMinutesTotal + minutes) }
    }

    suspend fun spendXp(amount: Int): Boolean {
        val cur = prefsRepo.preferences.first()
        if (cur.spendableXp < amount) return false
        prefsRepo.update { it.copy(spendableXp = (it.spendableXp - amount).coerceAtLeast(0)) }
        return true
    }

    suspend fun updatePreferences(transform: (HeroPreferences) -> HeroPreferences) = prefsRepo.update(transform)

    suspend fun exportBackupJson(): String {
        val curPrefs = prefsRepo.preferences.first()
        val allQuests = dao.observeQuests().first()
        val allTimers = dao.observeCustomTimers().first()
        val allRewards = dao.observeRewards().first()
        val root = JSONObject()
        root.put("app", "LIFE QUEST")
        root.put("version", "2.4.0")
        root.put("exportedAt", System.currentTimeMillis())

        val heroObj = JSONObject()
            .put("heroName", curPrefs.heroName)
            .put("level", curPrefs.level)
            .put("levelXp", curPrefs.levelXp)
            .put("maxLevelXp", curPrefs.maxLevelXp)
            .put("totalXpLifetime", curPrefs.totalXpLifetime)
            .put("spendableXp", curPrefs.spendableXp)
            .put("coins", curPrefs.coins)
            .put("streakCurrent", curPrefs.streakCurrent)
            .put("streakBest", curPrefs.streakBest)
            .put("theme", curPrefs.selectedTheme.storageKey)
            .put("numeralFormat", curPrefs.numeralFormat.storageKey)
        root.put("hero", heroObj)

        val qArr = JSONArray()
        allQuests.forEach { q ->
            qArr.put(
                JSONObject()
                    .put("id", q.id)
                    .put("title", q.title)
                    .put("description", q.description)
                    .put("category", q.category)
                    .put("xp", q.xp)
                    .put("difficulty", q.difficulty)
                    .put("type", q.type)
                    .put("durationMinutes", q.durationMinutes ?: JSONObject.NULL)
                    .put("recurrence", q.recurrence ?: JSONObject.NULL)
                    .put("dateIso", q.dateIso)
                    .put("startTime", q.startTime)
                    .put("endTime", q.endTime)
                    .put("status", q.status)
                    .put("xpAwarded", q.xpAwarded)
            )
        }
        root.put("quests", qArr)

        val tArr = JSONArray()
        allTimers.forEach { t ->
            tArr.put(
                JSONObject()
                    .put("id", t.id)
                    .put("name", t.name)
                    .put("seconds", t.seconds)
                    .put("iconName", t.iconName)
            )
        }
        root.put("customTimers", tArr)

        val rArr = JSONArray()
        allRewards.filter { !it.isDefault }.forEach { r ->
            rArr.put(
                JSONObject()
                    .put("id", r.id)
                    .put("name", r.name)
                    .put("description", r.description)
                    .put("priceXp", r.priceXp)
                    .put("iconName", r.iconName)
            )
        }
        root.put("customRewards", rArr)
        return root.toString(2)
    }

    suspend fun restoreBackupJson(rawJson: String): Result<Int> = runCatching {
        val root = JSONObject(rawJson)
        val heroObj = root.optJSONObject("hero")
        if (heroObj != null) {
            prefsRepo.update { cur ->
                cur.copy(
                    heroName = heroObj.optString("heroName", cur.heroName),
                    level = heroObj.optInt("level", cur.level),
                    levelXp = heroObj.optInt("levelXp", cur.levelXp),
                    maxLevelXp = heroObj.optInt("maxLevelXp", cur.maxLevelXp),
                    totalXpLifetime = heroObj.optInt("totalXpLifetime", cur.totalXpLifetime),
                    spendableXp = heroObj.optInt("spendableXp", cur.spendableXp),
                    coins = heroObj.optInt("coins", cur.coins),
                    streakCurrent = heroObj.optInt("streakCurrent", cur.streakCurrent),
                    streakBest = heroObj.optInt("streakBest", cur.streakBest),
                    lastSyncMillis = System.currentTimeMillis(),
                )
            }
        }
        var restoredCount = 0
        val qArr = root.optJSONArray("quests")
        if (qArr != null) {
            for (i in 0 until qArr.length()) {
                val obj = qArr.getJSONObject(i)
                val dur = if (obj.isNull("durationMinutes")) null else obj.optInt("durationMinutes")
                val rec = if (obj.isNull("recurrence")) null else obj.optString("recurrence")
                dao.upsertQuest(
                    QuestEntity(
                        id = obj.optString("id", "restored_$i"),
                        title = obj.optString("title", "مأموریت بازیابی‌شده"),
                        description = obj.optString("description", ""),
                        category = obj.optString("category", "شخصی"),
                        xp = obj.optInt("xp", 50),
                        difficulty = obj.optString("difficulty", "medium"),
                        type = obj.optString("type", "normal"),
                        durationMinutes = dur,
                        remainingSeconds = dur?.times(60),
                        recurrence = rec,
                        dateIso = obj.optString("dateIso", todayIso()),
                        startTime = obj.optString("startTime", ""),
                        endTime = obj.optString("endTime", ""),
                        status = obj.optString("status", "pending"),
                        xpAwarded = obj.optBoolean("xpAwarded", false),
                    )
                )
                restoredCount++
            }
        }
        restoredCount
    }
}
