package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.MoodType
import com.example.ui.components.ArcaneCard
import com.example.ui.components.GlowProgressBar
import com.example.ui.theme.LifeQuestTokens
import com.example.util.formatNum
import com.example.util.isoDaysAgo
import com.example.util.localizedDigits
import com.example.viewmodel.LifeQuestUiState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatsScreen(state: LifeQuestUiState) {
    val palette = LifeQuestTokens.palette
    val fmt = state.prefs.numeralFormat
    var isWeekly by remember { mutableStateOf(true) }

    val focusHoursText = String.format(Locale.US, "%.1f", state.prefs.focusMinutesTotal / 60f).localizedDigits(fmt)
    val streakMilestone = ((state.prefs.streakCurrent / 7) + 1) * 7
    val daysToMilestone = (streakMilestone - state.prefs.streakCurrent).coerceAtLeast(1)

    // Heatmap intensities derived from real completionLogs over last 28 days
    val logCountsByDay = remember(state.completionLogs) {
        state.completionLogs.groupingBy { it.dateIso }.eachCount()
    }
    val moodByDay = remember(state.moods) {
        state.moods.associateBy { it.dateIso }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Title & Period Toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("آمار و دستاوردها", style = MaterialTheme.typography.headlineMedium, color = palette.onSurface)
                        Text("گزارش پیشرفت قهرمان در مسیر مأموریت‌ها", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceLow)
                            .border(1.dp, palette.borderAccent, RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        PeriodChip("هفتگی", isWeekly, Modifier.testTag("stats_weekly")) { isWeekly = true }
                        PeriodChip("ماهانه", !isWeekly, Modifier.testTag("stats_monthly")) { isWeekly = false }
                    }
                }
            }

            // 2x2 KPI Grid
            item {
                val multiplier = if (isWeekly) 1f else 2.2f
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        StatKpiCard(
                            icon = Icons.Filled.AutoAwesome,
                            tint = palette.primaryContainer,
                            badge = if (isWeekly) "+${12.formatNum(fmt)}٪" else "+${28.formatNum(fmt)}٪",
                            badgeColor = palette.secondary,
                            value = state.prefs.totalXpLifetime.formatNum(fmt, withGrouping = true),
                            label = "مجموع XP کسب‌شده",
                            modifier = Modifier.weight(1f),
                        )
                        StatKpiCard(
                            icon = Icons.Filled.TaskAlt,
                            tint = palette.secondary,
                            badge = if (isWeekly) "+${8.formatNum(fmt)}٪" else "+${19.formatNum(fmt)}٪",
                            badgeColor = palette.secondary,
                            value = state.prefs.totalQuestsCompletedAllTime.formatNum(fmt),
                            label = "مأموریت‌های انجام‌شده",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        StatKpiCard(
                            icon = Icons.Filled.HourglassTop,
                            tint = palette.tertiary,
                            badge = "$focusHoursText ساعت",
                            badgeColor = palette.primaryContainer,
                            value = focusHoursText,
                            label = "ساعات تمرکز عمیق",
                            modifier = Modifier.weight(1f),
                        )
                        StatKpiCard(
                            icon = Icons.Filled.Shield,
                            tint = palette.primary,
                            badge = if (multiplier > 1f) "رتبه افسانه" else "رتبه طلایی",
                            badgeColor = palette.onSurfaceVariant,
                            value = state.prefs.level.formatNum(fmt),
                            label = "لول‌های کسب‌شده",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Special Streak & Records Card
            item {
                ArcaneCard(glowColor = palette.primaryContainer, contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.primaryContainer.copy(alpha = 0.2f))
                                    .border(1.dp, palette.primaryContainer.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = palette.primaryContainer, modifier = Modifier.size(28.dp))
                            }
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("${state.prefs.streakCurrent.formatNum(fmt)} روز", style = MaterialTheme.typography.headlineLarge, color = palette.primary)
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(palette.secondary.copy(alpha = 0.16f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                    ) {
                                        Text("فعال", style = MaterialTheme.typography.labelSmall, color = palette.secondary)
                                    }
                                }
                                Text("استریک فعلی (روزهای متوالی)", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                            }
                        }
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.surface)
                                .border(1.dp, palette.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.End,
                        ) {
                            Text("طولانی‌ترین رکورد", style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceVariant)
                            Text("${state.prefs.streakBest.formatNum(fmt)} روز", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.surface)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("پاداش رکورد بعدی: ${streakMilestone.formatNum(fmt)} روز", style = MaterialTheme.typography.labelMedium, color = palette.onSurface)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("+${200.formatNum(fmt)} XP", style = MaterialTheme.typography.labelMedium, color = palette.secondary)
                                Icon(Icons.Filled.Bolt, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(14.dp))
                            }
                        }
                        GlowProgressBar(
                            progress = state.prefs.streakCurrent.toFloat() / streakMilestone,
                            fillColor = palette.secondary,
                            height = 10.dp,
                        )
                        Text(
                            text = "فقط ${daysToMilestone.formatNum(fmt)} روز دیگر تا باز کردن صندوقچه پاداش!",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.onSurfaceVariant,
                        )
                    }
                }
            }

            // 28-Day Activity Heatmap
            item {
                ArcaneCard(containerColor = palette.surface) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("تقویم فعالیت روزانه", style = MaterialTheme.typography.headlineSmall, color = palette.onSurface)
                            Text("۲۸ روز گذشته", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("کم", style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceVariant)
                            HeatmapLegendSquare(palette.surfaceHighest)
                            HeatmapLegendSquare(palette.primaryContainer.copy(alpha = 0.35f))
                            HeatmapLegendSquare(palette.primaryContainer.copy(alpha = 0.7f))
                            HeatmapLegendSquare(palette.primaryContainer)
                            Text("زیاد", style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    val dayHeaders = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        dayHeaders.forEach { d ->
                            Text(
                                text = d,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    for (week in 0 until 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            for (col in 0 until 7) {
                                val daysAgo = 27 - (week * 7 + col)
                                val count = logCountsByDay[isoDaysAgo(daysAgo)] ?: 0
                                val isToday = daysAgo == 0
                                val color = when {
                                    count >= 6 -> palette.primaryContainer
                                    count >= 4 -> palette.primaryContainer.copy(alpha = 0.7f)
                                    count >= 1 -> palette.primaryContainer.copy(alpha = 0.35f)
                                    else -> palette.surfaceHighest
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(color)
                                        .then(if (isToday) Modifier.border(1.5.dp, palette.primary, RoundedCornerShape(6.dp)) else Modifier),
                                )
                            }
                        }
                    }
                }
            }

            // Weekly XP & Tasks Paired Bar Chart
            item {
                val labels = listOf("شنبه", "یک", "دو", "سه", "چهار", "پنج", "جمعه")
                val baseBars = remember(state.completionLogs, isWeekly) {
                    (0 until 7).map { i ->
                        val count = logCountsByDay[isoDaysAgo(6 - i)] ?: 0
                        val taskRatio = (count / 8f).coerceIn(0.15f, 1f)
                        val xpRatio = ((count * 1.15f) / 8f).coerceIn(0.2f, 1f)
                        xpRatio to taskRatio
                    }
                }
                ArcaneCard(containerColor = palette.surface) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = if (isWeekly) "نمودار پیشرفت هفتگی" else "روند پیشرفت ماهانه",
                                style = MaterialTheme.typography.headlineSmall,
                                color = palette.onSurface,
                            )
                            Text("میزان XP و مأموریت‌های روزانه", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LegendDot("XP", palette.primaryContainer)
                            LegendDot("مأموریت", palette.secondary)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().height(148.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        labels.forEachIndexed { idx, label ->
                            val (xpR, taskR) = baseBars[idx]
                            val isPeak = idx == 3
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                            ) {
                                Row(
                                    modifier = Modifier.height(118.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(10.dp)
                                            .height((112 * xpR).dp)
                                            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                            .background(palette.primaryContainer.copy(alpha = if (isPeak) 1f else 0.78f)),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(10.dp)
                                            .height((112 * taskR).dp)
                                            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                            .background(palette.secondary.copy(alpha = if (isPeak) 1f else 0.78f)),
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isPeak) palette.primary else palette.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = palette.outlineVariant.copy(alpha = 0.4f))
                }
            }

            // Mood vs Activity Correlation Chart (Private)
            item {
                val labels = listOf("شنبه", "یک", "دو", "سه", "چهار", "پنج", "جمعه")
                ArcaneCard(containerColor = palette.surface) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("نمودار تغییرات حال روزانه و ارتباط با فعالیت", style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                            Text("روند حال روزانه در کنار مأموریت‌های تکمیل‌شده", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                        }
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.primaryContainer.copy(alpha = 0.16f))
                                .border(1.dp, palette.primaryContainer.copy(alpha = 0.4f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = palette.primary, modifier = Modifier.size(13.dp))
                            Text("خصوصی", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.surfaceLow)
                            .border(1.dp, palette.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        LegendDot("عالی", palette.secondary)
                        LegendDot("خوب", palette.primaryContainer)
                        LegendDot("معمولی", palette.onSurfaceVariant)
                        LegendDot("خسته", palette.tertiaryContainer)
                        LegendDot("روز سختی دارم", palette.error)
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        labels.forEachIndexed { idx, label ->
                            val iso = isoDaysAgo(6 - idx)
                            val count = logCountsByDay[iso] ?: 1
                            val mood = MoodType.fromKey(moodByDay[iso]?.moodKey ?: "good")
                            val moodColor = when (mood) {
                                MoodType.GREAT -> palette.secondary
                                MoodType.GOOD -> palette.primaryContainer
                                MoodType.NEUTRAL -> palette.onSurfaceVariant
                                MoodType.TIRED -> palette.tertiaryContainer
                                MoodType.HARD_DAY -> palette.error
                            }
                            val ratio = (count / 8f).coerceIn(0.18f, 1f)
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                            ) {
                                Text(count.formatNum(fmt), style = MaterialTheme.typography.labelSmall, color = palette.secondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(moodColor))
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(12.dp)
                                        .height((92 * ratio).dp)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(palette.secondary.copy(alpha = 0.35f + 0.65f * ratio)),
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(label, style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceVariant)
                            }
                        }
                    }

                    HorizontalDivider(color = palette.outlineVariant.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.surfaceLow)
                            .border(1.dp, palette.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.VisibilityOff, contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
                        Text(
                            text = "اطلاعات این بخش کاملاً خصوصی است و فقط برای شما نمایش داده می‌شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.onSurfaceVariant,
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun PeriodChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val palette = LifeQuestTokens.palette
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) palette.surfaceHigh else Color.Transparent,
        modifier = modifier.minimumInteractiveComponentSize(),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) palette.primary else palette.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun StatKpiCard(
    icon: ImageVector,
    tint: Color,
    badge: String,
    badgeColor: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val palette = LifeQuestTokens.palette
    ArcaneCard(modifier = modifier, containerColor = palette.surface, contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(badge, style = MaterialTheme.typography.labelSmall, color = badgeColor)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = palette.onSurface)
        Text(label, style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
private fun HeatmapLegendSquare(color: Color) {
    Box(modifier = Modifier.size(11.dp).clip(RoundedCornerShape(3.dp)).background(color))
}

@Composable
private fun LegendDot(label: String, color: Color) {
    val palette = LifeQuestTokens.palette
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceVariant)
    }
}
