package com.balaadithya123.app1.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.balaadithya123.app1.data.*
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.components.design.*
import com.balaadithya123.app1.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkerProfileScreen(
    workerId: String,
    data: PersistedAppData,
    onBack: () -> Unit,
    onToggleSave: (String) -> Unit,
    onUpdateNote: (String, String) -> Unit,
    onRequestCallback: (Worker, String, String, String, String) -> Unit,
    onRecordView: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val resolvedWorker = remember(data.workers, workerId) {
        data.workers.find { it.id == workerId } ?: data.workers.firstOrNull()
    } ?: return

    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(workerId, resolvedWorker.id) {
        delay(500)
        loading = false
    }

    LaunchedEffect(resolvedWorker.id) {
        onRecordView(resolvedWorker.id)
    }

    val savedEntry = remember(data.savedWorkers, resolvedWorker.id) {
        data.savedWorkers.find { it.workerId == resolvedWorker.id }
    }
    val isSaved = savedEntry != null
    var noteText by remember(savedEntry?.personalNote, resolvedWorker.id) {
        mutableStateOf(savedEntry?.personalNote ?: "")
    }
    var showCallbackSheet by remember { mutableStateOf(false) }

    val workerSlips = remember(data.jobSlips, resolvedWorker.id) {
        data.jobSlips.filter { it.workerId == resolvedWorker.id }
    }
    val workerRates = remember(data.rates, resolvedWorker.id) {
        data.rates.filter { it.workerId == resolvedWorker.id }
    }

    val rateRange = remember(workerRates) {
        if (workerRates.isEmpty()) null
        else {
            val min = workerRates.minOf { it.rateMin }
            val max = workerRates.maxOf { it.rateMax }
            "${PassbookLogic.formatRupees(min)}–${PassbookLogic.formatRupees(max)} typical range"
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BcTopBar(
                title = "Professional Profile",
                onBack = onBack,
                actionIcon = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                actionContentDescription = if (isSaved) "Remove from saved" else "Save professional",
                actionTint = if (isSaved) BrandOrange else MaterialTheme.colorScheme.onSurface,
                actionTestTag = "toggle_save_worker",
                onAction = { onToggleSave(resolvedWorker.id) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = BcContentMaxWidth + 32.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (loading) {
                    item { BcProfileCardSkeleton() }
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            BcSkeleton(modifier = Modifier.fillMaxWidth(), height = 120.dp)
                            BcSkeleton(modifier = Modifier.fillMaxWidth(), height = 16.dp)
                            BcSkeleton(modifier = Modifier.fillMaxWidth(), height = 16.dp)
                            BcSkeleton(modifier = Modifier.fillMaxWidth(), height = 16.dp)
                            BcSkeleton(modifier = Modifier.fillMaxWidth(), height = 16.dp)
                            BcSkeleton(modifier = Modifier.size(40.dp), height = 40.dp)
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            (0..1).forEach {
                                BcSkeleton(modifier = Modifier.weight(1f), height = 84.dp)
                            }
                        }
                    }
                    item { BcSkeleton(modifier = Modifier.fillMaxWidth(), height = 48.dp) }
                    item { BcSkeleton(modifier = Modifier.fillMaxWidth(), height = 160.dp) }
                } else {
                    // Identity and price.
                    item {
                        BcProfileCard(
                            worker = resolvedWorker,
                            rateRange = rateRange
                        )
                    }

                    // Rates first, before biography.
                    item {
                        BcCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BcSectionHeader(title = "Rates")
                                if (workerRates.isEmpty()) {
                                    Text(
                                        text = "Ask ${resolvedWorker.name.split(" ").first()} for a quote on larger jobs.",
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    workerRates.forEach { rate ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = rate.serviceLabel,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = "${PassbookLogic.formatRupees(rate.rateMin)}–${PassbookLogic.formatRupees(rate.rateMax)}",
                                                fontFamily = SpaceGroteskFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 17.sp,
                                                color = BrandOrange
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // About.
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BcSectionHeader(title = "About")
                            Text(
                                text = resolvedWorker.about,
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Services as flat, non-interactive tags.
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BcSectionHeader(title = "Services")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                resolvedWorker.services.forEach { service ->
                                    BcTag(text = service)
                                }
                            }
                        }
                    }

                    // Two trust tiles only.
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TrustTile(
                                title = if (resolvedWorker.verified) "ID Verified" else "Pending ID",
                                subtitle = "Aadhaar & phone",
                                icon = Icons.Rounded.VerifiedUser,
                                modifier = Modifier.weight(1f)
                            )
                            TrustTile(
                                title = "~${resolvedWorker.replyMinutes}m reply",
                                subtitle = "${resolvedWorker.confirmedJobs} jobs done",
                                icon = Icons.Rounded.Bolt,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Recent work.
                    if (workerSlips.isNotEmpty()) {
                        item {
                            BcCard {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    BcSectionHeader(title = "Recent work")
                                    workerSlips.take(3).forEach { slip ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = slip.serviceLabel,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 16.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "${slip.jobDate} · ${slip.locality}",
                                                    fontSize = 14.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = PassbookLogic.formatRupees(slip.agreedRate),
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 17.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = jobStatusLabel(slip.status),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = if (slip.status == JobStatus.CONFIRMED) VerifiedEmerald else BrandOrange
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Callback.
                    item {
                        OutlinedButton(
                            onClick = { showCallbackSheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("request_callback_button"),
                            shape = BcControlShape,
                            border = BorderStroke(1.2.dp, BrandOrange)
                        ) {
                            Icon(Icons.Rounded.PhoneCallback, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Request callback slot", color = BrandOrange, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }

                    // Personal note.
                    item {
                        BcCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                BcSectionHeader(title = "My Circle note")
                                OutlinedTextField(
                                    value = noteText,
                                    onValueChange = { noteText = it },
                                    placeholder = { Text("e.g. Installed the kitchen 32A MCB cleanly, punctual.") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("worker_personal_note_input"),
                                    shape = BcControlShape
                                )
                                Button(
                                    onClick = { onUpdateNote(resolvedWorker.id, noteText) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BrandOrange,
                                        contentColor = OnAccentInk
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("save_personal_note_button")
                                ) {
                                    Text(
                                        text = if (isSaved) "Update Circle note" else "Save & pin to My Circle",
                                        color = OnAccentInk,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }

                    // Contact actions close the page instead of floating over it.
                    item(key = "profile_actions") {
                        BcActionRow(
                            onCall = { IntentActions.dialWorker(context, resolvedWorker.phone) },
                            onWhatsApp = {
                                IntentActions.openWhatsApp(
                                    context,
                                    resolvedWorker.phone,
                                    "Hi ${resolvedWorker.name}, I saw your Builderco profile in ${resolvedWorker.locality}. Are you available for ${resolvedWorker.category} work?"
                                )
                            },
                            callLabel = "Call Now",
                            whatsAppLabel = "WhatsApp",
                            callTestTag = "profile_call_button",
                            whatsAppTestTag = "profile_whatsapp_button"
                        )
                    }
                }
            }
        }
    }

    if (showCallbackSheet) {
        var clientName by remember { mutableStateOf(data.userName) }
        var clientPhone by remember { mutableStateOf("") }
        var needDesc by remember { mutableStateOf("") }
        var preferredTime by remember { mutableStateOf("Today 5–7 PM") }

        AlertDialog(
            onDismissRequest = { showCallbackSheet = false },
            title = { Text("Request callback from ${resolvedWorker.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = clientName, onValueChange = { clientName = it }, label = { Text("Your Name") }, singleLine = true)
                    OutlinedTextField(value = clientPhone, onValueChange = { clientPhone = it }, label = { Text("10-digit Phone") }, singleLine = true)
                    OutlinedTextField(value = needDesc, onValueChange = { needDesc = it }, label = { Text("Work Needed") })
                    OutlinedTextField(value = preferredTime, onValueChange = { preferredTime = it }, label = { Text("Preferred Time") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (clientPhone.filter { it.isDigit() }.length >= 10 && needDesc.isNotBlank()) {
                            onRequestCallback(resolvedWorker, clientName, clientPhone, needDesc, preferredTime)
                            showCallbackSheet = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandOrange,
                        contentColor = OnAccentInk
                    )
                ) {
                    Text("Send Request", color = OnAccentInk, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCallbackSheet = false }) { Text("Cancel") }
            }
        )
    }
}

private fun jobStatusLabel(status: JobStatus): String = when (status) {
    JobStatus.CONFIRMED -> "Completed"
    JobStatus.PENDING -> "Awaiting confirmation"
    JobStatus.DECLINED -> "Declined"
    JobStatus.CANCELLED -> "Cancelled"
}

/** Skeleton for the profile card, mirrors BcProfileCard dimensions. */
@Composable
private fun BcProfileCardSkeleton() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = BcCardShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BcSkeleton(modifier = Modifier.size(56.dp), height = 56.dp, shape = CircleShape)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    BcSkeleton(modifier = Modifier.width(200.dp), height = 18.dp)
                    BcSkeleton(modifier = Modifier.width(260.dp), height = 14.dp)
                    BcSkeleton(modifier = Modifier.width(180.dp), height = 12.dp)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BcSkeleton(modifier = Modifier.width(120.dp), height = 14.dp)
                BcSkeleton(modifier = Modifier.width(120.dp), height = 28.dp, shape = RoundedCornerShape(999.dp))
            }
            BcSkeleton(modifier = Modifier.width(160.dp), height = 22.dp)
        }
    }
}

/** Trust stat tile: icon, bold title, muted subtitle. */
@Composable
private fun TrustTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = title, tint = BrandOrange, modifier = Modifier.size(22.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}
