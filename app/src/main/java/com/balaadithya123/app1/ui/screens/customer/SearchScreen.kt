package com.balaadithya123.app1.ui.screens.customer

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.balaadithya123.app1.R
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.ui.components.ComingSoonCard
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.components.LocalContactGate
import com.balaadithya123.app1.ui.components.RatingReviewSheet
import com.balaadithya123.app1.ui.design.AvatarInitials
import com.balaadithya123.app1.ui.design.BuilderBackground
import com.balaadithya123.app1.ui.design.BuilderButton
import com.balaadithya123.app1.ui.design.BuilderIconButton
import com.balaadithya123.app1.ui.design.BuilderTextField
import com.balaadithya123.app1.ui.design.ButtonVariant
import com.balaadithya123.app1.ui.design.Collapsible
import com.balaadithya123.app1.ui.design.EmptyState
import com.balaadithya123.app1.ui.design.FilterToggle
import com.balaadithya123.app1.ui.design.GlassSurface
import com.balaadithya123.app1.ui.design.ProCard
import com.balaadithya123.app1.ui.design.ScreenHeader
import com.balaadithya123.app1.ui.design.SegmentedControl
import com.balaadithya123.app1.ui.design.Token
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.theme.BuilderTheme

private val searchCategories = listOf(
    "All", "Electrician", "Plumber", "Cleaning", "Painting",
    "Carpenter", "AC Repair", "Mason", "Appliance Repair"
)

@Composable
fun SearchScreen(
    data: PersistedAppData,
    initialCategory: String,
    initialQuery: String,
    onBack: () -> Unit,
    onOpenWorkerProfile: (String) -> Unit,
    onOpenRateGuide: () -> Unit,
    onToggleSaveWorker: (String) -> Unit = {},
    onAddRating: (String, String, Int, String) -> Unit = { _, _, _, _ -> },
    initialShowFilters: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gate = LocalContactGate.current
    val s = LocalAppStrings.current
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    var selectedCategory by remember(initialCategory) {
        mutableStateOf(if (initialCategory.isBlank()) "All" else initialCategory)
    }
    var availableOnly by remember { mutableStateOf(false) }
    var verifiedOnly by remember { mutableStateOf(false) }
    var minRating45 by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(0) } // 0 = Workers, 1 = Agencies
    var showExcluded by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(initialShowFilters) }
    var ratingTarget by remember { mutableStateOf<Triple<String, String, String>?>(null) }

    val savedIds = remember(data.savedWorkers) {
        data.savedWorkers.map { it.workerId }.toSet()
    }

    // Hard 60 km service-radius filter applied to every search result set.
    // Unknown localities fall back to a locality token match inside LocationFilter.
    val radiusWorkers = remember(data.workers, data.selectedLocation) {
        LocationFilter.filterWorkers(data.workers, data.selectedLocation).map { it.item }
    }
    val radiusAgencies = remember(data.agencies, data.selectedLocation) {
        LocationFilter.filterAgencies(data.agencies, data.selectedLocation).map { it.item }
    }

    val (rankedWorkers, excludedWorkers) = remember(
        radiusWorkers, query, data.selectedLocation, selectedCategory,
        availableOnly, verifiedOnly, minRating45
    ) {
        RankingLogic.rankWorkers(
            workers = radiusWorkers,
            query = query,
            location = data.selectedLocation,
            category = if (selectedCategory == "All") "" else selectedCategory,
            availableOnly = availableOnly,
            verifiedOnly = verifiedOnly,
            minRating45 = minRating45
        )
    }

    val filteredAgencies = remember(radiusAgencies, query, selectedCategory, verifiedOnly) {
        val q = query.trim().lowercase()
        radiusAgencies.filter { ag ->
            val catOk = selectedCategory == "All" || ag.categories.any { it.equals(selectedCategory, ignoreCase = true) }
            val verOk = !verifiedOnly || ag.verified
            val qOk = q.isBlank() ||
                ag.name.lowercase().contains(q) ||
                ag.location.lowercase().contains(q) ||
                ag.description.lowercase().contains(q) ||
                ag.categories.any { it.lowercase().contains(q) }
            catOk && verOk && qOk
        }
    }

    val colors = BuilderTheme.colors
    val type = BuilderTheme.type
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val clearFilters = {
        query = ""
        selectedCategory = "All"
        availableOnly = false
        verifiedOnly = false
        minRating45 = false
    }
    val filterCount = listOf(availableOnly, verifiedOnly, minRating45).count { it }

    val workerCard: @Composable (RankedWorker, Modifier) -> Unit = { ranked, cardModifier ->
        val worker = ranked.worker
        ProCard(
            name = worker.name,
            role = worker.category,
            area = worker.locality.substringBefore(","),
            rating = worker.rating,
            reviews = worker.reviewsCount,
            distanceKm = worker.distanceKm,
            dailyRate = worker.dailyRate,
            available = worker.availableToday,
            verified = worker.verified,
            saved = worker.id in savedIds,
            onToggleSave = { onToggleSaveWorker(worker.id) },
            onCall = {
                gate.guard("call professionals") { IntentActions.dialWorker(context, worker.phone) }
            },
            onWhatsApp = {
                gate.guard("message professionals") {
                    IntentActions.openWhatsApp(
                        context,
                        worker.phone,
                        "Hi ${worker.name}, I found you on Builderco for ${worker.category} work in ${data.selectedLocation}. Are you available?"
                    )
                }
            },
            onOpen = { onOpenWorkerProfile(worker.id) },
            modifier = cardModifier.testTag("search_worker_card_${worker.id}")
        )
    }

    val agencyCard: @Composable (Agency, Modifier) -> Unit = { agency, cardModifier ->
        AgencySearchCard(
            agency = agency,
            onOpenRating = { ratingTarget = Triple("agency", agency.id, agency.name) },
            onCall = {
                gate.guard("call professionals") { IntentActions.dialWorker(context, agency.phone) }
            },
            onWhatsApp = {
                gate.guard("message professionals") {
                    IntentActions.openWhatsApp(
                        context,
                        agency.phone,
                        "Hi ${agency.contactPersonName}, contacting ${agency.name} via Builderco regarding ${selectedCategory.takeIf { it != "All" } ?: "project"} work."
                    )
                }
            },
            modifier = cardModifier
        )
    }

    BuilderBackground(modifier = modifier) {
        BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding()) {
            val wide = maxWidth >= 680.dp
            val gutter = if (wide) 24.dp else 16.dp
            val columnWidth = Modifier.widthIn(max = 960.dp).fillMaxWidth()

            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                ScreenHeader(
                    title = if (selectedCategory == "All") "Find professionals" else selectedCategory,
                    subtitle = "Near ${data.selectedLocation}",
                    onBack = onBack,
                    backTestTag = "search_back_button",
                    modifier = columnWidth.padding(horizontal = gutter - 4.dp)
                ) {
                    BuilderIconButton(
                        iconRes = R.drawable.ph_sliders_horizontal_regular,
                        contentDescription = if (filterCount > 0) "Filters, $filterCount on" else "Filters",
                        onClick = { showFilters = !showFilters },
                        tint = if (showFilters || filterCount > 0) colors.accent else colors.ink,
                        modifier = Modifier.testTag("search_filters_button")
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = gutter,
                        end = gutter,
                        top = 4.dp,
                        bottom = 24.dp + navBottom
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item(key = "controls") {
                        Column(columnWidth, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            BuilderTextField(
                                value = query,
                                onValueChange = { query = it },
                                label = "",
                                placeholder = "Name, area or job",
                                imeAction = ImeAction.Search,
                                leadingIconRes = R.drawable.ph_magnifying_glass_bold
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                searchCategories.forEach { category ->
                                    FilterToggle(
                                        text = category,
                                        selected = category == selectedCategory,
                                        onClick = { selectedCategory = category }
                                    )
                                }
                            }
                            Collapsible(expanded = showFilters) {
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterToggle(
                                        text = "Available today",
                                        selected = availableOnly,
                                        onClick = { availableOnly = !availableOnly },
                                        modifier = Modifier.testTag("filter_available_today")
                                    )
                                    FilterToggle(
                                        text = "Verified ID",
                                        selected = verifiedOnly,
                                        onClick = { verifiedOnly = !verifiedOnly },
                                        modifier = Modifier.testTag("filter_verified")
                                    )
                                    FilterToggle(
                                        text = "4.5+ rated",
                                        selected = minRating45,
                                        onClick = { minRating45 = !minRating45 },
                                        modifier = Modifier.testTag("filter_rating_45")
                                    )
                                }
                            }
                            SegmentedControl(
                                options = listOf(
                                    "Workers (${rankedWorkers.size})",
                                    "Agencies (${filteredAgencies.size})"
                                ),
                                selectedIndex = activeTab,
                                onSelect = { activeTab = it },
                                testTags = listOf("tab_workers", "tab_agencies")
                            )
                        }
                    }

                    val nothingNearby = if (activeTab == 0) radiusWorkers.isEmpty() else radiusAgencies.isEmpty()
                    val nothingMatches = if (activeTab == 0) rankedWorkers.isEmpty() else filteredAgencies.isEmpty()

                    if (nothingNearby) {
                        item(key = "coming_soon") {
                            Box(columnWidth) {
                                ComingSoonCard(
                                    title = s.comingSoonHeadline.replace(
                                        "{place}",
                                        data.selectedLocation.split(",").first().replaceFirstChar { it.uppercase() }
                                    ),
                                    body = s.comingSoonBody.replace("{place}", data.selectedLocation),
                                    onChangeLocation = onBack
                                )
                            }
                        }
                    } else if (nothingMatches) {
                        item(key = "empty") {
                            EmptyState(
                                iconRes = R.drawable.ph_user_duotone,
                                title = "No matches",
                                body = "Try another trade or clear your filters.",
                                actionLabel = "Reset filters",
                                onAction = clearFilters,
                                modifier = columnWidth
                            )
                        }
                    } else if (activeTab == 0) {
                        if (wide) {
                            items(rankedWorkers.chunked(2), key = { pair -> pair.joinToString("_") { it.worker.id } }) { pair ->
                                Row(columnWidth.animateItem(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    pair.forEach { workerCard(it, Modifier.weight(1f)) }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        } else {
                            items(rankedWorkers, key = { it.worker.id }) { ranked ->
                                workerCard(ranked, Modifier.fillMaxWidth().animateItem())
                            }
                        }
                    } else {
                        if (wide) {
                            items(filteredAgencies.chunked(2), key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
                                Row(columnWidth.animateItem(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    pair.forEach { agencyCard(it, Modifier.weight(1f)) }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        } else {
                            items(filteredAgencies, key = { it.id }) { agency ->
                                agencyCard(agency, columnWidth.animateItem())
                            }
                        }
                    }

                    if (activeTab == 0 && excludedWorkers.isNotEmpty()) {
                        item(key = "excluded") {
                            GlassSurface(
                                modifier = columnWidth
                                    .clickable { showExcluded = !showExcluded }
                                    .testTag("toggle_excluded_candidates"),
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                Column(Modifier.fillMaxWidth().animateContentSize()) {
                                    Text(
                                        text = "${excludedWorkers.size} hidden by your filters \u00b7 " +
                                            if (showExcluded) "Hide" else "See why",
                                        style = type.link,
                                        color = colors.accentText
                                    )
                                    if (showExcluded) {
                                        excludedWorkers.forEach { ex ->
                                            Spacer(Modifier.height(10.dp))
                                            Text("${ex.worker.name} (${ex.worker.category})", style = type.rowTitle, color = colors.ink)
                                            Text(ex.reason, style = type.label, color = colors.ink2)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    ratingTarget?.let { (targetType, targetId, targetName) ->
        RatingReviewSheet(
            targetName = targetName,
            reviews = data.ratingReviews.filter {
                it.targetType == targetType && it.targetId == targetId
            },
            isAuthenticated = data.authSession != null,
            onDismiss = { ratingTarget = null },
            onSubmit = { rating, feedback -> onAddRating(targetType, targetId, rating, feedback) },
            onRequestSignIn = { gate.requireSignIn("leave a rating") }
        )
    }
}

@Composable
private fun AgencySearchCard(
    agency: Agency,
    onOpenRating: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BuilderTheme.colors
    val type = BuilderTheme.type
    GlassSurface(modifier = modifier, contentPadding = PaddingValues(16.dp)) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarInitials(agency.name)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        agency.name,
                        style = type.title,
                        color = colors.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${agency.categories.firstOrNull() ?: "Agency"} \u00b7 ${agency.location}",
                        style = type.label,
                        color = colors.ink2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (agency.verified) Token("Verified", tint = colors.ok)
                Token("${agency.teamSizeBand} pros")
                Token(
                    "\u2605 ${agency.rating} (${agency.reviewsCount})",
                    tint = colors.accentText,
                    modifier = Modifier.clickable(onClickLabel = "Rate", onClick = onOpenRating)
                )
            }
            Text(
                agency.description,
                style = type.body,
                color = colors.ink2,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "Lead: ${agency.contactPersonName} \u00b7 Code ${agency.agencyCode}",
                style = type.caption,
                color = colors.ink2,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BuilderButton(
                    text = "Call team",
                    onClick = onCall,
                    modifier = Modifier.weight(1f),
                    iconRes = R.drawable.ph_phone_fill,
                    height = 46.dp
                )
                BuilderButton(
                    text = "WhatsApp",
                    onClick = onWhatsApp,
                    modifier = Modifier.weight(1f),
                    variant = ButtonVariant.Secondary,
                    iconRes = R.drawable.ph_whatsapp_logo_fill,
                    iconTint = colors.ok,
                    height = 46.dp
                )
            }
        }
    }
}
