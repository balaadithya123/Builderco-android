package com.balaadithya123.app1.ui.screens.agency

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.model.Worker
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.components.PortalEmptyCard
import com.balaadithya123.app1.ui.components.PortalTopAppBar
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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PortalTopAppBar(
                portalBadge = "TEAM ROSTER",
                isRefreshing = state.agencyDashLoading,
                onRefresh = onRefresh,
                refreshTestTag = "agency_team_refresh"
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Search name, trade, phone or locality") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("agency_team_search")
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${filtered.size} Worker${if (filtered.size == 1) "" else "s"} in Roster",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = !tableView,
                            onClick = { tableView = false },
                            leadingIcon = { Icon(Icons.Rounded.ViewAgenda, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Cards", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = tableView,
                            onClick = { tableView = true },
                            leadingIcon = { Icon(Icons.Rounded.TableRows, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Table", fontSize = 12.sp) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    PortalEmptyCard(
                        title = if (roster.isEmpty()) "No workers in roster yet" else "No matching workers",
                        subtitle = if (roster.isEmpty()) "Share your invite code ($inviteCode) with workers so they link to your team."
                        else "Try clearing your search filter."
                    )
                }
            } else if (tableView) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Worker", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1.4f))
                                Text("Trade / Area", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1.2f))
                                Text("Status", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(0.7f))
                            }
                            HorizontalDivider()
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
                                if (idx < filtered.lastIndex) HorizontalDivider()
                            }
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { w ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { detailWorker = w },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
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
                                Surface(
                                    color = if (w.availableToday) VerifiedEmerald.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (w.availableToday) "AVAILABLE" else "OFF DUTY",
                                        color = if (w.availableToday) VerifiedEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { IntentActions.dialWorker(context, w.phone) },
                                    modifier = Modifier.weight(1f).height(46.dp)
                                ) { Text("Call", fontSize = 12.sp) }
                                OutlinedButton(
                                    onClick = { IntentActions.openWhatsApp(context, w.phone, "Hi ${w.name}, checking your availability via Builderco Agency") },
                                    modifier = Modifier.weight(1f).height(46.dp)
                                ) { Text("WhatsApp", color = WhatsAppGreen, fontSize = 12.sp) }
                                IconButton(onClick = { onRemoveWorker(w.id, w.phone) }) {
                                    Icon(Icons.Rounded.PersonRemove, contentDescription = "Remove ${w.name}", tint = DangerRose)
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
            title = { Text(selected.name, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold) },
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
                Button(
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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PortalTopAppBar(
                portalBadge = "PROJECT ASSIGNMENTS",
                isRefreshing = state.agencyDashLoading,
                onRefresh = onRefresh,
                refreshTestTag = "agency_projects_refresh"
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = BrandOrange,
                contentColor = OnAccentInk,
                modifier = Modifier.testTag("agency_projects_assign_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Assign Project")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (projects.isEmpty()) {
                item {
                    PortalEmptyCard(
                        "No active crew projects",
                        "Tap Assign Project to dispatch a customer job to one of your agency workers."
                    )
                }
            } else {
                items(projects, key = { it.id }) { proj ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(proj.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                Surface(color = BrandOrangeSoft, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        proj.status.replace("_", " ").uppercase(),
                                        color = BrandOrange,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text("Assigned: ${proj.workerName} • Client: ${proj.clientName}", fontSize = 12.sp)
                            Text("${proj.service} • ${proj.location}${if (proj.deadline.isNotBlank()) " • Due ${proj.deadline}" else ""}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (proj.clientPhone.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = { IntentActions.dialWorker(context, proj.clientPhone) },
                                        modifier = Modifier.weight(1f).height(46.dp)
                                    ) { Text("Call Client", fontSize = 12.sp) }
                                    OutlinedButton(
                                        onClick = { IntentActions.openWhatsApp(context, proj.clientPhone, "Hi ${proj.clientName}, regarding ${proj.title} assigned to ${proj.workerName}") },
                                        modifier = Modifier.weight(1f).height(46.dp)
                                    ) { Text("WhatsApp", color = WhatsAppGreen, fontSize = 12.sp) }
                                }
                                IconButton(onClick = { onDeleteProject(proj.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Assignment", tint = DangerRose)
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
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Project Title") }, singleLine = true)
                    OutlinedTextField(value = client, onValueChange = { client = it }, label = { Text("Client Name") }, singleLine = true)
                    OutlinedTextField(value = clientPhone, onValueChange = { clientPhone = it }, label = { Text("Client Phone") }, singleLine = true)
                    if (roster.isNotEmpty()) {
                        Text("Select Roster Worker", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            roster.forEach { w ->
                                FilterChip(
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
                    OutlinedTextField(value = service, onValueChange = { service = it }, label = { Text("Trade") }, singleLine = true)
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Site Location") }, singleLine = true)
                    OutlinedTextField(value = deadline, onValueChange = { deadline = it }, label = { Text("Deadline (YYYY-MM-DD)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank() && client.isNotBlank() && selectedWorker != null,
                    onClick = {
                        val w = selectedWorker ?: return@Button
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
