package com.balaadithya123.app1.ui.screens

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.*
import com.balaadithya123.app1.ui.components.*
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
    var selectedMaterialCategory by remember { mutableStateOf("All") }
    var showLocationSheet by remember { mutableStateOf(false) }
    var customLocation by remember { mutableStateOf(data.selectedLocation) }
    var gpsStatus by remember { mutableStateOf<String?>(null) }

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

    val isDark = MaterialTheme.colorScheme.background == DarkBackground
    val heroGradient = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(listOf(DarkBackground, DarkBackground))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFFDF8F4), Color(0xFFF9F1EB), LightBackground))
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(heroGradient)
    ) {
        val isTablet = maxWidth >= 680.dp
        val maxContentWidth = 960.dp

        val featuredPros = remember(data.workers, data.selectedLocation, isTablet) {
            val locToken = data.selectedLocation.split(",").first().trim().lowercase()
            val sorted = data.workers.sortedWith(
                compareByDescending<Worker> { it.locality.lowercase().contains(locToken) }
                    .thenByDescending { it.verified }
                    .thenByDescending { it.availableToday }
                    .thenByDescending { it.rating }
            )
            sorted.take(if (isTablet) 4 else 3)
        }

        val homeSuppliers = remember(data.suppliers, data.selectedLocation, selectedMaterialCategory, isTablet) {
            val locToken = data.selectedLocation.split(",").first().trim().lowercase()
            val filtered = MaterialsLogic.filterSuppliers(
                suppliers = data.suppliers,
                category = selectedMaterialCategory,
                place = "",
                pincode = ""
            )
            val sorted = filtered.sortedWith(
                compareByDescending<Supplier> {
                    "${it.area} ${it.city}".lowercase().contains(locToken)
                }.thenByDescending { it.rating }
            )
            sorted.take(if (isTablet) 4 else 3)
        }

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
                    HeroArchitecturalBackdrop(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(top = 48.dp)
                    )

                    Column(
                        modifier = Modifier
                            .widthIn(max = maxContentWidth)
                            .fillMaxWidth()
                            .padding(horizontal = if (isTablet) 28.dp else 20.dp)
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
                                shadowElevation = 3.dp,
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
                                        fontSize = 12.sp,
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
                                shadowElevation = 3.dp,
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

                    if (isTablet) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.1f)) {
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
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = s.heroSubtitle,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontSize = 15.sp,
                                    lineHeight = 21.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Box(modifier = Modifier.weight(0.9f)) {
                                VoiceCallLauncherBanner(
                                    onStartVoiceCall = globalActions.onOpenVoiceAssistant
                                )
                            }
                        }
                    } else {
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

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = s.heroSubtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 15.sp,
                            lineHeight = 21.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(30.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 8.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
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
                                        fontSize = 14.sp,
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
                                    .size(46.dp)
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
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (!isTablet) {
                        Spacer(modifier = Modifier.height(14.dp))
                        VoiceCallLauncherBanner(
                            onStartVoiceCall = globalActions.onOpenVoiceAssistant
                        )
                    }
                }
            }
        }

        item(key = "home_categories", contentType = "categories") {
            Column(
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxWidth()
                    .padding(horizontal = if (isTablet) 28.dp else 20.dp, vertical = 22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.exploreServices,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 19.sp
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
                            fontSize = 13.sp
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
                    listOf("Electrician", "Plumber", "Cleaning", "Painting", "Carpenter", "More")
                }

                if (isTablet) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        allCategories.forEach { title ->
                            ServiceCategoryTile(
                                title = title,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (title == "More") onOpenMoreServices()
                                    else onSearchSubmit("", title)
                                }
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        allCategories.take(3).forEach { title ->
                            ServiceCategoryTile(
                                title = title,
                                modifier = Modifier.weight(1f),
                                onClick = { onSearchSubmit("", title) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        allCategories.drop(3).forEach { title ->
                            ServiceCategoryTile(
                                title = title,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (title == "More") onOpenMoreServices()
                                    else onSearchSubmit("", title)
                                }
                            )
                        }
                    }
                }
            }
        }

        item(key = "home_pros_header", contentType = "section_header") {
            Row(
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxWidth()
                    .padding(horizontal = if (isTablet) 28.dp else 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.prosNearYou,
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 19.sp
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
                        fontSize = 13.sp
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

        if (isTablet) {
            val proPairs = featuredPros.chunked(2)
            items(proPairs, key = { pair -> pair.joinToString("_") { it.id } }, contentType = { "worker_grid_row" }) { pair ->
                Row(
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    pair.forEach { worker ->
                        FeaturedProfessionalCard(
                            worker = worker,
                            onClick = { onOpenWorkerProfile(worker.id) },
                            onCallClick = { IntentActions.dialWorker(context, worker.phone) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            items(featuredPros, key = { it.id }, contentType = { "worker_card" }) { worker ->
                FeaturedProfessionalCard(
                    worker = worker,
                    onClick = { onOpenWorkerProfile(worker.id) },
                    onCallClick = { IntentActions.dialWorker(context, worker.phone) },
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
        }

        item(key = "home_materials_header", contentType = "section_header") {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxWidth()
                    .padding(horizontal = if (isTablet) 28.dp else 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.materialsSectionTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontSize = 19.sp
                        )
                        Text(
                            text = s.materialsSectionSubtitle,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenMaterials(selectedMaterialCategory) }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .testTag("home_materials_see_all"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = s.seeAll,
                            color = BrandOrange,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = s.seeAll,
                            tint = BrandOrange,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Sand", "Cement", "Bricks & Blocks", "Steel").forEach { cat ->
                        val selected = selectedMaterialCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { selectedMaterialCategory = cat },
                            label = {
                                Text(
                                    text = cat,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandOrange,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("home_material_chip_${cat.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (isTablet) {
            val supplierPairs = homeSuppliers.chunked(2)
            items(supplierPairs, key = { pair -> "sup_" + pair.joinToString("_") { it.id } }, contentType = { "supplier_grid_row" }) { pair ->
                Row(
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    pair.forEach { supplier ->
                        HomeMaterialSupplierCard(
                            supplier = supplier,
                            onOpenDetails = { onOpenMaterials(supplier.category) },
                            onCallClick = { IntentActions.dialWorker(context, supplier.phone) },
                            onWhatsAppQuote = {
                                val firstItem = supplier.products.take(1).map { it to 1 }
                                val msg = MaterialsLogic.buildQuoteMessage(supplier, firstItem, "")
                                IntentActions.openWhatsApp(context, supplier.phone, msg)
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
            items(homeSuppliers, key = { "sup_${it.id}" }, contentType = { "supplier_card" }) { supplier ->
                HomeMaterialSupplierCard(
                    supplier = supplier,
                    onOpenDetails = { onOpenMaterials(supplier.category) },
                    onCallClick = { IntentActions.dialWorker(context, supplier.phone) },
                    onWhatsAppQuote = {
                        val firstItem = supplier.products.take(1).map { it to 1 }
                        val msg = MaterialsLogic.buildQuoteMessage(supplier, firstItem, "")
                        IntentActions.openWhatsApp(context, supplier.phone, msg)
                    },
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
        }

        item(key = "home_trusted_banner", contentType = "banner") {
            Spacer(modifier = Modifier.height(12.dp))
            TrustedVerifiedBanner(
                onClick = onOpenTrustedPortal,
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .padding(horizontal = if (isTablet) 28.dp else 20.dp)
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
                        Text(it, fontSize = 12.sp, color = BrandOrange)
                    }

                    OutlinedTextField(
                        value = customLocation,
                        onValueChange = { customLocation = it },
                        label = { Text("City or Neighborhood") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Popular Localities", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SeedDirectory.popularLocalities.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                pair.forEach { loc ->
                                    AssistChip(
                                        onClick = {
                                            onLocationSelected(loc)
                                            showLocationSheet = false
                                        },
                                        label = { Text(loc.split(",").first(), fontSize = 12.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onLocationSelected(customLocation)
                        showLocationSheet = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
                ) {
                    Text("Apply", color = Color.White)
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

@Composable
fun FeaturedProfessionalCard(
    worker: Worker,
    onClick: () -> Unit,
    onCallClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("featured_worker_card_${worker.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFFF3DEC9), Color(0xFFEBD0B5))))
                    .border(1.5.dp, Color(0xFFE6C8AE), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = worker.name.split(" ").take(2).mapNotNull { it.firstOrNull() }.joinToString(""),
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Color(0xFF27221E)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                val s = LocalAppStrings.current
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = worker.name,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (worker.verified) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Verified Professional",
                            tint = VerifiedBlue,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = StarAmber,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${worker.rating}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = " (${worker.reviewsCount} ${s.reviewsLabel}) • ${s.categoryLabel(worker.category)}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (worker.availableToday) VerifiedEmerald else Color.Gray)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (worker.availableToday) s.availableNow else s.checkSchedule,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(44.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onCallClick)
                    .testTag("quick_call_${worker.id}"),
                shape = CircleShape,
                color = BrandOrangeSoft
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = "Call ${worker.name}",
                        tint = BrandOrange,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeMaterialSupplierCard(
    supplier: Supplier,
    onOpenDetails: () -> Unit,
    onCallClick: () -> Unit,
    onWhatsAppQuote: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenDetails)
            .testTag("home_supplier_card_${supplier.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = BrandOrangeSoft
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.LocalShipping,
                                contentDescription = supplier.category,
                                tint = BrandOrange,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = supplier.name,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${supplier.area}, ${supplier.city} • ${supplier.deliveryRadiusKm} km delivery",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BrandOrangeSoft
                    ) {
                        Text(
                            text = supplier.category,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandOrange,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = StarAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${supplier.rating}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                supplier.products.take(2).forEach { prod ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = prod.name,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = prod.indicativePrice?.let { "${PassbookLogic.formatRupees(it)} / ${prod.unit}" } ?: "Quote",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandOrange
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCallClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.42f)
                        .height(48.dp)
                        .testTag("home_supplier_call_${supplier.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = "Call ${supplier.name}",
                        tint = BrandOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onWhatsAppQuote,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    modifier = Modifier
                        .weight(0.58f)
                        .height(48.dp)
                        .testTag("home_supplier_quote_${supplier.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Chat,
                        contentDescription = "WhatsApp Quote ${supplier.name}",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp Quote", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
    }
}

