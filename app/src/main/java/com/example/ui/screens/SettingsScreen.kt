package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.AppThemeId
import com.example.model.NumeralFormat
import com.example.ui.components.ArcaneCard
import com.example.ui.components.GlowProgressBar
import com.example.ui.theme.LifeQuestTokens
import com.example.util.formatJalaliShortFromMillis
import com.example.util.formatNum
import com.example.viewmodel.LifeQuestUiState
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    state: LifeQuestUiState,
    onSelectTheme: (AppThemeId) -> Unit,
    onSetNumerals: (NumeralFormat) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleDueReminders: (Boolean) -> Unit,
    onOfflineSave: () -> Unit,
    onExportJson: suspend () -> String,
    onRestoreJson: (String, (Boolean) -> Unit) -> Unit,
) {
    val palette = LifeQuestTokens.palette
    val fmt = state.prefs.numeralFormat
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showRestoreDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("تنظیمات قلمرو", style = MaterialTheme.typography.headlineLarge, color = palette.onSurface)
                        Text("شخصی‌سازی تم‌های جادویی، یادآورها و پشتیبان‌گیری", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.surfaceHigh)
                            .border(1.dp, palette.borderAccent, CircleShape)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Text("نسخه ۲.۴.۰", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                    }
                }
            }

            // Section 1: Theme Switcher + Live Preview
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Palette, contentDescription = null, tint = palette.primaryContainer, modifier = Modifier.size(20.dp))
                            Text("انتخاب تم رنگی", style = MaterialTheme.typography.headlineSmall, color = palette.primary)
                        }
                        Text("پیش‌نمایش زنده", style = MaterialTheme.typography.labelSmall, color = palette.secondary)
                    }

                    // Live preview card
                    ArcaneCard(containerColor = palette.surface, glowColor = palette.primaryContainer) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.secondary.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(20.dp))
                                }
                                Column {
                                    Text("مأموریت روزانه: مطالعه عمیق", style = MaterialTheme.typography.labelLarge, color = palette.onSurface)
                                    Text("+${75.formatNum(fmt)} امتیاز تجربه (XP)", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(palette.secondary.copy(alpha = 0.16f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text("فعال", style = MaterialTheme.typography.labelSmall, color = palette.secondary)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        GlowProgressBar(progress = 0.75f, fillColor = palette.secondary, height = 10.dp)
                    }

                    // 4 Theme Cards
                    val themes = listOf(
                        Triple(AppThemeId.ROYAL_PURPLE, Color(0xFF373246), Color(0xFFF5C451)),
                        Triple(AppThemeId.EMERALD, Color(0xFF4EDEA3), Color(0xFFF5C451)),
                        Triple(AppThemeId.CRIMSON, Color(0xFFFF8F9B), Color(0xFFF5C451)),
                        Triple(AppThemeId.MIDNIGHT, Color(0xFF6BCBFF), Color(0xFFF5C451)),
                    )
                    themes.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { (themeId, dot1, dot2) ->
                                val isActive = state.prefs.selectedTheme == themeId
                                ArcaneCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onSelectTheme(themeId) }
                                        .testTag("theme_${themeId.storageKey}"),
                                    containerColor = if (isActive) palette.surface else palette.surfaceLow,
                                    borderColor = if (isActive) palette.secondary else palette.outlineVariant.copy(alpha = 0.45f),
                                    borderWidth = if (isActive) 2.dp else 1.dp,
                                    glowColor = if (isActive) palette.secondary else null,
                                    contentPadding = 14.dp,
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(dot1).border(1.dp, palette.outline, CircleShape))
                                            Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(dot2))
                                        }
                                        if (isActive) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = "انتخاب‌شده", tint = palette.secondary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(themeId.labelFa, style = MaterialTheme.typography.labelLarge, color = palette.onSurface)
                                    Text(themeId.subtitleFa, style = MaterialTheme.typography.bodySmall, color = if (isActive) palette.secondary else palette.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Smart Reminders
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = palette.primaryContainer, modifier = Modifier.size(20.dp))
                        Text("یادآور هوشمند", style = MaterialTheme.typography.headlineSmall, color = palette.primary)
                    }
                    ArcaneCard(containerColor = palette.surface, contentPadding = 4.dp) {
                        SettingsSwitchRow(
                            title = "اعلان‌های واقعی موبایل",
                            subtitle = "دریافت هشدارهای سیستمی برای رویدادها",
                            checked = state.prefs.notificationsEnabled,
                            onCheckedChange = onToggleNotifications,
                        )
                        HorizontalDivider(color = palette.outlineVariant.copy(alpha = 0.35f), modifier = Modifier.padding(horizontal = 12.dp))
                        SettingsSwitchRow(
                            title = "یادآور مأموریت‌های نزدیک به موعد",
                            subtitle = "اطلاع‌رسانی خودکار برای مأموریت‌های تکرارشونده",
                            checked = state.prefs.dueRemindersEnabled,
                            onCheckedChange = onToggleDueReminders,
                        )
                        HorizontalDivider(color = palette.outlineVariant.copy(alpha = 0.35f), modifier = Modifier.padding(horizontal = 12.dp))
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text("ساعات سکوت", style = MaterialTheme.typography.labelLarge, color = palette.onSurface)
                                    Text("توقف اعلان‌ها در زمان استراحت شبانه", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                                }
                                Icon(Icons.Filled.Bedtime, contentDescription = null, tint = palette.onSurfaceVariant)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                QuietTimeBox("از ساعت", state.prefs.quietStart, Modifier.weight(1f))
                                QuietTimeBox("تا ساعت", state.prefs.quietEnd, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Section 3: Personalization & UX
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = palette.primaryContainer, modifier = Modifier.size(20.dp))
                        Text("شخصی‌سازی و تجربه کاربری", style = MaterialTheme.typography.headlineSmall, color = palette.primary)
                    }
                    ArcaneCard(containerColor = palette.surface, contentPadding = 4.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("نمایش اعداد", style = MaterialTheme.typography.labelLarge, color = palette.onSurface)
                                Text("انتخاب فرمت ارقام در تایمر و آمار", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.surfaceLowest)
                                    .border(1.dp, palette.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                listOf(NumeralFormat.PERSIAN to "فارسی", NumeralFormat.ENGLISH to "انگلیسی").forEach { (nf, label) ->
                                    val sel = state.prefs.numeralFormat == nf
                                    Surface(
                                        onClick = { onSetNumerals(nf) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (sel) palette.primaryContainer else Color.Transparent,
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("numeral_${nf.storageKey}"),
                                    ) {
                                        Text(
                                            label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (sel) palette.onPrimary else palette.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = palette.outlineVariant.copy(alpha = 0.35f), modifier = Modifier.padding(horizontal = 12.dp))
                        SettingsSwitchRow(
                            title = "افکت صوتی Level Up و Achievement",
                            subtitle = "پخش صدای پیروزی هنگام ارتقای سطح",
                            checked = state.prefs.soundEnabled,
                            onCheckedChange = onToggleSound,
                        )
                        HorizontalDivider(color = palette.outlineVariant.copy(alpha = 0.35f), modifier = Modifier.padding(horizontal = 12.dp))
                        SettingsSwitchRow(
                            title = "کاهش انیمیشن‌ها",
                            subtitle = "بهینه‌سازی مصرف باتری و حرکت‌های کمتر",
                            checked = state.prefs.reducedMotion,
                            onCheckedChange = onToggleReducedMotion,
                        )
                    }
                }
            }

            // Section 4: Backup & Offline Mode
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.CloudSync, contentDescription = null, tint = palette.primaryContainer, modifier = Modifier.size(20.dp))
                        Text("پشتیبان‌گیری و حالت آفلاین", style = MaterialTheme.typography.headlineSmall, color = palette.primary)
                    }
                    ArcaneCard(containerColor = palette.surface, contentPadding = 16.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.surfaceLow)
                                .border(1.dp, palette.secondary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(palette.secondary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.OfflinePin, contentDescription = null, tint = palette.secondary)
                            }
                            Column {
                                Text("ذخیره آفلاین پایدار روی دستگاه", style = MaterialTheme.typography.labelLarge, color = palette.onSurface)
                                Text(
                                    text = "فعال • آخرین ذخیره: ${formatJalaliShortFromMillis(state.prefs.lastSyncMillis, fmt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.secondary,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onOfflineSave,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.primaryContainer, contentColor = palette.onPrimary),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ثبت و ذخیره محلی اطلاعات", style = MaterialTheme.typography.labelLarge)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        val json = onExportJson()
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "Life Quest Backup JSON")
                                            putExtra(Intent.EXTRA_TEXT, json)
                                        }
                                        context.startActivity(Intent.createChooser(share, "خروجی پشتیبان"))
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, palette.outlineVariant),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.surfaceHigh, contentColor = palette.onSurface),
                                modifier = Modifier.weight(1f).height(46.dp).testTag("btn_export_json"),
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("خروجی (Export)", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { showRestoreDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, palette.outlineVariant),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.surfaceHigh, contentColor = palette.onSurface),
                                modifier = Modifier.weight(1f).height(46.dp).testTag("btn_restore_json"),
                            ) {
                                Icon(Icons.Filled.Restore, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("بازیابی (Restore)", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showRestoreDialog) {
        var jsonInput by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showRestoreDialog = false }) {
            ArcaneCard(containerColor = palette.surfaceLow, contentPadding = 20.dp) {
                Text("بازیابی اطلاعات (JSON)", style = MaterialTheme.typography.headlineSmall, color = palette.primary)
                Spacer(modifier = Modifier.height(8.dp))
                Text("محتوای فایل پشتیبان JSON را در کادر زیر وارد کنید:", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    minLines = 4,
                    maxLines = 8,
                    placeholder = { Text("{\"app\": \"LIFE QUEST\", ...}") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        onRestoreJson(jsonInput) { ok ->
                            if (ok) showRestoreDialog = false
                        }
                    },
                    enabled = jsonInput.isNotBlank(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primaryContainer, contentColor = palette.onPrimary),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text("شروع بازیابی", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = LifeQuestTokens.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = palette.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onSurface,
                checkedTrackColor = palette.secondary,
                uncheckedThumbColor = palette.onSurfaceVariant,
                uncheckedTrackColor = palette.surfaceHighest,
            ),
        )
    }
}

@Composable
private fun QuietTimeBox(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = LifeQuestTokens.palette
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(palette.surfaceLowest)
            .border(1.dp, palette.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.primary)
    }
}
