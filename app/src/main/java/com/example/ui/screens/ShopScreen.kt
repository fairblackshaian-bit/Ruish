package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.RewardEntity
import com.example.model.REWARD_ICON_OPTIONS
import com.example.ui.components.ArcaneCard
import com.example.ui.components.iconVectorFor
import com.example.ui.theme.LifeQuestTokens
import com.example.util.formatJalaliShortFromMillis
import com.example.util.formatNum
import com.example.viewmodel.LifeQuestUiState

@Composable
fun ShopScreen(
    state: LifeQuestUiState,
    onPurchaseReward: (RewardEntity) -> Unit,
    onCreateCustomReward: (String, String, Int, String) -> Unit,
) {
    val palette = LifeQuestTokens.palette
    val fmt = state.prefs.numeralFormat
    var showCreateModal by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Hero XP Balance Card
            item {
                ArcaneCard(
                    glowColor = palette.primaryContainer,
                    contentPadding = 18.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("موجودی XP قهرمان", style = MaterialTheme.typography.labelMedium, color = palette.onSurfaceVariant)
                            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = state.prefs.spendableXp.formatNum(fmt, withGrouping = true),
                                    style = MaterialTheme.typography.displayLarge,
                                    color = palette.primary,
                                    modifier = Modifier.testTag("shop_xp_balance"),
                                )
                                Text("XP قابل خرج", style = MaterialTheme.typography.labelLarge, color = palette.primaryContainer)
                            }
                            Text(
                                text = "با انجام مأموریت‌ها XP جمع کنید و جایزه بگیرید.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.onSurfaceVariant,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surfaceHigh)
                                .border(1.dp, palette.borderAccent, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Toll, contentDescription = null, tint = palette.primaryContainer, modifier = Modifier.size(34.dp))
                        }
                    }
                }
            }

            // Action Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Storefront, contentDescription = null, tint = palette.primary)
                        Text("فروشگاه جوایز", style = MaterialTheme.typography.headlineSmall, color = palette.onSurface)
                    }
                    Surface(
                        onClick = { showCreateModal = true },
                        shape = RoundedCornerShape(12.dp),
                        color = palette.primaryContainer,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_open_custom_reward"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Filled.AddCircle, contentDescription = null, tint = palette.onPrimary, modifier = Modifier.size(18.dp))
                            Text("جایزه اختصاصی", style = MaterialTheme.typography.labelMedium, color = palette.onPrimary)
                        }
                    }
                }
            }

            // 2-Column Rewards Grid
            val chunked = state.rewards.chunked(2)
            items(chunked.size) { rowIdx ->
                val pair = chunked[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { reward ->
                        val canAfford = state.prefs.spendableXp >= reward.priceXp
                        ArcaneCard(
                            modifier = Modifier
                                .weight(1f)
                                .alpha(if (canAfford) 1f else 0.85f),
                            borderColor = if (canAfford) palette.outlineVariant else palette.outlineVariant.copy(alpha = 0.4f),
                            contentPadding = 14.dp,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.surfaceHigh)
                                        .border(1.dp, palette.borderAccent, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = iconVectorFor(reward.iconName),
                                        contentDescription = reward.name,
                                        tint = palette.primary,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(palette.surfaceHigh)
                                        .border(1.dp, palette.borderAccent, CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                ) {
                                    Text(
                                        text = "${reward.priceXp.formatNum(fmt)} XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.primary,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = reward.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = reward.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.height(36.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { onPurchaseReward(reward) },
                                enabled = canAfford,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.primaryContainer,
                                    contentColor = palette.onPrimary,
                                    disabledContainerColor = palette.surface,
                                    disabledContentColor = palette.error,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("buy_reward_${reward.id}"),
                                contentPadding = PaddingValues(horizontal = 6.dp),
                            ) {
                                Text(
                                    text = if (canAfford) "خرید جایزه" else "XP کافی نیست",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Purchase History
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.History, contentDescription = null, tint = palette.secondary)
                        Text("تاریخچه خریدها", style = MaterialTheme.typography.headlineSmall, color = palette.onSurface)
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.surfaceHigh)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "${state.purchaseHistory.size.formatNum(fmt)} خرید",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onSurfaceVariant,
                        )
                    }
                }
            }

            if (state.purchaseHistory.isEmpty()) {
                item {
                    ArcaneCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "هنوز جایزه‌ای خریداری نشده است.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp),
                        )
                    }
                }
            } else {
                items(state.purchaseHistory, key = { it.id }) { item ->
                    ArcaneCard(contentPadding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.surfaceHigh),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(iconVectorFor(item.iconName), contentDescription = null, tint = palette.secondary, modifier = Modifier.size(20.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.rewardName, style = MaterialTheme.typography.labelLarge, color = palette.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(formatJalaliShortFromMillis(item.timestampMillis, fmt), style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceVariant)
                                }
                            }
                            Text("-${item.priceXp.formatNum(fmt)} XP", style = MaterialTheme.typography.labelMedium, color = palette.primary)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showCreateModal) {
        CreateRewardDialog(
            onDismiss = { showCreateModal = false },
            onSave = { name, desc, price, icon ->
                onCreateCustomReward(name, desc, price, icon)
                showCreateModal = false
            },
        )
    }
}

@Composable
private fun CreateRewardDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Int, String) -> Unit,
) {
    val palette = LifeQuestTokens.palette
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("250") }
    var selectedIcon by remember { mutableStateOf(REWARD_ICON_OPTIONS.first()) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = palette.surfaceLowest,
        unfocusedContainerColor = palette.surfaceLowest,
        focusedBorderColor = palette.primaryContainer,
        unfocusedBorderColor = palette.outlineVariant,
        focusedTextColor = palette.onSurface,
        unfocusedTextColor = palette.onSurface,
    )

    Dialog(onDismissRequest = onDismiss) {
        ArcaneCard(containerColor = palette.surfaceLow, contentPadding = 20.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("ساخت جایزه اختصاصی", style = MaterialTheme.typography.headlineSmall, color = palette.primary)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "بستن", tint = palette.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("نام جایزه") },
                placeholder = { Text("مثلاً: سفارش پیتزا") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("توضیحات کوتاه") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it.filter(Char::isDigit) },
                label = { Text("قیمت (XP)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text("انتخاب آیکون", style = MaterialTheme.typography.labelMedium, color = palette.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            REWARD_ICON_OPTIONS.chunked(4).forEach { rowIcons ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowIcons.forEach { iconName ->
                        val isSel = iconName == selectedIcon
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) palette.surfaceHigh else palette.surface)
                                .border(1.dp, if (isSel) palette.primaryContainer else palette.outlineVariant, RoundedCornerShape(10.dp))
                                .clickable { selectedIcon = iconName },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                iconVectorFor(iconName),
                                contentDescription = iconName,
                                tint = if (isSel) palette.primary else palette.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    val price = priceText.toIntOrNull() ?: 100
                    if (name.isNotBlank() && price >= 10) {
                        onSave(name, desc, price, selectedIcon)
                    }
                },
                enabled = name.isNotBlank() && (priceText.toIntOrNull() ?: 0) >= 10,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.primaryContainer, contentColor = palette.onPrimary),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text("افزودن به فروشگاه", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
