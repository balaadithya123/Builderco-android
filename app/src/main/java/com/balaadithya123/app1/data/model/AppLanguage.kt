package com.balaadithya123.app1.data.model

import java.util.Locale

enum class AppLanguage(
    val code: String,
    val bcp47: String,
    val nativeLabel: String,
    val englishLabel: String,
    val shortBadge: String,
    val greetingSample: String
) {
    ENGLISH(
        code = "en",
        bcp47 = "en-IN",
        nativeLabel = "English",
        englishLabel = "English",
        shortBadge = "EN",
        greetingSample = "Hi! Need an electrician, plumber, or project update?"
    ),
    TAMIL(
        code = "ta",
        bcp47 = "ta-IN",
        nativeLabel = "தமிழ்",
        englishLabel = "Tamil",
        shortBadge = "த",
        greetingSample = "வணக்கம்! எலக்ட்ரீஷியன், பிளம்பர் இல்ல வேலை அப்டேட் வேணுமா?"
    ),
    HINDI(
        code = "hi",
        bcp47 = "hi-IN",
        nativeLabel = "हिन्दी",
        englishLabel = "Hindi",
        shortBadge = "हि",
        greetingSample = "नमस्ते! इलेक्ट्रीशियन, प्लंबर या काम का अपडेट चाहिए?"
    ),
    TELUGU(
        code = "te",
        bcp47 = "te-IN",
        nativeLabel = "తెలుగు",
        englishLabel = "Telugu",
        shortBadge = "తె",
        greetingSample = "నమస్తే! ఎలక్ట్రీషియన్, ప్లంబర్ లేదా పని అప్‌డేట్ కావాలా?"
    ),
    MALAYALAM(
        code = "ml",
        bcp47 = "ml-IN",
        nativeLabel = "മലയാളം",
        englishLabel = "Malayalam",
        shortBadge = "മ",
        greetingSample = "നമസ്കാരം! ഇലക്ട്രീഷ്യൻ, പ്ലംബർ അല്ലെങ്കിൽ വർക്ക് അപ്ഡേറ്റ് വേണോ?"
    ),
    KANNADA(
        code = "kn",
        bcp47 = "kn-IN",
        nativeLabel = "ಕನ್ನಡ",
        englishLabel = "Kannada",
        shortBadge = "ಕ",
        greetingSample = "ನಮಸ್ಕಾರ! ಎಲೆಕ್ಟ್ರೀಷಿಯನ್, ಪ್ಲಂಬರ್ ಅಥವಾ ಕೆಲಸದ ಅಪ್‌ಡೇಟ್ ಬೇಕಾ?"
    );

    fun toLocale(): Locale = Locale.forLanguageTag(bcp47)

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) } ?: ENGLISH
    }
}
