package com.balaadithya123.app1.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.model.AppLanguage
import com.balaadithya123.app1.data.local.PersistedAppData
import com.balaadithya123.app1.data.model.UserRole
import com.balaadithya123.app1.ui.components.design.BcCard
import com.balaadithya123.app1.ui.components.design.BcDivider
import com.balaadithya123.app1.ui.components.design.BcListRow
import com.balaadithya123.app1.ui.components.design.BcSectionHeader
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.i18n.LocalGlobalAssistantActions
import com.balaadithya123.app1.ui.navigation.AppRoute
import com.balaadithya123.app1.ui.components.VerifyPhoneRow
import com.balaadithya123.app1.ui.theme.*

@Composable
fun MoreHubScreen(
    data: PersistedAppData,
    onSaveCustomerProfile: (name: String, phone: String, location: String) -> Unit = { _, _, _ -> },
    onToggleTheme: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    onVerifyPhone: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val effectiveDark = data.darkMode ?: true
    val session = data.authSession
    val s = LocalAppStrings.current
    val globalActions = LocalGlobalAssistantActions.current
    val activeLang = AppLanguage.fromCode(data.appLanguageCode)

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxWidth()
                .fillMaxHeight(),
            contentPadding = PaddingValues(start = BcSpaceGutter, end = BcSpaceGutter, top = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Column {
                    Text(
                        text = s.accountPortalsTitle,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when (session?.role) {
                            UserRole.WORKER -> "Worker workspace account"
                            UserRole.AGENCY -> "Agency workspace account"
                            UserRole.SUPPLIER -> "Supplier workspace account"
                            UserRole.CUSTOMER -> "Customer account"
                            null -> "Sign in to access your worker, agency, supplier or customer account"
                        },
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Account
            item {
                BcCard {
                    if (session == null) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = BrandOrange,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Guest mode", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                    Text(
                                        "Log in so your data stays private to your account.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Button(
                                onClick = { onNavigate(AppRoute.Login) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandOrange,
                                    contentColor = OnAccentInk
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .testTag("hub_sign_in_button")
                            ) {
                                Text(s.signInButton, color = OnAccentInk, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    session.name,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                                Text(
                                    session.email,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (session.role == UserRole.CUSTOMER) {
                                var editName by remember(session.name) { mutableStateOf(session.name) }
                                var editPhone by remember(session.phone) { mutableStateOf(session.phone) }
                                var editCity by remember(session.location, data.selectedLocation) {
                                    mutableStateOf(session.location.ifBlank { data.selectedLocation })
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                Text("Account details", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                OutlinedTextField(
                                    value = editName,
                                    onValueChange = { editName = it },
                                    label = { Text("Full name") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("customer_edit_name")
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = editPhone,
                                        onValueChange = { editPhone = it },
                                        label = { Text("Phone") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).testTag("customer_edit_phone")
                                    )
                                    OutlinedTextField(
                                        value = editCity,
                                        onValueChange = { editCity = it },
                                        label = { Text("City / area") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).testTag("customer_edit_city")
                                    )
                                }
                                VerifyPhoneRow(
                                    phone = data.userProfile?.phone ?: editPhone,
                                    verified = data.userProfile?.phoneVerified ?: false,
                                    onVerify = onVerifyPhone
                                )
                                Button(
                                    onClick = { onSaveCustomerProfile(editName, editPhone, editCity) },
                                    enabled = editName.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BrandOrange,
                                        contentColor = OnAccentInk
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                        .testTag("customer_save_profile_button")
                                ) {
                                    Text("Save changes", color = OnAccentInk, fontWeight = FontWeight.Bold)
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                            BcListRow(
                                icon = Icons.Rounded.Logout,
                                title = s.signOutButton,
                                testTag = "hub_sign_out_button",
                                onClick = onSignOut
                            )
                        }
                    }

                    BcDivider()
                    BcListRow(
                        icon = Icons.Rounded.Translate,
                        title = s.appLanguageLabel,
                        subtitle = "${activeLang.nativeLabel} (${activeLang.englishLabel})",
                        testTag = "hub_language_picker_row",
                        onClick = { globalActions.onOpenLanguagePicker() }
                    )
                    BcDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(34.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.DarkMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.darkThemeTitle, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(
                                s.darkThemeSubtitle,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = effectiveDark,
                            onCheckedChange = { onToggleTheme(effectiveDark) },
                            modifier = Modifier.testTag("theme_switch")
                        )
                    }
                }
            }

            // Workspace
            when (session?.role) {
                UserRole.WORKER -> {
                    item {
                        BcSectionHeader("Worker workspace")
                    }
                    item {
                        BcCard {
                            BcListRow(
                                icon = Icons.Rounded.Engineering,
                                title = "Worker dashboard",
                                subtitle = "Availability, leads, projects and agency link",
                                testTag = "hub_worker_dashboard",
                                onClick = { onNavigate(AppRoute.WorkerDashboard) }
                            )
                            BcDivider()
                            BcListRow(
                                icon = Icons.Rounded.PhotoLibrary,
                                title = "Portfolio photos",
                                subtitle = "Upload work photos and track moderation",
                                testTag = "hub_portfolio_screener",
                                onClick = { onNavigate(AppRoute.PortfolioScreener) }
                            )
                            BcDivider()
                            BcListRow(
                                icon = Icons.Rounded.Mic,
                                title = "Voice profile setup",
                                subtitle = "Speak your profile in your language",
                                testTag = "hub_voice_onboarding",
                                onClick = { onNavigate(AppRoute.VoiceOnboarding) }
                            )
                        }
                    }
                }

                UserRole.AGENCY -> {
                    item {
                        BcSectionHeader("Agency workspace")
                    }
                    item {
                        BcCard {
                            BcListRow(
                                icon = Icons.Rounded.Apartment,
                                title = "Agency & team",
                                subtitle = "Invite code, roster, callbacks and projects",
                                testTag = "hub_agency_dashboard",
                                onClick = { onNavigate(AppRoute.AgencyDashboard) }
                            )
                            BcDivider()
                            BcListRow(
                                icon = Icons.Rounded.PhotoLibrary,
                                title = "Portfolio photos",
                                subtitle = "Review crew job photos",
                                testTag = "hub_portfolio_screener",
                                onClick = { onNavigate(AppRoute.PortfolioScreener) }
                            )
                        }
                    }
                }

                UserRole.SUPPLIER -> {
                    item {
                        BcSectionHeader("Supplier workspace")
                    }
                    item {
                        BcCard {
                            BcListRow(
                                icon = Icons.Rounded.Inventory2,
                                title = "Supplier dashboard",
                                subtitle = "Catalogue, quotes, price board and profile",
                                testTag = "hub_supplier_dashboard",
                                onClick = { onNavigate(AppRoute.SupplierDashboard) }
                            )
                            BcDivider()
                            BcListRow(
                                icon = Icons.Rounded.Inventory,
                                title = "Catalogue",
                                subtitle = "Manage products, prices and stock",
                                testTag = "hub_supplier_catalogue",
                                onClick = { onNavigate(AppRoute.SupplierCatalogue) }
                            )
                            BcDivider()
                            BcListRow(
                                icon = Icons.Rounded.ReceiptLong,
                                title = "Quotes",
                                subtitle = "View and respond to quote requests",
                                testTag = "hub_supplier_quotes",
                                onClick = { onNavigate(AppRoute.SupplierQuotes) }
                            )
                            BcDivider()
                            BcListRow(
                                icon = Icons.Rounded.Business,
                                title = "Business profile",
                                subtitle = "Update depot details and verification status",
                                testTag = "hub_supplier_profile",
                                onClick = { onNavigate(AppRoute.SupplierBusinessProfile) }
                            )
                        }
                    }
                }

                else -> {
                    item {
                        BcSectionHeader("Your activity")
                    }
                    item {
                        BcCard {
                            BcListRow(
                                icon = Icons.Rounded.BookmarkAdded,
                                title = "My saved circle",
                                subtitle = "${data.savedWorkers.size} pinned professionals",
                                testTag = "hub_saved_circle",
                                onClick = { onNavigate(AppRoute.SavedWorkers) }
                            )
                        }
                    }
                }
            }

            // Home upkeep
            item {
                BcSectionHeader("Home upkeep")
            }
            item {
                BcCard {
                    BcListRow(
                        icon = Icons.Rounded.NotificationsActive,
                        title = "Reminders",
                        subtitle = "Service dates and follow-ups",
                        testTag = "hub_reminders",
                        onClick = { onNavigate(AppRoute.Bookings) }
                    )
                    BcDivider()
                    BcListRow(
                        icon = Icons.Rounded.CurrencyRupee,
                        title = "Fair rate guide",
                        subtitle = "Local rate ranges by trade",
                        testTag = "hub_rate_guide",
                        onClick = { onNavigate(AppRoute.RateGuide) }
                    )
                    BcDivider()
                    BcListRow(
                        icon = Icons.Rounded.LocalShipping,
                        title = "Materials & suppliers",
                        subtitle = "Sand, cement, bricks and steel depots",
                        testTag = "hub_materials",
                        onClick = { onNavigate(AppRoute.Materials()) }
                    )
                }
            }

            if (session == null || session.role == UserRole.CUSTOMER) {
                item {
                    BcSectionHeader("For workers, agencies & suppliers")
                }
                item {
                    BcCard {
                        BcListRow(
                            icon = Icons.Rounded.Dashboard,
                            title = "Worker / agency / supplier sign in",
                            subtitle = "Open your separate workspace",
                            testTag = "hub_pro_login",
                            onClick = { onNavigate(AppRoute.Login) }
                        )
                        BcDivider()
                        BcListRow(
                            icon = Icons.Rounded.PersonAdd,
                            title = "Register",
                            subtitle = "Create a worker, agency or supplier login",
                            testTag = "hub_register_role",
                            onClick = { onNavigate(AppRoute.RegisterRole) }
                        )
                    }
                }
            }
        }
    }
}

private val BcSpaceGutter = 16.dp
