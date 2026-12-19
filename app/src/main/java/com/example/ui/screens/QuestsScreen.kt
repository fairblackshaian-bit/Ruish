package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExploreOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.QuestEntity
import com.example.model.QUEST_CATEGORIES
import com.example.model.QuestDifficulty
import com.example.model.QuestStatus
import com.example.model.QuestType
import com.example.model.RECURRENCE_OPTIONS
import com.example.ui.components.ArcaneCard
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.GlowProgressBar
import com.example.ui.theme.LifeQuestTokens
import com.example.util.formatClockMs
import com.example.util.formatNum
import com.example.util.todayIso
import com.example.viewmodel.LifeQuestUiState

@Composable
fun QuestsScreen(
    state: LifeQuestUiState,
    openCreateDialogImmediately: Boolean = false,
    onConsumeOpenCreate: () -> Unit = {},
    onToggleComplete: (QuestEntity) -> Unit,
    onSaveQuest: (
        existingId: String?,
        title: String,
        desc: String,
        category: String,
        xp: Int,
        difficulty: QuestDifficulty,
        type: QuestType,
        durationMinutes: Int?,
        recurrence: String?,
        dateIso: String,
        startTime: String,
        endTime: String,
    ) -> Unit,
    onDeleteQuest: (String) -> Unit,
    onStartTimer: (QuestEntity) -> Unit,
    onPauseTimer: (QuestEntity) -> Unit,
    onCancelTimer: (QuestEntity) -> Unit,
) {
    val palette = LifeQuestTokens.palette
    val fmt = state.prefs.numeralFormat

    var selectedType by remember { mutableStateOf<String>("all") }
    var selectedDiff by remember { mutableStateOf<String>("all") }
    var showModal by remember(openCreateDialogImmediately) { mutableStateOf(openCreateDialogImmediately) }
    var editingQuest by remember { mutableStateOf<QuestEntity?>(null) }

    val filteredQuests = remember(state.quests, selectedType, selectedDiff) {
        state.quests.filter { q ->
            (selectedType == "all" || q.type == selectedType) &&
                (selectedDiff == "all" || q.difficulty == selectedDiff)
        }
    }

    val completedCount = state.quests.count { it.status == QuestStatus.COMPLETED.storageKey }
    val activeCount = state.quests.size - completedCount
    val xpInCurrentHundred = state.prefs.totalXpLifetime % 100
    val questLevel = (state.prefs.totalXpLifetime / 100) + 1

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Hero XP & Quest Summary Bento Card
            item {
                ArcaneCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("تالار مأموریت‌ها", style = MaterialTheme.typography.headlineSmall, color = palette.onSurface)
                            Text("وظایف روزانه را فتح کن و XP به دست آور", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                        }
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.surfaceHigh)
                                .border(1.dp, palette.borderAccent, CircleShape)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, tint = palette.primaryContainer, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${state.prefs.levelXp.formatNum(fmt)} XP",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.primary,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("پیشرفت سطح ${questLevel.formatNum(fmt)}", style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceVariant)
                        Text("${xpInCurrentHundred.formatNum(fmt)} / ${100.formatNum(fmt)} XP", style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    GlowProgressBar(
                        progress = xpInCurrentHundred / 100f,
                        fillColor = palette.secondary,
                        height = 10.dp,
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = palette.outlineVariant.copy(alpha = 0.35f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        QuestSummaryBox(state.quests.size.formatNum(fmt), "کل مأموریت‌ها", palette.onSurface, Modifier.weight(1f))
                        QuestSummaryBox(activeCount.formatNum(fmt), "در انتظار فتح", palette.primaryContainer, Modifier.weight(1f))
                        QuestSummaryBox(completedCount.formatNum(fmt), "تکمیل شده", palette.secondary, Modifier.weight(1f))
                    }
                }
            }

            // Type Filter Tabs
            item {
                val types = listOf("all" to "همه", "normal" to "عادی", "timed" to "زمان‌دار", "recurring" to "تکرارشونده")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    types.forEach { (key, label) ->
                        val isSelected = selectedType == key
                        Surface(
                            onClick = { selectedType = key },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) palette.primaryContainer else palette.surfaceLow,
                            border = if (isSelected) null else BorderStroke(1.dp, palette.borderAccent),
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("quest_type_$key"),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold),
                                color = if (isSelected) palette.onPrimary else palette.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }

            // Difficulty Filter Chips
            item {
                val diffs = listOf(
                    Triple("all", "همه سطوح", palette.primary),
                    Triple("easy", "آسان", palette.secondary),
                    Triple("medium", "متوسط", palette.primary),
                    Triple("hard", "سخت", palette.tertiaryContainer),
                    Triple("legendary", "افسانه‌ای", palette.primaryContainer),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    diffs.forEach { (key, label, accent) ->
                        val isSelected = selectedDiff == key
                        Surface(
                            onClick = { selectedDiff = key },
                            shape = CircleShape,
                            color = if (isSelected) accent.copy(alpha = 0.22f) else palette.surfaceLow,
                            border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, accent.copy(alpha = if (isSelected) 0.9f else 0.35f)),
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("quest_diff_$key"),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            // Quest List
            if (filteredQuests.isEmpty()) {
                item {
                    ArcaneCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.ExploreOff, contentDescription = null, tint = palette.onSurfaceVariant, modifier = Modifier.size(40.dp))
                            Text("هیچ مأموریتی با این فیلتر یافت نشد.", style = MaterialTheme.typography.bodyMedium, color = palette.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(filteredQuests, key = { it.id }) { q ->
                    QuestItemCard(
                        quest = q,
                        numeralFormat = fmt,
                        onToggleComplete = { onToggleComplete(q) },
                        onEdit = {
                            editingQuest = q
                            showModal = true
                        },
                        onDelete = { onDeleteQuest(q.id) },
                        onStartTimer = { onStartTimer(q) },
                        onPauseTimer = { onPauseTimer(q) },
                        onCancelTimer = { onCancelTimer(q) },
                    )
                }
            }
        }

        // FAB
        FloatingActionButton(
            onClick = {
                editingQuest = null
                showModal = true
            },
            containerColor = palette.primaryContainer,
            contentColor = palette.onPrimary,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("fab_create_quest"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "ساخت مأموریت جدید", modifier = Modifier.size(28.dp))
        }
    }

    if (showModal) {
        QuestEditorDialog(
            editing = editingQuest,
            onDismiss = {
                showModal = false
                editingQuest = null
                onConsumeOpenCreate()
            },
            onSave = { title, desc, cat, xp, diff, type, dur, rec, dateIso, start, end ->
                onSaveQuest(editingQuest?.id, title, desc, cat, xp, diff, type, dur, rec, dateIso, start, end)
                showModal = false
                editingQuest = null
                onConsumeOpenCreate()
            },
        )
    }
}

@Composable
private fun QuestSummaryBox(value: String, label: String, valueColor: Color, modifier: Modifier = Modifier) {
    val palette = LifeQuestTokens.palette
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(palette.surface)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = valueColor)
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceVariant, maxLines = 1)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestItemCard(
    quest: QuestEntity,
    numeralFormat: com.example.model.NumeralFormat,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onStartTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onCancelTimer: () -> Unit,
) {
    val palette = LifeQuestTokens.palette
    val isCompleted = quest.status == QuestStatus.COMPLETED.storageKey
    val isInProgress = quest.status == QuestStatus.IN_PROGRESS.storageKey || quest.timerRunning
    val diff = QuestDifficulty.fromKey(quest.difficulty)
    val type = QuestType.fromKey(quest.type)

    val statusText = when {
        isCompleted -> "تکمیل شده"
        isInProgress -> "در حال انجام"
        else -> "انجام نشده"
    }
    val statusColor = when {
        isCompleted -> palette.secondary
        isInProgress -> palette.primaryContainer
        else -> palette.onSurfaceVariant
    }

    ArcaneCard(
        modifier = Modifier.alpha(if (isCompleted) 0.72f else 1f),
        contentPadding = 14.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (type != QuestType.TIMED) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleComplete)
                        .testTag("quest_check_${quest.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (isCompleted) palette.secondary else Color.Transparent)
                            .border(2.dp, if (isCompleted) palette.secondary else palette.outline, RoundedCornerShape(7.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isCompleted) {
                            Icon(Icons.Filled.Check, contentDescription = "تکمیل", tint = palette.onSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.surfaceHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Filled.Timer,
                        contentDescription = null,
                        tint = if (isCompleted) palette.secondary else palette.primaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = quest.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        ),
                        color = if (isCompleted) palette.onSurfaceVariant else palette.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    DifficultyBadge(difficulty = diff)
                }

                if (quest.description.isNotBlank()) {
                    Text(quest.description, style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SmallTag("+${quest.xp.formatNum(numeralFormat)} XP", palette.secondary, palette.secondary.copy(alpha = 0.14f))
                    SmallTag(quest.category, palette.onSurfaceVariant, palette.surface)
                    SmallTag(
                        if (!quest.recurrence.isNullOrBlank()) "${type.labelFa} (${quest.recurrence})" else type.labelFa,
                        palette.onSurfaceVariant,
                        palette.surface,
                    )
                    SmallTag(statusText, statusColor, statusColor.copy(alpha = 0.14f))
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(onClick = onEdit, modifier = Modifier.testTag("quest_edit_${quest.id}")) {
                    Icon(Icons.Filled.Edit, contentDescription = "ویرایش", tint = palette.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.testTag("quest_delete_${quest.id}")) {
                    Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = palette.error.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                }
            }
        }

        // Timed Quest Inline Controls
        if (type == QuestType.TIMED && !isCompleted) {
            val remaining = quest.remainingSeconds ?: ((quest.durationMinutes ?: 30) * 60)
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = palette.outlineVariant.copy(alpha = 0.35f))
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "باقی‌مانده: ${formatClockMs(remaining, numeralFormat)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.primaryContainer,
                    )
                    Text(
                        text = "سپری‌شده: ${formatClockMs(quest.elapsedSeconds, numeralFormat)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onSurfaceVariant,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!quest.timerRunning) {
                        Button(
                            onClick = onStartTimer,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.primaryContainer, contentColor = palette.onPrimary),
                            modifier = Modifier.height(40.dp).minimumInteractiveComponentSize().testTag("quest_start_${quest.id}"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("شروع", style = MaterialTheme.typography.labelMedium)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onPauseTimer,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            border = BorderStroke(1.dp, palette.borderAccent),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.surfaceHigh, contentColor = palette.primary),
                            modifier = Modifier.height(40.dp).minimumInteractiveComponentSize().testTag("quest_pause_${quest.id}"),
                        ) {
                            Icon(Icons.Filled.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("توقف", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    if (quest.timerRunning || quest.elapsedSeconds > 0) {
                        Surface(
                            onClick = onCancelTimer,
                            shape = RoundedCornerShape(10.dp),
                            color = palette.errorContainer.copy(alpha = 0.45f),
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Text(
                                text = "لغو",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.error,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallTag(text: String, fg: Color, bg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = fg, maxLines = 1)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestEditorDialog(
    editing: QuestEntity?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        desc: String,
        category: String,
        xp: Int,
        difficulty: QuestDifficulty,
        type: QuestType,
        durationMinutes: Int?,
        recurrence: String?,
        dateIso: String,
        startTime: String,
        endTime: String,
    ) -> Unit,
) {
    val palette = LifeQuestTokens.palette
    var title by remember { mutableStateOf(editing?.title ?: "") }
    var desc by remember { mutableStateOf(editing?.description ?: "") }
    var category by remember { mutableStateOf(editing?.category ?: QUEST_CATEGORIES.first()) }
    var xpText by remember { mutableStateOf((editing?.xp ?: 50).toString()) }
    var difficulty by remember { mutableStateOf(QuestDifficulty.fromKey(editing?.difficulty ?: "medium")) }
    var type by remember { mutableStateOf(QuestType.fromKey(editing?.type ?: "normal")) }
    var durationText by remember { mutableStateOf((editing?.durationMinutes ?: 30).toString()) }
    var recurrence by remember { mutableStateOf(editing?.recurrence ?: RECURRENCE_OPTIONS.first()) }
    var startTime by remember { mutableStateOf(editing?.startTime ?: "") }
    var endTime by remember { mutableStateOf(editing?.endTime ?: "") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = palette.surfaceLowest,
        unfocusedContainerColor = palette.surfaceLowest,
        focusedBorderColor = palette.primaryContainer,
        unfocusedBorderColor = palette.outlineVariant,
        focusedTextColor = palette.onSurface,
        unfocusedTextColor = palette.onSurface,
    )

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        ArcaneCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            containerColor = palette.surfaceLow,
            cornerRadius = 18.dp,
            contentPadding = 18.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (editing != null) "ویرایش مأموریت" else "ساخت مأموریت جدید",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.primary,
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "بستن", tint = palette.onSurfaceVariant)
                }
            }
            HorizontalDivider(color = palette.outlineVariant.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("نام مأموریت *") },
                    placeholder = { Text("مثلاً: مطالعه زبان انگلیسی") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("input_quest_title"),
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("توضیحات") },
                    placeholder = { Text("جزئیات مأموریت...") },
                    minLines = 2,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("دسته‌بندی", style = MaterialTheme.typography.labelMedium, color = palette.onSurface)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    QUEST_CATEGORIES.forEach { cat ->
                        val sel = cat == category
                        Surface(
                            onClick = { category = cat },
                            shape = RoundedCornerShape(8.dp),
                            color = if (sel) palette.primaryContainer else palette.surfaceHigh,
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (sel) palette.onPrimary else palette.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                Text("درجه سختی", style = MaterialTheme.typography.labelMedium, color = palette.onSurface)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuestDifficulty.entries.forEach { d ->
                        val sel = d == difficulty
                        Surface(
                            onClick = {
                                difficulty = d
                                if (editing == null) xpText = d.defaultXp.toString()
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (sel) palette.primaryContainer else palette.surfaceHigh,
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Text(
                                text = d.labelFa,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (sel) palette.onPrimary else palette.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                Text("نوع مأموریت", style = MaterialTheme.typography.labelMedium, color = palette.onSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    QuestType.entries.forEach { t ->
                        val sel = t == type
                        Surface(
                            onClick = { type = t },
                            shape = RoundedCornerShape(8.dp),
                            color = if (sel) palette.primaryContainer else palette.surfaceHigh,
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                Text(t.labelFa, style = MaterialTheme.typography.labelMedium, color = if (sel) palette.onPrimary else palette.onSurfaceVariant)
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = xpText,
                        onValueChange = { xpText = it.filter(Char::isDigit) },
                        label = { Text("میزان XP *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f),
                    )
                    if (type == QuestType.TIMED) {
                        OutlinedTextField(
                            value = durationText,
                            onValueChange = { durationText = it.filter(Char::isDigit) },
                            label = { Text("مدت (دقیقه)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                if (type == QuestType.RECURRING) {
                    Text("بازه تکرار", style = MaterialTheme.typography.labelMedium, color = palette.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RECURRENCE_OPTIONS.forEach { opt ->
                            val sel = opt == recurrence
                            Surface(
                                onClick = { recurrence = opt },
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) palette.secondary.copy(alpha = 0.25f) else palette.surfaceHigh,
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Text(
                                    opt,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (sel) palette.secondary else palette.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("ساعت شروع") },
                        placeholder = { Text("18:00") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("ساعت پایان") },
                        placeholder = { Text("18:30") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(
                                    title,
                                    desc,
                                    category,
                                    xpText.toIntOrNull() ?: 50,
                                    difficulty,
                                    type,
                                    durationText.toIntOrNull() ?: 30,
                                    recurrence,
                                    editing?.dateIso ?: todayIso(),
                                    startTime,
                                    endTime,
                                )
                            }
                        },
                        enabled = title.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primaryContainer, contentColor = palette.onPrimary),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("btn_save_quest"),
                    ) {
                        Text("ذخیره مأموریت", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.borderAccent),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.surfaceHigh, contentColor = palette.onSurface),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text("انصراف", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
