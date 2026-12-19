package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppDestination
import com.example.ui.components.FloatingXpOverlay
import com.example.ui.components.LifeQuestBottomBar
import com.example.ui.components.LifeQuestToastBanner
import com.example.ui.components.LifeQuestTopBar
import com.example.ui.components.SubScreenTopBar
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuestsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TimerScreen
import com.example.ui.theme.LifeQuestTheme
import com.example.ui.theme.LifeQuestTokens
import com.example.util.formatNum
import com.example.viewmodel.LifeQuestViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: LifeQuestViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            LifeQuestTheme(themeId = state.prefs.selectedTheme) {
                LifeQuestApp(state = state, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun LifeQuestApp(
    state: com.example.viewmodel.LifeQuestUiState,
    viewModel: LifeQuestViewModel,
) {
    val palette = LifeQuestTokens.palette
    val dest = state.currentDestination
    var openNewQuestOnEntry by remember { mutableStateOf(false) }

    BackHandler(enabled = !dest.isMainTab) {
        viewModel.navigateBack()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        val useRail = maxWidth >= 600.dp && dest.isMainTab

        Scaffold(
            containerColor = palette.background,
            topBar = {
                when (dest) {
                    AppDestination.PROFILE -> SubScreenTopBar(
                        title = "پروفایل قهرمان",
                        trailingIcon = Icons.Filled.MilitaryTech,
                        onBack = { viewModel.navigateBack() },
                    )
                    AppDestination.SETTINGS -> SubScreenTopBar(
                        title = "تنظیمات قلمرو",
                        trailingIcon = Icons.Filled.MilitaryTech,
                        onBack = { viewModel.navigateBack() },
                        onTrailingClick = { viewModel.navigateTo(AppDestination.PROFILE) },
                    )
                    else -> LifeQuestTopBar(
                        level = state.prefs.level,
                        numeralFormat = state.prefs.numeralFormat,
                        showQuickActionIcons = dest == AppDestination.DASHBOARD,
                        subtitle = if (dest == AppDestination.QUESTS) "قهرمان سطح ${state.prefs.level.formatNum(state.prefs.numeralFormat)}" else "آواتار قهرمان",
                        onProfileClick = { viewModel.navigateTo(AppDestination.PROFILE) },
                        onSettingsClick = { viewModel.navigateTo(AppDestination.SETTINGS) },
                    )
                }
            },
            bottomBar = {
                if (dest.isMainTab && !useRail) {
                    LifeQuestBottomBar(
                        currentDestination = dest,
                        onNavigate = { viewModel.navigateTo(it) },
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = palette.surfaceLow,
                            contentColor = palette.primary,
                        ) {
                            val railItems = listOf(
                                Triple(AppDestination.DASHBOARD, "داشبورد", Icons.Filled.Dashboard),
                                Triple(AppDestination.QUESTS, "مأموریت‌ها", Icons.Filled.Assignment),
                                Triple(AppDestination.TIMER, "تایمر", Icons.Filled.Timer),
                                Triple(AppDestination.SHOP, "فروشگاه", Icons.Filled.Storefront),
                                Triple(AppDestination.STATS, "آمار", Icons.Filled.BarChart),
                            )
                            railItems.forEach { (d, label, icon) ->
                                NavigationRailItem(
                                    selected = dest == d,
                                    onClick = { viewModel.navigateTo(d) },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = palette.primary,
                                        selectedTextColor = palette.primary,
                                        indicatorColor = palette.surfaceHigh,
                                        unselectedIconColor = palette.onSurfaceVariant,
                                        unselectedTextColor = palette.onSurfaceVariant,
                                    ),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        AnimatedContent(
                            targetState = dest,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "screen_transition",
                        ) { target ->
                            when (target) {
                                AppDestination.DASHBOARD -> DashboardScreen(
                                    state = state,
                                    onNavigate = { viewModel.navigateTo(it) },
                                    onToggleQuest = { viewModel.toggleQuestComplete(it) },
                                    onTestLevelUp = { viewModel.triggerTestLevelUp() },
                                    onSelectMood = { viewModel.selectTodayMood(it) },
                                    onToggleTimer = { viewModel.toggleFocusTimer() },
                                    onQuickStartTimer = { viewModel.startQuickFocus25() },
                                    onBookmarkQuote = { viewModel.toggleBookmarkQuote(it) },
                                    onNextQuote = { viewModel.nextQuote() },
                                    onShowHeroDetails = { viewModel.navigateTo(AppDestination.PROFILE) },
                                    onOpenNewQuest = {
                                        openNewQuestOnEntry = true
                                        viewModel.navigateTo(AppDestination.QUESTS)
                                    },
                                )
                                AppDestination.QUESTS -> QuestsScreen(
                                    state = state,
                                    openCreateDialogImmediately = openNewQuestOnEntry,
                                    onConsumeOpenCreate = { openNewQuestOnEntry = false },
                                    onToggleComplete = { viewModel.toggleQuestComplete(it) },
                                    onSaveQuest = { id, title, desc, cat, xp, diff, type, dur, rec, date, start, end ->
                                        viewModel.saveQuest(id, title, desc, cat, xp, diff, type, dur, rec, date, start, end)
                                    },
                                    onDeleteQuest = { viewModel.deleteQuest(it) },
                                    onStartTimer = { viewModel.startQuestTimer(it) },
                                    onPauseTimer = { viewModel.pauseQuestTimer(it) },
                                    onCancelTimer = { viewModel.cancelQuestTimer(it) },
                                )
                                AppDestination.TIMER -> TimerScreen(
                                    state = state,
                                    onToggleTimer = { viewModel.toggleFocusTimer() },
                                    onCancelTimer = { viewModel.cancelFocusTimer() },
                                    onSelectPreset = { viewModel.selectFocusPreset(it) },
                                    onCreateCustomTimer = { n, h, m -> viewModel.createCustomTimer(n, h, m) },
                                    onDeleteCustomTimer = { viewModel.deleteCustomTimer(it) },
                                    onDismissCompletion = { viewModel.dismissFocusCompletionModal() },
                                )
                                AppDestination.SHOP -> ShopScreen(
                                    state = state,
                                    onPurchaseReward = { viewModel.purchaseReward(it) },
                                    onCreateCustomReward = { n, d, p, i -> viewModel.createCustomReward(n, d, p, i) },
                                )
                                AppDestination.STATS -> StatsScreen(state = state)
                                AppDestination.PROFILE -> ProfileScreen(
                                    state = state,
                                    onEquipOrBuy = { id, title, price -> viewModel.equipOrBuyEquipment(id, title, price) },
                                    onUpdateHeroName = { viewModel.updateHeroName(it) },
                                )
                                AppDestination.SETTINGS -> SettingsScreen(
                                    state = state,
                                    onSelectTheme = { viewModel.selectTheme(it) },
                                    onSetNumerals = { viewModel.setNumeralFormat(it) },
                                    onToggleSound = { viewModel.toggleSound(it) },
                                    onToggleReducedMotion = { viewModel.toggleReducedMotion(it) },
                                    onToggleNotifications = { viewModel.toggleNotifications(it) },
                                    onToggleDueReminders = { viewModel.toggleDueReminders(it) },
                                    onOfflineSave = { viewModel.markOfflineSynced() },
                                    onExportJson = { viewModel.exportBackupJson() },
                                    onRestoreJson = { json, cb -> viewModel.restoreBackupJson(json, cb) },
                                )
                            }
                        }

                        // Floating XP awards
                        FloatingXpOverlay(
                            events = state.floatingXpEvents,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 12.dp),
                        )

                        // Toast banner
                        LifeQuestToastBanner(
                            message = state.toastMessage,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 18.dp),
                        )
                    }
                }
            }
        }
    }
}
