package com.balaadithya123.app1.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.balaadithya123.app1.data.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

enum class VoiceCallPhase {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING
}

class VoiceCallEngine(
    private val context: Context,
    private val onTranscriptReady: (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsInitialized = false
    private var currentLanguage: AppLanguage = AppLanguage.ENGLISH
    private var pendingSpeakAfterInit: Pair<String, AppLanguage>? = null

    val speechRecognitionAvailable: Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    private val _phase = MutableStateFlow(VoiceCallPhase.IDLE)
    val phase: StateFlow<VoiceCallPhase> = _phase.asStateFlow()

    private val _isCallActive = MutableStateFlow(false)
    val isCallActive: StateFlow<Boolean> = _isCallActive.asStateFlow()

    private val _isHandsFree = MutableStateFlow(true)
    val isHandsFree: StateFlow<Boolean> = _isHandsFree.asStateFlow()

    private val _isMicMuted = MutableStateFlow(false)
    val isMicMuted: StateFlow<Boolean> = _isMicMuted.asStateFlow()

    private val _isSpeakerMuted = MutableStateFlow(false)
    val isSpeakerMuted: StateFlow<Boolean> = _isSpeakerMuted.asStateFlow()

    private val _rmsLevel = MutableStateFlow(0f)
    val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    private val _partialTranscript = MutableStateFlow("")
    val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    private val _ttsLangSupported = MutableStateFlow(true)
    val ttsLangSupported: StateFlow<Boolean> = _ttsLangSupported.asStateFlow()

    private val _engineNotice = MutableStateFlow<String?>(null)
    val engineNotice: StateFlow<String?> = _engineNotice.asStateFlow()

    init {
        initTts()
    }

    private fun initTts() {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                mainHandler.post {
                    ttsInitialized = status == TextToSpeech.SUCCESS
                    if (ttsInitialized) {
                        applyTtsLocale(currentLanguage)
                        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                mainHandler.post {
                                    _phase.value = VoiceCallPhase.SPEAKING
                                }
                            }

                            override fun onDone(utteranceId: String?) {
                                mainHandler.post {
                                    _phase.value = VoiceCallPhase.IDLE
                                    if (_isCallActive.value && _isHandsFree.value && !_isMicMuted.value && speechRecognitionAvailable) {
                                        mainHandler.postDelayed({
                                            if (_isCallActive.value && _phase.value == VoiceCallPhase.IDLE && !_isMicMuted.value) {
                                                startListeningInternal()
                                            }
                                        }, 320L)
                                    }
                                }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                mainHandler.post {
                                    _phase.value = VoiceCallPhase.IDLE
                                }
                            }
                        })
                        pendingSpeakAfterInit?.let { (text, lang) ->
                            pendingSpeakAfterInit = null
                            speakReply(text, lang)
                        }
                    } else {
                        _ttsLangSupported.value = false
                    }
                }
            }
        }.onFailure {
            ttsInitialized = false
            _ttsLangSupported.value = false
        }
    }

    fun setLanguage(language: AppLanguage) {
        currentLanguage = language
        if (ttsInitialized) {
            applyTtsLocale(language)
        }
    }

    private fun applyTtsLocale(language: AppLanguage) {
        val engine = tts ?: return
        val res = runCatching { engine.setLanguage(language.toLocale()) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        _ttsLangSupported.value = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
        if (!_ttsLangSupported.value) {
            runCatching { engine.setLanguage(AppLanguage.ENGLISH.toLocale()) }
        }
    }

    fun startCall(greetingText: String, language: AppLanguage) {
        currentLanguage = language
        _isCallActive.value = true
        _isMicMuted.value = false
        _engineNotice.value = null
        if (!speechRecognitionAvailable) {
            _engineNotice.value = "On-device mic recognition service unavailable — tap quick voice chips or type below while listening to voice replies."
        }
        speakReply(greetingText, language)
    }

    fun endCall() {
        _isCallActive.value = false
        _phase.value = VoiceCallPhase.IDLE
        _partialTranscript.value = ""
        _rmsLevel.value = 0f
        stopListeningInternal()
        runCatching { tts?.stop() }
    }

    fun toggleHandsFree() {
        _isHandsFree.value = !_isHandsFree.value
    }

    fun toggleMicMute() {
        val next = !_isMicMuted.value
        _isMicMuted.value = next
        if (next && _phase.value == VoiceCallPhase.LISTENING) {
            stopListeningInternal()
            _phase.value = VoiceCallPhase.IDLE
        } else if (!next && _isCallActive.value && _phase.value == VoiceCallPhase.IDLE) {
            startListening()
        }
    }

    fun toggleSpeakerMute() {
        val next = !_isSpeakerMuted.value
        _isSpeakerMuted.value = next
        if (next) {
            runCatching { tts?.stop() }
            if (_phase.value == VoiceCallPhase.SPEAKING) {
                _phase.value = VoiceCallPhase.IDLE
            }
        }
    }

    fun markThinking() {
        mainHandler.post {
            stopListeningInternal()
            _phase.value = VoiceCallPhase.THINKING
        }
    }

    fun startListening() {
        mainHandler.post {
            if (!_isCallActive.value) _isCallActive.value = true
            _isMicMuted.value = false
            runCatching { tts?.stop() }
            startListeningInternal()
        }
    }

    fun stopListening() {
        mainHandler.post {
            stopListeningInternal()
            if (_phase.value == VoiceCallPhase.LISTENING) {
                _phase.value = VoiceCallPhase.IDLE
            }
        }
    }

    fun speakReply(text: String, language: AppLanguage) {
        currentLanguage = language
        if (_isSpeakerMuted.value || text.isBlank()) {
            _phase.value = VoiceCallPhase.IDLE
            if (_isCallActive.value && _isHandsFree.value && !_isMicMuted.value && speechRecognitionAvailable) {
                mainHandler.postDelayed({
                    if (_isCallActive.value && _phase.value == VoiceCallPhase.IDLE && !_isMicMuted.value) {
                        startListeningInternal()
                    }
                }, 350L)
            }
            return
        }
        if (!ttsInitialized) {
            pendingSpeakAfterInit = text to language
            _phase.value = VoiceCallPhase.IDLE
            return
        }
        mainHandler.post {
            applyTtsLocale(language)
            val utteranceId = UUID.randomUUID().toString()
            val started = runCatching {
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            }.getOrNull()
            if (started != TextToSpeech.SUCCESS) {
                _phase.value = VoiceCallPhase.IDLE
            }
        }
    }

    private fun startListeningInternal() {
        if (!speechRecognitionAvailable) {
            _engineNotice.value = "Speech service unavailable on this device — use quick voice chips or type below."
            _phase.value = VoiceCallPhase.IDLE
            return
        }
        stopListeningInternal()
        _partialTranscript.value = ""
        _engineNotice.value = null

        val recognizer = runCatching {
            SpeechRecognizer.createSpeechRecognizer(context)
        }.getOrNull()

        if (recognizer == null) {
            _engineNotice.value = "Could not initialize microphone recognizer. Type or tap a quick prompt below."
            _phase.value = VoiceCallPhase.IDLE
            return
        }

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _phase.value = VoiceCallPhase.LISTENING
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {
                val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                _rmsLevel.value = normalized
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                _rmsLevel.value = 0f
            }

            override fun onError(error: Int) {
                _rmsLevel.value = 0f
                _phase.value = VoiceCallPhase.IDLE
                _partialTranscript.value = ""
                _engineNotice.value = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                        "Didn't catch that — tap the mic orb or pick a quick phrase."
                    SpeechRecognizer.ERROR_AUDIO, SpeechRecognizer.ERROR_CLIENT ->
                        "Mic busy or unavailable — you can tap quick phrases or type below."
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "Voice network slow — tap a quick phrase or type your request."
                    else -> "Voice input paused — tap mic to speak again."
                }
            }

            override fun onResults(results: Bundle?) {
                _rmsLevel.value = 0f
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val top = matches?.firstOrNull()?.trim().orEmpty()
                _partialTranscript.value = ""
                if (top.isNotBlank()) {
                    _phase.value = VoiceCallPhase.THINKING
                    onTranscriptReady(top)
                } else {
                    _phase.value = VoiceCallPhase.IDLE
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (partial.isNotBlank()) {
                    _partialTranscript.value = partial
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        speechRecognizer = recognizer

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, currentLanguage.bcp47)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, currentLanguage.bcp47)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, true)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }

        runCatching {
            _phase.value = VoiceCallPhase.LISTENING
            recognizer.startListening(intent)
        }.onFailure {
            _phase.value = VoiceCallPhase.IDLE
            _engineNotice.value = "Mic unavailable — tap quick voice phrases or type below."
        }
    }

    private fun stopListeningInternal() {
        runCatching {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
    }

    fun destroy() {
        mainHandler.post {
            _isCallActive.value = false
            stopListeningInternal()
            runCatching {
                tts?.stop()
                tts?.shutdown()
            }
            tts = null
        }
    }
}
