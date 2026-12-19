package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.AchievementItem
import com.example.model.DEFAULT_EQUIPMENT
import com.example.model.HeroRank
import com.example.ui.components.ArcaneCard
import com.example.ui.components.GlowProgressBar
import com.example.ui.components.HeroAvatarImage
import com.example.ui.components.iconVectorFor
import com.example.ui.theme.LifeQuestTokens
import com.example.util.formatNum
import com.example.viewmodel.LifeQuestUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    state: LifeQuestUiState,
    onEquipOrBuy: (String, String, Int) -> Unit,
    onUpdateHeroName: (String) -> Unit,
) {
    val palette = LifeQuestTokens.palette
    val fmt = state.prefs.numeralFormat
    val currentRank = HeroRank.forLevel(state.prefs.level)
    var filterStatus by remember { mutableStateOf("all") }
    var showEditName by remember { mutableStateOf(false) }

    val achievements = remember(state.prefs.level, state.prefs.streakBest, state.prefs.totalQuestsCompletedAllTime, state.prefs.focusMinutesTotal) {
        listOf(
            AchievementItem("a1", "First Step", "اولین مأموریت تکمیل‌شده", 50, "footprint", true, "۱۴۰۳/۰۸/۱۲"),
            AchievementItem("a2", "Consistent", "۷ روز استمرار", 100, "calendar_month", state.prefs.streakBest >= 7, "۱۴۰۳/۰۸/۱۹"),
            AchievementItem("a3", "Focus Master", "۱۰ ساعت تمرکز", 150, "hourglass_top", state.prefs.focusMinutesTotal >= 600, "۱۴۰۳/۰۹/۰۲"),
            AchievementItem("a4", "Early Bird", "تکمیل مأموریت در ساعات اولیه روز", 120, "wb_twilight", false, null),
            AchievementItem("a5", "Night Owl", "تکمیل مأموریت در ساعات شب", 120, "dark_mode", false, null),
            AchievementItem("a6", "Warrior", "۳۰ روز استمرار", 300, "swords", state.prefs.streakBest >= 30, null),
            AchievementItem("a7", "Legendary", "رسیدن به سطح ۱۰", 250, "crown", state.prefs.level >= 10, "۱۴۰۳/۰۹/۱۵"),
            AchievementItem("a8", "Quest Hunter", "تکمیل ۱۰۰ مأموریت", 200, "target", state.prefs.totalQuestsCompletedAllTime >= 100, "۱۴۰۳/۰۹/۲۸"),
        )
    }

    val filteredAchievements = achievements.filter {
        when (filterStatus) {
            "unlocked" -> it.isUnlocked
            "locked" -> !it.isUnlocked
            else -> true
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Hero Profile Card
            item {
                ArcaneCard(containerColor = palette.surface, contentPadding = 18.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(contentAlignment = Alignment.BottomStart) {
                            HeroAvatarImage(
                                size = 96.dp,
                                goldFrame = state.prefs.equippedEquipmentId == "eq_gold_frame" || state.prefs.equippedEquipmentId == "eq_focus_crest",
                            )
                            Surface(
                                onClick = { showEditName = true },
                                shape = CircleShape,
                                color = palette.primaryContainer,
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(34.dp)
                                    .testTag("profile_edit_name_btn"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Edit, contentDescription = "ویرایش نام", tint = palette.onPrimary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(state.prefs.heroName, style = MaterialTheme.typography.headlineMedium, color = palette.onSurface)
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(palette.primaryContainer.copy(alpha = 0.2f))
                                    .border(1.dp, palette.primaryContainer.copy(alpha = 0.45f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                            ) {
                                Text("سطح ${state.prefs.level.formatNum(fmt)}", style = MaterialTheme.typography.labelSmall, color = palette.primaryContainer)
                            }
                        }

                        // Rank progression pills
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("لقب فعلی:", style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                            HeroRank.entries.forEach { rank ->
                                val isCur = rank == currentRank
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (isCur) palette.primaryContainer else palette.surfaceHigh)
                                        .padding(horizontal = 10.dp, vertical = 3.dp),
                                ) {
                                    Text(
                                        text = rank.labelFa,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isCur) palette.onPrimary else palette.onSurfaceVariant.copy(alpha = 0.65f),
                                    )
                                }
                            }
                        }

                        // XP Progress Bar
                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(16.dp))
                                    Text("پیشرفت تا سطح ${(state.prefs.level + 1).formatNum(fmt)}", style = MaterialTheme.typography.labelMedium, color = palette.secondary)
                                }
                                Text(
                                    text = "${state.prefs.levelXp.formatNum(fmt, true)} / ${state.prefs.maxLevelXp.formatNum(fmt, true)} XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.onSurfaceVariant,
                                )
                            }
                            val pct = if (state.prefs.maxLevelXp > 0) state.prefs.levelXp.toFloat() / state.prefs.maxLevelXp else 0f
                            GlowProgressBar(progress = pct, fillColor = palette.secondary, height = 10.dp)
                        }
                    }
                }
            }

            // Hero Stats Summary (3 cols)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Analytics, contentDescription = null, tint = palette.primary, modifier = Modifier.size(20.dp))
                        Text("خلاصه آمار قهرمان", style = MaterialTheme.typography.headlineSmall, color = palette.primary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ProfileStatTile(Icons.Filled.TaskAlt, palette.secondary, state.prefs.totalQuestsCompletedAllTime.formatNum(fmt), "مجموع مأموریت‌ها", Modifier.weight(1f))
                        ProfileStatTile(Icons.Filled.AutoAwesome, palette.primaryContainer, state.prefs.totalXpLifetime.formatNum(fmt, true), "مجموع XP", Modifier.weight(1f))
                        ProfileStatTile(Icons.Filled.LocalFireDepartment, palette.tertiaryContainer, "${state.prefs.streakBest.formatNum(fmt)} روز", "طولانی‌ترین استریک", Modifier.weight(1f))
                    }
                }
            }

            // Cosmetic Equipment & Loadout
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = palette.primary, modifier = Modifier.size(20.dp))
                            Text("تجهیزات ظاهری", style = MaterialTheme.typography.headlineSmall, color = palette.primary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = palette.primaryContainer, modifier = Modifier.size(16.dp))
                            Text("${state.prefs.coins.formatNum(fmt)} سکه", style = MaterialTheme.typography.labelMedium, color = palette.primaryContainer)
                        }
                    }

                    DEFAULT_EQUIPMENT.forEach { eq ->
                        val isOwned = state.prefs.ownedEquipmentIds.contains(eq.id)
                        val isEquipped = state.prefs.equippedEquipmentId == eq.id
                        ArcaneCard(
                            containerColor = palette.surface,
                            borderColor = if (isEquipped) palette.primaryContainer.copy(alpha = 0.7f) else palette.borderAccent,
                            glowColor = if (isEquipped) palette.primaryContainer else null,
                            contentPadding = 14.dp,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isEquipped) palette.primaryContainer.copy(alpha = 0.2f) else palette.surfaceHigh),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(iconVectorFor(eq.iconName), contentDescription = null, tint = if (isEquipped) palette.primaryContainer else palette.onSurface, modifier = Modifier.size(22.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(eq.title, style = MaterialTheme.typography.labelLarge, color = palette.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(if (isEquipped) palette.secondary.copy(alpha = 0.16f) else palette.surfaceHigh)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                            ) {
                                                Text(
                                                    text = when {
                                                        isEquipped -> "تجهیزشده"
                                                        isOwned -> "در اختیار"
                                                        else -> "${eq.priceCoins.formatNum(fmt)} سکه"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = when {
                                                        isEquipped -> palette.secondary
                                                        isOwned -> palette.onSurfaceVariant
                                                        else -> palette.primaryContainer
                                                    },
                                                )
                                            }
                                        }
                                        Text(eq.description, style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                if (isEquipped) {
                                    OutlinedButton(
                                        onClick = {},
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, palette.primaryContainer.copy(alpha = 0.4f)),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.height(40.dp).minimumInteractiveComponentSize(),
                                    ) {
                                        Text("انتخاب‌شده", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                                    }
                                } else {
                                    Button(
                                        onClick = { onEquipOrBuy(eq.id, eq.title, eq.priceCoins) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isOwned) palette.surfaceHigh else palette.primaryContainer,
                                            contentColor = if (isOwned) palette.onSurface else palette.onPrimary,
                                        ),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        modifier = Modifier.height(40.dp).minimumInteractiveComponentSize(),
                                    ) {
                                        Text(if (isOwned) "انتخاب" else "خرید", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Achievements Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.primary, modifier = Modifier.size(20.dp))
                        Text("دستاوردها", style = MaterialTheme.typography.headlineSmall, color = palette.primary)
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.surfaceLow)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        listOf("all" to "همه", "unlocked" to "بازشده", "locked" to "قفل‌شده").forEach { (key, label) ->
                            val sel = filterStatus == key
                            Surface(
                                onClick = { filterStatus = key },
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) palette.primaryContainer else Color.Transparent,
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (sel) palette.onPrimary else palette.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }

            val achChunked = filteredAchievements.chunked(2)
            items(achChunked.size) { rowIdx ->
                val pair = achChunked[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pair.forEach { ach ->
                        ArcaneCard(
                            modifier = Modifier.weight(1f).alpha(if (ach.isUnlocked) 1f else 0.7f),
                            containerColor = if (ach.isUnlocked) palette.surface else palette.surfaceLow,
                            borderColor = if (ach.isUnlocked) palette.borderAccent else palette.onSurface.copy(alpha = 0.08f),
                            contentPadding = 12.dp,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (ach.isUnlocked) palette.secondary.copy(alpha = 0.16f) else palette.surfaceHigh),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        iconVectorFor(ach.iconName),
                                        contentDescription = ach.title,
                                        tint = if (ach.isUnlocked) palette.secondary else palette.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (ach.isUnlocked) palette.secondary.copy(alpha = 0.16f) else palette.surfaceHigh)
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        "+${ach.xpReward.formatNum(fmt)} XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (ach.isUnlocked) palette.secondary else palette.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(ach.title, style = MaterialTheme.typography.labelLarge, color = if (ach.isUnlocked) palette.onSurface else palette.onSurfaceVariant, maxLines = 1)
                            Text(ach.description, style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant, maxLines = 2, modifier = Modifier.height(34.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Icon(
                                        if (ach.isUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = if (ach.isUnlocked) palette.secondary else palette.onSurfaceVariant.copy(alpha = 0.7f),
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        if (ach.isUnlocked) "بازشده" else "قفل‌شده",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (ach.isUnlocked) palette.secondary else palette.onSurfaceVariant.copy(alpha = 0.7f),
                                    )
                                }
                                Text(ach.unlockedDateFa ?: "—", style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceVariant.copy(alpha = 0.6f))
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showEditName) {
        var newName by remember { mutableStateOf(state.prefs.heroName) }
        Dialog(onDismissRequest = { showEditName = false }) {
            ArcaneCard(containerColor = palette.surfaceLow, contentPadding = 20.dp) {
                Text("ویرایش نام قهرمان", style = MaterialTheme.typography.headlineSmall, color = palette.primary)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        onUpdateHeroName(newName)
                        showEditName = false
                    },
                    enabled = newName.isNotBlank(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primaryContainer, contentColor = palette.onPrimary),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text("ذخیره", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun ProfileStatTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val palette = LifeQuestTokens.palette
    ArcaneCard(modifier = modifier, containerColor = palette.surface, contentPadding = 12.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.onSurface)
            Text(label, style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceVariant, maxLines = 1)
        }
    }
}
