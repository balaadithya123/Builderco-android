package com.balaadithya123.app1.ui.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.balaadithya123.app1.R
import com.balaadithya123.app1.ui.theme.BuilderTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

/* ------------------------------------------------------------------------- */
/* Motion helpers                                                            */
/* ------------------------------------------------------------------------- */

@Composable
fun Modifier.pressScale(
    source: MutableInteractionSource,
    scale: Float = BuilderTheme.motion.pressScale
): Modifier {
    val pressed by source.collectIsPressedAsState()
    val motion = BuilderTheme.motion
    val value by animateFloatAsState(
        targetValue = if (pressed) scale else 1f,
        animationSpec = tween(motion.pressDurationMs, easing = motion.easing),
        label = "press"
    )
    return graphicsLayer { scaleX = value; scaleY = value }
}

/** Entrance: alpha 0 -> 1 and 16dp down -> 0, staggered, final state on reduced motion. */
@Composable
fun Modifier.entrance(index: Int, staggerMs: Int = BuilderTheme.motion.entranceStaggerMs): Modifier {
    val motion = BuilderTheme.motion
    val reduced = BuilderTheme.reducedMotion
    val density = LocalDensity.current
    var shown by remember { mutableStateOf(reduced) }
    LaunchedEffect(Unit) {
        if (!reduced) {
            delay(index * staggerMs.toLong())
            shown = true
        }
    }
    val alpha by animateFloatAsState(
        if (shown) 1f else 0f,
        tween(motion.entranceDurationMs, easing = motion.easing),
        label = "entranceAlpha"
    )
    val translatePx = with(density) { motion.entranceTranslateY.toPx() }
    val translate by animateFloatAsState(
        if (shown) 0f else translatePx,
        tween(motion.entranceDurationMs, easing = motion.easing),
        label = "entranceY"
    )
    return graphicsLayer { this.alpha = alpha; translationY = translate }
}

/* ------------------------------------------------------------------------- */
/* Surface + tile                                                            */
/* ------------------------------------------------------------------------- */

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = BuilderTheme.shapes.cardLarge,
    contentPadding: PaddingValues = PaddingValues(),
    content: @Composable () -> Unit
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    Box(
        modifier = modifier
            .shadow(
                elevation = dimens.shadowGlassElevation,
                shape = shape,
                ambientColor = colors.ink.copy(alpha = 0.18f),
                spotColor = colors.ink.copy(alpha = 0.30f)
            )
            .clip(shape)
            .drawBehind {
                val radius = CornerRadius(shape.topStart.toPx(size, this), shape.topStart.toPx(size, this))
                // Rounded gradient: never a raw rectangle inside the rounded card.
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(colors.glassTop, colors.glassBottom),
                        start = Offset.Zero,
                        end = Offset(size.width * 0.36f, size.height)
                    ),
                    cornerRadius = radius
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(colors.white.copy(alpha = 0.55f), colors.transparent),
                        startY = 0f,
                        endY = size.height * 0.35f
                    ),
                    cornerRadius = radius
                )
                drawRoundRect(
                    color = colors.white.copy(alpha = 0.60f),
                    topLeft = Offset(dimens.hairline.toPx(), dimens.hairline.toPx()),
                    size = Size(size.width - dimens.hairline.toPx() * 2, size.height - dimens.hairline.toPx() * 2),
                    cornerRadius = radius,
                    style = Stroke(width = dimens.hairline.toPx())
                )
                drawRoundRect(
                    color = colors.line,
                    cornerRadius = radius,
                    style = Stroke(width = dimens.hairline.toPx())
                )
            }
    ) {
        Box(Modifier.padding(contentPadding)) { content() }
    }
}

/**
 * The one neutral tile: cream gradient, top lens highlight, bottom shade,
 * hairline outline. Selected turns the same tile into the ink gradient with a
 * white glyph and a double ring. No per-category colour exists.
 */
@Composable
fun BuilderTile(
    iconRes: Int,
    modifier: Modifier = Modifier,
    size: Dp = BuilderTheme.dimens.tile,
    selected: Boolean = false,
    contentDescription: String? = null,
    onClick: (() -> Unit)? = null
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val shapes = BuilderTheme.shapes
    val isBig = size == dimens.tile
    val isRow = size == dimens.rowTile
    val shape = if (isBig) shapes.tile else shapes.tileSmall
    val radiusPx = if (isBig) dimens.tileRadius else dimens.tileSmallRadius
    val glyph = when {
        isBig -> dimens.tileGlyph
        isRow -> dimens.rowGlyph
        else -> dimens.tileSmallGlyph
    }
    val interaction = remember { MutableInteractionSource() }
    val clickable = if (onClick != null) {
        Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
    } else Modifier

    Box(
        modifier = modifier
            .size(size)
            .pressScale(interaction)
            .shadow(
                elevation = dimens.shadowTileElevation,
                shape = shape,
                ambientColor = colors.ink.copy(alpha = 0.20f),
                spotColor = colors.ink.copy(alpha = 0.45f)
            )
            .clip(shape)
            .then(clickable)
            .drawBehind {
                val corner = CornerRadius(radiusPx.toPx(), radiusPx.toPx())
                val start = if (selected) colors.inkGradientStart else colors.tileGradientStart
                val end = if (selected) colors.inkGradientEnd else colors.tileGradientEnd
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(start, end),
                        start = Offset.Zero,
                        end = Offset(this.size.width * 0.34f, this.size.height)
                    ),
                    cornerRadius = corner
                )
                if (!selected) {
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(colors.white.copy(alpha = 0.70f), colors.transparent),
                            center = Offset(this.size.width / 2f, 0f),
                            radius = this.size.height * dimens.tileHighlightRadiusFactor
                        ),
                        cornerRadius = corner
                    )
                    drawLine(
                        color = colors.white.copy(alpha = 0.90f),
                        start = Offset(radiusPx.toPx(), dimens.hairline.toPx()),
                        end = Offset(this.size.width - radiusPx.toPx(), dimens.hairline.toPx()),
                        strokeWidth = dimens.hairline.toPx()
                    )
                    val shadeTop = this.size.height - dimens.tileBottomShade.toPx()
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(colors.transparent, colors.ink.copy(alpha = 0.18f)),
                            startY = shadeTop,
                            endY = this.size.height
                        ),
                        topLeft = Offset(0f, shadeTop),
                        size = Size(this.size.width, dimens.tileBottomShade.toPx()),
                        cornerRadius = corner
                    )
                }
                drawRoundRect(
                    color = colors.line,
                    cornerRadius = corner,
                    style = Stroke(width = dimens.hairline.toPx())
                )
                if (selected) {
                    drawRoundRect(
                        color = colors.white,
                        topLeft = Offset(dimens.ringInner.toPx() / 2, dimens.ringInner.toPx() / 2),
                        size = Size(this.size.width - dimens.ringInner.toPx(), this.size.height - dimens.ringInner.toPx()),
                        cornerRadius = corner,
                        style = Stroke(width = dimens.ringInner.toPx())
                    )
                    drawRoundRect(
                        color = colors.ink,
                        topLeft = Offset(dimens.ringInner.toPx() + dimens.ringOuter.toPx() / 2, dimens.ringInner.toPx() + dimens.ringOuter.toPx() / 2),
                        size = Size(
                            this.size.width - dimens.ringInner.toPx() * 2 - dimens.ringOuter.toPx(),
                            this.size.height - dimens.ringInner.toPx() * 2 - dimens.ringOuter.toPx()
                        ),
                        cornerRadius = corner,
                        style = Stroke(width = dimens.ringOuter.toPx())
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            modifier = Modifier.size(glyph),
            colorFilter = ColorFilter.tint(if (selected) colors.onInk else colors.ink)
        )
    }
}

@Composable
fun BuilderIconButton(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = BuilderTheme.colors.ink
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(dimens.touch)
            .pressScale(interaction)
            .clip(CircleShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(dimens.iconButton)
                .clip(CircleShape)
                .background(colors.iconButtonBg)
                .border(dimens.iconButtonBorder, colors.line, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                modifier = Modifier.size(dimens.tileSmallGlyph),
                colorFilter = ColorFilter.tint(tint)
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Headers, tabs, buttons                                                    */
/* ------------------------------------------------------------------------- */

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val type = BuilderTheme.type
    val shapes = BuilderTheme.shapes
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = dimens.touch),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            style = type.caps,
            color = colors.ink2,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onAction != null) {
            val actionInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .heightIn(min = dimens.touch)
                    .pressScale(actionInteraction)
                    .clip(shapes.pill)
                    .clickable(
                        interactionSource = actionInteraction,
                        indication = null,
                        onClick = onAction
                    )
                    .padding(horizontal = dimens.hairline),
                contentAlignment = Alignment.Center
            ) {
                Text(text = actionLabel, style = type.link, color = colors.accentText, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun CategoryTab(
    label: String,
    iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val type = BuilderTheme.type
    val shapes = BuilderTheme.shapes
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .width(dimens.categoryItemWidth)
            .pressScale(interaction)
            .semantics(mergeDescendants = true) {
                role = Role.Tab
                this.selected = selected
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = dimens.categoryGap),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BuilderTile(iconRes = iconRes, selected = selected)
        Spacer(Modifier.height(dimens.hairline * 2))
        Text(
            text = label,
            style = type.label.copy(fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium),
            color = colors.ink,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(dimens.hairline * 2))
        Box(
            modifier = Modifier
                .width(dimens.accentUnderlineWidth)
                .height(dimens.accentUnderlineHeight)
                .clip(RoundedCornerShape(dimens.hairline * 2))
                .background(if (selected) colors.accent else colors.transparent)
        )
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    showArrow: Boolean = true,
    shine: Boolean = true
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val motion = BuilderTheme.motion
    val type = BuilderTheme.type
    val shapes = BuilderTheme.shapes
    val interaction = remember { MutableInteractionSource() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle.currentStateAsState().value
    val reduced = BuilderTheme.reducedMotion

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimens.buttonMinHeight)
            .pressScale(interaction, motion.buttonPressScale)
            .shadow(
                elevation = dimens.shadowTileElevation,
                shape = shapes.button,
                ambientColor = colors.accent.copy(alpha = 0.45f),
                spotColor = colors.accent.copy(alpha = 0.70f)
            )
            .clip(shapes.button)
            .background(if (enabled) colors.accent else colors.accent.copy(alpha = 0.55f))
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled && !loading,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        val fullWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val bandWidth = maxWidth * motion.ctaShineWidthFraction
        if (shine && enabled && !reduced && lifecycle == Lifecycle.State.RESUMED) {
            val transition = rememberInfiniteTransition(label = "shine")
            val travel by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(motion.ctaShinePeriodMs, easing = motion.easing),
                    repeatMode = RepeatMode.Restart,
                    initialStartOffset = StartOffset(motion.ctaShineStartDelayMs)
                ),
                label = "shineX"
            )
            Box(
                modifier = Modifier
                    .width(bandWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        translationX = -bandWidth.toPx() + travel * (fullWidthPx + bandWidth.toPx())
                        rotationZ = -18f
                    }
                    .background(
                        Brush.horizontalGradient(
                            listOf(colors.transparent, colors.white.copy(alpha = 0.35f), colors.transparent)
                        )
                    )
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = dimens.blockGap)
        ) {
            if (loading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.size(dimens.tileSmallGlyph),
                    color = colors.onAccent,
                    strokeWidth = dimens.ringOuter
                )
                Spacer(Modifier.width(dimens.carouselGap))
            }
            Text(
                text = text,
                style = type.button,
                color = colors.onAccent,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (showArrow && !loading) {
                Spacer(Modifier.width(dimens.carouselGap))
                Image(
                    painter = painterResource(R.drawable.ph_arrow_right_bold),
                    contentDescription = null,
                    modifier = Modifier.size(dimens.tileSmallGlyph * 0.7f),
                    colorFilter = ColorFilter.tint(colors.onAccent)
                )
            }
        }
    }
}

@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconRes: Int? = null,
    enabled: Boolean = true
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val shapes = BuilderTheme.shapes
    val type = BuilderTheme.type
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimens.buttonMinHeight)
            .pressScale(interaction, BuilderTheme.motion.buttonPressScale)
            .clip(shapes.button)
            .background(colors.white.copy(alpha = 0.70f))
            .border(dimens.fieldBorder, colors.ink, shapes.button)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = dimens.blockGap),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (iconRes != null) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(dimens.tileSmallGlyph * 0.8f),
                colorFilter = ColorFilter.tint(colors.ink)
            )
            Spacer(Modifier.width(dimens.carouselGap))
        }
        Text(text = text, style = type.button, color = colors.ink, textAlign = TextAlign.Center)
    }
}

/* ------------------------------------------------------------------------- */
/* Cards                                                                     */
/* ------------------------------------------------------------------------- */

@Composable
fun PromoCard(
    onFindPro: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val type = BuilderTheme.type
    val shapes = BuilderTheme.shapes
    val adaptation = rememberAdaptiveMetrics()
    val wide = adaptation.widthClass != WindowWidthClass.Compact
    val orbRadiusPx = with(LocalDensity.current) { dimens.promoOrbSize.toPx() }
    Box(modifier = modifier.fillMaxWidth().clip(shapes.cardLarge)) {
        GlassSurface(
            shape = shapes.cardLarge,
            contentPadding = PaddingValues(dimens.blockGap)
        ) {
            Column {
                Text(
                    text = buildAnnotatedString {
                        append(stringResource(R.string.promo_title_line1))
                        append(" ")
                        append(stringResource(R.string.promo_title_people))
                        if (wide) append(" ") else append("\n")
                        withStyle(SpanStyle(color = colors.accent)) {
                            append(stringResource(R.string.promo_title_the))
                            append(" ")
                            append(stringResource(R.string.promo_title_line3))
                        }
                    },
                    style = type.display,
                    color = colors.ink,
                    maxLines = if (wide) 1 else Int.MAX_VALUE,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (wide) Modifier else Modifier.padding(end = dimens.promoTitleInset))
                )
                Spacer(Modifier.height(dimens.carouselGap))
                Text(
                    text = stringResource(R.string.promo_body),
                    style = type.body,
                    color = colors.ink2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = dimens.promoBodyInset)
                )
                Spacer(Modifier.height(dimens.blockGap))
                val ctaInteraction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .heightIn(min = dimens.touch)
                        .pressScale(ctaInteraction, BuilderTheme.motion.pressScale)
                        .clip(shapes.buttonPill)
                        .background(
                            Brush.linearGradient(
                                listOf(colors.inkGradientStart, colors.inkGradientEnd)
                            )
                        )
                        .clickable(
                            interactionSource = ctaInteraction,
                            indication = null,
                            onClick = onFindPro
                        )
                        .padding(horizontal = dimens.blockGap, vertical = dimens.carouselGap),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.find_a_pro), style = type.button, color = colors.onInk)
                    Spacer(Modifier.width(dimens.carouselGap))
                    Image(
                        painter = painterResource(R.drawable.ph_arrow_right_bold),
                        contentDescription = null,
                        modifier = Modifier.size(dimens.tileSmallGlyph * 0.65f),
                        colorFilter = ColorFilter.tint(colors.onInk)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = dimens.promoOrbSize * 0.2f, y = dimens.promoOrbSize * 0.18f)
                .size(dimens.promoOrbSize)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(colors.orbInner, colors.orbOuter),
                        center = Offset(0.32f, 0.24f),
                        radius = orbRadiusPx
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ph_seal_check_duotone),
                contentDescription = null,
                modifier = Modifier.size(dimens.promoOrbSize * 0.52f),
                colorFilter = ColorFilter.tint(colors.onInk)
            )
        }
    }
}

@Composable
fun BookingCard(
    name: String,
    role: String,
    time: String,
    etaMinutes: Int,
    verified: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val type = BuilderTheme.type
    val shapes = BuilderTheme.shapes
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interaction)
            .clip(shapes.cardLarge)
            .background(
                Brush.linearGradient(listOf(colors.inkGradientStart, colors.inkGradientEnd))
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(dimens.blockGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarInitials(name = name, onDark = true)
        Spacer(Modifier.width(dimens.carouselGap))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = name,
                    style = type.title,
                    color = colors.onInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (verified) {
                    Spacer(Modifier.width(dimens.categoryGap))
                    Image(
                        painter = painterResource(R.drawable.ph_seal_check_fill),
                        contentDescription = stringResource(R.string.verified),
                        modifier = Modifier.size(dimens.tileSmallGlyph * 0.6f),
                        colorFilter = ColorFilter.tint(colors.okOnDark)
                    )
                }
            }
            Text(
                text = stringResource(R.string.role_and_time, role, time),
                style = type.label,
                color = colors.onInkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(dimens.carouselGap))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = stringResource(R.string.arrives_in).uppercase(),
                style = type.caps,
                color = colors.onInkMuted,
                maxLines = 1
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(text = etaMinutes.toString(), style = type.eta, color = colors.onInk)
                Spacer(Modifier.width(dimens.categoryGap))
                Text(
                    text = stringResource(R.string.min_short),
                    style = type.link,
                    color = colors.onInk,
                    modifier = Modifier.padding(bottom = dimens.hairline * 2)
                )
            }
        }
    }
}

@Composable
fun MaterialCard(
    title: String,
    supplierCount: Int,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val type = BuilderTheme.type
    val shapes = BuilderTheme.shapes
    val interaction = remember { MutableInteractionSource() }
    GlassSurface(
        modifier = modifier
            .widthIn(min = dimens.materialCardMin, max = dimens.materialCardMax)
            .pressScale(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        shape = shapes.cardMaterial,
        contentPadding = PaddingValues(dimens.blockGap)
    ) {
        Column {
            Text(
                text = title,
                style = type.title,
                color = colors.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.heightIn(min = dimens.materialTitleTwoLines)
            )
            Text(
                text = pluralStringResource(R.plurals.supplier_count, supplierCount, supplierCount),
                style = type.label,
                color = colors.ink2
            )
            Spacer(Modifier.height(dimens.blockGap))
            BuilderTile(iconRes = iconRes, size = dimens.tileSmall)
        }
    }
}

@Composable
fun AvatarInitials(
    name: String,
    modifier: Modifier = Modifier,
    onDark: Boolean = false
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val initials = remember(name) {
        name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
    }
    Box(
        modifier = modifier
            .size(dimens.avatar)
            .clip(CircleShape)
            .background(if (onDark) colors.onInk.copy(alpha = 0.14f) else colors.avatarBg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = BuilderTheme.type.title,
            color = if (onDark) colors.onInk else colors.ink
        )
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun ProCard(
    name: String,
    role: String,
    area: String,
    rating: Double,
    reviews: Int,
    distanceKm: Double,
    dailyRate: Int,
    available: Boolean,
    verified: Boolean,
    saved: Boolean,
    onToggleSave: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val type = BuilderTheme.type
    val shapes = BuilderTheme.shapes
    val heartInteraction = remember { MutableInteractionSource() }
    val priceDescription = stringResource(R.string.price_per_day_a11y, dailyRate)
    val reviewsText = pluralStringResource(R.plurals.review_count, reviews, reviews)
    GlassSurface(
        modifier = modifier.widthIn(max = dimens.proCardMax),
        shape = shapes.cardLarge,
        contentPadding = PaddingValues(dimens.gutter)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarInitials(name)
                Spacer(Modifier.width(dimens.carouselGap))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = name,
                            style = type.title,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (verified) {
                            Spacer(Modifier.width(dimens.categoryGap))
                            Image(
                                painter = painterResource(R.drawable.ph_seal_check_fill),
                                contentDescription = stringResource(R.string.verified),
                                modifier = Modifier.size(dimens.tileSmallGlyph * 0.6f),
                                colorFilter = ColorFilter.tint(colors.ok)
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.role_and_area, role, area),
                        style = type.label,
                        color = colors.ink2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(dimens.touch)
                        .pressScale(heartInteraction, BuilderTheme.motion.pressScale)
                        .clip(CircleShape)
                        .toggleable(
                            value = saved,
                            interactionSource = heartInteraction,
                            indication = null,
                            role = Role.Checkbox,
                            onValueChange = { onToggleSave() }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(if (saved) R.drawable.ph_heart_fill else R.drawable.ph_heart_regular),
                        contentDescription = stringResource(
                            if (saved) R.string.cd_remove_worker else R.string.cd_save_worker,
                            name
                        ),
                        modifier = Modifier.size(dimens.tileSmallGlyph),
                        colorFilter = ColorFilter.tint(if (saved) colors.accent else colors.ink)
                    )
                }
            }
            Spacer(Modifier.height(dimens.blockGap))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.carouselGap),
                verticalArrangement = Arrangement.spacedBy(dimens.categoryGap)
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = stringResource(R.string.price_per_day_short, dailyRate),
                        style = type.price,
                        color = colors.ink,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.semantics {
                            contentDescription = priceDescription
                        }
                    )
                    Spacer(Modifier.width(dimens.categoryGap))
                    Text(
                        text = stringResource(R.string.per_day),
                        style = type.label,
                        color = colors.ink2,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(bottom = dimens.hairline * 3)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = String.format("%.1f", rating), style = type.title, color = colors.ink, maxLines = 1)
                    Text(text = reviewsText, style = type.caption, color = colors.ink2)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = String.format("%.1f", distanceKm), style = type.title, color = colors.ink, maxLines = 1)
                    Text(text = stringResource(R.string.km_away), style = type.caption, color = colors.ink2)
                }
            }
            Spacer(Modifier.height(dimens.carouselGap))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(dimens.availabilityDot)
                        .clip(CircleShape)
                        .background(if (available) colors.ok else colors.ink2)
                )
                Spacer(Modifier.width(dimens.carouselGap))
                Text(
                    text = stringResource(R.string.available_today),
                    style = type.label.copy(fontWeight = FontWeight.Bold),
                    color = if (available) colors.ok else colors.ink2
                )
            }
            Spacer(Modifier.height(dimens.blockGap))
            Row(horizontalArrangement = Arrangement.spacedBy(dimens.carouselGap)) {
                val callInteraction = remember { MutableInteractionSource() }
                val whatsAppInteraction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = dimens.buttonMinHeight)
                        .pressScale(callInteraction, BuilderTheme.motion.pressScale)
                        .clip(shapes.button)
                        .background(colors.accent)
                        .clickable(
                            interactionSource = callInteraction,
                            indication = null,
                            onClick = onCall
                        )
                        .padding(horizontal = dimens.categoryGap, vertical = dimens.categoryGap),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.ph_phone_fill),
                        contentDescription = null,
                        modifier = Modifier.size(dimens.tileSmallGlyph * 0.7f),
                        colorFilter = ColorFilter.tint(colors.onAccent)
                    )
                    Spacer(Modifier.width(dimens.categoryGap))
                    Text(stringResource(R.string.call), style = type.button, color = colors.onAccent, textAlign = TextAlign.Center)
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = dimens.buttonMinHeight)
                        .pressScale(whatsAppInteraction, BuilderTheme.motion.pressScale)
                        .clip(shapes.button)
                        .border(dimens.fieldBorder, colors.ink, shapes.button)
                        .clickable(
                            interactionSource = whatsAppInteraction,
                            indication = null,
                            onClick = onWhatsApp
                        )
                        .padding(horizontal = dimens.categoryGap, vertical = dimens.categoryGap),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.ph_whatsapp_logo_fill),
                        contentDescription = null,
                        modifier = Modifier.size(dimens.tileSmallGlyph * 0.7f),
                        colorFilter = ColorFilter.tint(colors.ok)
                    )
                    Spacer(Modifier.width(dimens.categoryGap))
                    Text(stringResource(R.string.whatsapp), style = type.button, color = colors.ink, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Inputs                                                                    */
/* ------------------------------------------------------------------------- */

@Composable
fun BuilderTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = stringResource(R.string.email_hint),
    label: String = stringResource(R.string.email_label),
    imeAction: ImeAction = ImeAction.Send,
    onImeAction: () -> Unit = {},
    enabled: Boolean = true,
    isError: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Email
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val shapes = BuilderTheme.shapes
    val type = BuilderTheme.type
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsStateCompat()
    val motion = BuilderTheme.motion
    val reduced = BuilderTheme.reducedMotion
    val ring by animateFloatAsState(
        targetValue = if (focused && !reduced) 1f else if (focused) 1f else 0f,
        animationSpec = tween(if (reduced) 0 else motion.focusRingMs, easing = motion.easing),
        label = "fieldRing"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            textStyle = type.inputText.copy(color = colors.ink),
            cursorBrush = Brush.verticalGradient(listOf(colors.accent, colors.accent)),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(onAny = { onImeAction() }),
            interactionSource = interaction,
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = dimens.fieldHeight)
                        .clip(shapes.field)
                        .drawBehind {
                            if (ring > 0f) {
                                val halo = dimens.focusHalo.toPx()
                                drawRoundRect(
                                    color = colors.ink.copy(alpha = dimens.fieldHaloAlpha * ring),
                                    topLeft = Offset(-halo, -halo),
                                    size = Size(size.width + halo * 2, size.height + halo * 2),
                                    cornerRadius = CornerRadius((dimens.fieldRadius + dimens.focusHalo).toPx())
                                )
                            }
                        }
                        .background(colors.white.copy(alpha = 0.80f))
                        .border(
                            width = lerp(dimens.fieldBorder, dimens.focusRing, ring),
                            color = when {
                                isError -> colors.warn
                                focused -> colors.ink
                                else -> colors.fieldBorder
                            },
                            shape = shapes.field
                        )
                        .padding(horizontal = dimens.blockGap),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.ph_envelope_simple_regular),
                        contentDescription = null,
                        modifier = Modifier.size(dimens.tileSmallGlyph * 0.8f),
                        colorFilter = ColorFilter.tint(colors.ink2)
                    )
                    Spacer(Modifier.width(dimens.carouselGap))
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(placeholder, style = type.inputText, color = colors.ink2.copy(alpha = 0.75f), maxLines = 1)
                        }
                        inner()
                    }
                }
            }
        )
        if (isError) {
            Spacer(Modifier.height(dimens.carouselGap))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.ph_lightning_regular),
                    contentDescription = null,
                    modifier = Modifier.size(dimens.tileSmallGlyph * 0.6f),
                    colorFilter = ColorFilter.tint(colors.warn)
                )
                Spacer(Modifier.width(dimens.categoryGap))
                Text(
                    text = stringResource(R.string.email_invalid),
                    style = type.label.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.warn
                )
            }
        }
    }
}

@Composable
private fun MutableInteractionSource.collectIsFocusedAsStateCompat() =
    this.collectIsFocusedAsState()

@Composable
fun OtpField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: Boolean = false,
    onComplete: (String) -> Unit
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val shapes = BuilderTheme.shapes
    val type = BuilderTheme.type
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsStateCompat()
    val otpDescription = stringResource(R.string.cd_otp)
    val shake = remember { Animatable(0f) }
    val density = LocalDensity.current
    val reduced = BuilderTheme.reducedMotion
    val motion = BuilderTheme.motion
    val lifecycle = LocalLifecycleOwner.current.lifecycle.currentStateAsState().value
    val activeIndex = if (focused) value.length.coerceAtMost(5) else -1
    val pop = remember { Animatable(1f) }
    val blink = remember { Animatable(1f) }

    LaunchedEffect(value.length) {
        if (!reduced && value.isNotEmpty() && lifecycle == Lifecycle.State.RESUMED) {
            pop.snapTo(motion.otpDigitPopScaleFrom)
            pop.animateTo(1f, tween(motion.otpDigitPopMs, easing = motion.easing))
        } else {
            pop.snapTo(1f)
        }
    }
    LaunchedEffect(activeIndex, reduced, lifecycle) {
        if (activeIndex < 0 || reduced || lifecycle != Lifecycle.State.RESUMED) {
            blink.snapTo(1f)
            return@LaunchedEffect
        }
        val half = motion.caretBlinkMs / 2
        while (isActive) {
            blink.snapTo(1f)
            delay(half.toLong())
            blink.snapTo(0f)
            delay(half.toLong())
        }
    }

    LaunchedEffect(error) {
        if (error && !reduced) {
            val distance = with(density) { motion.wrongCodeShakeDp.toPx() }
            repeat(3) {
                shake.animateTo(distance, tween(50))
                shake.animateTo(-distance, tween(50))
            }
            shake.animateTo(0f, tween(50))
        }
    }
    LaunchedEffect(value) {
        if (value.length == 6) onComplete(value)
    }

    BasicTextField(
        value = value,
        onValueChange = { raw ->
            val digits = raw.filter { it.isDigit() }.take(6)
            onValueChange(digits)
        },
        modifier = modifier.fillMaxWidth(),
        interactionSource = interaction,
        singleLine = true,
        textStyle = TextStyle(color = Color.Transparent),
        cursorBrush = Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent)),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
        decorationBox = {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationX = shake.value }
                    .semantics { contentDescription = otpDescription }
            ) {
                val boxWidth = ((maxWidth - dimens.otpGap * 5) / 6f)
                    .coerceAtMost(dimens.otpMaxWidth)
                    .coerceAtLeast(0.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimens.otpGap, Alignment.CenterHorizontally)
                ) {
                repeat(6) { index ->
                    val digit = value.getOrNull(index)?.toString().orEmpty()
                    val active = focused && index == value.length.coerceAtMost(5)
                    Box(
                        modifier = Modifier
                            .width(boxWidth)
                            .heightIn(min = dimens.otpHeight)
                            .clip(shapes.otpBox)
                            .background(colors.white.copy(alpha = 0.85f))
                            .border(
                                width = if (active) dimens.ringInner else dimens.fieldBorder,
                                color = if (active) colors.ink else colors.fieldBorder,
                                shape = shapes.otpBox
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (digit.isNotEmpty()) {
                            val newest = index == value.length - 1
                            Text(
                                text = digit,
                                style = type.inputText.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.ink,
                                modifier = Modifier.graphicsLayer {
                                    if (newest) {
                                        scaleX = pop.value
                                        scaleY = pop.value
                                    }
                                }
                            )
                        } else if (active) {
                            Box(
                                modifier = Modifier
                                    .width(dimens.hairline * 2)
                                    .height(dimens.otpHeight * 0.4f)
                                    .graphicsLayer { alpha = blink.value }
                                    .background(colors.accent)
                            )
                        }
                    }
                }
            }
            }
        }
    )
}

/* ------------------------------------------------------------------------- */
/* Floating tiles, logo, nav bar, background                                */
/* ------------------------------------------------------------------------- */

@Composable
fun FloatingTiles(
    modifier: Modifier = Modifier,
    icons: List<Int> = listOf(
        R.drawable.ph_lightning_duotone,
        R.drawable.ph_wrench_duotone,
        R.drawable.ph_paint_roller_duotone,
        R.drawable.ph_hammer_duotone,
        R.drawable.ph_paint_bucket_duotone,
        R.drawable.ph_wall_duotone
    )
) {
    val dimens = BuilderTheme.dimens
    val motion = BuilderTheme.motion
    val reduced = BuilderTheme.reducedMotion
    val lifecycle = LocalLifecycleOwner.current.lifecycle.currentStateAsState().value
    val positions = listOf(
        0.20f to 0.16f,
        0.72f to 0.10f,
        0.48f to 0.34f,
        0.82f to 0.40f,
        0.14f to 0.48f,
        0.52f to 0.58f
    )
    BoxWithConstraints(modifier = modifier.fillMaxSize().clearAndSetSemantics { }) {
        val density = LocalDensity.current
        val amplitudePx = with(density) { motion.floatAmplitude.toPx() }
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        icons.take(6).forEachIndexed { index, icon ->
            val (fx, fy) = positions[index]
            val travelState: State<Float>? =
                if (reduced || lifecycle != Lifecycle.State.RESUMED) null else {
                    val transition = rememberInfiniteTransition(label = "float$index")
                    transition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(motion.floatDurationMs, easing = motion.easing),
                            repeatMode = RepeatMode.Reverse,
                            initialStartOffset = StartOffset(motion.floatStaggerMs[index])
                        ),
                        label = "floatValue$index"
                    )
                }
            val xPx = widthPx * fx
            val yPx = heightPx * fy
            val rotation = motion.floatBaseRotationDeg[index]
            BuilderTile(
                iconRes = icon,
                size = if (index % 2 == 0) dimens.tile else dimens.tileSmall,
                modifier = Modifier.graphicsLayer {
                    translationX = xPx
                    translationY = yPx - amplitudePx * (travelState?.value ?: 0f)
                    rotationZ = rotation
                }
            )
        }
    }
}

@Composable
fun BuilderLogo(modifier: Modifier = Modifier, showWordmark: Boolean = true) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val type = BuilderTheme.type
    val shapes = BuilderTheme.shapes
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(dimens.logoMark)
                .clip(RoundedCornerShape(dimens.tileSmallRadius))
                .background(Brush.linearGradient(listOf(colors.inkGradientStart, colors.inkGradientEnd))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                stringResource(R.string.brand_mark_letter),
                style = type.title.copy(fontWeight = FontWeight.ExtraBold),
                color = colors.onInk
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(dimens.hairline * 3)
                    .size(dimens.availabilityDot)
                    .clip(CircleShape)
                    .background(colors.accent)
            )
        }
        if (showWordmark) {
            Spacer(Modifier.width(dimens.carouselGap))
            Text(
                text = buildAnnotatedString {
                    append(stringResource(R.string.brand_name).dropLast(2))
                    withStyle(SpanStyle(color = colors.accent)) {
                        append(stringResource(R.string.brand_name).takeLast(2))
                    }
                },
                style = type.wordmark,
                color = colors.ink,
                maxLines = 1
            )
        }
    }
}

data class BuilderNavItem(
    val label: String,
    val iconRes: Int,
    val selected: Boolean,
    val showBadge: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun GlassNavBar(
    items: List<BuilderNavItem>,
    onOrbClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val shapes = BuilderTheme.shapes
    val type = BuilderTheme.type
    val navShape = shapes.navBar
    val badgeDescription = stringResource(R.string.new_updates)
    val orbRadiusPx = with(LocalDensity.current) { dimens.orb.toPx() }
    Box(
        modifier = modifier.fillMaxWidth().padding(horizontal = dimens.gutter),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = dimens.navBarMaxWidth)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(dimens.navBarHeight)
                    .shadow(
                        elevation = dimens.shadowGlassElevation,
                        shape = navShape,
                        ambientColor = colors.ink.copy(alpha = 0.20f),
                        spotColor = colors.ink.copy(alpha = 0.30f)
                    )
                    .clip(navShape)
                    .background(colors.white.copy(alpha = dimens.navFallbackAlpha))
                    .border(dimens.hairline, colors.line, navShape)
                    .padding(horizontal = dimens.hairline * 2),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = item.selected
                    val itemInteraction = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = dimens.navItemHeight)
                            .pressScale(itemInteraction, BuilderTheme.motion.pressScale)
                            .clip(shapes.pill)
                            .then(
                                if (selected) Modifier
                                    .background(colors.navActivePill)
                                    .border(dimens.hairline, colors.navActiveStroke, shapes.pill)
                                else Modifier
                            )
                            .semantics(mergeDescendants = true) {
                                role = Role.Tab
                                this.selected = selected
                                if (item.showBadge) contentDescription = item.label + " " + badgeDescription
                            }
                            .clickable(
                                interactionSource = itemInteraction,
                                indication = null,
                                onClick = item.onClick
                            )
                            .padding(vertical = dimens.categoryGap),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box {
                            Image(
                                painter = painterResource(item.iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(dimens.tileSmallGlyph),
                                colorFilter = ColorFilter.tint(if (selected) colors.accentText else colors.navText)
                            )
                            if (item.showBadge) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = dimens.categoryGap, y = -dimens.categoryGap)
                                        .size(dimens.availabilityDot)
                                        .clip(CircleShape)
                                        .background(colors.accent)
                                )
                            }
                        }
                        Spacer(Modifier.height(dimens.hairline))
                        Text(
                            text = item.label,
                            style = if (selected) type.navLabelActive else type.navLabel,
                            color = if (selected) colors.accentText else colors.navText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(Modifier.width(dimens.carouselGap))
            val orbInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(dimens.orb)
                    .pressScale(orbInteraction, BuilderTheme.motion.pressScale)
                    .shadow(
                        elevation = dimens.shadowTileElevation,
                        shape = shapes.orb,
                        ambientColor = colors.accent.copy(alpha = 0.40f),
                        spotColor = colors.accent.copy(alpha = 0.65f)
                    )
                    .clip(shapes.orb)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(colors.orbInner, colors.orbOuter),
                            center = Offset(0.32f, 0.24f),
                            radius = orbRadiusPx
                        )
                    )
                    .clickable(
                        interactionSource = orbInteraction,
                        indication = null,
                        onClick = onOrbClick
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ph_waveform_bold),
                    contentDescription = stringResource(R.string.cd_voice_search),
                    modifier = Modifier.size(dimens.tileGlyph * 0.85f),
                    colorFilter = ColorFilter.tint(colors.onAccent)
                )
            }
        }
    }
}

/** Vertical cream gradient plus the faint accent glow in the top-right corner. */
@Composable
fun BuilderBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = BuilderTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(colors.bgTop, colors.bgBottom)))
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.bgGlow, colors.transparent),
                        center = Offset(size.width, 0f),
                        radius = size.width * 1.2f
                    )
                )
            }
    ) {
        content()
    }
}
