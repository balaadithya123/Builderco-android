package com.balaadithya123.app1.ui.screens.customer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.remote.*
import com.balaadithya123.app1.data.seed.*
import com.balaadithya123.app1.ui.components.ComingSoonCard
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.components.LocalContactGate
import com.balaadithya123.app1.ui.components.WorkerDirectoryCard
import com.balaadithya123.app1.ui.components.RatingReviewSheet
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.theme.*

private val searchCategories = listOf(
    "All", "Electrician", "Plumber", "Cleaning", "Painting",
    "Carpenter", "AC Repair", "Mason", "Appliance Repair"
)

@OptIn(ExperimentalMaterial3Api::class)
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (selectedCategory == "All") "Find Professionals" else selectedCategory,
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                        Text(
                            text = "Near ${data.selectedLocation}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("search_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { showFilters = !showFilters },
                        modifier = Modifier.testTag("search_filters_button")
                    ) {
                        Text(
                            "Filters",
                            color = if (showFilters) MaterialTheme.colorScheme.onSurfaceVariant else BrandOrange,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isTablet = maxWidth >= 680.dp
            val maxContentWidth = 960.dp

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = if (isTablet) 24.dp else 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Search Box
                item(key = "search_box", contentType = "search_box") {
                    OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search name, skill, or area (e.g. MCB, leak)") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = BrandOrange,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth()
                        .testTag("search_query_input")
                )
            }

            // Category Pills
            item(key = "category_chips", contentType = "category_chips") {
                Row(
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    searchCategories.forEach { cat ->
                        val selected = selectedCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandOrange,
                                selectedLabelColor = OnAccentInk
                            ),
                            modifier = Modifier.testTag("search_cat_${cat.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }

            // Availability / Verified / Rating Toggles + Workers vs Agencies Switch
            item(key = "filter_bar", contentType = "filter_bar") {
                Column(
                    modifier = Modifier.widthIn(max = maxContentWidth).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (showFilters) Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = availableOnly,
                            onClick = { availableOnly = !availableOnly },
                            leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Available Today") },
                            modifier = Modifier.testTag("filter_available_today")
                        )
                        FilterChip(
                            selected = verifiedOnly,
                            onClick = { verifiedOnly = !verifiedOnly },
                            leadingIcon = { Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Verified ID") },
                            modifier = Modifier.testTag("filter_verified")
                        )
                        FilterChip(
                            selected = minRating45,
                            onClick = { minRating45 = !minRating45 },
                            leadingIcon = { Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("4.5+ Rated") },
                            modifier = Modifier.testTag("filter_rating_45")
                        )
                    }

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            modifier = Modifier.testTag("tab_workers")
                        ) {
                            Text("Workers (${rankedWorkers.size})")
                        }
                        SegmentedButton(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            modifier = Modifier.testTag("tab_agencies")
                        ) {
                            Text("Agencies (${filteredAgencies.size})")
                        }
                    }
                }
            }

            if (activeTab == 0 && rankedWorkers.isNotEmpty()) {
                item(key = "result_label", contentType = "result_label") {
                    Row(
                        modifier = Modifier
                            .widthIn(max = maxContentWidth)
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${rankedWorkers.size} pro${if (rankedWorkers.size == 1) "" else "s"} near you",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (activeTab == 0) {
                if (radiusWorkers.isEmpty()) {
                    item {
                        Box(modifier = Modifier.widthIn(max = maxContentWidth).fillMaxWidth()) {
                            ComingSoonCard(
                                title = s.comingSoonHeadline.replace(
                                    "{place}", data.selectedLocation.split(",").first().capitalize()
                                ),
                                body = s.comingSoonBody.replace("{place}", data.selectedLocation),
                                onChangeLocation = {}
                            )
                        }
                    }
                } else if (rankedWorkers.isEmpty()) {
                    item {
                        Box(modifier = Modifier.widthIn(max = maxContentWidth).fillMaxWidth()) {
                            EmptySearchNotice(
                                onClearFilters = {
                                    query = ""
                                    selectedCategory = "All"
                                    availableOnly = false
                                    verifiedOnly = false
                                    minRating45 = false
                                }
                            )
                        }
                    }
                } else if (isTablet) {
                    val workerPairs = rankedWorkers.chunked(2)
                    items(workerPairs, key = { pair -> pair.joinToString("_") { it.worker.id } }, contentType = { "worker_grid_row" }) { pair ->
                        Row(
                            modifier = Modifier.widthIn(max = maxContentWidth).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { ranked ->
                                RankedWorkerResultCard(
                                    ranked = ranked,
                                    onOpenProfile = { onOpenWorkerProfile(ranked.worker.id) },
                                    onCall = { IntentActions.dialWorker(context, ranked.worker.phone) },
                                    onWhatsApp = {
                                        IntentActions.openWhatsApp(
                                            context,
                                            ranked.worker.phone,
                                            "Hi ${ranked.worker.name}, I found you on Builderco for ${ranked.worker.category} work in ${data.selectedLocation}. Are you available?"
                                        )
                                    },
                                    saved = ranked.worker.id in savedIds,
                                    onToggleSave = { onToggleSaveWorker(ranked.worker.id) },
                                    onOpenRating = { ratingTarget = Triple("worker", ranked.worker.id, ranked.worker.name) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(rankedWorkers, key = { it.worker.id }, contentType = { "worker_card" }) { ranked ->
                        RankedWorkerResultCard(
                            ranked = ranked,
                            onOpenProfile = { onOpenWorkerProfile(ranked.worker.id) },
                            onCall = { IntentActions.dialWorker(context, ranked.worker.phone) },
                            onWhatsApp = {
                                IntentActions.openWhatsApp(
                                    context,
                                    ranked.worker.phone,
                                    "Hi ${ranked.worker.name}, I found you on Builderco for ${ranked.worker.category} work in ${data.selectedLocation}. Are you available?"
                                )
                            },
                            saved = ranked.worker.id in savedIds,
                            onToggleSave = { onToggleSaveWorker(ranked.worker.id) },
                            onOpenRating = { ratingTarget = Triple("worker", ranked.worker.id, ranked.worker.name) },
                            modifier = Modifier.widthIn(max = maxContentWidth)
                        )
                    }
                }

                if (excludedWorkers.isNotEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .widthIn(max = maxContentWidth)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { showExcluded = !showExcluded }
                                .testTag("toggle_excluded_candidates"),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Why ${excludedWorkers.size} other pro(s) were filtered out",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                    Icon(
                                        imageVector = if (showExcluded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "Toggle excluded reasons"
                                    )
                                }
                                AnimatedVisibility(visible = showExcluded) {
                                    Column(
                                        modifier = Modifier.padding(top = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        excludedWorkers.forEach { ex ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "${ex.worker.name} (${ex.worker.category})",
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 12.sp,
                                                    modifier = Modifier.weight(0.42f)
                                                )
                                                Text(
                                                    text = ex.reason,
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.weight(0.58f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (radiusAgencies.isEmpty()) {
                    item {
                        Box(modifier = Modifier.widthIn(max = maxContentWidth).fillMaxWidth()) {
                            ComingSoonCard(
                                title = s.comingSoonHeadline.replace(
                                    "{place}", data.selectedLocation.split(",").first().capitalize()
                                ),
                                body = s.comingSoonBody.replace("{place}", data.selectedLocation),
                                onChangeLocation = {}
                            )
                        }
                    }
                } else if (filteredAgencies.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.widthIn(max = maxContentWidth).fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = "No agencies match this category filter. Try switching to All.",
                                modifier = Modifier.padding(20.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else if (isTablet) {
                    val agencyPairs = filteredAgencies.chunked(2)
                    items(agencyPairs, key = { pair -> pair.joinToString("_") { it.id } }, contentType = { "agency_grid_row" }) { pair ->
                        Row(
                            modifier = Modifier.widthIn(max = maxContentWidth).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { agency ->
                                AgencySearchCard(
                                    agency = agency,
                                    onOpenRating = { ratingTarget = Triple("agency", agency.id, agency.name) },
                                    onCall = { IntentActions.dialWorker(context, agency.phone) },
                                    onWhatsApp = {
                                        IntentActions.openWhatsApp(
                                            context,
                                            agency.phone,
                                            "Hi ${agency.contactPersonName}, contacting ${agency.name} via Builderco regarding ${selectedCategory.takeIf { it != "All" } ?: "project"} work."
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(filteredAgencies, key = { it.id }, contentType = { "agency_card" }) { agency ->
                        AgencySearchCard(
                            agency = agency,
                            onOpenRating = { ratingTarget = Triple("agency", agency.id, agency.name) },
                            onCall = { IntentActions.dialWorker(context, agency.phone) },
                            onWhatsApp = {
                                IntentActions.openWhatsApp(
                                    context,
                                    agency.phone,
                                    "Hi ${agency.contactPersonName}, contacting ${agency.name} via Builderco regarding ${selectedCategory.takeIf { it != "All" } ?: "project"} work."
                                )
                            },
                            modifier = Modifier.widthIn(max = maxContentWidth)
                        )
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
private fun RankedWorkerResultCard(
    ranked: RankedWorker,
    onOpenProfile: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier,
    saved: Boolean = false,
    onToggleSave: (() -> Unit)? = null,
    onOpenRating: () -> Unit = {}
) {
    Column(modifier = modifier) {
        WorkerDirectoryCard(
            worker = ranked.worker,
            onOpen = onOpenProfile,
            onCall = onCall,
            onWhatsApp = onWhatsApp,
            highlight = ranked.reason,
            testTagPrefix = "search_worker_card",
            modifier = Modifier.fillMaxWidth(),
            saved = saved,
            onToggleSave = onToggleSave
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenRating)
                .padding(start = 8.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "★ ${"%.1f".format(ranked.worker.rating)} · ${ranked.worker.reviewsCount} reviews",
                color = BrandOrange,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
        }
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
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(agency.name, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    if (agency.verified) {
                        Icon(Icons.Rounded.Verified, contentDescription = "Verified Agency", tint = VerifiedEmerald, modifier = Modifier.size(16.dp))
                    }
                }
                Surface(color = BrandOrange.copy(alpha = 0.12f), shape = RoundedCornerShape(9.dp)) {
                    Text(
                        text = "${agency.teamSizeBand} pros",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandOrange,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }
            Text(agency.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenRating),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "★ ${"%.1f".format(agency.rating)} · ${agency.reviewsCount} reviews",
                    color = BrandOrange,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }
            Text(
                text = "Lead: ${agency.contactPersonName} • ${agency.location} • Code ${agency.agencyCode}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onCall,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Phone, contentDescription = "Call Agency", tint = BrandOrange)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call Team")
                }
                Button(
                    onClick = onWhatsApp,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen)
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp Agency", tint = OnAccentInk)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", color = OnAccentInk)
                }
            }
        }
    }
}

@Composable
private fun EmptySearchNotice(onClearFilters: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.SearchOff, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(36.dp))
            Text("No matching pros with these filters", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(
                "Check the excluded reasons below or reset filters to browse all verified professionals nearby.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onClearFilters,
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Reset Filters", color = OnAccentInk)
            }
        }
    }
}
