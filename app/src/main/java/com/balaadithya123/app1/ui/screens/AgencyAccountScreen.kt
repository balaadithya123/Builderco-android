package com.balaadithya123.app1.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import com.balaadithya123.app1.data.AppLanguage
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.components.PortalEmptyCard
import com.balaadithya123.app1.ui.components.PortalTopAppBar
import com.balaadithya123.app1.ui.components.SupabaseSyncPill
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.i18n.LocalGlobalAssistantActions
import com.balaadithya123.app1.ui.theme.*

@Composable
fun AgencyAccountScreen(
    state: AppUiState,
    onRefresh: () -> Unit,
    onUpdateCallbackStatus: (callbackId: String, status: String) -> Unit,
    onSaveAgencyProfile: (
        name: String,
        contactPerson: String,
        phone: String,
        email: String,
        categories: List<String>,
        serviceLocations: List<String>,
        teamSizeBand: String,
        regNumber: String,
        description: String
    ) -> Unit,
    onSyncNow: () -> Unit = {},
    onToggleTheme: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val session = state.data.authSession
    val agency = state.agencyDashboard.agency
    val callbacks = state.agencyDashboard.callbacks
    val systemDark = isSystemInDarkTheme()
    val effectiveDark = state.data.darkMode ?: systemDark
    val s = LocalAppStrings.current
    val globalActions = LocalGlobalAssistantActions.current
    val activeLang = AppLanguage.fromCode(state.data.appLanguageCode)

    var sectionTab by remember { mutableStateOf(0) } // 0 = Callbacks, 1 = Edit Profile & Account

    var agencyName by remember(agency?.name, session?.name) {
        mutableStateOf(agency?.name ?: session?.name.orEmpty())
    }
    var contactPerson by remember(agency?.contactPersonName) {
        mutableStateOf(agency?.contactPersonName.orEmpty())
    }
    var phone by remember(agency?.phone, session?.phone) {
        mutableStateOf(agency?.phone?.ifBlank { session?.phone.orEmpty() } ?: session?.phone.orEmpty())
    }
    var email by remember(agency?.email, session?.email) {
        mutableStateOf(agency?.email?.ifBlank { session?.email.orEmpty() } ?: session?.email.orEmpty())
    }
    var serviceAreas by remember(agency?.serviceLocations, agency?.location) {
        mutableStateOf(
            agency?.serviceLocations?.takeIf { it.isNotEmpty() }?.joinToString(", ")
                ?: agency?.location
                ?: state.data.selectedLocation
        )
    }
    var selectedCategories by remember(agency?.categories) {
        mutableStateOf(agency?.categories?.ifEmpty { listOf("Electrician", "Plumber") } ?: listOf("Electrician", "Plumber"))
    }
    var teamSizeBand by remember(agency?.teamSizeBand) {
        mutableStateOf(agency?.teamSizeBand?.ifBlank { "2-5" } ?: "2-5")
    }
    var regNumber by remember(agency?.businessRegistrationNumber) {
        mutableStateOf(agency?.businessRegistrationNumber.orEmpty())
    }
    var description by remember(agency?.description) {
        mutableStateOf(agency?.description.orEmpty())
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PortalTopAppBar(
                portalBadge = "LEADS & AGENCY",
                isRefreshing = state.agencyDashLoading,
                onRefresh = onRefresh,
                refreshTestTag = "agency_account_refresh"
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = sectionTab == 0,
                        onClick = { sectionTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("Callbacks (${callbacks.size})") }
                    SegmentedButton(
                        selected = sectionTab == 1,
                        onClick = { sectionTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text("Profile & Settings") }
                }
            }

            if (sectionTab == 0) {
                if (callbacks.isEmpty()) {
                    item {
                        PortalEmptyCard(
                            "No agency callbacks yet",
                            "Customer callback requests directed to workers in your agency appear here."
                        )
                    }
                } else {
                    items(callbacks, key = { it.id }) { cb ->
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
                                    Text("${cb.clientName} → ${cb.workerName}", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                    Surface(color = BrandOrangeSoft, shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            cb.status.uppercase(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandOrange,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(cb.serviceNeeded, fontSize = 13.sp)
                                Text("Preferred: ${cb.preferredTime} • ${cb.clientPhone}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { IntentActions.dialWorker(context, cb.clientPhone) },
                                        modifier = Modifier.weight(1f).height(46.dp)
                                    ) {
                                        Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Call Client", fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            IntentActions.openWhatsApp(context, cb.clientPhone, "Hi ${cb.clientName}, calling from ${agencyName} regarding ${cb.serviceNeeded}")
                                        },
                                        modifier = Modifier.weight(1f).height(46.dp)
                                    ) { Text("WhatsApp", color = WhatsAppGreen, fontSize = 12.sp) }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("new" to "New", "contacted" to "Mark Contacted", "closed" to "Mark Resolved").forEach { (st, lbl) ->
                                        FilterChip(
                                            selected = cb.status == st,
                                            onClick = { onUpdateCallbackStatus(cb.id, st) },
                                            label = { Text(lbl, fontSize = 11.sp) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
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
                                Text(s.editAgencyProfile, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                SupabaseSyncPill(syncStatus = state.syncStatus, onSyncNow = onSyncNow)
                            }
                            OutlinedTextField(value = agencyName, onValueChange = { agencyName = it }, label = { Text("Agency Name") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("agency_edit_name"))
                            OutlinedTextField(value = contactPerson, onValueChange = { contactPerson = it }, label = { Text("Contact Person Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("10-digit Phone") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Contact Email") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(value = serviceAreas, onValueChange = { serviceAreas = it }, label = { Text("Service Areas (comma-separated)") }, modifier = Modifier.fillMaxWidth())

                            Text("Trade Specializations", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Electrician", "Plumber", "Carpenter", "Painting", "Cleaning", "AC Repair", "Mason").forEach { trade ->
                                    val active = selectedCategories.any { it.equals(trade, ignoreCase = true) }
                                    FilterChip(
                                        selected = active,
                                        onClick = {
                                            selectedCategories = if (active) {
                                                selectedCategories.filterNot { it.equals(trade, ignoreCase = true) }
                                            } else {
                                                selectedCategories + trade
                                            }
                                        },
                                        label = { Text(s.categoryLabel(trade)) }
                                    )
                                }
                            }

                            Text("Team Size Band", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("2-5", "6-15", "15+").forEach { band ->
                                    FilterChip(selected = teamSizeBand == band, onClick = { teamSizeBand = band }, label = { Text("$band Pros") })
                                }
                            }

                            OutlinedTextField(value = regNumber, onValueChange = { regNumber = it }, label = { Text("GST / Business Registration No.") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Agency Description") }, minLines = 3, modifier = Modifier.fillMaxWidth())

                            Button(
                                onClick = {
                                    val areasList = serviceAreas.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                    onSaveAgencyProfile(
                                        agencyName,
                                        contactPerson,
                                        phone,
                                        email,
                                        selectedCategories,
                                        areasList,
                                        teamSizeBand,
                                        regNumber,
                                        description
                                    )
                                },
                                enabled = agencyName.isNotBlank() && !state.agencyDashLoading,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("agency_save_profile_button")
                            ) {
                                if (state.agencyDashLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Saving to Supabase...", color = Color.White, fontWeight = FontWeight.Bold)
                                } else {
                                    Text(s.saveAgencyProfile, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { globalActions.onOpenLanguagePicker() }
                                    .padding(vertical = 6.dp)
                                    .testTag("agency_language_picker_row"),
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(s.darkThemeTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(s.darkThemeSubtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = effectiveDark,
                                    onCheckedChange = { onToggleTheme(systemDark) },
                                    modifier = Modifier.testTag("agency_theme_switch")
                                )
                            }
                            HorizontalDivider()
                            OutlinedButton(
                                onClick = onSignOut,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("agency_sign_out_button")
                            ) {
                                Icon(Icons.Rounded.Logout, contentDescription = null, tint = DangerRose, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.signOutButton, color = DangerRose, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
