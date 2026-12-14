package com.balaadithya123.app1.ui.screens.customer

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.text.TextStyle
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
        // Landscape tablets get a wider single column and a two-up pro grid;
        // phone landscape (~800dp wide) stays on the phone layout.
        val isLandscapeTablet = maxWidth >= 900.dp && maxWidth > maxHeight
        val contentMaxWidth = if (isLandscapeTablet) BcLandscapeMaxWidth else BcContentMaxWidth
        val sidePad = if (isTablet) 0.dp else BcSpace.gutter

        val featuredPros = remember(data.workers, data.selectedLocation, isTablet) {
            // Hard 60 km service-radius filter; unknown localities fall back to a token match.
            val ranged = LocationFilter.filterWorkers(data.workers, data.selectedLocation)
            val sorted = ranged.map { it.item }.sortedWith(
                compareByDescending<Worker> { it.verified }
                    .thenByDescending { it.availableToday }
                    .thenByDescending { it.rating }
            )
            sorted.take(if (isTablet) 4 else 3)
        }

        val landscapeProRows = remember(featuredPros) { featuredPros.chunked(2) }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item(key = "home_hero", contentType = "hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = contentMaxWidth)
                            .fillMaxWidth()
                            .padding(horizontal = sidePad)
                    ) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BuildercoBrandLogo(
                            modifier = Modifier.clickable { }
                        )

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
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .clickable {
                                        customLocation = data.selectedLocation
                                        gpsStatus = null
                                        showLocationSheet = true
                                    }
                                    .testTag("location_picker_pill"),
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 0.dp,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = "Selected locality",
                                        tint = BrandOrange,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = data.selectedLocation.split(",").first(),
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Change area",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }

                            val session = data.authSession
                            Surface(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenProfileHub)
                                    .testTag("profile_avatar_button"),
                                shape = CircleShape,
                                color = if (session != null) BrandOrangeSoft else MaterialTheme.colorScheme.surface,
                                shadowElevation = 0.dp,
                                border = BorderStroke(
                                    1.dp,
                                    if (session != null) BrandOrange.copy(alpha = 0.6f)
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (session != null && session.name.isNotBlank()) {
                                        Text(
                                            text = session.name.first().uppercase(),
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = BrandOrange
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = "Sign In or Account Hub",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(if (isTablet) 20.dp else 26.dp))

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = s.heroLine1,
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = s.heroLine2,
                            style = MaterialTheme.typography.displayLarge,
                            color = BrandOrange
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = s.heroSubtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.widthIn(max = 520.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (isLandscapeTablet) Modifier.widthIn(max = 620.dp) else Modifier)
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 0.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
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
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchInput.isEmpty()) {
                                    Text(
                                        text = s.searchPlaceholder,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                        fontSize = 15.sp,
                                        fontFamily = InterFontFamily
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
                                modifier = Modifier.testTag("home_search_voice_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = s.startVoiceCall,
                                    tint = BrandOrange,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable { onSearchSubmit(searchInput, "") }
                                    .testTag("home_search_submit_button"),
                                shape = CircleShape,
                                color = BrandOrange
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Search services",
                                        tint = OnAccentInk,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "home_categories", contentType = "categories") {
            Column(
                modifier = Modifier
                    .widthIn(max = contentMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = sidePad, vertical = 22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.exploreServices,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 20.sp
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSearchSubmit("", "") }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .testTag("explore_view_all"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = s.viewAll,
                            color = BrandOrange,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = s.viewAll,
                            tint = BrandOrange,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                val allCategories = remember {
                    listOf("Electrician", "Plumber", "Cleaning", "Painting", "Carpenter", "Materials", "More")
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allCategories.forEach { title ->
                        ServiceCategoryTile(
                            title = title,
                            onClick = {
                                when (title) {
                                    "More" -> onOpenMoreServices()
                                    "Materials" -> onOpenMaterials("All")
                                    else -> onSearchSubmit("", title)
                                }
                            }
                        )
                    }
                }
            }
        }

        if (!isLandscapeTablet) {
            item(key = "home_materials_entry", contentType = "materials_entry") {
                BcMaterialsEntryCard(
                    onClick = { onOpenMaterials("All") },
                    modifier = Modifier
                        .widthIn(max = BcContentMaxWidth)
                        .padding(horizontal = sidePad)
                )
            }
        }

        if (featuredPros.isEmpty()) {
            item(key = "home_coming_soon", contentType = "empty_state") {
                ComingSoonCard(
                    title = "We're growing in ${data.selectedLocation.split(",").first().capitalize()} 🌱",
                    body = "No verified professionals listed within 60 km of ${data.selectedLocation} yet. We're onboarding pros nearby, so please check back soon — or choose a nearby area.",
                    onChangeLocation = {
                        customLocation = data.selectedLocation
                        showLocationSheet = true
                    },
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        } else {
            item(key = "home_pros_header", contentType = "section_header") {
                Row(
                    modifier = Modifier
                        .widthIn(max = contentMaxWidth)
                        .fillMaxWidth()
                        .padding(horizontal = sidePad),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.prosNearYou,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 20.sp
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSearchSubmit("", "") }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .testTag("pros_see_all"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = s.seeAll,
                            color = BrandOrange,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = s.seeAll,
                            tint = BrandOrange,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (isLandscapeTablet) {
                items(
                    items = landscapeProRows,
                    key = { row -> row.joinToString("|") { it.id } },
                    contentType = { "worker_pair" }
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
                            BcWorkerRow(
                                worker = worker,
                                onOpen = { onOpenWorkerProfile(worker.id) },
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
                                    .fillMaxHeight()
                            )
                        }
                        if (row.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(featuredPros, key = { it.id }, contentType = { "worker_card" }) { worker ->
                    BcWorkerRow(
                        worker = worker,
                        onOpen = { onOpenWorkerProfile(worker.id) },
                        onCall = { IntentActions.dialWorker(context, worker.phone) },
                        onWhatsApp = {
                            IntentActions.openWhatsApp(
                                context,
                                worker.phone,
                                "Hi ${worker.name}, I found you on Builderco. Are you available for ${worker.category} work?"
                            )
                        },
                        modifier = Modifier
                            .widthIn(max = BcContentMaxWidth)
                            .fillMaxWidth()
                            .padding(horizontal = sidePad, vertical = 6.dp)
                    )
                }
            }
        }

        if (isLandscapeTablet) {
            item(key = "home_materials_entry", contentType = "materials_entry") {
                BcMaterialsEntryCard(
                    onClick = { onOpenMaterials("All") },
                    modifier = Modifier
                        .widthIn(max = BcContentMaxWidth)
                        .padding(horizontal = sidePad, vertical = 10.dp)
                )
            }
        }

        item(key = "home_trusted_banner", contentType = "banner") {
            Spacer(modifier = Modifier.height(12.dp))
            TrustedVerifiedBanner(
                onClick = onOpenTrustedPortal,
                modifier = Modifier
                    .widthIn(max = BcContentMaxWidth)
                    .padding(horizontal = if (isTablet) 0.dp else BcSpace.gutter)
            )
        }
    }
    }

    if (showLocationSheet) {
        AlertDialog(
            onDismissRequest = { showLocationSheet = false },
            title = { Text("Select Area / Locality", fontWeight = FontWeight.Bold) },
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
                        Text("Use Current GPS Location")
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
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (locationQuery.isBlank()) {
                        Text(
                            text = "Popular Localities",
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
                                        text = " · ",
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
                    Text("Apply", color = OnAccentInk)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocationSheet = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
