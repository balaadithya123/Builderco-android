package com.balaadithya123.app1.ui.screens.agency

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.components.*
import com.balaadithya123.app1.ui.components.design.*
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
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
            BcTopBar(
                title = "Agency dashboard",
                subtitle = agencyName,
                actionIcon = Icons.Rounded.Refresh,
                actionContentDescription = "Refresh agency dashboard",
                actionTestTag = "agency_dash_refresh",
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
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            if (state.agencyDashLoading) {
                item {
                    BcDashboardSkeleton(contentPadding = PaddingValues(0.dp), rows = 3)
                }
                return@LazyColumn
            }

            if (!state.dashboardError.isNullOrBlank()) {
                item {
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

            // Agency Identity Hero Card
            item {
                BcCard {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(agencyName, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 21.sp)
                                Text("$agencyLoc • Team Size: $teamBand", fontSize = 13.sp, color = BrandOrange, fontWeight = FontWeight.SemiBold)
                                if (!session?.email.isNullOrBlank()) {
                                    Text(session!!.email, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (agency?.verified == true) {
                                BcPill("Verified", tone = BcTone.Trust)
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
                    BcStatTile("${roster.size}", "Workers", Icons.Rounded.Groups, Modifier.weight(1f))
                    BcStatTile("${roster.count { it.availableToday }}", "Available", Icons.Rounded.EventAvailable, Modifier.weight(1f))
                    BcStatTile("${projects.size}", "Projects", Icons.Rounded.Assignment, Modifier.weight(1f))
                    BcStatTile("${callbacks.size}", "Callbacks", Icons.Rounded.PhoneCallback, Modifier.weight(1f))
                }
            }

            // Agency Invite Code Card (Copy + Share)
            item {
                BcCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.agencyInviteCodeTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(inviteCode, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = BrandOrange)
                            Text(s.agencyInviteCodeSub, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    BcSolidButton(
                        label = s.assignProjectBtn,
                        icon = Icons.Rounded.AddTask,
                        onClick = onOpenProjects,
                        modifier = Modifier.weight(1f).testTag("agency_quick_projects")
                    )
                    BcSolidButton(
                        label = "${s.navTeam} (${roster.size})",
                        icon = Icons.Rounded.Groups,
                        onClick = onOpenTeam,
                        container = MaterialTheme.colorScheme.surfaceVariant,
                        content = BrandOrange,
                        modifier = Modifier.weight(1f).testTag("agency_quick_team")
                    )
                }
            }

            // Agency Quality / Completeness Score
            item {
                BcSectionHeading(
                    title = "Agency readiness",
                    subtitle = "Keep your agency profile complete and ready for new work."
                )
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
