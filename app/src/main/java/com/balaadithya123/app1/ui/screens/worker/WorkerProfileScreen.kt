package com.balaadithya123.app1.ui.screens.worker

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.remote.*
import com.balaadithya123.app1.data.seed.*
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.components.LocalContactGate
import com.balaadithya123.app1.ui.components.RatingReviewSheet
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
    onAddRating: (String, String, Int, String) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gate = LocalContactGate.current

    val resolvedWorker = remember(data.workers, workerId, data.selectedLocation) {
        val base = data.workers.find { it.id == workerId } ?: data.workers.firstOrNull()
        base?.copy(distanceKm = LocationFilter.distanceFor(base, data.selectedLocation))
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
    var showRatingSheet by remember { mutableStateOf(false) }
    val workerReviews = remember(data.ratingReviews, resolvedWorker.id) {
        data.ratingReviews.filter { it.targetType == "worker" && it.targetId == resolvedWorker.id }
    }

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
                onAction = { gate.guard("save professionals") { onToggleSave(resolvedWorker.id) } }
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
                    // Identity, fair rate and contact actions.
                    item {
                        BcProfileHero(
                            worker = resolvedWorker,
                            rateRange = rateRange,
                            onCall = { IntentActions.dialWorker(context, resolvedWorker.phone) },
                            onWhatsApp = {
                                IntentActions.openWhatsApp(
                                    context,
                                    resolvedWorker.phone,
                                    "Hi ${resolvedWorker.name}, I saw your Builderco profile in ${resolvedWorker.locality}. Are you available for ${resolvedWorker.category} work?"
                                )
                            },
                            callTestTag = "profile_call_button",
                            whatsAppTestTag = "profile_whatsapp_button"
                        )
                    }
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surface,
                            shape = BcCardShape
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { showRatingSheet = true }.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("★ ${"%.1f".format(resolvedWorker.rating)} · ${resolvedWorker.reviewsCount} reviews",
                                    fontWeight = FontWeight.Bold, color = BrandOrange)
                            }
                        }
                    }

                    // Rates / work passbook, before biography.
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
                                                fontFamily = DisplayFontFamily,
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

                    // Work passbook (recent jobs).
                    if (workerSlips.isNotEmpty()) {
                        item {
                            BcCard {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    BcSectionHeader(title = "Work passbook")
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
                                                    fontFamily = DisplayFontFamily,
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
                            onClick = { gate.guard("request a callback") { showCallbackSheet = true } },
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
                                    onClick = { gate.guard("save Circle notes") { onUpdateNote(resolvedWorker.id, noteText) } },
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
                }
            }
        }
    }

    if (showCallbackSheet) {
        var clientName by remember {
            mutableStateOf(data.authSession?.name?.ifBlank { data.userName } ?: data.userName)
        }
        var clientPhone by remember {
            mutableStateOf(ContactValidation.sanitizeMobileInput(data.authSession?.phone.orEmpty()))
        }
        var needDesc by remember { mutableStateOf("") }
        var preferredTime by remember { mutableStateOf("Today 5–7 PM") }
        var showErrors by remember { mutableStateOf(false) }

        val phoneValid = ContactValidation.isValidMobile(clientPhone)
        val workValid = needDesc.isNotBlank()
        val formValid = phoneValid && workValid

        AlertDialog(
            onDismissRequest = { showCallbackSheet = false },
            title = { Text("Request callback from ${resolvedWorker.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = clientName,
                        onValueChange = { clientName = it },
                        label = { Text("Your name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = clientPhone,
                        onValueChange = { clientPhone = ContactValidation.sanitizeMobileInput(it) },
                        label = { Text("10-digit mobile") },
                        singleLine = true,
                        isError = showErrors && !phoneValid,
                        supportingText = {
                            Text(
                                if (showErrors && !phoneValid) "Enter the full 10-digit number"
                                else "Digits only, no +91"
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("callback_phone_input")
                    )
                    OutlinedTextField(
                        value = needDesc,
                        onValueChange = { needDesc = it },
                        label = { Text("Work needed") },
                        isError = showErrors && !workValid,
                        supportingText = if (showErrors && !workValid) {
                            { Text("Tell the professional what you need") }
                        } else {
                            null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("callback_work_input")
                    )
                    OutlinedTextField(
                        value = preferredTime,
                        onValueChange = { preferredTime = it },
                        label = { Text("Preferred time") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (showErrors && !formValid) {
                        Text(
                            text = "Check the highlighted fields to continue.",
                            color = DangerRose,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showErrors = true
                        if (formValid) {
                            onRequestCallback(
                                resolvedWorker,
                                clientName.trim(),
                                ContactValidation.normalizeMobile(clientPhone),
                                needDesc.trim(),
                                preferredTime.trim().ifBlank { "Today" }
                            )
                            showCallbackSheet = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandOrange,
                        contentColor = OnAccentInk
                    ),
                    modifier = Modifier.testTag("callback_send_button")
                ) {
                    Text("Send Request", color = OnAccentInk, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCallbackSheet = false }) { Text("Cancel") }
            }
        )
    }
    if (showRatingSheet) {
        RatingReviewSheet(
            targetName = resolvedWorker.name,
            reviews = workerReviews,
            isAuthenticated = data.authSession != null,
            onDismiss = { showRatingSheet = false },
            onSubmit = { rating, feedback ->
                onAddRating("worker", resolvedWorker.id, rating, feedback)
            },
            onRequestSignIn = { gate.requireSignIn("leave a rating") }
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
