package com.balaadithya123.app1.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.R

/**
 * Every raw colour, size, radius, duration and font size in the app lives in
 * this file and in [BuilderTheme]. Composables must read the tokens, never
 * repeat a literal. Values are copied 1:1 from docs/design/design-tokens.json.
 */

@Immutable
data class BuilderColors(
    val bgTop: Color,
    val bgBottom: Color,
    val bgGlow: Color,
    val ink: Color,
    val ink2: Color,
    val accent: Color,
    val accentText: Color,
    val accentLight: Color,
    val ok: Color,
    val okOnDark: Color,
    val fieldBorder: Color,
    val divider: Color,
    val line: Color,
    val avatarBg: Color,
    val iconButtonBg: Color,
    val inkGradientStart: Color,
    val inkGradientEnd: Color,
    val tileGradientStart: Color,
    val tileGradientEnd: Color,
    val glassTop: Color,
    val glassBottom: Color,
    val navGlassTop: Color,
    val navGlassBottom: Color,
    val navActivePill: Color,
    val navActiveStroke: Color,
    val navText: Color,
    val orbInner: Color,
    val orbOuter: Color,
    val onAccent: Color,
    val onInk: Color,
    val onInkMuted: Color,
    val warn: Color,
    val white: Color,
    val transparent: Color,
    val isDark: Boolean = false
)

val BuilderColorTokens = BuilderColors(
    bgTop = Color(0xFFFCF9F4),
    bgBottom = Color(0xFFF3EBE1),
    bgGlow = Color(0x1ACF4510),
    ink = Color(0xFF1A1411),
    ink2 = Color(0xFF5C4F45),
    accent = Color(0xFFCF4510),
    accentText = Color(0xFFB23A0B),
    accentLight = Color(0xFFFF9A6B),
    ok = Color(0xFF0F7A3E),
    okOnDark = Color(0xFF6BD39A),
    fieldBorder = Color(0xFF8A7B6E),
    divider = Color(0xFFE6DACD),
    line = Color(0xFFD9CABB).copy(alpha = 0.65f),
    avatarBg = Color(0xFFEADFD3),
    iconButtonBg = Color(0xFFF5EEE6).copy(alpha = 0.90f),
    inkGradientStart = Color(0xFF3A2A21),
    inkGradientEnd = Color(0xFF1A1411),
    tileGradientStart = Color(0xFFFFFFFF),
    tileGradientEnd = Color(0xFFF2E9DE),
    glassTop = Color(0xFFFFFEFD),
    glassBottom = Color(0xFFFBF7F3),
    navGlassTop = Color(0xFFFFFFFF).copy(alpha = 0.50f),
    navGlassBottom = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    navActivePill = Color(0xFFFFFFFF).copy(alpha = 0.55f),
    navActiveStroke = Color(0xFFCF4510).copy(alpha = 0.22f),
    navText = Color(0xFF2A211B),
    orbInner = Color(0xFFFF9A6B),
    orbOuter = Color(0xFFCF4510),
    onAccent = Color(0xFFFFFFFF),
    onInk = Color(0xFFFFFFFF),
    onInkMuted = Color(0xFFFFFFFF).copy(alpha = 0.78f),
    warn = Color(0xFF9A3412),
    white = Color(0xFFFFFFFF),
    transparent = Color(0x00000000)
)

/** Warm charcoal version of the same identity. `white` is the card surface. */
val BuilderDarkColorTokens = BuilderColors(
    bgTop = Color(0xFF191411),
    bgBottom = Color(0xFF100D0B),
    bgGlow = Color(0x26CF4510),
    ink = Color(0xFFF6F0E9),
    ink2 = Color(0xFFC4B6A9),
    accent = Color(0xFFD24812),
    accentText = Color(0xFFFF9A6B),
    accentLight = Color(0xFFFF9A6B),
    ok = Color(0xFF6BD39A),
    okOnDark = Color(0xFF0F7A3E),
    fieldBorder = Color(0xFF8F8074),
    divider = Color(0xFF3A3029),
    line = Color(0xFF55463A).copy(alpha = 0.70f),
    avatarBg = Color(0xFF372D26),
    iconButtonBg = Color(0xFF2A231E).copy(alpha = 0.92f),
    // Emphasis panels invert in dark, so they pair with a dark `onInk`.
    inkGradientStart = Color(0xFFF8F2EB),
    inkGradientEnd = Color(0xFFE8DED3),
    tileGradientStart = Color(0xFF2E2621),
    tileGradientEnd = Color(0xFF231D19),
    glassTop = Color(0xFF26201B),
    glassBottom = Color(0xFF201A16),
    navGlassTop = Color(0xFF342B25).copy(alpha = 0.72f),
    navGlassBottom = Color(0xFF26201B).copy(alpha = 0.60f),
    navActivePill = Color(0xFFFFFFFF).copy(alpha = 0.10f),
    navActiveStroke = Color(0xFFCF4510).copy(alpha = 0.50f),
    navText = Color(0xFFEDE4DA),
    orbInner = Color(0xFFFF9A6B),
    orbOuter = Color(0xFFCF4510),
    onAccent = Color(0xFFFFFFFF),
    onInk = Color(0xFF1A1411),
    onInkMuted = Color(0xFF1A1411).copy(alpha = 0.72f),
    warn = Color(0xFFFFA684),
    white = Color(0xFF231D19),
    transparent = Color(0x00000000),
    isDark = true
)

@Immutable
data class BuilderDimens(
    val gutter: Dp,
    val sectionGap: Dp,
    val blockGap: Dp,
    val carouselGap: Dp,
    val tile: Dp,
    val tileSmall: Dp,
    val tileRadius: Dp,
    val tileSmallRadius: Dp,
    val tileGlyph: Dp,
    val tileSmallGlyph: Dp,
    val categoryItemWidth: Dp,
    val categoryGap: Dp,
    val touch: Dp,
    val iconButton: Dp,
    val avatar: Dp,
    val logoMark: Dp,
    val navBarHeight: Dp,
    val navItemHeight: Dp,
    val orb: Dp,
    val buttonMinHeight: Dp,
    val fieldHeight: Dp,
    val fieldHaloAlpha: Float,
    val otpMaxWidth: Dp,
    val otpHeight: Dp,
    val contentMaxWidth: Dp,
    val cardLarge: Dp,
    val cardMaterial: Dp,
    val fieldRadius: Dp,
    val buttonRadius: Dp,
    val buttonPillRadius: Dp,
    val otpRadius: Dp,
    val navBarRadius: Dp,
    val orbRadius: Dp,
    val authSheetTop: Dp,
    val materialCardMin: Dp,
    val materialCardMax: Dp,
    val proCardMax: Dp,
    val proCardFraction: Float,
    val materialFraction: Float,
    val iconButtonBorder: Dp,
    val fieldBorder: Dp,
    val focusRing: Dp,
    val focusHalo: Dp,
    val ringInner: Dp,
    val ringOuter: Dp,
    val accentUnderlineWidth: Dp,
    val accentUnderlineHeight: Dp,
    val availabilityDot: Dp,
    val otpGap: Dp,
    val sheetBottomMin: Dp,
    val navBottomInset: Dp,
    val navExtraPadding: Dp,
    val hairline: Dp,
    val shadowTileElevation: Dp,
    val shadowGlassElevation: Dp,
    val tileBottomShade: Dp,
    val promoOrbSize: Dp,
    val promoTitleInset: Dp,
    val promoBodyInset: Dp,
    val navFallbackAlpha: Float,
    val tileHighlightRadiusFactor: Float,
    val narrowHeaderBreakpoint: Dp,
    val narrowHeaderFontScale: Float,
    val materialTitleTwoLines: Dp,
    val carouselTopPad: Dp,
    val carouselBottomPad: Dp,
    val compactBreakpoint: Dp,
    val compactHeightBreakpoint: Dp,
    val expandedBreakpoint: Dp,
    val gutterWide: Dp,
    val contentMaxWidthMedium: Dp,
    val contentMaxWidthExpanded: Dp,
    val navBarMaxWidth: Dp,
    val signInCardMax: Dp,
    val signInTilesArea: Dp,
    val signInCardPadding: Dp,
    val signInCardBottomMargin: Dp,
    val rowMinHeight: Dp,
    val rowTile: Dp,
    val rowGlyph: Dp,
    val rowCaret: Dp,
    val rowDividerInset: Dp,
    val sectionCardRadius: Dp
)

val BuilderDimensTokens = BuilderDimens(
    gutter = 20.dp,
    sectionGap = 24.dp,
    blockGap = 20.dp,
    carouselGap = 12.dp,
    tile = 58.dp,
    tileSmall = 44.dp,
    tileRadius = 19.dp,
    tileSmallRadius = 15.dp,
    tileGlyph = 26.dp,
    tileSmallGlyph = 22.dp,
    categoryItemWidth = 72.dp,
    categoryGap = 4.dp,
    touch = 48.dp,
    iconButton = 42.dp,
    avatar = 44.dp,
    logoMark = 36.dp,
    navBarHeight = 62.dp,
    navItemHeight = 50.dp,
    orb = 58.dp,
    buttonMinHeight = 50.dp,
    fieldHeight = 54.dp,
    fieldHaloAlpha = 0.08f,
    otpMaxWidth = 52.dp,
    otpHeight = 60.dp,
    contentMaxWidth = 480.dp,
    cardLarge = 24.dp,
    cardMaterial = 20.dp,
    fieldRadius = 16.dp,
    buttonRadius = 16.dp,
    buttonPillRadius = 24.dp,
    otpRadius = 18.dp,
    navBarRadius = 31.dp,
    orbRadius = 29.dp,
    authSheetTop = 32.dp,
    materialCardMin = 136.dp,
    materialCardMax = 164.dp,
    proCardMax = 340.dp,
    proCardFraction = 0.90f,
    materialFraction = 0.42f,
    iconButtonBorder = 1.dp,
    fieldBorder = 1.5.dp,
    focusRing = 2.5.dp,
    focusHalo = 5.dp,
    ringInner = 2.dp,
    ringOuter = 2.dp,
    accentUnderlineWidth = 28.dp,
    accentUnderlineHeight = 3.dp,
    availabilityDot = 8.dp,
    otpGap = 8.dp,
    sheetBottomMin = 24.dp,
    navBottomInset = 10.dp,
    navExtraPadding = 12.dp,
    hairline = 1.dp,
    shadowTileElevation = 5.dp,
    shadowGlassElevation = 6.dp,
    tileBottomShade = 4.dp,
    promoOrbSize = 92.dp,
    promoTitleInset = 96.dp,
    promoBodyInset = 100.dp,
    navFallbackAlpha = 0.96f,
    tileHighlightRadiusFactor = 0.60f,
    narrowHeaderBreakpoint = 340.dp,
    narrowHeaderFontScale = 1.2f,
    materialTitleTwoLines = 44.dp,
    carouselTopPad = 4.dp,
    carouselBottomPad = 14.dp,
    compactBreakpoint = 600.dp,
    compactHeightBreakpoint = 480.dp,
    expandedBreakpoint = 840.dp,
    gutterWide = 32.dp,
    contentMaxWidthMedium = 760.dp,
    contentMaxWidthExpanded = 960.dp,
    navBarMaxWidth = 560.dp,
    signInCardMax = 460.dp,
    signInTilesArea = 520.dp,
    signInCardPadding = 32.dp,
    signInCardBottomMargin = 40.dp,
    rowMinHeight = 64.dp,
    rowTile = 44.dp,
    rowGlyph = 22.dp,
    rowCaret = 20.dp,
    rowDividerInset = 72.dp,
    sectionCardRadius = 24.dp
)

@Immutable
data class BuilderMotion(
    val easing: Easing,
    val pressScale: Float,
    val buttonPressScale: Float,
    val pressDurationMs: Int,
    val entranceTranslateY: Dp,
    val entranceDurationMs: Int,
    val entranceStaggerMs: Int,
    val homeEntranceBlocks: Int,
    val homeEntranceStaggerMs: Int,
    val floatAmplitude: Dp,
    val floatDurationMs: Int,
    val floatStaggerMs: List<Int>,
    val floatBaseRotationDeg: List<Float>,
    val ctaShineWidthFraction: Float,
    val ctaShinePeriodMs: Int,
    val ctaShineStartDelayMs: Int,
    val caretBlinkMs: Int,
    val otpDigitPopMs: Int,
    val otpDigitPopScaleFrom: Float,
    val focusRingMs: Int,
    val wrongCodeShakeDp: Dp
)

val BuilderMotionTokens = BuilderMotion(
    easing = CubicBezierEasing(0.24f, 1f, 0.4f, 1f),
    pressScale = 0.95f,
    buttonPressScale = 0.97f,
    pressDurationMs = 180,
    entranceTranslateY = 24.dp,
    entranceDurationMs = 420,
    entranceStaggerMs = 60,
    homeEntranceBlocks = 4,
    homeEntranceStaggerMs = 70,
    floatAmplitude = 9.dp,
    floatDurationMs = 2800,
    floatStaggerMs = listOf(0, 800, 1600, 400, 1200, 2000),
    floatBaseRotationDeg = listOf(-8f, 7f, -4f, 9f, 6f, -7f),
    ctaShineWidthFraction = 0.4f,
    ctaShinePeriodMs = 5000,
    ctaShineStartDelayMs = 1200,
    caretBlinkMs = 1000,
    otpDigitPopMs = 300,
    otpDigitPopScaleFrom = 0.6f,
    focusRingMs = 200,
    wrongCodeShakeDp = 6.dp
)

@Immutable
data class BuilderShapes(
    val tile: RoundedCornerShape,
    val tileSmall: RoundedCornerShape,
    val cardLarge: RoundedCornerShape,
    val cardMaterial: RoundedCornerShape,
    val field: RoundedCornerShape,
    val button: RoundedCornerShape,
    val buttonPill: RoundedCornerShape,
    val otpBox: RoundedCornerShape,
    val navBar: RoundedCornerShape,
    val orb: RoundedCornerShape,
    val authSheet: RoundedCornerShape,
    val authCard: RoundedCornerShape,
    val pill: RoundedCornerShape
)

val BuilderShapeTokens = BuilderShapes(
    tile = RoundedCornerShape(19.dp),
    tileSmall = RoundedCornerShape(15.dp),
    cardLarge = RoundedCornerShape(24.dp),
    cardMaterial = RoundedCornerShape(20.dp),
    field = RoundedCornerShape(16.dp),
    button = RoundedCornerShape(16.dp),
    buttonPill = RoundedCornerShape(24.dp),
    otpBox = RoundedCornerShape(18.dp),
    navBar = RoundedCornerShape(31.dp),
    orb = RoundedCornerShape(29.dp),
    authSheet = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    authCard = RoundedCornerShape(32.dp),
    pill = RoundedCornerShape(percent = 50)
)

/** One family: Plus Jakarta Sans, weights 500 / 600 / 700 / 800. */
val PlusJakarta = FontFamily(
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold)
)

@Immutable
data class BuilderTypographyTokens(
    val display: TextStyle,
    val authTitle: TextStyle,
    val price: TextStyle,
    val eta: TextStyle,
    val wordmark: TextStyle,
    val title: TextStyle,
    val rowTitle: TextStyle,
    val body: TextStyle,
    val button: TextStyle,
    val link: TextStyle,
    val label: TextStyle,
    val caps: TextStyle,
    val caption: TextStyle,
    val navLabel: TextStyle,
    val navLabelActive: TextStyle,
    val inputText: TextStyle
)

val BuilderTypeTokens = BuilderTypographyTokens(
    display = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 25.sp, lineHeight = 30.sp, letterSpacing = (-0.5).sp
    ),
    authTitle = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 29.sp, lineHeight = 34.sp, letterSpacing = (-0.6).sp
    ),
    price = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 27.sp, lineHeight = 31.sp, letterSpacing = (-0.7).sp,
        fontFeatureSettings = "tnum"
    ),
    eta = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp, lineHeight = 32.sp, letterSpacing = (-0.8).sp,
        fontFeatureSettings = "tnum"
    ),
    wordmark = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp, lineHeight = 24.sp, letterSpacing = (-0.5).sp
    ),
    title = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 16.sp, lineHeight = 21.sp
    ),
    rowTitle = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 15.sp, lineHeight = 20.sp
    ),
    body = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.Medium,
        fontSize = 14.sp, lineHeight = 21.sp
    ),
    button = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 14.sp, lineHeight = 19.sp
    ),
    link = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.Bold,
        fontSize = 13.sp, lineHeight = 18.sp
    ),
    label = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp, lineHeight = 17.sp
    ),
    caps = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = 1.2.sp
    ),
    caption = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp, lineHeight = 15.sp
    ),
    navLabel = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp, lineHeight = 14.sp
    ),
    navLabelActive = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 11.sp, lineHeight = 14.sp
    ),
    inputText = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.Bold,
        fontSize = 15.sp, lineHeight = 21.sp
    )
)
