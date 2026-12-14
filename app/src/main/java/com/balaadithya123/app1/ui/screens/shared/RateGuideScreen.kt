package com.balaadithya123.app1.ui.screens.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.remote.*
import com.balaadithya123.app1.data.seed.*
import com.balaadithya123.app1.ui.theme.*

private val guideCategories = listOf(
    "All", "Electrician", "Plumber", "Carpenter", "Painting", "Cleaning", "AC Repair"
)
private val guideCities = listOf("All Areas", "Chennai", "Bangalore")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RateGuideScreen(
    data: PersistedAppData,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedCity by remember { mutableStateOf("All Areas") }

    val groups = remember(data.jobSlips, data.rates, selectedCategory, selectedCity) {
        val matchingSlips = data.jobSlips.filter { slip ->
            slip.status == JobStatus.CONFIRMED &&
                (selectedCategory == "All" || slip.workerCategory.equals(selectedCategory, ignoreCase = true)) &&
                (selectedCity == "All Areas" || slip.locality.contains(selectedCity, ignoreCase = true))
        }
        val matchingRates = data.rates.filter { r ->
            (selectedCategory == "All" || r.category.equals(selectedCategory, ignoreCase = true)) &&
                (selectedCity == "All Areas" || r.locality.contains(selectedCity, ignoreCase = true))
        }

        RateUnit.entries.map { unit ->
            val jobVals = matchingSlips.filter { it.rateUnit == unit }.map { it.agreedRate }
            val listedMids = matchingRates.filter { it.rateUnit == unit }.map { (it.rateMin + it.rateMax) / 2 }
            PassbookLogic.summarizeRates(unit, jobVals, listedMids)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Fair Rate Guide", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold)
                        Text("25th / 50th / 75th percentile market rates", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("rateguide_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    guideCategories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrandOrange, selectedLabelColor = OnAccentInk)
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    guideCities.forEach { city ->
                        FilterChip(
                            selected = selectedCity == city,
                            onClick = { selectedCity = city },
                            label = { Text(city) }
                        )
                    }
                }
            }

            items(groups, key = { it.unit.name }) { group ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 0.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.CurrencyRupee, contentDescription = null, tint = BrandOrange)
                                Text("Rates ${group.unit.label}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            Surface(color = BrandOrangeSoft, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = when (group.source) {
                                        "jobs" -> "${group.sampleSize} confirmed jobs"
                                        "listed" -> "${group.sampleSize} listed cards"
                                        else -> "Insufficient data (${group.sampleSize})"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandOrange,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (group.source == "none") {
                            Text(
                                "Need at least ${PassbookLogic.MIN_JOBS_FOR_GUIDE} confirmed job slips or ${PassbookLogic.MIN_LISTED_FOR_GUIDE} listed rate cards for statistical quantiles.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                PercentileStat("25th (Low)", group.low ?: 0, Modifier.weight(1f))
                                PercentileStat("Median (Typical)", group.typical ?: 0, Modifier.weight(1f), highlight = true)
                                PercentileStat("75th (High)", group.high ?: 0, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PercentileStat(label: String, value: Int, modifier: Modifier = Modifier, highlight: Boolean = false) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = PassbookLogic.formatRupees(value),
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (highlight) 20.sp else 16.sp,
            color = if (highlight) BrandOrange else MaterialTheme.colorScheme.onSurface
        )
    }
}
