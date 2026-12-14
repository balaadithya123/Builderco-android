package com.balaadithya123.app1.ui.screens.worker

import android.Manifest
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.theme.*
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceOnboardingScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onExtractProfile: (String, Boolean) -> Unit,
    onSaveExtractedWorker: (String, String, String, String, Int, Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedLang by remember { mutableStateOf("English") }
    var isRecording by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var audioNote by remember { mutableStateOf<String?>(null) }
    var manualTranscript by remember { mutableStateOf("") }

    val extracted = state.extractedVoiceProfile
    var fullName by remember(extracted) { mutableStateOf(extracted?.fullName ?: "") }
    var category by remember(extracted) {
        mutableStateOf(extracted?.serviceCategories?.firstOrNull()?.replaceFirstChar { it.uppercase() } ?: "Electrician")
    }
    var area by remember(extracted) { mutableStateOf(extracted?.serviceArea ?: state.data.selectedLocation) }
    var years by remember(extracted) { mutableStateOf((extracted?.yearsExperience ?: 5).toString()) }
    var phone by remember { mutableStateOf("") }
    var dailyRate by remember { mutableStateOf("800") }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runCatching {
                val outFile = File(context.cacheDir, "voice_onboard_${System.currentTimeMillis()}.m4a")
                val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    MediaRecorder(context)
                } else {
                    @Suppress("DEPRECATION")
                    MediaRecorder()
                }
                mr.setAudioSource(MediaRecorder.AudioSource.MIC)
                mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                mr.setOutputFile(outFile.absolutePath)
                mr.prepare()
                mr.start()
                recorder = mr
                isRecording = true
                audioNote = "Recording live in $selectedLang... Tap Stop when done."
            }.onFailure {
                isRecording = false
                audioNote = "Emulator mic unavailable — using $selectedLang sample voice parser."
                onExtractProfile(selectedLang, true)
            }
        } else {
            audioNote = "Microphone permission denied. Pick a sample transcript chip or type below."
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { recorder?.stop(); recorder?.release() }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Voice Onboarding", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("voice_back_button")) {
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
                            "Sample Local Parser Mode: Firebase AI Logic was declined, so voice transcripts use deterministic local extraction.",
                            fontSize = 12.sp,
                            color = BrandCoral
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("1. Choose Language & Speak", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("English", "தமிழ்", "हिन्दी", "తెలుగు", "മലയാളം", "ಕನ್ನಡ").forEach { lang ->
                                FilterChip(
                                    selected = selectedLang == lang,
                                    onClick = { selectedLang = lang },
                                    label = { Text(lang) }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (!isRecording) {
                                    micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                } else {
                                    runCatching { recorder?.stop(); recorder?.release() }
                                    recorder = null
                                    isRecording = false
                                    audioNote = "Audio captured — extracting profile fields..."
                                    onExtractProfile(selectedLang, true)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isRecording) DangerRose else BrandOrange),
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("voice_record_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic, contentDescription = "Record Voice", tint = OnAccentInk)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isRecording) "Stop & Extract Profile" else "Record 60s Voice Intro", color = OnAccentInk, fontWeight = FontWeight.Bold)
                        }

                        audioNote?.let { Text(it, fontSize = 12.sp, color = BrandOrange) }

                        Text("Or test with a spoken sample:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AssistChip(onClick = { onExtractProfile("English electrician Chennai 8 yrs", false) }, label = { Text("English") })
                            AssistChip(onClick = { onExtractProfile("தமிழ்", true) }, label = { Text("தமிழ்") })
                            AssistChip(onClick = { onExtractProfile("हिन्दी", true) }, label = { Text("हिन्दी") })
                            AssistChip(onClick = { onExtractProfile("తెలుగు", true) }, label = { Text("తెలుగు") })
                            AssistChip(onClick = { onExtractProfile("മലയാളം", true) }, label = { Text("മലയാളം") })
                            AssistChip(onClick = { onExtractProfile("ಕನ್ನಡ", true) }, label = { Text("ಕನ್ನಡ") })
                        }

                        OutlinedTextField(
                            value = manualTranscript,
                            onValueChange = { manualTranscript = it },
                            label = { Text("Paste / Type Spoken Intro") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = { if (manualTranscript.isNotBlank()) onExtractProfile(manualTranscript, false) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Extract From Text")
                        }
                    }
                }
            }

            if (extracted != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("2. Review & Publish Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Transcript: \"${extracted.rawTranscript}\"", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Trade Category") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Service Area") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = years, onValueChange = { years = it }, label = { Text("Years Exp") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = dailyRate, onValueChange = { dailyRate = it }, label = { Text("Daily Rate ₹") }, modifier = Modifier.weight(1f))
                            }
                            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("10-digit WhatsApp Phone") }, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    onSaveExtractedWorker(
                                        fullName.ifBlank { extracted.fullName },
                                        category,
                                        area,
                                        phone.ifBlank { "9840099887" },
                                        years.toIntOrNull() ?: 5,
                                        dailyRate.toIntOrNull() ?: 800,
                                        ""
                                    )
                                    onBack()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("publish_voice_worker_button")
                            ) {
                                Text("Save & Publish Worker Profile", color = OnAccentInk, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
