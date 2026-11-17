package com.balaadithya123.app1.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortalTopAppBar(
    portalBadge: String,
    isRefreshing: Boolean = false,
    onRefresh: (() -> Unit)? = null,
    refreshTestTag: String = "portal_refresh_button"
) {
    val s = com.balaadithya123.app1.ui.i18n.LocalAppStrings.current
    val globalActions = com.balaadithya123.app1.ui.i18n.LocalGlobalAssistantActions.current
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BuildercoBrandLogo()
                Surface(
                    color = BrandOrangeSoft,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = portalBadge,
                        color = BrandOrange,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 0.4.sp,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
        },
        actions = {
            LanguagePickerChip(
                currentLanguage = s.language,
                onClick = globalActions.onOpenLanguagePicker,
                compact = true
            )
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(
                onClick = globalActions.onOpenVoiceAssistant,
                modifier = Modifier.testTag("portal_voice_call_button")
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Rounded.RecordVoiceOver,
                    contentDescription = s.startVoiceCall,
                    tint = BrandOrange
                )
            }
            if (onRefresh != null) {
                IconButton(
                    onClick = onRefresh,
                    enabled = !isRefreshing,
                    modifier = Modifier.testTag(refreshTestTag)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh Portal Data",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    )
}

@Composable
fun SupabaseSyncPill(
    syncStatus: com.balaadithya123.app1.data.SupabaseSyncStatus,
    onSyncNow: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background == DarkBackground
    val (dotColor, label) = when (syncStatus.connectionState) {
        com.balaadithya123.app1.data.RealtimeConnectionState.LIVE ->
            (if (isDark) Color(0xFF34D399) else Color(0xFF059669)) to "Supabase Live"
        com.balaadithya123.app1.data.RealtimeConnectionState.SYNCING ->
            BrandOrange to "Syncing..."
        com.balaadithya123.app1.data.RealtimeConnectionState.CONNECTING ->
            WarningAmber to "Connecting..."
        com.balaadithya123.app1.data.RealtimeConnectionState.ERROR ->
            DangerRose to "Reconnecting"
        com.balaadithya123.app1.data.RealtimeConnectionState.DISCONNECTED ->
            MaterialTheme.colorScheme.onSurfaceVariant to "Standby"
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = dotColor.copy(alpha = if (isDark) 0.16f else 0.10f),
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.35f)),
        onClick = { onSyncNow?.invoke() },
        enabled = onSyncNow != null && syncStatus.connectionState != com.balaadithya123.app1.data.RealtimeConnectionState.SYNCING
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                color = dotColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            if (onSyncNow != null) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Sync with Supabase",
                    tint = dotColor,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

data class CompletenessCheckItem(
    val label: String,
    val completed: Boolean
)

@Composable
fun ProfileCompletenessCard(
    title: String,
    items: List<CompletenessCheckItem>,
    actionLabel: String? = null,
    actionTestTag: String = "completeness_action_button",
    onActionClick: (() -> Unit)? = null
) {
    val doneCount = items.count { it.completed }
    val pct = if (items.isEmpty()) 0 else (doneCount * 100) / items.size
    val accent = when {
        pct >= 85 -> VerifiedEmerald
        pct >= 50 -> BrandOrange
        else -> WarningAmber
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("$doneCount of ${items.size} steps completed", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(
                    color = accent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "$pct%",
                        color = accent,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { pct / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accent,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { item ->
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (item.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (item.completed) "${item.label} completed" else "${item.label} incomplete",
                                    tint = if (item.completed) VerifiedEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = item.label,
                                    fontSize = 12.sp,
                                    color = if (item.completed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            if (actionLabel != null && onActionClick != null && pct < 100) {
                OutlinedButton(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag(actionTestTag)
                ) {
                    Text(actionLabel, color = BrandOrange, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun PortalStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color = BrandOrange
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = value,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = accent
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PortalEmptyCard(title: String, subtitle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun RemotePortfolioThumbnail(
    url: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val imageBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = url) {
        value = withContext(Dispatchers.IO) { decodeRemoteOrDataUriBitmap(url) }
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        val bmp = imageBitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Photo,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

private fun decodeRemoteOrDataUriBitmap(url: String): ImageBitmap? = runCatching {
    if (url.isBlank()) return@runCatching null
    val bytes = if (url.startsWith("data:image", ignoreCase = true)) {
        val b64 = url.substringAfter("base64,", "")
        if (b64.isBlank()) return@runCatching null
        Base64.decode(b64, Base64.DEFAULT)
    } else {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 6000
            readTimeout = 8000
        }
        val data = conn.inputStream.use { it.readBytes() }
        conn.disconnect()
        data
    }
    val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)?.asImageBitmap()
}.getOrNull()
