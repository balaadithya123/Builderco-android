package com.balaadithya123.app1.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF8A5C),
    onPrimary = Color(0xFF2A0F05),
    primaryContainer = DarkAccentContainer,
    onPrimaryContainer = Color(0xFFFFC7B0),
    secondary = DarkGreenContainer,
    onSecondary = Color(0xFFA7E8C0),
    secondaryContainer = DarkSurfaceHighest,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = Color(0xFF16A34A),
    onTertiary = Color(0xFF06210F),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder.copy(alpha = 0.7f),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF2A0A08)
)

private val LightColorScheme = lightColorScheme(
    primary = BrandOrange,
    onPrimary = OnAccentInk,
    primaryContainer = AccentContainer,
    onPrimaryContainer = BrandOrangeDeep,
    secondary = LightGreenContainer,
    onSecondary = BrandGreenDeep,
    secondaryContainer = LightSurfaceWarm,
    onSecondaryContainer = LightTextPrimary,
    tertiary = BrandGreen,
    onTertiary = OnAccentInk,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceWarm,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightBorder.copy(alpha = 0.7f),
    error = DangerRose,
    onError = Color.White
)

/** Rounded, friendly geometry: 28dp cards, 20dp controls, 999dp pills. */
val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/**
 * The paper theme from the Home redesign is the default identity. A saved user
 * preference still wins, so the theme switch in More keeps working.
 */
@Composable
fun LocalWorkerTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

/**
 * The app's theme, not the system's. Components must use this instead of
 * isSystemInDarkTheme() so a light app theme stays light on a dark device.
 */
val isAppDarkTheme: Boolean
    @Composable get() = MaterialTheme.colorScheme.background.luminance() < 0.5f
