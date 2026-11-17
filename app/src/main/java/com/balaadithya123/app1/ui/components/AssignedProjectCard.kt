package com.balaadithya123.app1.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.AgencyProject
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.theme.*

@Composable
fun AssignedProjectCard(
    project: AgencyProject,
    onCallClient: (phone: String) -> Unit,
    onWhatsAppClient: (phone: String, message: String) -> Unit,
    onUpdateStatus: (projectId: String, status: String) -> Unit,
    modifier: Modifier = Modifier,
    enableSwipeToComplete: Boolean = true
) {
    val s = LocalAppStrings.current
    val isDark = MaterialTheme.colorScheme.background == DarkBackground || isSystemInDarkTheme()
    val haptic = LocalHapticFeedback.current
    val statusNormalized = project.status.lowercase().trim()
    val isCompleted = statusNormalized == "completed" || statusNormalized == "done"
    val isInProgress = statusNormalized == "in_progress"

    val emeraldInk = if (isDark) Color(0xFF34D399) else Color(0xFF047857)
    val orangeInk = if (isDark) Color(0xFFFF8A65) else BrandOrange
    val amberInk = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
    val whatsAppInk = if (isDark) Color(0xFF4ADE80) else WhatsAppGreen

    val badgeBg = when {
        isCompleted -> VerifiedEmerald.copy(alpha = if (isDark) 0.22f else 0.14f)
        isInProgress -> BrandOrange.copy(alpha = if (isDark) 0.24f else 0.14f)
        else -> WarningAmber.copy(alpha = if (isDark) 0.22f else 0.14f)
    }
    val badgeBorder = when {
        isCompleted -> emeraldInk.copy(alpha = 0.5f)
        isInProgress -> orangeInk.copy(alpha = 0.5f)
        else -> amberInk.copy(alpha = 0.45f)
    }
    val badgeTextColor = when {
        isCompleted -> emeraldInk
        isInProgress -> orangeInk
        else -> amberInk
    }
    val badgeIcon = when {
        isCompleted -> Icons.Rounded.TaskAlt
        isInProgress -> Icons.Rounded.Bolt
        else -> Icons.Rounded.Schedule
    }
    val badgeLabel = when {
        isCompleted -> s.statusCompleted
        isInProgress -> s.statusInProgress
        else -> s.statusAssigned
    }

    val cardBg by animateColorAsState(
        targetValue = if (isCompleted) {
            if (isDark) Color(0xFF101916) else Color(0xFFF2FBF7)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = spring(),
        label = "project_card_bg"
    )
    val cardBorder by animateColorAsState(
        targetValue = when {
            isCompleted -> VerifiedEmerald.copy(alpha = if (isDark) 0.38f else 0.35f)
            isInProgress -> BrandOrange.copy(alpha = if (isDark) 0.55f else 0.45f)
            else -> MaterialTheme.colorScheme.outline
        },
        animationSpec = spring(),
        label = "project_card_border"
    )

    val swipeEnabled = !isCompleted && enableSwipeToComplete
    val dismissState = rememberSwipeToDismissBoxState(
        initialValue = SwipeToDismissBoxValue.Settled,
        confirmValueChange = { targetValue ->
            if (swipeEnabled && (targetValue == SwipeToDismissBoxValue.StartToEnd || targetValue == SwipeToDismissBoxValue.EndToStart)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onUpdateStatus(project.id, "completed")
                true
            } else {
                false
            }
        },
        positionalThreshold = { totalDistance -> totalDistance * 0.35f }
    )

    var hasTriggeredThresholdHaptic by remember(project.id) { mutableStateOf(false) }
    LaunchedEffect(dismissState.targetValue, isCompleted) {
        if (swipeEnabled && dismissState.targetValue != SwipeToDismissBoxValue.Settled) {
            if (!hasTriggeredThresholdHaptic) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                hasTriggeredThresholdHaptic = true
            }
        } else {
            hasTriggeredThresholdHaptic = false
        }
    }

    LaunchedEffect(project.id, isCompleted) {
        if (!isCompleted && dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier
            .fillMaxWidth()
            .testTag("project_swipe_box_${project.id}"),
        enableDismissFromStartToEnd = swipeEnabled,
        enableDismissFromEndToStart = swipeEnabled,
        gesturesEnabled = swipeEnabled,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val isDragging = swipeEnabled && direction != SwipeToDismissBoxValue.Settled
            val willComplete = dismissState.targetValue != SwipeToDismissBoxValue.Settled
            val iconScale by animateFloatAsState(
                targetValue = if (willComplete) 1.18f else 0.92f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                label = "swipe_complete_icon_scale"
            )
            val alignment = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                SwipeToDismissBoxValue.Settled -> Alignment.CenterEnd
            }

            if (isDragging) {
                val gradientColors = if (willComplete) {
                    listOf(Color(0xFF047857), Color(0xFF10B981))
                } else {
                    listOf(Color(0xFF064E3B), Color(0xFF047857))
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.horizontalGradient(gradientColors))
                        .padding(horizontal = 22.dp),
                    contentAlignment = alignment
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (direction == SwipeToDismissBoxValue.EndToStart) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (willComplete) s.swipeReleaseLabel else s.swipeDragLabel,
                                    color = Color.White,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = project.title,
                                    color = Color.White.copy(alpha = 0.82f),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.size(42.dp).scale(iconScale),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = if (willComplete) 0.28f else 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = if (willComplete) 0.7f else 0.35f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.TaskAlt,
                                    contentDescription = "Mark project completed",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        if (direction == SwipeToDismissBoxValue.StartToEnd) {
                            Column(horizontalAlignment = Alignment.Start) {
                                Text(
                                    text = if (willComplete) s.swipeReleaseLabel else s.swipeDragLabel,
                                    color = Color.White,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = project.title,
                                    color = Color.White.copy(alpha = 0.82f),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.fillMaxSize())
            }
        }
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().testTag("project_card_${project.id}"),
            shape = RoundedCornerShape(20.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder),
            shadowElevation = if (isCompleted || isDark) 0.dp else 2.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = project.title,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = project.service,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isCompleted) emeraldInk else orangeInk
                    )
                }

                // Redesigned Top Status Badge Pill
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, badgeBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = badgeLabel,
                            tint = badgeTextColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = badgeLabel,
                            color = badgeTextColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Client & Site Details
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (project.clientName.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.PersonOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Client: ${project.clientName}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                val metaParts = listOfNotNull(
                    project.location.takeIf { it.isNotBlank() },
                    project.deadline.takeIf { it.isNotBlank() }?.let { "Due $it" }
                )
                if (metaParts.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = metaParts.joinToString(" • "),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Active Project Contact & Status Buttons (hidden smoothly once completed)
            AnimatedVisibility(
                visible = !isCompleted,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (project.clientPhone.isNotBlank()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onCallClient(project.clientPhone) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Call,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    s.callClient,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    onWhatsAppClient(
                                        project.clientPhone,
                                        "Hi ${project.clientName}, regarding ${project.title} via Builderco"
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, whatsAppInk.copy(alpha = 0.45f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = WhatsAppGreen.copy(alpha = if (isDark) 0.18f else 0.08f),
                                    contentColor = whatsAppInk
                                ),
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Chat,
                                    contentDescription = null,
                                    tint = whatsAppInk,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    s.whatsappLabel,
                                    color = whatsAppInk,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!isInProgress) {
                            OutlinedButton(
                                onClick = { onUpdateStatus(project.id, "in_progress") },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, orangeInk.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = BrandOrange.copy(alpha = if (isDark) 0.18f else 0.10f),
                                    contentColor = orangeInk
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("project_start_${project.id}")
                            ) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = orangeInk,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    s.startWork,
                                    color = orangeInk,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                        Button(
                            onClick = { onUpdateStatus(project.id, "completed") },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF059669),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("project_done_${project.id}")
                        ) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                s.markDone,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    if (swipeEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Swipe,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = s.swipeToMarkDoneHint,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Clean Completed Footer (replaces active action buttons)
            AnimatedVisibility(
                visible = isCompleted,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VerifiedEmerald.copy(alpha = if (isDark) 0.16f else 0.10f),
                    border = BorderStroke(1.dp, emeraldInk.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Verified,
                                contentDescription = "Completed",
                                tint = emeraldInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = s.jobFinishedSynced,
                                color = emeraldInk,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                        TextButton(
                            onClick = { onUpdateStatus(project.id, "in_progress") },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text(
                                text = s.reopenLabel,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
            }
        }
    }
}
