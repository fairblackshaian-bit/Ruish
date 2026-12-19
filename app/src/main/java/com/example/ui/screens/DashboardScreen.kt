package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuestEntity
import com.example.model.AppDestination
import com.example.model.DEFAULT_QUOTES
import com.example.model.MoodType
import com.example.model.QuestDifficulty
import com.example.model.QuestStatus
import com.example.ui.components.ArcaneCard
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.GlowProgressBar
import com.example.ui.theme.LifeQuestTokens
import com.example.util.JalaliDate
import com.example.util.currentJalali
import com.example.util.formatClockMs
import com.example.util.formatDualDateHeader
import com.example.util.formatNum
import com.example.util.jalaliFirstDayOffset
import com.example.util.jalaliMonthLength
import com.example.util.jalaliToGregorian
import com.example.util.monthName
import com.example.viewmodel.LifeQuestUiState
import java.util.Locale

@Composable
fun DashboardScreen(
    state: LifeQuestUiState,
    onNavigate: (AppDestination) -> Unit,
    onToggleQuest: (QuestEntity) -> Unit,
    onTestLevelUp: () -> Unit,
    onSelectMood: (MoodType) -> Unit,
    onToggleTimer: () -> Unit,
    onQuickStartTimer: () -> Unit,
    onBookmarkQuote: (String) -> Unit,
    onNextQuote: () -> Unit,
    onShowHeroDetails: () -> Unit,
    onOpenNewQuest: () -> Unit,
) {
    val palette = LifeQuestTokens.palette
    val fmt = state.prefs.numeralFormat
    val completedCount = state.quests.count { it.status == QuestStatus.COMPLETED.storageKey }
    val remainingCount = state.quests.size - completedCount
    val urgentQuests = state.quests.take(3)
    val quote = DEFAULT_QUOTES.getOrElse(state.quoteIndex % DEFAULT_QUOTES.size) { DEFAULT_QUOTES.first() }
    val isBookmarked = state.prefs.bookmarkedQuoteIds.contains(quote.id)

    val pulseTransition = rememberInfiniteTransition(label = "timer_dot")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "dot_alpha",
    )

    // Dual Jalali Calendar state
    val todayJ = remember { currentJalali() }
    var viewYear by remember { mutableIntStateOf(todayJ.year) }
    var viewMonth by remember { mutableIntStateOf(todayJ.month) }
    var selectedDay by remember { mutableIntStateOf(todayJ.day) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Hero Status Card
            item {
                val xpProgress = if (state.prefs.maxLevelXp > 0) state.prefs.levelXp.toFloat() / state.prefs.maxLevelXp else 0f
                ArcaneCard(
                    glowColor = if (state.lastLevelUp != null) palette.primaryContainer else null,
                    borderColor = if (state.lastLevelUp != null) palette.primaryContainer else palette.borderAccent,
                    borderWidth = if (state.lastLevelUp != null) 2.dp else 1.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.surfaceHigh),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.Shield, contentDescription = null, tint = palette.primaryContainer, modifier = Modifier.size(22.dp))
                            }
                            Column {
                                Text("وضعیت قهرمان", style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                                Text("کلاس: ${state.prefs.heroClass}", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.primaryContainer)
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "Level ${state.prefs.level.formatNum(fmt)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.onPrimary,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("تجربه (XP) تا سطح بعدی", style = MaterialTheme.typography.labelMedium, color = palette.onSurfaceVariant)
                        Text(
                            text = "${state.prefs.levelXp.formatNum(fmt)} / ${state.prefs.maxLevelXp.formatNum(fmt)} XP",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.primary,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    GlowProgressBar(progress = xpProgress, fillColor = palette.primaryContainer, height = 12.dp)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onTestLevelUp,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_test_levelup"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primaryContainer,
                                contentColor = palette.onPrimary,
                            ),
                        ) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تست لول‌آپ", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onShowHeroDetails,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("btn_hero_details"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, palette.borderAccent),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = palette.surfaceHigh,
                                contentColor = palette.primary,
                            ),
                        ) {
                            Text("جزئیات", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // 2. Daily Mood Card
            item {
                ArcaneCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Mood, contentDescription = null, tint = palette.primaryContainer, modifier = Modifier.size(20.dp))
                            Text("حال امروز قهرمان", style = MaterialTheme.typography.labelLarge, color = palette.onSurface)
                        }
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.surfaceHigh)
                                .border(1.dp, palette.borderAccent, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, tint = palette.primary, modifier = Modifier.size(14.dp))
                            Text("ویرایش وضعیت", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        MoodType.entries.forEach { mood ->
                            val isSelected = state.todayMood == mood
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) palette.primaryContainer.copy(alpha = 0.16f) else palette.surfaceHigh)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) palette.primaryContainer else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    .clickable { onSelectMood(mood) }
                                    .padding(vertical = 8.dp, horizontal = 2.dp)
                                    .testTag("mood_${mood.storageKey}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(mood.emoji, fontSize = 18.sp)
                                Text(
                                    text = mood.shortFa,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) palette.primary else palette.onSurfaceVariant,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }

            // 3. Bento Summary Grid (Quests & Streak)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ArcaneCard(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("مأموریت‌های امروز", style = MaterialTheme.typography.labelMedium, color = palette.onSurfaceVariant)
                            Icon(Icons.Filled.TaskAlt, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = (4 + completedCount).formatNum(fmt),
                                style = MaterialTheme.typography.headlineLarge,
                                color = palette.secondary,
                            )
                            Text("تکمیل‌شده", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(palette.primaryContainer))
                            Text(
                                text = "${remainingCount.formatNum(fmt)} باقی‌مانده",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.primary,
                            )
                        }
                    }

                    ArcaneCard(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("استریک فعال", style = MaterialTheme.typography.labelMedium, color = palette.onSurfaceVariant)
                            Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = palette.primaryContainer, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = state.prefs.streakCurrent.formatNum(fmt),
                                style = MaterialTheme.typography.headlineLarge,
                                color = palette.primary,
                            )
                            Text("روز متوالی", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "بهترین رکورد: ${state.prefs.streakBest.formatNum(fmt)} روز",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            // 4. Active Timer Widget
            item {
                ArcaneCard(
                    modifier = Modifier.clickable { onNavigate(AppDestination.TIMER) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.surfaceHigh)
                                    .border(1.dp, palette.borderAccent, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.HourglassTop, contentDescription = null, tint = palette.primaryContainer, modifier = Modifier.size(24.dp))
                            }
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .alpha(if (state.focusTimer.isRunning) dotAlpha else 1f)
                                            .clip(CircleShape)
                                            .background(if (state.focusTimer.isRunning) palette.secondary else palette.outline),
                                    )
                                    Text(state.focusTimer.name, style = MaterialTheme.typography.labelLarge, color = palette.onSurface)
                                }
                                Text(
                                    text = "${formatClockMs(state.focusTimer.remainingSeconds, fmt)} باقی‌مانده",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.primary,
                                )
                            }
                        }

                        Surface(
                            onClick = onToggleTimer,
                            shape = RoundedCornerShape(10.dp),
                            color = palette.surfaceHigh,
                            border = BorderStroke(1.dp, palette.borderAccent),
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("dashboard_timer_toggle"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (state.focusTimer.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (state.focusTimer.isRunning) "توقف" else "ادامه",
                                    tint = palette.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = if (state.focusTimer.isRunning) "توقف" else "ادامه",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.primary,
                                )
                            }
                        }
                    }
                }
            }

            // 5. Quick Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionTile(
                        icon = Icons.Filled.AddCircle,
                        tint = palette.primaryContainer,
                        label = "ساخت مأموریت",
                        modifier = Modifier.weight(1f).testTag("quick_new_quest"),
                        onClick = onOpenNewQuest,
                    )
                    QuickActionTile(
                        icon = Icons.Filled.PlayCircle,
                        tint = palette.secondary,
                        label = "شروع تایمر",
                        modifier = Modifier.weight(1f).testTag("quick_start_timer"),
                        onClick = {
                            onQuickStartTimer()
                            onNavigate(AppDestination.TIMER)
                        },
                    )
                    QuickActionTile(
                        icon = Icons.Filled.Storefront,
                        tint = palette.primary,
                        label = "فروشگاه جایزه",
                        modifier = Modifier.weight(1f).testTag("quick_shop"),
                        onClick = { onNavigate(AppDestination.SHOP) },
                    )
                }
            }

            // 6. Urgent Quests Today
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("مأموریت‌های فوری امروز", style = MaterialTheme.typography.headlineSmall, color = palette.onSurface)
                    Text("برای دریافت XP تیک بزنید", style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceVariant)
                }
            }
            items(urgentQuests.size) { idx ->
                val quest = urgentQuests[idx]
                val isDone = quest.status == QuestStatus.COMPLETED.storageKey
                val diff = QuestDifficulty.fromKey(quest.difficulty)
                ArcaneCard(
                    modifier = Modifier.alpha(if (isDone) 0.65f else 1f),
                    contentPadding = 12.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onToggleQuest(quest) }
                                    .testTag("urgent_quest_check_${quest.id}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(if (isDone) palette.secondary else palette.surfaceHigh)
                                        .border(
                                            width = 1.5.dp,
                                            color = if (isDone) palette.secondary else palette.outlineVariant,
                                            shape = RoundedCornerShape(7.dp),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isDone) {
                                        Icon(Icons.Filled.Check, contentDescription = "تکمیل‌شده", tint = palette.onSecondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = quest.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                    ),
                                    color = if (isDone) palette.onSurfaceVariant else palette.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "+${quest.xp.formatNum(fmt)} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.secondary,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        DifficultyBadge(difficulty = diff)
                    }
                }
            }

            // 7. Daily Quote Card
            item {
                ArcaneCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.primaryContainer.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(quote.category, style = MaterialTheme.typography.labelSmall, color = palette.primaryContainer)
                        }
                        Row {
                            IconButton(onClick = { onBookmarkQuote(quote.id) }, modifier = Modifier.testTag("quote_bookmark")) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkAdd,
                                    contentDescription = "ذخیره در علاقه‌مندی‌ها",
                                    tint = palette.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            IconButton(onClick = onNextQuote, modifier = Modifier.testTag("quote_next")) {
                                Icon(
                                    imageVector = Icons.Filled.History,
                                    contentDescription = "جمله بعدی",
                                    tint = palette.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = quote.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.onSurface,
                    )
                }
            }

            // 8. Dual Jalali + Gregorian Calendar Card
            item {
                val monthDays = jalaliMonthLength(viewYear, viewMonth)
                val firstOffset = jalaliFirstDayOffset(viewYear, viewMonth)
                val safeSelected = selectedDay.coerceIn(1, monthDays)
                val (faDateHeader, gregHeader) = formatDualDateHeader(JalaliDate(viewYear, viewMonth, safeSelected), fmt)
                val completionCountsByIso = state.completionLogs.groupingBy { it.dateIso }.eachCount()
                val (selGy, selGm, selGd) = jalaliToGregorian(viewYear, viewMonth, safeSelected)
                val selIso = String.format(Locale.US, "%04d-%02d-%02d", selGy, selGm, selGd)
                val selectedDayCompletions = completionCountsByIso[selIso] ?: 0

                ArcaneCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(faDateHeader, style = MaterialTheme.typography.headlineSmall, color = palette.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(gregHeader, style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    if (viewMonth == 1) {
                                        viewYear -= 1
                                        viewMonth = 12
                                    } else {
                                        viewMonth -= 1
                                    }
                                    selectedDay = 1
                                },
                                modifier = Modifier.testTag("cal_prev_month"),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "ماه قبل", tint = palette.onSurfaceVariant)
                            }
                            IconButton(
                                onClick = {
                                    if (viewMonth == 12) {
                                        viewYear += 1
                                        viewMonth = 1
                                    } else {
                                        viewMonth += 1
                                    }
                                    selectedDay = 1
                                },
                                modifier = Modifier.testTag("cal_next_month"),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "ماه بعد", tint = palette.onSurfaceVariant)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    val headers = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        headers.forEachIndexed { idx, h ->
                            Text(
                                text = h,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (idx == 6) palette.error else palette.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    val totalCells = firstOffset + monthDays
                    val rows = (totalCells + 6) / 7
                    for (r in 0 until rows) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (c in 0 until 7) {
                                val cellIndex = r * 7 + c
                                val dayNum = cellIndex - firstOffset + 1
                                if (dayNum < 1 || dayNum > monthDays) {
                                    Box(modifier = Modifier.weight(1f).height(42.dp))
                                } else {
                                    val (gy, gm, gd) = jalaliToGregorian(viewYear, viewMonth, dayNum)
                                    val cellIso = String.format(Locale.US, "%04d-%02d-%02d", gy, gm, gd)
                                    val hasLogs = (completionCountsByIso[cellIso] ?: 0) > 0
                                    val isSelected = dayNum == safeSelected
                                    val isFriday = c == 6
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) palette.primaryContainer else Color.Transparent)
                                            .clickable { selectedDay = dayNum },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text(
                                            text = dayNum.formatNum(fmt),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            ),
                                            color = when {
                                                isSelected -> palette.onPrimary
                                                isFriday -> palette.error
                                                else -> palette.onSurface
                                            },
                                        )
                                        if (hasLogs) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) palette.onPrimary else palette.secondary),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = palette.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("مأموریت‌های تکمیل‌شده روز انتخاب‌شده:", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                        Text(
                            text = "${selectedDayCompletions.formatNum(fmt)} مأموریت",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.secondary,
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LifeQuestTokens.palette
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceLow,
        border = BorderStroke(1.dp, palette.borderAccent),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = palette.onSurface, maxLines = 1, textAlign = TextAlign.Center)
        }
    }
}
