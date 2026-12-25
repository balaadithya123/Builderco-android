package com.balaadithya123.app1.ui.screens.customer

import com.balaadithya123.app1.ui.design.LocalBarClearance
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.remote.*
import com.balaadithya123.app1.data.seed.*
import com.balaadithya123.app1.ui.components.BcGuestLockOverlay
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.components.LocalContactGate
import com.balaadithya123.app1.ui.components.guestLockBlur
import com.balaadithya123.app1.ui.theme.*
import java.time.LocalDate

@Composable
fun BookingsScreen(
    data: PersistedAppData,
    onAddReminder: (String, String, Int, String, String) -> Unit,
    onMarkReminderDone: (HomeReminder) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onFindProsForCategory: (String) -> Unit,
    onAddJobSlip: (Worker, String, String, Int, RateUnit, Int, String) -> String?,
    onRespondSlip: (String, Boolean) -> Unit,
    onAddRate: (Worker, String, Int, Int, RateUnit) -> String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gate = LocalContactGate.current
    val locked = !gate.isSignedIn
    var selectedTab by remember { mutableStateOf(0) } // 0 = Maintenance Reminders, 1 = Work Passbook & Slips
    var showAddReminder by remember { mutableStateOf(false) }
    var showAddSlip by remember { mutableStateOf(false) }
    var showAddRate by remember { mutableStateOf(false) }

    val (activeReminders, upcomingReminders) = remember(data.reminders) {
        HomeRemindersLogic.splitReminders(data.reminders)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    gate.guard("add reminders") {
                        if (selectedTab == 0) showAddReminder = true else showAddSlip = true
                    }
                },
                containerColor = BrandOrange,
                contentColor = OnAccentInk,
                modifier = Modifier.padding(bottom = LocalBarClearance.current).testTag("bookings_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (selectedTab == 0) "Add reminder" else "New job slip")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 880.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .guestLockBlur(locked),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 88.dp + LocalBarClearance.current),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            item {
                Text(
                    text = "Bookings",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Household reminders and job slips",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("tab_reminders")
                    ) {
                        Text("Reminders (${activeReminders.size})")
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("tab_passbook")
                    ) {
                        Text("Jobs (${data.jobSlips.size})")
                    }
                }
            }

            if (selectedTab == 0) {
                if (activeReminders.isNotEmpty()) {
                    item {
                        Text(
                            text = "Due Now or Within 7 Days",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = BrandOrange
                        )
                    }
                    items(activeReminders, key = { it.reminder.id }) { item ->
                        ReminderCard(
                            item = item,
                            urgent = true,
                            onMarkDone = { onMarkReminderDone(item.reminder) },
                            onFindPros = { onFindProsForCategory(item.reminder.categorySlug) },
                            onDelete = { onDeleteReminder(item.reminder.id) }
                        )
                    }
                }

                if (upcomingReminders.isNotEmpty()) {
                    item {
                        Text(
                            text = "Scheduled & On Track",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    items(upcomingReminders, key = { it.reminder.id }) { item ->
                        ReminderCard(
                            item = item,
                            urgent = false,
                            onMarkDone = { onMarkReminderDone(item.reminder) },
                            onFindPros = { onFindProsForCategory(item.reminder.categorySlug) },
                            onDelete = { onDeleteReminder(item.reminder.id) }
                        )
                    }
                }

                if (data.serviceHistory.isNotEmpty()) {
                    item {
                        Text("Recent Service History", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    items(data.serviceHistory.take(8), key = { it.id }) { hist ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(hist.itemLabel, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text(hist.note, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(hist.completedDate, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VerifiedEmerald)
                            }
                        }
                    }
                }
            } else {
                items(data.jobSlips, key = { it.id }) { slip ->
                    JobSlipCard(
                        slip = slip,
                        onConfirm = { onRespondSlip(slip.id, true) },
                        onDecline = { onRespondSlip(slip.id, false) },
                        onShareWhatsApp = {
                            IntentActions.openWhatsApp(context, "", PassbookLogic.buildSlipShareMessage(slip))
                        }
                    )
                }
            }
        }
        if (locked) {
            BcGuestLockOverlay(
                title = "Sign in to see your bookings",
                body = "Reminders, job slips and passbook stay with your Builderco account.",
                onSignIn = { gate.requireSignIn("see your bookings") }
            )
        }
        }
    }

    if (showAddReminder) {
        var selectedCatalog by remember { mutableStateOf(HomeRemindersLogic.defaultCatalog.first()) }
        var customLabel by remember { mutableStateOf(selectedCatalog.defaultLabel) }
        var intervalStr by remember { mutableStateOf(selectedCatalog.defaultIntervalMonths.toString()) }
        var lastDateStr by remember { mutableStateOf(LocalDate.now().minusMonths(3).toString()) }

        val nameValid = customLabel.isNotBlank()
        val dateValid = runCatching { LocalDate.parse(lastDateStr.trim()) }.isSuccess
        val intervalValid = (intervalStr.toIntOrNull() ?: 0) > 0
        val formValid = nameValid && dateValid && intervalValid

        AlertDialog(
            onDismissRequest = { showAddReminder = false },
            title = { Text("Add Maintenance Reminder", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Quick-Pick Home System", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    HomeRemindersLogic.defaultCatalog.take(5).forEach { cat ->
                        FilterChip(
                            selected = selectedCatalog.itemType == cat.itemType,
                            onClick = {
                                selectedCatalog = cat
                                customLabel = cat.defaultLabel
                                intervalStr = cat.defaultIntervalMonths.toString()
                            },
                            label = { Text("${cat.defaultLabel} (${cat.defaultIntervalMonths}m)") }
                        )
                    }
                    OutlinedTextField(
                        value = customLabel,
                        onValueChange = { customLabel = it },
                        label = { Text("Task Name") },
                        singleLine = true,
                        isError = !nameValid,
                        supportingText = if (!nameValid) {
                            { Text("Enter what needs servicing") }
                        } else {
                            null
                        }
                    )
                    OutlinedTextField(
                        value = intervalStr,
                        onValueChange = { intervalStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Interval (Months)") },
                        singleLine = true,
                        isError = !intervalValid,
                        supportingText = if (!intervalValid) {
                            { Text("Use a whole number of months") }
                        } else {
                            null
                        }
                    )
                    OutlinedTextField(
                        value = lastDateStr,
                        onValueChange = { lastDateStr = it },
                        label = { Text("Last Serviced (YYYY-MM-DD)") },
                        singleLine = true,
                        isError = !dateValid,
                        supportingText = if (!dateValid) {
                            { Text("Use the format YYYY-MM-DD") }
                        } else {
                            null
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (formValid) {
                            onAddReminder(
                                selectedCatalog.itemType,
                                customLabel.trim(),
                                intervalStr.toIntOrNull() ?: selectedCatalog.defaultIntervalMonths,
                                lastDateStr.trim(),
                                selectedCatalog.categorySlug
                            )
                            showAddReminder = false
                        }
                    },
                    enabled = formValid,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
                ) { Text("Save", color = OnAccentInk) }
            },
            dismissButton = {
                TextButton(onClick = { showAddReminder = false }) { Text("Cancel") }
            }
        )
    }

    if (showAddSlip && data.workers.isNotEmpty()) {
        val defaultWorker = data.workers.first()
        var serviceLabel by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var rateStr by remember { mutableStateOf("800") }
        var advanceStr by remember { mutableStateOf("0") }
        var unit by remember { mutableStateOf(RateUnit.JOB) }
        var jobDate by remember { mutableStateOf(LocalDate.now().toString()) }
        var errorMsg by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddSlip = false },
            title = { Text("Create Passbook Job Slip", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Worker: ${defaultWorker.name} (${defaultWorker.category})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(value = serviceLabel, onValueChange = { serviceLabel = it }, label = { Text("Service Title") }, singleLine = true)
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Scope Details") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = rateStr, onValueChange = { rateStr = it }, label = { Text("Agreed ₹") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = advanceStr, onValueChange = { advanceStr = it }, label = { Text("Advance ₹") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RateUnit.entries.forEach { u ->
                            FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u.label) })
                        }
                    }
                    OutlinedTextField(value = jobDate, onValueChange = { jobDate = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true)
                    errorMsg?.let { Text(it, color = DangerRose, fontSize = 12.sp) }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val err = onAddJobSlip(
                            defaultWorker,
                            serviceLabel,
                            description,
                            rateStr.toIntOrNull() ?: 0,
                            unit,
                            advanceStr.toIntOrNull() ?: 0,
                            jobDate
                        )
                        if (err != null) errorMsg = err else showAddSlip = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
                ) { Text("Issue Slip", color = OnAccentInk) }
            },
            dismissButton = { TextButton(onClick = { showAddSlip = false }) { Text("Cancel") } }
        )
    }

    if (showAddRate && data.workers.isNotEmpty()) {
        val defaultWorker = data.workers.first()
        var label by remember { mutableStateOf("") }
        var minStr by remember { mutableStateOf("400") }
        var maxStr by remember { mutableStateOf("650") }
        var unit by remember { mutableStateOf(RateUnit.JOB) }
        var errorMsg by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddRate = false },
            title = { Text("Add Worker Rate Card", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Service (e.g. Fan installation)") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = minStr, onValueChange = { minStr = it }, label = { Text("Min ₹") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = maxStr, onValueChange = { maxStr = it }, label = { Text("Max ₹") }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RateUnit.entries.forEach { u ->
                            FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u.label) })
                        }
                    }
                    errorMsg?.let { Text(it, color = DangerRose, fontSize = 12.sp) }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val err = onAddRate(defaultWorker, label, minStr.toIntOrNull() ?: 0, maxStr.toIntOrNull() ?: 0, unit)
                        if (err != null) errorMsg = err else showAddRate = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
                ) { Text("Save Rate", color = OnAccentInk) }
            },
            dismissButton = { TextButton(onClick = { showAddRate = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ReminderCard(
    item: HomeReminderWithStatus,
    urgent: Boolean,
    onMarkDone: () -> Unit,
    onFindPros: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, if (urgent) BrandOrange.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.reminder.label, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        text = item.status.statusText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (item.status.isOverdue) DangerRose else if (urgent) BrandOrange else VerifiedEmerald
                    )
                    Text(
                        text = "Every ${item.reminder.intervalMonths} months • Next due ${item.status.dueDateStr}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete reminder", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onMarkDone,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VerifiedEmerald)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = OnAccentInk, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Mark Done", color = OnAccentInk, fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = onFindPros,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Find ${item.reminder.categorySlug}", fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun JobSlipCard(
    slip: JobSlip,
    onConfirm: () -> Unit,
    onDecline: () -> Unit,
    onShareWhatsApp: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(slip.serviceLabel, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                Surface(
                    color = when (slip.status) {
                        JobStatus.CONFIRMED -> VerifiedEmerald.copy(alpha = 0.15f)
                        JobStatus.DECLINED -> DangerRose.copy(alpha = 0.15f)
                        else -> BrandOrangeSoft
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = slip.status.name,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (slip.status) {
                            JobStatus.CONFIRMED -> VerifiedEmerald
                            JobStatus.DECLINED -> DangerRose
                            else -> BrandOrange
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text("${slip.workerName} • ${slip.jobDate} • ${slip.claimToken}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (slip.description.isNotBlank()) Text(slip.description, fontSize = 13.sp)
            Text(
                text = "Agreed: ${PassbookLogic.formatRupees(slip.agreedRate)} ${slip.rateUnit.label}" +
                    if (slip.advance > 0) " • Advance: ${PassbookLogic.formatRupees(slip.advance)}" else "",
                fontWeight = FontWeight.Bold,
                color = BrandOrange,
                fontSize = 13.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (slip.status == JobStatus.PENDING) {
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VerifiedEmerald),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Confirm", color = OnAccentInk) }
                    OutlinedButton(
                        onClick = onDecline,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Decline") }
                }
                OutlinedButton(
                    onClick = onShareWhatsApp,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share Slip", tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp Slip", color = WhatsAppGreen)
                }
            }
        }
    }
}
