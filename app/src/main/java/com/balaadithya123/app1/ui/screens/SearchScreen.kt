package com.balaadithya123.app1.ui.screens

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
import com.balaadithya123.app1.data.*
import com.balaadithya123.app1.ui.components.IntentActions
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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    var selectedCategory by remember(initialCategory) {
        mutableStateOf(if (initialCategory.isBlank()) "All" else initialCategory)
    }
    var availableOnly by remember { mutableStateOf(false) }
    var verifiedOnly by remember { mutableStateOf(false) }
    var minRating45 by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(0) } // 0 = Workers, 1 = Agencies
    var showExcluded by remember { mutableStateOf(false) }

    val (rankedWorkers, excludedWorkers) = remember(
        data.workers, query, data.selectedLocation, selectedCategory,
        availableOnly, verifiedOnly, minRating45
    ) {
        RankingLogic.rankWorkers(
            workers = data.workers,
            query = query,
            location = data.selectedLocation,
            category = if (selectedCategory == "All") "" else selectedCategory,
            availableOnly = availableOnly,
            verifiedOnly = verifiedOnly,
            minRating45 = minRating45
        )
    }

    val filteredAgencies = remember(data.agencies, query, selectedCategory, verifiedOnly) {
        val q = query.trim().lowercase()
        data.agencies.filter { ag ->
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
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                        Text(
                            text = "Near ${data.selectedLocation} • 0% Commission",
                            fontSize = 12.sp,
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
                        onClick = onOpenRateGuide,
                        modifier = Modifier.testTag("search_rate_guide_button")
                    ) {
                        Text("Rate Guide", color = BrandOrange, fontWeight = FontWeight.SemiBold)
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
                                selectedLabelColor = Color.White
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
                    Row(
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

            if (activeTab == 0) {
                if (rankedWorkers.isEmpty()) {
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
                if (filteredAgencies.isEmpty()) {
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
}

@Composable
private fun RankedWorkerResultCard(
    ranked: RankedWorker,
    onOpenProfile: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val w = ranked.worker
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenProfile)
            .testTag("search_worker_card_${w.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFFF3DEC9), Color(0xFFEBD0B5))))
                        .border(1.dp, Color(0xFFE6C8AE), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = w.name.split(" ").take(2).mapNotNull { it.firstOrNull() }.joinToString(""),
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF27221E)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = w.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (w.verified) {
                            Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = VerifiedBlue, modifier = Modifier.size(16.dp))
                        }
                    }
                    Text(
                        text = "${w.category} • ${w.locality} (${w.experienceYears} yrs)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = StarAmber, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("${w.rating} (${w.reviewsCount})", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                        Text(
                            text = "${PassbookLogic.formatRupees(w.dailyRate)}/day",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = BrandOrange
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 5-tier reason explanation pill
            Surface(
                color = BrandOrangeSoft.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(14.dp))
                    Text(
                        text = ranked.reason,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF8A2B0E)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCall,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("search_call_${w.id}"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Phone, contentDescription = "Call ${w.name}", tint = BrandOrange, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onWhatsApp,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("search_whatsapp_${w.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen)
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp ${w.name}", tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun AgencySearchCard(
    agency: Agency,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(agency.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (agency.verified) {
                        Icon(Icons.Rounded.Verified, contentDescription = "Verified Agency", tint = VerifiedBlue, modifier = Modifier.size(17.dp))
                    }
                }
                Surface(color = BrandOrangeSoft, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = "${agency.teamSizeBand} pros",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandOrange,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text(agency.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp Agency", tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", color = Color.White)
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
                Text("Reset Filters", color = Color.White)
            }
        }
    }
}
