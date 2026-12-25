package com.balaadithya123.app1.ui.screens.agency

import com.balaadithya123.app1.ui.design.GlassSurface
import com.balaadithya123.app1.ui.design.AvatarInitials
import com.balaadithya123.app1.ui.design.riseItems
import com.balaadithya123.app1.ui.design.riseItem
import com.balaadithya123.app1.ui.design.BcChip
import com.balaadithya123.app1.R
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
import com.balaadithya123.app1.ui.design.LocalBarClearance
import com.balaadithya123.app1.ui.design.ThemeSetting
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import com.balaadithya123.app1.data.model.AppLanguage
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.components.PortalEmptyCard
import com.balaadithya123.app1.ui.components.VerifyPhoneRow
import com.balaadithya123.app1.ui.components.design.*
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.i18n.LocalGlobalAssistantActions
import com.balaadithya123.app1.ui.theme.*

enum class AgencyAccountSection { Leads, Profile }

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
    onToggleTheme: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onVerifyPhone: () -> Unit = {},
    modifier: Modifier = Modifier,
    section: AgencyAccountSection = AgencyAccountSection.Leads
) {
    val context = LocalContext.current
    val session = state.data.authSession
    val agency = state.agencyDashboard.agency
    val callbacks = state.agencyDashboard.callbacks
    val effectiveDark = state.data.darkMode ?: true
    val s = LocalAppStrings.current
    val globalActions = LocalGlobalAssistantActions.current
    val activeLang = AppLanguage.fromCode(state.data.appLanguageCode)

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
        containerColor = Color.Transparent,
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = {
            BcTopBar(
                title = if (section == AgencyAccountSection.Leads) "Leads" else "Profile",
                subtitle = if (section == AgencyAccountSection.Leads) "${callbacks.size} callback${if (callbacks.size == 1) "" else "s"}" else "Account and settings",
                actionIcon = Icons.Rounded.Refresh,
                actionContentDescription = "Refresh agency account",
                actionTestTag = "agency_account_refresh",
                onAction = onRefresh
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp + LocalBarClearance.current),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            if (section == AgencyAccountSection.Leads) {
                if (callbacks.isEmpty()) {
                    riseItem(1) {
                        PortalEmptyCard(
                            "No agency callbacks yet",
                            "Customer callback requests directed to workers in your agency appear here."
                        )
                    }
                } else {
                    riseItems(callbacks, key = { it.id }) { cb ->
                        BcCard {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${cb.clientName} → ${cb.workerName}", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                    BcPill(cb.status.replaceFirstChar { it.uppercase() }, tone = BcTone.Accent)
                                }
                                Text(cb.serviceNeeded, fontSize = 13.sp)
                                Text("Preferred: ${cb.preferredTime} • ${cb.clientPhone}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                     BcSolidButton(
                                         label = "Call Client",
                                         icon = ImageVector.vectorResource(R.drawable.ph_phone_fill),
                                         onClick = { IntentActions.dialWorker(context, cb.clientPhone) },
                                         modifier = Modifier.weight(1f)
                                     )
                                     BcSolidButton(
                                         label = "WhatsApp",
                                         icon = ImageVector.vectorResource(R.drawable.ph_whatsapp_logo_fill),
                                         onClick = {
                                             IntentActions.openWhatsApp(context, cb.clientPhone, "Hi ${cb.clientName}, calling from ${agencyName} regarding ${cb.serviceNeeded}")
                                         },
                                         container = WhatsAppGreen,
                                         modifier = Modifier.weight(1f)
                                     )
                                }
                                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("new" to "New", "contacted" to "Mark Contacted", "closed" to "Mark Resolved").forEach { (st, lbl) ->
                                        BcChip(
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
                riseItem(0) {
                    GlassSurface(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            AvatarInitials(agencyName.ifBlank { "Agency" })
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(agencyName.ifBlank { "Your agency" }, style = BuilderTheme.type.wordmark, color = BuilderTheme.colors.ink, maxLines = 2)
                                Text(email.ifBlank { phone }, style = BuilderTheme.type.label, color = BuilderTheme.colors.ink2, maxLines = 1)
                            }
                        }
                    }
                }

                riseItem(1) {
                    BcCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            BcListRow(
                                icon = Icons.Rounded.Translate,
                                title = s.appLanguageLabel,
                                subtitle = "${activeLang.nativeLabel} (${activeLang.englishLabel})",
                                testTag = "agency_language_picker_row",
                                onClick = globalActions.onOpenLanguagePicker
                            )
                            HorizontalDivider()
                            ThemeSetting()
                            HorizontalDivider()
                            BcSolidButton(
                                label = s.signOutButton,
                                icon = Icons.Rounded.Logout,
                                onClick = onSignOut,
                                container = DangerRose.copy(alpha = 0.12f),
                                content = DangerRose,
                                modifier = Modifier.fillMaxWidth().testTag("agency_sign_out_button")
                            )
                        }
                    }
                }

                riseItem(2) {
                    BcCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            BcSectionHeading(title = s.editAgencyProfile)
                            BcFormField(value = agencyName, onValueChange = { agencyName = it }, label = "Agency name", testTag = "agency_edit_name")
                            BcFormField(value = contactPerson, onValueChange = { contactPerson = it }, label = "Contact person name")
                            BcFormField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = "10-digit phone",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true
                            )
                            BcFormField(
                                value = email,
                                onValueChange = { email = it },
                                label = "Contact email",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true
                            )
                            BcFormField(value = serviceAreas, onValueChange = { serviceAreas = it }, label = "Service areas (comma-separated)")

                            Text("Trade Specializations", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Electrician", "Plumber", "Carpenter", "Painting", "Cleaning", "AC Repair", "Mason").forEach { trade ->
                                    val active = selectedCategories.any { it.equals(trade, ignoreCase = true) }
                                    BcChip(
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
                                    BcChip(selected = teamSizeBand == band, onClick = { teamSizeBand = band }, label = { Text("$band Pros") })
                                }
                            }

                            BcFormField(value = regNumber, onValueChange = { regNumber = it }, label = "GST / business registration no.")
                            BcFormField(value = description, onValueChange = { description = it }, label = "Agency description", singleLine = false, minHeight = 104.dp)

                            VerifyPhoneRow(
                                phone = state.data.userProfile?.phone ?: phone,
                                verified = state.data.userProfile?.phoneVerified ?: false,
                                onVerify = onVerifyPhone
                            )

                            BcSolidButton(
                                label = if (state.agencyDashLoading) "Saving to Supabase..." else s.saveAgencyProfile,
                                icon = if (state.agencyDashLoading) Icons.Rounded.Sync else Icons.Rounded.Save,
                                onClick = {
                                    if (agencyName.isNotBlank() && !state.agencyDashLoading) {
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
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("agency_save_profile_button")
                            )
                        }
                    }
                }

            }
        }
    }
}
