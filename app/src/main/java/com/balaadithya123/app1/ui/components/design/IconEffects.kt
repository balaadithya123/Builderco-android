package com.balaadithya123.app1.ui.components.design

import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Liquid-glass service icon effect.
 *
 * Ported from the handoff in `docs/icon-fx` (the "Icon effect A / Liquid glass"
 * board): `css/icon-effects.css` (layers, timings) and
 * `tokens/icon-fx-tokens.json` (per-trade colours).
 *
 * The PNG board is the visual truth, so this file reproduces the glass stack
 * layer by layer: tinted body, vivid lower-right orb, hue-shifted upper-left
 * orb, diagonal sheen, inner glow, coloured caustic, conic specular rim,
 * hairline outline and coloured contact/ambient shadow, with the Lucide
 * gradient "jewel" glyph floating 14px above the surface.
 *
 * Satin matte is intentionally not ported: only the glass variant ships.
 */

/** The eight tiles the effect covers (7 trades + the dark "All services"). */
internal enum class IconFxTrade(
    val tokenKey: String,
    val cycleMillis: Int,
    val delayMillis: Long
) {
    ELECTRICIAN("elec", 5_200, 0),
    PLUMBER("plum", 5_600, 400),
    CLEANING("clean", 3_400, 200),
    PAINTING("paint", 6_000, 800),
    CARPENTER("carp", 6_400, 1_200),
    MASON("mason", 4_800, 600),
    AC("ac", 3_800, 0),
    ALL("all", 10_000, 0);

    companion object {
        fun fromCategory(category: String): IconFxTrade = when (category.trim().lowercase()) {
            "electrician", "electrical" -> ELECTRICIAN
            "plumber", "plumbing" -> PLUMBER
            "cleaning" -> CLEANING
            "painting", "paint" -> PAINTING
            "carpenter", "carpentry" -> CARPENTER
            "mason", "masonry" -> MASON
            "ac repair", "ac" -> AC
            // Unknown categories keep the generic dark "All services" look,
            // matching the old fallback in bcTileVisual().
            else -> ALL
        }
    }
}

/**
 * Per-trade colours, stored as the raw CSS token strings from
 * `docs/icon-fx/tokens/icon-fx-tokens.json` so the two can never drift.
 * `IconFxTokensTest` asserts the parity.
 */
internal data class IconFxTokens(
    val hi: String,
    val tint: String,
    val lo: String,
    val deep: String,
    val vivid: String,
    val vivid2: String,
    val orb: String,
    val orb2: String,
    val caustic: String,
    val shadow: String,
    val soft: String,
    val loA: String,
    val glyphTop: String,
    val glyphBottom: String,
    val dark: Boolean
) {
    val hiColor: Color get() = parseCssColor(hi)
    val tintColor: Color get() = parseCssColor(tint)
    val loColor: Color get() = parseCssColor(lo)
    val deepColor: Color get() = parseCssColor(deep)
    val vividColor: Color get() = parseCssColor(vivid)
    val orbColor: Color get() = parseCssColor(orb)
    val orb2Color: Color get() = parseCssColor(orb2)
    val causticColor: Color get() = parseCssColor(caustic)
    val shadowColor: Color get() = parseCssColor(shadow)
    val softColor: Color get() = parseCssColor(soft)
    val loAlphaColor: Color get() = parseCssColor(loA)
    val glyphTopColor: Color get() = parseCssColor(glyphTop)
    val glyphBottomColor: Color get() = parseCssColor(glyphBottom)
}

internal fun iconFxTokens(trade: IconFxTrade): IconFxTokens = when (trade) {
    IconFxTrade.ELECTRICIAN -> IconFxTokens(
        hi = "#FFF7DC", tint = "#FBEFC9", lo = "#F1D689", deep = "#7A5200",
        vivid = "#F5B700", vivid2 = "#FF8A1F",
        orb = "rgba(245,183,0,0.6)", orb2 = "rgba(255,138,31,0.36)",
        caustic = "rgba(249,212,102,0.8)", shadow = "rgba(122,82,0,0.42)",
        soft = "rgba(122,82,0,0.26)", loA = "rgba(122,82,0,0.16)",
        glyphTop = "#FFF1B8", glyphBottom = "#F5B700", dark = false
    )
    IconFxTrade.PLUMBER -> IconFxTokens(
        hi = "#EBF4FC", tint = "#DCE9F5", lo = "#B7D1EC", deep = "#1D4E89",
        vivid = "#3C86E0", vivid2 = "#6C63F0",
        orb = "rgba(60,134,224,0.6)", orb2 = "rgba(108,99,240,0.36)",
        caustic = "rgba(138,182,236,0.8)", shadow = "rgba(29,78,137,0.42)",
        soft = "rgba(29,78,137,0.26)", loA = "rgba(29,78,137,0.16)",
        glyphTop = "#D9E9FF", glyphBottom = "#3C86E0", dark = false
    )
    IconFxTrade.CLEANING -> IconFxTokens(
        hi = "#E9F8F0", tint = "#D9EFE3", lo = "#ABDBC2", deep = "#136B46",
        vivid = "#2DB979", vivid2 = "#17B3B0",
        orb = "rgba(45,185,121,0.6)", orb2 = "rgba(23,179,176,0.36)",
        caustic = "rgba(129,213,175,0.8)", shadow = "rgba(19,107,70,0.42)",
        soft = "rgba(19,107,70,0.26)", loA = "rgba(19,107,70,0.16)",
        glyphTop = "#D3F5E4", glyphBottom = "#2DB979", dark = false
    )
    IconFxTrade.PAINTING -> IconFxTokens(
        hi = "#FFEFE8", tint = "#FBE0D6", lo = "#F2B8A2", deep = "#9A3412",
        vivid = "#F26B3A", vivid2 = "#F0508A",
        orb = "rgba(242,107,58,0.6)", orb2 = "rgba(240,80,138,0.36)",
        caustic = "rgba(247,166,137,0.8)", shadow = "rgba(154,52,18,0.42)",
        soft = "rgba(154,52,18,0.26)", loA = "rgba(154,52,18,0.16)",
        glyphTop = "#FFE0D3", glyphBottom = "#F26B3A", dark = false
    )
    IconFxTrade.CARPENTER -> IconFxTokens(
        hi = "#F9EEDF", tint = "#EFE0CC", lo = "#DCBE96", deep = "#6B4423",
        vivid = "#C98A45", vivid2 = "#B65A3A",
        orb = "rgba(201,138,69,0.6)", orb2 = "rgba(182,90,58,0.36)",
        caustic = "rgba(223,185,143,0.8)", shadow = "rgba(107,68,35,0.42)",
        soft = "rgba(107,68,35,0.26)", loA = "rgba(107,68,35,0.16)",
        glyphTop = "#F6DDBB", glyphBottom = "#C98A45", dark = false
    )
    IconFxTrade.MASON -> IconFxTokens(
        hi = "#FAE9E2", tint = "#F1D9CF", lo = "#E2B3A4", deep = "#8B3A2B",
        vivid = "#D2573F", vivid2 = "#E26A7E",
        orb = "rgba(210,87,63,0.6)", orb2 = "rgba(226,106,126,0.36)",
        caustic = "rgba(228,154,140,0.8)", shadow = "rgba(139,58,43,0.42)",
        soft = "rgba(139,58,43,0.26)", loA = "rgba(139,58,43,0.16)",
        glyphTop = "#F8D3C8", glyphBottom = "#D2573F", dark = false
    )
    IconFxTrade.AC -> IconFxTokens(
        hi = "#E7F6F8", tint = "#D6ECEF", lo = "#A6D4DB", deep = "#0E5C6B",
        vivid = "#25AEC4", vivid2 = "#3C86E0",
        orb = "rgba(37,174,196,0.6)", orb2 = "rgba(60,134,224,0.36)",
        caustic = "rgba(124,206,220,0.8)", shadow = "rgba(14,92,107,0.42)",
        soft = "rgba(14,92,107,0.26)", loA = "rgba(14,92,107,0.16)",
        glyphTop = "#CFF1F6", glyphBottom = "#25AEC4", dark = false
    )
    IconFxTrade.ALL -> IconFxTokens(
        hi = "#4B3E36", tint = "#1A1411", lo = "#0F0B09", deep = "#FFFFFF",
        vivid = "#CF4510", vivid2 = "#A0245C",
        orb = "rgba(207,69,16,.55)", orb2 = "rgba(160,36,92,.4)",
        caustic = "rgba(255,140,90,.55)", shadow = "rgba(26,20,17,.5)",
        soft = "rgba(0,0,0,.35)", loA = "rgba(0,0,0,.45)",
        glyphTop = "#FFFFFF", glyphBottom = "#FFFFFF", dark = true
    )
}

/** Parses the two colour formats used by the handoff tokens (`#RRGGBB`, `rgba(...)`). */
internal fun parseCssColor(value: String): Color {
    val raw = value.trim()
    if (raw.startsWith("#")) {
        val hex = raw.substring(1)
        return when (hex.length) {
            6 -> Color(("FF$hex").toLong(16))
            8 -> Color(hex.toLong(16))
            else -> Color.Unspecified
        }
    }
    if (raw.startsWith("rgba", ignoreCase = true)) {
        val parts = raw.substringAfter('(').substringBefore(')').split(',')
        if (parts.size >= 3) {
            val red = parts[0].trim().toIntOrNull() ?: 0
            val green = parts[1].trim().toIntOrNull() ?: 0
            val blue = parts[2].trim().toIntOrNull() ?: 0
            val alpha = if (parts.size > 3) parts[3].trim().toFloatOrNull() ?: 1f else 1f
            return Color(red, green, blue, (alpha * 255f).roundToInt())
        }
    }
    return Color.Unspecified
}

/** A glyph part: either an SVG path or a rounded rectangle, in the 24x24 view box. */
private sealed interface IconFxShape {
    val filled: Boolean
}

private data class IconFxPathShape(val data: String, override val filled: Boolean) : IconFxShape

private data class IconFxRectShape(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val corner: Float,
    override val filled: Boolean
) : IconFxShape

/**
 * The exact Lucide paths used by `docs/icon-fx/demo.html` (24x24 view box).
 * Filled shapes get the gradient jewel fill plus the dark outline, line-only
 * shapes keep just the outline.
 */
private val IconFxGlyphs: Map<IconFxTrade, List<IconFxShape>> = mapOf(
    IconFxTrade.ELECTRICIAN to listOf(
        IconFxPathShape("M13 2 3 14h9l-1 8 10-12h-9l1-8z", filled = true)
    ),
    IconFxTrade.PLUMBER to listOf(
        IconFxPathShape(
            "M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z",
            filled = true
        )
    ),
    IconFxTrade.CLEANING to listOf(
        IconFxPathShape(
            "m12 3-1.9 5.8a2 2 0 0 1-1.3 1.3L3 12l5.8 1.9a2 2 0 0 1 1.3 1.3L12 21l1.9-5.8a2 2 0 0 1 1.3-1.3L21 12l-5.8-1.9a2 2 0 0 1-1.3-1.3L12 3Z",
            filled = true
        )
    ),
    IconFxTrade.PAINTING to listOf(
        IconFxRectShape(2f, 2f, 16f, 6f, 2f, filled = true),
        IconFxPathShape("M10 16v-2a2 2 0 0 1 2-2h8a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2", filled = false),
        IconFxRectShape(8f, 16f, 4f, 6f, 1f, filled = true)
    ),
    IconFxTrade.CARPENTER to listOf(
        IconFxPathShape("m15 12-8.373 8.373a1 1 0 1 1-3-3L12 9", filled = false),
        IconFxPathShape("m18 15 4-4", filled = false),
        IconFxPathShape(
            "m21.5 11.5-1.914-1.914A2 2 0 0 1 19 8.172V7l-2.26-2.26a6 6 0 0 0-4.202-1.756L9 2.96l.92.82A6.18 6.18 0 0 1 12 8.4V10l2 2h1.172a2 2 0 0 1 1.414.586L18.5 14.5",
            filled = false
        )
    ),
    IconFxTrade.MASON to listOf(
        IconFxRectShape(3f, 3f, 18f, 18f, 2f, filled = true),
        IconFxPathShape("M12 9v6", filled = false),
        IconFxPathShape("M16 15v6", filled = false),
        IconFxPathShape("M16 3v6", filled = false),
        IconFxPathShape("M3 15h18", filled = false),
        IconFxPathShape("M3 9h18", filled = false),
        IconFxPathShape("M8 15v6", filled = false),
        IconFxPathShape("M8 3v6", filled = false)
    ),
    IconFxTrade.AC to listOf(
        IconFxPathShape("M12.8 19.6A2 2 0 1 0 14 16H2", filled = false),
        IconFxPathShape("M17.5 8a2.5 2.5 0 1 1 2 4H2", filled = false),
        IconFxPathShape("M9.8 4.4A2 2 0 1 1 11 8H2", filled = false)
    ),
    IconFxTrade.ALL to listOf(
        IconFxRectShape(3f, 3f, 7f, 7f, 1.5f, filled = false),
        IconFxRectShape(14f, 3f, 7f, 7f, 1.5f, filled = false),
        IconFxRectShape(14f, 14f, 7f, 7f, 1.5f, filled = false),
        IconFxRectShape(3f, 14f, 7f, 7f, 1.5f, filled = false)
    )
)

/** The four-point star used by the cleaning "twinkle" extras. */
private const val IconFxTwinkleStar = "M12 0 15 9 24 12 15 15 12 24 9 15 0 12 9 9z"

/** Parsed lazily: Path is backed by android.graphics.Path, so plain JVM tests never build it. */
private val iconFxPathCache: Map<String, Path> by lazy {
    IconFxGlyphs.values
        .flatten()
        .filterIsInstance<IconFxPathShape>()
        .associate { it.data to PathParser().parsePathString(it.data).toPath() }
        .plus(IconFxTwinkleStar to PathParser().parsePathString(IconFxTwinkleStar).toPath())
}

private fun iconFxPath(data: String): Path = iconFxPathCache.getValue(data)

/** Per-frame glyph state derived from the tile's animation phase (0..1). */
private data class IconFxMotion(
    val scale: Float = 1f,
    val rotation: Float = 0f,
    val translateX: Float = 0f,
    val translateY: Float = 0f,
    val alpha: Float = 1f,
    val spark: Float = 0f,
    val drip: Float = 0f,
    val dripFall: Float = 0f,
    val sparkle: Float = 0f,
    val sparkleSecond: Float = 0f
)

/** Piecewise-linear sample of CSS keyframe stops. */
private fun sample(stops: List<Pair<Float, Float>>, phase: Float): Float {
    if (phase <= stops.first().first) return stops.first().second
    for (index in 1 until stops.size) {
        val (fromFraction, fromValue) = stops[index - 1]
        val (toFraction, toValue) = stops[index]
        if (phase <= toFraction) {
            val span = toFraction - fromFraction
            val ratio = if (span <= 0f) 0f else (phase - fromFraction) / span
            return fromValue + (toValue - fromValue) * ratio
        }
    }
    return stops.last().second
}

private fun iconFxMotion(trade: IconFxTrade, phase: Float): IconFxMotion = when (trade) {
    IconFxTrade.ELECTRICIAN -> IconFxMotion(
        scale = sample(
            listOf(
                0f to 1f, 0.84f to 1f, 0.88f to 1.10f,
                0.92f to 0.96f, 0.96f to 1.06f, 1f to 1f
            ), phase
        ),
        alpha = sample(
            listOf(
                0f to 1f, 0.84f to 1f, 0.88f to 0.5f,
                0.92f to 1f, 0.96f to 0.7f, 1f to 1f
            ), phase
        ),
        spark = sample(
            listOf(
                0f to 0f, 0.84f to 0f, 0.87f to 1f,
                0.93f to 0.9f, 0.97f to 0f, 1f to 0f
            ), phase
        )
    )
    IconFxTrade.PLUMBER -> IconFxMotion(
        rotation = sample(
            listOf(
                0f to 0f, 0.66f to 0f, 0.74f to -16f,
                0.84f to 11f, 0.92f to -5f, 1f to 0f
            ), phase
        ),
        drip = sample(
            listOf(
                0f to 0f, 0.89f to 0f, 0.91f to 1f,
                0.99f to 0.85f, 1f to 0f
            ), phase
        ),
        dripFall = sample(
            listOf(0f to 0f, 0.91f to 0f, 0.99f to 16f, 1f to 16f), phase
        )
    )
    IconFxTrade.CLEANING -> IconFxMotion(
        scale = sample(listOf(0f to 1f, 0.5f to 1.15f, 1f to 1f), phase),
        rotation = sample(listOf(0f to 0f, 0.5f to 14f, 1f to 0f), phase),
        sparkle = sample(listOf(0f to 0f, 0.4f to 1f, 0.6f to 1f, 1f to 0f), phase),
        // The second star runs 1.1s behind on the 3.4s cycle.
        sparkleSecond = sample(
            listOf(0f to 0f, 0.4f to 1f, 0.6f to 1f, 1f to 0f),
            (phase + 1.1f / 3.4f) % 1f
        )
    )
    IconFxTrade.PAINTING -> IconFxMotion(
        translateY = sample(
            listOf(0f to 0f, 0.7f to 0f, 0.8f to -3f, 0.9f to 1f, 1f to 0f), phase
        )
    )
    IconFxTrade.CARPENTER -> IconFxMotion(
        rotation = sample(
            listOf(
                0f to 0f, 0.68f to 0f, 0.76f to -22f,
                0.84f to 8f, 0.92f to -3f, 1f to 0f
            ), phase
        )
    )
    IconFxTrade.MASON -> IconFxMotion(
        translateY = sample(listOf(0f to 0f, 0.5f to -2f, 1f to 0f), phase)
    )
    IconFxTrade.AC -> IconFxMotion(
        translateX = sample(listOf(0f to 0f, 0.5f to 3f, 1f to 0f), phase)
    )
    IconFxTrade.ALL -> IconFxMotion()
}

/**
 * The liquid-glass service tile.
 *
 * @param category trade name, e.g. "Electrician" or "All services".
 * @param tileIndex position in the grid; staggers the idle glint.
 * @param pressed true while the tile is held down (scales and shrinks the shadow).
 */
@Composable
fun LiquidGlassIconTile(
    category: String,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    tileIndex: Int = 0,
    pressed: Boolean = false
) {
    val trade = remember(category) { IconFxTrade.fromCategory(category) }
    val tokens = remember(trade) { iconFxTokens(trade) }
    val animated = rememberAnimationsEnabled()
    val shape = RoundedCornerShape(IconFxTileRadius)

    val transition = rememberInfiniteTransition(label = "iconfx")
    val phaseState = if (animated) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(trade.cycleMillis, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "iconfx_phase"
        )
    } else {
        null
    }
    val glintState = if (animated) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(10_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "iconfx_glint"
        )
    } else {
        null
    }

    // CSS animation-delay, expressed as a phase offset on the same cycle.
    val tradePhase = offsetPhase(phaseState?.value ?: 0f, trade.delayMillis, trade.cycleMillis)
    val glintPhase = offsetPhase(glintState?.value ?: 0f, 2_000L + 1_300L * tileIndex, 10_000)
    val motion = iconFxMotion(trade, tradePhase)
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && animated) 0.95f else 1f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "iconfx_press"
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .shadow(
                    elevation = if (pressed) 3.dp else 9.dp,
                    shape = shape,
                    clip = false,
                    ambientColor = tokens.shadowColor,
                    spotColor = tokens.shadowColor
                )
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .clip(shape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(size)) {
                drawLiquidGlassSurface(tokens, glintSweep(glintPhase))
            }
            IconFxGlyph(
                trade = trade,
                tokens = tokens,
                motion = motion
            )
        }
    }
}

/** Tile geometry from `tokens/icon-fx-tokens.json` (64px tile, 22px radius, 28px glyph). */
private val IconFxTileRadius = 22.dp
private val IconFxGlyphSize = 28.dp

/** Shifts a cycle phase by a CSS animation-delay (same cycle, later start). */
private fun offsetPhase(phase: Float, delayMillis: Long, cycleMillis: Int): Float {
    if (cycleMillis <= 0) return phase
    val offset = delayMillis.toFloat() / cycleMillis.toFloat()
    return ((phase - offset) % 1f + 1f) % 1f
}

/** The CSS sweep only happens in the last 10% of the 10s cycle. */private fun glintSweep(phase: Float): Pair<Float, Float> {
    val sweep = ((phase - 0.90f) / 0.08f).coerceIn(0f, 1f)
    val alpha = when {
        phase <= 0.90f -> 0f
        phase <= 0.92f -> 0.55f * ((phase - 0.90f) / 0.02f)
        phase <= 0.98f -> 0.55f * (1f - (phase - 0.92f) / 0.06f)
        else -> 0f
    }
    return sweep to alpha
}

/** Draws the CSS glass stack: body, orbs, sheen, inner glow, rim, outline, lens, caustic. */
private fun DrawScope.drawLiquidGlassSurface(tokens: IconFxTokens, glint: Pair<Float, Float>) {
    val w = size.width
    val h = size.height
    val radius = IconFxTileRadius.toPx()
    val lipInset = 1.dp.toPx()
    val causticInset = 1.5.dp.toPx()
    val rimInset = 0.75.dp.toPx()
    val outlineInset = 0.25.dp.toPx()

    // Body: linear-gradient(160deg, hi 0%, tint 50%, lo 100%).
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(tokens.hiColor, tokens.tintColor, tokens.loColor),
            start = Offset(w * 0.05f, 0f),
            end = Offset(w * 0.95f, h)
        ),
        size = Size(w, h)
    )
    // Vivid orb behind the surface, lower right.
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(tokens.orbColor, tokens.orbColor.copy(alpha = 0f)),
            center = Offset(w * 0.80f, h * 0.86f),
            radius = w * 0.75f
        ),
        size = Size(w, h)
    )
    // Hue-shifted orb, upper left.
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(tokens.orb2Color, tokens.orb2Color.copy(alpha = 0f)),
            center = Offset(w * 0.14f, h * 0.18f),
            radius = w * 0.60f
        ),
        size = Size(w, h)
    )
    // Light that travels across the surface (static diagonal band).
    drawRect(
        brush = Brush.linearGradient(
            colorStops = arrayOf(
                0.50f to Color.Transparent,
                0.57f to Color.White.copy(alpha = 0.22f),
                0.64f to Color.Transparent
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        ),
        size = Size(w, h)
    )
    // Inner glow: crisp top lip plus a soft light falloff from the top-left.
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0f)),
            startY = 0f,
            endY = h * 0.45f
        ),
        topLeft = Offset(lipInset, lipInset),
        size = Size(w - lipInset * 2f, h - lipInset * 2f),
        cornerRadius = CornerRadius(radius - lipInset, radius - lipInset),
        style = Stroke(width = 2.dp.toPx())
    )
    // Inner glow: coloured caustic along the bottom edge.
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, tokens.causticColor),
            startY = h * 0.45f,
            endY = h
        ),
        topLeft = Offset(causticInset, causticInset),
        size = Size(w - causticInset * 2f, h - causticInset * 2f),
        cornerRadius = CornerRadius(radius - causticInset, radius - causticInset),
        style = Stroke(width = 3.dp.toPx())
    )
    // Specular rim: conic gradient, brightest at the top-left and bottom-right.
    rotate(degrees = -90f, pivot = Offset(w / 2f, h / 2f)) {
        drawRoundRect(
            brush = Brush.sweepGradient(
                colorStops = arrayOf(
                    0f to Color.White.copy(alpha = 0.30f),
                    40f / 360f to Color.White.copy(alpha = 0.12f),
                    90f / 360f to Color.White.copy(alpha = 0.40f),
                    135f / 360f to Color.White.copy(alpha = 1f),
                    180f / 360f to Color.White.copy(alpha = 0.40f),
                    235f / 360f to Color.White.copy(alpha = 0.10f),
                    285f / 360f to Color.White.copy(alpha = 0.60f),
                    318f / 360f to Color.White.copy(alpha = 1f),
                    1f to Color.White.copy(alpha = 0.30f)
                ),
                center = Offset(w / 2f, h / 2f)
            ),
            topLeft = Offset(rimInset, rimInset),
            size = Size(w - rimInset * 2f, h - rimInset * 2f),
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
    // Hairline outline keeps the tile defined on the cream page.
    drawRoundRect(
        color = if (tokens.dark) Color.Black.copy(alpha = 0.5f) else Color(0xFF1A1411).copy(alpha = 0.14f),
        topLeft = Offset(outlineInset, outlineInset),
        size = Size(w - outlineInset * 2f, h - outlineInset * 2f),
        cornerRadius = CornerRadius(radius, radius),
        style = Stroke(width = 0.5.dp.toPx())
    )
    // Soft top lens highlight.
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = if (tokens.dark) 0.34f else 0.82f),
                Color.White.copy(alpha = if (tokens.dark) 0.08f else 0.22f),
                Color.Transparent
            ),
            center = Offset(w * 0.30f, -h * 0.06f),
            radius = w * 0.92f
        ),
        size = Size(w, h)
    )
    // Bright coloured caustic along the bottom edge.
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(tokens.causticColor, Color.Transparent),
            center = Offset(w * 0.64f, h * 1.04f),
            radius = w * 0.56f
        ),
        size = Size(w, h)
    )
    // Rare quiet glint that passes every 10 seconds, staggered per tile.
    val (sweep, alpha) = glint
    if (alpha > 0f) {
        val bandWidth = w * 0.34f
        val bandStart = -w * 0.45f + sweep * bandWidth * 3.4f
        rotate(degrees = -14f, pivot = Offset(w / 2f, h / 2f)) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.70f * alpha),
                        Color.Transparent
                    ),
                    startX = bandStart,
                    endX = bandStart + bandWidth
                ),
                topLeft = Offset(0f, -h * 0.1f),
                size = Size(w, h * 1.2f)
            )
        }
    }
}

/** The gradient "jewel" glyph with its light lip and soft coloured shadow. */
@Composable
private fun IconFxGlyph(
    trade: IconFxTrade,
    tokens: IconFxTokens,
    motion: IconFxMotion
) {
    Canvas(modifier = Modifier.size(IconFxGlyphSize)) {
        val boxPx = size.minDimension
        val viewBoxScale = boxPx / 24f
        val cssUnit = boxPx / 28f
        val strokeWidth = 1.8f
        val shapes = IconFxGlyphs.getValue(trade)
        val origin = when (trade) {
            IconFxTrade.PLUMBER -> Offset(boxPx * 0.30f, boxPx * 0.70f)
            IconFxTrade.CARPENTER -> Offset(boxPx * 0.20f, boxPx * 0.80f)
            else -> Offset(boxPx / 2f, boxPx / 2f)
        }

        // Soft coloured shadow under the glyph.
        withGlyphTransform(origin, motion) {
            translate(top = (if (tokens.dark) 3f else 5f) * cssUnit) {
                scale(viewBoxScale, viewBoxScale, Offset.Zero) {
                    drawGlyphSilhouette(shapes, tokens.softColor, strokeWidth)
                }
            }
        }
        // Crisp light lip under the glyph (dark tiles have none).
        if (!tokens.dark) {
            withGlyphTransform(origin, motion) {
                translate(top = 0.75f * cssUnit) {
                    scale(viewBoxScale, viewBoxScale, Offset.Zero) {
                        drawGlyphSilhouette(shapes, Color.White.copy(alpha = 0.85f), strokeWidth)
                    }
                }
            }
        }
        // The glyph itself: gradient jewel fill plus the dark outline.
        withGlyphTransform(origin, motion) {
            scale(viewBoxScale, viewBoxScale, Offset.Zero) {
                drawGlyph(shapes, tokens, strokeWidth)
            }
        }

        // Extra moving parts live in the 28px glyph box, like the CSS does.
        when (trade) {
            IconFxTrade.ELECTRICIAN -> drawSparks(tokens, motion, cssUnit)
            IconFxTrade.PLUMBER -> drawDrip(tokens, motion, cssUnit)
            IconFxTrade.CLEANING -> drawSparkleStars(tokens, motion, cssUnit)
            else -> Unit
        }
    }
}

/** Applies the CSS transform (rotate, translate, scale) around the glyph origin. */
private inline fun DrawScope.withGlyphTransform(
    origin: Offset,
    motion: IconFxMotion,
    block: DrawScope.() -> Unit
) {
    rotate(motion.rotation, origin) {
        translate(left = motion.translateX, top = motion.translateY) {
            scale(motion.scale, motion.scale, origin) {
                block()
            }
        }
    }
}

private fun DrawScope.drawGlyph(
    shapes: List<IconFxShape>,
    tokens: IconFxTokens,
    strokeWidth: Float
) {
    val jewel = Brush.linearGradient(
        colors = listOf(tokens.glyphTopColor, tokens.glyphBottomColor),
        start = Offset(2.4f, 0f),
        end = Offset(16.8f, 24f)
    )
    shapes.forEach { shape ->
        when (shape) {
            is IconFxPathShape -> {
                val path = iconFxPath(shape.data)
                if (shape.filled) drawPath(path, jewel, alpha = 0.95f)
                drawPath(
                    path = path,
                    color = tokens.deepColor,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            is IconFxRectShape -> {
                val topLeft = Offset(shape.x, shape.y)
                val rectSize = Size(shape.width, shape.height)
                val corners = CornerRadius(shape.corner, shape.corner)
                if (shape.filled) drawRoundRect(jewel, topLeft, rectSize, corners, alpha = 0.95f)
                drawRoundRect(
                    color = tokens.deepColor,
                    topLeft = topLeft,
                    size = rectSize,
                    cornerRadius = corners,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

private fun DrawScope.drawGlyphSilhouette(
    shapes: List<IconFxShape>,
    color: Color,
    strokeWidth: Float
) {
    shapes.forEach { shape ->
        when (shape) {
            is IconFxPathShape -> {
                val path = iconFxPath(shape.data)
                if (shape.filled) drawPath(path, color)
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            is IconFxRectShape -> {
                val topLeft = Offset(shape.x, shape.y)
                val rectSize = Size(shape.width, shape.height)
                val corners = CornerRadius(shape.corner, shape.corner)
                if (shape.filled) drawRoundRect(color, topLeft, rectSize, corners)
                drawRoundRect(
                    color = color,
                    topLeft = topLeft,
                    size = rectSize,
                    cornerRadius = corners,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

/** Three sparks fly out of the bolt while it flickers. */
private fun DrawScope.drawSparks(tokens: IconFxTokens, motion: IconFxMotion, unit: Float) {
    if (motion.spark <= 0.01f) return
    val sparks = listOf(
        Triple(21f, -4f, 35f),
        Triple(26f, 7f, 82f),
        Triple(0f, 9f, -62f)
    )
    sparks.forEach { (left, top, angle) ->
        val x = left * unit
        val y = top * unit
        val pivot = Offset(x + 1.5f * unit, y + 9f * unit)
        rotate(angle, pivot) {
            scale(1f, motion.spark.coerceIn(0.001f, 1f), pivot) {
                drawRoundRect(
                    color = tokens.deepColor,
                    topLeft = Offset(x, y),
                    size = Size(3f * unit, 9f * unit),
                    cornerRadius = CornerRadius(2f * unit, 2f * unit),
                    alpha = motion.spark
                )
            }
        }
    }
}

/** A water drop forms at the wrench and falls after the turn. */
private fun DrawScope.drawDrip(tokens: IconFxTokens, motion: IconFxMotion, unit: Float) {
    if (motion.drip <= 0.01f) return
    val center = Offset(24.5f * unit, 14.5f * unit)
    translate(top = motion.dripFall * unit) {
        rotate(45f, center) {
            scale(motion.drip, motion.drip, center) {
                drawRoundRect(
                    color = tokens.vividColor,
                    topLeft = Offset(21f * unit, 11f * unit),
                    size = Size(7f * unit, 7f * unit),
                    cornerRadius = CornerRadius(3.5f * unit, 3.5f * unit),
                    alpha = motion.drip
                )
            }
        }
    }
}

/** Two tiny stars pop around the cleaning sparkle. */
private fun DrawScope.drawSparkleStars(tokens: IconFxTokens, motion: IconFxMotion, unit: Float) {
    val star = iconFxPath(IconFxTwinkleStar)
    fun drawStar(left: Float, top: Float, starSize: Float, visibility: Float) {
        if (visibility <= 0.01f) return
        val x = left * unit
        val y = top * unit
        val size = starSize * unit
        val center = Offset(x + size / 2f, y + size / 2f)
        scale(visibility, visibility, center) {
            scale(size / 24f, size / 24f, Offset.Zero) {
                drawPath(star, tokens.vividColor, alpha = visibility)
            }
        }
    }
    drawStar(22f, -5f, 8f, motion.sparkle)
    drawStar(-4f, 22f, 6f, motion.sparkleSecond)
}

/** "Remove animations" in accessibility switches the system animator scale to 0. */
@Composable
private fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) > 0f
        }.getOrDefault(true)
    }
}
