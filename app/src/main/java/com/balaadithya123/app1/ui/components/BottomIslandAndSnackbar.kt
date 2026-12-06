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
    val globalActions = LocalGlobalAssistantActions.current
    val s = LocalAppStrings.current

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
            Surface(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .widthIn(min = 276.dp, max = 420.dp),
                shape = CapsuleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        DynamicIslandCapsuleTab(tab = tab, isDark = isDark)
                    }
                }
            }

            // Voice entry point stays available, but reads as a quiet secondary action.
            Surface(
                onClick = globalActions.onOpenVoiceAssistant,
                shape = CircleShape,
                color = BrandOrange,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, OnAccentInk.copy(alpha = 0.12f)),
                modifier = Modifier
                    .size(52.dp)
                    .testTag("island_voice_orb")
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = s.startVoiceCall,
                        tint = OnAccentInk,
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
    isDark: Boolean
) {
    val itemWeight by animateFloatAsState(
        targetValue = if (tab.selected) 1.7f else 1f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "island_weight"
    )
    val iconTint by animateColorAsState(
        targetValue = if (tab.selected) OnAccentInk else MaterialTheme.colorScheme.onSurfaceVariant,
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
                    Modifier.background(BrandOrange)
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
                            val s = if (tab.selected) 1.03f else 1.0f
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
                            .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape)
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
                        color = OnAccentInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (tab.badgeCount > 0) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Surface(
                            color = OnAccentInk.copy(alpha = 0.16f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = if (tab.badgeCount > 9) "9+" else tab.badgeCount.toString(),
                                color = OnAccentInk,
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
