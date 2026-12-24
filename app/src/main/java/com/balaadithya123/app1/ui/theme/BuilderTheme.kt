package com.balaadithya123.app1.ui.theme

import android.provider.Settings
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

@Immutable
data class BuilderThemeValues(
    val colors: BuilderColors = BuilderColorTokens,
    val dimens: BuilderDimens = BuilderDimensTokens,
    val motion: BuilderMotion = BuilderMotionTokens,
    val shapes: BuilderShapes = BuilderShapeTokens,
    val type: BuilderTypographyTokens = BuilderTypeTokens
)

val LocalBuilderColors = staticCompositionLocalOf { BuilderColorTokens }
val LocalBuilderDimens = staticCompositionLocalOf { BuilderDimensTokens }
val LocalBuilderMotion = staticCompositionLocalOf { BuilderMotionTokens }
val LocalBuilderShapes = staticCompositionLocalOf { BuilderShapeTokens }
val LocalBuilderType = staticCompositionLocalOf { BuilderTypeTokens }
val LocalReducedMotion = staticCompositionLocalOf { false }

/** Read design tokens with `BuilderTheme.colors`, `BuilderTheme.dimens`, ... */
object BuilderTheme {
    val colors: BuilderColors
        @Composable get() = LocalBuilderColors.current
    val dimens: BuilderDimens
        @Composable get() = LocalBuilderDimens.current
    val motion: BuilderMotion
        @Composable get() = LocalBuilderMotion.current
    val shapes: BuilderShapes
        @Composable get() = LocalBuilderShapes.current
    val type: BuilderTypographyTokens
        @Composable get() = LocalBuilderType.current
    val reducedMotion: Boolean
        @Composable get() = LocalReducedMotion.current
}

private fun schemeFor(c: BuilderColors) =
    (if (c.isDark) darkColorScheme() else lightColorScheme()).copy(
    primary = c.accent,
    onPrimary = c.onAccent,
    primaryContainer = c.avatarBg,
    onPrimaryContainer = c.ink,
    secondary = c.ink,
    onSecondary = c.onInk,
    secondaryContainer = c.avatarBg,
    onSecondaryContainer = c.ink,
    tertiary = c.ok,
    onTertiary = c.white,
    background = c.bgTop,
    onBackground = c.ink,
    surface = c.white,
    onSurface = c.ink,
    surfaceVariant = c.tileGradientEnd,
    onSurfaceVariant = c.ink2,
    outline = c.line,
    outlineVariant = c.divider,
    surfaceContainerLowest = c.white,
    surfaceContainerLow = c.white,
    surfaceContainer = c.white,
    surfaceContainerHigh = c.tileGradientEnd,
    surfaceContainerHighest = c.avatarBg,
    error = c.warn,
    onError = c.white
)

private val BuilderMaterialTypography = Typography(
    displayLarge = BuilderTypeTokens.display,
    displayMedium = BuilderTypeTokens.authTitle,
    displaySmall = BuilderTypeTokens.display,
    headlineLarge = BuilderTypeTokens.authTitle,
    headlineMedium = BuilderTypeTokens.display,
    headlineSmall = BuilderTypeTokens.title,
    titleLarge = BuilderTypeTokens.title,
    titleMedium = BuilderTypeTokens.title,
    titleSmall = BuilderTypeTokens.label,
    bodyLarge = BuilderTypeTokens.body,
    bodyMedium = BuilderTypeTokens.body,
    bodySmall = BuilderTypeTokens.caption,
    labelLarge = BuilderTypeTokens.button,
    labelMedium = BuilderTypeTokens.label,
    labelSmall = BuilderTypeTokens.caption
)

private val BuilderMaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(18.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/** Wraps the app in the Builderco tokens, light or dark. */
@Composable
fun BuilderTheme(
    darkTheme: Boolean = false,
    reducedMotionOverride: Boolean? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemReduced = remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }
    val reduced = reducedMotionOverride ?: systemReduced
    val colors = if (darkTheme) BuilderDarkColorTokens else BuilderColorTokens
    val scheme = remember(darkTheme) { schemeFor(colors) }
    CompositionLocalProvider(
        LocalBuilderColors provides colors,
        LocalBuilderDimens provides BuilderDimensTokens,
        LocalBuilderMotion provides BuilderMotionTokens,
        LocalBuilderShapes provides BuilderShapeTokens,
        LocalBuilderType provides BuilderTypeTokens,
        LocalReducedMotion provides reduced,
        androidx.compose.material3.LocalContentColor provides colors.ink
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = BuilderMaterialTypography,
            shapes = BuilderMaterialShapes,
            content = content
        )
    }
}
