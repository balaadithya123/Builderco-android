package com.balaadithya123.app1.ui.screens.customer

import com.balaadithya123.app1.ui.design.LocalBarClearance
import com.balaadithya123.app1.ui.design.ThemeSetting
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.balaadithya123.app1.R
import com.balaadithya123.app1.data.local.PersistedAppData
import com.balaadithya123.app1.data.model.AppLanguage
import com.balaadithya123.app1.data.model.UserRole
import com.balaadithya123.app1.ui.components.VerifyPhoneRow
import com.balaadithya123.app1.ui.design.AdaptiveScaffold
import com.balaadithya123.app1.ui.design.AvatarInitials
import com.balaadithya123.app1.ui.design.BuilderButton
import com.balaadithya123.app1.ui.design.BuilderTextField
import com.balaadithya123.app1.ui.design.BuilderTile
import com.balaadithya123.app1.ui.design.ButtonVariant
import com.balaadithya123.app1.ui.design.Collapsible
import com.balaadithya123.app1.ui.design.GlassSurface
import com.balaadithya123.app1.ui.design.WindowWidthClass
import com.balaadithya123.app1.ui.design.entrance
import com.balaadithya123.app1.ui.design.pressScale
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.i18n.LocalGlobalAssistantActions
import com.balaadithya123.app1.ui.navigation.AppRoute
import com.balaadithya123.app1.ui.theme.BuilderTheme

/**
 * Account tab. One sign-in button for customers, one clearly separate card for
 * professionals (sign in or register), and no repeated headings.
 */
@Composable
fun MoreHubScreen(
    data: PersistedAppData,
    onSaveCustomerProfile: (name: String, phone: String, location: String) -> Unit = { _, _, _ -> },
    onToggleTheme: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onSignOutAllDevices: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    onVerifyPhone: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    onChangePassword: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val session = data.authSession
    val s = LocalAppStrings.current
    val globalActions = LocalGlobalAssistantActions.current
    val activeLang = AppLanguage.fromCode(data.appLanguageCode)
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val type = BuilderTheme.type
    val isCustomerOrGuest = session == null || session.role == UserRole.CUSTOMER

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    AdaptiveScaffold(modifier = modifier) { metrics ->
        val wide = metrics.widthClass != WindowWidthClass.Compact
        val gutter = metrics.gutter
        val contentPad = PaddingValues(
            start = gutter,
            end = gutter,
            top = statusTop + gutter,
            bottom = LocalBarClearance.current + dimens.sectionGap
        )

        val title: @Composable () -> Unit = {
            Text(text = s.accountPortalsTitle, style = type.display, color = colors.ink)
        }

        val accountSection: @Composable () -> Unit = {
            MoreCard(Modifier.entrance(1)) {
                if (session == null) {
                    Column(Modifier.padding(16.dp).testTag("hub_guest_row")) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BuilderTile(iconRes = R.drawable.ph_user_duotone, size = dimens.rowTile)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Browsing as guest", style = type.title, color = colors.ink)
                                Text(
                                    "Sign in to call, book and keep your saved pros.",
                                    style = type.label,
                                    color = colors.ink2
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        BuilderButton(
                            text = s.signInButton,
                            onClick = { onNavigate(AppRoute.Login()) },
                            modifier = Modifier.testTag("hub_sign_in_button"),
                            trailingArrow = true,
                            shine = true
                        )
                    }
                } else {
                    var editing by rememberSaveable { mutableStateOf(false) }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarInitials(session.name.ifBlank { session.email })
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = session.name,
                                style = type.title,
                                color = colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = session.email,
                                style = type.label,
                                color = colors.ink2,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (session.role == UserRole.CUSTOMER) {
                        MoreDivider()
                        MoreRowItem(
                            iconRes = R.drawable.ph_user_duotone,
                            title = "Edit profile",
                            subtitle = "Name, phone and area",
                            testTag = "hub_edit_profile",
                            expanded = editing,
                            onClick = { editing = !editing }
                        )
                        Collapsible(expanded = editing) {
                            var editName by rememberSaveable(session.name) { mutableStateOf(session.name) }
                            var editPhone by rememberSaveable(session.phone) { mutableStateOf(session.phone) }
                            var editCity by rememberSaveable(session.location, data.selectedLocation) {
                                mutableStateOf(session.location.ifBlank { data.selectedLocation })
                            }
                            Column(
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BuilderTextField(
                                    value = editName,
                                    onValueChange = { editName = it },
                                    label = "Full name",
                                    placeholder = "Your name"
                                )
                                BuilderTextField(
                                    value = editPhone,
                                    onValueChange = { editPhone = it },
                                    label = "Phone",
                                    placeholder = "10-digit mobile",
                                    keyboardType = KeyboardType.Phone
                                )
                                BuilderTextField(
                                    value = editCity,
                                    onValueChange = { editCity = it },
                                    label = "City or area",
                                    placeholder = "Velachery",
                                    imeAction = ImeAction.Done
                                )
                                VerifyPhoneRow(
                                    phone = data.userProfile?.phone ?: editPhone,
                                    verified = data.userProfile?.phoneVerified ?: false,
                                    onVerify = onVerifyPhone
                                )
                                BuilderButton(
                                    text = "Save changes",
                                    onClick = {
                                        onSaveCustomerProfile(editName, editPhone, editCity)
                                        editing = false
                                    },
                                    enabled = editName.isNotBlank()
                                )
                            }
                        }
                    }
                    MoreDivider()
                    MoreRowItem(
                        iconRes = R.drawable.ph_eye_slash_regular,
                        title = "Change password",
                        subtitle = "Set a new password for your account",
                        testTag = "hub_change_password",
                        onClick = {
                            onChangePassword()
                        }
                    )
                    MoreDivider()
                    MoreRowItem(
                        iconRes = R.drawable.ph_trash_regular,
                        title = "Delete account",
                        subtitle = "Permanently remove your account after 7-day hold",
                        testTag = "hub_delete_account_button",
                        onClick = {
                            onDeleteAccount()
                        }
                    )
                    MoreDivider()
                    MoreRowItem(
                        iconRes = R.drawable.ph_sign_in_regular,
                        title = s.signOutButton,
                        subtitle = "Sign out of this account",
                        testTag = "hub_sign_out_button",
                        onClick = onSignOut
                    )
                    MoreDivider()
                    MoreRowItem(
                        iconRes = R.drawable.ph_sign_in_regular,
                        title = "Sign out from all devices",
                        subtitle = "Sign out from every other device and session",
                        testTag = "hub_sign_out_all_devices",
                        onClick = {
                            onSignOutAllDevices()
                        }
                    )
                }
            }
        }

        val activitySection: @Composable () -> Unit = {
            when (session?.role) {
                UserRole.WORKER -> MoreSection("Worker workspace", Modifier.entrance(2)) {
                    MoreRowItem(
                        iconRes = R.drawable.ph_buildings_duotone,
                        title = "Worker dashboard",
                        subtitle = "Availability, leads, projects and agency link",
                        testTag = "hub_worker_dashboard",
                        onClick = { onNavigate(AppRoute.WorkerDashboard) }
                    )
                    MoreDivider()
                    MoreRowItem(
                        iconRes = R.drawable.ph_hammer_duotone,
                        title = "Portfolio photos",
                        subtitle = "Upload work photos and track moderation",
                        testTag = "hub_portfolio_screener",
                        onClick = { onNavigate(AppRoute.PortfolioScreener) }
                    )
                    MoreDivider()
                    MoreRowItem(
                        iconRes = R.drawable.ph_microphone_duotone,
                        title = "Voice profile setup",
                        subtitle = "Speak your profile in your language",
                        testTag = "hub_voice_onboarding",
                        onClick = { onNavigate(AppRoute.VoiceOnboarding) }
                    )
                }
                UserRole.AGENCY -> MoreSection("Agency workspace", Modifier.entrance(2)) {
                    MoreRowItem(
                        iconRes = R.drawable.ph_buildings_duotone,
                        title = "Agency & team",
                        subtitle = "Invite code, roster, callbacks and projects",
                        testTag = "hub_agency_dashboard",
                        onClick = { onNavigate(AppRoute.AgencyDashboard) }
                    )
                    MoreDivider()
                    MoreRowItem(
                        iconRes = R.drawable.ph_hammer_duotone,
                        title = "Portfolio photos",
                        subtitle = "Review crew job photos",
                        testTag = "hub_portfolio_screener",
                        onClick = { onNavigate(AppRoute.PortfolioScreener) }
                    )
                }
                UserRole.SUPPLIER -> MoreSection("Supplier workspace", Modifier.entrance(2)) {
                    MoreRowItem(
                        iconRes = R.drawable.ph_package_duotone,
                        title = "Supplier dashboard",
                        subtitle = "Catalogue, quotes, price board and profile",
                        testTag = "hub_supplier_dashboard",
                        onClick = { onNavigate(AppRoute.SupplierDashboard) }
                    )
                    MoreDivider()
                    MoreRowItem(
                        iconRes = R.drawable.ph_stack_duotone,
                        title = "Catalogue",
                        subtitle = "Manage products, prices and stock",
                        testTag = "hub_supplier_catalogue",
                        onClick = { onNavigate(AppRoute.SupplierCatalogue) }
                    )
                    MoreDivider()
                    MoreRowItem(
                        iconRes = R.drawable.ph_currency_inr_duotone,
                        title = "Quotes",
                        subtitle = "View and respond to quote requests",
                        testTag = "hub_supplier_quotes",
                        onClick = { onNavigate(AppRoute.SupplierQuotes) }
                    )
                    MoreDivider()
                    MoreRowItem(
                        iconRes = R.drawable.ph_storefront_duotone,
                        title = "Business profile",
                        subtitle = "Depot details and verification status",
                        testTag = "hub_supplier_profile",
                        onClick = { onNavigate(AppRoute.SupplierBusinessProfile) }
                    )
                }
                else -> MoreSection("Your activity", Modifier.entrance(2)) {
                    MoreRowItem(
                        iconRes = R.drawable.ph_bookmark_simple_duotone,
                        title = "Saved pros",
                        subtitle = pluralStringResource(
                            R.plurals.saved_pros,
                            data.savedWorkers.size,
                            data.savedWorkers.size
                        ),
                        testTag = "hub_saved_circle",
                        onClick = { onNavigate(AppRoute.SavedWorkers) }
                    )
                    MoreDivider()
                    MoreRowItem(
                        iconRes = R.drawable.ph_bell_ringing_duotone,
                        title = "Reminders",
                        subtitle = "Service dates and follow-ups",
                        testTag = "hub_reminders",
                        onClick = { onNavigate(AppRoute.Bookings) }
                    )
                }
            }
        }

        val homeSection: @Composable () -> Unit = {
            MoreSection("Display", Modifier.entrance(3)) {
                ThemeSetting(Modifier.padding(16.dp))
            }
            Spacer(Modifier.height(14.dp))

            MoreSection("Home & materials", Modifier.entrance(3)) {
                MoreRowItem(
                    iconRes = R.drawable.ph_currency_inr_duotone,
                    title = "Fair rate guide",
                    subtitle = "Local rate ranges by trade",
                    testTag = "hub_rate_guide",
                    onClick = { onNavigate(AppRoute.RateGuide) }
                )
                MoreDivider()
                MoreRowItem(
                    iconRes = R.drawable.ph_truck_duotone,
                    title = "Materials & suppliers",
                    subtitle = "Sand, cement, bricks and steel depots",
                    testTag = "hub_materials",
                    onClick = { onNavigate(AppRoute.Materials()) }
                )
            }
        }

        val professionalsSection: @Composable () -> Unit = {
            MoreSection("For professionals", Modifier.entrance(4)) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BuilderTile(iconRes = R.drawable.ph_buildings_duotone, size = dimens.rowTile)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Work with Builderco", style = type.title, color = colors.ink)
                            Text(
                                "For workers, agencies and suppliers.",
                                style = type.label,
                                color = colors.ink2
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BuilderButton(
                            text = s.signInButton,
                            onClick = { onNavigate(AppRoute.Login(business = true)) },
                            modifier = Modifier.weight(1f).testTag("hub_pro_login"),
                            variant = ButtonVariant.Secondary,
                            height = 46.dp
                        )
                        BuilderButton(
                            text = "Register",
                            onClick = { onNavigate(AppRoute.RegisterRole) },
                            modifier = Modifier.weight(1f).testTag("hub_register_role"),
                            variant = ButtonVariant.Dark,
                            height = 46.dp
                        )
                    }
                }
            }
        }

        val settingsSection: @Composable () -> Unit = {
            MoreSection("Settings", Modifier.entrance(5)) {
                MoreRowItem(
                    iconRes = R.drawable.ph_translate_duotone,
                    title = s.appLanguageLabel,
                    subtitle = "${activeLang.nativeLabel} (${activeLang.englishLabel})",
                    testTag = "hub_language_picker_row",
                    onClick = { globalActions.onOpenLanguagePicker() }
                )
            }
        }

        if (wide) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(contentPad),
                verticalArrangement = Arrangement.spacedBy(dimens.blockGap)
            ) {
                title()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimens.blockGap),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimens.blockGap)) {
                        accountSection()
                        activitySection()
                        settingsSection()
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimens.blockGap)) {
                        homeSection()
                        if (isCustomerOrGuest) professionalsSection()
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPad,
                verticalArrangement = Arrangement.spacedBy(dimens.blockGap)
            ) {
                item(key = "title") { title() }
                item(key = "account") { accountSection() }
                item(key = "activity") { activitySection() }
                item(key = "home") { homeSection() }
                if (isCustomerOrGuest) {
                    item(key = "professionals") { professionalsSection() }
                }
                item(key = "settings") { settingsSection() }
            }
        }
    }
}

@Composable
private fun MoreCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BuilderTheme.dimens.sectionCardRadius)
    ) {
        Column(Modifier.fillMaxWidth()) { content() }
    }
}

@Composable
private fun MoreSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(modifier.fillMaxWidth()) {
        Text(
            text = title.uppercase(),
            style = BuilderTheme.type.caps,
            color = BuilderTheme.colors.ink2,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        MoreCard(content = content)
    }
}

@Composable
private fun MoreDivider() {
    val dimens = BuilderTheme.dimens
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = dimens.rowDividerInset, end = 16.dp)
            .height(dimens.hairline)
            .background(BuilderTheme.colors.divider)
    )
}

@Composable
private fun MoreRowItem(
    iconRes: Int,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
    /** Non-null for rows that open in place; the caret then turns. */
    expanded: Boolean? = null
) {
    val dimens = BuilderTheme.dimens
    val colors = BuilderTheme.colors
    val type = BuilderTheme.type
    val interaction = remember { MutableInteractionSource() }
    val caretTurn by animateFloatAsState(if (expanded == true) 90f else 0f, label = "caret")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = dimens.rowMinHeight)
            .testTag(testTag)
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BuilderTile(iconRes = iconRes, size = dimens.rowTile)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = type.rowTitle,
                color = colors.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = type.label,
                color = colors.ink2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Image(
            painter = painterResource(R.drawable.ph_caret_right_regular),
            contentDescription = null,
            modifier = Modifier.size(dimens.rowCaret).graphicsLayer { rotationZ = caretTurn },
            colorFilter = ColorFilter.tint(colors.ink2)
        )
    }
}
