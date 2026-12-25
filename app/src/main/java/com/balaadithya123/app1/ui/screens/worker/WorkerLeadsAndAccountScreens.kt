package com.balaadithya123.app1.ui.screens.worker

import com.balaadithya123.app1.ui.design.riseItems
import com.balaadithya123.app1.ui.design.riseItem
import com.balaadithya123.app1.ui.design.BcGlassButton
import com.balaadithya123.app1.ui.design.BcChip
import com.balaadithya123.app1.ui.design.BcButton
import com.balaadithya123.app1.R
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.graphics.vector.ImageVector
import com.balaadithya123.app1.ui.design.LocalBarClearance
import com.balaadithya123.app1.ui.design.ThemeSetting
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.model.AppLanguage
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.components.*
import com.balaadithya123.app1.ui.components.design.*
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.i18n.LocalGlobalAssistantActions
import com.balaadithya123.app1.ui.navigation.AppRoute
import com.balaadithya123.app1.ui.theme.*

@Composable
fun WorkerLeadsScreen(
    state: AppUiState,
    onRefresh: () -> Unit,
    onUpdateCallbackStatus: (String, String) -> Unit,
    onDeleteCallback: (String) -> Unit,
    onUpdateProjectStatus: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("all") }

    val filteredCallbacks = remember(state.workerCallbacks, search, statusFilter) {
        val q = search.trim().lowercase()
        state.workerCallbacks.filter { cb ->
            val stOk = statusFilter == "all" || cb.status.equals(statusFilter, ignoreCase = true)
            val qOk = q.isBlank() ||
                cb.clientName.lowercase().contains(q) ||
                cb.clientPhone.lowercase().contains(q) ||
                cb.serviceNeeded.lowercase().contains(q)
            stOk && qOk
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = {
            BcTopBar(
                title = "Leads & jobs",
                actionIcon = Icons.Rounded.Refresh,
                actionContentDescription = "Refresh leads",
                actionTestTag = "worker_leads_refresh",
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
                        label = "Search client, phone or service",
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("worker_leads_search")
                )
            }

            riseItem(1) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("all" to "All (${state.workerCallbacks.size})", "new" to "New", "contacted" to "Contacted", "closed" to "Closed").forEach { (key, label) ->
                        BcChip(
                            selected = statusFilter == key,
                            onClick = { statusFilter = key },
                            label = { Text(label) }
                        )
                    }
                }
            }

            if (filteredCallbacks.isEmpty()) {
                riseItem(2) {
                    PortalEmptyCard(
                        "No callback leads found",
                        if (state.workerCallbacks.isEmpty()) "Client callback requests from your public Builderco profile appear here."
                        else "Try clearing your search or changing the status filter."
                    )
                }
            } else {
                riseItems(filteredCallbacks, key = { it.id }) { cb ->
                    BcCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(cb.clientName, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                 BcPill(text = cb.status.replaceFirstChar { it.uppercase() }, tone = if (cb.status == "closed") BcTone.Neutral else BcTone.Accent)
                            }
                            Text(cb.serviceNeeded, fontSize = 13.sp)
                            Text("Preferred: ${cb.preferredTime} • ${cb.clientPhone}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (cb.notes.isNotBlank()) {
                                Text("Notes: ${cb.notes}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("new", "contacted", "closed").forEach { st ->
                                    BcChip(
                                        selected = cb.status == st,
                                        onClick = { onUpdateCallbackStatus(cb.id, st) },
                                        label = { Text(st.replaceFirstChar { it.uppercase() }, fontSize = 11.sp) }
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BcGlassButton(
                                    onClick = { IntentActions.dialWorker(context, cb.clientPhone) },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(ImageVector.vectorResource(R.drawable.ph_phone_fill), contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Call", fontSize = 12.sp)
                                }
                                BcGlassButton(
                                    onClick = {
                                        IntentActions.openWhatsApp(context, cb.clientPhone, "Hi ${cb.clientName}, regarding your request on Builderco: ${cb.serviceNeeded}")
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(ImageVector.vectorResource(R.drawable.ph_whatsapp_logo_fill), contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("WhatsApp", color = WhatsAppGreen, fontSize = 12.sp)
                                }
                                IconButton(onClick = { onDeleteCallback(cb.id) }) {
                                    Icon(ImageVector.vectorResource(R.drawable.ph_trash_regular), contentDescription = "Delete Callback", tint = DangerRose)
                                }
                            }
                        }
                    }
                }
            }

            if (state.workerProjects.isNotEmpty()) {
                val activeProjects = state.workerProjects.filterNot {
                    it.status.equals("completed", ignoreCase = true) || it.status.equals("done", ignoreCase = true)
                }
                val completedProjects = state.workerProjects.filter {
                    it.status.equals("completed", ignoreCase = true) || it.status.equals("done", ignoreCase = true)
                }
                riseItem(3) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Agency Assigned Projects (${activeProjects.size} Active)",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                riseItems(activeProjects, key = { "lead-proj-${it.id}" }) { proj ->
                    AssignedProjectCard(
                        project = proj,
                        onCallClient = { phone -> IntentActions.dialWorker(context, phone) },
                        onWhatsAppClient = { phone, msg -> IntentActions.openWhatsApp(context, phone, msg) },
                        onUpdateStatus = onUpdateProjectStatus,
                        modifier = Modifier
                    )
                }
                if (completedProjects.isNotEmpty()) {
                    riseItem(4) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Completed Projects (${completedProjects.size})",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    riseItems(completedProjects, key = { "lead-done-${it.id}" }) { proj ->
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

@Composable
fun WorkerAccountScreen(
    state: AppUiState,
    onSaveProfile: (name: String, phone: String, category: String, locality: String, experience: String, services: String, about: String) -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    onOpenRates: () -> Unit,
    onVerifyPhone: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val session = state.data.authSession
    val stats = state.workerStats
    val effectiveDark = state.data.darkMode ?: true
    val s = LocalAppStrings.current
    val globalActions = LocalGlobalAssistantActions.current
    val activeLang = AppLanguage.fromCode(state.data.appLanguageCode)

    var name by remember(stats?.workerName, session?.name) {
        mutableStateOf(stats?.workerName?.ifBlank { session?.name.orEmpty() } ?: session?.name.orEmpty())
    }
    var phone by remember(stats?.phone, session?.phone) {
        mutableStateOf(stats?.phone?.ifBlank { session?.phone.orEmpty() } ?: session?.phone.orEmpty())
    }
    var category by remember(stats?.category, session?.category) {
        mutableStateOf(stats?.category?.ifBlank { session?.category.orEmpty() }?.ifBlank { "Electrician" } ?: "Electrician")
    }
    var locality by remember(stats?.locality, session?.location) {
        mutableStateOf(stats?.locality?.ifBlank { session?.location.orEmpty() }?.ifBlank { state.data.selectedLocation } ?: state.data.selectedLocation)
    }
    var experience by remember(stats?.experienceYears, session?.experience) {
        mutableStateOf(
            (stats?.experienceYears?.takeIf { it > 0 }?.toString()
                ?: session?.experience?.ifBlank { "3" }
                ?: "3")
        )
    }
    var services by remember(stats?.services, session?.services) {
        mutableStateOf(stats?.services?.ifBlank { session?.services.orEmpty() } ?: session?.services.orEmpty())
    }
    var about by remember(stats?.about, session?.about) {
        mutableStateOf(stats?.about?.ifBlank { session?.about.orEmpty() } ?: session?.about.orEmpty())
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = {
            BcTopBar(
                title = "Worker profile",
                subtitle = s.editWorkerProfile
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp + LocalBarClearance.current),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            riseItem(0) {
                BcCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { globalActions.onOpenLanguagePicker() }
                                .padding(vertical = 6.dp)
                                .testTag("worker_language_picker_row"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.appLanguageLabel, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    "${activeLang.nativeLabel} (${activeLang.englishLabel})",
                                    fontSize = 12.sp,
                                    color = BrandOrange,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.Translate, contentDescription = s.appLanguageLabel, tint = BrandOrange, modifier = Modifier.size(18.dp))
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        HorizontalDivider()
                        ThemeSetting()
                        HorizontalDivider()
                        BcGlassButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("worker_sign_out_button")
                        ) {
                            Icon(Icons.Rounded.Logout, contentDescription = null, tint = DangerRose, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.signOutButton, color = DangerRose, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            riseItem(0) {
                BcCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(s.editWorkerProfile, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Updates sync in real time with your Supabase database and Builderco directory.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        VerifyPhoneRow(
                            phone = state.data.userProfile?.phone ?: phone,
                            verified = state.data.userProfile?.phoneVerified ?: false,
                            onVerify = onVerifyPhone
                        )

                        BcFormField(value = name, onValueChange = { name = it }, label = "Full Name", singleLine = true, modifier = Modifier.fillMaxWidth().testTag("worker_edit_name"))
                        BcFormField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = "10-digit WhatsApp Phone",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("worker_edit_phone")
                        )

                        Text("Trade Category", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Electrician", "Plumber", "Carpenter", "Painting", "Cleaning", "AC Repair", "Mason", "Appliance Repair").forEach { trade ->
                                BcChip(selected = category.equals(trade, ignoreCase = true), onClick = { category = trade }, label = { Text(s.categoryLabel(trade)) })
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BcFormField(value = locality, onValueChange = { locality = it }, label = "Service Locality", singleLine = true, modifier = Modifier.weight(1.4f))
                            BcFormField(
                                value = experience,
                                onValueChange = { experience = it },
                                label = "Exp (Yrs)",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.8f)
                            )
                        }

                        BcFormField(
                            value = services,
                            onValueChange = { services = it },
                            label = "Services (comma-separated)",
                            placeholder = "MCB Rewiring, Fan Install, Fault Check",
                            modifier = Modifier.fillMaxWidth()
                        )
                        BcFormField(
                            value = about,
                            onValueChange = { about = it },
                            label = "About / Experience Bio",
                            singleLine = false,
                            minHeight = 100.dp,
                            modifier = Modifier.fillMaxWidth()
                        )

                        BcButton(
                            onClick = { onSaveProfile(name, phone, category, locality, experience, services, about) },
                            enabled = name.isNotBlank() && !state.workerDashLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("worker_save_profile_button")
                        ) {
                            if (state.workerDashLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = OnAccentInk,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Saving to Supabase...", color = OnAccentInk, fontWeight = FontWeight.Bold)
                            } else {
                                Text(s.saveProfileChanges, color = OnAccentInk, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            riseItem(1) {
                Text("Worker Tools & Settings", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BrandOrange)
            }

            riseItem(2) {
                WorkerToolRow(
                    title = "Set Your Rates",
                    subtitle = "Publish transparent per-service ranges on your public profile",
                    icon = Icons.Rounded.CurrencyRupee,
                    testTag = "worker_tool_set_rates",
                    onClick = onOpenRates
                )
            }
            riseItem(3) {
                WorkerToolRow(
                    title = "Portfolio Photo Screener",
                    subtitle = "Check 6-point quality & moderation rules",
                    icon = Icons.Rounded.PhotoLibrary,
                    testTag = "worker_tool_screener",
                    onClick = { onNavigate(AppRoute.PortfolioScreener) }
                )
            }
            riseItem(4) {
                WorkerToolRow(
                    title = "Local Fair Rate Guide",
                    subtitle = "Benchmark local 25th–75th percentile rates",
                    icon = Icons.Rounded.CurrencyRupee,
                    testTag = "worker_tool_rate_guide",
                    onClick = { onNavigate(AppRoute.RateGuide) }
                )
            }
            riseItem(5) {
                WorkerToolRow(
                    title = "Material Suppliers Directory",
                    subtitle = "Wholesale cement, sand & electrical supply quotes",
                    icon = Icons.Rounded.LocalShipping,
                    testTag = "worker_tool_materials",
                    onClick = { onNavigate(AppRoute.Materials()) }
                )
            }

        }
    }
}

@Composable
private fun WorkerToolRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(modifier = Modifier.size(44.dp), shape = RoundedCornerShape(12.dp), color = BrandOrangeSoft) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = BrandOrange)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
