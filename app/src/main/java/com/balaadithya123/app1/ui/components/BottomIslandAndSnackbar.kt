package com.balaadithya123.app1.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import com.balaadithya123.app1.ui.theme.*

data class FloatingIslandTab(
    val label: String,
    val selected: Boolean,
    val icon: ImageVector,
    val badgeCount: Int = 0,
    val testTag: String,
    val onClick: () -> Unit
)

private val IslandShape = RoundedCornerShape(30.dp)
private val TabPillShape = RoundedCornerShape(22.dp)

@Composable
fun FloatingNavIsland(
    tabs: List<FloatingIslandTab>,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background == DarkBackground || isSystemInDarkTheme()
    val outlineColor = MaterialTheme.colorScheme.outline

    val containerBrush = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(listOf(Color(0xFF1F1F26), Color(0xFF121216)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFFDF5EE)))
        }
    }

    val borderBrush = remember(isDark, outlineColor) {
        Brush.verticalGradient(
            colors = listOf(
                BrandOrange.copy(alpha = if (isDark) 0.42f else 0.30f),
                outlineColor.copy(alpha = if (isDark) 0.7f else 0.9f)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            shape = IslandShape,
            color = Color.Transparent,
            shadowElevation = 8.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(containerBrush)
                    .border(BorderStroke(1.dp, borderBrush), IslandShape)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        FloatingIslandTabItem(tab = tab, isDark = isDark)
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.FloatingIslandTabItem(
    tab: FloatingIslandTab,
    isDark: Boolean
) {
    val activeAccent = if (isDark) Color(0xFFFF7A50) else BrandOrange
    val inactiveAccent = MaterialTheme.colorScheme.onSurfaceVariant

    val tint by animateColorAsState(
        targetValue = if (tab.selected) activeAccent else inactiveAccent,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "tab_tint"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (tab.selected) 1.08f else 1.0f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "tab_icon_scale"
    )
    val pillAlpha = if (tab.selected) (if (isDark) 0.22f else 0.13f) else 0f

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(TabPillShape)
            .background(activeAccent.copy(alpha = pillAlpha))
            .then(
                if (tab.selected) {
                    Modifier.border(
                        BorderStroke(1.dp, activeAccent.copy(alpha = if (isDark) 0.36f else 0.24f)),
                        TabPillShape
                    )
                } else Modifier
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = activeAccent),
                onClick = tab.onClick
            )
            .testTag(tab.testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    tint = tint,
                    modifier = Modifier
                        .size(22.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        }
                )
                if (tab.badgeCount > 0) {
                    Surface(
                        modifier = Modifier.offset(x = 7.dp, y = (-4).dp),
                        color = BrandCoral,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, if (isDark) Color(0xFF141418) else Color.White)
                    ) {
                        Text(
                            text = if (tab.badgeCount > 9) "9+" else tab.badgeCount.toString(),
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = tab.label,
                fontSize = 11.sp,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = if (tab.selected) FontWeight.Bold else FontWeight.Medium,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.18f),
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
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
