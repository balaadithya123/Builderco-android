package com.balaadithya123.app1.ui.screens.customer

import com.balaadithya123.app1.ui.design.LocalBarClearance
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.balaadithya123.app1.R
import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.components.BcGuestLockOverlay
import com.balaadithya123.app1.ui.components.IntentActions
import com.balaadithya123.app1.ui.components.LocalContactGate
import com.balaadithya123.app1.ui.components.guestLockBlur
import com.balaadithya123.app1.ui.design.AvatarInitials
import com.balaadithya123.app1.ui.design.BuilderBackground
import com.balaadithya123.app1.ui.design.BuilderButton
import com.balaadithya123.app1.ui.design.BuilderIconButton
import com.balaadithya123.app1.ui.design.ButtonVariant
import com.balaadithya123.app1.ui.design.EmptyState
import com.balaadithya123.app1.ui.design.FilterToggle
import com.balaadithya123.app1.ui.design.GlassSurface
import com.balaadithya123.app1.ui.design.ScreenHeader
import com.balaadithya123.app1.ui.design.SegmentedControl
import com.balaadithya123.app1.ui.design.Token
import com.balaadithya123.app1.ui.design.entrance
import com.balaadithya123.app1.ui.design.pressScale
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.i18n.LocalGlobalAssistantActions
import com.balaadithya123.app1.ui.theme.BuilderTheme

private val suggestions = listOf(
    "MCB tripping in kitchen",
    "AC not cooling in Adyar",
    "Bathroom tap leak repair",
    "2BHK deep cleaning"
)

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
    val s = LocalAppStrings.current
    val globalActions = LocalGlobalAssistantActions.current
    val colors = BuilderTheme.colors
    val type = BuilderTheme.type
    val dimens = BuilderTheme.dimens
    var selectedTab by remember { mutableStateOf(0) } // 0 = Assistant, 1 = Callbacks
    var chatInput by remember { mutableStateOf("") }
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // Room for the floating nav bar, which sits over the bottom of the screen.
    val navSpace = maxOf(LocalBarClearance.current, navBottom) + 8.dp

    val role = state.data.authSession?.role
    val callbacks = when (role) {
        UserRole.WORKER -> state.workerCallbacks
        UserRole.AGENCY -> state.agencyDashboard.callbacks
        else -> state.data.callbacks
    }

    val listState = rememberLazyListState()
    LaunchedEffect(state.chatMessages.size) {
        // Index 0 is the suggestion row, so the newest message is at index size.
        if (state.chatMessages.size > 1) listState.animateScrollToItem(state.chatMessages.size)
    }

    fun send() {
        if (chatInput.isNotBlank()) {
            onSendChat(chatInput)
            chatInput = ""
        }
    }

    BuilderBackground(modifier = modifier) {
        Box(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                ScreenHeader(title = s.messagesTitle, subtitle = s.messagesSubtitle) {
                    val interaction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .size(dimens.touch)
                            .pressScale(interaction, 0.9f)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                onClickLabel = s.appLanguageLabel,
                                role = Role.Button,
                                onClick = globalActions.onOpenLanguagePicker
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(dimens.iconButton)
                                .clip(CircleShape)
                                .background(colors.iconButtonBg)
                                .border(1.dp, colors.line, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(s.language.code.uppercase(), style = type.link, color = colors.ink, maxLines = 1)
                        }
                    }
                    if (selectedTab == 0) {
                        BuilderIconButton(
                            iconRes = R.drawable.ph_arrow_counter_clockwise_regular,
                            contentDescription = s.resetLabel,
                            onClick = onResetChat,
                            modifier = Modifier.testTag("reset_chat_button")
                        )
                    }
                }

                SegmentedControl(
                    options = listOf(s.conciergeTab, "${s.callbacksTab} (${callbacks.size})"),
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    testTags = listOf("messages_tab_concierge", "messages_tab_callbacks")
                )

                if (selectedTab == 0) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        item(key = "suggestions") {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                suggestions.forEach { chip ->
                                    FilterToggle(text = chip, selected = false, onClick = { onSendChat(chip) })
                                }
                            }
                        }
                        items(state.chatMessages, key = { it.id }) { msg ->
                            val isUser = msg.sender == "user"
                            val shape = if (isUser) {
                                RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
                            } else {
                                RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
                            }
                            Column(
                                modifier = Modifier.fillMaxWidth().entrance(0),
                                horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    style = type.body,
                                    color = if (isUser) colors.onAccent else colors.ink,
                                    modifier = Modifier
                                        .widthIn(max = 300.dp)
                                        .clip(shape)
                                        .background(if (isUser) colors.accent else colors.white)
                                        .border(1.dp, if (isUser) colors.accent else colors.line, shape)
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                                msg.matchedWorkerIds
                                    .mapNotNull { id -> state.data.workers.find { it.id == id } }
                                    .forEach { w ->
                                        MatchedProCard(
                                            worker = w,
                                            onOpen = { onOpenWorkerProfile(w.id) },
                                            onCall = {
                                                gate.guard("call professionals") {
                                                    IntentActions.dialWorker(context, w.phone)
                                                }
                                            },
                                            onWhatsApp = {
                                                gate.guard("message professionals") {
                                                    IntentActions.openWhatsApp(
                                                        context,
                                                        w.phone,
                                                        "Hi ${w.name}, matched via Builderco Concierge."
                                                    )
                                                }
                                            }
                                        )
                                    }
                            }
                        }
                    }

                    Composer(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        placeholder = s.chatInputPlaceholder,
                        onSend = { send() },
                        modifier = Modifier
                            .imePadding()
                            .padding(bottom = if (imeVisible) 8.dp else navSpace)
                    )
                } else {
                    val locked = !gate.isSignedIn
                    Box(Modifier.fillMaxSize()) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().guestLockBlur(locked),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(top = 12.dp, bottom = navSpace + 12.dp)
                        ) {
                            if (callbacks.isEmpty()) {
                                item(key = "empty") {
                                    EmptyState(
                                        iconRes = R.drawable.ph_bell_ringing_duotone,
                                        title = "No callbacks yet",
                                        body = "Request a callback from a pro's profile and it shows up here."
                                    )
                                }
                            }
                            items(callbacks, key = { it.id }) { cb ->
                                CallbackCard(cb, onUpdateCallbackStatus)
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

/** A matched pro inside the chat. Name and area get the full card width. */
@Composable
private fun MatchedProCard(
    worker: Worker,
    onOpen: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit
) {
    val colors = BuilderTheme.colors
    val type = BuilderTheme.type
    GlassSurface(
        modifier = Modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarInitials(worker.name)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        worker.name,
                        style = type.title,
                        color = colors.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${worker.category} \u00b7 ${worker.locality}",
                        style = type.label,
                        color = colors.ink2,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Token("\u2605 ${worker.rating}", tint = colors.accentText)
                Token("\u20b9${worker.dailyRate}/day")
                if (worker.verified) Token("Verified", tint = colors.ok)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BuilderButton(
                    text = "Call",
                    onClick = onCall,
                    modifier = Modifier.weight(1f),
                    iconRes = R.drawable.ph_phone_fill,
                    height = 44.dp
                )
                BuilderButton(
                    text = "WhatsApp",
                    onClick = onWhatsApp,
                    modifier = Modifier.weight(1f),
                    variant = ButtonVariant.Secondary,
                    iconRes = R.drawable.ph_whatsapp_logo_fill,
                    iconTint = colors.ok,
                    height = 44.dp
                )
            }
        }
    }
}

@Composable
private fun CallbackCard(cb: CallbackRequest, onUpdateStatus: (String, String) -> Unit) {
    val colors = BuilderTheme.colors
    val type = BuilderTheme.type
    GlassSurface(contentPadding = PaddingValues(16.dp)) {
        Column(
            Modifier.fillMaxWidth().animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${cb.clientName} \u2192 ${cb.workerName}",
                    style = type.title,
                    color = colors.ink,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Token(cb.status.uppercase(), tint = colors.accentText)
            }
            Text(cb.serviceNeeded, style = type.body, color = colors.ink)
            Text(
                "Preferred: ${cb.preferredTime} \u00b7 Phone: ${cb.clientPhone}",
                style = type.label,
                color = colors.ink2
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("new", "contacted", "closed").forEach { status ->
                    FilterToggle(
                        text = status.replaceFirstChar { it.uppercase() },
                        selected = cb.status == status,
                        onClick = { onUpdateStatus(cb.id, status) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/** Astryx-style chat composer: one field with the send button inside it. */
@Composable
private fun Composer(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onSend: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BuilderTheme.colors
    val type = BuilderTheme.type
    val shape = RoundedCornerShape(24.dp)
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, shape)
            .clip(shape)
            .background(colors.white)
            .border(1.dp, colors.line, shape)
            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            maxLines = 4,
            textStyle = type.inputText.copy(color = colors.ink),
            cursorBrush = SolidColor(colors.accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSend() }),
            modifier = Modifier.weight(1f).testTag("concierge_chat_input"),
            decorationBox = { inner ->
                Box(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(vertical = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = type.inputText,
                            color = colors.ink2.copy(alpha = 0.8f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    inner()
                }
            }
        )
        Spacer(Modifier.width(8.dp))
        val press = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .size(44.dp)
                .pressScale(press, 0.88f)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(colors.orbInner, colors.orbOuter)))
                .clickable(interactionSource = press, indication = null, role = Role.Button, onClick = onSend)
                .testTag("concierge_send_button"),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ph_paper_plane_right_fill),
                contentDescription = "Send message",
                modifier = Modifier.size(20.dp),
                colorFilter = ColorFilter.tint(colors.onAccent)
            )
        }
    }
}
