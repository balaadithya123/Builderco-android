package com.balaadithya123.app1.ui.screens.customer

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.remote.*
import com.balaadithya123.app1.data.seed.*
import com.balaadithya123.app1.ui.components.*
import com.balaadithya123.app1.ui.components.design.*
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.i18n.LocalGlobalAssistantActions
import com.balaadithya123.app1.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    data: PersistedAppData,
    onLocationSelected: (String) -> Unit,
    onSearchSubmit: (query: String, category: String) -> Unit,
    onOpenWorkerProfile: (String) -> Unit,
    onOpenProfileHub: () -> Unit,
    onOpenTrustedPortal: () -> Unit,
    onOpenMoreServices: () -> Unit,
    onOpenMaterials: (String) -> Unit = {},
    onToggleSaveWorker: (String) -> Unit = {},
    onOpenFilters: (query: String) -> Unit = { onSearchSubmit(it, "") },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val s = LocalAppStrings.current
    val globalActions = LocalGlobalAssistantActions.current
    var searchInput by remember { mutableStateOf("") }
    var showLocationSheet by remember { mutableStateOf(false) }
    var customLocation by remember { mutableStateOf(data.selectedLocation) }
    var locationQuery by remember { mutableStateOf("") }
    var gpsStatus by remember { mutableStateOf<String?>(null) }
    var proSort by remember { mutableStateOf(0) }
    val listState = rememberLazyListState()
    val locationSuggestions = remember(locationQuery) {
        LocationDirectory.search(locationQuery)
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (granted) {
            scope.launch {
                val detected = IntentActions.detectLocalityFromGps(context)
                if (!detected.isNullOrBlank()) {
                    customLocation = detected
                    onLocationSelected(detected)
                    gpsStatus = "Detected: $detected"
                    showLocationSheet = false
                } else {
                    gpsStatus = "GPS unavailable — choose a locality below."
                }
            }
        } else {
            gpsStatus = "Location permission denied. Pick a locality below."
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isTablet = maxWidth >= 680.dp
        // Landscape tablets get a wider canvas and a two-up pro grid; phone
        // landscape (~800dp wide) keeps the phone layout.
        val isLandscapeTablet = maxWidth >= 900.dp && maxWidth > maxHeight
        val contentMaxWidth = if (isLandscapeTablet) BcLandscapeMaxWidth else BcContentMaxWidth
        val sidePad = if (isTablet) 24.dp else 20.dp
        val compactHeader = maxWidth < 372.dp
        val locationMaxWidth = if (compactHeader) 96.dp else 118.dp

        val savedIds = remember(data.savedWorkers) {
            data.savedWorkers.map { it.workerId }.toSet()
        }

        val nearbyPros = remember(data.workers, data.selectedLocation) {
            // Hard 60 km service-radius filter; unknown localities fall back to
            // a locality token match inside LocationFilter.
            LocationFilter.filterWorkers(data.workers, data.selectedLocation).map { it.item }
        }

        val sortedPros = remember(nearbyPros, proSort) {
            when (proSort) {
                1 -> nearbyPros.sortedBy { it.distanceKm }
                2 -> nearbyPros.sortedBy { it.dailyRate }
                else -> nearbyPros.sortedWith(
                    compareByDescending<Worker> { it.rating }
                        .thenByDescending { it.reviewsCount }
                        .thenByDescending { it.verified }
                )
            }
        }

        val visiblePros = remember(sortedPros, isTablet) {
            sortedPros.take(if (isTablet) 6 else 3)
        }
        val proRows = remember(visiblePros, isTablet) {
            visiblePros.chunked(if (isTablet) 2 else 1)
        }

        val serviceGrid = remember {
            listOf(
                "Electrician" to "Electrician",
                "Plumber" to "Plumber",
                "Cleaning" to "Cleaning",
                "Painting" to "Painting",
                "Carpenter" to "Carpenter",
                "Mason" to "Mason",
                "AC Repair" to "AC Repair",
                "All services" to ""
            )
        }

        val materialGrid = remember {
            listOf(
                "Cement" to "Cement",
                "Tiles" to "Tiles",
                "Paint" to "Paint",
                "Electrical" to "Electrical"
            )
        }

        // Banner "Find a pro" scrolls to the professionals section (5th item).
        val proSectionIndex = 5

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item(key = "home_header", contentType = "header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = contentMaxWidth)
                            .fillMaxWidth()
                            .padding(horizontal = sidePad, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BuildercoBrandLogo(showWordmark = !compactHeader)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LanguagePickerChip(
                                currentLanguage = s.language,
                                onClick = globalActions.onOpenLanguagePicker,
                                compact = true
                            )

                            Surface(
                                modifier = Modifier
                                    .widthIn(max = locationMaxWidth)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable {
                                        customLocation = data.selectedLocation
                                        gpsStatus = null
                                        showLocationSheet = true
                                    }
                                    .testTag("location_picker_pill"),
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 0.dp,
                                border = BorderStroke(1.dp, LightBorderStrong)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = "Selected locality",
                                        tint = BrandOrange,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = data.selectedLocation.split(",").first(),
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Change area",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            val session = data.authSession
                            Surface(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenProfileHub)
                                    .testTag("profile_avatar_button"),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 0.dp,
                                border = BorderStroke(1.dp, LightBorderStrong)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (session != null && session.name.isNotBlank()) {
                                        Text(
                                            text = session.name.first().uppercase(),
                                            fontFamily = DisplayFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = BrandOrange
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = "Sign In or Account Hub",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "home_hero", contentType = "hero") {
                Column(
                    modifier = Modifier
                        .widthIn(max = contentMaxWidth)
                        .fillMaxWidth()
                        .padding(horizontal = sidePad, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                pushStyle(
                                    SpanStyle(color = MaterialTheme.colorScheme.onBackground)
                                )
                                append(s.heroLine1)
                                append("\n")
                                pop()
                                pushStyle(SpanStyle(color = BrandOrange))
                                append(s.heroLine2)
                                pop()
                            },
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 36.sp,
                            lineHeight = 38.sp,
                            letterSpacing = (-1.08).sp
                        )
                        Text(
                            text = s.heroSubtitle,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.widthIn(max = 300.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 0.dp,
                            border = BorderStroke(1.5.dp, LightOutlineStrong)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 18.dp, end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchInput.isEmpty()) {
                                        Text(
                                            text = s.searchPlaceholder,
                                            color = LightTextMuted,
                                            fontSize = 16.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = searchInput,
                                        onValueChange = { searchInput = it },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 16.sp,
                                            fontFamily = BodyFontFamily
                                        ),
                                        cursorBrush = SolidColor(BrandOrange),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                        keyboardActions = KeyboardActions(
                                            onSearch = { onSearchSubmit(searchInput, "") }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("home_search_input")
                                    )
                                }
                                IconButton(
                                    onClick = globalActions.onOpenVoiceAssistant,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("home_search_voice_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Mic,
                                        contentDescription = s.startVoiceCall,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onOpenFilters(searchInput) }
                                .testTag("home_search_submit_button"),
                            shape = RoundedCornerShape(20.dp),
                            color = BrandOrange,
                            shadowElevation = 0.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Filters",
                                    tint = OnAccentInk,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            item(key = "home_services", contentType = "services") {
                Column(
                    modifier = Modifier
                        .widthIn(max = contentMaxWidth)
                        .fillMaxWidth()
                        .padding(horizontal = sidePad, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    BcSectionHeading(
                        title = s.exploreServices,
                        actionLabel = s.viewAll,
                        actionTestTag = "explore_view_all",
                        onAction = { onSearchSubmit("", "") }
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        serviceGrid.chunked(4).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { (label, category) ->
                                    val isAll = category.isEmpty()
                                    BcCategoryTile(
                                        category = if (isAll) "All services" else category,
                                        label = if (isAll) s.allServices else s.categoryLabel(label),
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            if (isAll) onOpenMoreServices()
                                            else onSearchSubmit("", category)
                                        }
                                    )
                                }
                                repeat(4 - row.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            item(key = "home_banner", contentType = "banner") {
                BcSameDayBanner(
                    onFindPro = {
                        scope.launch { listState.animateScrollToItem(proSectionIndex) }
                    },
                    title = s.fixItTodayTitle,
                    body = s.fixItTodayBody,
                    actionLabel = s.findAPro,
                    modifier = Modifier
                        .widthIn(max = contentMaxWidth)
                        .padding(horizontal = sidePad, vertical = 14.dp)
                )
            }

            item(key = "home_materials", contentType = "materials") {
                Column(
                    modifier = Modifier
                        .widthIn(max = contentMaxWidth)
                        .fillMaxWidth()
                        .padding(horizontal = sidePad, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    BcSectionHeading(
                        title = s.materialsSuppliersTitle,
                        subtitle = s.materialsSuppliersSubtitle,
                        actionLabel = s.seeAll,
                        actionTestTag = "materials_see_all",
                        onAction = { onOpenMaterials("All") }
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        materialGrid.chunked(2).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                row.forEach { (label, kind) ->
                                    BcMaterialTile(
                                        label = label,
                                        kind = kind,
                                        onClick = { onOpenMaterials(kind) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item(key = "home_pros_header", contentType = "section_header") {
                Column(
                    modifier = Modifier
                        .widthIn(max = contentMaxWidth)
                        .fillMaxWidth()
                        .padding(start = sidePad, end = sidePad, top = 18.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    BcSectionHeading(
                        title = s.prosNearYou,
                        actionLabel = s.seeAll,
                        actionTestTag = "pros_see_all",
                        onAction = { onSearchSubmit("", "") }
                    )
                    if (nearbyPros.isNotEmpty()) {
                        BcSortTabs(
                            labels = listOf(s.sortTopRated, s.sortNearest, s.sortLowestPrice),
                            selectedIndex = proSort,
                            onSelect = { proSort = it }
                        )
                    }
                }
            }

            if (visiblePros.isEmpty()) {
                item(key = "home_coming_soon", contentType = "empty_state") {
                    ComingSoonCard(
                        title = "We're growing in ${data.selectedLocation.split(",").first().replaceFirstChar { it.uppercase() }} 🌱",
                        body = "No verified professionals listed within 60 km of ${data.selectedLocation} yet. We're onboarding pros nearby, so please check back soon — or choose a nearby area.",
                        onChangeLocation = {
                            customLocation = data.selectedLocation
                            showLocationSheet = true
                        },
                        modifier = Modifier
                            .widthIn(max = contentMaxWidth)
                            .padding(horizontal = sidePad, vertical = 12.dp)
                    )
                }
            } else {
                items(
                    items = proRows,
                    key = { row -> row.joinToString("|") { it.id } },
                    contentType = { if (isTablet) "worker_pair" else "worker_card" }
                ) { row ->
                    Row(
                        modifier = Modifier
                            .widthIn(max = contentMaxWidth)
                            .fillMaxWidth()
                            .padding(horizontal = sidePad, vertical = 6.dp)
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { worker ->
                            BcProCard(
                                worker = worker,
                                saved = worker.id in savedIds,
                                onOpen = { onOpenWorkerProfile(worker.id) },
                                onToggleSave = { onToggleSaveWorker(worker.id) },
                                onCall = { IntentActions.dialWorker(context, worker.phone) },
                                onWhatsApp = {
                                    IntentActions.openWhatsApp(
                                        context,
                                        worker.phone,
                                        "Hi ${worker.name}, I found you on Builderco. Are you available for ${worker.category} work?"
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                testTagPrefix = "pro_card"
                            )
                        }
                        if (row.size == 1 && isTablet) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item(key = "home_trusted_banner", contentType = "banner") {
                Column(
                    modifier = Modifier
                        .widthIn(max = contentMaxWidth)
                        .fillMaxWidth()
                        .padding(horizontal = sidePad, vertical = 14.dp)
                ) {
                    TrustedVerifiedBanner(onClick = onOpenTrustedPortal)
                }
            }
        }
    }

    if (showLocationSheet) {
        AlertDialog(
            onDismissRequest = { showLocationSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = BcCardShape,
            title = { Text(s.selectAreaTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            locationPermLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("detect_gps_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = BrandOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.useGpsLocation)
                    }

                    gpsStatus?.let {
                        Text(it, fontSize = 14.sp, color = BrandOrange)
                    }

                    OutlinedTextField(
                        value = locationQuery,
                        onValueChange = { locationQuery = it },
                        label = { Text("City or Neighborhood") },
                        placeholder = { Text("Type a locality…") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (locationQuery.isBlank()) {
                        Text(
                            text = s.popularLocalities,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            SeedDirectory.popularLocalities.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    pair.forEach { loc ->
                                        AssistChip(
                                            onClick = {
                                                locationQuery = loc
                                                customLocation = loc
                                                onLocationSelected(loc)
                                                showLocationSheet = false
                                            },
                                            label = { Text(loc.split(",").first(), fontSize = 14.sp) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "Suggestions",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            locationSuggestions.forEach { place ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(PaddingValues(vertical = 8.dp, horizontal = 4.dp))
                                        .clickable {
                                            val label = "${place.name}, ${place.region}"
                                            locationQuery = label
                                            customLocation = label
                                            onLocationSelected(label)
                                            showLocationSheet = false
                                        }
                                ) {
                                    Text(
                                        text = place.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = " \u00B7 ",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = place.region,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (locationSuggestions.isEmpty()) {
                                Text(
                                    text = "No matching locality — try a nearby city",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val next = locationQuery.ifBlank { customLocation }
                        customLocation = next
                        locationQuery = next
                        onLocationSelected(next)
                        showLocationSheet = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
                ) {
                    Text(s.applyLabel, color = OnAccentInk)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocationSheet = false }) {
                    Text(s.cancelLabel)
                }
            }
        )
    }
}
