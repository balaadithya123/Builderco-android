package com.balaadithya123.app1.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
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
import com.balaadithya123.app1.ui.components.design.BcMiniProCard
import com.balaadithya123.app1.ui.components.design.BcSegmentedTabs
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
    // The floating nav island owns the bottom of the window; when the keyboard
    // is open the composer rides the IME instead and the island gap collapses.
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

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
                    Text(s.messagesTitle, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 21.sp)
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

            val displayedCallbacksCount = when (state.data.authSession?.role) {
                UserRole.WORKER -> state.workerCallbacks.size
                UserRole.AGENCY -> state.agencyDashboard.callbacks.size
                else -> state.data.callbacks.size
            }
            BcSegmentedTabs(
                labels = listOf(s.conciergeTab, "${s.callbacksTab} ($displayedCallbacksCount)"),
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                icons = listOf(Icons.Rounded.AutoAwesome, Icons.Rounded.CalendarMonth),
                testTags = listOf("messages_tab_concierge", "messages_tab_callbacks")
            )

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
                            // Sent messages get a bottom-right tail, the concierge
                            // a bottom-left one, so the two sides read apart.
                            val bubbleShape = if (isUser) {
                                RoundedCornerShape(18.dp, 18.dp, 6.dp, 18.dp)
                            } else {
                                RoundedCornerShape(18.dp, 18.dp, 18.dp, 6.dp)
                            }
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                            ) {
                                Surface(
                                    color = if (isUser) BrandOrange else MaterialTheme.colorScheme.surface,
                                    shape = bubbleShape,
                                    border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    shadowElevation = 0.dp,
                                    modifier = Modifier
                                        .widthIn(max = 310.dp)
                                        .then(
                                            if (isUser) {
                                                Modifier.shadow(
                                                    elevation = 8.dp,
                                                    shape = bubbleShape,
                                                    ambientColor = BrandOrange.copy(alpha = 0.30f),
                                                    spotColor = BrandOrange.copy(alpha = 0.45f)
                                                )
                                            } else {
                                                Modifier
                                            }
                                        )
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(bubbleShape)
                                            .then(
                                                if (isUser) {
                                                    Modifier.background(
                                                        Brush.linearGradient(
                                                            listOf(BrandOrange, BrandOrangeDeep)
                                                        )
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            )
                                    ) {
                                        Text(
                                            text = msg.text,
                                            color = if (isUser) OnAccentInk else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 14.sp,
                                            lineHeight = 19.sp,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                                        )
                                    }
                                }

                                if (msg.matchedWorkerIds.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    msg.matchedWorkerIds.mapNotNull { id -> state.data.workers.find { it.id == id } }.forEach { w ->
                                        BcMiniProCard(
                                            worker = w,
                                            onOpen = { onOpenWorkerProfile(w.id) },
                                            onCall = { IntentActions.dialWorker(context, w.phone) },
                                            onWhatsApp = {
                                                IntentActions.openWhatsApp(
                                                    context,
                                                    w.phone,
                                                    "Hi ${w.name}, matched via Builderco Concierge."
                                                )
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth(0.94f)
                                                .padding(vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    ConciergeComposer(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        placeholder = s.chatInputPlaceholder,
                        imeVisible = imeVisible,
                        onSend = {
                            if (chatInput.isNotBlank()) {
                                onSendChat(chatInput)
                                chatInput = ""
                            }
                        }
                    )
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
                        contentPadding = PaddingValues(bottom = 120.dp)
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

/**
 * Concierge composer.
 *
 * Two constraints shape it:
 *  - the floating nav island owns the bottom 88dp of the window, so the shell
 *    keeps a matching gap while the keyboard is closed;
 *  - `imePadding()` lifts the whole bar above the soft keyboard, so the field
 *    you are typing into never disappears behind it.
 *
 * The shell is a warm accent-tinted card with a sparkle chip and a raised send
 * orb instead of the stock outlined text field.
 */
@Composable
private fun ConciergeComposer(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    imeVisible: Boolean,
    onSend: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .padding(bottom = if (imeVisible) 10.dp else 112.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = BrandOrange.copy(alpha = 0.30f),
                    spotColor = BrandOrange.copy(alpha = 0.45f)
                ),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.28f)),
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            listOf(
                                BrandOrange.copy(alpha = 0.16f),
                                BrandOrange.copy(alpha = 0.03f)
                            )
                        )
                    )
                    .padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(BrandOrange.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = BrandOrange,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = BodyFontFamily,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(BrandOrange),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("concierge_chat_input"),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 13.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }
        }

        Box(
            modifier = Modifier
                .size(52.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = CircleShape,
                    ambientColor = BrandOrange.copy(alpha = 0.35f),
                    spotColor = BrandOrange.copy(alpha = 0.50f)
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(BrandOrange, BrandOrangeDeep))
                )
                .clickable(onClick = onSend)
                .testTag("concierge_send_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = "Send message",
                tint = OnAccentInk,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
