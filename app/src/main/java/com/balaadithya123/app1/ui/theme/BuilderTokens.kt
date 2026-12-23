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
    val transparent: Color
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
    glassTop = Color(0xFFFFFFFF).copy(alpha = 0.90f),
    glassBottom = Color(0xFFFFFFFF).copy(alpha = 0.55f),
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
    sectionGap = 32.dp,
    blockGap = 24.dp,
    carouselGap = 12.dp,
    tile = 64.dp,
    tileSmall = 52.dp,
    tileRadius = 22.dp,
    tileSmallRadius = 18.dp,
    tileGlyph = 30.dp,
    tileSmallGlyph = 24.dp,
    categoryItemWidth = 76.dp,
    categoryGap = 4.dp,
    touch = 48.dp,
    iconButton = 44.dp,
    avatar = 52.dp,
    logoMark = 36.dp,
    navBarHeight = 68.dp,
    navItemHeight = 56.dp,
    orb = 68.dp,
    buttonMinHeight = 52.dp,
    fieldHeight = 60.dp,
    fieldHaloAlpha = 0.08f,
    otpMaxWidth = 52.dp,
    otpHeight = 60.dp,
    contentMaxWidth = 480.dp,
    cardLarge = 28.dp,
    cardMaterial = 24.dp,
    fieldRadius = 20.dp,
    buttonRadius = 18.dp,
    buttonPillRadius = 24.dp,
    otpRadius = 18.dp,
    navBarRadius = 34.dp,
    orbRadius = 34.dp,
    authSheetTop = 32.dp,
    materialCardMin = 132.dp,
    materialCardMax = 152.dp,
    proCardMax = 312.dp,
    proCardFraction = 0.82f,
    materialFraction = 0.40f,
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
    navBottomInset = 12.dp,
    navExtraPadding = 20.dp,
    hairline = 1.dp,
    shadowTileElevation = 10.dp,
    shadowGlassElevation = 18.dp,
    tileBottomShade = 6.dp,
    promoOrbSize = 112.dp,
    promoTitleInset = 96.dp,
    promoBodyInset = 100.dp,
    navFallbackAlpha = 0.88f,
    tileHighlightRadiusFactor = 0.60f,
    narrowHeaderBreakpoint = 340.dp,
    narrowHeaderFontScale = 1.2f,
    materialTitleTwoLines = 44.dp,
    carouselTopPad = 8.dp,
    carouselBottomPad = 32.dp,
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
    rowTile = 48.dp,
    rowGlyph = 22.dp,
    rowCaret = 20.dp,
    rowDividerInset = 76.dp,
    sectionCardRadius = 28.dp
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
    easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f),
    pressScale = 0.95f,
    buttonPressScale = 0.97f,
    pressDurationMs = 180,
    entranceTranslateY = 16.dp,
    entranceDurationMs = 550,
    entranceStaggerMs = 70,
    homeEntranceBlocks = 4,
    homeEntranceStaggerMs = 40,
    floatAmplitude = 9.dp,
    floatDurationMs = 6000,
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
    tile = RoundedCornerShape(22.dp),
    tileSmall = RoundedCornerShape(18.dp),
    cardLarge = RoundedCornerShape(28.dp),
    cardMaterial = RoundedCornerShape(24.dp),
    field = RoundedCornerShape(20.dp),
    button = RoundedCornerShape(18.dp),
    buttonPill = RoundedCornerShape(24.dp),
    otpBox = RoundedCornerShape(18.dp),
    navBar = RoundedCornerShape(34.dp),
    orb = RoundedCornerShape(34.dp),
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
        fontSize = 30.sp, lineHeight = 32.4.sp, letterSpacing = (-1.2).sp
    ),
    authTitle = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 34.sp, lineHeight = 35.7.sp, letterSpacing = (-1.36).sp
    ),
    price = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 38.sp, lineHeight = 38.sp, letterSpacing = (-1.52).sp,
        fontFeatureSettings = "tnum"
    ),
    eta = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 34.sp, lineHeight = 34.sp, letterSpacing = (-1.36).sp,
        fontFeatureSettings = "tnum"
    ),
    wordmark = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 21.sp, lineHeight = 24.sp, letterSpacing = (-0.84).sp
    ),
    title = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 17.sp, lineHeight = 22.sp
    ),
    rowTitle = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 16.sp, lineHeight = 20.sp
    ),
    body = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.Medium,
        fontSize = 15.sp, lineHeight = 21.75.sp
    ),
    button = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 15.sp, lineHeight = 20.sp
    ),
    link = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.Bold,
        fontSize = 14.sp, lineHeight = 20.sp
    ),
    label = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.Medium,
        fontSize = 13.sp, lineHeight = 18.sp
    ),
    caps = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 1.44.sp
    ),
    caption = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 16.sp
    ),
    navLabel = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp, lineHeight = 16.sp
    ),
    navLabelActive = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.ExtraBold,
        fontSize = 12.sp, lineHeight = 16.sp
    ),
    inputText = TextStyle(
        fontFamily = PlusJakarta, fontWeight = FontWeight.Bold,
        fontSize = 17.sp, lineHeight = 24.sp
    )
)
