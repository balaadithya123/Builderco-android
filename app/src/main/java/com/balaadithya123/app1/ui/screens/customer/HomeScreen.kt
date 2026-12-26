package com.balaadithya123.app1.ui.screens.customer

import com.balaadithya123.app1.ui.design.LocalBarClearance
import com.balaadithya123.app1.ui.design.BuilderTextField
import com.balaadithya123.app1.data.domain.LocationFilter
import com.balaadithya123.app1.data.domain.LocationDirectory
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.balaadithya123.app1.R
import com.balaadithya123.app1.data.local.PersistedAppData
import com.balaadithya123.app1.data.model.JobStatus
import com.balaadithya123.app1.data.model.Worker
import com.balaadithya123.app1.ui.components.ComingSoonCard
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.components.LocalContactGate
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.design.BuilderBottomSheet
import com.balaadithya123.app1.ui.design.StatusDot
import com.balaadithya123.app1.ui.design.AdaptiveScaffold
import com.balaadithya123.app1.ui.design.AdaptiveMetrics
import com.balaadithya123.app1.ui.design.BookingCard
import com.balaadithya123.app1.ui.design.BuilderIconButton
import com.balaadithya123.app1.ui.design.BuilderLogo
import com.balaadithya123.app1.ui.design.CategoryIcons
import com.balaadithya123.app1.ui.design.CategoryTab
import com.balaadithya123.app1.ui.design.MaterialCard
import com.balaadithya123.app1.ui.design.ProCard
import com.balaadithya123.app1.ui.design.PromoCard
import com.balaadithya123.app1.ui.design.SectionHeader
import com.balaadithya123.app1.ui.design.WindowWidthClass
import com.balaadithya123.app1.ui.design.entrance
import com.balaadithya123.app1.ui.design.pressScale
import com.balaadithya123.app1.ui.theme.BuilderTheme
import java.time.LocalDate

/**
 * Workers shown in Home's "Top rated near you" section: only those inside the
 * 60 km service radius of [selectedLocation], sorted by rating (highest first).
 */
internal fun topRatedNearby(
    workers: List<Worker>,
    selectedLocation: String
): List<Worker> =
    LocationFilter.filterWorkers(workers, selectedLocation)
        .map { it.item }
        .sortedByDescending { it.rating }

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
    val s = LocalAppStrings.current
    var selectedCategory by remember { mutableStateOf(0) }
    var showLocationDialog by remember { mutableStateOf(false) }
    val gate = LocalContactGate.current
    val listState = rememberLazyListState()

    val activeBooking = remember(data.jobSlips) {
        val today = LocalDate.now().toString()
        data.jobSlips.firstOrNull { it.status == JobStatus.CONFIRMED && it.jobDate == today }
    }
    val savedIds = remember(data.savedWorkers) { data.savedWorkers.map { it.workerId }.toSet() }
    val topRated = remember(data.workers, data.selectedLocation) {
        topRatedNearby(data.workers, data.selectedLocation)
    }
    val materialGroups = remember(data.suppliers) {
        data.suppliers.groupBy { it.category }.map { (category, list) -> category to list.size }
    }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val homeStagger = motion.homeEntranceStaggerMs

    AdaptiveScaffold(modifier = modifier) { metrics ->
        val compact = metrics.widthClass == WindowWidthClass.Compact
        val gutter = metrics.gutter
        val columnContent = when (metrics.contentMaxWidth) {
            null -> LocalScreenWidth() - gutter * 2
            else -> metrics.contentMaxWidth - gutter * 2
        }.coerceAtLeast(0.dp)
        val proCardWidth = minOf(dimens.proCardMax, columnContent * dimens.proCardFraction)
        val materialCardWidth = (columnContent * dimens.materialFraction)
            .coerceIn(dimens.materialCardMin, dimens.materialCardMax)

        if (data.workers.isEmpty()) {
            HomeSkeleton(metrics)
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = gutter + statusTop,
                    bottom = LocalBarClearance.current + dimens.sectionGap
                )
            ) {
                item(key = "header", contentType = "header") {
                    Box(Modifier.fillMaxWidth().padding(horizontal = gutter).then(Modifier.entrance(0, homeStagger))) {
                        HomeHeader(
                            city = data.selectedLocation,
                            onOpenLocation = { showLocationDialog = true },
                            onSearch = { onOpenFilters("") }
                        )
                    }
                }
                item(key = "categories", contentType = "categories") {
                    Spacer(Modifier.height(dimens.blockGap))
                    if (compact) {
                        // Compact: full-bleed LazyRow with gutter content padding (first item visible, next peeks).
                        LazyRow(
                            state = rememberLazyListState(),
                            modifier = Modifier.fillMaxWidth().then(Modifier.entrance(1, homeStagger)),
                            contentPadding = PaddingValues(horizontal = gutter),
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
                    } else {
                        // Medium/Expanded: all tiles in one row, spread evenly, no scrolling.
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = gutter)
                                .then(Modifier.entrance(1, homeStagger)),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            homeCategories.forEachIndexed { index, category ->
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
                    Column(Modifier.fillMaxWidth().padding(horizontal = gutter).then(Modifier.entrance(2, homeStagger))) {
                        Spacer(Modifier.height(dimens.blockGap))
                        PromoCard(onFindPro = { onSearchSubmit("", "") })
                    }
                }
                if (activeBooking != null) {
                    item(key = "booking", contentType = "booking") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = gutter)
                                .then(Modifier.entrance(3, homeStagger))
                        ) {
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
                    Column(Modifier.fillMaxWidth().padding(horizontal = gutter).then(headerModifier)) {
                        Spacer(Modifier.height(dimens.sectionGap))
                        SectionHeader(
                            title = stringResource(R.string.materials_header),
                            actionLabel = stringResource(R.string.view_all),
                            onAction = { onOpenMaterials("All") }
                        )
                    }
                }
                item(key = "materials", contentType = "materials") {
                    if (compact) {
                        LazyRow(
                            state = rememberLazyListState(),
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(
                                start = gutter,
                                end = gutter,
                                top = dimens.carouselTopPad,
                                bottom = dimens.carouselBottomPad
                            ),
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
                                    iconRes = CategoryIcons.materialIcon(category),
                                    onClick = { onOpenMaterials(category) },
                                    modifier = Modifier.width(materialCardWidth)
                                )
                            }
                        }
                    } else {
                        // Materials: 4 equal columns, no carousel.
                        BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = gutter)) {
                            AdaptiveGrid(
                                items = materialGroups,
                                columns = 4,
                                gap = dimens.carouselGap,
                                modifier = Modifier.fillMaxWidth()
                            ) { (category, count) ->
                                MaterialCard(
                                    title = category,
                                    supplierCount = count,
                                    iconRes = CategoryIcons.materialIcon(category),
                                    onClick = { onOpenMaterials(category) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                item(key = "top-header", contentType = "header") {
                    Column(Modifier.fillMaxWidth().padding(horizontal = gutter)) {
                        Spacer(Modifier.height(dimens.sectionGap))
                        SectionHeader(
                            title = stringResource(R.string.top_rated_header),
                            actionLabel = stringResource(R.string.view_all),
                            onAction = { onSearchSubmit("", "") }
                        )
                    }
                }
                item(key = "top-rated", contentType = "pros") {
                    if (topRated.isEmpty()) {
                        Box(Modifier.fillMaxWidth().padding(horizontal = gutter)) {
                            ComingSoonCard(
                                title = s.comingSoonHeadline.replace(
                                    "{place}",
                                    data.selectedLocation.split(",").first().trim().replaceFirstChar { it.uppercase() }
                                ),
                                body = s.comingSoonBody.replace("{place}", data.selectedLocation),
                                onChangeLocation = { showLocationDialog = true }
                            )
                        }
                    } else {
                        val prosContent: @Composable (Modifier, Worker) -> Unit =
                            { cardModifier, worker ->
                                val greeting = stringResource(R.string.whatsapp_greeting, worker.name)
                                ProCard(
                                    name = worker.name,
                                    role = worker.category,
                                    area = worker.locality.substringBefore(","),
                                    rating = worker.rating,
                                    reviews = worker.reviewsCount,
                                    distanceKm = LocationFilter.distanceFor(worker, data.selectedLocation),
                                    dailyRate = worker.dailyRate,
                                    available = worker.availableToday,
                                    verified = worker.verified,
                                    saved = worker.id in savedIds,
                                    onToggleSave = { onToggleSaveWorker(worker.id) },
                                    onCall = {
                                        gate.guard("call professionals") {
                                            IntentActions.dialWorker(context, worker.phone)
                                        }
                                    },
                                    onWhatsApp = {
                                        gate.guard("message professionals") {
                                            IntentActions.openWhatsApp(context, worker.phone, greeting)
                                        }
                                    },
                                    onOpen = { onOpenWorkerProfile(worker.id) },
                                    modifier = cardModifier
                                )
                            }
                        if (compact) {
                            LazyRow(
                                state = rememberLazyListState(),
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(
                                    start = gutter,
                                    end = gutter,
                                    top = dimens.carouselTopPad,
                                    bottom = dimens.carouselBottomPad
                                ),
                                horizontalArrangement = Arrangement.spacedBy(dimens.carouselGap)
                            ) {
                                items(topRated, key = { it.id }, contentType = { "pro" }) { worker ->
                                    prosContent(Modifier.width(proCardWidth), worker)
                                }
                            }
                        } else {
                            val columns = if (metrics.widthClass == WindowWidthClass.Expanded) 3 else 2
                            Box(Modifier.fillMaxWidth().padding(horizontal = gutter)) {
                                AdaptiveGrid(
                                    items = topRated,
                                    columns = columns,
                                    gap = dimens.carouselGap,
                                    modifier = Modifier.fillMaxWidth()
                                ) { worker ->
                                    prosContent(Modifier.fillMaxWidth().fillMaxHeight(), worker)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLocationDialog) {
        LocationSheet(
            selected = data.selectedLocation,
            onDismiss = { showLocationDialog = false },
            onSelect = {
                showLocationDialog = false
                onLocationSelected(it)
            }
        )
    }
}

/** Chennai areas first; typing searches every place the app knows. */
@Composable
private fun LocationSheet(
    selected: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val colors = BuilderTheme.colors
    val type = BuilderTheme.type
    var query by rememberSaveable { mutableStateOf("") }
    val chennai = listOf(
        "Chennai", "Adyar, Chennai", "Anna Nagar, Chennai", "Mylapore, Chennai",
        "T. Nagar, Chennai", "Vadapalani, Chennai", "Velachery, Chennai"
    )
    val results = if (query.isBlank()) {
        chennai + "Coimbatore"
    } else {
        LocationDirectory.search(query).map { place ->
            if (place.region == "Chennai" || place.region == "Bangalore") {
                "${place.name}, ${place.region}"
            } else {
                place.name
            }
        }
    }
    BuilderBottomSheet(title = stringResource(R.string.choose_location), onDismiss = onDismiss) {
        BuilderTextField(
            value = query,
            onValueChange = { query = it },
            label = "",
            placeholder = "Search area or city",
            imeAction = ImeAction.Search,
            leadingIconRes = R.drawable.ph_magnifying_glass_bold
        )
        Spacer(Modifier.height(8.dp))
        if (results.isEmpty()) {
            Text(
                "No match. Try an area such as Adyar.",
                style = type.body,
                color = colors.ink2,
                modifier = Modifier.padding(12.dp)
            )
        }
        results.forEach { place ->
            val current = place == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (current) colors.accent.copy(alpha = 0.12f) else colors.transparent)
                    .clickable { onSelect(place) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.ph_map_pin_fill),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    colorFilter = ColorFilter.tint(if (current) colors.accent else colors.ink2)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (place == "Chennai") "All of Chennai" else place.substringBefore(","),
                        style = type.rowTitle,
                        color = if (current) colors.accentText else colors.ink
                    )
                    if (place.contains(",")) {
                        Text(place.substringAfter(", "), style = type.caption, color = colors.ink2)
                    }
                }
                if (current) StatusDot(color = colors.accent, live = false)
            }
        }
    }
}

/** Reads the current screen width as Dp for compact column math. */
@Composable
private fun LocalScreenWidth(): Dp =
    androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp

/**
 * Non-lazy grid with equal-width cells; each row is stretched to the tallest
 * item so every card in the row has equal height. Small fixed counts only.
 */
@Composable
private fun <T> AdaptiveGrid(
    items: List<T>,
    columns: Int,
    gap: Dp,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        items.chunked(columns).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.Top
            ) {
                rowItems.forEach { item ->
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) { content(item) }
                }
                repeat(columns - rowItems.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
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
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = dimens.touch),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BuilderLogo()
        // The location chip takes whatever room is left and shortens long names,
        // so it can never run into the wordmark.
        Box(
            modifier = Modifier.weight(1f).padding(start = 12.dp, end = 4.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            val locationInteraction = remember { MutableInteractionSource() }
            val locationLabel = stringResource(R.string.cd_location)
            Row(
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .pressScale(locationInteraction)
                    .clip(shapes.pill)
                    .background(colors.iconButtonBg)
                    .border(dimens.hairline, colors.line, shapes.pill)
                    .clickable(
                        interactionSource = locationInteraction,
                        indication = null,
                        onClickLabel = locationLabel,
                        onClick = onOpenLocation
                    )
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.ph_map_pin_fill),
                    contentDescription = locationLabel,
                    modifier = Modifier.size(14.dp),
                    colorFilter = ColorFilter.tint(colors.accent)
                )
                Spacer(Modifier.width(5.dp))
                AnimatedContent(
                    targetState = city,
                    modifier = Modifier.weight(1f, fill = false),
                    transitionSpec = {
                        (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
                    },
                    label = "city"
                ) { name ->
                    Text(
                        text = name,
                        style = type.label.copy(fontWeight = FontWeight.Bold),
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(5.dp))
                Image(
                    painter = painterResource(R.drawable.ph_caret_down_bold),
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    colorFilter = ColorFilter.tint(colors.ink)
                )
            }
        }
        BuilderIconButton(
            iconRes = R.drawable.ph_magnifying_glass_bold,
            contentDescription = stringResource(R.string.cd_search),
            onClick = onSearch
        )
    }
}

@Composable
private fun HomeSkeleton(metrics: AdaptiveMetrics) {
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
            .padding(horizontal = metrics.gutter, vertical = dimens.gutter)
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
