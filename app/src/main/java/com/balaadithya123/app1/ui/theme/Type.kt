@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package com.balaadithya123.app1.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * The app uses one family: Plus Jakarta Sans (see [PlusJakarta]).
 * Legacy family names are kept so older screens compile; they all resolve to
 * the same family so no screen can drift to a second typeface.
 */
val DisplayFontFamily = PlusJakarta
val BodyFontFamily = PlusJakarta

@Deprecated("Use PlusJakarta", ReplaceWith("PlusJakarta"))
val SpaceGroteskFontFamily = PlusJakarta

@Deprecated("Use PlusJakarta", ReplaceWith("PlusJakarta"))
val PlusJakartaFontFamily = PlusJakarta

@Deprecated("Use PlusJakarta", ReplaceWith("PlusJakarta"))
val InterFontFamily = PlusJakarta

val AppTypography = Typography(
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
