package com.balaadithya123.app1.ui.screens.worker

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.components.*
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.i18n.LocalGlobalAssistantActions
import com.balaadithya123.app1.ui.theme.*
import java.time.LocalDate

@Composable
fun WorkerDashboardScreen(
    state: AppUiState,
    onRefresh: () -> Unit,
    onToggleAvailability: (String, Boolean, Boolean) -> Unit,
    onSetAwayWindow: (String?, String?) -> Unit,
    onUploadPortfolioPhoto: (Uri) -> Unit,
    onDeletePortfolioPhoto: (String) -> Unit,
    onJoinAgency: (String) -> Unit,
    onLeaveAgency: () -> Unit,
    onUpdateProjectStatus: (String, String) -> Unit,
    onOpenLeads: () -> Unit,
    onOpenPassbook: () -> Unit,
    onOpenAccountEdit: () -> Unit,
    onOpenRates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val globalActions = LocalGlobalAssistantActions.current
    val session = state.data.authSession
    val stats = state.workerStats
    val workerId = stats?.workerId.orEmpty()
    val displayName = stats?.workerName?.ifBlank { session?.name.orEmpty() } ?: session?.name.orEmpty().ifBlank { "Worker" }
    val categoryLabel = stats?.category?.ifBlank { session?.category.orEmpty() }?.ifBlank { "Trade Specialist" } ?: "Trade Specialist"
    val localityLabel = stats?.locality?.ifBlank { session?.location.orEmpty() }?.ifBlank { state.data.selectedLocation } ?: state.data.selectedLocation
    val availToday = stats?.availableToday ?: true
    val urgentToday = stats?.urgentToday ?: false
    val referralCode = stats?.referralCode.orEmpty().ifBlank {
        "BC-${displayName.take(3).uppercase().ifBlank { "WRK" }}"
    }

    var joinCodeInput by remember { mutableStateOf("") }
    var showAwayDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onUploadPortfolioPhoto(uri)
    }

    val completenessItems = remember(stats, session, state.workerPortfolio) {
        val aboutText = stats?.about?.ifBlank { session?.about.orEmpty() } ?: session?.about.orEmpty()
        val servicesText = stats?.services?.ifBlank { session?.services.orEmpty() } ?: session?.services.orEmpty()
        val phoneVal = stats?.phone?.ifBlank { session?.phone.orEmpty() } ?: session?.phone.orEmpty()
        val expYears = stats?.experienceYears ?: (session?.experience?.toIntOrNull() ?: 0)
        listOf(
            CompletenessCheckItem("Work Photo", state.workerPortfolio.isNotEmpty() || !session?.avatarUrl.isNullOrBlank()),
            CompletenessCheckItem("Full Name", displayName.isNotBlank()),
            CompletenessCheckItem("Trade", categoryLabel != "Trade Specialist" && categoryLabel.isNotBlank()),
            CompletenessCheckItem("Service Area", localityLabel.isNotBlank()),
            CompletenessCheckItem("Services List", servicesText.isNotBlank()),
            CompletenessCheckItem("Experience", expYears > 0),
            CompletenessCheckItem("Bio / About", aboutText.length >= 10),
            CompletenessCheckItem("Phone", phoneVal.length >= 10),
            CompletenessCheckItem("Verified", stats?.phoneVerified == true)
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PortalTopAppBar(
                portalBadge = "WORKER PORTAL",
                isRefreshing = state.workerDashLoading,
                onRefresh = onRefresh,
                refreshTestTag = "worker_dash_refresh"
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
                    .widthIn(max = 880.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            if (state.workerDashLoading) {
                item {
                    BcDashboardSkeleton(contentPadding = PaddingValues(0.dp), rows = 3)
                }
                return@LazyColumn
            }

            if (!state.dashboardError.isNullOrBlank()) {
                item {
                    Surface(
                        color = DangerRose.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DangerRose.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = state.dashboardError,
                            color = DangerRose,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // Worker Identity & Live Availability + Away Window
            item {
                Surface(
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
                                Text(displayName, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 21.sp)
                                Text("$categoryLabel • $localityLabel", color = BrandOrange, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                if (!session?.email.isNullOrBlank()) {
                                    Text(session!!.email, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (stats?.phoneVerified == true) {
                                Surface(color = VerifiedEmerald.copy(alpha = 0.14f), shape = RoundedCornerShape(10.dp)) {
                                    Text(
                                        "Verified",
                                        color = VerifiedEmerald,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.availableTodayTitle, fontWeight = FontWeight.Medium)
                                Text(s.availableTodaySubtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = availToday,
                                onCheckedChange = { onToggleAvailability(workerId, it, urgentToday) },
                                modifier = Modifier.testTag("worker_available_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.urgentTodayTitle, fontWeight = FontWeight.Medium)
                                Text(s.urgentTodaySubtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = urgentToday && availToday,
                                enabled = availToday,
                                onCheckedChange = { onToggleAvailability(workerId, availToday, it) },
                                modifier = Modifier.testTag("worker_urgent_switch")
                            )
                        }

                        HorizontalDivider()

                        val hasAway = !stats?.awayFrom.isNullOrBlank() || !stats?.awayUntil.isNullOrBlank()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.awayWindowTitle, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                Text(
                                    text = if (hasAway) "Away: ${stats?.awayFrom ?: "Today"} → ${stats?.awayUntil ?: "TBD"}"
                                    else "No upcoming leave dates scheduled",
                                    fontSize = 11.sp,
                                    color = if (hasAway) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (hasAway) {
                                    TextButton(
                                        onClick = { onSetAwayWindow(null, null) },
                                        modifier = Modifier.testTag("worker_clear_away_button")
                                    ) { Text("Clear", color = DangerRose, fontSize = 12.sp) }
                                }
                                OutlinedButton(
                                    onClick = { showAwayDialog = true },
                                    modifier = Modifier.height(44.dp).testTag("worker_set_away_button")
                                ) {
                                    Icon(Icons.Rounded.EventBusy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (hasAway) "Edit" else "Set Away", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Profile Reach & Leads Summary
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PortalStatTile("7d Reach", "${stats?.profileViewsThisWeek ?: 0}", Modifier.weight(1f))
                    PortalStatTile("Total Views", "${stats?.profileViewsTotal ?: 0}", Modifier.weight(1f))
                    PortalStatTile("New Leads", "${state.workerCallbacks.count { it.status == "new" }}", Modifier.weight(1f), VerifiedEmerald)
                    PortalStatTile("Jobs", "${state.workerProjects.size}", Modifier.weight(1f), BrandCoral)
                }
            }

            // Quick Portal Actions
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onOpenLeads,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("worker_quick_leads")
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = OnAccentInk, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Leads (${state.workerCallbacks.size})", color = OnAccentInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = onOpenRates,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("worker_quick_rates")
                    ) {
                        Icon(Icons.Rounded.CurrencyRupee, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Rates (${state.passbookRates.size})", color = BrandOrange, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = onOpenPassbook,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("worker_quick_passbook")
                    ) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Passbook (${state.passbookJobs.size})", color = BrandOrange, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            // Profile Completeness Meter
            item {
                ProfileCompletenessCard(
                    title = "Worker Profile Completeness",
                    items = completenessItems,
                    actionLabel = "Edit Profile & Improve Score",
                    actionTestTag = "worker_improve_completeness_button",
                    onActionClick = onOpenAccountEdit
                )
            }

            // Worker Referral Code Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = BrandOrangeSoft,
                    border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Worker Referral Code", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = BrandCoral)
                            Text(referralCode, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = BrandOrange)
                            Text("Invite fellow tradespeople to Builderco", fontSize = 11.sp, color = BrandCoral)
                        }
                        Row {
                            IconButton(
                                onClick = { copyToClipboard(context, "Referral Code", referralCode) },
                                modifier = Modifier.testTag("worker_copy_referral_button")
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Referral Code", tint = BrandOrange)
                            }
                            IconButton(
                                onClick = {
                                    IntentActions.openWhatsApp(
                                        context,
                                        "",
                                        "Join Builderco with my worker referral code $referralCode at https://builderco.vercel.app"
                                    )
                                },
                                modifier = Modifier.testTag("worker_share_referral_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share Referral Code", tint = WhatsAppGreen)
                            }
                        }
                    }
                }
            }

            // Work Portfolio Photos (Upload + Delete)
            item {
                Surface(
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
                                Text("Work Portfolio (${state.workerPortfolio.size})", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Real site photos boost customer trust", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Button(
                                onClick = {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.height(48.dp).testTag("worker_upload_photo_button")
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = OnAccentInk, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Upload", color = OnAccentInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }

                        if (state.workerPortfolio.isEmpty()) {
                            Text(
                                "No portfolio photos uploaded yet. Tap Upload to add completed job photos.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(state.workerPortfolio, key = { it.id }) { photo ->
                                    Box(modifier = Modifier.width(128.dp)) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            RemotePortfolioThumbnail(
                                                url = photo.url,
                                                contentDescription = photo.caption.ifBlank { "Work photo" },
                                                modifier = Modifier.fillMaxWidth().height(96.dp)
                                            )
                                            Text(
                                                text = photo.moderationStatus.uppercase(),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (photo.moderationStatus == "approved") VerifiedEmerald else WarningAmber
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeletePortfolioPhoto(photo.id) },
                                            modifier = Modifier.align(Alignment.TopEnd).testTag("worker_delete_photo_${photo.id}")
                                        ) {
                                            Surface(
                                                color = Color.Black.copy(alpha = 0.65f),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Delete Photo",
                                                    tint = OnAccentInk,
                                                    modifier = Modifier.padding(4.dp).size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Agency Affiliation Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val aff = state.workerAffiliation
                        if (aff != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Agency Affiliation", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("${aff.agencyName} (${aff.agencyCode})", fontWeight = FontWeight.SemiBold, color = BrandOrange, fontSize = 14.sp)
                                    if (aff.agencyLocation.isNotBlank()) {
                                        Text(aff.agencyLocation, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                if (aff.verified) {
                                    Icon(Icons.Rounded.Verified, contentDescription = "Verified Agency", tint = VerifiedBlue)
                                }
                            }
                            OutlinedButton(
                                onClick = onLeaveAgency,
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("worker_unlink_agency_button")
                            ) { Text("Unlink from Agency", color = DangerRose, fontWeight = FontWeight.SemiBold) }
                        } else {
                            Text("Join a Service Agency", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Enter your agency's AGN-XXXX code to receive crew project assignments.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            OutlinedTextField(
                                value = joinCodeInput,
                                onValueChange = { joinCodeInput = it },
                                label = { Text("Agency Invite Code (e.g. AGN-85F7)") },
                                singleLine = true,
                                isError = joinCodeInput.isNotBlank() && joinCodeInput.trim().length < 4,
                                supportingText = {
                                    Text(
                                        if (joinCodeInput.isNotBlank() && joinCodeInput.trim().length < 4) {
                                            "That code looks too short"
                                        } else {
                                            "Ask your agency for their AGN code"
                                        }
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().testTag("worker_join_agency_input")
                            )
                            Button(
                                onClick = {
                                    onJoinAgency(joinCodeInput.trim())
                                    joinCodeInput = ""
                                },
                                enabled = joinCodeInput.trim().length >= 4,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("worker_join_agency_button")
                            ) { Text("Join Agency", color = OnAccentInk, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }

            // Assigned Agency Projects
            val activeProjects = state.workerProjects.filterNot {
                it.status.equals("completed", ignoreCase = true) || it.status.equals("done", ignoreCase = true)
            }
            val completedProjects = state.workerProjects.filter {
                it.status.equals("completed", ignoreCase = true) || it.status.equals("done", ignoreCase = true)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${s.assignedProjectsHeader} (${activeProjects.size})",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    if (completedProjects.isNotEmpty()) {
                        Text(
                            "${completedProjects.size} ${s.statusCompleted}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VerifiedEmerald
                        )
                    }
                }
            }
            if (state.workerProjects.isEmpty()) {
                item {
                    PortalEmptyCard(
                        s.noAgencyProjectsTitle,
                        "When your linked agency assigns a project, you can contact the client and update job status here."
                    )
                }
            } else {
                if (activeProjects.isEmpty()) {
                    item {
                        PortalEmptyCard(
                            s.allJobsCompletedTitle,
                            "Great work! Your completed projects are archived below."
                        )
                    }
                } else {
                    items(activeProjects, key = { it.id }) { proj ->
                        AssignedProjectCard(
                            project = proj,
                            onCallClient = { phone -> IntentActions.dialWorker(context, phone) },
                            onWhatsAppClient = { phone, msg -> IntentActions.openWhatsApp(context, phone, msg) },
                            onUpdateStatus = onUpdateProjectStatus,
                            modifier = Modifier.animateItem()
                        )
                    }
                }
                if (completedProjects.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${s.completedJobsHeader} (${completedProjects.size})",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(completedProjects, key = { "done-${it.id}" }) { proj ->
                        AssignedProjectCard(
                            project = proj,
                            onCallClient = { phone -> IntentActions.dialWorker(context, phone) },
                            onWhatsAppClient = { phone, msg -> IntentActions.openWhatsApp(context, phone, msg) },
                            onUpdateStatus = onUpdateProjectStatus,
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
        }
    }

    if (showAwayDialog) {
        var awayFrom by remember { mutableStateOf(stats?.awayFrom ?: LocalDate.now().plusDays(1).toString()) }
        var awayUntil by remember { mutableStateOf(stats?.awayUntil ?: LocalDate.now().plusDays(3).toString()) }

        AlertDialog(
            onDismissRequest = { showAwayDialog = false },
            title = { Text("Schedule Away Window", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Mark dates when you are unavailable so customers aren't left waiting.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AssistChip(
                            onClick = {
                                val d = LocalDate.now().plusDays(1).toString()
                                awayFrom = d; awayUntil = d
                            },
                            label = { Text("Tomorrow") }
                        )
                        AssistChip(
                            onClick = {
                                awayFrom = LocalDate.now().plusDays(1).toString()
                                awayUntil = LocalDate.now().plusDays(3).toString()
                            },
                            label = { Text("Next 3 Days") }
                        )
                        AssistChip(
                            onClick = {
                                awayFrom = LocalDate.now().plusDays(1).toString()
                                awayUntil = LocalDate.now().plusDays(7).toString()
                            },
                            label = { Text("Next 7 Days") }
                        )
                    }
                    OutlinedTextField(
                        value = awayFrom,
                        onValueChange = { awayFrom = it },
                        label = { Text("From Date (YYYY-MM-DD)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = awayUntil,
                        onValueChange = { awayUntil = it },
                        label = { Text("Until Date (YYYY-MM-DD)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = awayFrom.isNotBlank() && awayUntil.isNotBlank(),
                    onClick = {
                        onSetAwayWindow(awayFrom.trim(), awayUntil.trim())
                        showAwayDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
                ) { Text("Save Dates", color = OnAccentInk) }
            },
            dismissButton = { TextButton(onClick = { showAwayDialog = false }) { Text("Cancel") } }
        )
    }
}
