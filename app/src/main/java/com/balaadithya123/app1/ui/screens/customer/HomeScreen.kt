package com.balaadithya123.app1.ui.screens.customer

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.balaadithya123.app1.R
import com.balaadithya123.app1.data.local.PersistedAppData
import com.balaadithya123.app1.data.model.JobStatus
import com.balaadithya123.app1.data.model.Worker
import com.balaadithya123.app1.data.seed.SeedDirectory
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.design.BookingCard
import com.balaadithya123.app1.ui.design.BuilderBackground
import com.balaadithya123.app1.ui.design.BuilderIconButton
import com.balaadithya123.app1.ui.design.BuilderLogo
import com.balaadithya123.app1.ui.design.BuilderTile
import com.balaadithya123.app1.ui.design.CategoryTab
import com.balaadithya123.app1.ui.design.GlassSurface
import com.balaadithya123.app1.ui.design.MaterialCard
import com.balaadithya123.app1.ui.design.ProCard
import com.balaadithya123.app1.ui.design.PromoCard
import com.balaadithya123.app1.ui.design.SectionHeader
import com.balaadithya123.app1.ui.design.entrance
import com.balaadithya123.app1.ui.design.pressScale
import com.balaadithya123.app1.ui.theme.BuilderTheme
import java.time.LocalDate

private data class CategoryDef(val labelRes: Int, val iconRes: Int, val query: String)

private val homeCategories = listOf(
    CategoryDef(R.string.cat_all, R.drawable.ph_squares_four_duotone, ""),
    CategoryDef(R.string.cat_electrician, R.drawable.ph_lightning_duotone, "Electrician"),
    CategoryDef(R.string.cat_plumber, R.drawable.ph_wrench_duotone, "Plumber"),
    CategoryDef(R.string.cat_cleaning, R.drawable.ph_broom_duotone, "Cleaning"),
    CategoryDef(R.string.cat_painting, R.drawable.ph_paint_roller_duotone, "Painting"),
    CategoryDef(R.string.cat_carpenter, R.drawable.ph_hammer_duotone, "Carpenter"),
    CategoryDef(R.string.cat_mason, R.drawable.ph_wall_duotone, "Mason"),
    CategoryDef(R.string.cat_ac_repair, R.drawable.ph_fan_duotone, "AC Repair")
)

private fun materialIcon(category: String): Int = when (category.lowercase()) {
    "cement" -> R.drawable.ph_cube_duotone
    "paint" -> R.drawable.ph_paint_bucket_duotone
    "steel" -> R.drawable.ph_plug_duotone
    else -> R.drawable.ph_pipe_duotone
}

@Composable
fun HomeScreen(
    data: PersistedAppData,
    onLocationSelected: (String) -> Unit,
    onSearchSubmit: (query: String, category: String) -> Unit,
    onOpenWorkerProfile: (String) -> Unit,
    onOpenProfileHub: () -> Unit,
    onOpenMaterials: (String) -> Unit = {},
    onToggleSaveWorker: (String) -> Unit = {},
    onOpenFilters: (query: String) -> Unit = { onSearchSubmit(it, "") },
    modifier: Modifier = Modifier
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val type = BuilderTheme.type
    val shapes = BuilderTheme.shapes
    val motion = BuilderTheme.motion
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf(0) }
    var showLocationDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val lifecycle = LocalLifecycleOwner.current.lifecycle.currentStateAsState().value
    val reduced = BuilderTheme.reducedMotion

    val activeBooking = remember(data.jobSlips) {
        val today = LocalDate.now().toString()
        data.jobSlips.firstOrNull { it.status == JobStatus.CONFIRMED && it.jobDate == today }
    }
    val savedIds = remember(data.savedWorkers) { data.savedWorkers.map { it.workerId }.toSet() }
    val topRated = remember(data.workers) { data.workers.sortedByDescending { it.rating } }
    val materialGroups = remember(data.suppliers) {
        data.suppliers.groupBy { it.category }.map { (category, list) -> category to list.size }
    }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val columnContentWidth =
        (minOf(screenWidth, dimens.contentMaxWidth) - dimens.gutter * 2).coerceAtLeast(0.dp)
    val proCardWidth = minOf(dimens.proCardMax, columnContentWidth * dimens.proCardFraction)
    val materialCardWidth = (columnContentWidth * dimens.materialFraction)
        .coerceIn(dimens.materialCardMin, dimens.materialCardMax)
    val homeStagger = motion.homeEntranceStaggerMs

    BuilderBackground(modifier = modifier) {
        if (data.workers.isEmpty()) {
            HomeSkeleton()
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = dimens.gutter + statusTop,
                    bottom = dimens.navBarHeight + dimens.navBottomInset + navInset + dimens.navExtraPadding
                )
            ) {
                item(key = "header", contentType = "header") {
                    HomeBlock(Modifier.entrance(0, homeStagger)) {
                        HomeHeader(
                            city = data.selectedLocation,
                            onOpenLocation = { showLocationDialog = true },
                            onSearch = { onOpenFilters("") }
                        )
                    }
                }
                item(key = "categories", contentType = "categories") {
                    HomeBlock(Modifier.entrance(1, homeStagger)) {
                        Spacer(Modifier.height(dimens.blockGap))
                        LazyRow(
                            state = rememberLazyListState(),
                            horizontalArrangement = Arrangement.spacedBy(dimens.categoryGap)
                        ) {
                            itemsIndexed(
                                homeCategories,
                                key = { _, item -> item.labelRes },
                                contentType = { _, _ -> "category" }
                            ) { index, category ->
                                CategoryTab(
                                    label = stringResource(category.labelRes),
                                    iconRes = category.iconRes,
                                    selected = index == selectedCategory,
                                    onClick = {
                                        selectedCategory = index
                                        onSearchSubmit("", category.query)
                                    }
                                )
                            }
                        }
                    }
                }
                item(key = "promo", contentType = "promo") {
                    HomeBlock(Modifier.entrance(2, homeStagger)) {
                        Spacer(Modifier.height(dimens.blockGap))
                        PromoCard(onFindPro = { onSearchSubmit("", "") })
                    }
                }
                if (activeBooking != null) {
                    item(key = "booking", contentType = "booking") {
                        HomeBlock(Modifier.entrance(3, homeStagger)) {
                            Spacer(Modifier.height(dimens.sectionGap))
                            SectionHeader(title = stringResource(R.string.your_booking))
                            Spacer(Modifier.height(dimens.carouselGap))
                            val worker = data.workers.firstOrNull { it.id == activeBooking.workerId }
                            BookingCard(
                                name = activeBooking.workerName,
                                role = activeBooking.workerCategory,
                                time = activeBooking.jobDate,
                                etaMinutes = worker?.replyMinutes ?: 12,
                                verified = worker?.verified ?: true,
                                onClick = { onOpenWorkerProfile(activeBooking.workerId) }
                            )
                        }
                    }
                }
                item(key = "materials-header", contentType = "header") {
                    val headerModifier =
                        if (activeBooking == null) Modifier.entrance(3, homeStagger) else Modifier
                    HomeBlock(headerModifier) {
                        Spacer(Modifier.height(dimens.sectionGap))
                        SectionHeader(
                            title = stringResource(R.string.materials_header),
                            actionLabel = stringResource(R.string.view_all),
                            onAction = { onOpenMaterials("All") }
                        )
                    }
                }
                item(key = "materials", contentType = "materials") {
                    HomeBlock {
                        LazyRow(
                            state = rememberLazyListState(),
                            horizontalArrangement = Arrangement.spacedBy(dimens.carouselGap)
                        ) {
                            items(
                                materialGroups,
                                key = { it.first },
                                contentType = { "material" }
                            ) { (category, count) ->
                                MaterialCard(
                                    title = category,
                                    supplierCount = count,
                                    iconRes = materialIcon(category),
                                    onClick = { onOpenMaterials(category) },
                                    modifier = Modifier.width(materialCardWidth)
                                )
                            }
                        }
                    }
                }
                item(key = "top-header", contentType = "header") {
                    HomeBlock {
                        Spacer(Modifier.height(dimens.sectionGap))
                        SectionHeader(
                            title = stringResource(R.string.top_rated_header),
                            actionLabel = stringResource(R.string.view_all),
                            onAction = { onSearchSubmit("", "") }
                        )
                    }
                }
                item(key = "top-rated", contentType = "pros") {
                    HomeBlock {
                        LazyRow(
                            state = rememberLazyListState(),
                            horizontalArrangement = Arrangement.spacedBy(dimens.carouselGap)
                        ) {
                            items(topRated, key = { it.id }, contentType = { "pro" }) { worker ->
                                val greeting = stringResource(R.string.whatsapp_greeting, worker.name)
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
                                    onCall = { IntentActions.dialWorker(context, worker.phone) },
                                    onWhatsApp = {
                                        IntentActions.openWhatsApp(
                                            context,
                                            worker.phone,
                                            greeting
                                        )
                                    },
                                    modifier = Modifier.width(proCardWidth)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLocationDialog) {
        AlertDialog(
            onDismissRequest = { showLocationDialog = false },
            title = { Text(stringResource(R.string.choose_location), style = type.title, color = colors.ink) },
            text = {
                Column {
                    SeedDirectory.popularLocalities.forEach { locality ->
                        Text(
                            text = locality,
                            style = type.body,
                            color = colors.ink,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = dimens.touch)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    showLocationDialog = false
                                    onLocationSelected(locality)
                                }
                                .padding(vertical = dimens.carouselGap)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLocationDialog = false }) {
                    Text(stringResource(android.R.string.cancel), style = type.link, color = colors.accentText)
                }
            },
            containerColor = colors.bgTop
        )
    }
}

@Composable
private fun HomeBlock(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val dimens = BuilderTheme.dimens
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = dimens.contentMaxWidth)
                .fillMaxWidth()
                .padding(horizontal = dimens.gutter)
                .then(modifier),
            content = content
        )
    }
}

@Composable
private fun HomeHeader(
    city: String,
    onOpenLocation: () -> Unit,
    onSearch: () -> Unit
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val type = BuilderTheme.type
    val shapes = BuilderTheme.shapes
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Narrow rule (spec 6.6): below the 340dp screen breakpoint, or when a
        // large system font would push the search button off the row.
        val screenWidth = maxWidth + dimens.gutter * 2
        val narrow = screenWidth < dimens.narrowHeaderBreakpoint ||
            LocalDensity.current.fontScale >= dimens.narrowHeaderFontScale
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = dimens.touch),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BuilderLogo()
            Spacer(Modifier.weight(1f))
            val locationInteraction = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .heightIn(min = dimens.touch)
                    .pressScale(locationInteraction, BuilderTheme.motion.pressScale)
                    .clip(shapes.pill)
                    .background(colors.iconButtonBg)
                    .border(dimens.hairline, colors.line, shapes.pill)
                    .clickable(
                        interactionSource = locationInteraction,
                        indication = null,
                        onClick = onOpenLocation
                    )
                    .padding(horizontal = dimens.carouselGap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.ph_map_pin_fill),
                    contentDescription = null,
                    modifier = Modifier.size(dimens.tileSmallGlyph * 0.65f),
                    colorFilter = ColorFilter.tint(colors.ink)
                )
                if (!narrow) {
                    Spacer(Modifier.width(dimens.categoryGap))
                    Text(
                        text = city,
                        style = type.label.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(dimens.categoryGap))
                Image(
                    painter = painterResource(R.drawable.ph_caret_down_bold),
                    contentDescription = stringResource(R.string.cd_location),
                    modifier = Modifier.size(dimens.tileSmallGlyph * 0.55f),
                    colorFilter = ColorFilter.tint(colors.ink)
                )
            }
            Spacer(Modifier.width(dimens.carouselGap))
            BuilderIconButton(
                iconRes = R.drawable.ph_magnifying_glass_bold,
                contentDescription = stringResource(R.string.cd_search),
                onClick = onSearch
            )
        }
    }
}

@Composable
private fun HomeSkeleton() {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val shapes = BuilderTheme.shapes
    val lifecycle = LocalLifecycleOwner.current.lifecycle.currentStateAsState().value
    val reduced = BuilderTheme.reducedMotion
    val alpha = if (!reduced && lifecycle == Lifecycle.State.RESUMED) {
        val transition = rememberInfiniteTransition(label = "skeleton")
        val value by transition.animateFloat(
            initialValue = 0.5f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
            label = "skeletonAlpha"
        )
        value
    } else 1f
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimens.gutter)
            .graphicsLayer { this.alpha = alpha }
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.size(dimens.logoMark).clip(RoundedCornerShape(dimens.tileSmallRadius)).background(colors.avatarBg))
            Box(Modifier.size(dimens.iconButton).clip(CircleShape).background(colors.avatarBg))
        }
        Spacer(Modifier.height(dimens.blockGap))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(dimens.categoryGap)) {
            items(6) { Box(Modifier.size(dimens.tile).clip(shapes.tile).background(colors.avatarBg)) }
        }
        Spacer(Modifier.height(dimens.blockGap))
        Box(Modifier.fillMaxWidth().height(dimens.tile * 4).clip(shapes.cardLarge).background(colors.avatarBg))
        Spacer(Modifier.height(dimens.sectionGap))
        Box(Modifier.fillMaxWidth(0.5f).height(dimens.blockGap).clip(shapes.pill).background(colors.avatarBg))
        Spacer(Modifier.height(dimens.blockGap))
        Row(horizontalArrangement = Arrangement.spacedBy(dimens.carouselGap)) {
            repeat(3) {
                Box(Modifier.size(dimens.materialCardMin, dimens.tile * 2).clip(shapes.cardMaterial).background(colors.avatarBg))
            }
        }
    }
}
