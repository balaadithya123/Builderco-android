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
    primary = BrandOrange,
    onPrimary = OnAccentInk,
    primaryContainer = DarkOrangeContainer,
    onPrimaryContainer = Color(0xFFFFD9C7),
    secondary = DarkSurfaceElevated,
    onSecondary = DarkTextPrimary,
    secondaryContainer = DarkSurfaceHighest,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = WhatsAppGreen,
    onTertiary = OnAccentInk,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder.copy(alpha = 0.7f),
    error = DangerRose,
    onError = OnAccentInk
)

private val LightColorScheme = lightColorScheme(
    primary = BrandOrange,
    onPrimary = OnAccentInk,
    primaryContainer = LightOrangeContainer,
    onPrimaryContainer = Color(0xFF7A2A0C),
    secondary = LightSurfaceWarm,
    onSecondary = LightTextPrimary,
    secondaryContainer = LightSurfaceWarm,
    onSecondaryContainer = LightTextPrimary,
    tertiary = WhatsAppGreen,
    onTertiary = OnAccentInk,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceWarm,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightBorder.copy(alpha = 0.7f),
    error = Color(0xFFB42318),
    onError = Color.White
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

/**
 * Dark is the product's default identity. A saved user preference still wins,
 * so the existing theme switch in More keeps working.
 */
@Composable
fun LocalWorkerTheme(
    darkTheme: Boolean = true,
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
