package com.balaadithya123.app1.ui.components.design

import com.balaadithya123.app1.ui.design.pressScale
import com.balaadithya123.app1.ui.design.SegmentedControl
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.LocalTextStyle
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.domain.LocationDirectory
import com.balaadithya123.app1.data.domain.PassbookLogic
import com.balaadithya123.app1.data.model.Worker
import com.balaadithya123.app1.ui.components.LocalContactGate
import com.balaadithya123.app1.ui.theme.*

/**
 * Components introduced by the paper redesign.
 *
 * The palette, radii and type scale live in `ui/theme`; this file holds the
 * shared surfaces the redesigned screens are built from, so Home, the role
 * dashboards and the registration flow stay visually identical.
 */

/** Decorative colour + icon pair for a service or material category. */
data class BcTileVisual(
    val background: Color,
    val ink: Color,
    val icon: ImageVector
)

/**
 * Liquid-glass category tile from the "Icon effect A" reference sheet.
 *
 * The glass stack (tinted body, coloured orbs, inner glow, caustic, specular
 * rim, coloured shadow) and the gradient jewel glyph live in [IconEffects].
 */
@Composable
fun BcGlassTile(
    category: String,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    tileIndex: Int = 0,
    pressed: Boolean = false
) {
    LiquidGlassIconTile(
        category = category,
        modifier = modifier,
        size = size,
        tileIndex = tileIndex,
        pressed = pressed
    )
}


fun bcTileVisual(category: String): BcTileVisual = when (category.lowercase()) {
    "electrician", "electrical" -> BcTileVisual(TileCream, TileCreamInk, Icons.Rounded.Bolt)
    "plumber", "plumbing" -> BcTileVisual(TileBlue, TileBlueInk, Icons.Rounded.Plumbing)
    "cleaning" -> BcTileVisual(TileMint, TileMintInk, Icons.Rounded.CleaningServices)
    "painting", "paint" -> BcTileVisual(TilePeach, TilePeachInk, Icons.Rounded.ImagesearchRoller)
    "carpenter", "carpentry" -> BcTileVisual(TileSand, TileSandInk, Icons.Rounded.Handyman)
    "mason", "masonry" -> BcTileVisual(TileClay, TileClayInk, Icons.Rounded.Engineering)
    "ac repair", "ac" -> BcTileVisual(TileAqua, TileAquaInk, Icons.Rounded.AcUnit)
    "cement" -> BcTileVisual(Color(0xFFDAD5CE), Color(0xFF5E5148), Icons.Rounded.Inventory2)
    "tiles" -> BcTileVisual(Color(0xFFE3A98A), Color(0xFF6B4423), Icons.Rounded.TableRows)
    else -> BcTileVisual(BannerDarkBg, Color.White, Icons.Rounded.Apps)
}

/** 64dp liquid-glass tile with the label underneath. Used in 4-column grids. */
@Composable
fun BcServiceTile(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    category: String? = null,
    tileColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
    tileIndex: Int = 0
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val iconScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.86f,
        animationSpec = tween(durationMillis = 240),
        label = "service_icon_enter"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (category != null) {
            BcGlassTile(
                category = category,
                size = 64.dp,
                modifier = Modifier.graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
                tileIndex = tileIndex,
                pressed = pressed
            )
        } else {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(tileColor)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                        RoundedCornerShape(22.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier
                        .size(28.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        }
                )
            }
        }
        Text(
            text = label,
            fontSize = 13.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Service tile that derives its glass tile from the category name. */
@Composable
fun BcCategoryTile(
    category: String,
    modifier: Modifier = Modifier,
    label: String = category,
    onClick: () -> Unit,
    tileIndex: Int = 0
) {
    val visual = bcTileVisual(category)
    BcServiceTile(
        label = label,
        icon = visual.icon,
        modifier = modifier.testTag("service_tile_${category.lowercase()}"),
        category = category,
        tileColor = visual.background,
        iconColor = visual.ink,
        onClick = onClick,
        tileIndex = tileIndex
    )
}

/** Segmented pill track used to sort professionals. */
@Composable
fun BcSortTabs(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    SegmentedControl(options = labels, selectedIndex = selectedIndex, onSelect = onSelect, modifier = modifier)
}

/**
 * The app's own segmented control: a pill track with an accent pill on the
 * active tab. Messages, Search and the Home sort row share this one tab
 * language instead of the Material segmented button.
 */
@Composable
fun BcSegmentedTabs(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    icons: List<ImageVector?> = emptyList(),
    testTags: List<String?> = emptyList()
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(BcPillShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val contentColor =
                if (selected) BrandOrange else MaterialTheme.colorScheme.onSurfaceVariant
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(BcPillShape)
                    .background(
                        if (selected) MaterialTheme.colorScheme.surface else Color.Transparent
                    )
                    .border(
                        width = if (selected) 1.dp else 0.dp,
                        color = if (selected) BrandOrange.copy(alpha = 0.30f) else Color.Transparent,
                        shape = BcPillShape
                    )
                    .clickable { onSelect(index) }
                    .then(
                        testTags.getOrNull(index)?.let { Modifier.testTag(it) } ?: Modifier
                    ),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                icons.getOrNull(index)?.let { icon ->
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Section heading with an optional supporting line and a single text action. */
@Composable
fun BcSectionHeading(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    actionTestTag: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = if (subtitle == null) Alignment.CenterVertically else Alignment.Top
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                lineHeight = 26.sp,
                letterSpacing = (-0.4).sp,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            Row(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(BcControlShape)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 6.dp)
                    .then(if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = actionLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/** Solid rounded button used inside cards (Call / WhatsApp / Find a pro). */
@Composable
fun BcSolidButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = BrandOrange,
    content: Color = Color.White,
    testTag: String? = null
) {
    val colors = BuilderTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(BuilderTheme.dimens.buttonRadius)
    val primary = container == BrandOrange
    val whatsApp = container == WhatsAppGreen
    val fill = when {
        primary -> Brush.linearGradient(listOf(colors.orbInner, colors.orbOuter))
        whatsApp -> Brush.verticalGradient(listOf(colors.white.copy(alpha = 0.95f), colors.white.copy(alpha = 0.70f)))
        else -> SolidColor(container)
    }
    val textColor = if (whatsApp) colors.ink else if (primary) colors.onAccent else content
    Row(
        modifier = modifier
            .heightIn(min = 46.dp)
            .pressScale(interaction, 0.95f)
            .clip(shape)
            .background(fill)
            .border(1.dp, if (primary) Color.White.copy(alpha = 0.22f) else colors.line, shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = if (whatsApp) WhatsAppGreen else textColor, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = BuilderTheme.type.button,
            color = textColor,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * The professional card from the redesign: tinted photo band with a verified
 * badge, save toggle, overlapping avatar, rating/distance line, price row and
 * two full-width contact actions. The card body opens the profile.
 */
@Composable
fun BcProCard(
    worker: Worker,
    saved: Boolean,
    onOpen: () -> Unit,
    onToggleSave: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "pro_card",
    showSave: Boolean = true,
    note: String? = null,
    onOpenRating: (() -> Unit)? = null
) {
    val visual = bcTileVisual(worker.category)
    val gate = LocalContactGate.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(BcCardShape)
            .clickable(onClick = onOpen)
            .testTag("${testTagPrefix}_${worker.id}"),
        shape = BcCardShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .background(visual.background)
                    .drawBehind {
                        val step = 12.dp.toPx()
                        val radius = 1.2.dp.toPx()
                        var y = step / 2
                        while (y < size.height) {
                            var x = step / 2
                            while (x < size.width) {
                                drawCircle(visual.ink.copy(alpha = 0.11f), radius, Offset(x, y))
                                x += step
                            }
                            y += step
                        }
                    }
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = null,
                    tint = visual.ink.copy(alpha = 0.22f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 44.dp)
                        .size(104.dp)
                )
                if (worker.verified) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .clip(BcPillShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = BrandGreenDeep,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Verified",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                if (showSave) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleSave)
                            .testTag("${testTagPrefix}_save_${worker.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (saved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (saved) "Remove from saved" else "Save professional",
                                tint = if (saved) BrandOrange else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .offset(y = (-40).dp)
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(visual.ink)
                            .border(4.dp, MaterialTheme.colorScheme.surface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = worker.name.trim().split(" ")
                                .take(2)
                                .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                                .joinToString("")
                                .ifBlank { "?" },
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = worker.name,
                                fontSize = 17.sp,
                                lineHeight = 21.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text(
                            text = "${worker.category} \u00B7 ${worker.locality}",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .padding(top = 3.dp)
                                .then(
                                    if (onOpenRating != null) {
                                        Modifier.clickable(onClick = onOpenRating)
                                    } else Modifier
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "View ratings",
                                tint = StarAmber,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = worker.rating.toString(),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "(${worker.reviewsCount})",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(3.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.outline)
                            )
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = LocationDirectory.formatDistance(worker.distanceKm),
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${PassbookLogic.formatRupees(worker.dailyRate)}/${PassbookLogic.formatRateUnit(worker.rateUnit)}",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            lineHeight = 32.sp,
                            letterSpacing = (-0.6).sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "/day",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 3.dp, bottom = 4.dp)
                        )
                    }
                    if (worker.availableToday) {
                        Row(
                            modifier = Modifier
                                .clip(BcPillShape)
                                .background(LightGreenContainer)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(BrandGreenBright)
                            )
                            Text(
                                text = "Available today",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BrandGreenDeep,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (!note.isNullOrBlank()) {
                    Text(
                        text = note,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = BrandOrange,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BcSolidButton(
                        label = "Call",
                        icon = Icons.Rounded.Phone,
                        onClick = { gate.guard("call professionals") { onCall() } },
                        modifier = Modifier.weight(1f),
                        container = visual.ink,
                        testTag = "${testTagPrefix}_call_${worker.id}"
                    )
                    BcSolidButton(
                        label = "WhatsApp",
                        icon = Icons.Rounded.Chat,
                        onClick = { gate.guard("message professionals") { onWhatsApp() } },
                        modifier = Modifier.weight(1f),
                        container = BrandGreen,
                        testTag = "${testTagPrefix}_whatsapp_${worker.id}"
                    )
                }
            }
        }
    }
}

/** Initials for a card avatar: first letter of the first two words. */
private fun bcInitials(name: String): String =
    name.trim().split(" ")
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifBlank { "?" }

/**
 * The identity block every directory card shares: tinted initials avatar,
 * name, trade · area and the star rating, in that order. Workers, agencies
 * and suppliers present the same fields the same way so a list reads as one
 * family; [trailing] carries the card-specific actions.
 */
@Composable
fun BcCardIdentity(
    name: String,
    category: String,
    area: String,
    rating: Double,
    reviewsCount: Int = 0,
    verified: Boolean = false,
    avatarSize: Dp = 44.dp,
    modifier: Modifier = Modifier,
    rateLine: String? = null,
    onRatingClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val visual = bcTileVisual(category)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .background(visual.ink)
                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = bcInitials(name),
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (avatarSize.value * 0.34f).sp,
                color = Color.White
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = name,
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (verified) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Verified",
                        tint = BrandGreenDeep,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Text(
                text = "$category \u00B7 $area",
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.then(
                    if (onRatingClick != null) {
                        Modifier.clickable(onClick = onRatingClick)
                    } else {
                        Modifier
                    }
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = StarAmber,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "%.1f".format(rating),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (reviewsCount > 0) {
                    Text(
                        text = "($reviewsCount)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!rateLine.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outline)
                    )
                    Text(
                        text = rateLine,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        trailing?.invoke()
    }
}

/**
 * Compact professional card for chat and list suggestions: the Home card's
 * identity (tinted initials avatar, name, trade · area, rating) without the
 * price band, save toggle or full-width action row.
 */
@Composable
fun BcMiniProCard(
    worker: Worker,
    onOpen: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "mini_pro_card"
) {
    val gate = LocalContactGate.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(BcCardShape)
            .clickable(onClick = onOpen)
            .testTag("${testTagPrefix}_${worker.id}"),
        shape = BcCardShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        BcCardIdentity(
            name = worker.name,
            category = worker.category,
            area = worker.locality,
            rating = worker.rating,
            verified = worker.verified,
            rateLine = "${PassbookLogic.formatRupees(worker.dailyRate)}/${PassbookLogic.formatRateUnit(worker.rateUnit)}",
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(BrandOrange.copy(alpha = 0.12f))
                            .clickable { gate.guard("call professionals") { onCall() } }
                            .testTag("${testTagPrefix}_call_${worker.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = "Call ${worker.name}",
                            tint = BrandOrange,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(BrandGreen.copy(alpha = 0.12f))
                            .clickable { gate.guard("message professionals") { onWhatsApp() } }
                            .testTag("${testTagPrefix}_whatsapp_${worker.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Chat,
                            contentDescription = "WhatsApp ${worker.name}",
                            tint = BrandGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        )
    }
}

/** Same silhouette as [BcProCard] so the list does not jump when data lands. */
@Composable
fun BcProCardSkeleton(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = BcCardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            BcSkeleton(
                modifier = Modifier.fillMaxWidth(),
                height = 84.dp,
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
            )
            Column(
                modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Box(modifier = Modifier.offset(y = (-40).dp)) {
                        BcSkeleton(
                            modifier = Modifier.size(60.dp),
                            height = 60.dp,
                            shape = CircleShape
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BcSkeleton(modifier = Modifier.fillMaxWidth(0.55f), height = 17.dp)
                        BcSkeleton(modifier = Modifier.fillMaxWidth(0.75f), height = 14.dp)
                        BcSkeleton(modifier = Modifier.fillMaxWidth(0.42f), height = 14.dp)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BcSkeleton(modifier = Modifier.width(104.dp), height = 30.dp)
                    BcSkeleton(modifier = Modifier.width(124.dp), height = 32.dp, shape = BcPillShape)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BcSkeleton(modifier = Modifier.weight(1f), height = 52.dp, shape = RoundedCornerShape(18.dp))
                    BcSkeleton(modifier = Modifier.weight(1f), height = 52.dp, shape = RoundedCornerShape(18.dp))
                }
            }
        }
    }
}

/** Accent banner with the same-day promise and a white call to action. */
@Composable
fun BcSameDayBanner(
    onFindPro: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Fix it today.",
    body: String = "Book verified pros who are available right now.",
    actionLabel: String = "Find a pro"
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 186.dp),
        shape = BcCardShape,
        color = BrandOrange,
        contentColor = Color.White
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                // Artwork is authored against a 186dp-tall banner, then scaled
                // as a whole so the hat keeps its proportions and its baseline
                // stays aligned with the spotlight on taller or shorter cards.
                val k = size.height / 186.dp.toPx()
                val cx = size.width * 0.83f
                val brimTop = size.height - 24.dp.toPx() * k

                // Soft spotlight circle tucked under the hat's baseline.
                drawCircle(
                    color = Color.White.copy(alpha = 0.14f),
                    radius = 116.dp.toPx() * k,
                    center = Offset(size.width * 0.85f, size.height + 18.dp.toPx() * k)
                )

                scale(scaleX = k, scaleY = k, pivot = Offset(cx, brimTop)) {
                // Hard-hat illustration matching the prototype artwork.
                val outline = BannerDarkBg

                // Dome: true semi-circle, radius = half its width, with short
                // vertical sides that disappear behind the brim.
                val domeRadius = 62.dp.toPx()
                val domeBottom = brimTop + 5.dp.toPx()
                val dome = Path().apply {
                    moveTo(cx - domeRadius, domeBottom)
                    lineTo(cx - domeRadius, brimTop)
                    cubicTo(
                        cx - domeRadius, brimTop - domeRadius * 1.33f,
                        cx + domeRadius, brimTop - domeRadius * 1.33f,
                        cx + domeRadius, brimTop
                    )
                    lineTo(cx + domeRadius, domeBottom)
                    close()
                }
                drawPath(dome, color = StarAmber)
                drawPath(dome, color = outline, style = Stroke(width = 5.dp.toPx()))

                // Cream centre stripe with dark edges.
                val stripeHalf = 8.dp.toPx()
                val stripeTop = brimTop - 58.dp.toPx()
                drawRoundRect(
                    color = Color(0xFFFFF0C9),
                    topLeft = Offset(cx - stripeHalf, stripeTop),
                    size = androidx.compose.ui.geometry.Size(stripeHalf * 2, brimTop + 1.dp.toPx() - stripeTop),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(stripeHalf, stripeHalf)
                )
                listOf(-stripeHalf, stripeHalf).forEach { dx ->
                    drawLine(
                        color = outline,
                        start = Offset(cx + dx, stripeTop + 2.dp.toPx()),
                        end = Offset(cx + dx, brimTop - 2.dp.toPx()),
                        strokeWidth = 2.4.dp.toPx()
                    )
                }

                // Brim: a shallow curve, wider than the dome, with rounded ends
                // and a thin yellow line inset along its face.
                val brim = Path().apply {
                    moveTo(cx - 80.dp.toPx(), brimTop)
                    lineTo(cx + 80.dp.toPx(), brimTop)
                }
                // The brim is yellow like the dome, ringed by the same dark
                // outline, so it is drawn as a wide dark stroke with a narrower
                // amber stroke on top.
                drawPath(
                    brim,
                    color = outline,
                    style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round)
                )
                drawPath(
                    brim,
                    color = StarAmber,
                    style = Stroke(width = 11.5.dp.toPx(), cap = StrokeCap.Round)
                )
                val brimInset = Path().apply {
                    moveTo(cx - 69.dp.toPx(), brimTop + 1.dp.toPx())
                    lineTo(cx + 69.dp.toPx(), brimTop + 1.dp.toPx())
                }
                drawPath(
                    brimInset,
                    color = outline,
                    style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                )

                // Highlight on the left shoulder of the dome.
                // Reflection: a gloss band that follows the dome's contour on the
                // left instead of a flat slash, stopping short of the stripe.
                val glossRadius = domeRadius * 0.78f
                drawArc(
                    color = Color(0xFFFFF6DF).copy(alpha = 0.92f),
                    startAngle = 203f,
                    sweepAngle = 47f,
                    useCenter = false,
                    topLeft = Offset(cx - glossRadius, brimTop - glossRadius),
                    size = androidx.compose.ui.geometry.Size(glossRadius * 2, glossRadius * 2),
                    style = Stroke(width = 3.4.dp.toPx(), cap = StrokeCap.Round)
                )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 220.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp,
                        lineHeight = 31.sp,
                        letterSpacing = (-0.8).sp,
                        color = Color.White
                    )
                    Text(
                        text = body,
                        fontFamily = BodyFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier.widthIn(max = 190.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(BcPillShape)
                        .background(Color.White)
                        .clickable(onClick = onFindPro)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = actionLabel,
                        fontFamily = BodyFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LightTextPrimary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = LightTextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/** Material category card: pattern square + label, two per row. */
@Composable
fun BcMaterialTile(
    label: String,
    kind: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 74.dp)
            .clip(BcCardShape)
            .clickable(onClick = onClick)
            .testTag("material_tile_${kind.lowercase()}"),
        shape = BcCardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(materialPatternBase(kind)),
                contentAlignment = Alignment.Center
            ) {
                MaterialPattern(kind)
            }
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun materialPatternBase(kind: String): Color = when (kind.lowercase()) {
    "cement" -> Color(0xFFDAD5CE)
    "tiles" -> Color(0xFFE3A98A)
    "paint" -> Color.Transparent
    else -> TileGold
}

@Composable
private fun MaterialPattern(kind: String) {
    when (kind.lowercase()) {
        "cement" -> Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 8.dp.toPx()
            var y = step / 2
            while (y < size.height) {
                var x = step / 2
                while (x < size.width) {
                    drawCircle(Color(0xFF9C948A), 1.3.dp.toPx(), Offset(x, y))
                    x += step
                }
                y += step
            }
        }
        "tiles" -> Canvas(modifier = Modifier.fillMaxSize()) {
            val cell = size.minDimension / 3f
            val stroke = 2.dp.toPx()
            var i = 1
            while (i < 3) {
                drawLine(LightBackground, Offset(cell * i, 0f), Offset(cell * i, size.height), stroke)
                drawLine(LightBackground, Offset(0f, cell * i), Offset(size.width, cell * i), stroke)
                i++
            }
        }
        "paint" -> Row(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f).fillMaxHeight().background(BrandGreen))
            Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFFF2B134)))
            Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFF2F7D8C)))
        }
        else -> Icon(
            imageVector = Icons.Rounded.Bolt,
            contentDescription = null,
            tint = LightTextPrimary,
            modifier = Modifier.size(24.dp)
        )
    }
}

/** Compact KPI tile for the role dashboards. */
@Composable
fun BcStatTile(
    value: String,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    caption: String? = null,
    testTag: String? = null
) {
    Surface(
        modifier = modifier
            .clip(BcCardShape)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = BcCardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = value,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                letterSpacing = (-0.5).sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!caption.isNullOrBlank()) {
                Text(
                    text = caption,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Step indicator for the guided registration flow. */
@Composable
fun BcStepBar(
    step: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(total) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(BcPillShape)
                        .background(
                            if (index <= step) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                )
            }
        }
        Text(
            text = "Step ${step + 1} of $total",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Large selectable card used to choose a role before registering. */
@Composable
fun BcRoleCard(
    title: String,
    body: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(BcCardShape)
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = BcCardShape,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = body,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

/** Filled, rounded input used by registration and profile forms. */
@Composable
fun BcFormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions =
        androidx.compose.foundation.text.KeyboardOptions.Default,
    isError: Boolean = false,
    supportingText: String? = null,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation =
        androidx.compose.ui.text.input.VisualTransformation.None,
    singleLine: Boolean = true,
    minHeight: Dp = 56.dp,
    testTag: String? = null
) {
    val colors = BuilderTheme.colors
    val type = BuilderTheme.type
    val shape = BuilderTheme.shapes.field
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        if (isError) colors.warn else if (focused) colors.ink else colors.line,
        label = "formFieldBorder"
    )
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = singleLine,
        textStyle = type.inputText.copy(color = colors.ink),
        cursorBrush = SolidColor(colors.accent),
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        interactionSource = interaction,
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        decorationBox = { inner ->
            Column {
                Text(
                    label,
                    style = type.label.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink2,
                    modifier = Modifier.padding(start = 2.dp, bottom = 5.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = minHeight)
                        .clip(shape)
                        .background(colors.white)
                        .border(if (focused) 2.dp else 1.5.dp, borderColor, shape)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
                ) {
                    if (value.isEmpty() && placeholder != null) {
                        Text(placeholder, style = type.inputText, color = colors.ink2.copy(alpha = 0.7f), maxLines = 1)
                    }
                    inner()
                }
                if (supportingText != null) {
                    Text(
                        supportingText,
                        style = type.caption,
                        color = if (isError) colors.warn else colors.ink2,
                        modifier = Modifier.padding(start = 2.dp, top = 4.dp)
                    )
                }
            }
        }
    )
}
