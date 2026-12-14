package com.balaadithya123.app1.voice

import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.remote.*
import com.balaadithya123.app1.data.seed.*
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.navigation.AppRoute

data class VoiceTurn(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val language: AppLanguage,
    val actionBadge: String? = null,
    val matchedWorkers: List<Worker> = emptyList(),
    val targetRoute: AppRoute? = null,
    val searchCategory: String? = null,
    val searchQuery: String? = null
)

data class VoiceActionCallbacks(
    val onSwitchLanguage: (AppLanguage) -> Unit,
    val onToggleDarkMode: (Boolean) -> Unit,
    val onSearchWorkers: (query: String, category: String) -> Unit,
    val onOpenWorkerProfile: (workerId: String) -> Unit,
    val onAddReminder: (title: String, category: String, frequencyDays: Int) -> Unit,
    val onToggleWorkerAvailability: (workerId: String, available: Boolean, urgent: Boolean) -> Unit,
    val onUpdateProjectStatus: (projectId: String, status: String) -> Unit,
    val onNavigateRoute: (AppRoute) -> Unit
)

object VoiceAssistantProcessor {

    suspend fun processUtterance(
        utterance: String,
        currentLanguage: AppLanguage,
        state: AppUiState,
        isSystemDark: Boolean,
        callbacks: VoiceActionCallbacks,
        vercelBaseUrl: String
    ): Pair<VoiceTurn, AppLanguage> {
        val clean = utterance.trim()
        val lower = clean.lowercase()
        val role = state.activeRolePreference

        // 1. Check if user asked to switch language by voice
        val requestedLang = detectLanguageSwitchIntent(lower)
        if (requestedLang != null) {
            callbacks.onSwitchLanguage(requestedLang)
            return VoiceTurn(
                id = "va-${System.currentTimeMillis()}",
                isUser = false,
                text = VoiceReplyTemplates.languageSwitchedReply(requestedLang),
                language = requestedLang,
                actionBadge = "${requestedLang.nativeLabel} ON"
            ) to requestedLang
        }

        // 2. Worker-specific real actions ("Do the work")
        if (role == UserRole.WORKER) {
            val workerTurn = tryHandleWorkerAction(lower, clean, currentLanguage, state, callbacks)
            if (workerTurn != null) return workerTurn to currentLanguage
        }

        // 3. Agency-specific real queries & navigation
        if (role == UserRole.AGENCY) {
            val agencyTurn = tryHandleAgencyAction(lower, currentLanguage, state, callbacks)
            if (agencyTurn != null) return agencyTurn to currentLanguage
        }

        // 4. Add home maintenance reminder
        if (containsAny(lower, "remind", "reminder", "ரிமைண்டர்", "ஞாபக", "रिमाइंडर", "याद", "రిమైండర్", "గుర్తు", "റിമൈൻഡർ", "ഓർമ്മ", "ರಿಮೈಂಡರ್", "ನೆನಪ")) {
            val cat = detectCategory(lower).ifBlank { "General" }
            val title = buildReminderTitle(cat, clean, currentLanguage)
            callbacks.onAddReminder(title, cat, 90)
            val reply = when (currentLanguage) {
                AppLanguage.TAMIL -> "சரிங்க! '$title' ரிமைண்டர் உங்க புக்கிங்ஸ் பக்கத்துல சேவ் பண்ணிட்டேன்."
                AppLanguage.HINDI -> "हो गया! '$title' का रिमाइंडर आपकी बुकिंग में सेव कर दिया है।"
                AppLanguage.TELUGU -> "అయిపోయింది! '$title' రిమైండర్ మీ బుకింగ్స్‌లో సేవ్ చేశాను."
                AppLanguage.MALAYALAM -> "ശരി! '$title' റിമൈൻഡർ നിങ്ങളുടെ ബുക്കിംഗ്സിൽ സേവ് ചെയ്തു."
                AppLanguage.KANNADA -> "ಆಯ್ತು! '$title' ರಿಮೈಂಡರ್ ನಿಮ್ಮ ಬುಕಿಂಗ್ಸ್‌ನಲ್ಲಿ ಸೇವ್ ಮಾಡಿದ್ದೀನಿ."
                AppLanguage.ENGLISH -> "Done! Added '$title' to your home maintenance reminders."
            }
            return VoiceTurn(
                id = "va-${System.currentTimeMillis()}",
                isUser = false,
                text = reply,
                language = currentLanguage,
                actionBadge = "Reminder Saved",
                targetRoute = if (role == UserRole.CUSTOMER) AppRoute.Bookings else null
            ) to currentLanguage
        }

        // 5. Fair rate guide lookup
        if (containsAny(lower, "rate", "price", "cost", "charge", "money", "rupee", "ரேட்", "கூலி", "எவ்வளவு", "விலை", "रेट", "कितना", "पैसा", "दाम", "రేటు", "ఎంత", "డబ్బు", "റേറ്റ്", "കൂലി", "എത്ര", "പണം", "ರೇಟ್", "ಎಷ್ಟು", "ದುಡ್ಡು")) {
            val cat = detectCategory(lower)
            val matchedRate = state.data.rates.firstOrNull {
                cat.isBlank() || it.category.equals(cat, ignoreCase = true)
            } ?: state.data.rates.firstOrNull()
            val reply = if (matchedRate != null) {
                val range = "₹${matchedRate.rateMin} - ₹${matchedRate.rateMax} (${matchedRate.rateUnit.label})"
                when (currentLanguage) {
                    AppLanguage.TAMIL -> "${matchedRate.locality} ஏரியால ${matchedRate.category} சாதாரண ரேட் $range இருக்கும். மேல கீழ வேலை பொறுத்து மாறலாம்."
                    AppLanguage.HINDI -> "${matchedRate.locality} में ${matchedRate.category} का सही रेट लगभग $range होता है।"
                    AppLanguage.TELUGU -> "${matchedRate.locality} లో ${matchedRate.category} సాధారణ రేటు $range వరకు ఉంటుంది."
                    AppLanguage.MALAYALAM -> "${matchedRate.locality} സ്ഥലത്ത് ${matchedRate.category} സാധാരണ റേറ്റ് $range ആണ്."
                    AppLanguage.KANNADA -> "${matchedRate.locality} ನಲ್ಲಿ ${matchedRate.category} ಸಾಮಾನ್ಯ ರೇಟ್ $range ಇರುತ್ತೆ."
                    AppLanguage.ENGLISH -> "Fair rate for ${matchedRate.category} in ${matchedRate.locality} is typically $range."
                }
            } else {
                when (currentLanguage) {
                    AppLanguage.TAMIL -> "சராசரி ரேட் பார்க்க ரேட் கைடு பக்கம் திறக்கலாம்."
                    AppLanguage.HINDI -> "सही रेट देखने के लिए रेट गाइड पेज खोल सकते हैं।"
                    AppLanguage.TELUGU -> "రేట్లు చూడటానికి రేట్ గైడ్ ఓపెన్ చేయొచ్చు."
                    AppLanguage.MALAYALAM -> "റേറ്റുകൾ കാണാൻ റേറ്റ് ഗൈഡ് തുറക്കാം."
                    AppLanguage.KANNADA -> "ರೇಟ್ ನೋಡೋಕೆ ರೇಟ್ ಗೈಡ್ ಓಪನ್ ಮಾಡಬಹುದು."
                    AppLanguage.ENGLISH -> "You can inspect local 25th–75th percentile prices in the Fair Rate Guide."
                }
            }
            return VoiceTurn(
                id = "va-${System.currentTimeMillis()}",
                isUser = false,
                text = reply,
                language = currentLanguage,
                actionBadge = matchedRate?.let { "${it.category} Rate" },
                targetRoute = AppRoute.RateGuide
            ) to currentLanguage
        }

        // 6. Theme toggle
        if (containsAny(lower, "dark mode", "dark theme", "light mode", "டார்க்", "डार्क", "డార్క్", "ഡാർക്ക്", "ಡಾರ್ಕ್")) {
            callbacks.onToggleDarkMode(isSystemDark)
            val reply = when (currentLanguage) {
                AppLanguage.TAMIL -> "ஆப் தீமை மாத்திட்டேன்!"
                AppLanguage.HINDI -> "ऐप की थीम बदल दी है!"
                AppLanguage.TELUGU -> "యాప్ థీమ్ మార్చాను!"
                AppLanguage.MALAYALAM -> "ആപ്പ് തീം മാറ്റി!"
                AppLanguage.KANNADA -> "ಆ್ಯಪ್ ಥೀಮ್ ಬದಲಾಯಿಸಿದ್ದೀನಿ!"
                AppLanguage.ENGLISH -> "Toggled app theme!"
            }
            return VoiceTurn(
                id = "va-${System.currentTimeMillis()}",
                isUser = false,
                text = reply,
                language = currentLanguage,
                actionBadge = "Theme Updated"
            ) to currentLanguage
        }

        // 7. Worker / Service search & match (works in all languages!)
        val detectedCat = detectCategory(lower)
        val detectedLoc = detectLocality(lower, state.data.selectedLocation)
        if (detectedCat.isNotBlank() || containsAny(lower, "worker", "find", "need", "search", "book", "help", "repair", "ஆள்", "வேணும்", "தேடு", "ரிப்பேர்", "चाहिए", "ढूँढ", "कारीगर", "कावाली", "కావాలి", "వెతుకు", "വേണം", "നോക്കൂ", "പണി", "ಬೇಕು", "ಹುಡುಕಿ", "ಕೆಲಸ")) {
            val ranked = RankingLogic.rankWorkers(
                workers = state.data.workers,
                query = if (detectedCat.isBlank()) clean else "",
                location = detectedLoc,
                category = detectedCat,
                availableOnly = false,
                verifiedOnly = false,
                minRating45 = false
            ).first.take(3).map { it.worker }

            val catLabel = detectedCat.ifBlank { "Worker" }
            val reply = VoiceReplyTemplates.workersMatchReply(currentLanguage, catLabel, detectedLoc, ranked)
            return VoiceTurn(
                id = "va-${System.currentTimeMillis()}",
                isUser = false,
                text = reply,
                language = currentLanguage,
                actionBadge = if (ranked.isNotEmpty()) "${ranked.size} Matched" else null,
                matchedWorkers = ranked,
                searchCategory = detectedCat,
                searchQuery = if (detectedCat.isBlank()) clean else ""
            ) to currentLanguage
        }

        // 8. Navigation shortcuts
        val navMatch = detectNavigationShortcut(lower, role)
        if (navMatch != null) {
            val (route, routeName) = navMatch
            callbacks.onNavigateRoute(route)
            val reply = when (currentLanguage) {
                AppLanguage.TAMIL -> "$routeName பக்கம் திறந்திருக்கேன்!"
                AppLanguage.HINDI -> "$routeName पेज खोल दिया है!"
                AppLanguage.TELUGU -> "$routeName పేజీ ఓపెన్ చేశాను!"
                AppLanguage.MALAYALAM -> "$routeName പേജ് തുറന്നിട്ടുണ്ട്!"
                AppLanguage.KANNADA -> "$routeName ಪೇಜ್ ಓಪನ್ ಮಾಡಿದ್ದೀನಿ!"
                AppLanguage.ENGLISH -> "Opening $routeName for you!"
            }
            return VoiceTurn(
                id = "va-${System.currentTimeMillis()}",
                isUser = false,
                text = reply,
                language = currentLanguage,
                actionBadge = "Opened $routeName",
                targetRoute = route
            ) to currentLanguage
        }

        // 9. General guide / conversation (attempt Vercel /api/chat if online & simple fallback)
        if (vercelBaseUrl.isNotBlank()) {
            val langPrompt = if (currentLanguage == AppLanguage.ENGLISH) {
                clean
            } else {
                "$clean (Reply very briefly in simple everyday ${currentLanguage.englishLabel} that common people easily understand, max 2 sentences)"
            }
            val chatRes = VercelApiClient.postChatMessage(vercelBaseUrl, langPrompt, state.data.selectedLocation)
            if (chatRes.ok && chatRes.text.isNotBlank()) {
                val matched = chatRes.matchedWorkerIds.mapNotNull { id -> state.data.workers.find { it.id == id } }.take(3)
                return VoiceTurn(
                    id = "va-${System.currentTimeMillis()}",
                    isUser = false,
                    text = chatRes.text,
                    language = currentLanguage,
                    matchedWorkers = matched
                ) to currentLanguage
            }
        }

        // Friendly conversational fallback
        val fallbackReply = when (currentLanguage) {
            AppLanguage.TAMIL -> "நான் உங்களுக்கு உதவ ரெடியா இருக்கேன்! எலக்ட்ரீஷியன், பிளம்பர் தேட, ரேட் பார்க்க, இல்ல உங்க வேலை ஸ்டேட்டஸ் மாத்த சொல்லுங்க."
            AppLanguage.HINDI -> "मैं मदद के लिए तैयार हूँ! आप बोल सकते हैं: पास में इलेक्ट्रीशियन ढूँढो, रेट बताओ, या काम पूरा मार्क करो।"
            AppLanguage.TELUGU -> "నేను సహాయం చేయడానికి రెడీ! ఎలక్ట్రీషియన్ వెతకమని, రేటు చెప్పమని, లేదా పని పూర్తి చేయమని అడగండి."
            AppLanguage.MALAYALAM -> "ഞാൻ സഹായിക്കാൻ റെഡിയാണ്! ഇലക്ട്രീഷ്യനെ തിരയാനോ, റേറ്റ് ചോദിക്കാനോ, പണി അപ്ഡേറ്റ് ചെയ്യാനോ പറയൂ."
            AppLanguage.KANNADA -> "ನಾನು ಸಹಾಯ ಮಾಡೋಕೆ ರೆಡಿ ಇದ್ದೀನಿ! ಎಲೆಕ್ಟ್ರೀಷಿಯನ್ ಹುಡುಕಿ, ರೇಟ್ ಹೇಳಿ, ಅಥವಾ ಕೆಲಸ ಅಪ್‌ಡೇಟ್ ಮಾಡಿ ಅಂತ ಕೇಳಿ."
            AppLanguage.ENGLISH -> "I'm listening! Try asking me to find a nearby worker, check fair local rates, add a reminder, or update your jobs."
        }
        return VoiceTurn(
            id = "va-${System.currentTimeMillis()}",
            isUser = false,
            text = fallbackReply,
            language = currentLanguage
        ) to currentLanguage
    }

    private fun tryHandleWorkerAction(
        lower: String,
        raw: String,
        lang: AppLanguage,
        state: AppUiState,
        callbacks: VoiceActionCallbacks
    ): VoiceTurn? {
        val workerId = state.workerStats?.workerId.orEmpty()
        val activeProjects = state.workerProjects.filterNot {
            it.status.equals("completed", ignoreCase = true) || it.status.equals("done", ignoreCase = true)
        }

        // Complete project
        if (containsAny(lower, "done", "complete", "finish", "முடிஞ்சது", "முடிச்சிட்டேன்", "முடி", "पूरा", "खत्म", "हो गया", "పూర్తయింది", "అయిపోయింది", "ముగిసింది", "കഴിഞ്ഞു", "തീർന്നു", "ಮುಗೀತು", "ಆಯ್ತು")) {
            val target = activeProjects.firstOrNull {
                lower.contains(it.title.lowercase()) || lower.contains(it.clientName.lowercase())
            } ?: activeProjects.firstOrNull()
            return if (target != null) {
                callbacks.onUpdateProjectStatus(target.id, "completed")
                val reply = when (lang) {
                    AppLanguage.TAMIL -> "சூப்பர்! '${target.title}' வேலையை முடிஞ்சதா மார்க் பண்ணிட்டேன்."
                    AppLanguage.HINDI -> "बहुत बढ़िया! '${target.title}' काम पूरा मार्क कर दिया है।"
                    AppLanguage.TELUGU -> "సూపర్! '${target.title}' పని పూర్తయింది అని మార్క్ చేశాను."
                    AppLanguage.MALAYALAM -> "സൂപ്പർ! '${target.title}' പണി കഴിഞ്ഞതായി മാർക്ക് ചെയ്തു."
                    AppLanguage.KANNADA -> "ಸೂಪರ್! '${target.title}' ಕೆಲಸ ಮುಗೀತು ಅಂತ ಮಾರ್ಕ್ ಮಾಡಿದ್ದೀನಿ."
                    AppLanguage.ENGLISH -> "Done! Marked '${target.title}' as completed."
                }
                VoiceTurn(
                    id = "va-${System.currentTimeMillis()}",
                    isUser = false,
                    text = reply,
                    language = lang,
                    actionBadge = "Marked Completed"
                )
            } else {
                val reply = when (lang) {
                    AppLanguage.TAMIL -> "இப்போ முடிக்கிறதுக்கு பெண்டிங் வேலை எதுவும் இல்லை."
                    AppLanguage.HINDI -> "अभी पूरा करने के लिए कोई पेंडिंग काम नहीं है।"
                    AppLanguage.TELUGU -> "ఇప్పుడు పూర్తి చేయడానికి పెండింగ్ పనులు ఏమీ లేవు."
                    AppLanguage.MALAYALAM -> "ഇപ്പോൾ തീർക്കാൻ പെൻഡിംഗ് പണികൾ ഒന്നുമില്ല."
                    AppLanguage.KANNADA -> "ಈಗ ಮುಗಿಸೋಕೆ ಯಾವ ಪೆಂಡಿಂಗ್ ಕೆಲಸ ಇಲ್ಲ."
                    AppLanguage.ENGLISH -> "You have no active projects left to mark done!"
                }
                VoiceTurn(id = "va-${System.currentTimeMillis()}", isUser = false, text = reply, language = lang)
            }
        }

        // Toggle worker availability ON / OFF
        val wantsBusy = containsAny(lower, "not available", "unavailable", "busy", "leave", "off", "வேண்டாம்", "லீவ்", "இல்ல", "छुट्टी", "बंद", "नहीं", "సెలవు", "కాదు", "ലീവ്", "ഇല്ല", "ರಜೆ", "ಇಲ್ಲ")
        val wantsAvailable = !wantsBusy && containsAny(lower, "available", "ready", "online", "ரெடி", "ஆன்", "தயார்", "तैयार", "अवेलेबल", "चालू", "రెడీ", "ఆన్", "റെഡി", "ഓൺ", "ರೆಡಿ", "ಆನ್")
        if (wantsBusy || wantsAvailable) {
            val newAvail = wantsAvailable
            val urgent = newAvail && containsAny(lower, "urgent", "emergency", "அவசர", "अर्जेंट", "అర్జెంట్", "അർജന്റ്", "ಅರ್ಜೆಂಟ್")
            callbacks.onToggleWorkerAvailability(workerId, newAvail, urgent)
            val reply = if (newAvail) {
                when (lang) {
                    AppLanguage.TAMIL -> "சரிங்க! இன்னைக்கு நீங்க வேலைக்கு ரெடின்னு ஆன் பண்ணிட்டேன்."
                    AppLanguage.HINDI -> "ठीक है! आज आप काम के लिए तैयार हैं, यह ऑन कर दिया है।"
                    AppLanguage.TELUGU -> "సరే! ఈరోజు మీరు పనికి రెడీ అని ఆన్ చేశాను."
                    AppLanguage.MALAYALAM -> "ശരി! ഇന്ന് നിങ്ങൾ പണിക്ക് റെഡിയാണെന്ന് ഓൺ ചെയ്തു."
                    AppLanguage.KANNADA -> "ಸರಿ! ಇವತ್ತು ನೀವು ಕೆಲಸಕ್ಕೆ ರೆಡಿ ಅಂತ ಆನ್ ಮಾಡಿದ್ದೀನಿ."
                    AppLanguage.ENGLISH -> "Updated! You're now marked Available Today for customers."
                }
            } else {
                when (lang) {
                    AppLanguage.TAMIL -> "சரிங்க! இன்னைக்கு அவைலபிள் ஆஃப் பண்ணிட்டேன்."
                    AppLanguage.HINDI -> "ठीक है! आज की अवेलेबिलिटी बंद कर दी है।"
                    AppLanguage.TELUGU -> "సరే! ఈరోజు అవైలబుల్ స్టేటస్ ఆఫ్ చేశాను."
                    AppLanguage.MALAYALAM -> "ശരി! ഇന്നത്തെ അവൈലബിലിറ്റി ഓഫ് ചെയ്തു."
                    AppLanguage.KANNADA -> "ಸರಿ! ಇವತ್ತಿನ ಅವೈಲಬಿಲಿಟಿ ಆಫ್ ಮಾಡಿದ್ದೀನಿ."
                    AppLanguage.ENGLISH -> "Got it! Marked you as unavailable for today."
                }
            }
            return VoiceTurn(
                id = "va-${System.currentTimeMillis()}",
                isUser = false,
                text = reply,
                language = lang,
                actionBadge = if (newAvail) "Available ON" else "Available OFF"
            )
        }

        // Read out leads & jobs summary
        if (containsAny(lower, "lead", "callback", "job", "project", "work", "லீட்", "வேலை", "கால்", "लीड", "काम", "कॉलबैक", "లీడ్", "పని", "కాల్", "ലീഡ്", "പണി", "കോൾ", "ಲೀಡ್", "ಕೆಲಸ", "ಕಾಲ್")) {
            val newLeads = state.workerCallbacks.count { it.status == "new" }
            val totalLeads = state.workerCallbacks.size
            val activeCount = activeProjects.size
            val latest = state.workerCallbacks.firstOrNull()
            val extra = latest?.let { " Latest: ${it.clientName} (${it.serviceNeeded})." }.orEmpty()
            val reply = when (lang) {
                AppLanguage.TAMIL -> "உங்களுக்கு $newLeads புது லீட்ஸ் (மொத்தம் $totalLeads) மற்றும் $activeCount ஆக்டிவ் வேலைகள் இருக்கு.$extra"
                AppLanguage.HINDI -> "आपके पास $newLeads नए लीड्स (कुल $totalLeads) और $activeCount एक्टिव काम हैं।$extra"
                AppLanguage.TELUGU -> "మీకు $newLeads కొత్త లీడ్స్ (మొత్తం $totalLeads) మరియు $activeCount యాక్టివ్ పనులు ఉన్నాయి.$extra"
                AppLanguage.MALAYALAM -> "നിങ്ങൾക്ക് $newLeads പുതിയ ലീഡ്സ് (ആകെ $totalLeads) ഉം $activeCount ആക്റ്റീവ് പണികളും ഉണ്ട്.$extra"
                AppLanguage.KANNADA -> "ನಿಮಗೆ $newLeads ಹೊಸ ಲೀಡ್ಸ್ (ಒಟ್ಟು $totalLeads) ಮತ್ತು $activeCount ಆ್ಯಕ್ಟಿವ್ ಕೆಲಸಗಳಿವೆ.$extra"
                AppLanguage.ENGLISH -> "You have $newLeads new leads ($totalLeads total) and $activeCount active assigned projects.$extra"
            }
            return VoiceTurn(
                id = "va-${System.currentTimeMillis()}",
                isUser = false,
                text = reply,
                language = lang,
                actionBadge = "$newLeads New Leads",
                targetRoute = AppRoute.WorkerLeads
            )
        }
        return null
    }

    private fun tryHandleAgencyAction(
        lower: String,
        lang: AppLanguage,
        state: AppUiState,
        callbacks: VoiceActionCallbacks
    ): VoiceTurn? {
        val payload = state.agencyDashboard
        val code = payload.agency?.agencyCode ?: "AGN-0000"
        val roster = payload.workers.size
        val avail = payload.workers.count { it.availableToday }
        val newCb = payload.callbacks.count { it.status == "new" }
        val activeProj = payload.projects.count { !it.status.equals("completed", ignoreCase = true) }

        if (containsAny(lower, "code", "invite", "கோடு", "कोड", "కోడ్", "കോഡ്", "ಕೋಡ್")) {
            val reply = when (lang) {
                AppLanguage.TAMIL -> "உங்க ஏஜென்சி இன்வைட் கோடு: $code. இதை ஷேர் பண்ணி ஆட்களை டீம்ல சேர்க்கலாம்."
                AppLanguage.HINDI -> "आपका एजेंसी इनवाइट कोड $code है। इसे शेयर करके वर्कर जोड़ सकते हैं।"
                AppLanguage.TELUGU -> "మీ ఏజెన్సీ ఇన్వైట్ కోడ్ $code. ఇది షేర్ చేసి వర్కర్స్‌ను టీమ్‌లో చేర్చొచ్చు."
                AppLanguage.MALAYALAM -> "നിങ്ങളുടെ ഏജൻസി കോഡ് $code ആണ്. ഇത് ഷെയർ ചെയ്ത് ടീമിൽ ആളെ ചേർക്കാം."
                AppLanguage.KANNADA -> "ನಿಮ್ಮ ಏಜೆನ್ಸಿ ಇನ್ವೈಟ್ ಕೋಡ್ $code. ಇದನ್ನ ಶೇರ್ ಮಾಡಿ ಕೆಲಸಗಾರರನ್ನ ಸೇರಿಸಬಹುದು."
                AppLanguage.ENGLISH -> "Your agency invite code is $code. Share it with workers so they can join your roster."
            }
            return VoiceTurn(id = "va-${System.currentTimeMillis()}", isUser = false, text = reply, language = lang, actionBadge = code)
        }

        if (containsAny(lower, "team", "roster", "callback", "lead", "project", "status", "டீம்", "லீட்", "टीम", "लीड", "काम", "టీమ్", "లీడ్", "ടീം", "ലീഡ്", "ಟೀಮ್", "ಲೀಡ್")) {
            val reply = when (lang) {
                AppLanguage.TAMIL -> "உங்க டீம்ல $roster பேர் இருக்காங்க, அதுல $avail பேர் இன்னைக்கு ரெடி. $activeProj வேலைகள் நடக்குது, $newCb புது கால்பேக்ஸ் இருக்கு."
                AppLanguage.HINDI -> "आपकी टीम में $roster लोग हैं, जिनमें से $avail आज तैयार हैं। $activeProj काम चालू हैं और $newCb नए कॉलबैक हैं।"
                AppLanguage.TELUGU -> "మీ టీమ్‌లో $roster మంది ఉన్నారు, అందులో $avail మంది ఈరోజు రెడీ. $activeProj పనులు నడుస్తున్నాయి, $newCb కొత్త కాల్‌బ్యాక్స్ ఉన్నాయి."
                AppLanguage.MALAYALAM -> "നിങ്ങളുടെ ടീമിൽ $roster പേരുണ്ട്, അതിൽ $avail പേർ ഇന്ന് റെഡി ആണ്. $activeProj പണികളും $newCb പുതിയ കോൾബാക്കുകളും ഉണ്ട്."
                AppLanguage.KANNADA -> "ನಿಮ್ಮ ಟೀಮ್‌ನಲ್ಲಿ $roster ಜನ ಇದ್ದಾರೆ, ಅದರಲ್ಲಿ $avail ಜನ ಇವತ್ತು ರೆಡಿ. $activeProj ಕೆಲಸಗಳು ಮತ್ತು $newCb ಹೊಸ ಕಾಲ್‌ಬ್ಯಾಕ್ ಇವೆ."
                AppLanguage.ENGLISH -> "Your team has $roster pros ($avail available today), $activeProj active projects, and $newCb new callbacks."
            }
            val dest = if (containsAny(lower, "project", "பணி", "प्रोजेक्ट", "పని", "പ്രോജക്ട്", "ಪ್ರಾಜೆಕ್ಟ್")) AppRoute.AgencyProjects else AppRoute.AgencyTeam
            return VoiceTurn(
                id = "va-${System.currentTimeMillis()}",
                isUser = false,
                text = reply,
                language = lang,
                actionBadge = "$avail/$roster Ready",
                targetRoute = dest
            )
        }
        return null
    }

    private fun detectLanguageSwitchIntent(lower: String): AppLanguage? {
        val asksToSpeak = containsAny(lower, "speak", "talk", "change", "switch", "language", "பேசு", "மொழி", "மாத்து", "बोलो", "बात", "भाषा", "మాట్లాడు", "చెప్పు", "భాష", "സംസാരിക്കൂ", "ഭാഷ", "മാറ്റൂ", "ಮಾತಾಡು", "ಭಾಷೆ", "ಬದಲಾಯಿಸಿ")
        if (!asksToSpeak) return null
        return when {
            containsAny(lower, "tamil", "தமிழ்") -> AppLanguage.TAMIL
            containsAny(lower, "hindi", "हिन्दी", "हिंदी") -> AppLanguage.HINDI
            containsAny(lower, "telugu", "తెలుగు") -> AppLanguage.TELUGU
            containsAny(lower, "malayalam", "മലയാളം") -> AppLanguage.MALAYALAM
            containsAny(lower, "kannada", "ಕನ್ನಡ") -> AppLanguage.KANNADA
            containsAny(lower, "english", "ஆங்கிலம்", "अंग्रेजी", "ఇంగ్లీష్", "ഇംഗ്ലീഷ്", "ಇಂಗ್ಲಿಷ್") -> AppLanguage.ENGLISH
            else -> null
        }
    }

    private fun detectCategory(lower: String): String = when {
        containsAny(lower, "electric", "wiring", "mcb", "switch", "fan", "light", "shock", "எலக்ட்ர", "மின்சார", "வயர்", "फैन", "बिजली", "इलेक्ट्र", "ఎలక్ట్ర", "వైరింగ్", "ഫാൻ", "ഇലക്ട്ര", "വയർ", "ಎಲೆಕ್ಟ್ರ", "ವೈರಿಂಗ್", "ಕರೆಂಟ್") -> "Electrician"
        containsAny(lower, "plumb", "pipe", "tap", "leak", "water", "geyser", "sink", "bathroom", "பிளம்ப", "குழாய்", "தண்ணீர்", "प्लंब", "नल", "पाइप", "पानी", "ప్లంబ", "ట్యాప్", "పైప్", "నీళ్ళు", "പ്ലംബ", "ടാപ്പ്", "പൈപ്പ്", "വെള്ളം", "ಪ್ಲಂಬ", "ಟ್ಯಾಪ್", "ಪೈಪ್", "ನೀರು") -> "Plumber"
        containsAny(lower, "ac ", "a/c", "air cond", "cooling", "fridge", "ஏசி", "எசி", "एसी", "कूलिंग", "ఏసీ", "ఎసి", "എസി", "ഏസി", "ಎಸಿ") -> "AC Repair"
        containsAny(lower, "clean", "sofa", "chimney", "tank", "deep clean", "க்ளீன்", "சுத்தம்", "सफाई", "क्लीन", "క్లీన్", "శుభ్ర", "ക്ലീൻ", "വൃത്തി", "ಕ್ಲೀನ್", "ಸ್ವಚ್ಛ") -> "Cleaning"
        containsAny(lower, "paint", "wall", "putty", "waterproof", "பெயிண்ட்", "சுவர்", "पेंट", "दीवार", "పెయింట్", "గోడ", "പെയിന്റ്", "ചുമർ", "ಪೇಂಟ್", "ಗೋಡೆ") -> "Painting"
        containsAny(lower, "carpent", "wood", "door", "cupboard", "furniture", "கார்பென்ட", "மர", "கதவு", "कारपेंट", "लकड़ी", "दरवाजा", "కార్పెంట", "చెక్క", "తలుపు", "കാർപെന്റ", "മരം", "വാതിൽ", "ಕಾರ್ಪೆಂಟ", "ಮರ", "ಬಾಗಿಲು") -> "Carpenter"
        containsAny(lower, "mason", "brick", "tile", "cement", "கொத்தனார்", "டைல்ஸ்", "मिस्त्री", "टाइल", "మేస్త్రీ", "టైల్స్", "മേസൺ", "ടൈൽ", "ಮೇಸನ್", "ಟೈಲ್ಸ್") -> "Mason"
        containsAny(lower, "appliance", "washing machine", "microwave", "tv", "அப்ளையன்ஸ்", "अपलायंस", "అప్లయన్స్", "അപ്ലയൻസ്", "ಅಪ್ಲಯನ್ಸ್") -> "Appliance Repair"
        else -> ""
    }

    private fun detectLocality(lower: String, defaultLocation: String): String {
        val known = listOf(
            "Adyar" to listOf("adyar", "அடையாறு", "अडयार", "అడయార్", "അഡയാർ", "ಅಡಯಾರ್"),
            "Anna Nagar" to listOf("anna nagar", "அண்ணா நகர்", "अन्ना नगर", "అన్నా నగర్"),
            "Velachery" to listOf("velachery", "வேளச்சேரி", "वेलाचेरी", "వెలాచెరి"),
            "T. Nagar" to listOf("t nagar", "t. nagar", "தி நகர்", "टी नगर"),
            "Indiranagar" to listOf("indiranagar", "இந்திரா நகர்", "इंदिरानगर", "ఇందిరానగర్", "ഇന്ദിരാനഗർ", "ಇಂದಿರಾನಗರ"),
            "Koramangala" to listOf("koramangala", "கோரமங்களா", "कोरमंगला", "కోరమంగళ", "കോറമംഗല", "ಕೋರಮಂಗಲ"),
            "Chennai" to listOf("chennai", "சென்னை", "चेन्नई", "చెన్నై", "ചെന്നൈ", "ಚೆನ್ನೈ"),
            "Bangalore" to listOf("bangalore", "bengaluru", "பெங்களூர்", "बेंगलुरु", "బెంగళూరు", "ബെംഗളൂരു", "ಬೆಂಗಳೂರು"),
            "Hyderabad" to listOf("hyderabad", "ஹைதராபாத்", "हैदराबाद", "హైదరాబాద్", "ഹൈദരാബാദ്", "ಹೈದರಾಬಾದ್"),
            "Kochi" to listOf("kochi", "கொச்சி", "कोच्चि", "కొచ్చి", "കൊച്ചി", "ಕೊಚ್ಚಿ")
        )
        known.forEach { (canonical, tokens) ->
            if (tokens.any { lower.contains(it) }) return canonical
        }
        return defaultLocation
    }

    private fun detectNavigationShortcut(lower: String, role: UserRole): Pair<AppRoute, String>? = when {
        containsAny(lower, "passbook", "பாஸ்புக்", "पासबुक", "పాస్‌బుక్", "പാസ്‌ബുക്ക്", "ಪಾಸ್‌ಬುಕ್") && role == UserRole.WORKER ->
            AppRoute.WorkerPassbook to "Passbook"
        containsAny(lower, "booking", "reminder", "புக்கிங்", "बुकिंग", "బుకింగ్", "ബുക്കിംഗ്", "ಬುಕಿಂಗ್") && role == UserRole.CUSTOMER ->
            AppRoute.Bookings to "Bookings"
        containsAny(lower, "material", "supplier", "cement", "sand", "மெட்டீரியல்", "சிமெண்ட்", "मटेरियल", "सीमेंट", "మెటీరియల్", "సిమెంట్", "മെറ്റീരിയൽ", "സിമന്റ്", "ಮೆಟೀರಿಯಲ್", "ಸಿಮೆಂಟ್") ->
            AppRoute.Materials() to "Materials"
        containsAny(lower, "saved", "circle", "சேவ்", "सेव्ड", "సేవ్డ్", "സേവ്ഡ്", "ಸೇವ್ಡ್") && role == UserRole.CUSTOMER ->
            AppRoute.SavedWorkers to "Saved Circle"
        containsAny(lower, "project", "ப்ராஜெக்ட்", "प्रोजेक्ट", "ప్రాజెక్ట్", "പ്രോജക്ട്", "ಪ್ರಾಜೆಕ್ಟ್") && role == UserRole.AGENCY ->
            AppRoute.AgencyProjects to "Projects"
        else -> null
    }

    private fun buildReminderTitle(cat: String, raw: String, lang: AppLanguage): String {
        if (cat == "AC Repair") return "AC Filter & Gas Check"
        if (cat == "Plumber") return "Tank & Tap Inspection"
        if (cat == "Electrician") return "MCB & Earthing Safety Check"
        if (cat == "Cleaning") return "Home Deep Cleaning"
        return raw.take(36).ifBlank {
            when (lang) {
                AppLanguage.TAMIL -> "வீட்டு சர்வீஸ் ரிமைண்டர்"
                AppLanguage.HINDI -> "घर की सर्विस रिमाइंडर"
                AppLanguage.TELUGU -> "ఇంటి సర్వీస్ రిమైండర్"
                AppLanguage.MALAYALAM -> "വീട്ടിലെ സർവീസ് റിമൈൻഡർ"
                AppLanguage.KANNADA -> "ಮನೆ ಸರ್ವಿಸ್ ರಿಮೈಂಡರ್"
                AppLanguage.ENGLISH -> "Home Maintenance Check"
            }
        }
    }

    private fun containsAny(text: String, vararg tokens: String): Boolean =
        tokens.any { text.contains(it) }
}
