package com.balaadithya123.app1.ui.screens.agency

import com.balaadithya123.app1.ui.design.riseItems
import com.balaadithya123.app1.ui.design.riseItem
import com.balaadithya123.app1.ui.design.BcPillFab
import com.balaadithya123.app1.ui.design.BcChip
import com.balaadithya123.app1.ui.design.BcButton
import com.balaadithya123.app1.R
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
import com.balaadithya123.app1.ui.design.LocalBarClearance
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.balaadithya123.app1.data.model.Worker
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.components.PortalEmptyCard
import com.balaadithya123.app1.ui.components.design.*
import com.balaadithya123.app1.ui.theme.*
import java.time.LocalDate

@Composable
fun AgencyTeamScreen(
    state: AppUiState,
    onRefresh: () -> Unit,
    onRemoveWorker: (workerId: String, phone: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val roster = state.agencyDashboard.workers
    val inviteCode = state.agencyDashboard.agency?.agencyCode ?: "AGN-0000"
    var search by remember { mutableStateOf("") }
    var tableView by remember { mutableStateOf(false) }
    var detailWorker by remember { mutableStateOf<Worker?>(null) }

    val filtered = remember(roster, search) {
        val q = search.trim().lowercase()
        if (q.isBlank()) roster
        else roster.filter { w ->
            w.name.lowercase().contains(q) ||
                w.category.lowercase().contains(q) ||
                w.phone.lowercase().contains(q) ||
                w.locality.lowercase().contains(q)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = {
            BcTopBar(
                title = "Team roster",
                subtitle = "${roster.size} workers connected",
                actionIcon = Icons.Rounded.Refresh,
                actionContentDescription = "Refresh team roster",
                actionTestTag = "agency_team_refresh",
                onAction = onRefresh
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp + LocalBarClearance.current),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            riseItem(0) {
                    BcFormField(
                        value = search,
                        onValueChange = { search = it },
                        label = "Search name, trade, phone or locality",
                        modifier = Modifier.fillMaxWidth().testTag("agency_team_search"),
                        singleLine = true,
                        testTag = "agency_team_search"
                    )
            }

            riseItem(1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${filtered.size} Worker${if (filtered.size == 1) "" else "s"} in Roster",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BcChip(
                            selected = !tableView,
                            onClick = { tableView = false },
                            leadingIcon = { Icon(Icons.Rounded.ViewAgenda, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Cards", fontSize = 12.sp) }
                        )
                        BcChip(
                            selected = tableView,
                            onClick = { tableView = true },
                            leadingIcon = { Icon(Icons.Rounded.TableRows, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Table", fontSize = 12.sp) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                riseItem(2) {
                    PortalEmptyCard(
                        title = if (roster.isEmpty()) "No workers in roster yet" else "No matching workers",
                        subtitle = if (roster.isEmpty()) "Share your invite code ($inviteCode) with workers so they link to your team."
                        else "Try clearing your search filter."
                    )
                }
            } else if (tableView) {
                riseItem(3) {
                    BcCard {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Worker", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1.4f))
                                Text("Trade / Area", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1.2f))
                                Text("Status", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(0.7f))
                            }
                            BcDivider(modifier = Modifier.padding(start = 0.dp))
                            filtered.forEachIndexed { idx, w ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { detailWorker = w }
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1.4f)) {
                                        Text(w.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
                                        Text(w.phone, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Column(modifier = Modifier.weight(1.2f)) {
                                        Text(w.category, fontSize = 12.sp, maxLines = 1)
                                        Text(w.locality, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    }
                                    Text(
                                        text = if (w.availableToday) "Avail" else "Off",
                                        color = if (w.availableToday) VerifiedEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.weight(0.7f)
                                    )
                                }
                                 if (idx < filtered.lastIndex) BcDivider(modifier = Modifier.padding(start = 0.dp))
                            }
                        }
                    }
                }
            } else {
                riseItems(filtered, key = { it.id }) { w ->
                    BcCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { detailWorker = w },
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(w.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("${w.category} • ${w.locality} • ${w.experienceYears}y exp", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                BcPill(
                                    text = if (w.availableToday) "Available" else "Off duty",
                                    tone = if (w.availableToday) BcTone.Trust else BcTone.Neutral
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BcSolidButton(
                                    label = "Call",
                                    icon = ImageVector.vectorResource(R.drawable.ph_phone_fill),
                                    onClick = { IntentActions.dialWorker(context, w.phone) },
                                    modifier = Modifier.weight(1f)
                                )
                                BcSolidButton(
                                    label = "WhatsApp",
                                    icon = ImageVector.vectorResource(R.drawable.ph_whatsapp_logo_fill),
                                    onClick = { IntentActions.openWhatsApp(context, w.phone, "Hi ${w.name}, checking your availability via Builderco Agency") },
                                    container = WhatsAppGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onRemoveWorker(w.id, w.phone) }) {
                                    Icon(ImageVector.vectorResource(R.drawable.ph_trash_regular), contentDescription = "Remove ${w.name}", tint = DangerRose)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val selected = detailWorker
    if (selected != null) {
        AlertDialog(
            onDismissRequest = { detailWorker = null },
            title = { Text(selected.name, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Trade: ${selected.category}", fontSize = 13.sp)
                    Text("Mobile Phone: ${selected.phone}", fontSize = 13.sp)
                    Text("Service Locality: ${selected.locality}", fontSize = 13.sp)
                    Text("Work Experience: ${selected.experienceYears} years", fontSize = 13.sp)
                    Text("Today's Availability: ${if (selected.availableToday) "Available" else "Not Available"}", fontSize = 13.sp)
                    Text("Urgent Work Ready: ${if (selected.urgentToday) "Yes" else "No"}", fontSize = 13.sp)
                }
            },
            confirmButton = {
                BcButton(
                    onClick = {
                        IntentActions.dialWorker(context, selected.phone)
                        detailWorker = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
                ) { Text("Call Worker", color = OnAccentInk) }
            },
            dismissButton = {
                TextButton(onClick = { detailWorker = null }) { Text("Close") }
            }
        )
    }
}

@Composable
fun AgencyProjectsScreen(
    state: AppUiState,
    onRefresh: () -> Unit,
    onCreateProject: (title: String, clientName: String, clientPhone: String, workerId: String, workerName: String, service: String, location: String, deadline: String) -> Unit,
    onDeleteProject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val payload = state.agencyDashboard
    val roster = payload.workers
    val projects = payload.projects
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = {
            BcTopBar(
                title = "Project assignments",
                subtitle = "${projects.size} active projects",
                actionIcon = Icons.Rounded.Refresh,
                actionContentDescription = "Refresh project assignments",
                actionTestTag = "agency_projects_refresh",
                onAction = onRefresh
            )
        },
        floatingActionButton = {
            BcPillFab(
                onClick = { showCreateDialog = true },
                containerColor = BrandOrange,
                contentColor = OnAccentInk,
                modifier = Modifier.padding(bottom = LocalBarClearance.current).testTag("agency_projects_assign_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Assign Project")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp + LocalBarClearance.current),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (projects.isEmpty()) {
                riseItem(0) {
                    PortalEmptyCard(
                        "No active crew projects",
                        "Tap Assign Project to dispatch a customer job to one of your agency workers."
                    )
                }
            } else {
                riseItems(projects, key = { it.id }) { proj ->
                    BcCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(proj.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                BcPill(
                                    text = proj.status.replace("_", " "),
                                    tone = BcTone.Accent
                                )
                            }
                            Text("Assigned: ${proj.workerName} • Client: ${proj.clientName}", fontSize = 12.sp)
                            Text("${proj.service} • ${proj.location}${if (proj.deadline.isNotBlank()) " • Due ${proj.deadline}" else ""}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (proj.clientPhone.isNotBlank()) {
                                    BcSolidButton(
                                        label = "Call Client",
                                        icon = ImageVector.vectorResource(R.drawable.ph_phone_fill),
                                        onClick = { IntentActions.dialWorker(context, proj.clientPhone) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    BcSolidButton(
                                        label = "WhatsApp",
                                        icon = ImageVector.vectorResource(R.drawable.ph_whatsapp_logo_fill),
                                        onClick = { IntentActions.openWhatsApp(context, proj.clientPhone, "Hi ${proj.clientName}, regarding ${proj.title} assigned to ${proj.workerName}") },
                                        container = WhatsAppGreen,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                IconButton(onClick = { onDeleteProject(proj.id) }) {
                                    Icon(ImageVector.vectorResource(R.drawable.ph_trash_regular), contentDescription = "Delete Assignment", tint = DangerRose)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var client by remember { mutableStateOf("") }
        var clientPhone by remember { mutableStateOf("") }
        var selectedWorker by remember(roster) { mutableStateOf(roster.firstOrNull()) }
        var service by remember { mutableStateOf(selectedWorker?.category ?: "Electrician") }
        var location by remember { mutableStateOf(payload.agency?.location ?: state.data.selectedLocation) }
        var deadline by remember { mutableStateOf(LocalDate.now().plusDays(7).toString()) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Assign Crew Project", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BcFormField(value = title, onValueChange = { title = it }, label = "Project title")
                    BcFormField(value = client, onValueChange = { client = it }, label = "Client name")
                    BcFormField(value = clientPhone, onValueChange = { clientPhone = it }, label = "Client phone")
                    if (roster.isNotEmpty()) {
                        Text("Select Roster Worker", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            roster.forEach { w ->
                                BcChip(
                                    selected = selectedWorker?.id == w.id,
                                    onClick = {
                                        selectedWorker = w
                                        service = w.category
                                    },
                                    label = { Text(w.name) }
                                )
                            }
                        }
                    } else {
                        Text("Add workers to your roster first via your invite code.", fontSize = 12.sp, color = DangerRose)
                    }
                    BcFormField(value = service, onValueChange = { service = it }, label = "Trade")
                    BcFormField(value = location, onValueChange = { location = it }, label = "Site location")
                    BcFormField(value = deadline, onValueChange = { deadline = it }, label = "Deadline (YYYY-MM-DD)")
                }
            },
            confirmButton = {
                BcButton(
                    enabled = title.isNotBlank() && client.isNotBlank() && selectedWorker != null,
                    onClick = {
                        val w = selectedWorker ?: return@BcButton
                        onCreateProject(title, client, clientPhone, w.id, w.name, service, location, deadline)
                        showCreateDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
                ) { Text("Assign", color = OnAccentInk) }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } }
        )
    }
}
