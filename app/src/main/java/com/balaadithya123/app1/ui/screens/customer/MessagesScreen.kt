package com.balaadithya123.app1.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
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
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.components.BcGuestLockOverlay
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.components.LocalContactGate
import com.balaadithya123.app1.ui.components.guestLockBlur
import com.balaadithya123.app1.ui.theme.*

@Composable
fun MessagesScreen(
    state: AppUiState,
    onSendChat: (String) -> Unit,
    onResetChat: () -> Unit,
    onOpenWorkerProfile: (String) -> Unit,
    onCreateCallback: (Worker, String, String, String, String) -> Unit,
    onUpdateCallbackStatus: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gate = LocalContactGate.current
    val s = com.balaadithya123.app1.ui.i18n.LocalAppStrings.current
    val globalActions = com.balaadithya123.app1.ui.i18n.LocalGlobalAssistantActions.current
    var selectedTab by remember { mutableStateOf(0) } // 0 = AI Concierge, 1 = Callbacks
    var chatInput by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 880.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp)
            ) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.messagesTitle, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 21.sp)
                    Text(s.messagesSubtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    com.balaadithya123.app1.ui.components.LanguagePickerChip(
                        currentLanguage = s.language,
                        onClick = globalActions.onOpenLanguagePicker,
                        compact = true
                    )
                    if (selectedTab == 0) {
                        TextButton(onClick = onResetChat, modifier = Modifier.testTag("reset_chat_button")) {
                            Text(s.resetLabel, color = BrandOrange, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("messages_tab_concierge")
                ) { Text(s.conciergeTab, fontSize = 12.sp) }
                val displayedCallbacksCount = when (state.data.authSession?.role) {
                    UserRole.WORKER -> state.workerCallbacks.size
                    UserRole.AGENCY -> state.agencyDashboard.callbacks.size
                    else -> state.data.callbacks.size
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.testTag("messages_tab_callbacks")
                ) { Text("${s.callbacksTab} ($displayedCallbacksCount)", fontSize = 11.sp) }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "MCB tripping in kitchen",
                                    "AC not cooling in Adyar",
                                    "Bathroom tap leak repair",
                                    "2BHK deep cleaning"
                                ).forEach { chip ->
                                    AssistChip(
                                        onClick = { onSendChat(chip) },
                                        label = { Text(chip, fontSize = 12.sp) }
                                    )
                                }
                            }
                        }

                        items(state.chatMessages, key = { it.id }) { msg ->
                            val isUser = msg.sender == "user"
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                            ) {
                                Surface(
                                    color = if (isUser) BrandOrange else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(18.dp),
                                    border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.widthIn(max = 310.dp)
                                ) {
                                    Text(
                                        text = msg.text,
                                        color = if (isUser) OnAccentInk else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }

                                if (msg.matchedWorkerIds.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    msg.matchedWorkerIds.mapNotNull { id -> state.data.workers.find { it.id == id } }.forEach { w ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth(0.92f)
                                                .padding(vertical = 3.dp)
                                                .clickable { onOpenWorkerProfile(w.id) },
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(w.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Text("${w.category} • ${w.locality} • ${w.rating}★", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    IconButton(onClick = {
                                                        gate.guard("call professionals") {
                                                            IntentActions.dialWorker(context, w.phone)
                                                        }
                                                    }) {
                                                        Icon(Icons.Rounded.Phone, contentDescription = "Call ${w.name}", tint = BrandOrange)
                                                    }
                                                    IconButton(onClick = {
                                                        gate.guard("message professionals") {
                                                            IntentActions.openWhatsApp(context, w.phone, "Hi ${w.name}, matched via Builderco Concierge.")
                                                        }
                                                    }) {
                                                        Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp ${w.name}", tint = WhatsAppGreen)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = chatInput,
                            onValueChange = { chatInput = it },
                            placeholder = { Text("Describe the repair or job...") },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.weight(1f).testTag("concierge_chat_input")
                        )
                        FilledIconButton(
                            onClick = {
                                if (chatInput.isNotBlank()) {
                                    onSendChat(chatInput)
                                    chatInput = ""
                                }
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = BrandOrange),
                            modifier = Modifier.size(48.dp).testTag("concierge_send_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message", tint = OnAccentInk)
                        }
                    }
                }

                1 -> {
                    val locked = !gate.isSignedIn
                    val activeCallbacks = when (state.data.authSession?.role) {
                        UserRole.WORKER -> state.workerCallbacks
                        UserRole.AGENCY -> state.agencyDashboard.callbacks
                        else -> state.data.callbacks
                    }
                    LaunchedEffect(locked) {
                        if (locked) gate.requireSignIn("see your callbacks")
                    }
                    Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .guestLockBlur(locked),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(activeCallbacks, key = { it.id }) { cb ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${cb.clientName} → ${cb.workerName}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Surface(color = BrandOrangeSoft, shape = RoundedCornerShape(8.dp)) {
                                            Text(
                                                text = cb.status.uppercase(),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BrandOrange,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(cb.serviceNeeded, fontSize = 13.sp)
                                    Text("Preferred: ${cb.preferredTime} • Phone: ${cb.clientPhone}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("new", "contacted", "closed").forEach { st ->
                                            FilterChip(
                                                selected = cb.status == st,
                                                onClick = { onUpdateCallbackStatus(cb.id, st) },
                                                label = { Text(st.replaceFirstChar { it.uppercase() }, fontSize = 12.sp) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (locked) {
                        BcGuestLockOverlay(
                            title = "Sign in to see your callbacks",
                            body = "Requests, statuses and contact details stay with your Builderco account.",
                            onSignIn = { gate.requireSignIn("see your callbacks") }
                        )
                    }
                    }
                }
            }
        }
        }
    }
}
