package com.balaadithya123.app1.ui.components.design

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.R
import com.balaadithya123.app1.data.domain.LocationDirectory
import com.balaadithya123.app1.data.domain.PassbookLogic
import com.balaadithya123.app1.data.model.Supplier
import com.balaadithya123.app1.data.model.Worker
import com.balaadithya123.app1.ui.components.LocalContactGate
import com.balaadithya123.app1.ui.theme.*

/**
 * Quiet Workshop design system.
 *
 * One accent (orange) for the single action on a screen, hairline borders instead of
 * stacked shadows, 16dp card radius and a two-family type scale.
 */

object BcSpace {
    val gutter: Dp = 16.dp
    val section: Dp = 24.dp
    val cardGap: Dp = 12.dp
}

/** One centered column on tablets; full width minus 16dp gutters on phones. */
val BcContentMaxWidth: Dp = 720.dp

/** Wide landscape tablet: one content column with equal side margins. */
val BcLandscapeMaxWidth: Dp = 1040.dp

val BcCardShape = RoundedCornerShape(22.dp)
val BcControlShape = RoundedCornerShape(20.dp)
val BcPillShape = RoundedCornerShape(999.dp)

/** Section title with an optional single text action. No uppercase eyebrows. */
@Composable
fun BcSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    actionTestTag: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (actionLabel != null && onAction != null) {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(BcControlShape)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .then(if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = actionLabel,
                    color = BrandOrange,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = BrandOrange,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

enum class BcTone { Neutral, Accent, Trust, Ink }

@Composable
fun BcPill(
    text: String,
    modifier: Modifier = Modifier,
    tone: BcTone = BcTone.Neutral
) {
    val bg: Color
    val fg: Color
    when (tone) {
        BcTone.Neutral -> {
            bg = MaterialTheme.colorScheme.surfaceVariant
            fg = MaterialTheme.colorScheme.onSurfaceVariant
        }
        BcTone.Accent -> {
            bg = BrandOrange.copy(alpha = 0.12f)
            fg = BrandOrange
        }
        BcTone.Trust -> {
            bg = VerifiedEmerald.copy(alpha = 0.12f)
            fg = VerifiedEmerald
        }
        BcTone.Ink -> {
            bg = MaterialTheme.colorScheme.onSurface
            fg = MaterialTheme.colorScheme.surface
        }
    }
    Box(
        modifier = modifier
            .clip(BcPillShape)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text = text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = fg, maxLines = 1)
    }
}

@Composable
fun BcAvatar(name: String, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    val initial = name.trim().split(" ").take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifBlank { "?" }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(BrandOrange.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.34f).sp,
            color = BrandOrange
        )
    }
}

@Composable
fun BcRating(value: String, mutedSuffix: String? = null, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = StarAmber,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = value,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (mutedSuffix != null) {
            Text(
                text = " $mutedSuffix",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Rupee amount at a chosen size; the unit stays small and secondary. */
@Composable
fun BcPrice(
    amount: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    numberSize: Int = 20,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = amount,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = numberSize.sp,
            lineHeight = (numberSize + 4).sp,
            color = color,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1
        )
        if (!unit.isNullOrBlank()) {
            Text(
                text = unit,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.padding(start = 4.dp, bottom = 3.dp)
            )
        }
    }
}

/** Flat, non-interactive tag for services. No border, so it cannot look tappable. */
@Composable
fun BcTag(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(BcPillShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * The one worker card used on Home, Search and Saved. The card opens the profile;
 * the two actions are solid 48dp buttons on their own row so they can never collide
 * with the name, rating or price.
 */
@Composable
fun BcWorkerRow(
    worker: Worker,
    onOpen: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier,
    highlight: String? = null,
    testTagPrefix: String = "worker_card"
) {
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
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                BcAvatar(worker.name, 48.dp)

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = worker.name,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (worker.verified) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified professional",
                                tint = VerifiedEmerald,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${worker.category} · ${worker.locality} · ${LocationDirectory.formatDistance(worker.distanceKm)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    BcRating(worker.rating.toString(), "(${worker.reviewsCount})")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BcPrice(
                    amount = PassbookLogic.formatRupees(worker.dailyRate),
                    unit = "/day",
                    numberSize = 22
                )
                if (worker.availableToday) {
                    BcPill(text = "Available today", tone = BcTone.Trust)
                }
            }

            if (!highlight.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = highlight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = BrandOrange,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            BcActionRow(
                onCall = onCall,
                onWhatsApp = onWhatsApp,
                callTestTag = "${testTagPrefix}_call_${worker.id}",
                whatsAppTestTag = "${testTagPrefix}_whatsapp_${worker.id}"
            )
        }
    }
}

/** Solid 48dp Call button. Orange fill, ink label. */
@Composable
fun BcCallButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Call",
    enabled: Boolean = true,
    testTag: String? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(48.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = BcControlShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = BrandOrange,
            contentColor = OnAccentInk,
            disabledContainerColor = BrandOrange.copy(alpha = 0.3f),
            disabledContentColor = OnAccentInk.copy(alpha = 0.45f)
        ),
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Phone,
            contentDescription = null,
            tint = if (enabled) OnAccentInk else OnAccentInk.copy(alpha = 0.45f),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = if (enabled) OnAccentInk else OnAccentInk.copy(alpha = 0.45f),
            maxLines = 1
        )
    }
}

/** Solid 48dp WhatsApp button. Green fill, ink label, outlined brand mark. */
@Composable
fun BcWhatsAppButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "WhatsApp",
    enabled: Boolean = true,
    testTag: String? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(48.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = BcControlShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = WhatsAppGreen,
            contentColor = OnAccentInk,
            disabledContainerColor = WhatsAppGreen.copy(alpha = 0.28f),
            disabledContentColor = OnAccentInk.copy(alpha = 0.45f)
        ),
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_whatsapp),
            contentDescription = null,
            tint = if (enabled) OnAccentInk else OnAccentInk.copy(alpha = 0.45f),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = if (enabled) OnAccentInk else OnAccentInk.copy(alpha = 0.45f),
            maxLines = 1
        )
    }
}

@Composable
fun BcActionRow(
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier,
    callLabel: String = "Call",
    whatsAppLabel: String = "WhatsApp",
    whatsAppEnabled: Boolean = true,
    callTestTag: String? = null,
    whatsAppTestTag: String? = null
) {
    val gate = LocalContactGate.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BcCallButton(
            onClick = { gate.guard("call professionals") { onCall() } },
            label = callLabel,
            modifier = Modifier.weight(1f),
            testTag = callTestTag
        )
        BcWhatsAppButton(
            onClick = { gate.guard("message professionals") { onWhatsApp() } },
            label = whatsAppLabel,
            enabled = whatsAppEnabled,
            modifier = Modifier.weight(1f),
            testTag = whatsAppTestTag
        )
    }
}

/** Surface + hairline card used for grouped content. */
@Composable
fun BcCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = BcCardShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(content = content)
    }
}

/** Single-line navigation row used in hubs and account screens. */
@Composable
fun BcListRow(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    testTag: String? = null,
    trailingText: String? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailingText != null) {
            Text(
                text = trailingText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (onClick != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun BcDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(start = 60.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
    )
}

/**
 * Shimmer skeleton placeholder. Reserves exact space so content sliding in does
 * not cause layout jank. Mirrors the shape and size of the real element it replaces.
 */
@Composable
fun BcSkeleton(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(4.dp),
    height: Dp = 16.dp
) {
    val transition = rememberInfiniteTransition(label = "bc_skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.32f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bc_skeleton_alpha"
    )
    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha)),
        contentAlignment = Alignment.Center
    ) {}
}

/**
 * Decluttered profile identity card: avatar + name + verified badge, meta line,
 * then the price block. Actions live in the sticky bar, never in this header.
 */
@Composable
fun BcProfileCard(
    worker: Worker,
    modifier: Modifier = Modifier,
    rateRange: String? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = BcCardShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                BcAvatar(worker.name, 56.dp)

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = worker.name,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            lineHeight = 26.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (worker.verified) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Verified professional",
                                    tint = VerifiedEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Verified",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VerifiedEmerald
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${worker.category} · ${worker.locality} · ${LocationDirectory.formatDistance(worker.distanceKm)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    BcRating(worker.rating.toString(), "(${worker.reviewsCount} reviews)")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    BcPrice(
                        amount = PassbookLogic.formatRupees(worker.dailyRate),
                        unit = "/day",
                        numberSize = 30
                    )
                    if (!rateRange.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = rateRange,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                BcPill(
                    text = if (worker.availableToday) "Available today" else "Schedule ahead",
                    tone = if (worker.availableToday) BcTone.Trust else BcTone.Neutral
                )
            }
        }
    }
}

/**
 * Centred profile hero used by the Professional Profile redesign: avatar,
 * verified name, category/locality, rating, service chips, fair-rate summary
 * and a two-up Call/WhatsApp row.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BcProfileHero(
    worker: Worker,
    rateRange: String?,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier,
    callLabel: String = "Call now",
    whatsAppLabel: String = "WhatsApp",
    callTestTag: String = "profile_call_button",
    whatsAppTestTag: String = "profile_whatsapp_button"
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BcAvatar(worker.name, 76.dp)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = worker.name,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                lineHeight = 30.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (worker.verified) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = "Verified professional",
                    tint = VerifiedEmerald,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Text(
            text = "${worker.category} · ${worker.locality} · ${LocationDirectory.formatDistance(worker.distanceKm)}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        BcRating(worker.rating.toString(), "(${worker.reviewsCount} reviews)")

        if (worker.services.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                worker.services.take(5).forEach { service -> BcTag(text = service) }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = BcCardShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 0.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "FAIR RATE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BcPrice(
                        amount = PassbookLogic.formatRupees(worker.dailyRate),
                        unit = "/day",
                        numberSize = 30
                    )
                    BcPill(
                        text = if (rateRange.isNullOrBlank()) "Ask for a quote" else "In range",
                        tone = BcTone.Trust
                    )
                }
                if (!rateRange.isNullOrBlank()) {
                    Text(
                        text = rateRange,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        BcActionRow(
            onCall = onCall,
            onWhatsApp = onWhatsApp,
            callLabel = callLabel,
            whatsAppLabel = whatsAppLabel,
            callTestTag = callTestTag,
            whatsAppTestTag = whatsAppTestTag
        )
    }
}

/**
 * Small service tag chip used in grids. Pill-shaped, muted background, accent text.
 */
@Composable
fun AssistChip(
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = BcPillShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        label()
    }
}

/** Standard top bar: back arrow, tight title block, one optional text or icon action. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BcTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actionLabel: String? = null,
    actionIcon: ImageVector? = null,
    actionContentDescription: String? = null,
    actionTint: Color = BrandOrange,
    actionTestTag: String? = null,
    onAction: (() -> Unit)? = null
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Column {
                Text(
                    text = title,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        },
        actions = {
            if (onAction != null) {
                if (actionIcon != null) {
                    IconButton(
                        onClick = onAction,
                        modifier = if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier
                    ) {
                        Icon(
                            imageVector = actionIcon,
                            contentDescription = actionContentDescription,
                            tint = actionTint
                        )
                    }
                } else if (actionLabel != null) {
                    TextButton(
                        onClick = onAction,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .then(if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier)
                    ) {
                        Text(actionLabel, color = BrandOrange, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
            navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
            actionIconContentColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

@Composable
fun BcEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (body != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = body,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onAction,
                shape = BcControlShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandOrange,
                    contentColor = OnAccentInk
                )
            ) {
                Text(actionLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Single-line entrance card for the materials section. Rates and suppliers live
 * on the Materials screen, so this card carries only the title and a chevron.
 */
@Composable
fun BcMaterialsEntryCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(BcCardShape)
            .clickable(onClick = onClick)
            .testTag("home_materials_entry_card"),
        shape = BcCardShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = RoundedCornerShape(14.dp),
                color = BrandOrangeSoft,
                border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.32f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = null,
                        tint = BrandOrange,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
            Text(
                text = "Materials & Suppliers",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/**
 * Materials list card: identity, rating, category + area and the cheapest
 * indicative price. The whole card opens the supplier profile, so there are no
 * inline steppers or call buttons here.
 */
@Composable
fun BcSupplierCard(
    supplier: Supplier,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cheapest = remember(supplier.products) {
        supplier.products.filter { it.indicativePrice != null }
            .minByOrNull { it.indicativePrice ?: Int.MAX_VALUE }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(BcCardShape)
            .clickable(onClick = onClick)
            .testTag("supplier_card_${supplier.id}"),
        shape = BcCardShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = supplier.name,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                BcRating(supplier.rating.toString())
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${supplier.category} · ${supplier.area}, ${supplier.city}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (cheapest?.indicativePrice != null) {
                    BcPrice(
                        amount = "From ${PassbookLogic.formatRupees(cheapest.indicativePrice)}",
                        unit = "/${cheapest.unit}",
                        numberSize = 20
                    )
                } else {
                    Text(
                        text = "Ask for price",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )
        }
    }
}
