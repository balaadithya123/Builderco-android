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
            TopAppBar(
                title = { Text("Portfolio Photo Screener", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("screener_back_button")) {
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
                Surface(
                    color = BrandOrangeSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.35f))
                ) {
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
                    KpiChip("Approved", approvedCount, VerifiedEmerald, Modifier.weight(1f))
                    KpiChip("Review", reviewCount, WarningAmber, Modifier.weight(1f))
                    KpiChip("Rejected", rejectedCount, DangerRose, Modifier.weight(1f))
                }
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(selected = activeTab == 0, onClick = { activeTab = 0 }, shape = SegmentedButtonDefaults.itemShape(0, 2)) {
                        Text("Worker Upload")
                    }
                    SegmentedButton(selected = activeTab == 1, onClick = { activeTab = 1 }, shape = SegmentedButtonDefaults.itemShape(1, 2)) {
                        Text("Admin Queue (${state.portfolioQueue.size})")
                    }
                }
            }

            if (activeTab == 0) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = caption, onValueChange = { caption = it }, label = { Text("Job Photo Caption") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Trade Category") }, modifier = Modifier.fillMaxWidth())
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
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$count", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = color)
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
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("${item.workerName} • ${item.category}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(color = badgeColor.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = item.verdict.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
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
