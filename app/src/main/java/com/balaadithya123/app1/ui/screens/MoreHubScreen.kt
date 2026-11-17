package com.balaadithya123.app1.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.balaadithya123.app1.data.AppLanguage
import com.balaadithya123.app1.data.PersistedAppData
import com.balaadithya123.app1.data.SupabaseSyncStatus
import com.balaadithya123.app1.data.UserRole
import com.balaadithya123.app1.ui.components.SupabaseSyncPill
import com.balaadithya123.app1.ui.components.VoiceCallLauncherBanner
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.i18n.LocalGlobalAssistantActions
import com.balaadithya123.app1.ui.navigation.AppRoute
import com.balaadithya123.app1.ui.theme.*

@Composable
fun MoreHubScreen(
    data: PersistedAppData,
    syncStatus: SupabaseSyncStatus = SupabaseSyncStatus(),
    onSaveCustomerProfile: (name: String, phone: String, location: String) -> Unit = { _, _, _ -> },
    onSyncNow: () -> Unit = {},
    onToggleTheme: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val systemDark = isSystemInDarkTheme()
    val effectiveDark = data.darkMode ?: systemDark
    val session = data.authSession
    val s = LocalAppStrings.current
    val globalActions = LocalGlobalAssistantActions.current
    val activeLang = AppLanguage.fromCode(data.appLanguageCode)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(s.accountPortalsTitle, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            Text(
                text = when (session?.role) {
                    UserRole.WORKER -> "Signed in to your separate Worker workspace"
                    UserRole.AGENCY -> "Signed in to your separate Agency workspace"
                    UserRole.CUSTOMER -> "Signed in to your Customer account"
                    null -> "Sign in to access your separate Worker, Agency, or Customer account"
                },
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            VoiceCallLauncherBanner(
                onStartVoiceCall = globalActions.onOpenVoiceAssistant,
                onOpenLanguagePicker = globalActions.onOpenLanguagePicker
            )
        }

        // Real Per-User Account Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (session == null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(46.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = BrandOrangeSoft
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = BrandOrange)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Guest Mode", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Log in so your Worker or Agency data stays private to your account.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Button(
                            onClick = { onNavigate(AppRoute.Login) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("hub_sign_in_button")
                        ) {
                            Icon(Icons.Rounded.Login, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.signInButton, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(session.name, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text(session.email, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            SupabaseSyncPill(syncStatus = syncStatus, onSyncNow = onSyncNow)
                        }

                        if (session.role == UserRole.CUSTOMER) {
                            var editName by remember(session.name) { mutableStateOf(session.name) }
                            var editPhone by remember(session.phone) { mutableStateOf(session.phone) }
                            var editCity by remember(session.location, data.selectedLocation) {
                                mutableStateOf(session.location.ifBlank { data.selectedLocation })
                            }
                            HorizontalDivider()
                            Text("My Account Details", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            OutlinedTextField(
                                value = editName,
                                onValueChange = { editName = it },
                                label = { Text("Full Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("customer_edit_name")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = editPhone,
                                    onValueChange = { editPhone = it },
                                    label = { Text("Phone") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("customer_edit_phone")
                                )
                                OutlinedTextField(
                                    value = editCity,
                                    onValueChange = { editCity = it },
                                    label = { Text("City / Area") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("customer_edit_city")
                                )
                            }
                            Button(
                                onClick = { onSaveCustomerProfile(editName, editPhone, editCity) },
                                enabled = editName.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(46.dp).testTag("customer_save_profile_button")
                            ) {
                                Text("Save Account Changes", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("hub_sign_out_button")
                        ) {
                            Icon(Icons.Rounded.Logout, contentDescription = null, tint = DangerRose, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.signOutButton, color = DangerRose, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { globalActions.onOpenLanguagePicker() }
                            .padding(vertical = 6.dp)
                            .testTag("hub_language_picker_row"),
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
                            modifier = Modifier.testTag("theme_switch")
                        )
                    }
                }
            }
        }

        // Role-Divided Dashboards (Never mixed!)
        when (session?.role) {
            UserRole.WORKER -> {
                item {
                    Text("My Worker Workspace", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BrandOrange)
                }
                item {
                    HubNavigationCard(
                        title = "Worker Dashboard",
                        subtitle = "Your live availability, incoming callback leads, projects & agency link",
                        icon = Icons.Rounded.Engineering,
                        testTag = "hub_worker_dashboard",
                        onClick = { onNavigate(AppRoute.WorkerDashboard) }
                    )
                }
                item {
                    HubNavigationCard(
                        title = "Portfolio Photo Screener",
                        subtitle = "Upload work photos & inspect 6-point policy moderation queue",
                        icon = Icons.Rounded.PhotoLibrary,
                        testTag = "hub_portfolio_screener",
                        onClick = { onNavigate(AppRoute.PortfolioScreener) }
                    )
                }
                item {
                    HubNavigationCard(
                        title = "Voice Profile Onboarding",
                        subtitle = "Speak in English, தமிழ், हिन्दी, తెలుగు, മലയാളം, or ಕನ್ನಡ",
                        icon = Icons.Rounded.Mic,
                        testTag = "hub_voice_onboarding",
                        onClick = { onNavigate(AppRoute.VoiceOnboarding) }
                    )
                }
            }

            UserRole.AGENCY -> {
                item {
                    Text("My Agency Workspace", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BrandOrange)
                }
                item {
                    HubNavigationCard(
                        title = "Agency & Team Dashboard",
                        subtitle = "Your invite code (AGN-XXXX), team roster, callbacks & project assignments",
                        icon = Icons.Rounded.Apartment,
                        testTag = "hub_agency_dashboard",
                        onClick = { onNavigate(AppRoute.AgencyDashboard) }
                    )
                }
                item {
                    HubNavigationCard(
                        title = "Portfolio Photo Screener",
                        subtitle = "Review crew job photos & moderation checks",
                        icon = Icons.Rounded.PhotoLibrary,
                        testTag = "hub_portfolio_screener",
                        onClick = { onNavigate(AppRoute.PortfolioScreener) }
                    )
                }
            }

            else -> {
                item {
                    Text("Customer & Community Tools", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BrandOrange)
                }
                item {
                    HubNavigationCard(
                        title = "My Saved Circle (${data.savedWorkers.size})",
                        subtitle = "Pinned workers, personal job notes & recently viewed pros",
                        icon = Icons.Rounded.BookmarkAdded,
                        testTag = "hub_saved_circle",
                        onClick = { onNavigate(AppRoute.SavedWorkers) }
                    )
                }
            }
        }

        item {
            Text("Directory & Marketplace", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BrandOrange)
        }
        item {
            HubNavigationCard(
                title = "Materials & Wholesale Suppliers",
                subtitle = "Sand, cement, bricks & steel with pincode check & WhatsApp quotes",
                icon = Icons.Rounded.LocalShipping,
                testTag = "hub_materials",
                onClick = { onNavigate(AppRoute.Materials) }
            )
        }
        item {
            HubNavigationCard(
                title = "Fair Rate Guide",
                subtitle = "Verified 25th–75th percentile rupee rate ranges by locality",
                icon = Icons.Rounded.CurrencyRupee,
                testTag = "hub_rate_guide",
                onClick = { onNavigate(AppRoute.RateGuide) }
            )
        }

        if (session == null || session.role == UserRole.CUSTOMER) {
            item {
                Text("For Workers & Agencies", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BrandOrange)
            }
            item {
                HubNavigationCard(
                    title = "Worker or Agency Sign In",
                    subtitle = "Access your separate Worker Dashboard or Agency Team Dashboard",
                    icon = Icons.Rounded.Dashboard,
                    testTag = "hub_pro_login",
                    onClick = { onNavigate(AppRoute.Login) }
                )
            }
            item {
                HubNavigationCard(
                    title = "Register Worker, Agency or Supplier",
                    subtitle = "Create a separate login for your trade profile or crew",
                    icon = Icons.Rounded.PersonAdd,
                    testTag = "hub_register_role",
                    onClick = { onNavigate(AppRoute.RegisterRole) }
                )
            }
        }
    }
}

@Composable
private fun HubNavigationCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = RoundedCornerShape(14.dp),
                color = BrandOrangeSoft
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = BrandOrange)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 16.sp)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
