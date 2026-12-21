package com.balaadithya123.app1.ui.theme

import android.provider.Settings
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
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

private val BuilderLightScheme = lightColorScheme(
    primary = BuilderColorTokens.accent,
    onPrimary = BuilderColorTokens.onAccent,
    primaryContainer = BuilderColorTokens.avatarBg,
    onPrimaryContainer = BuilderColorTokens.ink,
    secondary = BuilderColorTokens.ink,
    onSecondary = BuilderColorTokens.onInk,
    secondaryContainer = BuilderColorTokens.avatarBg,
    onSecondaryContainer = BuilderColorTokens.ink,
    tertiary = BuilderColorTokens.ok,
    onTertiary = BuilderColorTokens.white,
    background = BuilderColorTokens.bgTop,
    onBackground = BuilderColorTokens.ink,
    surface = BuilderColorTokens.white,
    onSurface = BuilderColorTokens.ink,
    surfaceVariant = BuilderColorTokens.tileGradientEnd,
    onSurfaceVariant = BuilderColorTokens.ink2,
    outline = BuilderColorTokens.line,
    outlineVariant = BuilderColorTokens.divider,
    error = BuilderColorTokens.warn,
    onError = BuilderColorTokens.white
)

private fun TextStyle.slot(): TextStyle = this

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

/**
 * Wraps the app in the Builderco tokens. The spec keeps dark mode out of scope
 * for this pass, so the light identity is always used.
 */
@Composable
fun BuilderTheme(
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
    CompositionLocalProvider(
        LocalBuilderColors provides BuilderColorTokens,
        LocalBuilderDimens provides BuilderDimensTokens,
        LocalBuilderMotion provides BuilderMotionTokens,
        LocalBuilderShapes provides BuilderShapeTokens,
        LocalBuilderType provides BuilderTypeTokens,
        LocalReducedMotion provides reduced
    ) {
        MaterialTheme(
            colorScheme = BuilderLightScheme,
            typography = BuilderMaterialTypography,
            shapes = BuilderMaterialShapes,
            content = content
        )
    }
}
