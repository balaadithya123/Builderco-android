package com.balaadithya123.app1.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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

@Composable
fun AgencyDashboardScreen(
    state: AppUiState,
    onRefresh: () -> Unit,
    onOpenTeam: () -> Unit,
    onOpenProjects: () -> Unit,
    onOpenLeads: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val globalActions = LocalGlobalAssistantActions.current
    val session = state.data.authSession
    val payload = state.agencyDashboard
    val agency = payload.agency
    val roster = payload.workers
    val callbacks = payload.callbacks
    val projects = payload.projects

    val agencyName = agency?.name ?: session?.name.orEmpty().ifBlank { "My Agency" }
    val agencyLoc = agency?.location ?: state.data.selectedLocation
    val teamBand = agency?.teamSizeBand ?: "2-5"
    val inviteCode = agency?.agencyCode ?: "AGN-0000"

    val completenessItems = remember(agency, session) {
        listOf(
            CompletenessCheckItem("Agency Name", !agency?.name.isNullOrBlank()),
            CompletenessCheckItem("Contact Person", !agency?.contactPersonName.isNullOrBlank()),
            CompletenessCheckItem("Phone", (agency?.phone?.length ?: 0) >= 10),
            CompletenessCheckItem("Email", !agency?.email.isNullOrBlank()),
            CompletenessCheckItem("Service Areas", !agency?.serviceLocations.isNullOrEmpty()),
            CompletenessCheckItem("Trades", !agency?.categories.isNullOrEmpty()),
            CompletenessCheckItem("Description", (agency?.description?.length ?: 0) >= 12),
            CompletenessCheckItem("Team Size Band", !agency?.teamSizeBand.isNullOrBlank()),
            CompletenessCheckItem("GST / Reg No.", !agency?.businessRegistrationNumber.isNullOrBlank())
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PortalTopAppBar(
                portalBadge = "AGENCY PORTAL",
                isRefreshing = state.agencyDashLoading,
                onRefresh = onRefresh,
                refreshTestTag = "agency_dash_refresh"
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
            if (state.agencyDashLoading) {
                item {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = BrandOrange)
                }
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

            item {
                VoiceCallLauncherBanner(
                    onStartVoiceCall = globalActions.onOpenVoiceAssistant,
                    onOpenLanguagePicker = globalActions.onOpenLanguagePicker
                )
            }

            // Agency Identity Hero Card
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
                                Text(agencyName, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 21.sp)
                                Text("$agencyLoc • Team Size: $teamBand", fontSize = 13.sp, color = BrandOrange, fontWeight = FontWeight.SemiBold)
                                if (!session?.email.isNullOrBlank()) {
                                    Text(session!!.email, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (agency?.verified == true) {
                                Surface(color = VerifiedBlue.copy(alpha = 0.14f), shape = RoundedCornerShape(10.dp)) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Verified, contentDescription = "Verified Agency", tint = VerifiedBlue, modifier = Modifier.size(14.dp))
                                        Text("Verified", color = VerifiedBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        if (!agency?.description.isNullOrBlank()) {
                            Text(
                                text = agency!!.description,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // KPI Metrics Row
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PortalStatTile("Workers", "${roster.size}", Modifier.weight(1f))
                    PortalStatTile("Available", "${roster.count { it.availableToday }}", Modifier.weight(1f), VerifiedEmerald)
                    PortalStatTile("Projects", "${projects.size}", Modifier.weight(1f), BrandCoral)
                    PortalStatTile("Callbacks", "${callbacks.size}", Modifier.weight(1f), VerifiedBlue)
                }
            }

            // Agency Invite Code Card (Copy + Share)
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
                            Text(s.agencyInviteCodeTitle, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF7D280C))
                            Text(inviteCode, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = BrandOrange)
                            Text(s.agencyInviteCodeSub, fontSize = 11.sp, color = Color(0xFF7D280C))
                        }
                        Row {
                            IconButton(
                                onClick = { copyToClipboard(context, "Agency Invite Code", inviteCode) },
                                modifier = Modifier.testTag("agency_copy_code_button")
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Agency Code", tint = BrandOrange)
                            }
                            IconButton(
                                onClick = {
                                    IntentActions.openWhatsApp(context, "", "Join $agencyName on Builderco with invite code: $inviteCode")
                                },
                                modifier = Modifier.testTag("agency_share_code_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share Agency Code", tint = WhatsAppGreen)
                            }
                        }
                    }
                }
            }

            // Quick Actions
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onOpenProjects,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("agency_quick_projects")
                    ) {
                        Icon(Icons.Rounded.AddTask, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.assignProjectBtn, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = onOpenTeam,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("agency_quick_team")
                    ) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${s.navTeam} (${roster.size})", color = BrandOrange, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            // Agency Quality / Completeness Score
            item {
                ProfileCompletenessCard(
                    title = "Agency Quality & Completeness",
                    items = completenessItems,
                    actionLabel = s.editAgencyProfile,
                    actionTestTag = "agency_edit_profile_shortcut",
                    onActionClick = onOpenLeads
                )
            }
        }
        }
    }
}
