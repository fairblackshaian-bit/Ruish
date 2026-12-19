package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.model.AppThemeId

val LocalLifeQuestPalette = staticCompositionLocalOf { RoyalPurplePalette }

fun paletteFor(themeId: AppThemeId): LifeQuestPalette = when (themeId) {
    AppThemeId.ROYAL_PURPLE -> RoyalPurplePalette
    AppThemeId.EMERALD -> EmeraldGoldPalette
    AppThemeId.CRIMSON -> CrimsonGoldPalette
    AppThemeId.MIDNIGHT -> MidnightGoldPalette
}

@Composable
fun LifeQuestTheme(
    themeId: AppThemeId = AppThemeId.ROYAL_PURPLE,
    content: @Composable () -> Unit,
) {
    val palette = paletteFor(themeId)
    val colorScheme = darkColorScheme(
        primary = palette.primary,
        onPrimary = palette.onPrimary,
        primaryContainer = palette.primaryContainer,
        onPrimaryContainer = palette.onPrimary,
        secondary = palette.secondary,
        onSecondary = palette.onSecondary,
        secondaryContainer = palette.secondaryContainer,
        onSecondaryContainer = palette.onSecondary,
        tertiary = palette.tertiary,
        onTertiary = palette.onPrimary,
        tertiaryContainer = palette.tertiaryContainer,
        onTertiaryContainer = palette.onPrimary,
        background = palette.background,
        onBackground = palette.onSurface,
        surface = palette.surface,
        onSurface = palette.onSurface,
        surfaceVariant = palette.surfaceHighest,
        onSurfaceVariant = palette.onSurfaceVariant,
        surfaceContainerLowest = palette.surfaceLowest,
        surfaceContainerLow = palette.surfaceLow,
        surfaceContainer = palette.surface,
        surfaceContainerHigh = palette.surfaceHigh,
        surfaceContainerHighest = palette.surfaceHighest,
        outline = palette.outline,
        outlineVariant = palette.outlineVariant,
        error = palette.error,
        errorContainer = palette.errorContainer,
        onErrorContainer = LqOnErrorContainer,
    )

    CompositionLocalProvider(
        LocalLifeQuestPalette provides palette,
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LifeQuestTypography,
            content = content,
        )
    }
}

object LifeQuestTokens {
    val palette: LifeQuestPalette
        @Composable
        get() = LocalLifeQuestPalette.current
}
