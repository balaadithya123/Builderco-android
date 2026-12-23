package com.balaadithya123.app1.ui.screens.customer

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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.balaadithya123.app1.ui.design.BuilderTextField
import com.balaadithya123.app1.ui.design.BuilderTile
import com.balaadithya123.app1.ui.design.GlassSurface
import com.balaadithya123.app1.ui.design.OutlineButton
import com.balaadithya123.app1.ui.design.PrimaryButton
import com.balaadithya123.app1.ui.design.WindowWidthClass
import com.balaadithya123.app1.ui.design.pressScale
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.i18n.LocalGlobalAssistantActions
import com.balaadithya123.app1.ui.navigation.AppRoute
import com.balaadithya123.app1.ui.theme.BuilderTheme

private data class MoreRow(
    val iconRes: Int,
    val title: String,
    val subtitle: String,
    val testTag: String,
    val onClick: () -> Unit
)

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
    val session = data.authSession
    val s = LocalAppStrings.current
    val globalActions = LocalGlobalAssistantActions.current
    val activeLang = AppLanguage.fromCode(data.appLanguageCode)
    val dimens = BuilderTheme.dimens

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    AdaptiveScaffold(modifier = modifier) { metrics ->
        val wide = metrics.widthClass != WindowWidthClass.Compact
        val gutter = metrics.gutter

        val contentPad = PaddingValues(
            top = statusTop + gutter,
            bottom = dimens.navBarHeight + dimens.navBottomInset + navInset + dimens.navExtraPadding + dimens.sectionGap
        )

        val accountSection: @Composable () -> Unit = {
            MoreSection(title = s.accountPortalsTitle) {
                if (session == null) {
                    MoreRowItem(
                        iconRes = R.drawable.ph_user_duotone,
                        title = "Guest mode",
                        subtitle = "Sign in so your data stays private to your account.",
                        testTag = "hub_guest_row",
                        onClick = { onNavigate(AppRoute.Login) }
                    )
                    MoreDivider()
                    MoreRowItem(
                        iconRes = R.drawable.ph_squares_four_duotone,
                        title = s.signInButton,
                        subtitle = "Continue with Google or email",
                        testTag = "hub_sign_in_button",
                        onClick = { onNavigate(AppRoute.Login) }
                    )
                } else {
                    Column(Modifier.padding(horizontal = dimens.gutter, vertical = dimens.carouselGap)) {
                        Text(
                            text = session.name,
                            style = BuilderTheme.type.rowTitle,
                            color = BuilderTheme.colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = session.email,
                            style = BuilderTheme.type.label,
                            color = BuilderTheme.colors.ink2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (session.role == UserRole.CUSTOMER) {
                        var editName by remember(session.name) { mutableStateOf(session.name) }
                        var editPhone by remember(session.phone) { mutableStateOf(session.phone) }
                        var editCity by remember(session.location, data.selectedLocation) {
                            mutableStateOf(session.location.ifBlank { data.selectedLocation })
                        }
                        Column(
                            modifier = Modifier.padding(horizontal = dimens.gutter),
                            verticalArrangement = Arrangement.spacedBy(dimens.carouselGap)
                        ) {
                            BuilderTextField(
                                value = editName,
                                onValueChange = { editName = it },
                                label = "Full name",
                                placeholder = "Your name",
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            )
                            BuilderTextField(
                                value = editPhone,
                                onValueChange = { editPhone = it },
                                label = "Phone",
                                placeholder = "10-digit mobile",
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            )
                            BuilderTextField(
                                value = editCity,
                                onValueChange = { editCity = it },
                                label = "City / area",
                                placeholder = "Area",
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done
                            )
                            VerifyPhoneRow(
                                phone = data.userProfile?.phone ?: editPhone,
                                verified = data.userProfile?.phoneVerified ?: false,
                                onVerify = onVerifyPhone
                            )
                            PrimaryButton(
                                text = "Save changes",
                                onClick = { onSaveCustomerProfile(editName, editPhone, editCity) },
                                enabled = editName.isNotBlank(),
                                showArrow = false,
                                shine = false
                            )
                        }
                        Spacer(Modifier.height(dimens.carouselGap))
                    }
                    MoreDivider()
                    MoreRowItem(
                        iconRes = R.drawable.ph_sign_in_regular,
                        title = s.signOutButton,
                        subtitle = "Sign out of this account",
                        testTag = "hub_sign_out_button",
                        onClick = onSignOut
                    )
                    MoreDivider()
                }
                MoreRowItem(
                    iconRes = R.drawable.ph_translate_duotone,
                    title = s.appLanguageLabel,
                    subtitle = "${activeLang.nativeLabel} (${activeLang.englishLabel})",
                    testTag = "hub_language_picker_row",
                    onClick = { globalActions.onOpenLanguagePicker() }
                )
                // Dark row intentionally hidden until real dark colours exist (defect 9).
            }
        }

        val activitySection: @Composable () -> Unit = {
            when (session?.role) {
                UserRole.WORKER -> MoreSection(title = "Worker workspace") {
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
                UserRole.AGENCY -> MoreSection(title = "Agency workspace") {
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
                UserRole.SUPPLIER -> MoreSection(title = "Supplier workspace") {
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
                        subtitle = "Update depot details and verification status",
                        testTag = "hub_supplier_profile",
                        onClick = { onNavigate(AppRoute.SupplierBusinessProfile) }
                    )
                }
                else -> MoreSection(title = "Your activity") {
                    MoreRowItem(
                        iconRes = R.drawable.ph_bookmark_simple_duotone,
                        title = "My saved circle",
                        subtitle = "${data.savedWorkers.size} pinned professionals",
                        testTag = "hub_saved_circle",
                        onClick = { onNavigate(AppRoute.SavedWorkers) }
                    )
                }
            }
        }

        val homeUpkeepSection: @Composable () -> Unit = {
            MoreSection(title = "Home upkeep") {
                MoreRowItem(
                    iconRes = R.drawable.ph_bell_ringing_duotone,
                    title = "Reminders",
                    subtitle = "Service dates and follow-ups",
                    testTag = "hub_reminders",
                    onClick = { onNavigate(AppRoute.Bookings) }
                )
                MoreDivider()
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

        val workersSection: @Composable () -> Unit = {
            if (session == null || session.role == UserRole.CUSTOMER) {
                MoreSection(title = "For workers, agencies & suppliers") {
                    MoreRowItem(
                        iconRes = R.drawable.ph_squares_four_duotone,
                        title = "Worker / agency / supplier sign in",
                        subtitle = "Open your separate workspace",
                        testTag = "hub_pro_login",
                        onClick = { onNavigate(AppRoute.Login) }
                    )
                    MoreDivider()
                    MoreRowItem(
                        iconRes = R.drawable.ph_user_plus_duotone,
                        title = "Register",
                        subtitle = "Create a worker, agency or supplier login",
                        testTag = "hub_register_role",
                        onClick = { onNavigate(AppRoute.RegisterRole) }
                    )
                }
            }
        }

        if (wide) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(contentPad)
                    .padding(horizontal = gutter),
                verticalArrangement = Arrangement.spacedBy(dimens.blockGap)
            ) {
                SectionTitle(s.accountPortalsTitle)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimens.blockGap),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimens.blockGap)) {
                        accountSection()
                        activitySection()
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimens.blockGap)) {
                        homeUpkeepSection()
                        workersSection()
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPad,
                verticalArrangement = Arrangement.spacedBy(dimens.blockGap)
            ) {
                item {
                    Box(Modifier.padding(horizontal = gutter)) {
                        SectionTitle(s.accountPortalsTitle)
                    }
                }
                item { Box(Modifier.padding(horizontal = gutter)) { accountSection() } }
                item { Box(Modifier.padding(horizontal = gutter)) { activitySection() } }
                item { Box(Modifier.padding(horizontal = gutter)) { homeUpkeepSection() } }
                item { Box(Modifier.padding(horizontal = gutter)) { workersSection() } }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    Text(
        text = text.uppercase(),
        style = BuilderTheme.type.caps,
        color = colors.ink2,
        modifier = Modifier.padding(bottom = dimens.carouselGap)
    )
}

@Composable
private fun MoreSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        SectionTitle(title)
        GlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(BuilderTheme.dimens.sectionCardRadius),
            contentPadding = PaddingValues(vertical = BuilderTheme.dimens.hairline * 2)
        ) {
            Column(Modifier.fillMaxWidth()) { content() }
        }
    }
}

@Composable
private fun MoreDivider() {
    val dimens = BuilderTheme.dimens
    val colors = BuilderTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = dimens.rowDividerInset, end = dimens.gutter)
            .height(dimens.hairline)
            .background(colors.divider)
    )
}

@Composable
private fun MoreRowItem(
    iconRes: Int,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    val dimens = BuilderTheme.dimens
    val colors = BuilderTheme.colors
    val type = BuilderTheme.type
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = dimens.rowMinHeight)
            .pressScale(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = dimens.gutter, vertical = dimens.carouselGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BuilderTile(iconRes = iconRes, size = dimens.rowTile)
        Spacer(Modifier.width(dimens.categoryGap * 2))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = type.rowTitle,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = type.label,
                color = colors.ink2,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(dimens.carouselGap))
        Image(
            painter = painterResource(R.drawable.ph_caret_right_regular),
            contentDescription = null,
            modifier = Modifier.size(dimens.rowCaret),
            colorFilter = ColorFilter.tint(colors.ink2)
        )
    }
}
