package com.example.data.datasource

import com.example.data.model.HelpCategory
import com.example.data.model.HelpSituation
import com.example.data.model.Helpline

object HelpSeed {

  val helplines: List<Helpline> = listOf(
    Helpline(
      id = "h_112",
      category = HelpCategory.EMERGENCY,
      name = "Emergency Response (ERSS)",
      nameHi = "आपातकालीन सेवा (112 / ERSS)",
      iconEmoji = "🚨",
      number = "112",
      altNumber = null,
      hours = "24x7",
      hoursHi = "24x7",
      whenToCall = "Any emergency needing police, fire, ambulance or other urgent help.",
      whenToCallHi = "पुलिस, दमकल, एम्बुलेंस या किसी भी तुरंत आपातकालीन मदद के लिए कॉल करें।",
      keywords = listOf("emergency", "police", "fire", "ambulance", "danger", "accident"),
      officialUrl = "https://112.gov.in",
      sourceUrl = "https://www.mha.gov.in/emergency-response-support-system-erss",
      verifiedDate = "2026-12-13",
      sortOrder = 0
    ),
    Helpline(
      id = "h_1930",
      category = HelpCategory.CYBER,
      name = "National Cyber Crime Helpline",
      nameHi = "राष्ट्रीय साइबर अपराध हेल्पलाइन",
      iconEmoji = "💻",
      number = "1930",
      altNumber = null,
      hours = "24x7",
      hoursHi = "24x7",
      whenToCall = "Online or UPI fraud, or help filing a cyber crime complaint. Then file full details on cybercrime.gov.in within 24 hours.",
      whenToCallHi = "ऑनलाइन या UPI धोखाधड़ी होने पर या साइबर अपराध शिकायत दर्ज करने में मदद के लिए कॉल करें। इसके बाद 24 घंटे के भीतर cybercrime.gov.in पर पूरी जानकारी दर्ज करें।",
      keywords = listOf("fraud", "scam", "upi", "phishing", "otp", "hacked", "cheated", "online", "bank"),
      officialUrl = "https://cybercrime.gov.in",
      sourceUrl = "https://pib.gov.in/Pressreleaseshare.aspx?PRID=1814120",
      verifiedDate = "2026-12-13",
      sortOrder = 10
    ),
    Helpline(
      id = "h_181",
      category = HelpCategory.WOMEN,
      name = "Women Helpline",
      nameHi = "महिला हेल्पलाइन",
      iconEmoji = "👩",
      number = "181",
      altNumber = null,
      hours = "24x7",
      hoursHi = "24x7",
      whenToCall = "Women facing violence or distress. Connects to police, One Stop Centres, hospitals and legal aid. If 181 does not connect in your state, call 112.",
      whenToCallHi = "हिंसा या संकट का सामना कर रही महिलाओं के लिए। यह पुलिस, वन स्टॉप सेंटर, अस्पताल और निःशुल्क विधिक सहायता से जोड़ती है। यदि आपके राज्य में 181 न लगे, तो 112 पर कॉल करें।",
      keywords = listOf("women", "domestic violence", "harassment", "abuse", "distress", "assault", "stalking"),
      officialUrl = "https://www.myscheme.gov.in/schemes/whl-181",
      sourceUrl = "https://www.myscheme.gov.in/schemes/whl-181",
      verifiedDate = "2026-12-13",
      sortOrder = 20
    ),
    Helpline(
      id = "h_14490",
      category = HelpCategory.WOMEN,
      name = "NCW Women Helpline",
      nameHi = "राष्ट्रीय महिला आयोग (NCW) महिला हेल्पलाइन",
      iconEmoji = "📞",
      number = "14490",
      altNumber = "7827170170",
      hours = "24x7",
      hoursHi = "24x7",
      whenToCall = "Women's complaints handled by the National Commission for Women (domestic violence, workplace harassment, police inaction). Keep calling 112 if in immediate danger.",
      whenToCallHi = "राष्ट्रीय महिला आयोग द्वारा महिलाओं की शिकायतें (घरेलू हिंसा, कार्यस्थल पर उत्पीड़न, पुलिस की निष्क्रियता)। तुरंत खतरे में हों तो 112 पर कॉल करें।",
      keywords = listOf("women", "ncw", "harassment", "workplace", "posh", "domestic violence", "dowry"),
      officialUrl = "https://www.ncw.gov.in/ncw-cells/ncw-women-helpline/",
      sourceUrl = "https://pib.gov.in/FactsheetDetails.aspx?Id=150678",
      verifiedDate = "2026-12-13",
      sortOrder = 21
    ),
    Helpline(
      id = "h_1098",
      category = HelpCategory.CHILDREN,
      name = "CHILDLINE",
      nameHi = "चाइल्डलाइन (CHILDLINE)",
      iconEmoji = "🧒",
      number = "1098",
      altNumber = null,
      hours = "24x7",
      hoursHi = "24x7",
      whenToCall = "Any child in danger, abuse, neglect, child labour, missing or needing rescue.",
      whenToCallHi = "खतरे, दुर्व्यवहार, उपेक्षा, बाल श्रम, लापता होने या बचाव की आवश्यकता वाले किसी भी बच्चे के लिए कॉल करें।",
      keywords = listOf("child", "children", "abuse", "missing", "minor", "labour", "trafficking", "student"),
      officialUrl = "https://www.childlineindia.org",
      sourceUrl = "https://childlineindia.org/a/about/childline-india",
      verifiedDate = "2026-12-13",
      sortOrder = 30
    ),
    Helpline(
      id = "h_1933",
      category = HelpCategory.NARCOTICS,
      name = "MANAS (Narcotics Control Bureau)",
      nameHi = "मानस (नारकोटिक्स कंट्रोल ब्यूरो)",
      iconEmoji = "🚫",
      number = "1933",
      altNumber = null,
      hours = "24x7",
      hoursHi = "24x7",
      whenToCall = "Confidentially report illegal drugs/narcotics trafficking, sale or abuse.",
      whenToCallHi = "अवैध नशीले पदार्थों की तस्करी, बिक्री या दुरुपयोग की गोपनीय शिकायत करने के लिए कॉल करें।",
      keywords = listOf("drugs", "narcotics", "smuggling", "substance", "ncb", "trafficking"),
      officialUrl = "https://ncbmanas.gov.in",
      sourceUrl = "https://www.pib.gov.in/PressReleseDetailm.aspx?PRID=2153181",
      verifiedDate = "2026-12-13",
      sortOrder = 40
    ),
    Helpline(
      id = "h_14446",
      category = HelpCategory.NARCOTICS,
      name = "National De-addiction Helpline",
      nameHi = "राष्ट्रीय नशा मुक्ति हेल्पलाइन",
      iconEmoji = "🩺",
      number = "14446",
      altNumber = null,
      hours = "See official site",
      hoursHi = "आधिकारिक साइट देखें",
      whenToCall = "Free counselling and referral support for anyone struggling with drug or substance dependence.",
      whenToCallHi = "नशे की लत से जूझ रहे किसी भी व्यक्ति के लिए मुफ्त परामर्श और इलाज संबंधी मदद।",
      keywords = listOf("addiction", "deaddiction", "drugs", "alcohol", "counselling", "rehab"),
      officialUrl = "https://socialjustice.gov.in/schemes/42",
      sourceUrl = "https://pib.gov.in/PressReleasePage.aspx?PRID=2085142",
      verifiedDate = "2026-12-13",
      sortOrder = 41
    ),
    Helpline(
      id = "h_15100",
      category = HelpCategory.LEGAL_AID,
      name = "NALSA Legal Aid Helpline",
      nameHi = "NALSA निःशुल्क विधिक सहायता हेल्पलाइन",
      iconEmoji = "⚖️",
      number = "15100",
      altNumber = null,
      hours = "See official site",
      hoursHi = "आधिकारिक साइट देखें",
      whenToCall = "Free legal advice and representation if you cannot afford a lawyer (under Legal Services Authorities Act, 1987). If a call drops, dial 112 in an emergency.",
      whenToCallHi = "यदि आप वकील का खर्च नहीं उठा सकते, तो विधिक सेवा प्राधिकरण अधिनियम 1987 के तहत मुफ्त कानूनी सलाह और निःशुल्क विधिक सहायता के लिए कॉल करें। आपात स्थिति में कॉल कट जाए तो 112 डायल करें।",
      keywords = listOf("legal aid", "lawyer", "advocate", "nalsa", "free", "arrest", "court", "bail"),
      officialUrl = "https://nalsa.gov.in",
      sourceUrl = "https://nalsa.gov.in/?p=10080",
      verifiedDate = "2026-12-13",
      sortOrder = 50
    ),
    Helpline(
      id = "h_1915",
      category = HelpCategory.CONSUMER,
      name = "National Consumer Helpline",
      nameHi = "राष्ट्रीय उपभोक्ता हेल्पलाइन",
      iconEmoji = "🛒",
      number = "1915",
      altNumber = "1800-11-4000",
      hours = "8 AM-8 PM, except national holidays",
      hoursHi = "सुबह 8 – रात 8 बजे (राष्ट्रीय अवकाश को छोड़कर)",
      whenToCall = "Unfair trade practices, defective products, refund refusals or faulty services after the seller ignores your complaint.",
      whenToCallHi = "यदि विक्रेता आपकी शिकायत अनसुनी करे, तो अनुचित व्यापार, खराब सामान, रिफंड से इनकार या खराब सेवा के लिए कॉल करें।",
      keywords = listOf("consumer", "refund", "defective", "seller", "ecommerce", "delivery", "warranty", "fraud"),
      officialUrl = "https://consumerhelpline.gov.in",
      sourceUrl = "https://consumerhelpline.gov.in/public/contact",
      verifiedDate = "2026-12-13",
      sortOrder = 60
    ),
    Helpline(
      id = "h_14416",
      category = HelpCategory.MENTAL_HEALTH,
      name = "Tele-MANAS",
      nameHi = "टेली-मानस (Tele-MANAS)",
      iconEmoji = "💚",
      number = "14416",
      altNumber = "1800-891-4416",
      hours = "24x7",
      hoursHi = "24x7",
      whenToCall = "Free, confidential mental health counselling and emotional distress support in multiple languages.",
      whenToCallHi = "कई भाषाओं में मुफ्त और गोपनीय मानसिक स्वास्थ्य परामर्श और भावनात्मक संकट में सहायता।",
      keywords = listOf("mental health", "stress", "anxiety", "depression", "crisis", "suicide", "counselling", "distress"),
      officialUrl = "https://telemanas.mohfw.gov.in/home",
      sourceUrl = "https://pib.gov.in/PressReleasePage.aspx?PRID=2022057",
      verifiedDate = "2026-12-13",
      sortOrder = 70
    ),
    Helpline(
      id = "h_14567",
      category = HelpCategory.SENIORS,
      name = "Elderline",
      nameHi = "एल्डरलाइन (वरिष्ठ नागरिक हेल्पलाइन)",
      iconEmoji = "🧓",
      number = "14567",
      altNumber = null,
      hours = "8 AM-8 PM",
      hoursHi = "सुबह 8 – रात 8 बजे",
      whenToCall = "Support for senior citizens facing abuse, neglect, pension/legal issues or emergency assistance.",
      whenToCallHi = "दुर्व्यवहार, उपेक्षा, पेंशन या कानूनी समस्याओं या आपात मदद का सामना कर रहे वरिष्ठ नागरिकों के लिए सहायता।",
      keywords = listOf("senior", "elderly", "old age", "parent", "abuse", "pension", "neglect"),
      officialUrl = "https://scw.dosje.gov.in/elderline",
      sourceUrl = "https://www.pib.gov.in/PressReleasePage.aspx?PRID=2314163",
      verifiedDate = "2026-12-13",
      sortOrder = 80
    )
  )

  val situations: List<HelpSituation> = listOf(
    HelpSituation(
      id = "sit_immediate_danger",
      label = "Immediate danger",
      labelHi = "तुरंत खतरा",
      helplineIds = listOf("h_112"),
      firstSteps = listOf(
        "Move to a safe location away from immediate harm if possible.",
        "Dial 112 for police, ambulance, or fire response.",
        "Share your clear location and landmark with the responder."
      ),
      firstStepsHi = listOf(
        "यदि संभव हो तो तुरंत खतरे से दूर किसी सुरक्षित स्थान पर जाएं।",
        "पुलिस, एम्बुलेंस या दमकल की मदद के लिए 112 डायल करें।",
        "कॉल पर अपनी जगह और आस-पास की पहचान साफ-साफ बताएं।"
      )
    ),
    HelpSituation(
      id = "sit_cyber_fraud",
      label = "UPI or online fraud",
      labelHi = "UPI या ऑनलाइन धोखाधड़ी",
      helplineIds = listOf("h_1930", "h_112"),
      firstSteps = listOf(
        "Call 1930 immediately so suspicious bank transfers can be flagged quickly.",
        "Do not share OTPs or install remote screen-sharing apps.",
        "Save transaction IDs/screenshots and file full details on cybercrime.gov.in within 24 hours."
      ),
      firstStepsHi = listOf(
        "तुरंत 1930 पर कॉल करें ताकि संदिग्ध बैंक लेनदेन को जल्दी रोका जा सके।",
        "किसी को OTP न बताएं और न ही स्क्रीन-शेयरिंग ऐप इंस्टॉल करें।",
        "ट्रांज़ैक्शन ID और स्क्रीनशॉट संभाल कर रखें और 24 घंटे के भीतर cybercrime.gov.in पर पूरी शिकायत दर्ज करें।"
      )
    ),
    HelpSituation(
      id = "sit_police_arrest",
      label = "Police stop or arrest",
      labelHi = "पुलिस द्वारा रोकना या गिरफ़्तारी",
      helplineIds = listOf("h_15100", "h_112"),
      firstSteps = listOf(
        "Ask calmly for the officer's name and the reason for stop or arrest.",
        "Request a written arrest memo and ask to inform a relative or friend.",
        "Dial 15100 (NALSA) for free legal aid if you cannot afford a lawyer."
      ),
      firstStepsHi = listOf(
        "शांत रहकर अधिकारी का नाम और रोकने या गिरफ़्तारी का कारण पूछें।",
        "लिखित अरेस्ट मेमो की मांग करें और किसी रिश्तेदार या मित्र को सूचना देने को कहें।",
        "यदि आप वकील का खर्च नहीं उठा सकते, तो निःशुल्क विधिक सहायता के लिए 15100 (NALSA) डायल करें।"
      )
    ),
    HelpSituation(
      id = "sit_women_distress",
      label = "Woman in distress",
      labelHi = "महिला संकट में हो",
      helplineIds = listOf("h_181", "h_14490", "h_112"),
      firstSteps = listOf(
        "Call 112 right away if you are in immediate physical danger.",
        "Call 181 (or 14490 / 7827170170 for NCW) for shelter, police, or legal aid coordination."
      ),
      firstStepsHi = listOf(
        "यदि आप तुरंत शारीरिक खतरे में हैं, तो अभी 112 पर कॉल करें।",
        "आश्रय, पुलिस या निःशुल्क विधिक सहायता के लिए 181 (या NCW के लिए 14490 / 7827170170) पर कॉल करें।"
      )
    ),
    HelpSituation(
      id = "sit_child_safety",
      label = "Child in danger",
      labelHi = "बच्चा खतरे में हो",
      helplineIds = listOf("h_1098", "h_112"),
      firstSteps = listOf(
        "Call 1098 (CHILDLINE, 24x7) for child rescue, abuse, neglect, or missing-child assistance.",
        "Call 112 if immediate police or emergency medical response is needed."
      ),
      firstStepsHi = listOf(
        "बच्चे के बचाव, दुर्व्यवहार, उपेक्षा या लापता होने पर मदद के लिए 1098 (CHILDLINE, 24x7) पर कॉल करें।",
        "तुरंत पुलिस या आपातकालीन चिकित्सा मदद के लिए 112 पर कॉल करें।"
      )
    ),
    HelpSituation(
      id = "sit_consumer",
      label = "Consumer refund dispute",
      labelHi = "उपभोक्ता रिफंड विवाद",
      helplineIds = listOf("h_1915"),
      firstSteps = listOf(
        "Keep your invoice, order ID, and written complaint to the seller.",
        "Call 1915 (8 AM-8 PM, except national holidays) or use consumerhelpline.gov.in."
      ),
      firstStepsHi = listOf(
        "अपना बिल, ऑर्डर ID और विक्रेता को की गई लिखित शिकायत संभाल कर रखें।",
        "1915 (सुबह 8 – रात 8 बजे, राष्ट्रीय अवकाश को छोड़कर) पर कॉल करें या consumerhelpline.gov.in का उपयोग करें।"
      )
    ),
    HelpSituation(
      id = "sit_narcotics",
      label = "Drugs or de-addiction",
      labelHi = "नशा या नशा मुक्ति सहायता",
      helplineIds = listOf("h_1933", "h_14446"),
      firstSteps = listOf(
        "Call 1933 (MANAS) to confidentially report illegal narcotics sale or trafficking.",
        "Call 14446 for free de-addiction counselling and referral support."
      ),
      firstStepsHi = listOf(
        "अवैध नशीले पदार्थों की बिक्री या तस्करी की गोपनीय शिकायत करने के लिए 1933 (मानस) पर कॉल करें।",
        "मुफ्त नशा मुक्ति परामर्श और इलाज संबंधी मदद के लिए 14446 पर कॉल करें।"
      )
    ),
    HelpSituation(
      id = "sit_mental_health",
      label = "Mental health distress",
      labelHi = "मानसिक स्वास्थ्य संकट",
      helplineIds = listOf("h_14416", "h_112"),
      firstSteps = listOf(
        "Call 14416 or 1800-891-4416 (Tele-MANAS, 24x7) for free, confidential support.",
        "If anyone is at immediate risk of harm, dial 112."
      ),
      firstStepsHi = listOf(
        "मुफ्त और गोपनीय सहायता के लिए 14416 या 1800-891-4416 (टेली-मानस, 24x7) पर कॉल करें।",
        "यदि किसी को तुरंत नुकसान पहुंचने का खतरा है, तो 112 डायल करें।"
      )
    ),
    HelpSituation(
      id = "sit_seniors",
      label = "Senior citizen help",
      labelHi = "वरिष्ठ नागरिक सहायता",
      helplineIds = listOf("h_14567", "h_112"),
      firstSteps = listOf(
        "Call 14567 (Elderline, 8 AM-8 PM) for senior abuse, neglect, pension, or support help.",
        "Dial 112 outside hours or in any urgent emergency."
      ),
      firstStepsHi = listOf(
        "वरिष्ठ नागरिकों के साथ दुर्व्यवहार, उपेक्षा, पेंशन या सहायता के लिए 14567 (एल्डरलाइन, सुबह 8 – रात 8 बजे) पर कॉल करें।",
        "तय समय के बाद या किसी भी तुरंत आपातकाल में 112 डायल करें।"
      )
    ),
    HelpSituation(
      id = "sit_legal_aid",
      label = "Need free legal aid",
      labelHi = "निःशुल्क विधिक सहायता चाहिए",
      helplineIds = listOf("h_15100"),
      firstSteps = listOf(
        "Call 15100 (NALSA Legal Aid Helpline) for free legal advice and representation guidance."
      ),
      firstStepsHi = listOf(
        "मुफ्त कानूनी सलाह और वकील की सहायता के लिए 15100 (NALSA हेल्पलाइन) पर कॉल करें।"
      )
    )
  )

  val lessonHelp: Map<String, String> = mapOf(
    "kyl_u3_l2" to "sit_police_arrest",
    "kyl_u3_l3" to "sit_consumer",
    "kyl_u3_l5" to "sit_cyber_fraud"
  )
}
