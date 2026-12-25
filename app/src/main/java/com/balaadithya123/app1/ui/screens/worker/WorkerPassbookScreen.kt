package com.balaadithya123.app1.ui.screens.worker

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import com.balaadithya123.app1.ui.design.riseItems
import com.balaadithya123.app1.ui.design.riseItem
import com.balaadithya123.app1.ui.design.BcPillFab
import com.balaadithya123.app1.ui.design.BcGlassButton
import com.balaadithya123.app1.ui.design.BcChip
import com.balaadithya123.app1.ui.design.BcButton
import com.balaadithya123.app1.R
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.graphics.vector.ImageVector
import com.balaadithya123.app1.ui.design.LocalBarClearance
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.remote.*
import com.balaadithya123.app1.data.seed.*
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.components.BcDashboardSkeleton
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.components.PortalEmptyCard
import com.balaadithya123.app1.ui.components.PortalTopAppBar
import com.balaadithya123.app1.ui.components.design.*
import com.balaadithya123.app1.ui.theme.*
import java.time.LocalDate

@Composable
fun WorkerPassbookScreen(
    state: AppUiState,
    onRefresh: () -> Unit,
    onCreateJobSlip: (serviceLabel: String, description: String, jobDate: String, agreedRate: Int, rateUnit: RateUnit, advance: Int) -> String?,
    onCancelJobSlip: (String) -> Unit,
    onSaveRates: (List<WorkerRate>) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var tab by remember { mutableStateOf(0) } // 0 = Job Slips, 1 = Typical Rates
    var showNewSlipDialog by remember { mutableStateOf(false) }
    var showAddRateDialog by remember { mutableStateOf(false) }

    val jobs = state.passbookJobs
    val rates = state.passbookRates
    var editableRates by remember(rates) { mutableStateOf(rates) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = {
            BcTopBar(
                title = "Work passbook",
                subtitle = "Job slips and transparent rates",
                actionIcon = Icons.Rounded.Refresh,
                actionContentDescription = "Refresh passbook",
                actionTestTag = "worker_passbook_refresh",
                onAction = onRefresh
            )
        },
        floatingActionButton = {
            BcPillFab(
                onClick = {
                    if (tab == 0) showNewSlipDialog = true else showAddRateDialog = true
                },
                containerColor = BrandOrange,
                contentColor = OnAccentInk,
                modifier = Modifier.padding(bottom = LocalBarClearance.current).testTag("worker_passbook_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (tab == 0) "New Job Slip" else "Add Rate")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp + LocalBarClearance.current),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.passbookLoading) {
                riseItem(0) {
                    BcDashboardSkeleton(contentPadding = PaddingValues(0.dp), rows = 3)
                }
                return@LazyColumn
            }

            if (!state.passbookError.isNullOrBlank()) {
                riseItem(1) {
                    Surface(
                        color = DangerRose.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DangerRose.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = state.passbookError,
                            color = DangerRose,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            riseItem(2) {
                BcSortTabs(
                    labels = listOf("Job Slips (${jobs.size})", "Typical Rates (${editableRates.size})"),
                    selectedIndex = tab,
                    onSelect = { tab = it }
                )
            }

            if (tab == 0) {
                if (jobs.isEmpty()) {
                    riseItem(3) {
                        PortalEmptyCard(
                            "No Work Passbook slips yet",
                            "Create a digital job slip with agreed ₹ rate and advance, then share the confirmation link with your customer on WhatsApp."
                        )
                    }
                } else {
                    riseItems(jobs, key = { it.id }) { slip ->
                        val statusColor = when (slip.status) {
                            JobStatus.CONFIRMED -> VerifiedEmerald
                            JobStatus.DECLINED, JobStatus.CANCELLED -> DangerRose
                            JobStatus.PENDING -> WarningAmber
                        }
                        BcCard {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(slip.serviceLabel, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                     BcPill(
                                         text = slip.status.name,
                                         tone = when (slip.status) {
                                             JobStatus.CONFIRMED -> BcTone.Trust
                                             JobStatus.DECLINED, JobStatus.CANCELLED -> BcTone.Neutral
                                             JobStatus.PENDING -> BcTone.Accent
                                         }
                                     )
                                }
                                if (slip.description.isNotBlank()) {
                                    Text(slip.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        "${PassbookLogic.formatRupees(slip.agreedRate)} ${slip.rateUnit.label}",
                                        fontWeight = FontWeight.Bold,
                                        color = BrandOrange,
                                        fontSize = 13.sp
                                    )
                                    if (slip.advance > 0) {
                                        Text("Advance: ${PassbookLogic.formatRupees(slip.advance)}", fontSize = 12.sp, color = VerifiedEmerald)
                                    }
                                    if (slip.jobDate.isNotBlank()) {
                                        Text(slip.jobDate, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (slip.claimToken.isNotBlank()) {
                                        BcGlassButton(
                                            onClick = {
                                                val link = "https://builderco.vercel.app/job/${slip.claimToken}"
                                                val msg = "${PassbookLogic.buildSlipShareMessage(slip)}\nConfirm here: $link"
                                                IntentActions.openWhatsApp(context, "", msg)
                                            },
                                            modifier = Modifier.weight(1f).height(46.dp)
                                        ) {
                                            Icon(ImageVector.vectorResource(R.drawable.ph_share_network_regular), contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Share Link", color = WhatsAppGreen, fontSize = 12.sp)
                                        }
                                    }
                                    if (slip.status == JobStatus.PENDING) {
                                        BcGlassButton(
                                            onClick = { onCancelJobSlip(slip.id) },
                                            modifier = Modifier.height(46.dp)
                                        ) { Text("Cancel", color = DangerRose, fontSize = 12.sp) }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (editableRates.isEmpty()) {
                    riseItem(4) {
                        PortalEmptyCard(
                            "No typical rates listed",
                            "Tap Add Rate to publish transparent service ranges on your public Builderco profile."
                        )
                    }
                } else {
                    riseItems(editableRates, key = { it.id }) { r ->
                        BcCard {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(r.serviceLabel, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        "${PassbookLogic.formatRupees(r.rateMin)} – ${PassbookLogic.formatRupees(r.rateMax)} ${r.rateUnit.label}",
                                        color = BrandOrange,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val next = editableRates.filterNot { it.id == r.id }
                                        editableRates = next
                                        onSaveRates(next)
                                    }
                                ) {
                                    Icon(ImageVector.vectorResource(R.drawable.ph_trash_regular), contentDescription = "Remove rate", tint = DangerRose)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewSlipDialog) {
        var serviceLabel by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var jobDate by remember { mutableStateOf(LocalDate.now().toString()) }
        var rateStr by remember { mutableStateOf("800") }
        var advanceStr by remember { mutableStateOf("0") }
        var unit by remember { mutableStateOf(RateUnit.JOB) }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showNewSlipDialog = false },
            title = { Text("Create Work Passbook Slip", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (error != null) {
                        Text(error!!, color = DangerRose, fontSize = 12.sp)
                    }
                    BcFormField(value = serviceLabel, onValueChange = { serviceLabel = it }, label = "Service / Job Title", singleLine = true)
                    BcFormField(value = description, onValueChange = { description = it }, label = "Details (Optional)")
                    BcFormField(value = jobDate, onValueChange = { jobDate = it }, label = "Job Date (YYYY-MM-DD)", singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BcFormField(
                            value = rateStr,
                            onValueChange = { rateStr = it },
                            label = "Agreed Rate ₹",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        BcFormField(
                            value = advanceStr,
                            onValueChange = { advanceStr = it },
                            label = "Advance ₹",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RateUnit.entries.forEach { u ->
                            BcChip(selected = unit == u, onClick = { unit = u }, label = { Text(u.label, fontSize = 11.sp) })
                        }
                    }
                }
            },
            confirmButton = {
                BcButton(
                    onClick = {
                        val err = onCreateJobSlip(
                            serviceLabel,
                            description,
                            jobDate,
                            rateStr.toIntOrNull() ?: 0,
                            unit,
                            advanceStr.toIntOrNull() ?: 0
                        )
                        if (err != null) error = err else showNewSlipDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
                ) { Text("Create Slip", color = OnAccentInk) }
            },
            dismissButton = { TextButton(onClick = { showNewSlipDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddRateDialog) {
        var label by remember { mutableStateOf("") }
        var minStr by remember { mutableStateOf("500") }
        var maxStr by remember { mutableStateOf("1200") }
        var unit by remember { mutableStateOf(RateUnit.JOB) }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddRateDialog = false },
            title = { Text("Add Typical Service Rate", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (error != null) Text(error!!, color = DangerRose, fontSize = 12.sp)
                    BcFormField(value = label, onValueChange = { label = it }, label = "Service Name", singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BcFormField(
                            value = minStr,
                            onValueChange = { minStr = it },
                            label = "Min ₹",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        BcFormField(
                            value = maxStr,
                            onValueChange = { maxStr = it },
                            label = "Max ₹",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RateUnit.entries.forEach { u ->
                            BcChip(selected = unit == u, onClick = { unit = u }, label = { Text(u.label, fontSize = 11.sp) })
                        }
                    }
                }
            },
            confirmButton = {
                BcButton(
                    onClick = {
                        val minV = minStr.toIntOrNull() ?: 0
                        val maxV = maxStr.toIntOrNull() ?: 0
                        val err = PassbookLogic.validateWorkerRate(label, minV, maxV)
                        if (err != null) {
                            error = err
                        } else {
                            val newRate = WorkerRate(
                                id = "wr-${System.currentTimeMillis()}",
                                workerId = state.workerStats?.workerId.orEmpty(),
                                category = state.workerStats?.category.orEmpty(),
                                locality = state.workerStats?.locality.orEmpty(),
                                serviceLabel = label.trim(),
                                rateMin = minV,
                                rateMax = maxV,
                                rateUnit = unit
                            )
                            val updated = listOf(newRate) + editableRates
                            editableRates = updated
                            onSaveRates(updated)
                            showAddRateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
                ) { Text("Save Rate", color = OnAccentInk) }
            },
            dismissButton = { TextButton(onClick = { showAddRateDialog = false }) { Text("Cancel") } }
        )
    }
}
