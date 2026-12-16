package com.example.data.datasource

import com.example.data.datasource.content.chambersReadingLawQuestions
import com.example.data.datasource.content.chambersUnit1ExpansionQuestions
import com.example.data.datasource.content.chambersUnit2ExpansionQuestions
import com.example.data.datasource.content.chambersUnit3ExpansionQuestions
import com.example.data.datasource.content.kylContractsQuestions
import com.example.data.datasource.content.kylProcedureQuestions
import com.example.data.datasource.content.kylPropertyQuestions
import com.example.data.model.Achievement
import com.example.data.model.DailyHabit
import com.example.data.model.Difficulty
import com.example.data.model.HabitTimeSlot
import com.example.data.model.LegalCategory
import com.example.data.model.LegalQuestion
import com.example.data.model.LessonType
import com.example.data.model.PathTrack
import com.example.data.model.ProductivityChallenge

object LegalDataSeed {

  private val baseAndChambersQuestions: List<LegalQuestion> = listOf(
    // 1. Indian Constitution
    LegalQuestion(
      id = "const_01",
      category = LegalCategory.CONSTITUTION,
      topicTag = "u1_l1",
      questionText = "Which landmark 13-judge bench decision of the Supreme Court established the 'Basic Structure Doctrine', restricting Parliament's amending power under Article 368?",
      options = listOf(
        "Golaknath v. State of Punjab (1967)",
        "Kesavananda Bharati v. State of Kerala (1973)",
        "Minerva Mills v. Union of India (1980)",
        "Maneka Gandhi v. Union of India (1978)"
      ),
      correctAnswerIndex = 1,
      explanation = "In Kesavananda Bharati (1973), a 13-judge constitutional bench ruled by a 7-6 majority that while Parliament can amend any part of the Constitution under Art. 368, it cannot alter or destroy its 'Basic Structure'.",
      legalSource = "Article 368, Constitution of India; Kesavananda Bharati v. State of Kerala (1973) 4 SCC 225",
      difficulty = Difficulty.MEDIUM,
      hint = "Decided on April 24, 1973 by the largest bench in Indian Supreme Court history.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "const_02",
      category = LegalCategory.CONSTITUTION,
      topicTag = "u1_l2",
      questionText = "Under Article 32 of the Constitution, which prerogative writ is issued to command a public official or authority to perform a mandatory statutory or public duty?",
      options = listOf(
        "Habeas Corpus",
        "Mandamus",
        "Quo Warranto",
        "Certiorari"
      ),
      correctAnswerIndex = 1,
      explanation = "Mandamus ('We Command') is an extraordinary judicial remedy directing an inferior court, tribunal, or public officer to perform a mandatory public duty prescribed by law.",
      legalSource = "Article 32 & 226, Constitution of India; Gujarat State Financial Corp. v. Lotus Hotels (1983)",
      difficulty = Difficulty.EASY,
      hint = "The Latin word means 'We Command'.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "const_03",
      category = LegalCategory.CONSTITUTION,
      topicTag = "u1_l3",
      questionText = "The right to privacy was unanimously recognized as an intrinsic part of the right to life and personal liberty under Article 21 in which milestone judgment?",
      options = listOf(
        "Navtej Singh Johar v. Union of India",
        "Justice K.S. Puttaswamy (Retd.) v. Union of India (2017)",
        "Shreya Singhal v. Union of India",
        "A.K. Gopalan v. State of Madras"
      ),
      correctAnswerIndex = 1,
      explanation = "A 9-judge bench in K.S. Puttaswamy (2017) unanimously held that privacy is a fundamental right guaranteed under Article 21 and Part III of the Constitution.",
      legalSource = "Article 21, Constitution of India; Justice K.S. Puttaswamy (Retd.) v. Union of India (2017) 10 SCC 1",
      difficulty = Difficulty.EASY,
      hint = "Delivered by a 9-judge bench in 2017 concerning Aadhaar and biometric privacy.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "const_04",
      category = LegalCategory.CONSTITUTION,
      topicTag = "u1_l2",
      questionText = "Which writ literally asks 'By what authority?' to challenge a person's legal entitlement to hold a substantive public office?",
      options = listOf(
        "Prohibition",
        "Mandamus",
        "Quo Warranto",
        "Habeas Corpus"
      ),
      correctAnswerIndex = 2,
      explanation = "Quo Warranto prevents usurpation of public office by inquiring into the legality of a claimant's appointment under constitutional or statutory authority.",
      legalSource = "Article 32 & 226, Constitution of India; University of Mysore v. Govinda Rao (AIR 1965 SC 491)",
      difficulty = Difficulty.MEDIUM,
      hint = "Directly translates from Latin as 'by what warrant or authority'.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "const_05",
      category = LegalCategory.CONSTITUTION,
      topicTag = "u1_l1",
      questionText = "Which 5-judge Constitution Bench decision struck down Clauses (4) and (5) of Article 368 (inserted by the 42nd Amendment) and held that Parliament's limited amending power is itself a Basic Structure feature?",
      options = listOf(
        "Minerva Mills Ltd. v. Union of India (1980)",
        "Sankari Prasad v. Union of India (1951)",
        "A.K. Gopalan v. State of Madras (1950)",
        "ADM Jabalpur v. Shivkant Shukla (1976)"
      ),
      correctAnswerIndex = 0,
      explanation = "In Minerva Mills (1980), a 5-judge Constitution Bench ruled that Parliament cannot enlarge its limited amending power into an absolute power or destroy the harmony between Fundamental Rights and Directive Principles.",
      legalSource = "Article 368, Constitution of India; Minerva Mills Ltd. v. Union of India (1980) 3 SCC 625",
      difficulty = Difficulty.MEDIUM,
      hint = "Decided in 1980; invalidated the 42nd Amendment's attempt to immunise constitutional amendments from judicial review.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "const_06",
      category = LegalCategory.CONSTITUTION,
      topicTag = "u1_l1",
      questionText = "In I.R. Coelho v. State of Tamil Nadu (2007), a 9-judge bench held that laws inserted into the Ninth Schedule after which cut-off date remain open to Basic Structure judicial review?",
      options = listOf(
        "26 January 1950",
        "24 April 1973",
        "25 June 1975",
        "1 July 2024"
      ),
      correctAnswerIndex = 1,
      explanation = "April 24, 1973 is the date Kesavananda Bharati was pronounced. In I.R. Coelho (2007), a 9-judge bench held that every post-24 April 1973 insertion into the Ninth Schedule can be tested on the Basic Structure doctrine.",
      legalSource = "Article 31B & Ninth Schedule; I.R. Coelho v. State of Tamil Nadu (2007) 2 SCC 1",
      difficulty = Difficulty.HARD,
      hint = "It matches the exact pronouncement date of Kesavananda Bharati.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "const_07",
      category = LegalCategory.CONSTITUTION,
      topicTag = "u1_l1",
      questionText = "Under the Proviso to Article 368(2), an amendment altering Supreme Court powers, State representation in Parliament, or the Seventh Schedule lists requires BOTH special parliamentary majority and ratification by:",
      options = listOf(
        "All State Legislatures unanimously",
        "Legislatures of not less than one-half of the States by resolution",
        "A national public referendum",
        "Only the Rajya Sabha by simple majority"
      ),
      correctAnswerIndex = 1,
      explanation = "Federal provisions listed in the Proviso to Article 368(2) require a special majority in each House of Parliament plus ratification by at least half of the State Legislatures before Presidential assent.",
      legalSource = "Article 368(2) Proviso, Constitution of India",
      difficulty = Difficulty.MEDIUM,
      hint = "Protects federal balance by requiring at least 50% of State Legislatures to concur.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "const_08",
      category = LegalCategory.CONSTITUTION,
      topicTag = "u1_l1",
      questionText = "In Indira Nehru Gandhi v. Raj Narain (1975), the Supreme Court struck down Clause (4) of Article 329A primarily because placing Prime Ministerial election disputes beyond judicial scrutiny violated which Basic Structure principle?",
      options = listOf(
        "Parliamentary sovereignty over all courts",
        "Free and fair elections, Rule of Law, and Judicial Review",
        "Uniform Civil Code under Article 44",
        "Executive privilege over cabinet minutes"
      ),
      correctAnswerIndex = 1,
      explanation = "Applying Kesavananda Bharati for the first time to invalidate a constitutional amendment, the 5-judge bench struck down Article 329A(4) as violating democracy, free and fair elections, and judicial review.",
      legalSource = "Articles 329A & 368; Indira Nehru Gandhi v. Raj Narain (1975 Supp SCC 1)",
      difficulty = Difficulty.HARD,
      hint = "The first case where a constitutional amendment was struck down using Basic Structure.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "const_09",
      category = LegalCategory.CONSTITUTION,
      topicTag = "u1_l2",
      questionText = "As clarified in Hari Vishnu Kamath v. Syed Ahmad Ishaque (1955), what is the functional distinction between the writs of Prohibition and Certiorari?",
      options = listOf(
        "Prohibition applies to private companies; Certiorari applies to police arrests",
        "Prohibition restrains a pending excess of jurisdiction before decision; Certiorari quashes a completed unlawful order or error apparent on the record",
        "Certiorari is issued only by District Judges",
        "Prohibition operates only after a tribunal has ceased to exist"
      ),
      correctAnswerIndex = 1,
      explanation = "Both writs supervise inferior judicial or quasi-judicial bodies. Prohibition intervenes preventively while proceedings are pending; Certiorari acts curatively to quash the record even if the tribunal has become functus officio.",
      legalSource = "Articles 32 & 226; Hari Vishnu Kamath v. Syed Ahmad Ishaque (AIR 1955 SC 233)",
      difficulty = Difficulty.MEDIUM,
      hint = "One prevents before the order is passed; the other cures after the order is issued.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "const_10",
      category = LegalCategory.CONSTITUTION,
      topicTag = "u1_l2",
      questionText = "Why is High Court writ jurisdiction under Article 226 textually broader in subject-matter scope than Supreme Court jurisdiction under Article 32?",
      options = listOf(
        "Article 226 covers BOTH Fundamental Rights and 'for any other purpose' (statutory/legal rights), whereas Article 32 is confined to Part III rights",
        "Article 32 cannot issue Habeas Corpus",
        "High Courts can overrule Supreme Court Constitution Benches",
        "Article 226 allows criminal trials without evidence"
      ),
      correctAnswerIndex = 0,
      explanation = "While Article 32 is itself a guaranteed Fundamental Right solely for Part III enforcement, Article 226 empowers High Courts to enforce both Fundamental Rights and ordinary legal or statutory rights.",
      legalSource = "Articles 32 & 226, Constitution of India",
      difficulty = Difficulty.EASY,
      hint = "Notice the phrase 'or for any other purpose' in Article 226(1).",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "const_11",
      category = LegalCategory.CONSTITUTION,
      topicTag = "u1_l2",
      questionText = "Which writ tests the legality of physical detention by commanding the detaining authority to produce the detained person before the court, and saw ADM Jabalpur (1976) overruled in Puttaswamy (2017)?",
      options = listOf(
        "Quo Warranto",
        "Habeas Corpus",
        "Prohibition",
        "Mandamus"
      ),
      correctAnswerIndex = 1,
      explanation = "Habeas Corpus ('You may have the body') safeguards personal liberty against unlawful detention. Justice Khanna's famed dissent in ADM Jabalpur (1976) was formally vindicated when the 9-judge Puttaswamy bench expressly overruled ADM Jabalpur.",
      legalSource = "Articles 21, 32 & 226; Justice K.S. Puttaswamy (2017) 10 SCC 1",
      difficulty = Difficulty.EASY,
      hint = "Means 'to have the body' — the foundational liberty writ.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "const_12",
      category = LegalCategory.CONSTITUTION,
      topicTag = "u1_l3",
      questionText = "Under the 4-limb proportionality standard articulated in Justice K.S. Puttaswamy (2017) for State restrictions on the right to privacy, which requirement must ALWAYS exist first?",
      options = listOf(
        "A valid enacted law (Legality) alongside legitimate State aim, proportionality, and procedural safeguards",
        "An informal press release from a ministry",
        "Consent of private advertising partners only",
        "A secret cabinet memo withheld from courts"
      ),
      correctAnswerIndex = 0,
      explanation = "Privacy intrusions require (1) Legality (existence of a valid law), (2) Legitimate State aim, (3) Proportionality (rational nexus & least intrusive means), and (4) Procedural guarantees against abuse.",
      legalSource = "Article 21, Constitution of India; Justice K.S. Puttaswamy (Retd.) v. Union of India (2017) 10 SCC 1",
      difficulty = Difficulty.MEDIUM,
      hint = "Executive instructions without backing of valid law fail the very first limb.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "const_13",
      category = LegalCategory.CONSTITUTION,
      topicTag = "u1_l3",
      questionText = "Which two earlier Supreme Court decisions holding that privacy was not a guaranteed Fundamental Right were expressly overruled by the 9-judge bench in Puttaswamy (2017)?",
      options = listOf(
        "Kesavananda Bharati (1973) and Minerva Mills (1980)",
        "M.P. Sharma v. Satish Chandra (1954) and Kharak Singh v. State of U.P. (1962)",
        "Maneka Gandhi (1978) and Francis Coralie Mullin (1981)",
        "Shreya Singhal (2015) and Navtej Singh Johar (2018)"
      ),
      correctAnswerIndex = 1,
      explanation = "Both M.P. Sharma (an 8-judge bench on search/seizure) and Kharak Singh (a 6-judge bench insofar as it denied privacy as a fundamental right) were overruled by the 9-judge bench in Puttaswamy (2017).",
      legalSource = "Justice K.S. Puttaswamy (Retd.) v. Union of India (2017) 10 SCC 1",
      difficulty = Difficulty.HARD,
      hint = "That is why Puttaswamy required a 9-judge bench — larger than the 8-judge bench in M.P. Sharma.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "const_14",
      category = LegalCategory.CONSTITUTION,
      topicTag = "u1_l3",
      questionText = "In Maneka Gandhi v. Union of India (1978), how did the 7-judge bench reinterpret 'procedure established by law' in Article 21 while overruling A.K. Gopalan's silo approach?",
      options = listOf(
        "Any procedure passed by Parliament is valid even if arbitrary",
        "The procedure depriving life or liberty must be 'right, just, and fair', linking Articles 14, 19, and 21",
        "Article 21 applies only to passport impounding",
        "Natural justice is excluded from administrative orders"
      ),
      correctAnswerIndex = 1,
      explanation = "Maneka Gandhi held that Articles 14, 19, and 21 are not mutually exclusive silos. Any procedure restricting personal liberty must satisfy non-arbitrariness and fairness — introducing substantive due process.",
      legalSource = "Articles 14, 19 & 21; Maneka Gandhi v. Union of India (1978) 1 SCC 248",
      difficulty = Difficulty.MEDIUM,
      hint = "Think of the 'Golden Triangle' linking Articles 14, 19, and 21.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "const_15",
      category = LegalCategory.CONSTITUTION,
      topicTag = "u1_l3",
      questionText = "Textually, who is entitled to protection under Article 21 of the Constitution of India?",
      options = listOf(
        "Only citizens of India aged 18 or older",
        "Every 'person' in India, encompassing both citizens and non-citizens",
        "Only registered taxpayers",
        "Only civil servants"
      ),
      correctAnswerIndex = 1,
      explanation = "Unlike Article 19 (which uses 'All citizens'), Article 21 states 'No person shall be deprived of his life or personal liberty...', extending protection to citizens and foreign nationals alike.",
      legalSource = "Article 21, Constitution of India; NHRC v. State of Arunachal Pradesh (1996) 1 SCC 742",
      difficulty = Difficulty.EASY,
      hint = "Contrast the wording 'All citizens' in Art. 19 with 'No person' in Art. 21.",
      verifiedDate = "2026-12-12"
    ),

    // 2. Contract Law
    LegalQuestion(
      id = "contract_01",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "u3_l1",
      questionText = "According to Section 10 of the Indian Contract Act, 1872, which of the following is NOT an essential requirement of a valid enforceable contract?",
      options = listOf(
        "Free consent of competent parties",
        "Lawful consideration and lawful object",
        "Registration in writing in all cases",
        "Agreement not expressly declared to be void"
      ),
      correctAnswerIndex = 2,
      explanation = "Section 10 requires free consent, competence, lawful consideration, and lawful object. Oral contracts are generally valid unless specifically required by law to be in writing and registered.",
      legalSource = "Section 10, Indian Contract Act, 1872",
      difficulty = Difficulty.EASY,
      hint = "Can two parties make a binding oral contract for purchasing goods?",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "contract_02",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "u3_l1",
      questionText = "What is the legal status of an agreement entered into with a minor under Indian law, as established in Mohori Bibee v. Dharmodas Ghose (1903)?",
      options = listOf(
        "Voidable at the option of the minor",
        "Voidable at the option of the adult",
        "Void ab initio (absolutely void from the beginning)",
        "Valid if for valuable consideration"
      ),
      correctAnswerIndex = 2,
      explanation = "Under Section 11 of the Contract Act and the rule in Mohori Bibee (1903), a minor's agreement is void ab initio; no ratification or estoppel operates against a minor.",
      legalSource = "Section 11, Indian Contract Act, 1872; Mohori Bibee v. Dharmodas Ghose (1903) 30 IA 114",
      difficulty = Difficulty.MEDIUM,
      hint = "Section 11 states a person must be of the age of majority to be competent to contract.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "contract_03",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "u3_l1",
      questionText = "The 'Doctrine of Frustration' of a contract due to supervening impossibility or illegality is codified under which section of the Indian Contract Act?",
      options = listOf(
        "Section 39",
        "Section 56",
        "Section 64",
        "Section 73"
      ),
      correctAnswerIndex = 1,
      explanation = "Section 56 deals with agreements to do an act impossible in itself and contracts becoming impossible or unlawful after execution without fault (Doctrine of Frustration).",
      legalSource = "Section 56, Indian Contract Act, 1872; Satyabrata Ghose v. Mugneeram Bangur & Co. (AIR 1954 SC 44)",
      difficulty = Difficulty.MEDIUM,
      hint = "Look for the section titled 'Agreement to do impossible act'.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "contract_04",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "u3_l1",
      questionText = "Under Section 73 of the Indian Contract Act, compensation for loss caused by breach of contract generally excludes which type of loss?",
      options = listOf(
        "Loss naturally arising in the usual course of things",
        "Remote and indirect loss or damage sustained by reason of breach",
        "Loss the parties knew to be likely at the time of contract",
        "Expenses necessarily incurred in mitigation"
      ),
      correctAnswerIndex = 1,
      explanation = "Following Hadley v. Baxendale, Section 73 explicitly excludes remote and indirect loss, confining recovery to direct natural consequences or foreseen special losses.",
      legalSource = "Section 73, Indian Contract Act, 1872; Hadley v. Baxendale (1854)",
      difficulty = Difficulty.HARD,
      hint = "Damages must have a proximate causal link rather than a distant chain of consequences.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "contract_05",
      category = LegalCategory.CONTRACT_LAW,
      topicTag = "u3_l1",
      questionText = "Under Section 27 of the Indian Contract Act, 1872, how do Indian courts treat a post-employment non-compete covenant restricting an employee from joining a competitor after leaving?",
      options = listOf(
        "Strictly enforceable for up to 5 years if salary was high",
        "Void as an agreement in restraint of lawful trade or profession (unlike confidentiality obligations, which remain valid)",
        "Enforceable only if signed on ₹100 stamp paper",
        "Automatically valid across all IT companies"
      ),
      correctAnswerIndex = 1,
      explanation = "Section 27 renders post-employment non-compete covenants void (only sale-of-goodwill exceptions apply), whereas non-disclosure clauses protecting confidential trade secrets remain enforceable.",
      legalSource = "Section 27, Indian Contract Act, 1872; Percept D'Markr (India) Pvt. Ltd. v. Zaheer Khan (2006) 4 SCC 227",
      difficulty = Difficulty.MEDIUM,
      hint = "In-service restrictions may operate during employment; post-termination restraints on livelihood are void.",
      verifiedDate = "2026-12-12"
    ),

    // 3. Criminal Law (BNS / BNSS / BSA 2023)
    LegalQuestion(
      id = "crim_01",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "u2_l1",
      questionText = "What is the primary distinguishing test between Culpable Homicide (Sec. 100 BNS / Sec. 299 IPC) and Murder (Sec. 101 BNS / Sec. 300 IPC) as laid down in Reg v. Govinda (1876)?",
      options = listOf(
        "The presence of a physical weapon",
        "The degree of probability of causing death (probability vs bodily injury sufficient in ordinary course)",
        "Whether the act was committed at night",
        "Whether financial motive is proved"
      ),
      correctAnswerIndex = 1,
      explanation = "Justice Melvill in Reg v. Govinda held that the difference lies in the degree of probability: culpable homicide involves bodily injury likely to cause death, whereas murder involves injury sufficient in the ordinary course of nature to cause death.",
      legalSource = "Sections 100 & 101, Bharatiya Nyaya Sanhita, 2023; Reg v. Govinda (1876) ILR 1 Bom 342",
      difficulty = Difficulty.HARD,
      hint = "Focus on the phrase 'sufficient in the ordinary course of nature to cause death'.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "crim_02",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "u2_l1",
      questionText = "Under the Bharatiya Nyaya Sanhita, 2023 (BNS), the general defence of unsoundness of mind (previously Sec. 84 IPC) is retained under which section based on the M'Naghten Rules?",
      options = listOf(
        "Section 22 BNS",
        "Section 14 BNS",
        "Section 35 BNS",
        "Section 63 BNS"
      ),
      correctAnswerIndex = 0,
      explanation = "Section 22 of the BNS, 2023 (mirroring Sec. 84 IPC) excuses an act done by a person who, at the time of doing it by reason of unsoundness of mind, is incapable of knowing the nature or illegality of the act.",
      legalSource = "Section 22, Bharatiya Nyaya Sanhita, 2023 (Act 45 of 2023); Dahyabhai v. State of Gujarat",
      difficulty = Difficulty.MEDIUM,
      hint = "It carries forward the cognitive incapacity standard first articulated in M'Naghten's Case (1843).",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "crim_03",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "u2_l1",
      questionText = "Community Service was introduced as a formal statutory punishment for specified petty offences in 2023. Which BNS section enumerates it among punishments (defined procedurally in the Explanation to Section 23 BNSS)?",
      options = listOf(
        "Section 4(f) BNS",
        "Section 18 BNS",
        "Section 103 BNS",
        "Section 302 BNS"
      ),
      correctAnswerIndex = 0,
      explanation = "Section 4(f) of the Bharatiya Nyaya Sanhita, 2023 enumerates Community Service among statutory punishments (replacing Section 53 IPC), while the Explanation to Section 23 BNSS, 2023 defines it as unpaid community work ordered by a court.",
      legalSource = "Section 4(f), Bharatiya Nyaya Sanhita, 2023; Explanation to Section 23, BNSS, 2023",
      difficulty = Difficulty.MEDIUM,
      hint = "Replaces old Section 53 IPC on kinds of punishments.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "crim_04",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "u2_l2",
      questionText = "Under the Bharatiya Sakshya Adhiniyam, 2023 (BSA), which section governs admissibility and certification of electronic and digital records (succeeding Sec. 65B Evidence Act)?",
      options = listOf(
        "Section 45 BSA",
        "Section 63 BSA",
        "Section 112 BSA",
        "Section 138 BSA"
      ),
      correctAnswerIndex = 1,
      explanation = "Section 63 BSA, 2023 sets out conditions for admissibility of electronic records and mandates a hash/metadata certificate (Parts A & B in the Schedule) accompanied by custodian and expert verification.",
      legalSource = "Section 63 & Section 57, Bharatiya Sakshya Adhiniyam, 2023; Arjun Panditrao Khotkar (2020)",
      difficulty = Difficulty.MEDIUM,
      hint = "Closely succeeds old Section 65B with explicit hash value certification in the Schedule.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "crim_05",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "u2_l1",
      questionText = "In Virsa Singh v. State of Punjab (1958), what did the 3-judge bench hold regarding the prosecution's burden under Clause Thirdly of Section 300 IPC (now Section 101(c) BNS)?",
      options = listOf(
        "Prosecution must prove the accused subjectively knew medical anatomy and intended death",
        "Prosecution must prove a bodily injury, its nature, intention to inflict that specific injury, and objectively that it suffices in the ordinary course of nature to cause death",
        "Any weapon automatically converts hurt into murder",
        "Sudden quarrel excludes Section 101(c) BNS proof"
      ),
      correctAnswerIndex = 1,
      explanation = "Justice Vivian Bose held that intention to inflict the particular bodily injury is subjective, whereas whether that injury suffices in the ordinary course of nature to cause death is purely an objective inquiry.",
      legalSource = "Section 101(c) BNS, 2023 (ex-300 Thirdly IPC); Virsa Singh v. State of Punjab (AIR 1958 SC 465)",
      difficulty = Difficulty.HARD,
      hint = "Part 1 (injury intent) is subjective; Part 2 (sufficiency to cause death) is objective.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "crim_06",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "u2_l1",
      questionText = "Under Sections 14 and 17 of the Bharatiya Nyaya Sanhita, 2023 (carrying forward Sections 76 and 79 IPC), which mistake operates as a valid general defence when acting in good faith?",
      options = listOf(
        "Mistake of law made by a first-time offender",
        "Mistake of fact (not mistake of law) where the person believes in good faith they are bound or justified by law",
        "Ignorance of a newly enacted statute published in the Gazette",
        "Both mistake of fact and mistake of law equally"
      ),
      correctAnswerIndex = 1,
      explanation = "Sections 14 and 17 BNS embody 'Ignorantia facti excusat, ignorantia juris non excusat': good-faith mistake of fact excuses when bound or justified by law, whereas mistake of law is expressly excluded.",
      legalSource = "Sections 14 & 17, Bharatiya Nyaya Sanhita, 2023",
      difficulty = Difficulty.MEDIUM,
      hint = "Sections 76 and 79 IPC moved to Sections 14 and 17 BNS.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "crim_07",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "u2_l2",
      questionText = "Under Section 57 (Explanations 4–7) of the Bharatiya Sakshya Adhiniyam, 2023, how are stored electronic files, multi-location copies, and simultaneous video recordings classified?",
      options = listOf(
        "Always inadmissible hearsay",
        "Each file, stored copy, or simultaneously stored video recording counts as Primary Evidence",
        "Valid only if printed and stamped by a Notary",
        "Exempt from production in court"
      ),
      correctAnswerIndex = 1,
      explanation = "Explanations 4 to 7 to Section 57 BSA broaden 'Primary Evidence' so electronic records created or stored across multiple files, servers, or simultaneous video streams are treated as primary evidence.",
      legalSource = "Section 57 Explanations 4–7, Bharatiya Sakshya Adhiniyam, 2023",
      difficulty = Difficulty.MEDIUM,
      hint = "BSA expanded primary evidence rules specifically for modern digital workflows.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "crim_08",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "u2_l2",
      questionText = "Consistent with Arjun Panditrao Khotkar (2020) and Section 57 BSA, when is a Section 63 BSA certificate NOT required to prove an electronic record?",
      options = listOf(
        "When a WhatsApp screenshot is printed on plain paper",
        "When the original electronic record/device itself (e.g., original DVR or phone) is produced before the court as primary evidence",
        "Whenever the accused objects",
        "Never — every electronic file always requires a certificate"
      ),
      correctAnswerIndex = 1,
      explanation = "Arjun Panditrao Khotkar (2020) settled that certification is mandatory only for secondary electronic output (copies/printouts), not when the original device containing the primary record is stepped into court.",
      legalSource = "Sections 57 & 63, BSA, 2023; Arjun Panditrao Khotkar v. Kailash Kushanrao Gorantyal (2020) 7 SCC 1",
      difficulty = Difficulty.MEDIUM,
      hint = "Secondary copies need the certificate; the original source device is primary evidence.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "crim_09",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "u2_l2",
      questionText = "What notable structural addition did Section 63(4) and the Schedule of the BSA, 2023 introduce compared to old Section 65B(4) of the Indian Evidence Act?",
      options = listOf(
        "Removed all signature requirements",
        "A two-part Schedule certificate: Part A signed by the device custodian/operator and Part B verified by an expert including a hash value",
        "Replaced digital records with oral affidavits only",
        "Transferred certification power exclusively to the High Court Registrar"
      ),
      correctAnswerIndex = 1,
      explanation = "Section 63(4) BSA requires certification in the prescribed Schedule format comprising Part A (person in charge/lawful control) and Part B (expert certifying cryptographic hash value like SHA-256/MD5).",
      legalSource = "Section 63(4) & Schedule (Parts A & B), Bharatiya Sakshya Adhiniyam, 2023",
      difficulty = Difficulty.HARD,
      hint = "Look for Parts A and B plus cryptographic hash integrity.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "crim_10",
      category = LegalCategory.CRIMINAL_LAW,
      topicTag = "u2_l2",
      questionText = "Under Section 193 of the Bharatiya Nagarik Suraksha Sanhita, 2023 (BNSS), what must an investigating officer attach when forwarding electronic communication devices seized during investigation with the police report?",
      options = listOf(
        "Nothing — seized devices remain unlogged until appeal",
        "The sequence of custody (chain of custody) for any electronic communication device",
        "Only a verbal confirmation by the complainant",
        "A civil court decree"
      ),
      correctAnswerIndex = 1,
      explanation = "Section 193(3)(i) BNSS requires the police report (charge sheet) to document the chain of custody of electronic devices, reinforcing Section 63 BSA integrity against tampering.",
      legalSource = "Section 193(3), Bharatiya Nagarik Suraksha Sanhita, 2023",
      difficulty = Difficulty.MEDIUM,
      hint = "Prevents allegations of post-seizure tampering with phones or drives.",
      verifiedDate = "2026-12-12"
    ),

    // 4. Civil Law
    LegalQuestion(
      id = "civil_01",
      category = LegalCategory.CIVIL_LAW,
      questionText = "Section 11 of the Code of Civil Procedure, 1908 incorporates the rule of 'Res Judicata'. What is its core public policy rationale?",
      options = listOf(
        "No person should be vexed twice for the same cause of action (Nemo debet bis vexari pro una et eadem causa)",
        "Only the High Court can entertain civil appeals",
        "Courts must never grant ex-parte injunctions",
        "Witnesses must always be cross-examined twice"
      ),
      correctAnswerIndex = 0,
      explanation = "Res judicata prevents multiplicity of litigation based on finality of litigation and protection against repeated harassment on an already decided issue.",
      legalSource = "Section 11, Code of Civil Procedure, 1908; Daryao v. State of U.P. (1961)",
      difficulty = Difficulty.EASY,
      hint = "Finality of litigation and protecting parties from repeated suits.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "civil_02",
      category = LegalCategory.CIVIL_LAW,
      questionText = "Which three cardinal requirements must a plaintiff satisfy before a Civil Court can grant a temporary injunction under Order XXXIX of CPC?",
      options = listOf(
        "Police complaint, registration of deed, and court fee payment",
        "Prima facie case, balance of convenience, and irreparable injury",
        "Summons service, caveat presence, and commissioner report",
        "Two independent witnesses, admission of liability, and solvency"
      ),
      correctAnswerIndex = 1,
      explanation = "In Dalpat Kumar v. Prahlad Singh, the Supreme Court reaffirmed: (1) Prima facie case, (2) Balance of convenience, and (3) Irreparable injury.",
      legalSource = "Order XXXIX Rules 1 & 2, CPC; Dalpat Kumar v. Prahlad Singh (AIR 1993 SC 276)",
      difficulty = Difficulty.MEDIUM,
      hint = "The classic three-pillar interim injunction test.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "civil_03",
      category = LegalCategory.CIVIL_LAW,
      questionText = "Under Order VII Rule 11 of the Code of Civil Procedure, on which of the following grounds MUST a civil court reject a plaint?",
      options = listOf(
        "The plaintiff lives outside the state",
        "Where the plaint does not disclose a cause of action or the suit is barred by law",
        "The defendant disputes all facts on merits",
        "The counsel asks for one adjournment"
      ),
      correctAnswerIndex = 1,
      explanation = "Order VII Rule 11 mandates threshold rejection of a plaint where it fails to disclose a cause of action, is undervalued, insufficiently stamped, or barred by limitation/statute.",
      legalSource = "Order VII Rule 11, Code of Civil Procedure, 1908; Dahiben v. Arvindbhai Kalyanji Bhanusali (2020)",
      difficulty = Difficulty.MEDIUM,
      hint = "Look only at the averments in the plaint without entering defence evidence.",
      verifiedDate = "2026-10-15"
    ),

    // 5. Legal Research
    LegalQuestion(
      id = "research_01",
      category = LegalCategory.LEGAL_RESEARCH,
      questionText = "In legal jurisprudence and case analysis, what does the term 'Ratio Decidendi' refer to?",
      options = listOf(
        "Casual observations or remarks made by a judge by the way",
        "The underlying legal principle or reason essential to the decision of the case",
        "The dissenting opinion written by a minority judge",
        "The summary of procedural facts listed in the introduction"
      ),
      correctAnswerIndex = 1,
      explanation = "Ratio Decidendi is the binding rule of law on which the court's judgment rests under Article 141, whereas Obiter Dictum is incidental judicial observation.",
      legalSource = "Article 141, Constitution of India; Union of India v. Dhanwanti Devi (1996) 6 SCC 44",
      difficulty = Difficulty.EASY,
      hint = "Contrasted with Obiter Dicta, this carries binding precedent value.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "research_02",
      category = LegalCategory.LEGAL_RESEARCH,
      questionText = "When analyzing conflicting Supreme Court benches of equal strength, what does the doctrine of 'Per Incuriam' signify?",
      options = listOf(
        "A judgment delivered unanimously by a Constitution Bench",
        "A decision rendered in ignorance or oversight of an explicit statutory provision or binding precedent",
        "A decree passed by mutual consent in Lok Adalat",
        "An interim stay granted in urgent mentioning"
      ),
      correctAnswerIndex = 1,
      explanation = "A precedent decided 'per incuriam' (through lack of care) overlooks a governing statute or earlier larger-bench authority and loses binding precedential force.",
      legalSource = "Article 141, Constitution of India; National Insurance Co. v. Pranay Sethi (2017) 16 SCC 680",
      difficulty = Difficulty.HARD,
      hint = "Literally translates to 'through lack of care'.",
      verifiedDate = "2026-10-15"
    ),

    // 6. Legal Drafting
    LegalQuestion(
      id = "draft_01",
      category = LegalCategory.LEGAL_DRAFTING,
      questionText = "What is the primary function of filing a 'Caveat' under Section 148A of the Code of Civil Procedure?",
      options = listOf(
        "To terminate the suit immediately without trial",
        "To ensure the court does not grant an ex-parte interim order without giving notice to the caveator",
        "To appeal directly to the Supreme Court bypassing High Court",
        "To arrest the opposing party for non-appearance"
      ),
      correctAnswerIndex = 1,
      explanation = "A caveat under Section 148A remains in force for 90 days and entitles the caveator to advance notice before any interim application is heard.",
      legalSource = "Section 148A, Code of Civil Procedure, 1908",
      difficulty = Difficulty.EASY,
      hint = "Protects a party from surprise interim or injunction orders.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "draft_02",
      category = LegalCategory.LEGAL_DRAFTING,
      questionText = "Under Order VI Rule 2 of CPC, what is the golden rule of civil pleadings when drafting a plaint or written statement?",
      options = listOf(
        "Plead every item of evidence, citations, and statutory arguments in detail",
        "State concisely material facts (facta probanda) on which the party relies, NOT the evidence by which they are to be proved",
        "Include personal allegations against opposing counsel",
        "Omit dates and jurisdictional valuation"
      ),
      correctAnswerIndex = 1,
      explanation = "Order VI Rule 2 mandates pleading only material facts in concise numbered paragraphs, leaving evidence and legal arguments for trial and submissions.",
      legalSource = "Order VI Rule 2, Code of Civil Procedure, 1908",
      difficulty = Difficulty.MEDIUM,
      hint = "Distinguish between 'facta probanda' (facts to be proved) and 'facta probantia' (evidence).",
      verifiedDate = "2026-10-15"
    ),

    // 7. Cyber & Data Law
    LegalQuestion(
      id = "cyber_01",
      category = LegalCategory.CYBER_LAW,
      topicTag = "u3_l2",
      questionText = "Under India's Digital Personal Data Protection Act, 2023 (DPDP Act), who is defined as the 'Data Principal'?",
      options = listOf(
        "The Data Protection Board of India",
        "The company or entity that processes the data",
        "The individual to whom the personal data relates",
        "The internet service provider delivering network bandwidth"
      ),
      correctAnswerIndex = 2,
      explanation = "Section 2(j) of the DPDP Act 2023 defines 'Data Principal' as the individual to whom the personal data relates (including parents/guardians for children).",
      legalSource = "Section 2(j), Digital Personal Data Protection Act, 2023",
      difficulty = Difficulty.EASY,
      hint = "The individual citizen whose personal data is collected.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "cyber_02",
      category = LegalCategory.CYBER_LAW,
      topicTag = "u3_l2",
      questionText = "In Shreya Singhal v. Union of India (2015), the Supreme Court struck down Section 66A of the IT Act, 2000 primarily because it violated which fundamental right?",
      options = listOf(
        "Right to Freedom of Speech and Expression (Article 19(1)(a)) due to vagueness and overbreadth",
        "Right against Exploitation (Article 23)",
        "Right to Constitutional Remedies (Article 32)",
        "Right to Freedom of Religion (Article 25)"
      ),
      correctAnswerIndex = 0,
      explanation = "Section 66A was struck down as unconstitutionally vague and overbroad, failing the narrow tailoring test under Article 19(2).",
      legalSource = "Article 19(1)(a) & 19(2); Shreya Singhal v. Union of India (2015) 5 SCC 1",
      difficulty = Difficulty.MEDIUM,
      hint = "It penalized 'grossly offensive' online messages without clear standards.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "cyber_03",
      category = LegalCategory.CYBER_LAW,
      topicTag = "u3_l2",
      questionText = "Under Section 6 of the DPDP Act, 2023, what quality standards must valid consent of a Data Principal satisfy?",
      options = listOf(
        "Implied by pre-ticked checkboxes hidden in footer links",
        "Free, specific, informed, unconditional, and unambiguous with a clear affirmative action",
        "Permanent and irrevocable once signed up",
        "Verbal only without notice"
      ),
      correctAnswerIndex = 1,
      explanation = "Section 6 requires consent to be free, specific, informed, unconditional, and unambiguous through a clear affirmative action, limited strictly to specified purposes.",
      legalSource = "Section 6, Digital Personal Data Protection Act, 2023",
      difficulty = Difficulty.MEDIUM,
      hint = "Consent notices must allow withdrawing consent as easily as giving it.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "cyber_04",
      category = LegalCategory.CYBER_LAW,
      topicTag = "u3_l2",
      questionText = "Which active sections of the Information Technology Act, 2000 penalize dishonest use of another person's electronic signature/password (identity theft) and cheating by personation using a computer resource?",
      options = listOf(
        "Sections 66C and 66D",
        "Section 66A only",
        "Section 43A only",
        "Section 80 CPC"
      ),
      correctAnswerIndex = 0,
      explanation = "Section 66C (identity theft) and Section 66D (cheating by personation using computer resources or communication devices) remain valid penal provisions carrying up to 3 years imprisonment and ₹1 lakh fine.",
      legalSource = "Sections 66C & 66D, Information Technology Act, 2000",
      difficulty = Difficulty.MEDIUM,
      hint = "66A was struck down in 2015, but 66C and 66D remain actively enforced.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "cyber_05",
      category = LegalCategory.CYBER_LAW,
      topicTag = "u3_l2",
      questionText = "Under the Digital Personal Data Protection Rules, 2025 (G.S.R. 846(E), notified November 2025), when do full Data Fiduciary obligations and Data Principal rights take legal effect?",
      options = listOf(
        "Immediately on August 11, 2023 across all provisions",
        "On a phased schedule concluding May 13, 2027 (after Board setup in Nov 2025 and Consent Managers in Nov 2026)",
        "Only after 2035",
        "They apply exclusively to offline paper files"
      ),
      correctAnswerIndex = 1,
      explanation = "The DPDP Rules, 2025 phase enforcement over 18 months: DPBI setup began in Nov 2025, Consent Manager rules follow in Nov 2026, and full Data Fiduciary/Principal duties commence on May 13, 2027.",
      legalSource = "DPDP Rules, 2025 (G.S.R. 846(E)); MeitY Phased Commencement Notification",
      difficulty = Difficulty.HARD,
      hint = "Until full DPDP enforcement begins on May 13, 2027, Section 43A IT Act / 2011 SPDI Rules govern.",
      verifiedDate = "2026-12-12"
    ),

    // 8. Current Legal Developments
    LegalQuestion(
      id = "dev_01",
      category = LegalCategory.DEVELOPMENTS,
      questionText = "Article 39A was inserted into Part IV of the Constitution by the 42nd Constitutional Amendment Act, 1976 to mandate which directive principle?",
      options = listOf(
        "Uniform Civil Code for all citizens",
        "Equal justice and free legal aid to the poor and indigent",
        "Separation of judiciary from the executive",
        "Organization of village panchayats"
      ),
      correctAnswerIndex = 1,
      explanation = "Article 39A directs the State to provide free legal aid so justice is never denied due to economic disability, culminating in NALSA & Lok Adalats.",
      legalSource = "Article 39A, Constitution of India; Legal Services Authorities Act, 1987",
      difficulty = Difficulty.EASY,
      hint = "Led to NALSA and statutory Lok Adalats.",
      verifiedDate = "2026-10-15"
    ),
    LegalQuestion(
      id = "dev_02",
      category = LegalCategory.DEVELOPMENTS,
      questionText = "The Mediation Act, 2023 provides a statutory framework for pre-litigation mediation and enforceability of Mediated Settlement Agreements (MSAs). Within what maximum period (including extension) must mediation generally conclude?",
      options = listOf(
        "120 days, extendable by another 60 days (180 days max)",
        "30 days strictly without extension",
        "3 years from filing",
        "Unlimited timeframe"
      ),
      correctAnswerIndex = 0,
      explanation = "Section 18 of the Mediation Act, 2023 prescribes completion within 120 days from first appearance before the mediator, extendable by 60 days with mutual consent.",
      legalSource = "Section 18 & Section 27, The Mediation Act, 2023",
      difficulty = Difficulty.HARD,
      hint = "Four months initial timeline plus a two-month consensual extension.",
      verifiedDate = "2026-10-15"
    ),

    // 9. General Legal Knowledge
    LegalQuestion(
      id = "gen_01",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      questionText = "What is the legal meaning of the Latin maxim 'Ignorantia juris non excusat'?",
      options = listOf(
        "Ignorance of the law excuses no one",
        "No one should be judged unheard",
        "An act of God harms no one",
        "The law assists the vigilant, not those who sleep"
      ),
      correctAnswerIndex = 0,
      explanation = "'Ignorantia juris non excusat' asserts that a person cannot escape statutory liability by claiming unawareness of public law.",
      legalSource = "General legal maxim; Sections 14 & 17, Bharatiya Nyaya Sanhita, 2023",
      difficulty = Difficulty.EASY,
      hint = "Contrasted with 'ignorantia facti excusat'.",
      verifiedDate = "2026-12-12"
    ),
    LegalQuestion(
      id = "gen_02",
      category = LegalCategory.GENERAL_KNOWLEDGE,
      questionText = "The principle of natural justice requiring that 'no person should be condemned unheard' is expressed by which Latin maxim?",
      options = listOf(
        "Audi alteram partem",
        "Res ipsa loquitur",
        "Ubi jus ibi remedium",
        "Volenti non fit injuria"
      ),
      correctAnswerIndex = 0,
      explanation = "Audi alteram partem ('listen to the other side') and Nemo judex in causa sua ('no one can judge their own cause') form the twin pillars of natural justice.",
      legalSource = "Administrative & Constitutional Jurisprudence; Maneka Gandhi v. Union of India (1978)",
      difficulty = Difficulty.EASY,
      hint = "Means 'hear the other side'.",
      verifiedDate = "2026-10-15"
    )
  )

  val questions: List<LegalQuestion> = baseAndChambersQuestions +
    KnowYourLawSeed.questions +
    kylContractsQuestions +
    kylPropertyQuestions +
    kylProcedureQuestions +
    chambersUnit1ExpansionQuestions +
    chambersUnit2ExpansionQuestions +
    chambersUnit3ExpansionQuestions +
    chambersReadingLawQuestions

  val defaultHabits: List<DailyHabit> = listOf(
    DailyHabit(
      id = "habit_morning_stretch",
      title = "Morning Physical Alignment",
      description = "5–10 minutes of gentle spinal stretches & posture resets for court preparation",
      timeSlot = HabitTimeSlot.MORNING,
      isCompleted = false,
      streakDays = 0
    ),
    DailyHabit(
      id = "habit_morning_breathe",
      title = "Pranayama / Breathing Practice",
      description = "Mindful breathwork to build mental composure before intensive research & case hearings",
      timeSlot = HabitTimeSlot.MORNING,
      isCompleted = false,
      streakDays = 0
    ),
    DailyHabit(
      id = "habit_afternoon_hydration",
      title = "Afternoon Hydration & Movement",
      description = "Drink 500ml water and take a 5-minute screen respite between drafting briefs",
      timeSlot = HabitTimeSlot.AFTERNOON,
      isCompleted = false,
      streakDays = 0
    ),
    DailyHabit(
      id = "habit_evening_study",
      title = "Focused Legal Case Study",
      description = "Read 1 landmark headnote or recent High Court/Supreme Court decision",
      timeSlot = HabitTimeSlot.EVENING,
      isCompleted = false,
      streakDays = 0
    ),
    DailyHabit(
      id = "habit_night_reflection",
      title = "Night Reflection & Cause List Planning",
      description = "Review today's learning, clear desk, and outline tomorrow's 3 priority court matters",
      timeSlot = HabitTimeSlot.NIGHT,
      isCompleted = false,
      streakDays = 0
    )
  )

  val defaultChallenges: List<ProductivityChallenge> = listOf(
    ProductivityChallenge(
      id = "chal_quick_quiz",
      title = "Constitutional Benchmark Challenge",
      description = "Solve fundamental rights & writ jurisdiction questions with verified citations.",
      durationMinutes = 5,
      difficulty = Difficulty.EASY,
      points = 20,
      isCompleted = false,
      category = "Legal Quiz"
    ),
    ProductivityChallenge(
      id = "chal_mistake_review",
      title = "Spaced Repetition Mistake Review",
      description = "Review due mistake cards to strengthen long-term retention.",
      durationMinutes = 4,
      difficulty = Difficulty.MEDIUM,
      points = 15,
      isCompleted = false,
      category = "Mistake Learning"
    ),
    ProductivityChallenge(
      id = "chal_contract_deep_dive",
      title = "Contract Enforceability Scenario",
      description = "Analyze offer, acceptance, and consideration pitfalls in commercial drafting.",
      durationMinutes = 8,
      difficulty = Difficulty.HARD,
      points = 25,
      isCompleted = false,
      category = "Practical Scenario"
    ),
    ProductivityChallenge(
      id = "chal_focused_session",
      title = "25-Min Deep Focus Legal Drafting",
      description = "Undistracted drafting session using the integrated focus timer.",
      durationMinutes = 25,
      difficulty = Difficulty.MEDIUM,
      points = 30,
      isCompleted = false,
      category = "Productivity"
    )
  )

  val defaultAchievements: List<Achievement> = listOf(
    Achievement("ach_first_verdict", "First Verdict", "Successfully answer your first verified legal question", 15, false, "⚖️"),
    Achievement("ach_const_scholar", "Constitutional Scholar", "Answer 3 constitutional law questions accurately", 30, false, "🏛️"),
    Achievement("ach_consistency", "Consistency Counsel", "Maintain a 5-day active legal study streak", 50, false, "🔥"),
    Achievement("ach_mistake_master", "Mistake Master", "Master a previously missed question via spaced repetition", 25, false, "💡"),
    Achievement("ach_wellness", "Mindful Advocate", "Complete all daily study & wellness routines in a single day", 40, false, "🌿"),
    Achievement("ach_bar_ace", "Bar Ace", "Reach 500 total XP and unlock Partner rank", 100, false, "🏆")
  )

  val defaultExamPacks: List<com.example.data.model.ExamPack> = listOf(
    com.example.data.model.ExamPack(
      id = "pack_bns_2024",
      title = "New Criminal Laws 2023/2024 Pack",
      description = "Verified BNS, BNSS, and BSA statutory questions covering Section 4 punishments, Section 22 insanity, and Section 63 digital records.",
      iconEmoji = "⚖️",
      questionCount = 4,
      isUnlocked = true
    ),
    com.example.data.model.ExamPack(
      id = "pack_pcs_j_mock",
      title = "State Judiciary (PCS-J) Mock Series",
      description = "Mixed-subject preliminary mock drills across Constitutional, Contract, Civil, and Criminal codes.",
      iconEmoji = "🏛️",
      questionCount = 12,
      isUnlocked = true
    ),
    com.example.data.model.ExamPack(
      id = "pack_court_drafting",
      title = "Courtroom Drafting & Research Kit",
      description = "Caveats, Order VI material fact pleadings, Ratio Decidendi, and Per Incuriam case analysis.",
      iconEmoji = "📜",
      questionCount = 4,
      isUnlocked = true
    )
  )

  val defaultLearningUnits: List<com.example.data.model.LegalLearningUnit> = listOf(
    com.example.data.model.LegalLearningUnit(
      unitNumber = 1,
      title = "Unit 1: Constitutional Foundations",
      titleHi = "इकाई 1: संवैधानिक आधार",
      description = "Master Fundamental Rights, Article 32 Writs & Landmark Benches",
      descriptionHi = "मौलिक अधिकार, अनुच्छेद 32 की रिट और प्रमुख पीठों के निर्णय",
      bannerEmoji = "🏛️",
      themeColor = 0xFF0B1F3A,
      track = PathTrack.CHAMBERS,
      lessons = listOf(
        com.example.data.model.LessonNode(
          id = "u1_l1",
          title = "Basic Structure",
          titleHi = "मूल संरचना सिद्धांत",
          subtitle = "Kesavananda & Judicial Review",
          subtitleHi = "केशवानंद भारती और न्यायिक समीक्षा",
          iconEmoji = "📜",
          category = com.example.data.model.LegalCategory.CONSTITUTION,
          topicTag = "u1_l1",
          lessonType = LessonType.CASE,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = true,
          isLocked = false
        ),
        com.example.data.model.LessonNode(
          id = "u1_l2",
          title = "Prerogative Writs",
          titleHi = "संवैधानिक रिट",
          subtitle = "Mandamus & Quo Warranto",
          subtitleHi = "परमादेश (Mandamus) और अधिकार-पृच्छा (Quo Warranto)",
          iconEmoji = "⚡",
          category = com.example.data.model.LegalCategory.CONSTITUTION,
          topicTag = "u1_l2",
          lessonType = LessonType.RIGHTS,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        com.example.data.model.LessonNode(
          id = "u1_l3",
          title = "Right to Privacy",
          titleHi = "निजता का अधिकार",
          subtitle = "Puttaswamy 9-Judge Bench",
          subtitleHi = "पुट्टास्वामी 9-न्यायाधीश पीठ का निर्णय",
          iconEmoji = "🛡️",
          category = com.example.data.model.LegalCategory.CONSTITUTION,
          topicTag = "u1_l3",
          lessonType = LessonType.CASE,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        com.example.data.model.LessonNode(
          id = "u1_l4",
          title = "Arts 14, 19 & 21 and Maneka Gandhi",
          titleHi = "अनुच्छेद 14, 19, 21 और मेनका गांधी",
          subtitle = "Golden Triangle & substantive fairness",
          subtitleHi = "स्वर्णिम त्रिकोण और न्यायसंगत प्रक्रिया",
          iconEmoji = "📐",
          category = com.example.data.model.LegalCategory.CONSTITUTION,
          topicTag = "u1_l4",
          lessonType = LessonType.CASE,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        com.example.data.model.LessonNode(
          id = "u1_l5",
          title = "Separation of Powers & Judicial Review",
          titleHi = "शक्तियों का पृथक्करण और न्यायिक समीक्षा",
          subtitle = "Constitutional boundaries & checks",
          subtitleHi = "संवैधानिक सीमाएं और संतुलन",
          iconEmoji = "⚖️",
          category = com.example.data.model.LegalCategory.CONSTITUTION,
          topicTag = "u1_l5",
          lessonType = LessonType.CONCEPT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        )
      )
    ),
    com.example.data.model.LegalLearningUnit(
      unitNumber = 2,
      title = "Unit 2: BNS, BNSS & BSA Criminal Codes",
      titleHi = "इकाई 2: भारतीय न्याय संहिता (BNS), BNSS और BSA",
      description = "BNS Punishments, Insanity Defence & Electronic Evidence",
      descriptionHi = "भारतीय न्याय संहिता (BNS) की सज़ाएं, मानसिक अस्वस्थता बचाव और इलेक्ट्रॉनिक साक्ष्य",
      bannerEmoji = "⚖️",
      themeColor = 0xFF1A3A66,
      track = PathTrack.CHAMBERS,
      lessons = listOf(
        com.example.data.model.LessonNode(
          id = "u2_l1",
          title = "Homicide & Mens Rea",
          titleHi = "मानव वध और आपराधिक आशय",
          subtitle = "BNS Sections 22, 100 & 101",
          subtitleHi = "भारतीय न्याय संहिता (BNS) धारा 22, 100 और 101",
          iconEmoji = "🔍",
          category = com.example.data.model.LegalCategory.CRIMINAL_LAW,
          topicTag = "u2_l1",
          lessonType = LessonType.STATUTE,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = false
        ),
        com.example.data.model.LessonNode(
          id = "u2_l2",
          title = "Digital Evidence (BSA)",
          titleHi = "डिजिटल साक्ष्य (BSA)",
          subtitle = "Section 63 BSA Electronic Records",
          subtitleHi = "भारतीय साक्ष्य अधिनियम (BSA) धारा 63 इलेक्ट्रॉनिक रिकॉर्ड",
          iconEmoji = "🔓",
          category = com.example.data.model.LegalCategory.CRIMINAL_LAW,
          topicTag = "u2_l2",
          lessonType = LessonType.STATUTE,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        com.example.data.model.LessonNode(
          id = "u2_l3",
          title = "Old to New: IPC/CrPC/Evidence Act to BNS/BNSS/BSA",
          titleHi = "पुराने से नए कानून: IPC/CrPC/IEA से BNS/BNSS/BSA",
          subtitle = "Statutory crosswalk across the 2023 codes",
          subtitleHi = "2023 संहिताओं के बीच धारा तुलना",
          iconEmoji = "🔄",
          category = com.example.data.model.LegalCategory.CRIMINAL_LAW,
          topicTag = "u2_l3",
          lessonType = LessonType.STATUTE,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        com.example.data.model.LessonNode(
          id = "u2_l4",
          title = "Punishments & Community Service",
          titleHi = "दंड और सामुदायिक सेवा",
          subtitle = "Section 4 BNS & Section 23 BNSS",
          subtitleHi = "भारतीय न्याय संहिता (BNS) धारा 4 और BNSS धारा 23",
          iconEmoji = "🏛️",
          category = com.example.data.model.LegalCategory.CRIMINAL_LAW,
          topicTag = "u2_l4",
          lessonType = LessonType.STATUTE,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        com.example.data.model.LessonNode(
          id = "u2_l5",
          title = "FIR to Trial under the BNSS",
          titleHi = "BNSS के तहत प्राथमिकी (FIR) से ट्रायल तक",
          subtitle = "Zero FIR, e-FIR, charge sheet & trial",
          subtitleHi = "Zero FIR, e-FIR, चार्जशीट और सुनवाई",
          iconEmoji = "📋",
          category = com.example.data.model.LegalCategory.CRIMINAL_LAW,
          topicTag = "u2_l5",
          lessonType = LessonType.STATUTE,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        com.example.data.model.LessonNode(
          id = "u2_l6",
          title = "Bail Basics",
          titleHi = "ज़मानत के मूल नियम",
          subtitle = "Regular, anticipatory & default bail",
          subtitleHi = "नियमित, अग्रिम और डिफ़ॉल्ट ज़मानत",
          iconEmoji = "🗝️",
          category = com.example.data.model.LegalCategory.CRIMINAL_LAW,
          topicTag = "u2_l6",
          lessonType = LessonType.CONCEPT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        )
      )
    ),
    com.example.data.model.LegalLearningUnit(
      unitNumber = 3,
      title = "Unit 3: Civil Practice, Contracts & Cyber Law",
      titleHi = "इकाई 3: दीवानी प्रक्रिया, अनुबंध और साइबर कानून",
      description = "Order VII/XXXIX CPC, Sec 56/73 Contract & DPDP 2023",
      descriptionHi = "आदेश VII/XXXIX CPC, धारा 56/73 अनुबंध अधिनियम और DPDP 2023",
      bannerEmoji = "📜",
      themeColor = 0xFF735612,
      track = PathTrack.CHAMBERS,
      lessons = listOf(
        com.example.data.model.LessonNode(
          id = "u3_l1",
          title = "Contracts & Remedies",
          titleHi = "अनुबंध और कानूनी उपाय",
          subtitle = "Frustration, Damages & Minors",
          subtitleHi = "विफलता, हर्जाना और अवयस्क समझौते",
          iconEmoji = "🤝",
          category = com.example.data.model.LegalCategory.CONTRACT_LAW,
          topicTag = "u3_l1",
          lessonType = LessonType.CONCEPT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = false
        ),
        com.example.data.model.LessonNode(
          id = "u3_l2",
          title = "DPDP & Cyber Jurisprudence",
          titleHi = "DPDP और साइबर कानून",
          subtitle = "Data Principal & Consent Standards",
          subtitleHi = "डेटा प्रिंसिपल और सहमति मानक",
          iconEmoji = "💻",
          category = com.example.data.model.LegalCategory.CYBER_LAW,
          topicTag = "u3_l2",
          lessonType = LessonType.STATUTE,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        com.example.data.model.LessonNode(
          id = "u3_l3",
          title = "Valid Contract & Capacity",
          titleHi = "वैध अनुबंध और सक्षमता",
          subtitle = "Section 10, minor agreements & consent",
          subtitleHi = "धारा 10, अवयस्क समझौते और सहमति",
          iconEmoji = "📄",
          category = com.example.data.model.LegalCategory.CONTRACT_LAW,
          topicTag = "u3_l3",
          lessonType = LessonType.CONCEPT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        com.example.data.model.LessonNode(
          id = "u3_l4",
          title = "Frustration & Damages",
          titleHi = "अनुबंध विफलता और हर्जाना",
          subtitle = "Sections 56, 73 & 74 ICA",
          subtitleHi = "भारतीय अनुबंध अधिनियम धारा 56, 73 और 74",
          iconEmoji = "📉",
          category = com.example.data.model.LegalCategory.CONTRACT_LAW,
          topicTag = "u3_l4",
          lessonType = LessonType.CONCEPT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        com.example.data.model.LessonNode(
          id = "u3_l5",
          title = "Res Judicata & Order VII Rule 11",
          titleHi = "पूर्व-न्याय (Res Judicata) और आदेश VII नियम 11",
          subtitle = "Section 11 CPC & rejection of plaint",
          subtitleHi = "धारा 11 CPC और वाद-पत्र अस्वीकृति",
          iconEmoji = "🏛️",
          category = com.example.data.model.LegalCategory.CIVIL_LAW,
          topicTag = "u3_l5",
          lessonType = LessonType.STATUTE,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        com.example.data.model.LessonNode(
          id = "u3_l6",
          title = "Injunctions",
          titleHi = "निषेधाज्ञा (Injunctions)",
          subtitle = "Order XXXIX CPC & temporary relief",
          subtitleHi = "आदेश XXXIX CPC और अस्थायी राहत",
          iconEmoji = "🛑",
          category = com.example.data.model.LegalCategory.CIVIL_LAW,
          topicTag = "u3_l6",
          lessonType = LessonType.STATUTE,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        com.example.data.model.LessonNode(
          id = "u3_l7",
          title = "Pleadings & Caveat",
          titleHi = "अभिवचन और कैविएट (Caveat)",
          subtitle = "Order VI Rule 2 & Section 148A CPC",
          subtitleHi = "आदेश VI नियम 2 और धारा 148A CPC",
          iconEmoji = "✍️",
          category = com.example.data.model.LegalCategory.LEGAL_DRAFTING,
          topicTag = "u3_l7",
          lessonType = LessonType.STATUTE,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        com.example.data.model.LessonNode(
          id = "u3_l8",
          title = "IT Act & Shreya Singhal",
          titleHi = "IT अधिनियम और श्रेया सिंघल वाद",
          subtitle = "Sections 66A, 66C, 66D & 79",
          subtitleHi = "धारा 66A, 66C, 66D और 79",
          iconEmoji = "🌐",
          category = com.example.data.model.LegalCategory.CYBER_LAW,
          topicTag = "u3_l8",
          lessonType = LessonType.CASE,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        com.example.data.model.LessonNode(
          id = "u3_l9",
          title = "DPDP Act Basics",
          titleHi = "DPDP अधिनियम की मुख्य बातें",
          subtitle = "Data Principal, Fiduciary & Consent",
          subtitleHi = "डेटा प्रिंसिपल, डेटा फिड्यूशियरी और सहमति",
          iconEmoji = "🔐",
          category = com.example.data.model.LegalCategory.CYBER_LAW,
          topicTag = "u3_l9",
          lessonType = LessonType.STATUTE,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        )
      )
    ),
    com.example.data.model.LegalLearningUnit(
      unitNumber = 4,
      title = "Unit 4: Reading the Law",
      titleHi = "इकाई 4: कानून और निर्णय पढ़ना",
      description = "Judgment anatomy, law reports, citations & natural justice",
      descriptionHi = "निर्णय की संरचना, लॉ रिपोर्ट, उद्धरण और नैसर्गिक न्याय",
      bannerEmoji = "📚",
      themeColor = 0xFF0B1F3A,
      track = PathTrack.CHAMBERS,
      lessons = listOf(
        com.example.data.model.LessonNode(
          id = "ch_u4_l1",
          title = "Reading a Judgment",
          titleHi = "निर्णय कैसे पढ़ें",
          subtitle = "Ratio, obiter, per incuriam",
          subtitleHi = "निर्णयाधार (Ratio), प्रासंगिक टिप्पणी (Obiter) और Per Incuriam",
          iconEmoji = "📖",
          category = com.example.data.model.LegalCategory.LEGAL_RESEARCH,
          topicTag = "ch_u4_l1",
          lessonType = LessonType.CONCEPT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = false
        ),
        com.example.data.model.LessonNode(
          id = "ch_u4_l2",
          title = "Citations (SCC/AIR) & Finding Law",
          titleHi = "उद्धरण (SCC/AIR) और कानून खोजना",
          subtitle = "Case reporters, neutral citations & statutes",
          subtitleHi = "केस रिपोर्टर, न्यूट्रल उद्धरण और अधिनियम",
          iconEmoji = "🔎",
          category = com.example.data.model.LegalCategory.LEGAL_RESEARCH,
          topicTag = "ch_u4_l2",
          lessonType = LessonType.CONCEPT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        ),
        com.example.data.model.LessonNode(
          id = "ch_u4_l3",
          title = "Natural Justice & Maxims",
          titleHi = "नैसर्गिक न्याय और कानूनी सूत्र",
          subtitle = "Audi alteram partem & nemo judex",
          subtitleHi = "दोनों पक्षों की सुनवाई और निष्पक्ष निर्णय",
          iconEmoji = "⚖️",
          category = com.example.data.model.LegalCategory.GENERAL_KNOWLEDGE,
          topicTag = "ch_u4_l3",
          lessonType = LessonType.CONCEPT,
          crowns = 0,
          isCompleted = false,
          isCurrentActive = false,
          isLocked = true
        )
      )
    )
  ) + KnowYourLawSeed.units

  val defaultDailyQuests: List<com.example.data.model.DailyQuest> = listOf(
    com.example.data.model.DailyQuest(
      id = "quest_scratch",
      title = "Scratch 1 Mystery Legal Card",
      iconEmoji = "✨",
      currentProgress = 0,
      targetProgress = 1,
      gemReward = 15,
      isClaimed = false
    ),
    com.example.data.model.DailyQuest(
      id = "quest_solve_5",
      title = "Solve 5 Legal Questions",
      iconEmoji = "🎯",
      currentProgress = 0,
      targetProgress = 5,
      gemReward = 20,
      isClaimed = false
    ),
    com.example.data.model.DailyQuest(
      id = "quest_habits",
      title = "Complete 3 Daily Study Routines",
      iconEmoji = "🔥",
      currentProgress = 0,
      targetProgress = 3,
      gemReward = 25,
      isClaimed = false
    )
  )

  val defaultGemShopItems: List<com.example.data.model.GemShopItem> = listOf(
    com.example.data.model.GemShopItem(
      id = "item_refill_hearts",
      title = "Full Hearts Refill",
      description = "Instantly restore all 5 hearts to continue practicing uninterrupted.",
      gemCost = 100,
      iconEmoji = "❤️",
      badgeText = "Popular"
    ),
    com.example.data.model.GemShopItem(
      id = "item_streak_freeze",
      title = "Streak Freeze",
      description = "Protects your active study streak if you miss a day in court or class.",
      gemCost = 200,
      iconEmoji = "🧊",
      badgeText = "Safety"
    ),
    com.example.data.model.GemShopItem(
      id = "item_double_xp",
      title = "Double XP Boost",
      description = "Earn 2x XP for every question and scratch card solved.",
      gemCost = 150,
      iconEmoji = "⚡",
      badgeText = "Boost"
    ),
    com.example.data.model.GemShopItem(
      id = "item_bonus_scratch",
      title = "Bonus Mystery Cards Pack",
      description = "Unlock 4 fresh bonus mystery legal scratch cards immediately.",
      gemCost = 80,
      iconEmoji = "🎁",
      badgeText = "Fun"
    ),
    com.example.data.model.GemShopItem(
      id = "item_gold_robes",
      title = "Golden Senior Advocate Badge",
      description = "Unlock the Bar Ace recognition and Golden Counsel profile badge.",
      gemCost = 350,
      iconEmoji = "👑",
      badgeText = "Prestige"
    )
  )
}
