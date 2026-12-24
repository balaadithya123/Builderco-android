package com.balaadithya123.app1.ui.screens.agency

import com.balaadithya123.app1.ui.design.riseItem
import androidx.compose.ui.graphics.Color
import com.balaadithya123.app1.ui.design.ActionTile
import com.balaadithya123.app1.ui.design.AvatarInitials
import com.balaadithya123.app1.ui.design.CodeCard
import com.balaadithya123.app1.ui.design.GlassSurface
import com.balaadithya123.app1.ui.design.PortalStat
import com.balaadithya123.app1.ui.design.StatGrid
import com.balaadithya123.app1.ui.design.Token
import com.balaadithya123.app1.R
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import com.balaadithya123.app1.ui.design.LocalBarClearance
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
    onOpenProfile: () -> Unit,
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
        containerColor = Color.Transparent,
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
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
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp + LocalBarClearance.current),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            if (state.agencyDashLoading) {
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

            riseItem(2) {
                GlassSurface(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            AvatarInitials(agencyName)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(agencyName, style = BuilderTheme.type.wordmark, color = BuilderTheme.colors.ink, maxLines = 2)
                                Text("$agencyLoc • Team size $teamBand", style = BuilderTheme.type.label, color = BuilderTheme.colors.accentText)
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
                            if (agency?.verified == true) {
                                Token("Verified", tint = BuilderTheme.colors.ok)
                            }
                        }
                        if (!agency?.description.isNullOrBlank()) {
                            Text(agency!!.description, style = BuilderTheme.type.label, color = BuilderTheme.colors.ink2)
                        }
                    }
                }
            }

            riseItem(3) {
                StatGrid(
                    stats = listOf(
                        PortalStat("${roster.size}", "Workers", R.drawable.ph_users_three_regular),
                        PortalStat("${roster.count { it.availableToday }}", "Available today", R.drawable.ph_user_regular),
                        PortalStat("${projects.size}", "Projects", R.drawable.ph_clipboard_text_regular),
                        PortalStat("${callbacks.size}", "Callbacks", R.drawable.ph_tray_regular)
                    ),
                    wide = LocalConfiguration.current.screenWidthDp >= 600
                )
            }

            riseItem(4) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionTile(s.assignProjectBtn, R.drawable.ph_clipboard_text_regular, onOpenProjects, Modifier.weight(1f), projects.size, "agency_quick_projects")
                    ActionTile(s.navTeam, R.drawable.ph_users_three_regular, onOpenTeam, Modifier.weight(1f), roster.size, "agency_quick_team")
                }
            }

            riseItem(5) {
                CodeCard(
                    title = s.agencyInviteCodeTitle,
                    code = inviteCode,
                    subtitle = s.agencyInviteCodeSub,
                    copyIconRes = R.drawable.ph_copy_regular,
                    shareIconRes = R.drawable.ph_share_network_regular,
                    onCopy = { copyToClipboard(context, "Agency Invite Code", inviteCode) },
                    onShare = {
                        IntentActions.openWhatsApp(context, "", "Join $agencyName on Builderco with invite code: $inviteCode")
                    },
                    copyTag = "agency_copy_code_button",
                    shareTag = "agency_share_code_button"
                )
            }

            // Agency Quality / Completeness Score
            riseItem(6) {
                BcSectionHeading(
                    title = "Agency readiness",
                    subtitle = "Keep your agency profile complete and ready for new work."
                )
                Spacer(Modifier.height(10.dp))
                ProfileCompletenessCard(
                    title = "Agency Quality & Completeness",
                    items = completenessItems,
                    actionLabel = s.editAgencyProfile,
                    actionTestTag = "agency_edit_profile_shortcut",
                    onActionClick = onOpenProfile
                )
            }
        }
        }
    }
}
