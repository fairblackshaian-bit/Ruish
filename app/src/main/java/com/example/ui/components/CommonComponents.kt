package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timelapse
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppDestination
import com.example.model.FloatingXpEvent
import com.example.model.NumeralFormat
import com.example.model.QuestDifficulty
import com.example.ui.theme.LifeQuestTokens
import com.example.util.formatNum

fun iconVectorFor(name: String): ImageVector = when (name) {
    "bolt" -> Icons.Filled.Bolt
    "hourglass_bottom" -> Icons.Filled.HourglassBottom
    "hourglass_top" -> Icons.Filled.HourglassTop
    "schedule" -> Icons.Filled.Schedule
    "timelapse" -> Icons.Filled.Timelapse
    "bedtime" -> Icons.Filled.Bedtime
    "menu_book" -> Icons.Filled.MenuBook
    "fitness_center" -> Icons.Filled.FitnessCenter
    "psychology" -> Icons.Filled.Psychology
    "local_cafe" -> Icons.Filled.LocalCafe
    "sports_esports" -> Icons.Filled.SportsEsports
    "movie" -> Icons.Filled.Movie
    "fastfood" -> Icons.Filled.Fastfood
    "redeem" -> Icons.Filled.Redeem
    "headphones" -> Icons.Filled.Headphones
    "auto_stories" -> Icons.Filled.AutoStories
    "flight" -> Icons.Filled.Flight
    "workspace_premium" -> Icons.Filled.WorkspacePremium
    "checkroom" -> Icons.Filled.Checkroom
    "flare" -> Icons.Filled.Flare
    "calendar_month" -> Icons.Filled.CalendarMonth
    "wb_twilight" -> Icons.Filled.WbTwilight
    "dark_mode" -> Icons.Filled.DarkMode
    "swords" -> Icons.Filled.Shield
    "crown" -> Icons.Filled.EmojiEvents
    "target" -> Icons.Filled.TrackChanges
    "footprint" -> Icons.Filled.Star
    else -> Icons.Filled.AutoAwesome
}

@Composable
fun ArcaneCard(
    modifier: Modifier = Modifier,
    containerColor: Color = LifeQuestTokens.palette.surfaceLow,
    borderColor: Color = LifeQuestTokens.palette.borderAccent,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 14.dp,
    glowColor: Color? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .then(
                if (glowColor != null) {
                    Modifier.shadow(elevation = 10.dp, shape = shape, ambientColor = glowColor, spotColor = glowColor)
                } else Modifier
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun GlowProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    fillColor: Color = LifeQuestTokens.palette.primaryContainer,
    trackColor: Color = LifeQuestTokens.palette.surfaceHighest,
    height: Dp = 10.dp,
    glowEnabled: Boolean = true,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "xp_progress",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction = animatedProgress)
                .height(height)
                .clip(CircleShape)
                .then(
                    if (glowEnabled) {
                        Modifier.drawBehind {
                            drawRoundRect(
                                color = fillColor.copy(alpha = 0.45f),
                                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                            )
                        }
                    } else Modifier
                )
                .background(
                    Brush.horizontalGradient(
                        listOf(fillColor.copy(alpha = 0.85f), fillColor)
                    )
                ),
        )
    }
}

@Composable
fun DifficultyBadge(difficulty: QuestDifficulty) {
    val palette = LifeQuestTokens.palette
    val (bg, fg, border) = when (difficulty) {
        QuestDifficulty.EASY -> Triple(palette.secondary.copy(alpha = 0.15f), palette.secondary, palette.secondary.copy(alpha = 0.35f))
        QuestDifficulty.MEDIUM -> Triple(palette.primaryContainer.copy(alpha = 0.15f), palette.primary, palette.primaryContainer.copy(alpha = 0.35f))
        QuestDifficulty.HARD -> Triple(palette.tertiaryContainer.copy(alpha = 0.15f), palette.tertiaryContainer, palette.tertiaryContainer.copy(alpha = 0.35f))
        QuestDifficulty.LEGENDARY -> Triple(palette.errorContainer.copy(alpha = 0.45f), palette.primaryContainer, palette.primaryContainer.copy(alpha = 0.55f))
    }
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, border, CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
    ) {
        Text(
            text = difficulty.labelFa,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
        )
    }
}

@Composable
fun HeroAvatarImage(
    size: Dp,
    goldFrame: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val palette = LifeQuestTokens.palette
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                if (goldFrame) Brush.linearGradient(listOf(palette.primaryContainer, palette.primary, palette.primaryContainer))
                else Brush.linearGradient(listOf(palette.outlineVariant, palette.surfaceHigh))
            )
            .padding(if (goldFrame) 2.dp else 1.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_avatar_1797613785961),
            contentDescription = "آواتار قهرمان",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(palette.surfaceLowest),
        )
    }
}

@Composable
fun LifeQuestTopBar(
    level: Int,
    numeralFormat: NumeralFormat,
    showQuickActionIcons: Boolean,
    subtitle: String = "آواتار قهرمان",
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val palette = LifeQuestTokens.palette
    Surface(
        color = palette.surfaceLow,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onProfileClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .testTag("top_bar_avatar"),
            ) {
                HeroAvatarImage(size = 40.dp, goldFrame = true)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "LIFE QUEST",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.3).sp,
                        ),
                        color = palette.primary,
                        maxLines = 1,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (showQuickActionIcons) {
                    IconButton(
                        onClick = onProfileClick,
                        modifier = Modifier.testTag("top_btn_profile"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(palette.surfaceHigh)
                                .border(1.dp, palette.borderAccent, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = "پروفایل قهرمان", tint = palette.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier.testTag("top_btn_settings"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(palette.surfaceHigh)
                                .border(1.dp, palette.borderAccent, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Palette, contentDescription = "تنظیمات تم", tint = palette.secondary, modifier = Modifier.size(18.dp))
                        }
                    }
                } else {
                    IconButton(
                        onClick = onProfileClick,
                        modifier = Modifier.testTag("top_btn_achievements"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.surface)
                                .border(1.dp, palette.borderAccent, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.MilitaryTech, contentDescription = "دستاوردها", tint = palette.primary, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                if (showQuickActionIcons) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.surfaceHigh)
                            .border(1.dp, palette.borderAccent, CircleShape)
                            .clickable(onClick = onProfileClick)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            Icons.Filled.MilitaryTech,
                            contentDescription = "سطح",
                            tint = palette.primaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "سطح ${level.formatNum(numeralFormat)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.primary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubScreenTopBar(
    title: String,
    trailingIcon: ImageVector = Icons.Filled.MilitaryTech,
    onBack: () -> Unit,
    onTrailingClick: (() -> Unit)? = null,
) {
    val palette = LifeQuestTokens.palette
    Surface(
        color = palette.surfaceLow,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("sub_back_button"),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surfaceHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "بازگشت",
                        tint = palette.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = palette.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (onTrailingClick != null) {
                IconButton(onClick = onTrailingClick) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceHigh)
                            .border(1.dp, palette.borderAccent, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(trailingIcon, contentDescription = null, tint = palette.primaryContainer, modifier = Modifier.size(20.dp))
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.borderAccent, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(trailingIcon, contentDescription = null, tint = palette.primaryContainer, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

private data class NavTabItem(
    val dest: AppDestination,
    val label: String,
    val iconFilled: ImageVector,
    val iconOutlined: ImageVector,
)

private val MAIN_TABS = listOf(
    NavTabItem(AppDestination.DASHBOARD, "داشبورد", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavTabItem(AppDestination.QUESTS, "مأموریت‌ها", Icons.Filled.Assignment, Icons.Outlined.Assignment),
    NavTabItem(AppDestination.TIMER, "تایمر", Icons.Filled.Timer, Icons.Outlined.Timer),
    NavTabItem(AppDestination.SHOP, "فروشگاه", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    NavTabItem(AppDestination.STATS, "آمار", Icons.Filled.BarChart, Icons.Outlined.BarChart),
)

@Composable
fun LifeQuestBottomBar(
    currentDestination: AppDestination,
    onNavigate: (AppDestination) -> Unit,
) {
    val palette = LifeQuestTokens.palette
    Surface(
        color = palette.surfaceLow,
        shadowElevation = 14.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MAIN_TABS.forEach { tab ->
                val isSelected = currentDestination == tab.dest
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) palette.surfaceHigh else Color.Transparent)
                        .clickable { onNavigate(tab.dest) }
                        .padding(vertical = 8.dp)
                        .testTag("nav_${tab.dest.route}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = if (isSelected) tab.iconFilled else tab.iconOutlined,
                        contentDescription = tab.label,
                        tint = if (isSelected) palette.primary else palette.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) palette.primary else palette.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingXpOverlay(events: List<FloatingXpEvent>, modifier: Modifier = Modifier) {
    val palette = LifeQuestTokens.palette
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        events.forEach { ev ->
            Surface(
                shape = CircleShape,
                color = palette.surfaceHigh,
                border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.5f)),
                shadowElevation = 10.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = palette.primaryContainer, modifier = Modifier.size(18.dp))
                    Text(text = ev.text, style = MaterialTheme.typography.labelLarge, color = palette.secondary)
                }
            }
        }
    }
}

@Composable
fun LifeQuestToastBanner(message: String?, modifier: Modifier = Modifier) {
    val palette = LifeQuestTokens.palette
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier,
    ) {
        if (message != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surfaceHighest,
                border = BorderStroke(1.dp, palette.primaryContainer.copy(alpha = 0.55f)),
                shadowElevation = 12.dp,
                modifier = Modifier.padding(horizontal = 20.dp),
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.primary,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                )
            }
        }
    }
}
