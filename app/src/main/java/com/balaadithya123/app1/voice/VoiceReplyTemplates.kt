package com.balaadithya123.app1.voice

import com.balaadithya123.app1.data.model.AppLanguage
import com.balaadithya123.app1.data.model.UserRole
import com.balaadithya123.app1.data.model.Worker

object VoiceReplyTemplates {

    fun starterPrompts(lang: AppLanguage, role: UserRole): List<String> = when (role) {
        UserRole.WORKER -> when (lang) {
            AppLanguage.TAMIL -> listOf("நான் இன்னைக்கு வேலைக்கு ரெடி", "எத்தனை லீட்ஸ் இருக்கு?", "முதல் வேலை முடிஞ்சது மார்க் பண்ணு", "எலக்ட்ரீஷியன் ரேட் எவ்வளவு?")
            AppLanguage.HINDI -> listOf("आज मैं काम के लिए तैयार हूँ", "मेरे कितने काम और लीड्स हैं?", "पहला काम पूरा मार्क कर दो", "इलेक्ट्रीशियन रेट क्या है?")
            AppLanguage.TELUGU -> listOf("ఈరోజు నేను పనికి రెడీ", "నాకు ఎన్ని లీడ్స్ ఉన్నాయి?", "మొదటి పని పూర్తయింది మార్క్ చెయ్", "ఎలక్ట్రీషియన్ రేటు ఎంత?")
            AppLanguage.MALAYALAM -> listOf("ഇന്ന് ഞാൻ പണിക്ക് റെഡി ആണ്", "എത്ര ലീഡ്സ് ഉണ്ട്?", "ആദ്യത്തെ പണി കഴിഞ്ഞു മാർക്ക് ചെയ്യൂ", "ഇലക്ട്രീഷ്യൻ റേറ്റ് എത്രയാണ്?")
            AppLanguage.KANNADA -> listOf("ಇವತ್ತು ನಾನು ಕೆಲಸಕ್ಕೆ ರೆಡಿ", "ನನಗೆ ಎಷ್ಟು ಲೀಡ್ಸ್ ಇದೆ?", "ಮೊದಲ ಕೆಲಸ ಮುಗೀತು ಅಂತ ಮಾರ್ಕ್ ಮಾಡಿ", "ಎಲೆಕ್ಟ್ರಿಷಿಯನ್ ರೇಟ್ ಎಷ್ಟು?")
            AppLanguage.ENGLISH -> listOf("I am available today", "How many leads do I have?", "Mark my first project done", "Open my passbook")
        }
        UserRole.AGENCY -> when (lang) {
            AppLanguage.TAMIL -> listOf("எங்க டீம்ல எத்தனை பேர் ரெடி?", "ஏஜென்சி கோடு என்ன?", "புது லீட்ஸ் எவ்வளவு இருக்கு?", "ப்ராஜெக்ட் பக்கம் திற")
            AppLanguage.HINDI -> listOf("टीम में कितने लोग तैयार हैं?", "मेरा एजेंसी कोड क्या है?", "नए कॉलबैक कितने हैं?", "प्रोजेक्ट्स खोलो")
            AppLanguage.TELUGU -> listOf("టీమ్‌లో ఎంతమంది రెడీjarige?", "మా ఏజెన్సీ కోడ్ ఏంటి?", "కొత్త కాల్‌బ్యాక్స్ ఎన్ని?", "ప్రాజెక్ట్స్ ఓపెన్ చెయ్")
            AppLanguage.MALAYALAM -> listOf("ടീമിൽ എത്ര പേർ റെഡി ആണ്?", "എന്റെ ഏജൻസി കോഡ് എന്താണ്?", "പുതിയ കോൾബാക്ക് എത്രയുണ്ട്?", "പ്രോജക്ട്സ് തുറക്കൂ")
            AppLanguage.KANNADA -> listOf("ಟೀಮ್‌ನಲ್ಲಿ ಎಷ್ಟು ಜನ ರೆಡಿ ಇದ್ದಾರೆ?", "ನಮ್ಮ ಏಜೆನ್ಸಿ ಕೋಡು ಏನು?", "ಹೊಸ ಕಾಲ್‌ಬ್ಯಾಕ್ ಎಷ್ಟಿವೆ?", "ಪ್ರಾಜೆಕ್ಟ್ ಓಪನ್ ಮಾಡಿ")
            AppLanguage.ENGLISH -> listOf("How is my team status?", "What is my invite code?", "Any new callbacks?", "Open agency projects")
        }
        UserRole.CUSTOMER -> when (lang) {
            AppLanguage.TAMIL -> listOf("பக்கத்துல நல்ல எலக்ட்ரீஷியன் வேணும்", "குழாய் ரிப்பேர் பிளம்பர் தேடு", "ஏசி சர்வீஸ் ரிமைண்டர் வை", "பிளம்பர் ரேட் எவ்வளவு?")
            AppLanguage.HINDI -> listOf("पास में अच्छा इलेक्ट्रीशियन चाहिए", "नल ठीक करने वाला प्लंबर ढूँढो", "एसी सर्विस का रिमाइंडर लगाओ", "प्लंबर का रेट कितना है?")
            AppLanguage.TELUGU -> listOf("దగ్గర్లో మంచి ఎలక్ట్రీషియన్ కావాలి", "ట్యాప్ రిపేర్ ప్లంబర్ వెతుకు", "ఏసీ సర్వీస్ రిమైండర్ పెట్టు", "ప్లంబర్ రేటు ఎంత?")
            AppLanguage.MALAYALAM -> listOf("അടുത്തുള്ള നല്ല ഇലക്ട്രീഷ്യൻ വേണം", "ടാപ്പ് നന്നാക്കാൻ പ്ലంబറെ നോക്കൂ", "എസി സർവീസ് റിമൈൻഡർ ഇടൂ", "പ്ലംബർ റേറ്റ് എത്രയാണ്?")
            AppLanguage.KANNADA -> listOf("ಹತ್ತಿರದಲ್ಲಿ ಒಳ್ಳೆ ಎಲೆಕ್ಟ್ರೀషಿಯನ್ ಬೇಕು", "ಟ್ಯಾಪ್ ರಿಪೇರಿ ಪ್ಲಂಬರ್ ಹುಡುಕಿ", "ಎಸಿ ಸರ್ವಿಸ್ ರಿಮೈಂಡರ್ ಹಾಕಿ", "ಪ್ಲಂಬರ್ ರೇಟ್ ಎಷ್ಟು?")
            AppLanguage.ENGLISH -> listOf("Find an electrician near me", "I need a plumber for tap leak", "Remind me for AC service", "What is fair electrician rate?")
        }
        UserRole.SUPPLIER -> when (lang) {
            AppLanguage.TAMIL -> listOf("இன்று சிமெண்ட் ரேட் என்ன?", "எத்தனை ப்ரோடக்ட்கள் பட்டியலில்?", "புது கோட்டேஷன் வந்திருக்கா?", "பில்கள் இயக்குங்கள்")
            AppLanguage.HINDI -> listOf("आज सीमेंट का रेट क्या है?", "कितने प्रोडक्ट लिस्टेड हैं?", "नया कोटेशन आया है क्या?", "बिल एक्शन करें")
            AppLanguage.TELUGU -> listOf("ఈరోజు సిమెంట్ రేటు ఎంత?", "ఎన్ని ప్రొడక్ట్స్ లిస్ట్డ్ ఉన్నాయి?", "కొత్త కోటేషన్ వచ్చిందా?", "బిల్ ఏక్షన్ చేయండి")
            AppLanguage.MALAYALAM -> listOf("ഇന്ന് സിമന്റ് റേറ്റ് എത്ര?", "എത്ര പ്രോഡക്ട് ലిస്റ്റഡ് ആണ്?", "പുതിയ കോട്ടേഷൻ വന്നു കിട്ടിയോ?", "ബിൽ ಆക്ഷൻ ചെയ്യൂ")
            AppLanguage.KANNADA -> listOf("ಇವತ್ತು ಸಿಮೆಂಟ್ ರೇಟ್ ಎಷ್ಟು?", "ಎಷ್ಟು ಪ್ರೊಡಕ್ಟ್ಗಳು ಲಿಸ್ಟ್ ಆಗಿವೆ?", "ಹೊಸ ಕೋಟೇಶನ್ ಬಂದಿದೆಯೇ?", "ಬಿಲ್ ಆಕ್ಷನ್ ಮಾಡಿ")
            AppLanguage.ENGLISH -> listOf("What is today's cement rate?", "How many products are listed?", "Any new quote requests?", "Take action on bills")
        }
    }

    fun greetingFor(lang: AppLanguage, role: UserRole): String = when (role) {
        UserRole.WORKER -> when (lang) {
            AppLanguage.TAMIL -> "வணக்கம்! உங்க வேலைகளை பார்க்கணுமா, லீட்ஸ் கேட்கணுமா, இல்ல ஆன்லைன் ஸ்டேட்டஸ் மாத்தணுமா? சாதாரணமா பேசுங்க!"
            AppLanguage.HINDI -> "नमस्ते! आज का काम देखना है, लीड्स चेक करनी हैं, या अवेलेबल ऑन करना है? आराम से बोलिए!"
            AppLanguage.TELUGU -> "నమస్తే! మీ పనులు చూడాలా, లీడ్స్ చెక్ చేయాలా, లేదా రెడీ స్టేటస్ మార్చాలా? మామూలుగా చెప్పండి!"
            AppLanguage.MALAYALAM -> "നമസ്കാരം! ഇന്നത്തെ പണികൾ നോக்கണോ, ലീഡ്സ് കേൾക്കണോ, അതോ റെഡി സ്റ്റാറ്റസ് മാറ്റണോ? സാധാരണ പോലെ സംസാരിക്കൂ!"
            AppLanguage.KANNADA -> "ನಮಸ್ಕಾರ! ಇವತ್ತಿನ ಕೆಲಸ ನೋಡಬೇಕಾ, ಲೀಡ್ಸ್ ಚೆಕ್ ಮಾಡಬೇಕಾ, ಅಥವಾ ರೆಡಿ ಸ್ಟೇಟಸ್ ಚೇಂಜ್ ಮಾಡಬೇಕಾ? ಆರಾಮಾಗಿ ಮಾತಾಡಿ!"
            AppLanguage.ENGLISH -> "Hi! Say things like 'I am available today', 'How many leads do I have?', or 'Mark my first project done'."
        }
        UserRole.AGENCY -> when (lang) {
            AppLanguage.TAMIL -> "வணக்கம்! உங்க டீம் எத்தனை பேர் ரெடி, ஏஜென்சி கோடு, இல்ல புது கால்பேக்ஸ் பத்தி கேளுங்க!"
            AppLanguage.HINDI -> "नमस्ते! टीम की जानकारी, एजेंसी कोड, या नए कॉलबैक के बारे में बोलकर पूछें!"
            AppLanguage.TELUGU -> "నమస్తే! మీ టీమ్ స్టేటస్, ఏజెన్సీ కోడ్, లేదా కొత్త కాల్‌బ్యాక్స్ గురించి అడగండి!"
            AppLanguage.MALAYALAM -> "നമസ్కാരം! ടീം വിവരങ്ങൾ, ഏജൻസി കോഡ്, അല്ലെങ്കിൽ പുതിയ കോൾബാക്കുകൾ ചോദിക്കൂ!"
            AppLanguage.KANNADA -> "ನಮಸ್ಕಾರ! ನಿಮ್ಮ ಟೀಮ್ ಸ್ಟೇಟಸ್, ಏಜೆನ್ಸಿ ಕೋಡ್, ಅಥವಾ ಹೊಸ ಕಾಲ್‌ಬ್ಯಾಕ್ ಬಗ್ಗೆ ಕೇಳಿ!"
            AppLanguage.ENGLISH -> "Hi! Ask me about your team availability, agency invite code, projects, or new callbacks."
        }
        UserRole.CUSTOMER -> lang.greetingSample
        UserRole.SUPPLIER -> when (lang) {
            AppLanguage.TAMIL -> "வணக்கம்! இன்று உங்களின் ப்ரோடக்ட்கள், கோட்டேஷன்கள், அல்லது விலை மாத்தும் பற்றி கேளுங்க!"
            AppLanguage.HINDI -> "नमस्ते! आज के प्रोडक्ट्स, कोटेशन्स, या प्राइस अपडेट के बारे में पूछें!"
            AppLanguage.TELUGU -> "నమస్తే! మీ ప్రొడక్ట్స్, కోటేషన్స్, లేదా ప్రాస్ అప్డేట్ గురించి అడగండి!"
            AppLanguage.MALAYALAM -> "നമസ്കാരം! നിങ്ങളുടെ പ്രോഡക്ട്സ്, കോട്ടേഷനുകൾ, അല്ലെങ്കിൽ വില അപ്ഡേറ്റ് കേൾക്കൂ!"
            AppLanguage.KANNADA -> "ನಮಸ್ಕಾರ! ನಿಮ್ಮ ಪ್ರೊಡಕ್ಟ್ಗಳು, ಕೋಟೇಶನ್ಗಳು, ಅಥವಾ ದರ ಅಪ್‌ಡೇಟ್ ಬಗ್ಗೆ ಕೇಳಿ!"
            AppLanguage.ENGLISH -> "Hi! Ask about your products, quotes, price updates, or catalogue."
        }
    }

    fun workersMatchReply(lang: AppLanguage, category: String, location: String, matches: List<Worker>): String {
        val top = matches.firstOrNull() ?: return noWorkersReply(lang, category)
        val availTextEn = if (top.availableToday) "available right now" else "taking bookings"
        return when (lang) {
            AppLanguage.TAMIL -> "${location} பக்கத்துல ${matches.size} ${category} கிடைச்சிருக்காங்க. டாப்ல ${top.name} (${top.rating} ஸ்டார்) இருக்காங்க — கீழ இருக்குற பட்டனை தட்டி உடனே கால் இல்ல வாட்ஸ்அப் பண்ணலாம்."
            AppLanguage.HINDI -> "${location} के पास ${matches.size} ${category} मिल गए हैं। सबसे अच्छे ${top.name} (${top.rating} स्टार) हैं — नीचे दिए बटन से अभी कॉल या व्हाट्सएप कर सकते हैं।"
            AppLanguage.TELUGU -> "${location} దగ్గర్లో ${matches.size} ${category} దొరికారు. టాప్‌లో ${top.name} (${top.rating} స్టార్) ఉన్నారు — కింద ఉన్న బటన్‌తో వెంటనే కాల్ లేదా వాట్సాప్ చేయొచ్చు."
            AppLanguage.MALAYALAM -> "${location} അടുത്ത് ${matches.size} ${category} உണ്ട്. ഏറ്റവും நல்லത് ${top.name} (${top.rating} ஸ்டார்) ആണ് — താഴെയുള്ള ബട്ടണിൽ തൊട്ട് உடனே കോൾ അല്ലെങ്കിൽ വാട്സാപ്പ് ചെയ്യാം."
            AppLanguage.KANNADA -> "${location} ಹತ್ತಿರ ${matches.size} ${category} ಸಿಕ್ಕಿದ್ದಾರೆ. ಟಾಪ್‌ನಲ್ಲಿ ${top.name} (${top.rating} ಸ್ಟಾರ್) ಇದ್ದಾರೆ — ಕೆಳಗಿರೋ ಬಟನ್ ಒತ್ತಿ ತಕ್ಷಣ ಕಾಲ್ ಅಥವಾ ವಾಟ್ಸಾಪ್ ಮಾಡಬಹುದು."
            AppLanguage.ENGLISH -> "Found ${matches.size} $category pros near $location. Top match is ${top.name} (${top.rating}★), $availTextEn. Tap Call or WhatsApp below!"
        }
    }

    fun noWorkersReply(lang: AppLanguage, category: String): String = when (lang) {
        AppLanguage.TAMIL -> "மன்னிக்கவும், இப்போ $category ஆட்கள் நேரடியா கிடைக்கல. சர்ச் பக்கத்துல எல்லா ஏரியாவும் பார்க்கலாம்."
        AppLanguage.HINDI -> "अभी पास में $category नहीं मिले। सर्च पेज पर जाकर दूसरे इलाके भी देख सकते हैं।"
        AppLanguage.TELUGU -> "క్షమించండి, ఇప్పుడు దగ్గర్లో $category దొరకలేదు. సెర్చ్ పేజీలో వేరే ఏరియాలు చూడొచ్చు."
        AppLanguage.MALAYALAM -> "ക്ഷമിക്കണം, ഇപ്പോൾ അടുത്ത് $category ആളുകളെ കണ്ടില്ല. സെർച്ച് പേജിൽ വേറെ ఏരിയകൾ നോക്കാം."
        AppLanguage.KANNADA -> "ಕ್ಷಮಿಸಿ, ಈಗ ಹತ್ತಿರದಲ್ಲಿ $category ಸಿಗಲಿಲ್ಲ. ಸರ್ಚ್ ಪೇಜ್‌ನಲ್ಲಿ ಬೇರೆ ಏರಿಯಾ ನೋಡಬಹುದು."
        AppLanguage.ENGLISH -> "I didn't find an exact $category match in that area right now. Let's open full search for nearby areas."
    }

    fun languageSwitchedReply(lang: AppLanguage): String = when (lang) {
        AppLanguage.TAMIL -> "சரிங்க! இனி தமிழ்லயே பேசலாம். என்ன உதவி வேணும்னு சொல்லுங்க."
        AppLanguage.HINDI -> "ठीक है! अब हम आसान हिंदी में बात करेंगे। बताइए क्या मदद करूँ?"
        AppLanguage.TELUGU -> "సరే! ఇకపై మనం తెలుగులోనే మాట్లాడుకుందాం. ఏం సహాయం కావాలో చెప్పండి."
        AppLanguage.MALAYALAM -> "ശരി! ഇനി നമുക്ക് മലയാളത്തിൽ സംസാരിക്കാം. എന്താണ് സഹായം വേண்டത്?"
        AppLanguage.KANNADA -> "ಸರಿ! ಇನ್ನು ಕನ್ನಡದಲ್ಲೇ ಮಾತಾಡೋಣ. ಏನು ಸಹಾಯ ಬೇಕು ಹೇಳಿ."
        AppLanguage.ENGLISH -> "Switched to English! How can I help you right now?"
    }
}