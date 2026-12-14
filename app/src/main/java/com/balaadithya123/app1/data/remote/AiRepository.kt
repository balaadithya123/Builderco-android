package com.balaadithya123.app1.data.remote

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.seed.*
import android.net.Uri
import kotlinx.coroutines.delay

/**
 * Unified AI repository interface.
 * When a Vercel URL is configured, routes AI Concierge calls through the live Vercel backend
 * (where Supabase & AI keys are securely stored), and falls back to sample local logic otherwise.
 */
interface AiRepository {
    val isFirebaseConnected: Boolean
    suspend fun sendConciergeMessage(
        prompt: String,
        location: String,
        workers: List<Worker>,
        vercelBaseUrl: String = ""
    ): ChatMessage

    suspend fun extractVoiceProfile(transcriptOrLanguage: String, audioRecorded: Boolean): ExtractedWorkerProfile
    suspend fun screenPortfolioPhoto(title: String, category: String, workerName: String, uri: Uri?): PortfolioScreeningItem
}

class LocalFallbackAiRepository : AiRepository {
    override val isFirebaseConnected: Boolean = false

    override suspend fun sendConciergeMessage(
        prompt: String,
        location: String,
        workers: List<Worker>,
        vercelBaseUrl: String
    ): ChatMessage {
        // Attempt live Vercel /api/chat first
        if (vercelBaseUrl.isNotBlank()) {
            val chatRes = VercelApiClient.postChatMessage(vercelBaseUrl, prompt, location)
            if (chatRes.ok && chatRes.text.isNotBlank()) {
                val topMatches = if (chatRes.matchedWorkerIds.isNotEmpty()) {
                    chatRes.matchedWorkerIds.take(3)
                } else {
                    RankingLogic.rankWorkers(
                        workers = workers,
                        query = prompt,
                        location = location,
                        category = "",
                        availableOnly = false,
                        verifiedOnly = false,
                        minRating45 = false
                    ).first.take(3).map { it.worker.id }
                }

                return ChatMessage(
                    id = "vercel-ai-${System.currentTimeMillis()}",
                    sender = "assistant",
                    text = chatRes.text,
                    matchedWorkerIds = topMatches,
                    isFallbackNotice = false
                )
            }
        }

        delay(250)
        val lower = prompt.lowercase()
        val detectedCategory = when {
            lower.contains("wire") || lower.contains("switch") || lower.contains("mcb") || lower.contains("electric") || lower.contains("fan") -> "Electrician"
            lower.contains("leak") || lower.contains("pipe") || lower.contains("tap") || lower.contains("geyser") || lower.contains("plumb") || lower.contains("water") -> "Plumber"
            lower.contains("door") || lower.contains("wood") || lower.contains("cupboard") || lower.contains("furniture") || lower.contains("carpent") -> "Carpenter"
            lower.contains("paint") || lower.contains("wall") || lower.contains("waterproof") -> "Painting"
            lower.contains("clean") || lower.contains("sofa") || lower.contains("chimney") || lower.contains("kitchen") -> "Cleaning"
            lower.contains("ac") || lower.contains("cool") || lower.contains("gas") -> "AC Repair"
            lower.contains("tile") || lower.contains("brick") || lower.contains("mason") -> "Mason"
            else -> ""
        }

        val matches = workers.filter { w ->
            detectedCategory.isBlank() || w.category.equals(detectedCategory, ignoreCase = true)
        }.sortedByDescending {
            val locMatch = if (location.isNotBlank() && it.locality.contains(location.split(",").first(), ignoreCase = true)) 1 else 0
            locMatch * 10 + it.rating
        }.take(3)

        val advice = buildString {
            if (detectedCategory.isNotBlank()) {
                append("Quick Match ($detectedCategory in $location): ")
                append("I found ${matches.size} specialist(s) ready for direct Call or WhatsApp with 0% commission.")
            } else {
                append("Quick Match ($location): ")
                append("Here are top-rated professionals near you. Tap any card to call directly or inspect their Work Passbook.")
            }
        }

        return ChatMessage(
            id = "ai-${System.currentTimeMillis()}",
            sender = "assistant",
            text = advice,
            matchedWorkerIds = matches.map { it.id },
            isFallbackNotice = true
        )
    }

    override suspend fun extractVoiceProfile(
        transcriptOrLanguage: String,
        audioRecorded: Boolean
    ): ExtractedWorkerProfile {
        delay(350)
        val t = transcriptOrLanguage.trim()
        val lower = t.lowercase()
        val categories = buildList {
            if (lower.contains("electric") || lower.contains("wiring") || lower.contains("மின்சார") || lower.contains("எலக்ட்ரீஷியன்") || lower.contains("बिजली") || lower.contains("ఎలక్ట్రీ") || lower.contains("ഇലക്ട്രീ") || lower.contains("ಎಲೆಕ್ಟ್ರಿ")) add("electrician")
            if (lower.contains("plumb") || lower.contains("pipe") || lower.contains("குழாய்") || lower.contains("नल") || lower.contains("ప్లంబ") || lower.contains("പ്ലംബ") || lower.contains("ಪ್ಲಂಬ")) add("plumber")
            if (lower.contains("carpent") || lower.contains("wood") || lower.contains("தச்சு") || lower.contains("बढ़ई") || lower.contains("కార్పె") || lower.contains("കാർപെ") || lower.contains("ಕಾರ್ಪೆ")) add("carpenter")
            if (lower.contains("paint") || lower.contains("पेंट") || lower.contains("పెయింట్") || lower.contains("പെയിന്റ") || lower.contains("ಪೇಂಟ್")) add("painting")
            if (lower.contains("ac") || lower.contains("cooling") || lower.contains("ஏசி") || lower.contains("ఏసీ") || lower.contains("എസി") || lower.contains("ಎಸಿ")) add("AC repair")
            if (isEmpty()) add("electrician")
        }

        val sampleTranscript = when {
            t.isNotBlank() && !audioRecorded -> t
            lower.contains("ta") || lower.contains("தமிழ்") ->
                "என் பேர் முருகன். நான் சென்னை அடையார்ல 7 வருஷமா எலக்ட்ரீஷியன் மற்றும் ஏசி சர்வீஸ் வேலை செய்யுறேன்."
            lower.contains("hi") || lower.contains("हिन्दी") ->
                "मेरा नाम राजेश शर्मा है, मैं इंदिरानगर में 6 साल से प्लंबर और गीज़र फिटिंग का काम करता हूँ।"
            lower.contains("te") || lower.contains("తెలుగు") ->
                "నా పేరు రమేష్. నేను హైదరాబాద్ మాదాపూర్‌లో 5 ఏళ్ళుగా కార్పెంటర్ మరియు ఫర్నిచర్ రిపేర్ పని చేస్తున్నాను."
            lower.contains("ml") || lower.contains("മലയാളം") ->
                "എന്റെ പേര് സജീവ്. ഞാൻ കൊച്ചി ഇടപ്പള്ളിയിൽ 9 വർഷമായി എസി റിപ്പയർ, ഇലക്ട്രീഷ്യൻ പണി ചെയ്യുന്നു."
            lower.contains("kn") || lower.contains("ಕನ್ನಡ") ->
                "ನನ್ನ ಹೆಸರು ಮಂಜುನಾಥ್. ನಾನು ಬೆಂಗಳೂರು ಕೋರಮಂಗಲದಲ್ಲಿ 6 ವರ್ಷದಿಂದ ಪ್ಲಂಬರ್ ಮತ್ತು ವಾಟರ್ ಲೀಕ್ ರಿಪೇರಿ ಕೆಲಸ ಮಾಡ್ತಿದ್ದೀನಿ."
            else ->
                "My name is Karthik Sundaram. I work as an Electrician and AC repair technician in Chennai with 8 years of experience, available today."
        }

        val name = when {
            sampleTranscript.contains("முருகன்") -> "Murugan S"
            sampleTranscript.contains("राजेश") -> "Rajesh Sharma"
            sampleTranscript.contains("రమేష్") -> "Ramesh G"
            sampleTranscript.contains("സജീവ്") -> "Sajeev K"
            sampleTranscript.contains("ಮಂಜುನಾಥ್") -> "Manjunath R"
            else -> "Karthik Sundaram"
        }
        val area = when {
            sampleTranscript.contains("அடையார்") -> "Adyar, Chennai"
            sampleTranscript.contains("इंदिरानगर") -> "Indiranagar, Bangalore"
            sampleTranscript.contains("మాదాపూర్") -> "Madhapur, Hyderabad"
            sampleTranscript.contains("ഇടപ്പള്ളി") -> "Edappally, Kochi"
            sampleTranscript.contains("ಕೋರಮಂಗಲ") -> "Koramangala, Bangalore"
            else -> "Chennai"
        }
        val yrs = when {
            sampleTranscript.contains("9") -> 9
            sampleTranscript.contains("7") -> 7
            sampleTranscript.contains("6") -> 6
            sampleTranscript.contains("5") -> 5
            else -> 8
        }
        val langs = when {
            sampleTranscript.contains("முருகன்") -> listOf("Tamil", "English")
            sampleTranscript.contains("राजेश") -> listOf("Hindi", "English")
            sampleTranscript.contains("రమేష్") -> listOf("Telugu", "English")
            sampleTranscript.contains("സജീവ്") -> listOf("Malayalam", "English")
            sampleTranscript.contains("ಮಂಜುನಾಥ್") -> listOf("Kannada", "English")
            else -> listOf("English", "Tamil")
        }

        return ExtractedWorkerProfile(
            fullName = name,
            serviceCategories = categories,
            yearsExperience = yrs,
            serviceArea = area,
            languagesSpoken = langs,
            availabilityNote = "Available today for urgent & scheduled visits",
            rawTranscript = sampleTranscript,
            confidenceFlags = listOf("On-device sample voice parser preview"),
            isFallbackSample = true
        )
    }

    override suspend fun screenPortfolioPhoto(
        title: String,
        category: String,
        workerName: String,
        uri: Uri?
    ): PortfolioScreeningItem {
        delay(300)
        val lower = title.lowercase()
        val looksStock = lower.contains("stock") || lower.contains("shutterstock") || lower.contains("watermark")
        val looksBlurry = lower.contains("blur") || lower.contains("dark")
        val verdict = when {
            looksStock -> "rejected"
            looksBlurry -> "needs_review"
            else -> "approved"
        }
        val reasons = when (verdict) {
            "rejected" -> listOf("Detected stock/watermark indicator in submission", "Rejected by local quality check")
            "needs_review" -> listOf("Low lighting / blur indicator flagged for manual admin check")
            else -> listOf("Shows authentic trade work for $category")
        }

        return PortfolioScreeningItem(
            id = "ps-${System.currentTimeMillis()}-${(100..999).random()}",
            title = title.ifBlank { "$category job photo" },
            workerName = workerName,
            category = category,
            localUriString = uri?.toString(),
            verdict = verdict,
            suggestedCategory = category,
            reasons = reasons,
            isStockPhoto = looksStock,
            showsActualWork = !looksStock,
            imageQualityIssue = looksBlurry
        )
    }
}
