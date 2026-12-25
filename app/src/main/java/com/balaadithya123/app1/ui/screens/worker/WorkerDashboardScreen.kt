package com.balaadithya123.app1.ui.screens.worker

import com.balaadithya123.app1.ui.design.riseItems
import com.balaadithya123.app1.ui.design.riseItem
import com.balaadithya123.app1.ui.design.BcGlassButton
import com.balaadithya123.app1.ui.design.BcButton
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.graphics.vector.ImageVector
import com.balaadithya123.app1.ui.design.LocalBarClearance
import com.balaadithya123.app1.ui.design.ActionTile
import com.balaadithya123.app1.ui.design.AvatarInitials
import com.balaadithya123.app1.ui.design.BuilderButton
import com.balaadithya123.app1.ui.design.ButtonVariant
import com.balaadithya123.app1.ui.design.CodeCard
import com.balaadithya123.app1.ui.design.GlassSurface
import com.balaadithya123.app1.ui.design.PortalStat
import com.balaadithya123.app1.ui.design.StatGrid
import com.balaadithya123.app1.ui.design.Token
import com.balaadithya123.app1.ui.design.ToggleRow
import com.balaadithya123.app1.R
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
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
import com.balaadithya123.app1.ui.components.design.*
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
        containerColor = Color.Transparent,
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = {
            BcTopBar(
                title = "Worker portal",
                subtitle = displayName,
                actionIcon = Icons.Rounded.Refresh,
                actionContentDescription = "Refresh worker dashboard",
                actionTestTag = "worker_dash_refresh",
                onAction = onRefresh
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
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp + LocalBarClearance.current),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            if (state.workerDashLoading) {
                riseItem(0) {
                    BcDashboardSkeleton(contentPadding = PaddingValues(0.dp), rows = 3)
                }
                return@LazyColumn
            }

            if (!state.dashboardError.isNullOrBlank()) {
                riseItem(1) {
                    BcCard {
                        Text(
                            text = state.dashboardError,
                            color = DangerRose,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            // Who you are
            riseItem(2) {
                GlassSurface(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        AvatarInitials(displayName)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(displayName, style = BuilderTheme.type.wordmark, color = BuilderTheme.colors.ink, maxLines = 2)
                            Text("$categoryLabel • $localityLabel", style = BuilderTheme.type.label, color = BuilderTheme.colors.accentText)
                            if (!session?.email.isNullOrBlank()) {
                                Text(
                                    session!!.email,
                                    style = BuilderTheme.type.caption,
                                    color = BuilderTheme.colors.ink2,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (stats?.phoneVerified == true) {
                            Token("Verified", tint = BuilderTheme.colors.ok)
                        }
                    }
                }
            }

            // Availability and leave
            riseItem(3) {
                GlassSurface(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ToggleRow(
                            title = s.availableTodayTitle,
                            subtitle = s.availableTodaySubtitle,
                            checked = availToday,
                            onCheckedChange = { onToggleAvailability(workerId, it, urgentToday) },
                            testTag = "worker_available_switch"
                        )
                        ToggleRow(
                            title = s.urgentTodayTitle,
                            subtitle = s.urgentTodaySubtitle,
                            checked = urgentToday && availToday,
                            enabled = availToday,
                            onCheckedChange = { onToggleAvailability(workerId, availToday, it) },
                            testTag = "worker_urgent_switch"
                        )
                        HorizontalDivider(color = BuilderTheme.colors.divider)

                        val hasAway = !stats?.awayFrom.isNullOrBlank() || !stats?.awayUntil.isNullOrBlank()
                        Column {
                            Text(s.awayWindowTitle, style = BuilderTheme.type.title, color = BuilderTheme.colors.ink)
                            Text(
                                text = if (hasAway) "Away: ${stats?.awayFrom ?: "Today"} → ${stats?.awayUntil ?: "TBD"}"
                                else "No upcoming leave dates scheduled",
                                style = BuilderTheme.type.caption,
                                color = if (hasAway) BuilderTheme.colors.warn else BuilderTheme.colors.ink2
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (hasAway) {
                                BuilderButton(
                                    text = "Clear",
                                    onClick = { onSetAwayWindow(null, null) },
                                    variant = ButtonVariant.Destructive,
                                    modifier = Modifier.weight(1f).testTag("worker_clear_away_button")
                                )
                            }
                            BuilderButton(
                                text = if (hasAway) "Edit dates" else "Set away dates",
                                onClick = { showAwayDialog = true },
                                variant = ButtonVariant.Secondary,
                                modifier = Modifier.weight(1f).testTag("worker_set_away_button")
                            )
                        }
                    }
                }
            }

            riseItem(4) {
                StatGrid(
                    stats = listOf(
                        PortalStat("${stats?.profileViewsThisWeek ?: 0}", "Views this week", R.drawable.ph_user_regular),
                        PortalStat("${stats?.profileViewsTotal ?: 0}", "Total views", R.drawable.ph_squares_four_regular),
                        PortalStat("${state.workerCallbacks.count { it.status == "new" }}", "New leads", R.drawable.ph_bell_ringing_regular),
                        PortalStat("${state.workerProjects.size}", "Jobs", R.drawable.ph_clipboard_text_regular)
                    ),
                    wide = LocalConfiguration.current.screenWidthDp >= 600
                )
            }

            riseItem(5) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionTile("Leads", R.drawable.ph_bell_ringing_regular, onOpenLeads, Modifier.weight(1f), state.workerCallbacks.size, "worker_quick_leads")
                    ActionTile("Rates", R.drawable.ph_currency_inr_duotone, onOpenRates, Modifier.weight(1f), state.passbookRates.size, "worker_quick_rates")
                    ActionTile("Passbook", R.drawable.ph_receipt_regular, onOpenPassbook, Modifier.weight(1f), state.passbookJobs.size, "worker_quick_passbook")
                }
            }

            // Profile Completeness Meter
            riseItem(6) {
                ProfileCompletenessCard(
                    title = "Worker Profile Completeness",
                    items = completenessItems,
                    actionLabel = "Edit Profile & Improve Score",
                    actionTestTag = "worker_improve_completeness_button",
                    onActionClick = onOpenAccountEdit
                )
            }

            riseItem(6) {
                CodeCard(
                    title = "Your referral code",
                    code = referralCode,
                    subtitle = "Invite fellow tradespeople to Builderco",
                    copyIconRes = R.drawable.ph_copy_regular,
                    shareIconRes = R.drawable.ph_share_network_regular,
                    onCopy = { copyToClipboard(context, "Referral Code", referralCode) },
                    onShare = {
                        IntentActions.openWhatsApp(
                            context,
                            "",
                            "Join Builderco with my worker referral code $referralCode at https://builderco.vercel.app"
                        )
                    },
                    copyTag = "worker_copy_referral_button",
                    shareTag = "worker_share_referral_button"
                )
            }

            // Work Portfolio Photos (Upload + Delete)
            riseItem(6) {
                BcCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column {
                            Text("Work portfolio (${state.workerPortfolio.size})", style = BuilderTheme.type.title, color = BuilderTheme.colors.ink)
                            Text("Real site photos build customer trust", style = BuilderTheme.type.caption, color = BuilderTheme.colors.ink2)
                        }
                        BuilderButton(
                            text = "Upload photo",
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            variant = ButtonVariant.Secondary,
                            iconRes = R.drawable.ph_image_square_regular,
                            modifier = Modifier.testTag("worker_upload_photo_button")
                        )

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
                                                    ImageVector.vectorResource(R.drawable.ph_trash_regular),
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
            riseItem(6) {
                BcCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val aff = state.workerAffiliation
                        if (aff != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Agency Affiliation", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("${aff.agencyName} (${aff.agencyCode})", fontWeight = FontWeight.SemiBold, color = BrandOrange, fontSize = 14.sp)
                                    if (aff.agencyLocation.isNotBlank()) {
                                        Text(aff.agencyLocation, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                if (aff.verified) {
                                    Icon(Icons.Rounded.Verified, contentDescription = "Verified Agency", tint = VerifiedBlue)
                                }
                            }
                            BcGlassButton(
                                onClick = onLeaveAgency,
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("worker_unlink_agency_button")
                            ) { Text("Unlink from Agency", color = DangerRose, fontWeight = FontWeight.SemiBold) }
                        } else {
                            Text("Join a Service Agency", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Enter your agency's AGN-XXXX code to receive crew project assignments.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            BcFormField(
                                value = joinCodeInput,
                                onValueChange = { joinCodeInput = it },
                                label = "Agency Invite Code (e.g. AGN-85F7)",
                                singleLine = true,
                                isError = joinCodeInput.isNotBlank() && joinCodeInput.trim().length < 4,
                                supportingText = if (joinCodeInput.isNotBlank() && joinCodeInput.trim().length < 4) "That code looks too short" else "Ask your agency for their AGN code",
                                modifier = Modifier.fillMaxWidth().testTag("worker_join_agency_input")
                            )
                            BcButton(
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

            riseItem(6) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${s.assignedProjectsHeader} (${activeProjects.size})",
                        fontFamily = DisplayFontFamily,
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
                riseItem(6) {
                    PortalEmptyCard(
                        s.noAgencyProjectsTitle,
                        "When your linked agency assigns a project, you can contact the client and update job status here."
                    )
                }
            } else {
                if (activeProjects.isEmpty()) {
                    riseItem(6) {
                        PortalEmptyCard(
                            s.allJobsCompletedTitle,
                            "Great work! Your completed projects are archived below."
                        )
                    }
                } else {
                    riseItems(activeProjects, key = { it.id }) { proj ->
                        AssignedProjectCard(
                            project = proj,
                            onCallClient = { phone -> IntentActions.dialWorker(context, phone) },
                            onWhatsAppClient = { phone, msg -> IntentActions.openWhatsApp(context, phone, msg) },
                            onUpdateStatus = onUpdateProjectStatus,
                            modifier = Modifier
                        )
                    }
                }
                if (completedProjects.isNotEmpty()) {
                    riseItem(6) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${s.completedJobsHeader} (${completedProjects.size})",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    riseItems(completedProjects, key = { "done-${it.id}" }) { proj ->
                        AssignedProjectCard(
                            project = proj,
                            onCallClient = { phone -> IntentActions.dialWorker(context, phone) },
                            onWhatsAppClient = { phone, msg -> IntentActions.openWhatsApp(context, phone, msg) },
                            onUpdateStatus = onUpdateProjectStatus,
                            modifier = Modifier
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
                    BcFormField(
                        value = awayFrom,
                        onValueChange = { awayFrom = it },
                        label = "From Date (YYYY-MM-DD)",
                        singleLine = true
                    )
                    BcFormField(
                        value = awayUntil,
                        onValueChange = { awayUntil = it },
                        label = "Until Date (YYYY-MM-DD)",
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                BcButton(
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
