package com.balaadithya123.app1.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.i18n.LocalGlobalAssistantActions
import com.balaadithya123.app1.ui.theme.*

data class FloatingIslandTab(
    val label: String,
    val selected: Boolean,
    val icon: ImageVector,
    val badgeCount: Int = 0,
    val testTag: String,
    val onClick: () -> Unit
)

private val CapsuleShape = RoundedCornerShape(999.dp)

/**
 * New Floating Dynamic Island dock:
 * Compact centered capsule with an expanding BrandOrange->BrandCoral active tab pill
 * alongside a detached floating Voice AI quick-launch orb. Works cleanly on both phones and tablets.
 */
@Composable
fun BuildercoDynamicIsland(
    tabs: List<FloatingIslandTab>,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background == DarkBackground || isSystemInDarkTheme()
    val outlineColor = MaterialTheme.colorScheme.outline
    val globalActions = LocalGlobalAssistantActions.current
    val s = LocalAppStrings.current

    val containerBrush = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(listOf(Color(0xFF202029), Color(0xFF131318)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFFBF3EC)))
        }
    }

    val borderBrush = remember(isDark, outlineColor) {
        Brush.verticalGradient(
            colors = listOf(
                if (isDark) Color.White.copy(alpha = 0.18f) else BrandOrange.copy(alpha = 0.35f),
                outlineColor.copy(alpha = if (isDark) 0.45f else 0.7f)
            )
        )
    }

    val activePillBrush = remember {
        Brush.horizontalGradient(listOf(BrandOrange, BrandCoral))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.widthIn(max = 500.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Main Dynamic Island Capsule
            Surface(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .widthIn(min = 276.dp, max = 420.dp),
                shape = CapsuleShape,
                color = Color.Transparent,
                shadowElevation = 14.dp
            ) {
                Box(
                    modifier = Modifier
                        .background(containerBrush)
                        .border(BorderStroke(1.2.dp, borderBrush), CapsuleShape)
                        .padding(horizontal = 7.dp, vertical = 7.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tabs.forEach { tab ->
                            DynamicIslandCapsuleTab(
                                tab = tab,
                                isDark = isDark,
                                activePillBrush = activePillBrush
                            )
                        }
                    }
                }
            }

            // Detached Floating Voice Assistant Orb
            Surface(
                onClick = globalActions.onOpenVoiceAssistant,
                shape = CircleShape,
                color = BrandOrange,
                shadowElevation = 12.dp,
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = if (isDark) 0.25f else 0.55f)),
                modifier = Modifier
                    .size(56.dp)
                    .testTag("island_voice_orb")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(activePillBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = s.startVoiceCall,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingNavIsland(
    tabs: List<FloatingIslandTab>,
    modifier: Modifier = Modifier
) {
    BuildercoDynamicIsland(tabs = tabs, modifier = modifier)
}

@Composable
private fun RowScope.DynamicIslandCapsuleTab(
    tab: FloatingIslandTab,
    isDark: Boolean,
    activePillBrush: Brush
) {
    val itemWeight by animateFloatAsState(
        targetValue = if (tab.selected) 1.85f else 1f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "island_weight"
    )
    val iconTint by animateColorAsState(
        targetValue = if (tab.selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "island_tint"
    )

    Box(
        modifier = Modifier
            .weight(itemWeight)
            .fillMaxHeight()
            .clip(CapsuleShape)
            .then(
                if (tab.selected) {
                    Modifier.background(activePillBrush)
                } else {
                    Modifier.background(Color.Transparent)
                }
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = BrandOrange),
                onClick = tab.onClick
            )
            .padding(horizontal = if (tab.selected) 12.dp else 4.dp)
            .testTag(tab.testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    tint = iconTint,
                    modifier = Modifier
                        .size(21.dp)
                        .graphicsLayer {
                            val s = if (tab.selected) 1.05f else 1.0f
                            scaleX = s
                            scaleY = s
                        }
                )
                if (tab.badgeCount > 0 && !tab.selected) {
                    Box(
                        modifier = Modifier
                            .offset(x = 4.dp, y = (-3).dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(BrandCoral)
                            .border(1.dp, if (isDark) Color(0xFF16161C) else Color.White, CircleShape)
                    )
                }
            }

            AnimatedVisibility(
                visible = tab.selected,
                enter = fadeIn(tween(150)) + expandHorizontally(tween(160)),
                exit = fadeOut(tween(100)) + shrinkHorizontally(tween(140))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tab.label,
                        fontSize = 12.sp,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (tab.badgeCount > 0) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Surface(
                            color = Color.White.copy(alpha = 0.24f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = if (tab.badgeCount > 9) "9+" else tab.badgeCount.toString(),
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BuildercoSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 6.dp)
    ) { data ->
        val msg = data.visuals.message
        val lower = msg.lowercase()
        val isError = lower.contains("fail") || lower.contains("error") || lower.contains("could not") || lower.contains("expired")
        val isSuccess = !isError && (
            lower.contains("completed") ||
                lower.contains("saved") ||
                lower.contains("synced") ||
                lower.contains("marked") ||
                lower.contains("uploaded") ||
                lower.contains("joined") ||
                lower.contains("created") ||
                lower.contains("signed in") ||
                lower.contains("welcome")
            )

        val accentColor = when {
            isError -> Color(0xFFFB7185)
            isSuccess -> Color(0xFF34D399)
            else -> BrandOrange
        }
        val leadingIcon = when {
            isError -> Icons.Rounded.ErrorOutline
            isSuccess -> Icons.Rounded.CheckCircle
            else -> Icons.Rounded.NotificationsActive
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF1A1A21),
            shadowElevation = 14.dp,
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.16f),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = msg,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 18.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
