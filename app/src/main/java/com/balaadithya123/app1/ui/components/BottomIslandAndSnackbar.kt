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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
 * Floating navigation from the Home redesign: a dark 68dp island holding
 * icon+label tabs with an accent pill on the active tab, plus a detached
 * accent voice orb. Works on phones and tablets (capped at 560dp wide).
 */
@Composable
fun BuildercoDynamicIsland(
    tabs: List<FloatingIslandTab>,
    modifier: Modifier = Modifier
) {
    val globalActions = LocalGlobalAssistantActions.current
    val s = LocalAppStrings.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.widthIn(max = 560.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(68.dp)
                    .shadow(18.dp, CapsuleShape),
                shape = CapsuleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        DynamicIslandCapsuleTab(tab = tab)
                    }
                }
            }

            Surface(
                onClick = globalActions.onOpenVoiceAssistant,
                shape = CircleShape,
                color = BrandOrange,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .size(68.dp)
                    .shadow(18.dp, CircleShape)
                    .testTag("island_voice_orb")
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = s.startVoiceCall,
                        tint = OnAccentInk,
                        modifier = Modifier.size(28.dp)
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
    tab: FloatingIslandTab
) {
    val contentColor = if (tab.selected) OnAccentInk
    else MaterialTheme.colorScheme.onSurfaceVariant
    val tabScale by animateFloatAsState(
        targetValue = if (tab.selected) 1.03f else 1f,
        animationSpec = tween(180),
        label = "nav_tab_scale"
    )

    Box(
        modifier = Modifier
            .weight(1f)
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
                indication = ripple(bounded = true, color = Color.White),
                onClick = tab.onClick
            )
            .graphicsLayer {
                scaleX = tabScale
                scaleY = tabScale
            }
            .testTag(tab.testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp)
                )
                if (tab.badgeCount > 0 && !tab.selected) {
                    Box(
                        modifier = Modifier
                            .offset(x = 5.dp, y = (-2).dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(BrandOrange)
                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                    )
                }
            }
            Text(
                text = tab.label,
                fontSize = 12.sp,
                lineHeight = 12.sp,
                fontWeight = if (tab.selected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

/** App-wide toast: dark pill, one message, optional action such as Undo. */
@Composable
fun BuildercoSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val colors = com.balaadithya123.app1.ui.theme.BuilderTheme.colors
    val type = com.balaadithya123.app1.ui.theme.BuilderTheme.type
    SnackbarHost(
        hostState = hostState,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 6.dp)
    ) { data ->
        val action = data.visuals.actionLabel
        Surface(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = colors.ink,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = data.visuals.message,
                    style = type.body,
                    color = colors.onInk,
                    modifier = Modifier.weight(1f).padding(vertical = 8.dp)
                )
                if (action != null) {
                    androidx.compose.material3.TextButton(onClick = { data.performAction() }) {
                        Text(text = action, style = type.button, color = colors.okOnDark)
                    }
                }
            }
        }
    }
}
