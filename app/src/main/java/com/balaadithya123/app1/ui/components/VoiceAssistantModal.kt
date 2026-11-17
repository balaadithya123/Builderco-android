package com.balaadithya123.app1.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.balaadithya123.app1.BuildConfig
import com.balaadithya123.app1.data.AppLanguage
import com.balaadithya123.app1.data.Worker
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.theme.*
import com.balaadithya123.app1.voice.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceAssistantCallSheet(
    state: AppUiState,
    currentLanguage: AppLanguage,
    callbacks: VoiceActionCallbacks,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isDark = MaterialTheme.colorScheme.background == DarkBackground || isSystemInDarkTheme()
    val systemDark = isSystemInDarkTheme()
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var activeLanguage by remember(currentLanguage) { mutableStateOf(currentLanguage) }
    val turns = remember {
        mutableStateListOf(
            VoiceTurn(
                id = "greet-init",
                isUser = false,
                text = VoiceReplyTemplates.greetingFor(currentLanguage, state.activeRolePreference),
                language = currentLanguage
            )
        )
    }
    var typedInput by remember { mutableStateOf("") }
    var callSeconds by remember { mutableIntStateOf(0) }
    var pendingStartListeningAfterPerm by remember { mutableStateOf(false) }

    lateinit var engineRef: VoiceCallEngine

    fun handleUtterance(spokenText: String) {
        val clean = spokenText.trim()
        if (clean.isBlank()) return
        turns.add(
            VoiceTurn(
                id = "user-${System.currentTimeMillis()}",
                isUser = true,
                text = clean,
                language = activeLanguage
            )
        )
        engineRef.markThinking()
        scope.launch {
            val (replyTurn, updatedLang) = VoiceAssistantProcessor.processUtterance(
                utterance = clean,
                currentLanguage = activeLanguage,
                state = state,
                isSystemDark = systemDark,
                callbacks = callbacks,
                vercelBaseUrl = state.data.vercelBaseUrl.ifBlank { BuildConfig.VERCEL_BASE_URL }
            )
            activeLanguage = updatedLang
            turns.add(replyTurn)
            engineRef.speakReply(replyTurn.text, updatedLang)
        }
    }

    engineRef = remember(context) {
        VoiceCallEngine(
            context = context,
            onTranscriptReady = { recognized ->
                handleUtterance(recognized)
            }
        )
    }

    val phase by engineRef.phase.collectAsState()
    val isCallActive by engineRef.isCallActive.collectAsState()
    val isHandsFree by engineRef.isHandsFree.collectAsState()
    val isMicMuted by engineRef.isMicMuted.collectAsState()
    val isSpeakerMuted by engineRef.isSpeakerMuted.collectAsState()
    val rmsLevel by engineRef.rmsLevel.collectAsState()
    val partialTranscript by engineRef.partialTranscript.collectAsState()
    val ttsLangSupported by engineRef.ttsLangSupported.collectAsState()
    val engineNotice by engineRef.engineNotice.collectAsState()

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (pendingStartListeningAfterPerm) {
                pendingStartListeningAfterPerm = false
                if (!isCallActive) {
                    engineRef.startCall(VoiceReplyTemplates.greetingFor(activeLanguage, state.activeRolePreference), activeLanguage)
                } else {
                    engineRef.startListening()
                }
            }
        } else {
            pendingStartListeningAfterPerm = false
            engineRef.startCall(VoiceReplyTemplates.greetingFor(activeLanguage, state.activeRolePreference), activeLanguage)
        }
    }

    fun startOrListenWithPermission() {
        val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (!hasMic) {
            pendingStartListeningAfterPerm = true
            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        if (!isCallActive) {
            engineRef.startCall(VoiceReplyTemplates.greetingFor(activeLanguage, state.activeRolePreference), activeLanguage)
        } else if (phase == VoiceCallPhase.LISTENING) {
            engineRef.stopListening()
        } else {
            engineRef.startListening()
        }
    }

    // Auto-scroll conversation as turns arrive
    LaunchedEffect(turns.size) {
        if (turns.isNotEmpty()) {
            listState.animateScrollToItem(turns.lastIndex)
        }
    }

    // Call duration timer while call is active
    LaunchedEffect(isCallActive) {
        if (isCallActive) {
            callSeconds = 0
            while (true) {
                delay(1000L)
                callSeconds++
            }
        } else {
            callSeconds = 0
        }
    }

    // Start live greeting right when sheet opens if mic granted, or greet cleanly
    LaunchedEffect(Unit) {
        engineRef.setLanguage(activeLanguage)
        val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (hasMic) {
            engineRef.startCall(turns.first().text, activeLanguage)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            engineRef.destroy()
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = {
            engineRef.endCall()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = if (isDark) Color(0xFF121218) else Color(0xFFFFFBF7),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Top Call Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (isCallActive) Color(0xFF059669).copy(alpha = 0.18f) else BrandOrangeSoft,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, if (isCallActive) Color(0xFF34D399) else BrandOrange.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isCallActive) Color(0xFF10B981) else BrandOrange)
                            )
                            Text(
                                text = if (isCallActive) {
                                    val mins = callSeconds / 60
                                    val secs = callSeconds % 60
                                    "${s.voiceLiveBadge} • ${"%02d:%02d".format(mins, secs)}"
                                } else s.voiceAssistantTitle,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCallActive) (if (isDark) Color(0xFF34D399) else Color(0xFF047857)) else BrandOrange
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = isHandsFree,
                        onClick = { engineRef.toggleHandsFree() },
                        label = {
                            Text(
                                text = if (isHandsFree) s.handsFreeCallOn else s.handsFreeCallOff,
                                fontSize = 11.sp
                            )
                        },
                        modifier = Modifier.testTag("voice_hands_free_toggle")
                    )
                    IconButton(
                        onClick = {
                            engineRef.endCall()
                            onDismiss()
                        },
                        modifier = Modifier.testTag("voice_modal_close")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Voice Call")
                    }
                }
            }

            // 6-Language Switcher Strip inside Voice Call
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == activeLanguage
                    FilterChip(
                        selected = selected,
                        onClick = {
                            activeLanguage = lang
                            engineRef.setLanguage(lang)
                            callbacks.onSwitchLanguage(lang)
                            val switchMsg = VoiceReplyTemplates.languageSwitchedReply(lang)
                            turns.add(
                                VoiceTurn(
                                    id = "lang-${System.currentTimeMillis()}",
                                    isUser = false,
                                    text = switchMsg,
                                    language = lang,
                                    actionBadge = lang.nativeLabel
                                )
                            )
                            engineRef.speakReply(switchMsg, lang)
                        },
                        label = {
                            Text(
                                text = lang.nativeLabel,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        },
                        modifier = Modifier.testTag("voice_lang_${lang.code}")
                    )
                }
            }

            // Animated Voice Orb & Live Caption Strip
            VoiceCallOrbHeader(
                phase = phase,
                rmsLevel = rmsLevel,
                partialTranscript = partialTranscript,
                engineNotice = engineNotice,
                ttsSupported = ttsLangSupported,
                language = activeLanguage,
                isCallActive = isCallActive
            )

            // Live Conversation Transcript with Real Action & Worker Cards
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(turns, key = { it.id }) { turn ->
                    VoiceTurnBubble(
                        turn = turn,
                        isDark = isDark,
                        onOpenWorkerProfile = { workerId ->
                            engineRef.endCall()
                            onDismiss()
                            callbacks.onOpenWorkerProfile(workerId)
                        },
                        onSearchCategory = { query, cat ->
                            engineRef.endCall()
                            onDismiss()
                            callbacks.onSearchWorkers(query, cat)
                        },
                        onNavigateRoute = { route ->
                            engineRef.endCall()
                            onDismiss()
                            callbacks.onNavigateRoute(route)
                        }
                    )
                }
            }

            // Everyday Spoken Quick Starters
            Text(
                text = s.trySayingLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VoiceReplyTemplates.starterPrompts(activeLanguage, state.activeRolePreference).forEach { prompt ->
                    AssistChip(
                        onClick = { handleUtterance(prompt) },
                        label = { Text(prompt, fontSize = 11.sp) }
                    )
                }
            }

            // Text fallback input bar (for noisy environments or devices without Google Speech engine)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = typedInput,
                    onValueChange = { typedInput = it },
                    placeholder = { Text(s.typeOrSpeakHint, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (typedInput.isNotBlank()) {
                            val msg = typedInput
                            typedInput = ""
                            handleUtterance(msg)
                        }
                    }),
                    modifier = Modifier.weight(1f).testTag("voice_text_fallback_input")
                )
                FilledIconButton(
                    onClick = {
                        if (typedInput.isNotBlank()) {
                            val msg = typedInput
                            typedInput = ""
                            handleUtterance(msg)
                        }
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = BrandOrange),
                    modifier = Modifier.size(48.dp).testTag("voice_text_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.White)
                }
            }

            // Call Control Dock (Mute Mic | Big Speak/Listen Orb | Mute Speaker | Hang Up)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = if (isDark) Color(0xFF1D1D26) else Color(0xFF201E1C),
                border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { engineRef.toggleMicMute() },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isMicMuted) DangerRose.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f))
                            .testTag("voice_mic_mute_btn")
                    ) {
                        Icon(
                            imageVector = if (isMicMuted) Icons.Rounded.MicOff else Icons.Rounded.MicNone,
                            contentDescription = "Mute Mic",
                            tint = if (isMicMuted) Color(0xFFFB7185) else Color.White
                        )
                    }

                    // Primary Push-to-Talk / Live Mic Orb
                    val orbColor = when (phase) {
                        VoiceCallPhase.LISTENING -> Color(0xFF10B981)
                        VoiceCallPhase.SPEAKING -> BrandCoral
                        VoiceCallPhase.THINKING -> WarningAmber
                        VoiceCallPhase.IDLE -> BrandOrange
                    }
                    Surface(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .clickable { startOrListenWithPermission() }
                            .testTag("voice_primary_mic_orb"),
                        shape = CircleShape,
                        color = orbColor,
                        shadowElevation = 8.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when (phase) {
                                    VoiceCallPhase.LISTENING -> Icons.Rounded.GraphicEq
                                    VoiceCallPhase.SPEAKING -> Icons.AutoMirrored.Rounded.VolumeUp
                                    VoiceCallPhase.THINKING -> Icons.Rounded.AutoAwesome
                                    VoiceCallPhase.IDLE -> Icons.Rounded.Mic
                                },
                                contentDescription = s.tapMicToTalk,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = { engineRef.toggleSpeakerMute() },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isSpeakerMuted) DangerRose.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f))
                            .testTag("voice_speaker_mute_btn")
                    ) {
                        Icon(
                            imageVector = if (isSpeakerMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = if (isSpeakerMuted) s.speakerMuted else s.speakerOn,
                            tint = if (isSpeakerMuted) Color(0xFFFB7185) else Color.White
                        )
                    }

                    IconButton(
                        onClick = {
                            engineRef.endCall()
                            onDismiss()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE11D48))
                            .testTag("voice_end_call_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = s.endCall,
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceCallOrbHeader(
    phase: VoiceCallPhase,
    rmsLevel: Float,
    partialTranscript: String,
    engineNotice: String?,
    ttsSupported: Boolean,
    language: AppLanguage,
    isCallActive: Boolean
) {
    val s = LocalAppStrings.current
    val infinite = rememberInfiniteTransition(label = "voice_orb_pulse")
    val breath by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val dynamicScale = when (phase) {
        VoiceCallPhase.LISTENING -> 1f + (rmsLevel * 0.25f)
        VoiceCallPhase.SPEAKING -> breath
        VoiceCallPhase.THINKING -> breath * 0.98f
        VoiceCallPhase.IDLE -> 1f
    }
    val ringColor = when (phase) {
        VoiceCallPhase.LISTENING -> Color(0xFF10B981)
        VoiceCallPhase.SPEAKING -> BrandOrange
        VoiceCallPhase.THINKING -> WarningAmber
        VoiceCallPhase.IDLE -> if (isCallActive) BrandOrange.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(18.dp),
        color = ringColor.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, ringColor.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .scale(dynamicScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(ringColor.copy(alpha = 0.45f), ringColor.copy(alpha = 0.08f))
                            )
                        )
                )
                Surface(
                    modifier = Modifier.size(30.dp),
                    shape = CircleShape,
                    color = ringColor
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when (phase) {
                                VoiceCallPhase.LISTENING -> Icons.Rounded.Mic
                                VoiceCallPhase.SPEAKING -> Icons.Rounded.GraphicEq
                                VoiceCallPhase.THINKING -> Icons.Rounded.AutoAwesome
                                VoiceCallPhase.IDLE -> Icons.Rounded.SupportAgent
                            },
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = when (phase) {
                        VoiceCallPhase.LISTENING -> s.listeningNow
                        VoiceCallPhase.THINKING -> s.thinkingNow
                        VoiceCallPhase.SPEAKING -> s.speakingNow
                        VoiceCallPhase.IDLE -> s.tapMicToTalk
                    },
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val sub = when {
                    partialTranscript.isNotBlank() -> "\"$partialTranscript\""
                    !engineNotice.isNullOrBlank() -> engineNotice
                    !ttsSupported && language != AppLanguage.ENGLISH ->
                        "${language.nativeLabel} voice pack missing on device — showing text replies."
                    else -> "${language.nativeLabel} (${language.bcp47})"
                }
                Text(
                    text = sub,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun VoiceTurnBubble(
    turn: VoiceTurn,
    isDark: Boolean,
    onOpenWorkerProfile: (String) -> Unit,
    onSearchCategory: (String, String) -> Unit,
    onNavigateRoute: (com.balaadithya123.app1.ui.navigation.AppRoute) -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (turn.isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (turn.isUser) BrandOrange else (if (isDark) Color(0xFF1E1E28) else MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
            border = if (turn.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.widthIn(max = 315.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (!turn.isUser && !turn.actionBadge.isNullOrBlank()) {
                    Surface(
                        color = VerifiedEmerald.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = VerifiedEmerald, modifier = Modifier.size(12.dp))
                            Text(turn.actionBadge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = VerifiedEmerald)
                        }
                    }
                }
                Text(
                    text = turn.text,
                    color = if (turn.isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        }

        if (turn.matchedWorkers.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            turn.matchedWorkers.forEach { w: Worker ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.94f)
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(14.dp))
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
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(onClick = { IntentActions.dialWorker(context, w.phone) }) {
                                Icon(Icons.Rounded.Phone, contentDescription = "Call ${w.name}", tint = BrandOrange)
                            }
                            IconButton(onClick = {
                                IntentActions.openWhatsApp(context, w.phone, "Hi ${w.name}, matched via Builderco Voice Assistant.")
                            }) {
                                Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp ${w.name}", tint = WhatsAppGreen)
                            }
                        }
                    }
                }
            }
        }

        if (turn.searchCategory != null || turn.targetRoute != null) {
            Spacer(modifier = Modifier.height(4.dp))
            AssistChip(
                onClick = {
                    val route = turn.targetRoute
                    if (route != null) {
                        onNavigateRoute(route)
                    } else {
                        onSearchCategory(turn.searchQuery.orEmpty(), turn.searchCategory.orEmpty())
                    }
                },
                label = {
                    Text(
                        text = if (turn.targetRoute != null) "Open Screen" else "See All ${turn.searchCategory?.ifBlank { "Pros" }}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandOrange
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(14.dp))
                }
            )
        }
    }
}
