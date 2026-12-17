package com.balaadithya123.app1.ui.screens.worker

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.model.PortfolioScreeningItem
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.components.design.*
import com.balaadithya123.app1.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioScreenerScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onScreenPhoto: (String, String, String, Uri?) -> Unit,
    onAdminOverride: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(0) } // 0 = Upload & Screen, 1 = Admin Moderation Queue
    var caption by remember { mutableStateOf("Finished MCB board installation") }
    var category by remember { mutableStateOf("Electrician") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { uris ->
        uris.forEachIndexed { index, uri ->
            onScreenPhoto("$caption #${index + 1}", category, state.data.userName, uri)
        }
    }

    val approvedCount = state.portfolioQueue.count { it.verdict == "approved" }
    val reviewCount = state.portfolioQueue.count { it.verdict == "needs_review" }
    val rejectedCount = state.portfolioQueue.count { it.verdict == "rejected" }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BcTopBar(
                title = "Portfolio photo screener",
                subtitle = "Build trust with real work",
                onBack = onBack,
                actionTestTag = "screener_back_button"
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                    BcCard {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = BrandOrange)
                        Text(
                            "Zero-permission Android Photo Picker active. Sample 6-point policy engine runs locally because Firebase AI Logic was declined.",
                            fontSize = 11.sp,
                            color = BrandCoral
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BcStatTile("$approvedCount", "Approved", Icons.Rounded.CheckCircle, Modifier.weight(1f))
                    BcStatTile("$reviewCount", "Review", Icons.Rounded.Schedule, Modifier.weight(1f))
                    BcStatTile("$rejectedCount", "Rejected", Icons.Rounded.Block, Modifier.weight(1f))
                }
            }

            item {
                BcSortTabs(
                    labels = listOf("Worker Upload", "Admin Queue (${state.portfolioQueue.size})"),
                    selectedIndex = activeTab,
                    onSelect = { activeTab = it }
                )
            }

            if (activeTab == 0) {
                item {
                    BcCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            BcFormField(value = caption, onValueChange = { caption = it }, label = "Job Photo Caption", modifier = Modifier.fillMaxWidth())
                            BcFormField(value = category, onValueChange = { category = it }, label = "Trade Category", modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pick_portfolio_photos_button")
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = OnAccentInk)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Select Photos (Android Photo Picker)", color = OnAccentInk, fontWeight = FontWeight.Bold)
                            }
                            Text("Or simulate policy test cases:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AssistChip(onClick = { onScreenPhoto("Clean copper wiring site", category, state.data.userName, null) }, label = { Text("Authentic") })
                                AssistChip(onClick = { onScreenPhoto("Blurry dark kitchen", category, state.data.userName, null) }, label = { Text("Blurry") })
                                AssistChip(onClick = { onScreenPhoto("Shutterstock watermark", category, state.data.userName, null) }, label = { Text("Stock") })
                            }
                        }
                    }
                }
            }

            items(state.portfolioQueue, key = { it.id }) { item ->
                ScreeningQueueCard(
                    item = item,
                    showAdminActions = activeTab == 1,
                    onOverride = { newVerdict -> onAdminOverride(item.id, newVerdict) }
                )
            }
        }
    }
}

@Composable
private fun KpiChip(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    BcCard(
        modifier = modifier,
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("$count", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = color)
            Spacer(Modifier.width(6.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = color)
        }
    }
}

@Composable
private fun ScreeningQueueCard(
    item: PortfolioScreeningItem,
    showAdminActions: Boolean,
    onOverride: (String) -> Unit
) {
    val badgeColor = when (item.verdict) {
        "approved" -> VerifiedEmerald
        "rejected" -> DangerRose
        else -> WarningAmber
    }
    BcCard {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("${item.workerName} • ${item.category}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                BcPill(text = item.verdict.replace('_', ' ').replaceFirstChar { it.uppercase() }, tone = when (item.verdict) {
                    "approved" -> BcTone.Trust
                    "rejected" -> BcTone.Neutral
                    else -> BcTone.Accent
                })
            }
            item.reasons.forEach { reason ->
                Text("• $reason", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (showAdminActions) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onOverride("approved") }, modifier = Modifier.weight(1f).height(44.dp)) {
                        Text("Approve", color = VerifiedEmerald, fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = { onOverride("rejected") }, modifier = Modifier.weight(1f).height(44.dp)) {
                        Text("Reject", color = DangerRose, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
