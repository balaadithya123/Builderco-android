package com.balaadithya123.app1.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.*
import com.balaadithya123.app1.ui.components.IntentActions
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
    val worker = remember(data.workers, workerId) {
        data.workers.find { it.id == workerId } ?: data.workers.firstOrNull()
    } ?: return

    LaunchedEffect(worker.id) {
        onRecordView(worker.id)
    }

    val savedEntry = remember(data.savedWorkers, worker.id) {
        data.savedWorkers.find { it.workerId == worker.id }
    }
    val isSaved = savedEntry != null
    var noteText by remember(savedEntry?.personalNote, worker.id) {
        mutableStateOf(savedEntry?.personalNote ?: "")
    }
    var showCallbackSheet by remember { mutableStateOf(false) }

    val workerSlips = remember(data.jobSlips, worker.id) {
        data.jobSlips.filter { it.workerId == worker.id }
    }
    val workerRates = remember(data.rates, worker.id) {
        data.rates.filter { it.workerId == worker.id }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Professional Profile", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onToggleSave(worker.id) },
                        modifier = Modifier.testTag("toggle_save_worker")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isSaved) "Remove from My Circle" else "Save to My Circle",
                            tint = if (isSaved) BrandOrange else MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { IntentActions.dialWorker(context, worker.phone) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_call_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandOrange,
                            contentColor = OnAccentInk
                        )
                    ) {
                        Icon(Icons.Rounded.Phone, contentDescription = "Call", tint = OnAccentInk, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Call Now", fontWeight = FontWeight.Bold, color = OnAccentInk)
                    }
                    OutlinedButton(
                        onClick = {
                            IntentActions.openWhatsApp(
                                context,
                                worker.phone,
                                "Hi ${worker.name}, I saw your Builderco profile in ${worker.locality}. Are you available for ${worker.category} work?"
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_whatsapp_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp", tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Identity Hero Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 0.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Brush.radialGradient(listOf(Color(0xFFF3DEC9), Color(0xFFEBD0B5))))
                                    .border(1.5.dp, Color(0xFFE6C8AE), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = worker.name.split(" ").take(2).mapNotNull { it.firstOrNull() }.joinToString(""),
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    color = Color(0xFF27221E)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(worker.name, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    if (worker.verified) {
                                        Icon(Icons.Rounded.Verified, contentDescription = "ID Verified", tint = VerifiedEmerald, modifier = Modifier.size(17.dp))
                                    }
                                }
                                Text(
                                    text = "${worker.category} · ${worker.experienceYears} yrs",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "${worker.locality} • ~${worker.distanceKm} km away",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = StarAmber, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${worker.rating} (${worker.reviewsCount} reviews)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Surface(
                                color = if (worker.availableToday) VerifiedEmerald.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (worker.availableToday) "Available Today" else "Schedule Ahead",
                                    color = if (worker.availableToday) VerifiedEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Text(worker.about, fontSize = 14.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurface)

                        worker.agencyName?.let { agName ->
                            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Apartment, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(18.dp))
                                    Text("Affiliated Agency: $agName", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }

            // Trust Triad
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TrustTile(
                        title = if (worker.verified) "ID Verified" else "Pending ID",
                        subtitle = "Aadhaar & Phone",
                        icon = Icons.Rounded.VerifiedUser,
                        modifier = Modifier.weight(1f)
                    )
                    TrustTile(
                        title = "0% Fee",
                        subtitle = "Direct Contact",
                        icon = Icons.Rounded.Handshake,
                        modifier = Modifier.weight(1f)
                    )
                    TrustTile(
                        title = "~${worker.replyMinutes}m Reply",
                        subtitle = "${worker.confirmedJobs} Confirmed",
                        icon = Icons.Rounded.Bolt,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Request Callback CTA
            item {
                OutlinedButton(
                    onClick = { showCallbackSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("request_callback_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, BrandOrange)
                ) {
                    Icon(Icons.Rounded.PhoneCallback, contentDescription = null, tint = BrandOrange)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Request Callback Slot", color = BrandOrange, fontWeight = FontWeight.Bold)
                }
            }

            // Services Offered
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Services & Proof of Work", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            worker.services.forEach { svc ->
                                AssistChip(onClick = {}, label = { Text(svc) })
                            }
                        }
                        if (worker.portfolioLabels.isNotEmpty()) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text("Verified Site Completed Photos", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            worker.portfolioLabels.forEach { item ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(16.dp))
                                    Text(item, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Personal Circle Note
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("My Circle Personal Note", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            placeholder = { Text("e.g. Installed kitchen 32A MCB cleanly, punctual.") },
                            modifier = Modifier.fillMaxWidth().testTag("worker_personal_note_input"),
                            shape = RoundedCornerShape(14.dp)
                        )
                        Button(
                            onClick = { onUpdateNote(worker.id, noteText) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                            modifier = Modifier.height(48.dp).testTag("save_personal_note_button")
                        ) {
                            Text(if (isSaved) "Update Circle Note" else "Save & Pin to My Circle", color = Color.White)
                        }
                    }
                }
            }

            // Public Passbook Track Record & Rates
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Public Work Passbook & Rates", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            text = "Base daily rate: ${PassbookLogic.formatRupees(worker.dailyRate)}/day • ${workerSlips.count { it.status == JobStatus.CONFIRMED }} confirmed slips",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        workerRates.forEach { r ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(r.serviceLabel, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                Text(
                                    "${PassbookLogic.formatRupees(r.rateMin)}–${PassbookLogic.formatRupees(r.rateMax)} ${r.rateUnit.label}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = BrandOrange
                                )
                            }
                        }
                        if (workerSlips.isNotEmpty()) {
                            HorizontalDivider()
                            workerSlips.take(3).forEach { slip ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(slip.serviceLabel, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Text("${slip.jobDate} • ${slip.locality}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        text = "${PassbookLogic.formatRupees(slip.agreedRate)} • ${slip.status.name}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (slip.status == JobStatus.CONFIRMED) VerifiedEmerald else BrandOrange
                                    )
                                }
                            }
                        }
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
            title = { Text("Request Callback from ${worker.name}", fontWeight = FontWeight.Bold) },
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
                            onRequestCallback(worker, clientName, clientPhone, needDesc, preferredTime)
                            showCallbackSheet = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
                ) {
                    Text("Send Request", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCallbackSheet = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TrustTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = title, tint = BrandOrange, modifier = Modifier.size(22.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}
