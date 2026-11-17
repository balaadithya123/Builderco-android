package com.balaadithya123.app1.ui.screens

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
import com.balaadithya123.app1.data.PersistedAppData
import com.balaadithya123.app1.data.SeedDirectory
import com.balaadithya123.app1.data.Worker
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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val s = LocalAppStrings.current
    val globalActions = LocalGlobalAssistantActions.current
    var searchInput by remember { mutableStateOf("") }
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

    val featuredPros = remember(data.workers, data.selectedLocation) {
        val locToken = data.selectedLocation.split(",").first().trim().lowercase()
        val sorted = data.workers.sortedWith(
            compareByDescending<Worker> { it.locality.lowercase().contains(locToken) }
                .thenByDescending { it.verified }
                .thenByDescending { it.availableToday }
                .thenByDescending { it.rating }
        )
        sorted.take(3)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(heroGradient),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item(key = "home_hero", contentType = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                HeroArchitecturalBackdrop(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(top = 48.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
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

                    Spacer(modifier = Modifier.height(26.dp))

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

                    Spacer(modifier = Modifier.height(22.dp))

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

                    Spacer(modifier = Modifier.height(14.dp))

                    VoiceCallLauncherBanner(
                        onStartVoiceCall = globalActions.onOpenVoiceAssistant
                    )
                }
            }
        }

        item(key = "home_categories", contentType = "categories") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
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

                val row1 = remember { listOf("Electrician", "Plumber", "Cleaning") }
                val row2 = remember { listOf("Painting", "Carpenter", "More") }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row1.forEach { title ->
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
                    row2.forEach { title ->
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

        item(key = "home_pros_header", contentType = "section_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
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

        items(featuredPros, key = { it.id }, contentType = { "worker_card" }) { worker ->
            FeaturedProfessionalCard(
                worker = worker,
                onClick = { onOpenWorkerProfile(worker.id) },
                onCallClick = { IntentActions.dialWorker(context, worker.phone) },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )
        }

        item(key = "home_trusted_banner", contentType = "banner") {
            Spacer(modifier = Modifier.height(10.dp))
            TrustedVerifiedBanner(
                onClick = onOpenTrustedPortal,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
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
