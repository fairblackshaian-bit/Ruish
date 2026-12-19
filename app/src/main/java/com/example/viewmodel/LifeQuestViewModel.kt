package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CompletionLogEntity
import com.example.data.CustomTimerEntity
import com.example.data.DailyMoodEntity
import com.example.data.HeroPreferences
import com.example.data.LifeQuestDatabase
import com.example.data.LifeQuestRepository
import com.example.data.PreferencesRepository
import com.example.data.PurchaseHistoryEntity
import com.example.data.QuestEntity
import com.example.data.RewardEntity
import com.example.model.AppDestination
import com.example.model.AppThemeId
import com.example.model.DEFAULT_FOCUS_PRESETS
import com.example.model.DEFAULT_QUOTES
import com.example.model.FloatingXpEvent
import com.example.model.FocusPreset
import com.example.model.MoodType
import com.example.model.NumeralFormat
import com.example.model.QuestDifficulty
import com.example.model.QuestStatus
import com.example.model.QuestType
import com.example.util.formatNum
import com.example.util.playVictoryChime
import com.example.util.todayIso
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FocusTimerState(
    val activeId: String = "preset-focus",
    val name: String = "تمرکز",
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val showCompletionModal: Boolean = false,
    val completedTimerName: String = "",
)

data class LifeQuestUiState(
    val currentDestination: AppDestination = AppDestination.DASHBOARD,
    val previousTab: AppDestination = AppDestination.DASHBOARD,
    val prefs: HeroPreferences = HeroPreferences(),
    val quests: List<QuestEntity> = emptyList(),
    val customTimers: List<FocusPreset> = emptyList(),
    val rewards: List<RewardEntity> = emptyList(),
    val purchaseHistory: List<PurchaseHistoryEntity> = emptyList(),
    val moods: List<DailyMoodEntity> = emptyList(),
    val completionLogs: List<CompletionLogEntity> = emptyList(),
    val focusTimer: FocusTimerState = FocusTimerState(),
    val quoteIndex: Int = 0,
    val toastMessage: String? = null,
    val floatingXpEvents: List<FloatingXpEvent> = emptyList(),
    val lastLevelUp: Int? = null,
) {
    val todayMood: MoodType
        get() {
            val today = todayIso()
            val key = moods.find { it.dateIso == today }?.moodKey ?: "great"
            return MoodType.fromKey(key)
        }

    val allFocusPresets: List<FocusPreset>
        get() = customTimers + DEFAULT_FOCUS_PRESETS
}

class LifeQuestViewModel(application: Application) : AndroidViewModel(application) {
    private val db = LifeQuestDatabase.getInstance(application)
    private val repo = LifeQuestRepository(db.dao(), PreferencesRepository(application))

    private val _currentDestination = MutableStateFlow(AppDestination.DASHBOARD)
    private val _previousTab = MutableStateFlow(AppDestination.DASHBOARD)
    private val _focusTimer = MutableStateFlow(FocusTimerState())
    private val _quoteIndex = MutableStateFlow(0)
    private val _toastMessage = MutableStateFlow<String?>(null)
    private val _floatingXp = MutableStateFlow<List<FloatingXpEvent>>(emptyList())
    private val _lastLevelUp = MutableStateFlow<Int?>(null)

    private var eventSeq = 0L

    private val dataState = combine(
        repo.preferences,
        repo.quests,
        repo.customTimers,
        repo.rewards,
        repo.purchaseHistory,
    ) { prefs, quests, timers, rewards, history ->
        DataBundle(prefs, quests, timers, rewards, history)
    }

    private val logState = combine(
        repo.moods,
        repo.completionLogs,
    ) { moods, logs -> moods to logs }

    private val navAndTimerState = combine(
        _currentDestination,
        _previousTab,
        _focusTimer,
        _quoteIndex,
        _toastMessage,
    ) { dest, prev, timer, quoteIdx, toast ->
        NavTimerBundle(dest, prev, timer, quoteIdx, toast)
    }

    val uiState: StateFlow<LifeQuestUiState> = combine(
        dataState,
        logState,
        navAndTimerState,
        _floatingXp,
        _lastLevelUp,
    ) { data, (moods, logs), nav, xpEvents, levelUp ->
        LifeQuestUiState(
            currentDestination = nav.dest,
            previousTab = nav.prev,
            prefs = data.prefs,
            quests = data.quests,
            customTimers = data.timers.map { FocusPreset(it.id, it.name, it.seconds, it.iconName, isCustom = true) },
            rewards = data.rewards,
            purchaseHistory = data.history,
            moods = moods,
            completionLogs = logs,
            focusTimer = nav.timer,
            quoteIndex = nav.quoteIdx,
            toastMessage = nav.toast,
            floatingXpEvents = xpEvents,
            lastLevelUp = levelUp,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LifeQuestUiState(),
    )

    init {
        viewModelScope.launch {
            repo.seedInitialDataIfNeeded()
        }
        startTickerLoop()
    }

    private fun startTickerLoop() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                // 1) Independent Focus Timer tick
                val ft = _focusTimer.value
                if (ft.isRunning) {
                    if (ft.remainingSeconds <= 1) {
                        val completedMinutes = (ft.totalSeconds / 60).coerceAtLeast(1)
                        _focusTimer.value = ft.copy(
                            remainingSeconds = ft.totalSeconds,
                            isRunning = false,
                            isPaused = false,
                            showCompletionModal = true,
                            completedTimerName = ft.name,
                        )
                        repo.addFocusMinutes(completedMinutes)
                        playVictoryChime(uiState.value.prefs.soundEnabled)
                    } else {
                        _focusTimer.value = ft.copy(remainingSeconds = ft.remainingSeconds - 1)
                    }
                }

                // 2) Active Timed Quests tick
                val runningQuests = uiState.value.quests.filter {
                    it.type == QuestType.TIMED.storageKey &&
                        it.timerRunning &&
                        it.status != QuestStatus.COMPLETED.storageKey
                }
                runningQuests.forEach { q ->
                    val currentRem = q.remainingSeconds ?: ((q.durationMinutes ?: 30) * 60)
                    if (currentRem <= 1) {
                        val updated = q.copy(
                            remainingSeconds = 0,
                            elapsedSeconds = q.elapsedSeconds + 1,
                            timerRunning = false,
                            status = QuestStatus.COMPLETED.storageKey,
                            xpAwarded = true,
                        )
                        repo.updateQuest(updated)
                        if (!q.xpAwarded) {
                            handleXpAward(q.title, q.xp, isQuest = true)
                        }
                    } else {
                        repo.updateQuest(
                            q.copy(
                                remainingSeconds = currentRem - 1,
                                elapsedSeconds = q.elapsedSeconds + 1,
                            )
                        )
                    }
                }
            }
        }
    }

    fun navigateTo(destination: AppDestination) {
        if (destination.isMainTab) {
            _previousTab.value = destination
        } else if (_currentDestination.value.isMainTab) {
            _previousTab.value = _currentDestination.value
        }
        _currentDestination.value = destination
    }

    fun navigateBack() {
        _currentDestination.value = _previousTab.value
    }

    private fun showToast(message: String) {
        _toastMessage.value = message
        viewModelScope.launch {
            delay(2500L)
            if (_toastMessage.value == message) {
                _toastMessage.value = null
            }
        }
    }

    private fun spawnFloatingXp(text: String, isEmerald: Boolean = true) {
        val id = ++eventSeq
        _floatingXp.update { it + FloatingXpEvent(id, text, isEmerald) }
        viewModelScope.launch {
            delay(1500L)
            _floatingXp.update { list -> list.filterNot { it.id == id } }
        }
    }

    private suspend fun handleXpAward(title: String, xp: Int, isQuest: Boolean) {
        val fmt = uiState.value.prefs.numeralFormat
        val coinBonus = (xp / 5).coerceAtLeast(5)
        val leveledUpTo = repo.awardXpAndCoins(xp, coinBonus, incrementCompleted = isQuest)
        if (isQuest) {
            repo.recordCompletion(title, xp)
        }
        spawnFloatingXp("+${xp.formatNum(fmt)} XP دریافت شد!")
        if (leveledUpTo != null) {
            _lastLevelUp.value = leveledUpTo
            playVictoryChime(uiState.value.prefs.soundEnabled)
            showToast("تبریک! به سطح ${leveledUpTo.formatNum(fmt)} صعود کردید!")
            viewModelScope.launch {
                delay(2000L)
                _lastLevelUp.value = null
            }
        }
    }

    fun triggerTestLevelUp() {
        viewModelScope.launch {
            val prefs = uiState.value.prefs
            val needed = (prefs.maxLevelXp - prefs.levelXp).coerceAtLeast(1)
            handleXpAward("تست لول‌آپ", needed, isQuest = false)
        }
    }

    fun toggleQuestComplete(quest: QuestEntity) {
        viewModelScope.launch {
            if (quest.status == QuestStatus.COMPLETED.storageKey) {
                repo.updateQuest(quest.copy(status = QuestStatus.PENDING.storageKey))
            } else {
                val shouldAward = !quest.xpAwarded
                repo.updateQuest(
                    quest.copy(
                        status = QuestStatus.COMPLETED.storageKey,
                        timerRunning = false,
                        xpAwarded = true,
                    )
                )
                if (shouldAward) {
                    handleXpAward(quest.title, quest.xp, isQuest = true)
                }
            }
        }
    }

    fun saveQuest(
        existingId: String?,
        title: String,
        description: String,
        category: String,
        xp: Int,
        difficulty: QuestDifficulty,
        type: QuestType,
        durationMinutes: Int?,
        recurrence: String?,
        dateIso: String,
        startTime: String,
        endTime: String,
    ) {
        viewModelScope.launch {
            val existing = existingId?.let { id -> uiState.value.quests.find { it.id == id } }
            val entity = QuestEntity(
                id = existingId ?: "q_${System.currentTimeMillis()}",
                title = title.trim(),
                description = description.trim(),
                category = category,
                xp = xp.coerceIn(5, 1000),
                difficulty = difficulty.storageKey,
                type = type.storageKey,
                durationMinutes = if (type == QuestType.TIMED) (durationMinutes ?: 30).coerceIn(1, 240) else null,
                remainingSeconds = if (type == QuestType.TIMED) ((durationMinutes ?: 30).coerceIn(1, 240) * 60) else null,
                elapsedSeconds = existing?.elapsedSeconds ?: 0,
                timerRunning = false,
                recurrence = if (type == QuestType.RECURRING) (recurrence ?: "روزانه") else null,
                dateIso = dateIso.ifBlank { todayIso() },
                startTime = startTime,
                endTime = endTime,
                status = existing?.status ?: QuestStatus.PENDING.storageKey,
                xpAwarded = existing?.xpAwarded ?: false,
                createdAt = existing?.createdAt ?: System.currentTimeMillis(),
            )
            repo.upsertQuest(entity)
            showToast(if (existingId != null) "مأموریت ویرایش شد!" else "مأموریت جدید اضافه شد!")
        }
    }

    fun deleteQuest(id: String) {
        viewModelScope.launch {
            repo.deleteQuest(id)
            showToast("مأموریت حذف شد")
        }
    }

    fun startQuestTimer(quest: QuestEntity) {
        viewModelScope.launch {
            repo.updateQuest(
                quest.copy(
                    timerRunning = true,
                    status = QuestStatus.IN_PROGRESS.storageKey,
                )
            )
        }
    }

    fun pauseQuestTimer(quest: QuestEntity) {
        viewModelScope.launch {
            repo.updateQuest(quest.copy(timerRunning = false))
        }
    }

    fun cancelQuestTimer(quest: QuestEntity) {
        viewModelScope.launch {
            val resetSeconds = (quest.durationMinutes ?: 30) * 60
            repo.updateQuest(
                quest.copy(
                    timerRunning = false,
                    status = QuestStatus.PENDING.storageKey,
                    remainingSeconds = resetSeconds,
                    elapsedSeconds = 0,
                )
            )
        }
    }

    // Independent Focus Timer controls
    fun toggleFocusTimer() {
        val ft = _focusTimer.value
        _focusTimer.value = if (ft.isRunning) {
            ft.copy(isRunning = false, isPaused = true)
        } else {
            ft.copy(isRunning = true, isPaused = false)
        }
    }

    fun cancelFocusTimer() {
        val ft = _focusTimer.value
        _focusTimer.value = ft.copy(
            isRunning = false,
            isPaused = false,
            remainingSeconds = ft.totalSeconds,
        )
    }

    fun startQuickFocus25() {
        _focusTimer.value = FocusTimerState(
            activeId = "preset-focus",
            name = "تمرکز",
            totalSeconds = 25 * 60,
            remainingSeconds = 25 * 60,
            isRunning = true,
            isPaused = false,
        )
        showToast("تایمر تمرکز ۲۵ دقیقه‌ای آغاز شد!")
    }

    fun selectFocusPreset(preset: FocusPreset) {
        _focusTimer.value = FocusTimerState(
            activeId = preset.id,
            name = preset.name,
            totalSeconds = preset.seconds,
            remainingSeconds = preset.seconds,
            isRunning = false,
            isPaused = false,
        )
    }

    fun createCustomTimer(name: String, hours: Int, minutes: Int) {
        val totalSeconds = (hours * 3600) + (minutes * 60)
        if (name.isBlank() || totalSeconds < 60) return
        viewModelScope.launch {
            val id = "custom_${System.currentTimeMillis()}"
            repo.upsertCustomTimer(CustomTimerEntity(id, name.trim(), totalSeconds, "auto_awesome"))
            _focusTimer.value = FocusTimerState(
                activeId = id,
                name = name.trim(),
                totalSeconds = totalSeconds,
                remainingSeconds = totalSeconds,
            )
            showToast("تایمر جدید در لیست ذخیره شد!")
        }
    }

    fun deleteCustomTimer(id: String) {
        viewModelScope.launch {
            repo.deleteCustomTimer(id)
            if (_focusTimer.value.activeId == id) {
                selectFocusPreset(DEFAULT_FOCUS_PRESETS[7])
            }
            showToast("تایمر حذف شد")
        }
    }

    fun dismissFocusCompletionModal() {
        _focusTimer.update { it.copy(showCompletionModal = false) }
    }

    // Mood & Quotes
    fun selectTodayMood(mood: MoodType) {
        viewModelScope.launch {
            repo.setMood(todayIso(), mood.storageKey)
            showToast("حال امروز شما (${mood.labelFa}) ثبت شد")
        }
    }

    fun toggleBookmarkQuote(quoteId: String) {
        viewModelScope.launch {
            var added = false
            repo.updatePreferences { cur ->
                val next = cur.bookmarkedQuoteIds.toMutableSet()
                if (next.contains(quoteId)) {
                    next.remove(quoteId)
                } else {
                    next.add(quoteId)
                    added = true
                }
                cur.copy(bookmarkedQuoteIds = next)
            }
            showToast(if (added) "جمله در علاقه‌مندی‌ها ذخیره شد" else "از علاقه‌مندی‌ها حذف شد")
        }
    }

    fun nextQuote() {
        _quoteIndex.update { (it + 1) % DEFAULT_QUOTES.size }
    }

    // Reward Shop
    fun purchaseReward(reward: RewardEntity) {
        viewModelScope.launch {
            val success = repo.spendXp(reward.priceXp)
            if (!success) {
                showToast("XP کافی برای خرید این جایزه ندارید!")
                return@launch
            }
            repo.insertPurchase(
                PurchaseHistoryEntity(
                    rewardName = reward.name,
                    priceXp = reward.priceXp,
                    iconName = reward.iconName,
                )
            )
            playVictoryChime(uiState.value.prefs.soundEnabled)
            showToast("جایزه «${reward.name}» با موفقیت خریداری شد!")
        }
    }

    fun createCustomReward(name: String, desc: String, priceXp: Int, iconName: String) {
        if (name.isBlank() || priceXp < 10) return
        viewModelScope.launch {
            repo.upsertReward(
                RewardEntity(
                    id = "cust_${System.currentTimeMillis()}",
                    name = name.trim(),
                    description = desc.trim().ifBlank { "جایزه اختصاصی ساخته شده توسط قهرمان" },
                    priceXp = priceXp,
                    iconName = iconName,
                    isDefault = false,
                )
            )
            showToast("جایزه «${name.trim()}» به فروشگاه اضافه شد!")
        }
    }

    // Profile & Equipment
    fun equipOrBuyEquipment(itemId: String, title: String, priceCoins: Int) {
        viewModelScope.launch {
            val cur = uiState.value.prefs
            if (cur.ownedEquipmentIds.contains(itemId)) {
                repo.updatePreferences { it.copy(equippedEquipmentId = itemId) }
                showToast("$title تجهیز شد")
            } else if (cur.coins >= priceCoins) {
                repo.updatePreferences {
                    it.copy(
                        coins = it.coins - priceCoins,
                        ownedEquipmentIds = it.ownedEquipmentIds + itemId,
                        equippedEquipmentId = itemId,
                    )
                }
                playVictoryChime(cur.soundEnabled)
                showToast("$title با موفقیت خریداری و تجهیز شد!")
            } else {
                showToast("سکه کافی ندارید!")
            }
        }
    }

    fun updateHeroName(newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repo.updatePreferences { it.copy(heroName = newName.trim()) }
            showToast("نام قهرمان به‌روزرسانی شد")
        }
    }

    // Settings
    fun selectTheme(themeId: AppThemeId) {
        viewModelScope.launch {
            repo.updatePreferences { it.copy(selectedTheme = themeId) }
            showToast("تم رنگی با موفقیت تغییر کرد")
        }
    }

    fun setNumeralFormat(format: NumeralFormat) {
        viewModelScope.launch {
            repo.updatePreferences { it.copy(numeralFormat = format) }
            showToast(
                if (format == NumeralFormat.PERSIAN) "نمایش اعداد به فارسی تغییر یافت"
                else "نمایش اعداد به انگلیسی تغییر یافت"
            )
        }
    }

    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch { repo.updatePreferences { it.copy(soundEnabled = enabled) } }
    }

    fun toggleReducedMotion(enabled: Boolean) {
        viewModelScope.launch { repo.updatePreferences { it.copy(reducedMotion = enabled) } }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch { repo.updatePreferences { it.copy(notificationsEnabled = enabled) } }
    }

    fun toggleDueReminders(enabled: Boolean) {
        viewModelScope.launch { repo.updatePreferences { it.copy(dueRemindersEnabled = enabled) } }
    }

    fun setQuietHours(start: String, end: String) {
        viewModelScope.launch {
            repo.updatePreferences { it.copy(quietStart = start, quietEnd = end) }
            showToast("ساعات سکوت ذخیره شد")
        }
    }

    suspend fun exportBackupJson(): String = repo.exportBackupJson()

    fun restoreBackupJson(rawJson: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = repo.restoreBackupJson(rawJson)
            result.onSuccess { count ->
                showToast("بازیابی انجام شد ($count مأموریت)")
                onComplete(true)
            }.onFailure {
                showToast("فایل پشتیبان نامعتبر است")
                onComplete(false)
            }
        }
    }

    fun markOfflineSynced() {
        viewModelScope.launch {
            repo.updatePreferences { it.copy(lastSyncMillis = System.currentTimeMillis()) }
            showToast("اطلاعات به‌صورت محلی و پایدار ذخیره شد")
        }
    }

    fun notifyMessage(msg: String) = showToast(msg)

    private data class DataBundle(
        val prefs: HeroPreferences,
        val quests: List<QuestEntity>,
        val timers: List<CustomTimerEntity>,
        val rewards: List<RewardEntity>,
        val history: List<PurchaseHistoryEntity>,
    )

    private data class NavTimerBundle(
        val dest: AppDestination,
        val prev: AppDestination,
        val timer: FocusTimerState,
        val quoteIdx: Int,
        val toast: String?,
    )
}
