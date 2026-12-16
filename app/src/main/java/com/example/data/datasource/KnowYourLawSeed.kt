package com.example.data.datasource

import com.example.data.model.Difficulty
import com.example.data.model.LegalCategory
import com.example.data.model.LegalLearningUnit
import com.example.data.model.LegalQuestion
import com.example.data.model.LessonNode
import com.example.data.model.LessonType
import com.example.data.model.PathTrack

object KnowYourLawSeed {

  private const val VERIFIED_DATE = "2026-12-12"

  val units: List<LegalLearningUnit> = listOf(
    LegalLearningUnit(
      unitNumber = 1,
      title = "Unit 1: Words You Hear Every Day",
      titleHi = "इकाई 1: रोज़मर्रा के कानूनी शब्द",
      description = "Court, police, property, and Latin words explained simply",
      descriptionHi = "न्यायालय, पुलिस, संपत्ति और लैटिन शब्दों की सरल समझ",
      bannerEmoji = "📖",
      themeColor = 0xFF0F766E,
      track = PathTrack.KNOW_YOUR_LAW,
      lessons = listOf(
        LessonNode(
          id = "kyl_u1_l1",
          title = "Court Words",
          titleHi = "न्यायालय के शब्द",
          subtitle = "Plaintiff, summons, order & decree",
          subtitleHi = "वादी, समन, आदेश और डिक्री",
          iconEmoji = "🏛️",
          category = LegalCategory.GENERAL_KNOWLEDGE,
          topicTag = "kyl_u1_l1",
          lessonType = LessonType.WORD,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = true,
          isLocked = false
        ),
        LessonNode(
          id = "kyl_u1_l2",
          title = "Police & Criminal Words",
          titleHi = "पुलिस और आपराधिक शब्द",
          subtitle = "FIR, cognizable, bail & charge sheet",
          subtitleHi = "प्राथमिकी (FIR), संज्ञेय, ज़मानत और चार्जशीट",
          iconEmoji = "🚔",
          category = LegalCategory.CRIMINAL_LAW,
          topicTag = "kyl_u1_l2",
          lessonType = LessonType.WORD,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        LessonNode(
          id = "kyl_u1_l3",
          title = "Money & Property Words",
          titleHi = "पैसे और संपत्ति के शब्द",
          subtitle = "Liability, indemnity, mortgage & lease",
          subtitleHi = "दायित्व, क्षतिपूर्ति, गिरवी और पट्टा",
          iconEmoji = "🏠",
          category = LegalCategory.CIVIL_LAW,
          topicTag = "kyl_u1_l3",
          lessonType = LessonType.WORD,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        LessonNode(
          id = "kyl_u1_l4",
          title = "Latin You Actually Meet",
          titleHi = "आम बोलचाल के लैटिन शब्द",
          subtitle = "Suo motu, sub judice & bona fide",
          subtitleHi = "Suo motu, sub judice और bona fide",
          iconEmoji = "📜",
          category = LegalCategory.GENERAL_KNOWLEDGE,
          topicTag = "kyl_u1_l4",
          lessonType = LessonType.WORD,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        )
      )
    ),
    LegalLearningUnit(
      unitNumber = 2,
      title = "Unit 2: Documents You'll Actually Sign",
      titleHi = "इकाई 2: वे दस्तावेज़ जिन पर आप हस्ताक्षर करते हैं",
      description = "Spot key clauses before putting your signature down",
      descriptionHi = "हस्ताक्षर करने से पहले मुख्य शर्तें पहचानें",
      bannerEmoji = "📄",
      themeColor = 0xFFB45309,
      track = PathTrack.KNOW_YOUR_LAW,
      lessons = listOf(
        LessonNode(
          id = "kyl_u2_l1",
          title = "Stamp Paper & Notary",
          titleHi = "स्टांप पेपर और नोटरी",
          subtitle = "Stamp duty, affidavits & notarisation",
          subtitleHi = "स्टांप शुल्क, शपथ-पत्र और नोटराइज़ेशन",
          iconEmoji = "🖋️",
          category = LegalCategory.LEGAL_DRAFTING,
          topicTag = "kyl_u2_l1",
          lessonType = LessonType.DOCUMENT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = false
        ),
        LessonNode(
          id = "kyl_u2_l2",
          title = "Rent & Leave-and-Licence",
          titleHi = "किराया और लीव एंड लाइसेंस",
          subtitle = "Deposits, lock-in & notice periods",
          subtitleHi = "सिक्योरिटी डिपॉज़िट, लॉक-इन और नोटिस अवधि",
          iconEmoji = "🔑",
          category = LegalCategory.CONTRACT_LAW,
          topicTag = "kyl_u2_l2",
          lessonType = LessonType.DOCUMENT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        LessonNode(
          id = "kyl_u2_l3",
          title = "Agreement vs MoU vs NDA",
          titleHi = "समझौता बनाम MoU बनाम NDA",
          subtitle = "Clauses to read first (+ Risk drill)",
          subtitleHi = "पहले पढ़ने योग्य शर्तें (+ जोखिम अभ्यास)",
          iconEmoji = "📝",
          category = LegalCategory.CONTRACT_LAW,
          topicTag = "kyl_u2_l3",
          lessonType = LessonType.DOCUMENT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        LessonNode(
          id = "kyl_u2_l4",
          title = "Property Papers",
          titleHi = "संपत्ति के कागज़ात",
          subtitle = "Sale deed, gift deed, will & POA",
          subtitleHi = "बिक्री विलेख, दान-पत्र, वसीयत और मुख्तारनामा (POA)",
          iconEmoji = "🏡",
          category = LegalCategory.CIVIL_LAW,
          topicTag = "kyl_u2_l4",
          lessonType = LessonType.DOCUMENT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        LessonNode(
          id = "kyl_u2_l5",
          title = "Notices & Applications",
          titleHi = "नोटिस और आवेदन",
          subtitle = "Legal notice, vakalatnama & RTI",
          subtitleHi = "कानूनी नोटिस, वकालतनामा और RTI",
          iconEmoji = "✉️",
          category = LegalCategory.LEGAL_DRAFTING,
          topicTag = "kyl_u2_l5",
          lessonType = LessonType.DOCUMENT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        )
      )
    ),
    LegalLearningUnit(
      unitNumber = 3,
      title = "Unit 3: Rights You Use Without Knowing",
      titleHi = "इकाई 3: वे अधिकार जिनका आप अनजाने में उपयोग करते हैं",
      description = "Constitutional, police, consumer, RTI & online protections",
      descriptionHi = "संवैधानिक, पुलिस, उपभोक्ता, RTI और ऑनलाइन सुरक्षा अधिकार",
      bannerEmoji = "🛡️",
      themeColor = 0xFF0369A1,
      track = PathTrack.KNOW_YOUR_LAW,
      lessons = listOf(
        LessonNode(
          id = "kyl_u3_l1",
          title = "Constitution in Daily Life",
          titleHi = "रोज़मर्रा के जीवन में संविधान",
          subtitle = "Equality, speech & free legal aid",
          subtitleHi = "समानता, अभिव्यक्ति और निःशुल्क विधिक सहायता",
          iconEmoji = "🇮🇳",
          category = LegalCategory.CONSTITUTION,
          topicTag = "kyl_u3_l1",
          lessonType = LessonType.RIGHTS,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = false
        ),
        LessonNode(
          id = "kyl_u3_l2",
          title = "Police Stop or Arrest",
          titleHi = "पुलिस द्वारा रोकना या गिरफ़्तारी",
          subtitle = "Arrest memo, 24-hour rule & Zero FIR",
          subtitleHi = "गिरफ़्तारी मेमो, 24 घंटे का नियम और Zero FIR",
          iconEmoji = "🚨",
          category = LegalCategory.CRIMINAL_LAW,
          topicTag = "kyl_u3_l2",
          lessonType = LessonType.RIGHTS,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        LessonNode(
          id = "kyl_u3_l3",
          title = "Consumer Rights & Refunds",
          titleHi = "उपभोक्ता अधिकार और रिफंड",
          subtitle = "Defective goods, e-commerce & fora",
          subtitleHi = "खराब सामान, ई-कॉमर्स और उपभोक्ता फोरम",
          iconEmoji = "🛒",
          category = LegalCategory.CIVIL_LAW,
          topicTag = "kyl_u3_l3",
          lessonType = LessonType.RIGHTS,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        LessonNode(
          id = "kyl_u3_l4",
          title = "RTI & Grievances",
          titleHi = "RTI और शिकायतें",
          subtitle = "30-day rule, ₹10 fee & 48h urgency",
          subtitleHi = "30 दिन का नियम, ₹10 शुल्क और 48 घंटे में आपात जवाब",
          iconEmoji = "📬",
          category = LegalCategory.GENERAL_KNOWLEDGE,
          topicTag = "kyl_u3_l4",
          lessonType = LessonType.RIGHTS,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        LessonNode(
          id = "kyl_u3_l5",
          title = "Online Life & Cyber Fraud",
          titleHi = "ऑनलाइन सुरक्षा और साइबर धोखाधड़ी",
          subtitle = "UPI scams, 1930 helpline & DPDP data rights",
          subtitleHi = "UPI ठगी, 1930 हेल्पलाइन और DPDP डेटा अधिकार",
          iconEmoji = "🔒",
          category = LegalCategory.CYBER_LAW,
          topicTag = "kyl_u3_l5",
          lessonType = LessonType.RIGHTS,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        )
      )
    ),
    LegalLearningUnit(
      unitNumber = 4,
      title = "Unit 4: Contracts in Daily Life",
      titleHi = "इकाई 4: रोज़मर्रा के अनुबंध",
      description = "Promises, valid vs void deals, breaches, job and rent terms",
      descriptionHi = "वादे, वैध बनाम शून्य सौदे, अनुबंध भंग, नौकरी और किराये की शर्तें",
      bannerEmoji = "🤝",
      themeColor = 0xFF735612,
      track = PathTrack.KNOW_YOUR_LAW,
      lessons = listOf(
        LessonNode(
          id = "kyl_u4_l1",
          title = "What Makes a Promise Binding",
          titleHi = "कोई वादा कानूनी रूप से पक्का कब होता है",
          subtitle = "Offer, acceptance, consideration & free consent",
          subtitleHi = "प्रस्ताव, स्वीकृति, प्रतिफल और स्वतंत्र सहमति",
          iconEmoji = "🤝",
          category = LegalCategory.CONTRACT_LAW,
          topicTag = "kyl_u4_l1",
          lessonType = LessonType.CONCEPT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = false
        ),
        LessonNode(
          id = "kyl_u4_l2",
          title = "Valid, Void & Voidable",
          titleHi = "वैध, शून्य और शून्यकरणीय अनुबंध",
          subtitle = "Capacity, fraud, coercion & unlawful terms",
          subtitleHi = "सक्षमता, धोखाधड़ी, दबाव और अवैध शर्तें",
          iconEmoji = "⚖️",
          category = LegalCategory.CONTRACT_LAW,
          topicTag = "kyl_u4_l2",
          lessonType = LessonType.CONCEPT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        LessonNode(
          id = "kyl_u4_l3",
          title = "When Someone Breaks the Deal",
          titleHi = "जब कोई समझौता तोड़ दे",
          subtitle = "Breach remedies, notice & compensation",
          subtitleHi = "भंग के उपाय, नोटिस और मुआवज़ा",
          iconEmoji = "📝",
          category = LegalCategory.CONTRACT_LAW,
          topicTag = "kyl_u4_l3",
          lessonType = LessonType.CONCEPT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        LessonNode(
          id = "kyl_u4_l4",
          title = "Job & Rent Contracts",
          titleHi = "नौकरी और किराये के अनुबंध",
          subtitle = "Notice period, deposit, non-compete",
          subtitleHi = "नोटिस अवधि, डिपॉज़िट, नॉन-कम्पीट शर्त",
          iconEmoji = "💼",
          category = LegalCategory.CONTRACT_LAW,
          topicTag = "kyl_u4_l4",
          lessonType = LessonType.DOCUMENT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        )
      )
    ),
    LegalLearningUnit(
      unitNumber = 5,
      title = "Unit 5: Property & Family Papers",
      titleHi = "इकाई 5: संपत्ति और परिवार के दस्तावेज़",
      description = "Title, wills, legal heirs, nominees, registration & mutation",
      descriptionHi = "मालिकाना हक, वसीयत, कानूनी उत्तराधिकारी, नॉमिनी, पंजीकरण और दाखिल-खारिज",
      bannerEmoji = "🏠",
      themeColor = 0xFF0F766E,
      track = PathTrack.KNOW_YOUR_LAW,
      lessons = listOf(
        LessonNode(
          id = "kyl_u5_l1",
          title = "Ownership vs Possession vs Title",
          titleHi = "मालिकाना हक, कब्ज़ा और टाइटल",
          subtitle = "Holding possession vs holding legal title",
          subtitleHi = "कब्ज़ा रखने बनाम कानूनी टाइटल में अंतर",
          iconEmoji = "🔑",
          category = LegalCategory.CIVIL_LAW,
          topicTag = "kyl_u5_l1",
          lessonType = LessonType.CONCEPT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = false
        ),
        LessonNode(
          id = "kyl_u5_l2",
          title = "Will, Legal Heir & Nominee",
          titleHi = "वसीयत, उत्तराधिकारी और नॉमिनी",
          subtitle = "Succession rights vs bank & society nominees",
          subtitleHi = "उत्तराधिकार नियम बनाम बैंक व सोसाइटी नॉमिनी",
          iconEmoji = "📜",
          category = LegalCategory.CIVIL_LAW,
          topicTag = "kyl_u5_l2",
          lessonType = LessonType.DOCUMENT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        LessonNode(
          id = "kyl_u5_l3",
          title = "Registration, Stamp Duty & Mutation",
          titleHi = "पंजीकरण, स्टांप शुल्क और दाखिल-खारिज",
          subtitle = "Sub-registrar deeds & municipal revenue records",
          subtitleHi = "सब-रजिस्ट्रार विलेख और राजस्व रिकॉर्ड",
          iconEmoji = "🏛️",
          category = LegalCategory.CIVIL_LAW,
          topicTag = "kyl_u5_l3",
          lessonType = LessonType.DOCUMENT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        )
      )
    ),
    LegalLearningUnit(
      unitNumber = 6,
      title = "Unit 6: How a Case Moves",
      titleHi = "इकाई 6: मुकदमा कैसे चलता है",
      description = "Courts, time limits, out-of-court settlement & electronic proof",
      descriptionHi = "न्यायालय, समय-सीमा, न्यायालय के बाहर समझौता और इलेक्ट्रॉनिक सबूत",
      bannerEmoji = "⚖️",
      themeColor = 0xFF0369A1,
      track = PathTrack.KNOW_YOUR_LAW,
      lessons = listOf(
        LessonNode(
          id = "kyl_u6_l1",
          title = "The Court Ladder",
          titleHi = "न्यायालय की संरचना",
          subtitle = "Trial courts, High Courts & Supreme Court",
          subtitleHi = "निचले न्यायालय, उच्च न्यायालय और सर्वोच्च न्यायालय",
          iconEmoji = "🪜",
          category = LegalCategory.CIVIL_LAW,
          topicTag = "kyl_u6_l1",
          lessonType = LessonType.CONCEPT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = false
        ),
        LessonNode(
          id = "kyl_u6_l2",
          title = "Civil vs Criminal & Time Limits",
          titleHi = "दीवानी बनाम फौजदारी और समय-सीमा",
          subtitle = "Suit vs prosecution & limitation windows",
          subtitleHi = "दीवानी वाद बनाम अभियोजन और मियाद अवधि",
          iconEmoji = "⏳",
          category = LegalCategory.CIVIL_LAW,
          topicTag = "kyl_u6_l2",
          lessonType = LessonType.CONCEPT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        LessonNode(
          id = "kyl_u6_l3",
          title = "Settling Without Court",
          titleHi = "न्यायालय के बाहर समझौता",
          subtitle = "Lok Adalat, mediation, free legal aid",
          subtitleHi = "लोक अदालत, मध्यस्थता और निःशुल्क विधिक सहायता",
          iconEmoji = "🕊️",
          category = LegalCategory.CIVIL_LAW,
          topicTag = "kyl_u6_l3",
          lessonType = LessonType.RIGHTS,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        LessonNode(
          id = "kyl_u6_l4",
          title = "Documents & Electronic Records as Evidence",
          titleHi = "दस्तावेज़ और इलेक्ट्रॉनिक रिकॉर्ड बतौर सबूत",
          subtitle = "How digital files & records are proved",
          subtitleHi = "डिजिटल फाइल और रिकॉर्ड कैसे साबित होते हैं",
          iconEmoji = "📱",
          category = LegalCategory.CRIMINAL_LAW,
          topicTag = "kyl_u6_l4",
          lessonType = LessonType.DOCUMENT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        )
      )
    )
  )

  val questions: List<LegalQuestion> = listOf(
    // ==========================================
    // UNIT 1, LESSON 1: Court Words (kyl_u1_l1)
    // ==========================================
    LegalQuestion(
      id = "kyl_u1_l1_q1",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      topicTag = "kyl_u1_l1",
      questionText = "Who is the 'plaintiff' in a civil court case?",
      options = listOf(
        "The person who starts the civil suit by filing a plaint",
        "The judge who listens to witnesses and passes an order",
        "The person defending against a money or property claim",
        "The police officer who investigates a reported crime"
      ),
      correctAnswerIndex = 0,
      explanation = "The plaintiff brings a civil lawsuit to court. The person answering that lawsuit is the defendant.",
      legalSource = "Code of Civil Procedure, 1908 (Order IV & Order VII)",
      difficulty = Difficulty.EASY,
      hint = "Think of 'plaint': the plaintiff files the first written claim.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l1_q2",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      topicTag = "kyl_u1_l1",
      questionText = "How does a 'decree' differ from an everyday court 'order'?",
      options = listOf(
        "A decree is verbal only, while an order is always printed",
        "A decree formally decides the main rights in a suit; an order settles procedural steps",
        "An order can only be passed by the Supreme Court of India",
        "There is no difference; both terms mean a police warrant"
      ),
      correctAnswerIndex = 1,
      explanation = "Under Section 2(2) CPC, a decree finally determines the parties' main rights in a suit. An order under Section 2(14) usually handles interim or procedural requests.",
      legalSource = "Sections 2(2), 2(9) & 2(14), Code of Civil Procedure, 1908",
      difficulty = Difficulty.MEDIUM,
      hint = "Judges write a judgment first, then draw up a formal decree stating who won what.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l1_q3",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      topicTag = "kyl_u1_l1",
      questionText = "Rohan receives a court 'summons' by post about a neighbour's boundary suit. What should he do?",
      options = listOf(
        "Ignore it because civil papers are optional invitations",
        "Tear it up unless a police inspector hands it over",
        "Appear on the date named or send a lawyer so the court hears his side",
        "Pay a fine immediately at the nearest post office"
      ),
      correctAnswerIndex = 2,
      explanation = "A summons is an official court notice telling you when to appear and answer. Ignoring it can let the judge decide against you in your absence.",
      legalSource = "Section 27 & Order V, Code of Civil Procedure, 1908",
      difficulty = Difficulty.EASY,
      hint = "Appearing in court ensures your defence is heard before any decision.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l1_q4",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      topicTag = "kyl_u1_l1",
      questionText = "Priya files a writ petition in the High Court because her passport was withheld. Who is the 'respondent'?",
      options = listOf(
        "Priya, who filed the petition",
        "The passport authority asked to answer Priya's petition",
        "The court clerk who stamps the file",
        "Any bystander watching the court hearing"
      ),
      correctAnswerIndex = 1,
      explanation = "In writ petitions and appeals, the petitioner files the petition. The party called upon to answer it is the respondent.",
      legalSource = "Article 226, Constitution of India; High Court Writ Rules",
      difficulty = Difficulty.EASY,
      hint = "Think of 'respond': the respondent responds to the petition.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l1_q5",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      topicTag = "kyl_u1_l1",
      questionText = "Spot the mistake: 'The judge granted an adjournment today, so the case is permanently dismissed.'",
      options = listOf(
        "Judges cannot postpone a hearing once a date is fixed",
        "An adjournment only moves the hearing to a later date; it does not dismiss the case",
        "Only the defendant can request an adjournment, never the plaintiff",
        "An adjournment means the losing side won an appeal"
      ),
      correctAnswerIndex = 1,
      explanation = "An adjournment simply postpones a court hearing to a future date. The case remains active until decided, settled, or dismissed.",
      legalSource = "Order XVII, Code of Civil Procedure, 1908",
      difficulty = Difficulty.EASY,
      hint = "Think of postponing a meeting to next week.",
      verifiedDate = VERIFIED_DATE
    ),

    // ==========================================
    // UNIT 1, LESSON 2: Police & Criminal Words (kyl_u1_l2)
    // ==========================================
    LegalQuestion(
      id = "kyl_u1_l2_q1",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "kyl_u1_l2",
      questionText = "What does 'FIR' (First Information Report) mean?",
      options = listOf(
        "A final court verdict declaring someone guilty",
        "The first police record of a serious crime that lets police investigate right away",
        "A warning letter issued by a bank for late loan EMIs",
        "A private contract signed between two neighbours"
      ),
      correctAnswerIndex = 1,
      explanation = "An FIR is the police's first written record of a cognizable (serious) offence. You are entitled to a free copy right after registration.",
      legalSource = "Section 173, Bharatiya Nagarik Suraksha Sanhita, 2023",
      difficulty = Difficulty.EASY,
      hint = "It stands for First Information Report filed at a police station.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l2_q2",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "kyl_u1_l2",
      questionText = "How is an 'acquittal' different from a 'conviction'?",
      options = listOf(
        "Acquittal means found not guilty; conviction means found guilty",
        "Acquittal applies only before arrest; conviction means granting bail",
        "Conviction means the police dropped the case without trial",
        "Both words mean serving a jail term"
      ),
      correctAnswerIndex = 0,
      explanation = "An acquittal clears the accused because guilt was not proved. A conviction means the court found the accused guilty after trial.",
      legalSource = "Bharatiya Nagarik Suraksha Sanhita, 2023 (Trial Judgments)",
      difficulty = Difficulty.EASY,
      hint = "A = Acquitted (cleared); C = Convicted (guilty).",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l2_q3",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "kyl_u1_l2",
      questionText = "Meera's bike is stolen (a cognizable offence, meaning police can act without a warrant). Can police demand a Magistrate's order before registering her FIR?",
      options = listOf(
        "Yes, police can never write an FIR without a judge's signature",
        "No, for a cognizable offence police must register the FIR and can investigate without a warrant",
        "Only if the bike was worth more than ₹5 lakh",
        "Yes, theft cases always go straight to the Supreme Court"
      ),
      correctAnswerIndex = 1,
      explanation = "Under Section 2(1)(g) and Section 173 BNSS, cognizable offences allow arrest and investigation without a prior warrant. Police cannot refuse an FIR on jurisdiction either (Zero FIR).",
      legalSource = "Sections 2(1)(g) & 173, Bharatiya Nagarik Suraksha Sanhita, 2023",
      difficulty = Difficulty.MEDIUM,
      hint = "Cognizable offences allow immediate police action.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l2_q4",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "kyl_u1_l2",
      questionText = "A court grants 'bail' to an accused person. What does bail actually mean?",
      options = listOf(
        "The person is declared innocent and the case ends",
        "Temporary release from custody on a promise (and bond) to attend court dates",
        "A permanent ban on travelling inside India",
        "A fine that replaces the criminal trial"
      ),
      correctAnswerIndex = 1,
      explanation = "Bail is temporary release while the case continues. The released person must follow court conditions and appear at every hearing.",
      legalSource = "Chapter XXXV (Sections 478–496), BNSS, 2023",
      difficulty = Difficulty.EASY,
      hint = "Bail keeps the person out of jail while waiting for trial, not acquitted.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l2_q5",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "kyl_u1_l2",
      questionText = "Spot the mistake: 'Police filed a charge sheet today, so the accused is now legally guilty.'",
      options = listOf(
        "Only citizens can file a charge sheet, not police officers",
        "A charge sheet is only the police investigation report; only a court decides guilt after trial",
        "A charge sheet is filed only after a person goes to jail for 5 years",
        "Police never send any report to a Magistrate"
      ),
      correctAnswerIndex = 1,
      explanation = "A charge sheet (police report under Section 193 BNSS) lists findings after investigation. The accused remains presumed innocent until proved guilty in court.",
      legalSource = "Section 193, Bharatiya Nagarik Suraksha Sanhita, 2023",
      difficulty = Difficulty.MEDIUM,
      hint = "Investigators gather evidence; only judges decide guilt.",
      verifiedDate = VERIFIED_DATE
    ),

    // ==========================================
    // UNIT 1, LESSON 3: Money & Property Words (kyl_u1_l3)
    // ==========================================
    LegalQuestion(
      id = "kyl_u1_l3_q1",
      category = LegalCategory.CIVIL_LAW,
      topicTag = "kyl_u1_l3",
      questionText = "What does an 'indemnity' clause do in an agreement?",
      options = listOf(
        "Promises one side will pay back or cover specified losses suffered by the other",
        "Cancels all payment duties if it rains",
        "Transfers ownership of a house without paying money",
        "Extends a rent contract automatically by 10 years"
      ),
      correctAnswerIndex = 0,
      explanation = "Under Section 124 of the Indian Contract Act, indemnity is a promise to save another person from loss caused by the promisor or a third party.",
      legalSource = "Section 124, Indian Contract Act, 1872",
      difficulty = Difficulty.EASY,
      hint = "Think of a financial safety shield where one party covers the other's loss.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l3_q2",
      category = LegalCategory.CIVIL_LAW,
      topicTag = "kyl_u1_l3",
      questionText = "What is the key difference between 'title' and 'possession' of a flat?",
      options = listOf(
        "Title is legal ownership; possession is physical control or staying in the flat",
        "Possession applies only to cars, while title applies only to bank accounts",
        "Anyone holding house keys automatically owns the legal title",
        "Title is temporary, while possession lasts forever"
      ),
      correctAnswerIndex = 0,
      explanation = "A tenant has possession (living in the flat) without owning title. The landlord holds legal title (registered ownership) even while away.",
      legalSource = "Transfer of Property Act, 1882 (Sections 54 & 105)",
      difficulty = Difficulty.EASY,
      hint = "A tenant holds the keys, but the owner's name is on the sale deed.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l3_q3",
      category = LegalCategory.CIVIL_LAW,
      topicTag = "kyl_u1_l3",
      questionText = "Arjun pledges his house papers to a bank as security for a home loan. Which legal word describes this arrangement?",
      options = listOf(
        "Mortgage — giving a security interest in immovable property for a loan",
        "Damages — money paid for breaking a promise",
        "Pro bono — free legal work done without fee",
        "Acquittal — being cleared of a criminal charge"
      ),
      correctAnswerIndex = 0,
      explanation = "Under Section 58 of the Transfer of Property Act, a mortgage uses immovable property (like a house or land) as security for repaying a loan.",
      legalSource = "Section 58, Transfer of Property Act, 1882",
      difficulty = Difficulty.EASY,
      hint = "Banks take a home mortgage so they have security if a borrower defaults.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l3_q4",
      category = LegalCategory.CIVIL_LAW,
      topicTag = "kyl_u1_l3",
      questionText = "A car repair shop refuses to hand back your repaired car until you pay the repair bill. What right is the shop using?",
      options = listOf(
        "A lien — the legal right to hold property until a connected debt is paid",
        "A writ of Habeas Corpus",
        "A gift deed",
        "An ex parte decree"
      ),
      correctAnswerIndex = 0,
      explanation = "Under Section 170 of the Indian Contract Act, a repairer (bailee) who improves goods with labour and skill has a particular lien to retain them until paid.",
      legalSource = "Section 170, Indian Contract Act, 1872",
      difficulty = Difficulty.MEDIUM,
      hint = "A mechanic's 'hold until paid' right is called a lien.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l3_q5",
      category = LegalCategory.CIVIL_LAW,
      topicTag = "kyl_u1_l3",
      questionText = "Spot the mistake: 'My coworking desk agreement calls itself a lease, so even though it is just a shared pass, I can sublet it like an apartment.'",
      options = listOf(
        "A lease gives exclusive possession of property, while a licence only gives permission to use",
        "Courts never look past the title printed on top of a paper",
        "All leases are automatically free of rent",
        "Only government offices can grant a licence"
      ),
      correctAnswerIndex = 0,
      explanation = "Courts look at real rights, not the heading. A lease (Section 105 TPA) transfers exclusive possession; a licence (Section 52 Easements Act) is personal permission.",
      legalSource = "Section 105, TPA, 1882; Section 52, Indian Easements Act, 1882",
      difficulty = Difficulty.MEDIUM,
      hint = "Substance beats labels: exclusive possession is the test for a lease.",
      verifiedDate = VERIFIED_DATE
    ),

    // ==========================================
    // UNIT 1, LESSON 4: Latin You Actually Meet (kyl_u1_l4)
    // ==========================================
    LegalQuestion(
      id = "kyl_u1_l4_q1",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      topicTag = "kyl_u1_l4",
      questionText = "When a High Court starts a case 'suo motu' after reading a news report, what does 'suo motu' mean?",
      options = listOf(
        "On its own motion, without waiting for anyone to file a petition",
        "Behind closed doors with zero written record",
        "Only after receiving permission from Parliament",
        "In favour of the wealthier party"
      ),
      correctAnswerIndex = 0,
      explanation = "'Suo motu' means on the court's own initiative. Constitutional courts use it when urgent public issues demand action without a formal petitioner.",
      legalSource = "Articles 32 & 226, Constitution of India",
      difficulty = Difficulty.EASY,
      hint = "Think of 'self-motivated': the court moves by itself.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l4_q2",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      topicTag = "kyl_u1_l4",
      questionText = "What does 'prima facie' mean when a judge checks an early complaint?",
      options = listOf(
        "At first glance — the basic facts look sufficient on the surface before full trial",
        "Proved 100% beyond any possible doubt",
        "A case dismissed for arriving late",
        "A secret payment made outside court"
      ),
      correctAnswerIndex = 0,
      explanation = "'Prima facie' literally means 'on the first face'. It shows whether a claim looks strong enough on initial papers to move forward.",
      legalSource = "Code of Civil Procedure, 1908 (Order XXXIX) & Criminal Procedure",
      difficulty = Difficulty.EASY,
      hint = "'Prima' = first, 'facie' = face or look.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l4_q3",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      topicTag = "kyl_u1_l4",
      questionText = "A city minister refuses to comment on a live court dispute, saying 'the matter is sub judice'. What does that mean?",
      options = listOf(
        "The matter is currently before a judge for decision",
        "The case ended ten years ago",
        "The judge has already retired from service",
        "The dispute is private and never reached any court"
      ),
      correctAnswerIndex = 0,
      explanation = "'Sub judice' means under judicial consideration in court. People often avoid public comment so they do not prejudice a pending trial.",
      legalSource = "Contempt of Courts Act, 1971 (Pending Proceedings)",
      difficulty = Difficulty.EASY,
      hint = "'Sub' = under, 'judice' = judge.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l4_q4",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      topicTag = "kyl_u1_l4",
      questionText = "A senior lawyer takes up a poor student's appeal 'pro bono'. What does 'pro bono' mean?",
      options = listOf(
        "For the public good — legal work done free of charge",
        "Work charged at double the normal hourly fee",
        "Work handled only outside India",
        "Representation without filing a vakalatnama"
      ),
      correctAnswerIndex = 0,
      explanation = "'Pro bono publico' means for the public good. Advocates and legal aid panels offer free representation so money does not block justice.",
      legalSource = "Article 39A, Constitution of India; Legal Services Authorities Act, 1987",
      difficulty = Difficulty.EASY,
      hint = "Think of 'bono' = good, done for the community without a fee.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u1_l4_q5",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      topicTag = "kyl_u1_l4",
      questionText = "Spot the mistake: 'The court passed an ex parte stay, meaning both sides argued together before the order was signed.'",
      options = listOf(
        "Ex parte means an order passed after hearing only one side (usually because of urgency or absence)",
        "Ex parte means only the police signed the order",
        "Status quo and ex parte both mean a final acquittal",
        "Bona fide means acting dishonestly in secret"
      ),
      correctAnswerIndex = 0,
      explanation = "'Ex parte' means from one side only. A judge may pass an urgent interim stay after hearing one party, or proceed if the other ignored summons.",
      legalSource = "Order IX & Order XXXIX Rule 3, Code of Civil Procedure, 1908",
      difficulty = Difficulty.MEDIUM,
      hint = "'Ex parte' literally means 'from one party'.",
      verifiedDate = VERIFIED_DATE
    ),

    // ==========================================
    // UNIT 2, LESSON 1: Stamp Paper & Notary (kyl_u2_l1)
    // ==========================================
    LegalQuestion(
      id = "kyl_u2_l1_q1",
      category = LegalCategory.LEGAL_DRAFTING,
      topicTag = "kyl_u2_l1",
      questionText = "What is an 'affidavit'?",
      options = listOf(
        "A written statement of facts sworn to be true before a notary or oath officer",
        "A tax receipt issued by an online shopping website",
        "An oral promise made over a phone call",
        "A bank loan approval letter"
      ),
      correctAnswerIndex = 0,
      explanation = "An affidavit is a written declaration confirmed on oath or affirmation. Giving a false statement in an affidavit is a punishable offence.",
      legalSource = "Section 3(3), General Clauses Act, 1897; Oaths Act, 1969",
      difficulty = Difficulty.EASY,
      hint = "You swear or affirm at the end that the facts stated are true.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l1_q2",
      category = LegalCategory.LEGAL_DRAFTING,
      topicTag = "kyl_u2_l1",
      questionText = "What does a Notary Public actually verify when notarising your document?",
      options = listOf(
        "Your identity and that you signed willingly before them — not that every claim is legal advice",
        "That Parliament approved your contract",
        "That the contract will definitely win in court without evidence",
        "That no stamp duty applies in your state"
      ),
      correctAnswerIndex = 0,
      explanation = "Under the Notaries Act, 1952, a notary verifies the signer's identity, administers oaths, and attests signatures. Notarisation is not government approval of the deal.",
      legalSource = "Section 8, The Notaries Act, 1952",
      difficulty = Difficulty.EASY,
      hint = "A notary checks who signed and administers the oath.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l1_q3",
      category = LegalCategory.LEGAL_DRAFTING,
      topicTag = "kyl_u2_l1",
      questionText = "Vikram signs a loan agreement on plain white paper without paying required stamp duty, then tries to use it in court. What happens under Section 35 of the Indian Stamp Act?",
      options = listOf(
        "The court keeps it permanently secret",
        "An unstamped or under-stamped instrument cannot be admitted in evidence until duty and penalty are paid",
        "Both parties go straight to jail for 10 years",
        "Stamp duty only applies to wills, never to loan agreements"
      ),
      correctAnswerIndex = 1,
      explanation = "Under Section 35 of the Indian Stamp Act, 1899, an unstamped agreement is generally inadmissible in court evidence until proper stamp duty and penalty are paid.",
      legalSource = "Section 35, Indian Stamp Act, 1899",
      difficulty = Difficulty.MEDIUM,
      hint = "Insufficient stamp duty blocks using the paper in court until cured.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l1_q4",
      category = LegalCategory.LEGAL_DRAFTING,
      topicTag = "kyl_u2_l1",
      questionText = "Can you use e-Stamp paper instead of physical green stamp paper for a valid agreement in states that offer e-Stamping?",
      options = listOf(
        "No, only 19th-century green paper is valid anywhere in India",
        "Yes, digital e-Stamp certificates pay valid stamp duty just like physical stamp paper",
        "Only if notarised twice by two different banks",
        "E-stamps work only for criminal bail bonds"
      ),
      correctAnswerIndex = 1,
      explanation = "Electronic stamping (e-Stamping) is an approved, tamper-resistant way to pay stamp duty across participating Indian states.",
      legalSource = "Indian Stamp Act, 1899 (State e-Stamping Rules)",
      difficulty = Difficulty.EASY,
      hint = "Stamp duty is a tax — paying it via official e-Stamp gives the same legal proof.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l1_q5",
      category = LegalCategory.LEGAL_DRAFTING,
      topicTag = "kyl_u2_l1",
      questionText = "Spot the mistake: 'My house sale deed is notarised, so I don't need to register it at the Sub-Registrar office.'",
      options = listOf(
        "Notarisation replaces government registration for all houses",
        "Notarisation does NOT replace compulsory registration; immovable property sales >= ₹100 must be registered",
        "House sales only need an oral handshake",
        "A notary can transfer land title on their stamp"
      ),
      correctAnswerIndex = 1,
      explanation = "Under Section 17 of the Registration Act, 1908 and Section 54 TPA, sales of immovable property worth ₹100 or more must be registered at the Sub-Registrar office. Notarising alone cannot transfer title.",
      legalSource = "Section 17, Registration Act, 1908; Section 54, TPA, 1882",
      difficulty = Difficulty.MEDIUM,
      hint = "Only a Sub-Registrar's registration records transfer of house ownership.",
      verifiedDate = VERIFIED_DATE
    ),

    // ==========================================
    // UNIT 2, LESSON 2: Rent & Leave-and-Licence (kyl_u2_l2)
    // ==========================================
    LegalQuestion(
      id = "kyl_u2_l2_q1",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "kyl_u2_l2",
      questionText = "Why do many city landlords prefer a 'Leave and Licence' agreement instead of a long-term 'Lease'?",
      options = listOf(
        "A licence gives permission to occupy without creating a permanent tenancy interest in the property",
        "Licencees never have to pay monthly rent",
        "Leave and licence agreements are valid without signatures",
        "A lease forbids using electricity in the house"
      ),
      correctAnswerIndex = 0,
      explanation = "A licence (Section 52, Indian Easements Act) grants temporary permission to stay without transferring an estate or strong statutory tenancy rights.",
      legalSource = "Section 52, Indian Easements Act, 1882; Section 105, TPA, 1882",
      difficulty = Difficulty.EASY,
      hint = "Permission to use vs transfer of a property interest.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l2_q2",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "kyl_u2_l2",
      questionText = "What does a 'lock-in period' mean in a rental agreement?",
      options = listOf(
        "The landlord can lock the flat door anytime after 10 PM",
        "Neither side (or the bound side) can end the agreement early without paying the agreed penalty",
        "The tenant gets a free extra month of rent",
        "The security deposit turns into a non-refundable gift"
      ),
      correctAnswerIndex = 1,
      explanation = "During a lock-in period (say 6 months), leaving early usually triggers a fee equal to rent for the remaining lock-in months unless both agree otherwise.",
      legalSource = "Indian Contract Act, 1872 (Agreed Term & Section 74)",
      difficulty = Difficulty.EASY,
      hint = "You are 'locked in' for those initial months.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l2_q3",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "kyl_u2_l2",
      questionText = "Neha signs a 2-year (24-month) residential lease on plain paper without registering it. Under Section 17 of the Registration Act, what is required?",
      options = listOf(
        "Nothing; leases of any length never need registration",
        "A lease exceeding 1 year must be compulsorily registered; otherwise it works only month-to-month",
        "2-year leases require Supreme Court approval",
        "Only commercial shops need registration, never flats"
      ),
      correctAnswerIndex = 1,
      explanation = "Section 107 TPA and Section 17(1)(d) of the Registration Act require leases from year to year or exceeding 1 year to be registered. That is why many standard agreements are drafted for 11 months.",
      legalSource = "Section 17(1)(d) & 49, Registration Act, 1908; Section 107, TPA, 1882",
      difficulty = Difficulty.MEDIUM,
      hint = "Remember why 11-month rent agreements are so common in India.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l2_q4",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "kyl_u2_l2",
      questionText = "Before handing over keys, what is the smartest step a tenant should take to protect their security deposit?",
      options = listOf(
        "Pay the final month's rent twice in cash without receipts",
        "Take dated photos/videos of existing wear-and-tear and list fixtures on move-in",
        "Delete the signed agreement once moved in",
        "Ignore electricity meter readings completely"
      ),
      correctAnswerIndex = 1,
      explanation = "Move-in photos and a written inventory prevent unfair deductions for pre-existing cracks, paint marks, or broken fittings when you move out.",
      legalSource = "Section 108(m), Transfer of Property Act, 1882 (Reasonable Wear and Tear)",
      difficulty = Difficulty.EASY,
      hint = "Proof of the flat's starting condition protects your deposit at exit.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l2_q5",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "kyl_u2_l2",
      questionText = "Spot the mistake: 'My rent contract says the security deposit is refundable within 30 days, unless the landlord decides otherwise for normal paint fading.'",
      options = listOf(
        "Normal wear and tear like faded paint should NOT eat your deposit; unfair deductions can be challenged",
        "Landlords always own the security deposit permanently",
        "Tenants must repaint an entire building every month",
        "Security deposits are illegal in every state"
      ),
      correctAnswerIndex = 0,
      explanation = "Ordinary wear and tear from normal living is expected under Section 108(m) TPA. A landlord can only deduct proven unpaid rent, bills, or real damage beyond normal wear.",
      legalSource = "Section 108(m), Transfer of Property Act, 1882",
      difficulty = Difficulty.MEDIUM,
      hint = "Normal aging of paint is not tenant damage.",
      verifiedDate = VERIFIED_DATE
    ),

    // ==========================================
    // UNIT 2, LESSON 3: Agreement vs MoU vs NDA (kyl_u2_l3)
    // ==========================================
    LegalQuestion(
      id = "kyl_u2_l3_q1",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "kyl_u2_l3",
      questionText = "What turns a simple 'agreement' into an enforceable 'contract' under Indian law?",
      options = listOf(
        "Using expensive golden ink",
        "Enforceability by law — free consent, competent adults, lawful price/value (consideration), and lawful goal",
        "Printing the title 'MOU' at the top",
        "Having at least 50 pages of text"
      ),
      correctAnswerIndex = 1,
      explanation = "Under Sections 2(h) and 10 of the Indian Contract Act, an agreement enforceable by law is a contract. Social promises without legal intent are not enforceable contracts.",
      legalSource = "Sections 2(h) & 10, Indian Contract Act, 1872",
      difficulty = Difficulty.EASY,
      hint = "Every contract is an agreement, plus legal enforceability.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l3_q2",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "kyl_u2_l3",
      questionText = "What is the main purpose of an NDA (Non-Disclosure Agreement)?",
      options = listOf(
        "To keep shared business secrets, code, or client data confidential",
        "To transfer real estate ownership to an employee",
        "To waive salary payments for 1 year",
        "To grant a divorce without going to court"
      ),
      correctAnswerIndex = 0,
      explanation = "An NDA stops the receiving side from leaking or misusing private information shared during talks, employment, or vendor work.",
      legalSource = "Section 27, Indian Contract Act, 1872 (Confidentiality Protection)",
      difficulty = Difficulty.EASY,
      hint = "Non-Disclosure = do not disclose secrets.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l3_q3",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "kyl_u2_l3",
      questionText = "A startup signs a 'Memorandum of Understanding (MoU)' that sets exact prices, delivery dates, and penalties, even though the title says 'Non-Binding MoU'. Could parts of it bind them?",
      options = listOf(
        "No, the words 'MoU' on page 1 block all court action forever",
        "Yes, if the words inside show firm promises, price, and legal intent, courts may enforce those clauses",
        "MoUs only bind companies listed in Mumbai",
        "Only if signed on a Sunday"
      ),
      correctAnswerIndex = 1,
      explanation = "Courts read the actual clauses and intent, not just the label 'MoU'. Clear obligations plus consideration can make an MoU legally binding.",
      legalSource = "Sections 2(h) & 10, Indian Contract Act, 1872",
      difficulty = Difficulty.MEDIUM,
      hint = "Look at the body of the document, not just its headline.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l3_q4",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "kyl_u2_l3",
      questionText = "When you have only 2 minutes to scan a freelance contract before signing, which clauses should you read first?",
      options = listOf(
        "Only the font size and company logo",
        "Payment & late fees, scope/IP ownership, liability cap, termination notice, and dispute city",
        "Only the cover page table of contents",
        "Just the witness blanks at the bottom"
      ),
      correctAnswerIndex = 1,
      explanation = "Money, ownership of work, risk limits, how to exit, and where disputes are fought decide 90% of real-world contract trouble.",
      legalSource = "Indian Contract Act, 1872 (Core Commercial Clauses)",
      difficulty = Difficulty.EASY,
      hint = "Check money, ownership, risk cap, exit, and court city.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l3_q5",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "kyl_u2_l3",
      questionText = "Spot the mistake: 'My employment offer says I cannot work in the entire software industry anywhere in India for 3 years after leaving.'",
      options = listOf(
        "Post-employment non-compete bans stopping you from earning a living are generally void under Section 27",
        "Employers can ban former staff from any job for life",
        "Only interns are protected by contract law",
        "Section 27 bans confidentiality clauses during employment too"
      ),
      correctAnswerIndex = 0,
      explanation = "Section 27 of the Indian Contract Act makes agreements restraining a lawful trade or profession after leaving employment void. Keeping company trade secrets private (NDA), however, stays valid.",
      legalSource = "Section 27, Indian Contract Act, 1872",
      difficulty = Difficulty.MEDIUM,
      hint = "Protecting secrets is valid; banning your livelihood after you quit is void.",
      verifiedDate = VERIFIED_DATE
    ),

    // ==========================================
    // UNIT 2, LESSON 4: Property Papers (kyl_u2_l4)
    // ==========================================
    LegalQuestion(
      id = "kyl_u2_l4_q1",
      category = LegalCategory.CIVIL_LAW,
      topicTag = "kyl_u2_l4",
      questionText = "What does a registered 'Sale Deed' prove?",
      options = listOf(
        "That full ownership (title) of the property legally transferred from seller to buyer",
        "Only that two people thought about buying a flat next year",
        "Only that a broker showed you the house",
        "A temporary 11-month stay permission"
      ),
      correctAnswerIndex = 0,
      explanation = "A registered Sale Deed under Section 54 TPA and Section 17 Registration Act is the primary legal document transferring ownership of immovable property.",
      legalSource = "Section 54, TPA, 1882; Section 17, Registration Act, 1908",
      difficulty = Difficulty.EASY,
      hint = "An Agreement to Sell is a promise to sell later; the Sale Deed completes the ownership transfer.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l4_q2",
      category = LegalCategory.CIVIL_LAW,
      topicTag = "kyl_u2_l4",
      questionText = "How does a 'Power of Attorney (POA)' work when someone sells a flat?",
      options = listOf(
        "A POA lets an agent act on the owner's behalf, NOT become the owner through the POA alone",
        "A POA permanently transfers house ownership without a registered sale deed",
        "A POA remains valid even after the person who gave it passes away",
        "A POA can only be given to a bank manager"
      ),
      correctAnswerIndex = 0,
      explanation = "A Power of Attorney only authorises an agent to sign or manage tasks for the owner. Immovable property ownership still requires a registered deed of conveyance (like a Sale Deed).",
      legalSource = "Powers-of-Attorney Act, 1882; Section 54, TPA, 1882",
      difficulty = Difficulty.MEDIUM,
      hint = "Authority to sign for someone is NOT ownership.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l4_q3",
      category = LegalCategory.CIVIL_LAW,
      topicTag = "kyl_u2_l4",
      questionText = "A parent wants to gift a house to their daughter without taking any money. Under Section 123 TPA, what is essential?",
      options = listOf(
        "An oral blessing at a family dinner is enough",
        "A written Gift Deed signed by the donor, attested by at least 2 witnesses, and registered",
        "Only a WhatsApp message to the housing society",
        "Paying the market price in cash first"
      ),
      correctAnswerIndex = 1,
      explanation = "Under Section 123 of the Transfer of Property Act, gifting immovable property of ANY value requires a registered instrument signed by the donor and attested by two witnesses.",
      legalSource = "Section 123, Transfer of Property Act, 1882",
      difficulty = Difficulty.MEDIUM,
      hint = "Unlike small cash gifts, gifting land or a flat always requires registration plus 2 witnesses.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l4_q4",
      category = LegalCategory.CIVIL_LAW,
      topicTag = "kyl_u2_l4",
      questionText = "Grandfather writes a valid 'Will' under Section 63 of the Indian Succession Act. How many attesting witnesses must sign it?",
      options = listOf(
        "Zero — witnesses are optional for wills",
        "At least two witnesses who saw the testator sign (or heard acknowledgment of signature)",
        "Exactly ten government officers",
        "Only the person receiving the house in the will"
      ),
      correctAnswerIndex = 1,
      explanation = "Section 63 of the Indian Succession Act requires the testator's signature plus attestation by at least two witnesses. Under Section 67, a gift to a witness (or their spouse) is void!",
      legalSource = "Sections 63 & 67, Indian Succession Act, 1925",
      difficulty = Difficulty.MEDIUM,
      hint = "Two independent witnesses who are NOT inheriting under the will.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l4_q5",
      category = LegalCategory.CIVIL_LAW,
      topicTag = "kyl_u2_l4",
      questionText = "Spot the mistake: 'Registration of a will is compulsory under law, so an unregistered handwritten will is automatically fake.'",
      options = listOf(
        "Registering a will is optional (though helpful against tampering); a properly signed and witnessed will is valid",
        "Every handwritten will is illegal in India",
        "Wills expire after 11 months unless renewed",
        "Only advocates can write a will"
      ),
      correctAnswerIndex = 0,
      explanation = "Under Section 18 of the Registration Act, registering a will is optional. As long as it meets Section 63 Succession Act (signed + 2 witnesses), it is legally valid.",
      legalSource = "Section 18(e), Registration Act, 1908; Section 63, Indian Succession Act, 1925",
      difficulty = Difficulty.MEDIUM,
      hint = "Sale deeds and gift deeds of flats require registration; wills do not.",
      verifiedDate = VERIFIED_DATE
    ),

    // ==========================================
    // UNIT 2, LESSON 5: Notices & Applications (kyl_u2_l5)
    // ==========================================
    LegalQuestion(
      id = "kyl_u2_l5_q1",
      category = LegalCategory.LEGAL_DRAFTING,
      topicTag = "kyl_u2_l5",
      questionText = "What is a 'vakalatnama'?",
      options = listOf(
        "A signed form authorising an advocate to represent you and file papers in court",
        "A bank cheque that bounced for low balance",
        "A government property tax receipt",
        "A court order sending someone to jail"
      ),
      correctAnswerIndex = 0,
      explanation = "Under Order III Rule 4 CPC, a vakalatnama is the written authority you sign appointing your advocate to appear, plead, and act for you in a court case.",
      legalSource = "Order III Rule 4, Code of Civil Procedure, 1908",
      difficulty = Difficulty.EASY,
      hint = "'Vakeel' means advocate; 'nama' means written authority.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l5_q2",
      category = LegalCategory.LEGAL_DRAFTING,
      topicTag = "kyl_u2_l5",
      questionText = "What is the main purpose of sending a 'Legal Notice' before filing a civil case?",
      options = listOf(
        "To formally warn the other side, state your claim, and give a chance to settle before court",
        "To replace the judge and declare victory on your own",
        "To impose immediate jail punishment without a court hearing",
        "To waive your right to sue later"
      ),
      correctAnswerIndex = 0,
      explanation = "A legal notice puts your complaint and demand on formal record and invites settlement. For some claims — like bounced cheques or suits against government — prior notice is mandatory.",
      legalSource = "Section 80 CPC; Section 138 Negotiable Instruments Act, 1881",
      difficulty = Difficulty.EASY,
      hint = "Notice first, lawsuit second — sometimes required by statute.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l5_q3",
      category = LegalCategory.LEGAL_DRAFTING,
      topicTag = "kyl_u2_l5",
      questionText = "A client's cheque for ₹50,000 bounces. Within how many days of getting the bank's dishonour memo must you send a written demand notice under Section 138 NI Act?",
      options = listOf(
        "Within 30 days of receiving the bank return memo",
        "Within 5 years",
        "Notice is optional for bounced cheques",
        "Within 2 hours by phone call only"
      ),
      correctAnswerIndex = 0,
      explanation = "Under Section 138(b) of the Negotiable Instruments Act, you must send a written demand notice within 30 days of bank dishonour info, giving the drawer 15 days to pay.",
      legalSource = "Section 138, Negotiable Instruments Act, 1881",
      difficulty = Difficulty.MEDIUM,
      hint = "Remember the 30-15-30 rule for cheque bounce notices.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l5_q4",
      category = LegalCategory.LEGAL_DRAFTING,
      topicTag = "kyl_u2_l5",
      questionText = "Before suing a State Government department over a non-urgent civil dispute, how much advance notice does Section 80 CPC require?",
      options = listOf(
        "2 months written notice",
        "Zero notice in all cases",
        "10 years",
        "24 hours verbal notice"
      ),
      correctAnswerIndex = 0,
      explanation = "Section 80 CPC requires 2 months' written notice before suing the government or a public officer for official acts, unless the court grants permission under Section 80(2) for urgent relief.",
      legalSource = "Section 80, Code of Civil Procedure, 1908",
      difficulty = Difficulty.MEDIUM,
      hint = "Two months gives public offices time to resolve genuine claims before litigation.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u2_l5_q5",
      category = LegalCategory.LEGAL_DRAFTING,
      topicTag = "kyl_u2_l5",
      questionText = "Spot the mistake: 'To file an RTI application under Section 6(1), I must first explain why I personally need the information and attach a stamp-paper affidavit.'",
      options = listOf(
        "Section 6(2) clearly says you do NOT need to give any reason for asking under RTI, and a plain paper/portal request works",
        "Every RTI requires hiring a Supreme Court senior advocate",
        "RTI fees are ₹5,000 minimum",
        "Only government employees may file an RTI"
      ),
      correctAnswerIndex = 0,
      explanation = "Under Section 6(2) of the RTI Act, 2005, an applicant does not have to give reasons for seeking public information. Any Indian citizen can apply simply in writing or online.",
      legalSource = "Section 6(1) & 6(2), Right to Information Act, 2005",
      difficulty = Difficulty.EASY,
      hint = "Citizens never have to justify why they want public records.",
      verifiedDate = VERIFIED_DATE
    ),

    // ==========================================
    // UNIT 3, LESSON 1: Constitution in Daily Life (kyl_u3_l1)
    // ==========================================
    LegalQuestion(
      id = "kyl_u3_l1_q1",
      category = LegalCategory.CONSTITUTION,
      topicTag = "kyl_u3_l1",
      questionText = "Which Fundamental Right under Article 14 protects every person in India?",
      options = listOf(
        "Equality before the law and equal protection of the laws",
        "Free international flights every year",
        "Right to avoid paying any taxes",
        "Right to carry weapons without a licence"
      ),
      correctAnswerIndex = 0,
      explanation = "Article 14 forbids the State from denying equality before the law to any person in India. It stops arbitrary or unfair government treatment.",
      legalSource = "Article 14, Constitution of India",
      difficulty = Difficulty.EASY,
      hint = "It guarantees fairness and non-arbitrariness for everyone.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l1_q2",
      category = LegalCategory.CONSTITUTION,
      topicTag = "kyl_u3_l1",
      questionText = "What does Article 21 protect for every human being inside India (not only citizens)?",
      options = listOf(
        "Right to life and personal liberty — which courts read to include dignity, clean environment, and privacy",
        "Right to vote in municipal elections at age 10",
        "Right to form monopolies without regulation",
        "Immunity from all traffic rules"
      ),
      correctAnswerIndex = 0,
      explanation = "Article 21 promises no person shall be deprived of life or personal liberty except according to fair, just, and reasonable procedure established by law.",
      legalSource = "Article 21, Constitution of India; Maneka Gandhi (1978)",
      difficulty = Difficulty.EASY,
      hint = "Life and liberty with dignity.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l1_q3",
      category = LegalCategory.CONSTITUTION,
      topicTag = "kyl_u3_l1",
      questionText = "Riya cannot afford a lawyer for her family maintenance dispute. Which constitutional principle ensures she can get free legal aid?",
      options = listOf(
        "Article 39A (Equal justice and free legal aid) backed by Legal Services Authorities (NALSA / DLSA)",
        "Article 370",
        "Only wealthy taxpayers get court-appointed lawyers",
        "Free legal aid exists only for criminal appeals in Delhi"
      ),
      correctAnswerIndex = 0,
      explanation = "Article 39A directs free legal aid so poverty never blocks justice. District, State, and National Legal Services Authorities provide free lawyers to eligible people.",
      legalSource = "Article 39A, Constitution of India; Section 12, Legal Services Authorities Act, 1987",
      difficulty = Difficulty.EASY,
      hint = "Eligible persons (women, children, SC/ST, low-income) get free legal aid via DLSA/NALSA.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l1_q4",
      category = LegalCategory.CONSTITUTION,
      topicTag = "kyl_u3_l1",
      questionText = "If a citizen's Fundamental Right is violated by the State, which court can they directly approach using Article 32 or Article 226?",
      options = listOf(
        "The Supreme Court (Article 32) or a High Court (Article 226)",
        "Only the local traffic police station",
        "Only a private arbitrator",
        "Citizens have no court remedy against the government"
      ),
      correctAnswerIndex = 0,
      explanation = "Article 32 makes the right to move the Supreme Court for Fundamental Rights a Fundamental Right itself. High Courts under Article 226 also issue writs for Fundamental and legal rights.",
      legalSource = "Articles 32 & 226, Constitution of India",
      difficulty = Difficulty.EASY,
      hint = "Dr. Ambedkar called Article 32 the heart and soul of the Constitution.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l1_q5",
      category = LegalCategory.CONSTITUTION,
      topicTag = "kyl_u3_l1",
      questionText = "Spot the mistake: 'Article 19(1)(a) gives absolute free speech, so anyone can legally publish fake defamation or incite immediate violence.'",
      options = listOf(
        "Freedom of speech is subject to reasonable restrictions under Article 19(2) such as defamation and public order",
        "Article 19 applies only inside Parliament",
        "Criticism of government policies is completely banned",
        "Free speech protects only printed newspapers, never online posts"
      ),
      correctAnswerIndex = 0,
      explanation = "Article 19(1)(a) strongly protects free speech, including online, as confirmed in Shreya Singhal (2015). However, Article 19(2) allows narrow, reasonable limits like defamation and incitement.",
      legalSource = "Articles 19(1)(a) & 19(2), Constitution of India",
      difficulty = Difficulty.MEDIUM,
      hint = "Rights are balanced with reasonable legal boundaries.",
      verifiedDate = VERIFIED_DATE
    ),

    // ==========================================
    // UNIT 3, LESSON 2: Police Stop or Arrest (kyl_u3_l2)
    // ==========================================
    LegalQuestion(
      id = "kyl_u3_l2_q1",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "kyl_u3_l2",
      questionText = "Under Article 22(2) and Section 58 BNSS, within how long must an arrested person be produced before the nearest Magistrate?",
      options = listOf(
        "Within 24 hours (excluding necessary travel time)",
        "Within 7 days",
        "Within 30 days",
        "Only when police finish writing the charge sheet"
      ),
      correctAnswerIndex = 0,
      explanation = "Both the Constitution (Article 22(2)) and Section 58 BNSS strictly require producing any arrested person before a Magistrate within 24 hours, excluding journey time.",
      legalSource = "Article 22(2), Constitution of India; Section 58, BNSS, 2023",
      difficulty = Difficulty.EASY,
      hint = "The strict 24-hour judicial check prevents secret custody.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l2_q2",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "kyl_u3_l2",
      questionText = "If someone is arrested, who must police immediately inform under Section 48 BNSS (and the D.K. Basu guidelines)?",
      options = listOf(
        "A friend, relative, or person nominated by the arrested person",
        "Nobody, until 15 days pass",
        "Only local newspapers",
        "Only their employer's HR department"
      ),
      correctAnswerIndex = 0,
      explanation = "Section 48 BNSS requires police to inform a friend or relative nominated by the arrested person right away, and enter the details in the station diary.",
      legalSource = "Section 48, BNSS, 2023; D.K. Basu v. State of West Bengal (1997)",
      difficulty = Difficulty.EASY,
      hint = "You have the right for a loved one to know where you are held.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l2_q3",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "kyl_u3_l2",
      questionText = "Aman's phone is snatched at a railway station far from his home, and the local police tell him to go back to his home district to report it. Are they right?",
      options = listOf(
        "No — under Section 173 BNSS, police must record a 'Zero FIR' regardless of location and forward it later",
        "Yes, FIRs can only be filed in your hometown",
        "Zero FIR applies only to road accidents over ₹10 lakh",
        "Snatching reports can only be filed after 30 days"
      ),
      correctAnswerIndex = 0,
      explanation = "Section 173 BNSS gives statutory backing to Zero FIR: any police station receiving news of a cognizable crime must register it right away without refusing on territorial grounds.",
      legalSource = "Section 173(1), Bharatiya Nagarik Suraksha Sanhita, 2023",
      difficulty = Difficulty.MEDIUM,
      hint = "Zero FIR gets number '0' first, then transfers to the right station.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l2_q4",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "kyl_u3_l2",
      questionText = "Under Article 20(3) of the Constitution, can police force an accused person to confess against themselves?",
      options = listOf(
        "No — no person accused of an offence can be compelled to be a witness against themselves",
        "Yes, coerced confessions inside a police station are strong court evidence",
        "Yes, unless the person holds a law degree",
        "Right against self-incrimination exists only in civil tax disputes"
      ),
      correctAnswerIndex = 0,
      explanation = "Article 20(3) protects the right against compelled self-incrimination. Confessions made solely to a police officer are also generally inadmissible under Section 23(1) BSA.",
      legalSource = "Article 20(3), Constitution of India; Section 23, BSA, 2023",
      difficulty = Difficulty.EASY,
      hint = "You cannot be forced to testify against yourself.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l2_q5",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "kyl_u3_l2",
      questionText = "Spot the mistake: 'Whenever police accuse someone of an offence carrying 3 years' jail, they must automatically arrest them immediately.'",
      options = listOf(
        "For offences punishable up to 7 years, police must record specific necessity or issue a notice to appear first (Sec. 35 BNSS)",
        "Police never have power to arrest anyone even with a warrant",
        "Notice to appear only applies after conviction",
        "Anyone arrested has no right to consult a lawyer"
      ),
      correctAnswerIndex = 0,
      explanation = "Following Arnesh Kumar (2014) and Section 35 BNSS, for crimes punishable up to 7 years, arrest is not automatic; police ordinarily issue an appearance notice unless specific statutory risks exist.",
      legalSource = "Section 35, BNSS, 2023; Arnesh Kumar v. State of Bihar (2014) 8 SCC 273",
      difficulty = Difficulty.MEDIUM,
      hint = "Notice first, arrest only when genuinely necessary for <=7 year offences.",
      verifiedDate = VERIFIED_DATE
    ),

    // ==========================================
    // UNIT 3, LESSON 3: Consumer Rights & Refunds (kyl_u3_l3)
    // ==========================================
    LegalQuestion(
      id = "kyl_u3_l3_q1",
      category = LegalCategory.CIVIL_LAW,
      topicTag = "kyl_u3_l3",
      questionText = "Who counts as a 'consumer' under the Consumer Protection Act, 2019?",
      options = listOf(
        "Someone who buys goods or hires services for personal use (including online purchases)",
        "A wholesaler buying goods only to resell in a shop for profit",
        "Someone receiving a completely free government ration with no fee",
        "Only people holding a credit card"
      ),
      correctAnswerIndex = 0,
      explanation = "Section 2(7) covers anyone buying goods or hiring services (offline or online) for consideration, except buyers purchasing goods for resale or commercial profit.",
      legalSource = "Section 2(7), Consumer Protection Act, 2019",
      difficulty = Difficulty.EASY,
      hint = "Personal buyers (offline or e-commerce) are covered; commercial resellers are excluded.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l3_q2",
      category = LegalCategory.CIVIL_LAW,
      topicTag = "kyl_u3_l3",
      questionText = "A shopkeeper displays a sign saying 'No refunds on defective electronics sold on discount'. Does that override your statutory right?",
      options = listOf(
        "Yes, printed shop signs always beat Acts of Parliament",
        "No — selling defective goods or refusing remedy for defects is an unfair practice even on discounted items",
        "Consumer law excludes everything bought during festive sales",
        "Refunds apply only to groceries"
      ),
      correctAnswerIndex = 1,
      explanation = "A blanket 'No exchange / no refund' notice cannot excuse selling defective goods or deficient services under the Consumer Protection Act, 2019.",
      legalSource = "Sections 2(10), 2(47) & 39, Consumer Protection Act, 2019",
      difficulty = Difficulty.EASY,
      hint = "A shop sign cannot erase legal protection against broken goods.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l3_q3",
      category = LegalCategory.CIVIL_LAW,
      topicTag = "kyl_u3_l3",
      questionText = "Kavita paid ₹1.2 lakh for a faulty laptop and wants to file a consumer complaint near her home. Which Commission hears claims where value paid is up to ₹50 lakh?",
      options = listOf(
        "District Consumer Disputes Redressal Commission (up to ₹50 lakh paid)",
        "Only the Supreme Court of India",
        "National Consumer Commission (over ₹2 crore only)",
        "A criminal sessions court"
      ),
      correctAnswerIndex = 0,
      explanation = "Under the Consumer Protection (Jurisdiction) Rules, 2021, the District Commission hears cases where consideration paid is up to ₹50 lakh — and you can file where you live or work!",
      legalSource = "Section 34, Consumer Protection Act, 2019 & 2021 Jurisdiction Rules",
      difficulty = Difficulty.MEDIUM,
      hint = "District <= ₹50 lakh; State > ₹50 lakh to ₹2 crore; National > ₹2 crore.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l3_q4",
      category = LegalCategory.CIVIL_LAW,
      topicTag = "kyl_u3_l3",
      questionText = "Do you have to pay court fees or hire a lawyer to complain to the District Consumer Commission for a small ₹12,000 phone refund?",
      options = listOf(
        "Hiring an advocate is compulsory and fees cost ₹10,000",
        "No — consumers can file in person or online via e-Daakhil, and claims up to ₹5 lakh have zero filing fee",
        "You can file only in Delhi regardless of where you live",
        "You must file within 24 hours of purchase"
      ),
      correctAnswerIndex = 1,
      explanation = "Consumers may argue their own case without an advocate, file online through e-Daakhil/e-Jagriti, and generally pay no court fee for claims up to ₹5 lakh within 2 years.",
      legalSource = "Sections 35 & 69, Consumer Protection Act, 2019; Consumer Rules 2020",
      difficulty = Difficulty.EASY,
      hint = "The consumer system was designed to be accessible and affordable.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l3_q5",
      category = LegalCategory.CIVIL_LAW,
      topicTag = "kyl_u3_l3",
      questionText = "Spot the mistake: 'I paid ₹3 lakh for defective home furniture, so by adding a ₹3 crore mental stress claim I can jump straight to the National Commission.'",
      options = listOf(
        "Pecuniary jurisdiction is decided by the actual consideration paid (₹3 lakh), not inflated compensation figures",
        "Only the National Commission handles furniture disputes",
        "Compensation claims are banned under consumer law",
        "You must file in the High Court instead"
      ),
      correctAnswerIndex = 0,
      explanation = "The Consumer Protection Act bases pecuniary limits on the value of goods or services actually paid as consideration (₹3 lakh = District Commission), stopping artificial inflation.",
      legalSource = "Sections 34, 47 & 58, Consumer Protection Act, 2019",
      difficulty = Difficulty.MEDIUM,
      hint = "Look at the price paid, not the damages requested.",
      verifiedDate = VERIFIED_DATE
    ),

    // ==========================================
    // UNIT 3, LESSON 4: RTI & Grievances (kyl_u3_l4)
    // ==========================================
    LegalQuestion(
      id = "kyl_u3_l4_q1",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      topicTag = "kyl_u3_l4",
      questionText = "Under Section 7(1) of the RTI Act, 2005, within how many days must a Public Information Officer (PIO) normally reply to your request?",
      options = listOf(
        "30 days from receiving the application",
        "365 days",
        "72 days",
        "No deadline exists under law"
      ),
      correctAnswerIndex = 0,
      explanation = "Normally, the PIO must provide information or a reasoned refusal within 30 days. If another authority holds the record, it transfers within 5 days.",
      legalSource = "Section 7(1), Right to Information Act, 2005",
      difficulty = Difficulty.EASY,
      hint = "One month — 30 days.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l4_q2",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      topicTag = "kyl_u3_l4",
      questionText = "What is the special RTI deadline when the requested information concerns a person's life or liberty?",
      options = listOf(
        "48 hours",
        "60 days",
        "6 months",
        "10 working weeks"
      ),
      correctAnswerIndex = 0,
      explanation = "The proviso to Section 7(1) of the RTI Act mandates a reply within 48 hours whenever the information involves someone's life or personal liberty.",
      legalSource = "Proviso to Section 7(1), Right to Information Act, 2005",
      difficulty = Difficulty.EASY,
      hint = "Just two days for urgent life-or-liberty matters.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l4_q3",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      topicTag = "kyl_u3_l4",
      questionText = "Sonia files an RTI with a Central Government office, paying the ₹10 fee, and receives no reply even after 40 days. Which extra benefit applies if records are finally given late?",
      options = listOf(
        "Under Section 7(6), information must be provided free of any extra copying fee once the deadline passes",
        "She must pay ₹10,000 penalty for waiting",
        "Her right to appeal disappears forever",
        "She can never file another RTI"
      ),
      correctAnswerIndex = 0,
      explanation = "Under Section 7(6) RTI Act, if the PIO misses the deadline, the applicant receives the information free of charge, and can also file a First Appeal within 30 days under Section 19.",
      legalSource = "Sections 7(6) & 19(1), Right to Information Act, 2005",
      difficulty = Difficulty.MEDIUM,
      hint = "Late response = zero extra copying charges plus right to First Appeal.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l4_q4",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      topicTag = "kyl_u3_l4",
      questionText = "Which portal lets any citizen submit complaints about central or state public service delays (like delayed pension or passport)?",
      options = listOf(
        "CPGRAMS (Centralized Public Grievance Redress and Monitoring System) alongside statutory RTI appeals",
        "Only a physical postcard to Parliament",
        "A private gaming leaderboard",
        "Only the Supreme Court registry counter"
      ),
      correctAnswerIndex = 0,
      explanation = "RTI helps you get public records and reasons; CPGRAMS (pgportal.gov.in) lets citizens lodge service grievances directly with government departments.",
      legalSource = "Right to Information Act, 2005; DARPG CPGRAMS Framework",
      difficulty = Difficulty.EASY,
      hint = "RTI gets information; CPGRAMS tracks public grievance redressal.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l4_q5",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      topicTag = "kyl_u3_l4",
      questionText = "Spot the mistake: 'I can file an RTI to force my private gym or neighbour's startup company to reveal its salary sheet.'",
      options = listOf(
        "RTI applies to 'public authorities' (government bodies and substantially government-funded entities), not purely private firms",
        "RTI covers every private household in India",
        "People Below Poverty Line (BPL) must pay triple the RTI fee",
        "Only English applications are valid under RTI"
      ),
      correctAnswerIndex = 0,
      explanation = "Section 2(h) of the RTI Act limits RTI to public authorities. For private companies, you may request records regulated by a public authority via that regulator, or exercise privacy rights.",
      legalSource = "Section 2(h) & Section 7(5), Right to Information Act, 2005",
      difficulty = Difficulty.MEDIUM,
      hint = "Public funds and public bodies fall under RTI; BPL applicants pay ₹0 fee.",
      verifiedDate = VERIFIED_DATE
    ),

    // ==========================================
    // UNIT 3, LESSON 5: Online Life & Cyber Fraud (kyl_u3_l5)
    // ==========================================
    LegalQuestion(
      id = "kyl_u3_l5_q1",
      category = LegalCategory.CYBER_LAW,
      topicTag = "kyl_u3_l5",
      questionText = "A scammer uses your stolen PAN/photo or creates a fake bank profile pretending to be your friend to cheat you via UPI. Which IT Act provisions punish online identity theft and personation?",
      options = listOf(
        "Sections 66C (identity theft) and 66D (cheating by personation using a computer resource)",
        "Section 66A (struck down in 2015)",
        "Section 138 Negotiable Instruments Act",
        "No Indian law covers online impersonation"
      ),
      correctAnswerIndex = 0,
      explanation = "Sections 66C and 66D of the Information Technology Act, 2000 carry up to 3 years imprisonment and ₹1 lakh fine for identity theft and online cheating by personation.",
      legalSource = "Sections 66C & 66D, Information Technology Act, 2000",
      difficulty = Difficulty.MEDIUM,
      hint = "66C = Credentials/Identity Theft; 66D = Deceit/Personation.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l5_q2",
      category = LegalCategory.CYBER_LAW,
      topicTag = "kyl_u3_l5",
      questionText = "Under India's Digital Personal Data Protection (DPDP) Act, 2023, who is a 'Data Principal' and who is a 'Data Fiduciary'?",
      options = listOf(
        "Data Principal = the individual whose data it is; Data Fiduciary = the app/company deciding why and how to process it",
        "Data Principal = the app developer; Data Fiduciary = the internet router",
        "Both words mean the police officer investigating fraud",
        "Only banks count as Data Principals"
      ),
      correctAnswerIndex = 0,
      explanation = "Sections 2(i) and 2(j) DPDP Act define the individual citizen as the Data Principal and the organisation determining data purpose and means as the Data Fiduciary.",
      legalSource = "Sections 2(i) & 2(j), Digital Personal Data Protection Act, 2023",
      difficulty = Difficulty.EASY,
      hint = "You are the Principal (owner of your data); the app holds fiduciary responsibility.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l5_q3",
      category = LegalCategory.CYBER_LAW,
      topicTag = "kyl_u3_l5",
      questionText = "₹18,000 is stolen from Deepa's UPI account via a phishing link 10 minutes ago. What should she do FIRST to have the best chance of freezing the money?",
      options = listOf(
        "Wait 3 months before checking her bank passbook",
        "Call national cyber helpline 1930 (or report at cybercrime.gov.in) AND alert her bank right away to put a lien/freeze on the trail",
        "Share her OTP publicly on social media",
        "Delete all transaction screenshots and SMS alerts"
      ),
      correctAnswerIndex = 1,
      explanation = "Calling 1930 or reporting immediately on the National Cyber Crime Reporting Portal helps banks freeze fraudster accounts before funds are withdrawn. Keep all UTR numbers and screenshots.",
      legalSource = "MHA Citizen Financial Cyber Fraud Reporting System (1930); RBI Zero-Liability Circular (2017)",
      difficulty = Difficulty.EASY,
      hint = "Minutes matter: 1930 alerts banks across India fast.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l5_q4",
      category = LegalCategory.CYBER_LAW,
      topicTag = "kyl_u3_l5",
      questionText = "An app asks for your Aadhaar photo using a pre-ticked 'I agree to share with all partners' box buried in small grey print. Under Section 6 of the DPDP Act framework, is that valid consent?",
      options = listOf(
        "Yes, hidden pre-ticked boxes are permanent irrevocable consent",
        "No — valid consent must be free, specific, informed, unconditional, and unambiguous via clear affirmative action",
        "Consent is only needed for offline paper forms",
        "Users are barred by law from ever withdrawing consent"
      ),
      correctAnswerIndex = 1,
      explanation = "Section 6 DPDP Act requires a clear yes from you after a plain-language notice, and lets you withdraw consent as easily as you gave it. (DPDP Rules 2025 phase in full fiduciary duties through May 13, 2027.)",
      legalSource = "Section 6, DPDP Act, 2023; DPDP Rules, 2025 (G.S.R. 846(E))",
      difficulty = Difficulty.MEDIUM,
      hint = "You must actively say yes with clear information, and be able to opt out later.",
      verifiedDate = VERIFIED_DATE
    ),
    LegalQuestion(
      id = "kyl_u3_l5_q5",
      category = LegalCategory.CYBER_LAW,
      topicTag = "kyl_u3_l5",
      questionText = "Spot the mistake: 'Police can arrest me today under Section 66A of the IT Act for a sarcastic tweet criticizing a city road.'",
      options = listOf(
        "Section 66A was struck down completely as unconstitutional by the Supreme Court in Shreya Singhal (2015)",
        "Section 66A is still enforced for all tweets over 20 words",
        "Only emojis are illegal under Section 66A",
        "Citizens have zero free speech rights online"
      ),
      correctAnswerIndex = 0,
      explanation = "In Shreya Singhal v. Union of India (2015), the Supreme Court struck down Section 66A in full as vague and overbroad, and later directed police not to register cases under it.",
      legalSource = "Shreya Singhal v. Union of India (2015) 5 SCC 1; Article 19(1)(a)",
      difficulty = Difficulty.EASY,
      hint = "Section 66A is dead law since 2015.",
      verifiedDate = VERIFIED_DATE
    )
  )
}
