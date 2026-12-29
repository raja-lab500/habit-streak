package com.arpit.habitstreak.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Accent = Color(0xFF2DD4BF)
val AccentSoft = Color(0xFF0F3D3A)
val NavyBackground = Color(0xFF0B1020)
val NavySurface = Color(0xFF131A2E)
val NavySurfaceHigh = Color(0xFF1C2540)
val MutedText = Color(0xFF94A3B8)
val MissedTint = Color(0x33F87171)

/** Colours a user can pick for a habit. */
val HabitPalette = listOf(
    0xFF2DD4BF, 0xFF60A5FA, 0xFFA78BFA, 0xFFF472B6,
    0xFFFBBF24, 0xFFF87171, 0xFF34D399, 0xFF94A3B8,
).map { it.toInt() }

private val DarkColors = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF00201C),
    primaryContainer = AccentSoft,
    onPrimaryContainer = Color(0xFFA7F3E9),
    secondary = MutedText,
    onSecondary = Color(0xFF0B1020),
    background = NavyBackground,
    onBackground = Color(0xFFE2E8F0),
    surface = NavySurface,
    onSurface = Color(0xFFE2E8F0),
    surfaceVariant = NavySurfaceHigh,
    onSurfaceVariant = MutedText,
    outline = Color(0xFF334155),
    error = Color(0xFFF87171),
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 28.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
)

@Composable
fun HabitStreakTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = AppTypography,
        content = content,
    )
}
