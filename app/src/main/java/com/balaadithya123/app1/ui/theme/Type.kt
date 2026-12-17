@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package com.balaadithya123.app1.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.R

// Two families, matching the Home redesign:
//  - Bricolage Grotesque for display, headings and numerals (tight, characterful)
//  - Inter for body copy, labels and controls (neutral, legible at 13-15sp)
// Both are variable fonts; each weight is pinned on the wght axis so the platform
// renders the drawn weight instead of faking bold with stroke widening.
private fun display(weight: FontWeight) = Font(
    resId = R.font.bricolage_grotesque,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

private fun body(weight: FontWeight) = Font(
    resId = R.font.inter,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

val DisplayFontFamily = FontFamily(
    display(FontWeight.Normal),
    display(FontWeight.Medium),
    display(FontWeight.SemiBold),
    display(FontWeight.Bold),
    display(FontWeight.ExtraBold)
)

val BodyFontFamily = FontFamily(
    body(FontWeight.Normal),
    body(FontWeight.Medium),
    body(FontWeight.SemiBold),
    body(FontWeight.Bold),
    body(FontWeight.ExtraBold)
)

// Legacy names kept so older screens keep compiling during the redesign.
@Deprecated("Use DisplayFontFamily", ReplaceWith("DisplayFontFamily"))
val SpaceGroteskFontFamily = DisplayFontFamily

@Deprecated("Use BodyFontFamily", ReplaceWith("BodyFontFamily"))
val PlusJakartaFontFamily = BodyFontFamily

@Deprecated("Use BodyFontFamily", ReplaceWith("BodyFontFamily"))
val InterFontFamily = BodyFontFamily

val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp,
        lineHeight = 38.sp,
        letterSpacing = (-1.1).sp
    ),
    displayMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.8).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.5).sp
    ),
    titleLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.4).sp
    ),
    titleMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.2).sp
    ),
    bodyLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    )
)
