package com.balaadithya123.app1.ui.design

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.R
import com.balaadithya123.app1.ui.theme.BuilderTheme
import java.util.Locale

/* ------------------------------------------------------------------------- */
/* Surface + tile                                                            */
/* ------------------------------------------------------------------------- */

/**
 * The card surface. The fill is opaque on purpose: a see-through fill over an
 * elevation shadow draws a faint inner box inside every card.
 */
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
                ambientColor = colors.ink.copy(alpha = 0.14f),
                spotColor = colors.ink.copy(alpha = 0.22f)
            )
            .clip(shape)
            .background(Brush.linearGradient(listOf(colors.glassTop, colors.glassBottom)))
            .border(dimens.hairline, colors.line, shape)
    ) {
        Box(Modifier.padding(contentPadding)) { content() }
    }
}

/** The one neutral icon tile. Selected turns it into the ink gradient. */
@Composable
fun BuilderTile(
    iconRes: Int,
    modifier: Modifier = Modifier,
    size: Dp = BuilderTheme.dimens.tile,
    selected: Boolean = false,
    contentDescription: String? = null
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val shape = RoundedCornerShape(size * 0.33f)
    val top by animateColorAsState(
        if (selected) colors.inkGradientStart else colors.tileGradientStart,
        tween(220),
        label = "tileTop"
    )
    val bottom by animateColorAsState(
        if (selected) colors.inkGradientEnd else colors.tileGradientEnd,
        tween(220),
        label = "tileBottom"
    )
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = dimens.shadowTileElevation,
                shape = shape,
                ambientColor = colors.ink.copy(alpha = 0.14f),
                spotColor = colors.ink.copy(alpha = 0.28f)
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(top, bottom)))
            .border(dimens.hairline, colors.line, shape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            modifier = Modifier.size(size * 0.46f),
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
            .pressScale(interaction, 0.88f)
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
                modifier = Modifier.size(20.dp),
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
    val type = BuilderTheme.type
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            style = type.caps,
            color = colors.ink2,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onAction != null) {
            val interaction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .pressScale(interaction)
                    .clip(BuilderTheme.shapes.pill)
                    .clickable(interactionSource = interaction, indication = null, onClick = onAction)
                    .padding(start = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = actionLabel, style = type.link, color = colors.accentText, maxLines = 1)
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
    val interaction = remember { MutableInteractionSource() }
    val underline by animateDpAsState(
        if (selected) 24.dp else 0.dp,
        spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
        label = "underline"
    )
    Column(
        modifier = modifier
            .width(dimens.categoryItemWidth)
            .pressScale(interaction, 0.9f)
            .semantics(mergeDescendants = true) {
                role = Role.Tab
                this.selected = selected
            }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BuilderTile(iconRes = iconRes, selected = selected)
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = type.label.copy(fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium),
            color = colors.ink,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .width(underline)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(colors.accent)
        )
    }
}

/** Button variants, following the Astryx set. */
enum class ButtonVariant { Primary, Dark, Secondary, Ghost, Destructive }

/**
 * The one button. It squeezes on press, glows where it is touched, can shine,
 * and shrinks into a spinner while [loading]. It fills the width it is given.
 */
@Composable
fun BuilderButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    iconRes: Int? = null,
    iconTint: Color? = null,
    trailingArrow: Boolean = false,
    loading: Boolean = false,
    enabled: Boolean = true,
    shine: Boolean = false,
    height: Dp = BuilderTheme.dimens.buttonMinHeight
) {
    val colors = BuilderTheme.colors
    val type = BuilderTheme.type
    val shapes = BuilderTheme.shapes
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    var pressedAt by remember { mutableStateOf(Offset.Unspecified) }
    LaunchedEffect(interaction) {
        interaction.interactions.collect { event ->
            if (event is PressInteraction.Press) pressedAt = event.pressPosition
        }
    }
    val glow by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = tween(if (pressed) 90 else 450),
        label = "touchGlow"
    )
    val sweep = if (shine && enabled && !loading) rememberLoop(3600, reverse = false) else null

    val onColor = when (variant) {
        ButtonVariant.Primary -> colors.onAccent
        ButtonVariant.Dark -> colors.onInk
        ButtonVariant.Secondary, ButtonVariant.Ghost -> colors.ink
        ButtonVariant.Destructive -> colors.warn
    }
    val fill: Brush = when (variant) {
        ButtonVariant.Primary -> SolidColor(if (enabled) colors.accent else colors.accent.copy(alpha = 0.5f))
        ButtonVariant.Dark -> Brush.linearGradient(listOf(colors.inkGradientStart, colors.inkGradientEnd))
        ButtonVariant.Secondary, ButtonVariant.Destructive -> SolidColor(colors.white)
        ButtonVariant.Ghost -> SolidColor(colors.transparent)
    }
    val outline = when (variant) {
        ButtonVariant.Secondary -> colors.ink.copy(alpha = 0.55f)
        ButtonVariant.Destructive -> colors.warn.copy(alpha = 0.55f)
        else -> colors.transparent
    }
    val glowColor = if (variant == ButtonVariant.Primary || variant == ButtonVariant.Dark) {
        Color.White
    } else {
        colors.accent
    }

    Box(
        modifier = modifier.fillMaxWidth().pressScale(interaction, 0.96f),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .animateContentSize(spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow))
                .then(if (loading) Modifier.width(height) else Modifier.fillMaxWidth())
                .heightIn(min = height)
                .clip(if (loading) CircleShape else shapes.button)
                .background(fill)
                .drawBehind {
                    val progress = sweep?.value ?: 0f
                    if (progress > 0f && progress < 0.4f) {
                        val band = size.width * 0.35f
                        val x = -band + (progress / 0.4f) * (size.width + band * 2)
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.28f), Color.Transparent),
                                start = Offset(x - band, 0f),
                                end = Offset(x, size.height)
                            )
                        )
                    }
                    if (glow > 0f && pressedAt.isSpecified) {
                        val reach = size.width * 0.55f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(glowColor.copy(alpha = 0.28f * glow), Color.Transparent),
                                center = pressedAt,
                                radius = reach
                            ),
                            radius = reach,
                            center = pressedAt
                        )
                    }
                }
                .border(1.5.dp, outline, if (loading) CircleShape else shapes.button)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled && !loading,
                    role = Role.Button,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = loading,
                transitionSpec = { (fadeIn(tween(180)) + scaleIn(initialScale = 0.7f)) togetherWith fadeOut(tween(90)) },
                label = "buttonContent"
            ) { busy ->
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = onColor,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        if (iconRes != null) {
                            Image(
                                painter = painterResource(iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                colorFilter = ColorFilter.tint(iconTint ?: onColor)
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            text = text,
                            style = type.button,
                            color = onColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (trailingArrow) {
                            val nudge by animateDpAsState(if (pressed) 5.dp else 0.dp, label = "arrowNudge")
                            Spacer(Modifier.width(8.dp))
                            Image(
                                painter = painterResource(R.drawable.ph_arrow_right_bold),
                                contentDescription = null,
                                modifier = Modifier.offset(x = nudge).size(16.dp),
                                colorFilter = ColorFilter.tint(onColor)
                            )
                        }
                    }
                }
            }
        }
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
    BuilderButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        trailingArrow = showArrow,
        shine = shine
    )
}

@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconRes: Int? = null,
    enabled: Boolean = true
) {
    BuilderButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        variant = ButtonVariant.Secondary,
        iconRes = iconRes,
        enabled = enabled
    )
}

/** Astryx segmented control with a sliding indicator. */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    testTags: List<String> = emptyList()
) {
    val colors = BuilderTheme.colors
    val type = BuilderTheme.type
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.avatarBg)
            .padding(2.dp)
    ) {
        val segment = maxWidth / options.size
        val offset by animateDpAsState(
            targetValue = segment * selectedIndex,
            animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
            label = "segment"
        )
        Box(
            modifier = Modifier
                .offset(x = offset)
                .width(segment)
                .height(44.dp)
                .shadow(2.dp, RoundedCornerShape(14.dp))
                .background(colors.white, RoundedCornerShape(14.dp))
        )
        Row(Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, option ->
                val selected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag(testTags.getOrElse(index) { "segment_$index" })
                        .semantics {
                            role = Role.Tab
                            this.selected = selected
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(index) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = option,
                        style = type.button,
                        color = if (selected) colors.ink else colors.ink2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** Astryx collapsible: a row that expands to show [content]. */
@Composable
fun Collapsible(
    expanded: Boolean,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = expanded,
        enter = expandVertically(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
        exit = shrinkVertically(tween(180)) + fadeOut(tween(120))
    ) {
        content()
    }
}

/** Astryx status dot. Pulses when [live]. */
@Composable
fun StatusDot(color: Color, live: Boolean, modifier: Modifier = Modifier) {
    val pulse = if (live) rememberLoop(1600, reverse = false) else null
    Box(
        modifier = modifier
            .size(8.dp)
            .drawBehind {
                val p = pulse?.value ?: 0f
                if (p > 0f) drawCircle(color.copy(alpha = 0.35f * (1f - p)), radius = size.minDimension / 2f * (1f + 1.4f * p))
                drawCircle(color)
            }
    )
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
    val wide = rememberAdaptiveMetrics().widthClass != WindowWidthClass.Compact

    GlassSurface(modifier = modifier.fillMaxWidth(), shape = BuilderTheme.shapes.cardLarge) {
        Box(Modifier.fillMaxWidth()) {
            PromoOrb(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 18.dp, y = 18.dp)
            )
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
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
                    color = colors.ink
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.promo_body),
                    style = type.body,
                    color = colors.ink2
                )
                Spacer(Modifier.height(16.dp))
                BuilderButton(
                    text = stringResource(R.string.find_a_pro),
                    onClick = onFindPro,
                    modifier = Modifier.width(dimens.tile * 2.8f),
                    variant = ButtonVariant.Dark,
                    trailingArrow = true,
                    shine = true,
                    height = 46.dp
                )
            }
        }
    }
}

/** The floating verified badge on the promo card. */
@Composable
private fun PromoOrb(modifier: Modifier = Modifier) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val float = rememberLoop(2400)
    val ring = rememberLoop(2400, reverse = false)
    Box(
        modifier = modifier
            .size(dimens.promoOrbSize)
            .graphicsLayer { translationY = -7.dp.toPx() * float.value }
            .drawBehind {
                val p = ring.value
                if (p > 0f) {
                    drawCircle(
                        color = colors.accent.copy(alpha = 0.22f * (1f - p)),
                        radius = size.minDimension / 2f * (1f + 0.35f * p)
                    )
                }
            }
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(colors.orbInner, colors.orbOuter))),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ph_seal_check_duotone),
            contentDescription = null,
            modifier = Modifier
                .size(dimens.promoOrbSize * 0.46f)
                .graphicsLayer { rotationZ = -8f + 16f * float.value },
            colorFilter = ColorFilter.tint(colors.onInk)
        )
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
    val type = BuilderTheme.type
    val shapes = BuilderTheme.shapes
    val interaction = remember { MutableInteractionSource() }
    val eta = rememberCountUp(etaMinutes)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interaction)
            .clip(shapes.cardLarge)
            .background(Brush.linearGradient(listOf(colors.inkGradientStart, colors.inkGradientEnd)))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarInitials(name = name, onDark = true)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = name,
                    style = type.title,
                    color = colors.onInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (verified) VerifiedBadge(colors.okOnDark)
            }
            Text(
                text = stringResource(R.string.role_and_time, role, time),
                style = type.label,
                color = colors.onInkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = stringResource(R.string.arrives_in).uppercase(),
                style = type.caps,
                color = colors.onInkMuted,
                maxLines = 1
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(text = eta.toString(), style = type.eta, color = colors.onInk)
                Spacer(Modifier.width(3.dp))
                Text(
                    text = stringResource(R.string.min_short),
                    style = type.link,
                    color = colors.onInk,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun VerifiedBadge(tint: Color) {
    Spacer(Modifier.width(4.dp))
    Image(
        painter = painterResource(R.drawable.ph_seal_check_fill),
        contentDescription = stringResource(R.string.verified),
        modifier = Modifier.size(15.dp),
        colorFilter = ColorFilter.tint(tint)
    )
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
    val interaction = remember { MutableInteractionSource() }
    GlassSurface(
        modifier = modifier
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        shape = BuilderTheme.shapes.cardMaterial,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(Modifier.fillMaxWidth()) {
            BuilderTile(iconRes = iconRes, size = dimens.tileSmall)
            Spacer(Modifier.height(10.dp))
            // Always two lines tall, so every card in the row is the same height.
            Text(
                text = title,
                style = type.title.copy(fontSize = 15.sp, lineHeight = 19.sp),
                color = colors.ink,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = pluralStringResource(R.plurals.supplier_count, supplierCount, supplierCount),
                style = type.label,
                color = colors.ink2,
                maxLines = 1
            )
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
            color = if (onDark) colors.onInk else colors.ink,
            maxLines = 1
        )
    }
}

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
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val type = BuilderTheme.type
    val interaction = remember { MutableInteractionSource() }
    val shownRate = rememberCountUp(dailyRate)
    val priceDescription = stringResource(R.string.price_per_day_a11y, dailyRate)
    val reviewsText = pluralStringResource(R.plurals.review_count, reviews, reviews)
    GlassSurface(
        modifier = modifier
            .widthIn(max = dimens.proCardMax)
            .pressScale(interaction, 0.98f)
            .clickable(interactionSource = interaction, indication = null, onClick = onOpen),
        shape = BuilderTheme.shapes.cardLarge,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarInitials(name)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = name,
                            style = type.title,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (verified) VerifiedBadge(colors.ok)
                    }
                    Text(
                        text = stringResource(R.string.role_and_area, role, area),
                        style = type.label,
                        color = colors.ink2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                HeartToggle(name = name, saved = saved, onToggle = onToggleSave)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        contentDescription = priceDescription
                    }
                ) {
                    Text(
                        text = stringResource(R.string.price_per_day_short, shownRate),
                        style = type.price,
                        color = colors.ink,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.clearAndSetSemantics { }
                    )
                    Text(
                        text = stringResource(R.string.per_day),
                        style = type.label,
                        color = colors.ink2,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(start = 2.dp, bottom = 4.dp).clearAndSetSemantics { }
                    )
                }
                Column(Modifier.weight(1f).padding(start = 10.dp), horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ph_star_fill),
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            colorFilter = ColorFilter.tint(colors.accent)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f", rating),
                            style = type.link.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.ink,
                            maxLines = 1
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = reviewsText,
                            style = type.caption,
                            color = colors.ink2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    Text(
                        text = if (distanceKm <= 0.0) {
                            "Nearby"
                        } else {
                            String.format(Locale.US, "%.1f ", distanceKm) + stringResource(R.string.km_away)
                        },
                        style = type.caption,
                        color = colors.ink2,
                        maxLines = 1
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(color = if (available) colors.ok else colors.ink2, live = available)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(if (available) R.string.available_today else R.string.busy_today),
                    style = type.label.copy(fontWeight = FontWeight.Bold),
                    color = if (available) colors.ok else colors.ink2,
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BuilderButton(
                    text = stringResource(R.string.call),
                    onClick = onCall,
                    modifier = Modifier.weight(1f),
                    iconRes = R.drawable.ph_phone_fill,
                    height = 46.dp
                )
                BuilderButton(
                    text = stringResource(R.string.whatsapp),
                    onClick = onWhatsApp,
                    modifier = Modifier.weight(1f),
                    variant = ButtonVariant.Secondary,
                    iconRes = R.drawable.ph_whatsapp_logo_fill,
                    iconTint = colors.ok,
                    height = 46.dp
                )
            }
        }
    }
}

/** Save heart: outline morphs into a filled heart with a small pop. */
@Composable
private fun HeartToggle(name: String, saved: Boolean, onToggle: () -> Unit) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val interaction = remember { MutableInteractionSource() }
    val description = stringResource(
        if (saved) R.string.cd_remove_worker else R.string.cd_save_worker,
        name
    )
    Box(
        modifier = Modifier
            .size(dimens.touch)
            .pressScale(interaction, 0.8f)
            .clip(CircleShape)
            .toggleable(
                value = saved,
                interactionSource = interaction,
                indication = null,
                role = Role.Checkbox,
                onValueChange = { onToggle() }
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = saved,
            transitionSpec = {
                scaleIn(spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMediumLow), initialScale = 0.3f) togetherWith
                    scaleOut(tween(90))
            },
            label = "heart"
        ) { filled ->
            Image(
                painter = painterResource(if (filled) R.drawable.ph_heart_fill else R.drawable.ph_heart_regular),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                colorFilter = ColorFilter.tint(if (filled) colors.accent else colors.ink)
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Inputs                                                                    */
/* ------------------------------------------------------------------------- */

/** Labelled text field. Used for email, password and profile forms. */
@Composable
fun BuilderTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null,
    enabled: Boolean = true,
    errorText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingIconRes: Int? = null,
    isPassword: Boolean = false
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val shapes = BuilderTheme.shapes
    val type = BuilderTheme.type
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    var reveal by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        when {
            errorText != null -> colors.warn
            focused -> colors.ink
            else -> colors.line
        },
        label = "fieldBorderColor"
    )
    val borderWidth by animateDpAsState(if (focused) 2.dp else 1.5.dp, label = "fieldBorderWidth")

    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotEmpty()) {
            Text(
                text = label,
                style = type.label.copy(fontWeight = FontWeight.Bold),
                color = colors.ink2,
                modifier = Modifier.padding(start = 2.dp, bottom = 5.dp)
            )
        }
        // Key handlers exist only for the actions that need them, so "Next" keeps
        // moving focus to the following field.
        val actions = if (onImeAction == null) {
            KeyboardActions.Default
        } else {
            KeyboardActions(onDone = { onImeAction() }, onGo = { onImeAction() }, onSend = { onImeAction() })
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            textStyle = type.inputText.copy(color = colors.ink),
            cursorBrush = SolidColor(colors.accent),
            visualTransformation = if (isPassword && !reveal) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = actions,
            interactionSource = interaction,
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = dimens.fieldHeight)
                        .clip(shapes.field)
                        .background(colors.white)
                        .border(borderWidth, borderColor, shapes.field)
                        .padding(start = 16.dp, end = if (isPassword) 4.dp else 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (leadingIconRes != null) {
                        Image(
                            painter = painterResource(leadingIconRes),
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                            colorFilter = ColorFilter.tint(colors.ink2)
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                placeholder,
                                style = type.inputText.copy(fontWeight = FontWeight.Medium),
                                color = colors.ink2.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        inner()
                    }
                    if (isPassword) {
                        BuilderIconToggle(
                            iconRes = if (reveal) R.drawable.ph_eye_slash_regular else R.drawable.ph_eye_regular,
                            contentDescription = if (reveal) "Hide password" else "Show password",
                            onClick = { reveal = !reveal }
                        )
                    }
                }
            }
        )
        Collapsible(expanded = errorText != null) {
            Text(
                text = errorText.orEmpty(),
                style = type.label.copy(fontWeight = FontWeight.SemiBold),
                color = colors.warn,
                modifier = Modifier.padding(start = 2.dp, top = 6.dp)
            )
        }
    }
}

/** Small borderless icon button whose icon morphs when [iconRes] changes. */
@Composable
private fun BuilderIconToggle(iconRes: Int, contentDescription: String, onClick: () -> Unit) {
    val colors = BuilderTheme.colors
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick, role = Role.Button)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = iconRes,
            transitionSpec = { (scaleIn(initialScale = 0.5f) + fadeIn()) togetherWith (scaleOut() + fadeOut()) },
            label = "iconMorph"
        ) { res ->
            Image(
                painter = painterResource(res),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                colorFilter = ColorFilter.tint(colors.ink2)
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Floating tiles, logo, nav bar, background                                 */
/* ------------------------------------------------------------------------- */

/** Six tool tiles on a fixed 3 x 2 layout, so they can never overlap. */
@Composable
fun FloatingTiles(modifier: Modifier = Modifier) {
    val icons = listOf(
        R.drawable.ph_lightning_duotone,
        R.drawable.ph_wrench_duotone,
        R.drawable.ph_paint_roller_duotone,
        R.drawable.ph_paint_bucket_duotone,
        R.drawable.ph_wall_duotone,
        R.drawable.ph_hammer_duotone
    )
    BoxWithConstraints(modifier = modifier.fillMaxSize().clearAndSetSemantics { }) {
        // Two rows with a gap between them, sized from the space really available.
        val tile = minOf(54.dp, maxHeight * 0.36f, maxWidth / 5)
        val columnWidth = maxWidth / 3
        icons.forEachIndexed { index, icon ->
            val column = index % 3
            val row = index / 3
            val x = columnWidth * column + (columnWidth - tile) / 2 + if (row == 0) (-8).dp else 8.dp
            val y = maxHeight * (if (row == 0) 0.08f else 0.54f) + if (column == 1) maxHeight * 0.06f else 0.dp
            val float = rememberLoop(2200 + index * 180, delayMs = index * 150)
            val tilt = if (index % 2 == 0) -8f else 7f
            Box(Modifier.offset(x = x, y = y).popIn(index, staggerMs = 90)) {
                BuilderTile(
                    iconRes = icon,
                    size = tile,
                    modifier = Modifier.graphicsLayer {
                        translationY = -9.dp.toPx() * float.value
                        rotationZ = tilt + 4f * float.value
                    }
                )
            }
        }
    }
}

@Composable
fun BuilderLogo(modifier: Modifier = Modifier, showWordmark: Boolean = true) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val type = BuilderTheme.type
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(dimens.logoMark)
                .clip(RoundedCornerShape(11.dp))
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
                    .padding(4.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(colors.accent)
            )
        }
        if (showWordmark) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = buildAnnotatedString {
                    append(stringResource(R.string.brand_name).dropLast(2))
                    withStyle(SpanStyle(color = colors.accent)) {
                        append(stringResource(R.string.brand_name).takeLast(2))
                    }
                },
                style = type.wordmark,
                color = colors.ink,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

data class BuilderNavItem(
    val label: String,
    val iconRes: Int,
    val selected: Boolean,
    val showBadge: Boolean = false,
    val testTag: String? = null,
    val onClick: () -> Unit
)

/** Caps system font scaling for text that must stay on one line in a fixed bar. */
@Composable
private fun cappedStyle(style: TextStyle, maxScale: Float = 1.15f): TextStyle {
    val scale = LocalDensity.current.fontScale
    if (scale <= maxScale) return style
    val factor = maxScale / scale
    return style.copy(fontSize = style.fontSize * factor, lineHeight = style.lineHeight * factor)
}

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
    val selectedIndex = items.indexOfFirst { it.selected }.coerceAtLeast(0)
    val blurred = supportsBackdropBlur && LocalBackdrop.current != null

    Box(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.widthIn(max = dimens.navBarMaxWidth).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(dimens.navBarHeight)
                    .outerShadow(navShape, if (colors.isDark) Color.Black else colors.ink)
                    .clip(navShape)
                    .blurBackdrop(24.dp)
                    .background(
                        Brush.verticalGradient(
                            if (blurred) {
                                listOf(colors.white.copy(alpha = 0.62f), colors.white.copy(alpha = 0.38f))
                            } else {
                                listOf(colors.white.copy(alpha = dimens.navFallbackAlpha), colors.white.copy(alpha = dimens.navFallbackAlpha - 0.08f))
                            }
                        )
                    )
                    // Warm tint and a top sheen, so it reads as glass even over an empty page.
                    .background(
                        Brush.horizontalGradient(
                            listOf(colors.accent.copy(alpha = 0.10f), Color.Transparent, colors.accent.copy(alpha = 0.07f))
                        )
                    )
                    .background(
                        Brush.verticalGradient(
                            0f to Color.White.copy(alpha = if (colors.isDark) 0.12f else 0.55f),
                            0.5f to Color.Transparent,
                            1f to Color.White.copy(alpha = if (colors.isDark) 0.03f else 0.18f)
                        )
                    )
                    .border(dimens.hairline, colors.line, navShape)
                    .padding(1.dp)
                    .border(
                        1.2.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (colors.isDark) 0.30f else 1f),
                                Color.White.copy(alpha = 0.06f),
                                Color.White.copy(alpha = if (colors.isDark) 0.16f else 0.70f)
                            )
                        ),
                        navShape
                    )
                    .padding(5.dp)
            ) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val itemWidth = maxWidth / items.size
                    // One pill that slides to the selected tab.
                    val pillX by animateDpAsState(
                        targetValue = itemWidth * selectedIndex,
                        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
                        label = "navPill"
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = pillX)
                            .width(itemWidth)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(25.dp))
                            .background(colors.accent.copy(alpha = 0.15f))
                            .border(1.dp, Color.White.copy(alpha = if (colors.isDark) 0.12f else 0.75f), RoundedCornerShape(25.dp))
                    )
                    Row(Modifier.fillMaxSize()) {
                        items.forEach { item ->
                            val interaction = remember { MutableInteractionSource() }
                            val tint by animateColorAsState(
                                if (item.selected) colors.accentText else colors.navText,
                                label = "navTint"
                            )
                            val bounce by animateFloatAsState(
                                targetValue = if (item.selected) 1.1f else 1f,
                                animationSpec = spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessLow),
                                label = "navBounce"
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .pressScale(interaction, 0.88f)
                                    .testTag(item.testTag ?: "nav_${item.iconRes}")
                                    .semantics(mergeDescendants = true) {
                                        role = Role.Tab
                                        this.selected = item.selected
                                        if (item.showBadge) contentDescription = item.label + " " + badgeDescription
                                    }
                                    .clickable(interactionSource = interaction, indication = null, onClick = item.onClick),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                // Extra room so the badge is never clipped.
                                Box(Modifier.size(width = 32.dp, height = 24.dp), contentAlignment = Alignment.Center) {
                                    Image(
                                        painter = painterResource(item.iconRes),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(21.dp)
                                            .graphicsLayer {
                                                scaleX = bounce
                                                scaleY = bounce
                                            },
                                        colorFilter = ColorFilter.tint(tint)
                                    )
                                    if (item.showBadge) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(end = 2.dp)
                                                .size(8.dp)
                                                .border(1.dp, colors.white, CircleShape)
                                                .background(colors.accent, CircleShape)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.label,
                                    style = cappedStyle(if (item.selected) type.navLabelActive else type.navLabel),
                                    color = tint,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            VoiceOrb(onOrbClick)
        }
    }
}

@Composable
private fun VoiceOrb(onClick: () -> Unit) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val interaction = remember { MutableInteractionSource() }
    val ring = rememberLoop(2200, reverse = false)
    Box(
        modifier = Modifier
            .size(dimens.orb)
            .pressScale(interaction, 0.88f)
            .drawBehind {
                val p = ring.value
                if (p > 0f) {
                    drawCircle(
                        color = colors.accent.copy(alpha = 0.30f * (1f - p)),
                        radius = size.minDimension / 2f * (1f + 0.3f * p)
                    )
                }
            }
            .shadow(
                elevation = dimens.shadowTileElevation,
                shape = CircleShape,
                ambientColor = colors.accent.copy(alpha = 0.40f),
                spotColor = colors.accent.copy(alpha = 0.60f)
            )
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(colors.orbInner, colors.orbOuter)))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ph_waveform_bold),
            contentDescription = stringResource(R.string.cd_voice_search),
            modifier = Modifier.size(25.dp),
            colorFilter = ColorFilter.tint(colors.onAccent)
        )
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
                // Light low on the page, so the glass bar has something to pick up.
                val low = minOf(size.width, size.height)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.accent.copy(alpha = if (colors.isDark) 0.20f else 0.22f), colors.transparent),
                        center = Offset(size.width * 0.08f, size.height),
                        radius = low * 0.75f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.orbInner.copy(alpha = if (colors.isDark) 0.14f else 0.18f), colors.transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.94f),
                        radius = low * 0.62f
                    )
                )
            }
    ) {
        content()
    }
}
