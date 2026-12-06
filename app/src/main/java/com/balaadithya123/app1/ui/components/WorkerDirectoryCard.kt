package com.balaadithya123.app1.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.PassbookLogic
import com.balaadithya123.app1.data.Worker
import com.balaadithya123.app1.ui.theme.*

/**
 * One card language for every worker list in the app: search, home and saved pros.
 * Mirrors the directory card shown in the launch reel.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkerDirectoryCard(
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
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onOpen)
            .testTag("${testTagPrefix}_${worker.id}"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                WorkerAvatar(worker.name, 56)
                Spacer(modifier = Modifier.width(13.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = worker.name,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (worker.verified) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified professional",
                                tint = VerifiedEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${worker.category} · ${worker.locality} · ${worker.experienceYears} yrs",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    RatingLine(worker)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MetaPill(
                    text = if (worker.availableToday) "Available today" else "Busy today",
                    tone = if (worker.availableToday) PillTone.Sage else PillTone.Neutral
                )
                MetaPill(text = "${worker.distanceKm} km away", tone = PillTone.Coral)
                MetaPill(text = "${worker.confirmedJobs} jobs", tone = PillTone.Neutral)
                MetaPill(text = "${PassbookLogic.formatRupees(worker.dailyRate)}/day", tone = PillTone.Strong)
            }

            if (!highlight.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(BrandOrange.copy(alpha = 0.10f))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = BrandOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = highlight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSystemInDarkTheme()) Color(0xFFFDBDA3) else Color(0xFF8A2B0E)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCall,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("${testTagPrefix}_call_${worker.id}"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = "Call ${worker.name}",
                        tint = BrandOrange,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Call",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Button(
                    onClick = onWhatsApp,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("${testTagPrefix}_whatsapp_${worker.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Chat,
                        contentDescription = "WhatsApp ${worker.name}",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun WorkerAvatar(name: String, sizeDp: Int) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFFF3DEC9), Color(0xFFEBD0B5))))
            .border(1.dp, Color(0xFFE6C8AE), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.split(" ").take(2).mapNotNull { it.firstOrNull() }.joinToString("").uppercase(),
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (sizeDp * 0.32).sp,
            color = Color(0xFF27221E)
        )
    }
}

@Composable
private fun RatingLine(worker: Worker) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = StarAmber,
            modifier = Modifier.size(14.dp)
        )
        Text("${worker.rating}", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
        Text("(${worker.reviewsCount})", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = muted)
        Text("·", fontSize = 12.sp, color = muted)
        Text(
            text = "replies ~${worker.replyMinutes}m",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private enum class PillTone { Sage, Coral, Neutral, Strong }

@Composable
private fun MetaPill(text: String, tone: PillTone) {
    val dark = isSystemInDarkTheme()
    val bg: Color
    val fg: Color
    when (tone) {
        PillTone.Sage -> {
            bg = VerifiedEmerald.copy(alpha = 0.14f)
            fg = if (dark) Color(0xFF6EE7B7) else Color(0xFF0B6B4F)
        }
        PillTone.Coral -> {
            bg = BrandOrange.copy(alpha = 0.12f)
            fg = if (dark) Color(0xFFFDBDA3) else Color(0xFFB23A12)
        }
        PillTone.Strong -> {
            bg = MaterialTheme.colorScheme.onSurface
            fg = MaterialTheme.colorScheme.surface
        }
        PillTone.Neutral -> {
            bg = MaterialTheme.colorScheme.surfaceVariant
            fg = MaterialTheme.colorScheme.onSurfaceVariant
        }
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Text(text = text, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = fg, maxLines = 1)
    }
}
