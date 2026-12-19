package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Shared Dark Fantasy Surface Palette (from Stitch LIFE QUEST design tokens)
val LqBackground = Color(0xFF151123)
val LqSurfaceLowest = Color(0xFF0F0B1D)
val LqSurfaceLow = Color(0xFF1D192B)
val LqSurface = Color(0xFF211D2F)
val LqSurfaceHigh = Color(0xFF2C273A)
val LqSurfaceHighest = Color(0xFF373246)
val LqSurfaceBright = Color(0xFF3B364A)

val LqOnSurface = Color(0xFFE7DFF9)
val LqOnSurfaceVariant = Color(0xFFD2C5B0)
val LqOutline = Color(0xFF9B8F7C)
val LqOutlineVariant = Color(0xFF4E4635)

// Gold tokens
val LqPrimaryGold = Color(0xFFFFE4AF)
val LqPrimaryContainer = Color(0xFFF5C451)
val LqPrimaryFixed = Color(0xFFFFDF9D)
val LqPrimaryFixedDim = Color(0xFFF0C04D)
val LqOnPrimary = Color(0xFF3F2E00)
val LqOnPrimaryFixed = Color(0xFF251A00)

// Emerald tokens
val LqSecondaryEmerald = Color(0xFF4EDEA3)
val LqSecondaryContainer = Color(0xFF00A572)
val LqOnSecondary = Color(0xFF003824)
val LqOnSecondaryFixed = Color(0xFF002113)

// Tertiary / Crimson / Error tokens
val LqTertiary = Color(0xFFFFE0DD)
val LqTertiaryContainer = Color(0xFFFFBAB4)
val LqTertiaryFixedDim = Color(0xFFFFB3AD)
val LqError = Color(0xFFFFB4AB)
val LqErrorContainer = Color(0xFF93000A)
val LqOnErrorContainer = Color(0xFFFFDAD6)

@Immutable
data class LifeQuestPalette(
    val id: String,
    val background: Color,
    val surfaceLowest: Color,
    val surfaceLow: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val surfaceHighest: Color,
    val primary: Color,
    val primaryContainer: Color,
    val onPrimary: Color,
    val secondary: Color,
    val secondaryContainer: Color,
    val onSecondary: Color,
    val tertiary: Color,
    val tertiaryContainer: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val error: Color,
    val errorContainer: Color,
    val borderAccent: Color,
    val glowPrimary: Color,
    val glowSecondary: Color,
)

val RoyalPurplePalette = LifeQuestPalette(
    id = "purple",
    background = LqBackground,
    surfaceLowest = LqSurfaceLowest,
    surfaceLow = LqSurfaceLow,
    surface = LqSurface,
    surfaceHigh = LqSurfaceHigh,
    surfaceHighest = LqSurfaceHighest,
    primary = LqPrimaryGold,
    primaryContainer = LqPrimaryContainer,
    onPrimary = LqOnPrimary,
    secondary = LqSecondaryEmerald,
    secondaryContainer = LqSecondaryContainer,
    onSecondary = LqOnSecondary,
    tertiary = LqTertiary,
    tertiaryContainer = LqTertiaryContainer,
    onSurface = LqOnSurface,
    onSurfaceVariant = LqOnSurfaceVariant,
    outline = LqOutline,
    outlineVariant = LqOutlineVariant,
    error = LqError,
    errorContainer = LqErrorContainer,
    borderAccent = LqPrimaryContainer.copy(alpha = 0.22f),
    glowPrimary = LqPrimaryContainer.copy(alpha = 0.35f),
    glowSecondary = LqSecondaryEmerald.copy(alpha = 0.35f),
)

val EmeraldGoldPalette = LifeQuestPalette(
    id = "emerald",
    background = Color(0xFF0D1B18),
    surfaceLowest = Color(0xFF081311),
    surfaceLow = Color(0xFF132420),
    surface = Color(0xFF172B26),
    surfaceHigh = Color(0xFF203832),
    surfaceHighest = Color(0xFF2B463F),
    primary = Color(0xFFFFE5AC),
    primaryContainer = Color(0xFFF5C451),
    onPrimary = Color(0xFF3F2E00),
    secondary = Color(0xFF56F0B3),
    secondaryContainer = Color(0xFF00A572),
    onSecondary = Color(0xFF003220),
    tertiary = Color(0xFFD6F7E8),
    tertiaryContainer = Color(0xFF8CD9BC),
    onSurface = Color(0xFFE6F6F0),
    onSurfaceVariant = Color(0xFFBBD1C8),
    outline = Color(0xFF7B9E92),
    outlineVariant = Color(0xFF38544B),
    error = LqError,
    errorContainer = LqErrorContainer,
    borderAccent = Color(0xFF4EDEA3).copy(alpha = 0.28f),
    glowPrimary = Color(0xFFF5C451).copy(alpha = 0.32f),
    glowSecondary = Color(0xFF56F0B3).copy(alpha = 0.40f),
)

val CrimsonGoldPalette = LifeQuestPalette(
    id = "crimson",
    background = Color(0xFF1C0F14),
    surfaceLowest = Color(0xFF13090D),
    surfaceLow = Color(0xFF26151C),
    surface = Color(0xFF2D1921),
    surfaceHigh = Color(0xFF3A222B),
    surfaceHighest = Color(0xFF482C37),
    primary = Color(0xFFFFE2AE),
    primaryContainer = Color(0xFFF5C451),
    onPrimary = Color(0xFF3F2E00),
    secondary = Color(0xFFFF8F9B),
    secondaryContainer = Color(0xFFAA2C3F),
    onSecondary = Color(0xFF45000C),
    tertiary = Color(0xFFFFD8D6),
    tertiaryContainer = Color(0xFFFFB2AD),
    onSurface = Color(0xFFFCE8EC),
    onSurfaceVariant = Color(0xFFDCC0C5),
    outline = Color(0xFFA6858C),
    outlineVariant = Color(0xFF5E3F46),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    borderAccent = Color(0xFFFF8F9B).copy(alpha = 0.28f),
    glowPrimary = Color(0xFFF5C451).copy(alpha = 0.32f),
    glowSecondary = Color(0xFFFF8F9B).copy(alpha = 0.35f),
)

val MidnightGoldPalette = LifeQuestPalette(
    id = "midnight",
    background = Color(0xFF0C1222),
    surfaceLowest = Color(0xFF070C18),
    surfaceLow = Color(0xFF121A30),
    surface = Color(0xFF17213B),
    surfaceHigh = Color(0xFF202C4C),
    surfaceHighest = Color(0xFF2B395F),
    primary = Color(0xFFFFE4AF),
    primaryContainer = Color(0xFFF5C451),
    onPrimary = Color(0xFF3F2E00),
    secondary = Color(0xFF6BCBFF),
    secondaryContainer = Color(0xFF0077B6),
    onSecondary = Color(0xFF00253A),
    tertiary = Color(0xFFD8ECFF),
    tertiaryContainer = Color(0xFF9BCBFF),
    onSurface = Color(0xFFE6EEFA),
    onSurfaceVariant = Color(0xFFBAC8DF),
    outline = Color(0xFF7D8FA9),
    outlineVariant = Color(0xFF374766),
    error = LqError,
    errorContainer = LqErrorContainer,
    borderAccent = Color(0xFF6BCBFF).copy(alpha = 0.26f),
    glowPrimary = Color(0xFFF5C451).copy(alpha = 0.32f),
    glowSecondary = Color(0xFF6BCBFF).copy(alpha = 0.35f),
)
