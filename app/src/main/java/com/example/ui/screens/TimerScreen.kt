package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.FocusPreset
import com.example.ui.components.ArcaneCard
import com.example.ui.components.iconVectorFor
import com.example.ui.theme.LifeQuestTokens
import com.example.util.formatClockHms
import com.example.util.formatDurationLabelFa
import com.example.viewmodel.LifeQuestUiState

@Composable
fun TimerScreen(
    state: LifeQuestUiState,
    onToggleTimer: () -> Unit,
    onCancelTimer: () -> Unit,
    onSelectPreset: (FocusPreset) -> Unit,
    onCreateCustomTimer: (String, Int, Int) -> Unit,
    onDeleteCustomTimer: (String) -> Unit,
    onDismissCompletion: () -> Unit,
) {
    val palette = LifeQuestTokens.palette
    val fmt = state.prefs.numeralFormat
    val ft = state.focusTimer
    val rawProgress = if (ft.totalSeconds > 0) ft.remainingSeconds.toFloat() / ft.totalSeconds else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 300),
        label = "timer_ring",
    )

    var showCreateModal by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Header & Independence Badge
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("تایمر تمرکز جادویی", style = MaterialTheme.typography.headlineSmall, color = palette.onSurface)
                        Text("زمان‌بندی آزاد و مستقل از مأموریت‌ها", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                    }
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.surfaceHigh)
                            .border(1.dp, palette.borderAccent, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(14.dp))
                        Text("حالت مستقل", style = MaterialTheme.typography.labelSmall, color = palette.secondary)
                    }
                }
            }

            // Arcane Circle Timer Card
            item {
                ArcaneCard(
                    containerColor = palette.surface,
                    borderColor = palette.outlineVariant.copy(alpha = 0.65f),
                    contentPadding = 22.dp,
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(palette.surfaceHigh)
                                    .border(1.dp, palette.borderAccent, CircleShape)
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                            ) {
                                Text(ft.name, style = MaterialTheme.typography.labelMedium, color = palette.primary)
                            }

                            Box(
                                modifier = Modifier.size(232.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                val trackColor = palette.surfaceHigh
                                val arcColor = palette.primaryContainer
                                val dashColor = palette.outlineVariant.copy(alpha = 0.5f)
                                val auraPrimary = palette.primaryContainer.copy(alpha = 0.08f)
                                val auraSecondary = palette.secondary.copy(alpha = 0.06f)

                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val diameter = size.minDimension
                                    val center = Offset(size.width / 2f, size.height / 2f)
                                    // Subtle inner radial aura
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(auraPrimary, auraSecondary, Color.Transparent),
                                            center = center,
                                            radius = diameter / 2f,
                                        ),
                                        radius = diameter / 2f,
                                        center = center,
                                    )
                                    // Outer dashed ring
                                    drawCircle(
                                        color = dashColor,
                                        radius = diameter * 0.48f,
                                        center = center,
                                        style = Stroke(
                                            width = 1.5.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 14f), 0f),
                                        ),
                                    )
                                    val ringRadius = diameter * 0.42f
                                    val strokeWidth = 10.dp.toPx()
                                    val topLeft = Offset(center.x - ringRadius, center.y - ringRadius)
                                    val arcSize = Size(ringRadius * 2f, ringRadius * 2f)

                                    // Track circle
                                    drawArc(
                                        color = trackColor,
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeWidth),
                                    )
                                    // Soft glow behind arc
                                    drawArc(
                                        color = arcColor.copy(alpha = 0.25f),
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedProgress,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeWidth + 6.dp.toPx(), cap = StrokeCap.Round),
                                    )
                                    // Main progress arc
                                    drawArc(
                                        color = arcColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedProgress,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = formatClockHms(ft.remainingSeconds, fmt),
                                        style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = palette.onSurface,
                                        modifier = Modifier.testTag("focus_timer_display"),
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = when {
                                            ft.isRunning -> "در حال تمرکز..."
                                            ft.isPaused -> "متوقف شده"
                                            else -> "آماده برای شروع"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.onSurfaceVariant,
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Button(
                                    onClick = onToggleTimer,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.primaryContainer,
                                        contentColor = palette.onPrimary,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("btn_focus_toggle"),
                                ) {
                                    Icon(
                                        imageVector = if (ft.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            ft.isRunning -> "توقف موقت"
                                            ft.isPaused -> "ادامه"
                                            else -> "شروع"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }

                                OutlinedButton(
                                    onClick = onCancelTimer,
                                    enabled = ft.isRunning || ft.isPaused,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, palette.borderAccent),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = palette.surfaceHigh,
                                        contentColor = palette.onSurfaceVariant,
                                        disabledContainerColor = palette.surfaceHigh.copy(alpha = 0.4f),
                                        disabledContentColor = palette.onSurfaceVariant.copy(alpha = 0.4f),
                                    ),
                                    modifier = Modifier.height(50.dp).testTag("btn_focus_cancel"),
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("لغو", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // Presets header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("تایمرهای آماده و ذخیره‌شده", style = MaterialTheme.typography.headlineSmall, color = palette.onSurface)
                    Surface(
                        onClick = { showCreateModal = true },
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surfaceHigh,
                        border = BorderStroke(1.dp, palette.primaryContainer.copy(alpha = 0.55f)),
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_open_create_timer"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
                            Text("ساخت تایمر", style = MaterialTheme.typography.labelMedium, color = palette.primary)
                        }
                    }
                }
            }

            // 2-Column Presets Grid
            val presets = state.allFocusPresets
            val chunked = presets.chunked(2)
            items(chunked.size) { rowIdx ->
                val pair = chunked[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { preset ->
                        val isActive = ft.activeId == preset.id
                        ArcaneCard(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectPreset(preset) }
                                .testTag("timer_preset_${preset.id}"),
                            containerColor = if (isActive) palette.surfaceHigh else palette.surface,
                            borderColor = if (isActive) palette.primaryContainer else palette.outlineVariant.copy(alpha = 0.5f),
                            borderWidth = if (isActive) 1.5.dp else 1.dp,
                            glowColor = if (isActive) palette.primaryContainer else null,
                            contentPadding = 12.dp,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = iconVectorFor(preset.iconName),
                                    contentDescription = preset.name,
                                    tint = if (isActive) palette.primary else palette.secondary,
                                    modifier = Modifier.size(22.dp),
                                )
                                if (preset.isCustom) {
                                    IconButton(
                                        onClick = { onDeleteCustomTimer(preset.id) },
                                        modifier = Modifier.size(32.dp).minimumInteractiveComponentSize(),
                                    ) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "حذف تایمر",
                                            tint = palette.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isActive) palette.primary else palette.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = formatDurationLabelFa(preset.seconds, fmt),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showCreateModal) {
        CreateCustomTimerDialog(
            onDismiss = { showCreateModal = false },
            onSave = { name, h, m ->
                onCreateCustomTimer(name, h, m)
                showCreateModal = false
            },
        )
    }

    if (ft.showCompletionModal) {
        Dialog(onDismissRequest = onDismissCompletion) {
            ArcaneCard(
                containerColor = palette.surface,
                borderColor = palette.primaryContainer.copy(alpha = 0.7f),
                glowColor = palette.primaryContainer,
                contentPadding = 22.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(palette.secondary.copy(alpha = 0.16f))
                            .border(1.5.dp, palette.secondary, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Verified, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(34.dp))
                    }
                    Text("زمان تمرکز به پایان رسید!", style = MaterialTheme.typography.headlineMedium, color = palette.primary, textAlign = TextAlign.Center)
                    Text("تایمر: ${ft.completedTimerName}", style = MaterialTheme.typography.labelLarge, color = palette.secondary)
                    Text(
                        text = "آفرین قهرمان! این جلسه تمرکز با موفقیت کامل شد.\n(این تایمر کاملاً مستقل از مأموریت‌هاست و تأثیری بر XP مأموریت‌ها ندارد)",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Button(
                        onClick = onDismissCompletion,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primaryContainer, contentColor = palette.onPrimary),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("بسیار عالی", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateCustomTimerDialog(
    onDismiss: () -> Unit,
    onSave: (String, Int, Int) -> Unit,
) {
    val palette = LifeQuestTokens.palette
    var name by remember { mutableStateOf("") }
    var hoursText by remember { mutableStateOf("0") }
    var minutesText by remember { mutableStateOf("20") }
    var showError by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = palette.surfaceLowest,
        unfocusedContainerColor = palette.surfaceLowest,
        focusedBorderColor = palette.primaryContainer,
        unfocusedBorderColor = palette.surfaceHigh,
        focusedTextColor = palette.onSurface,
        unfocusedTextColor = palette.onSurface,
    )

    Dialog(onDismissRequest = onDismiss) {
        ArcaneCard(containerColor = palette.surface, contentPadding = 20.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.HourglassTop, contentDescription = null, tint = palette.primary)
                    Text("ساخت تایمر جدید", style = MaterialTheme.typography.headlineSmall, color = palette.primary)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "بستن", tint = palette.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; showError = false },
                label = { Text("نام تایمر") },
                placeholder = { Text("مثلاً: مدیتیشن شبانه") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = hoursText,
                    onValueChange = { hoursText = it.filter(Char::isDigit).take(2); showError = false },
                    label = { Text("ساعت") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = minutesText,
                    onValueChange = { minutesText = it.filter(Char::isDigit).take(2); showError = false },
                    label = { Text("دقیقه") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f),
                )
            }
            if (showError) {
                Spacer(modifier = Modifier.height(6.dp))
                Text("لطفاً نام و حداقل ۱ دقیقه زمان وارد کنید.", style = MaterialTheme.typography.bodySmall, color = palette.error)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val h = hoursText.toIntOrNull() ?: 0
                    val m = minutesText.toIntOrNull() ?: 0
                    if (name.isBlank() || (h * 60 + m) < 1) {
                        showError = true
                    } else {
                        onSave(name, h, m)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.primaryContainer, contentColor = palette.onPrimary),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text("ذخیره در لیست", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
