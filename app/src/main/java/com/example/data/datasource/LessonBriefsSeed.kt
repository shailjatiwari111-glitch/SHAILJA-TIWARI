package com.example.data.datasource

import com.example.data.datasource.content.chambersReadingLawBriefs
import com.example.data.datasource.content.chambersUnit1ExpansionBriefs
import com.example.data.datasource.content.chambersUnit2ExpansionBriefs
import com.example.data.datasource.content.chambersUnit3ExpansionBriefs
import com.example.data.datasource.content.kylContractsBriefs
import com.example.data.datasource.content.kylProcedureBriefs
import com.example.data.datasource.content.kylPropertyBriefs
import com.example.data.model.CaseNote
import com.example.data.model.LessonBrief
import com.example.data.model.SourceRef

object LessonBriefsSeed {

  private const val VERIFIED_DATE = "2026-12-12"

  private val constitutionRef = SourceRef(
    label = "Constitution of India (Legislative Dept)",
    reference = "Official Constitution text",
    url = "https://legislative.gov.in/constitution-of-india/"
  )
  private val indiaCodeRef = SourceRef(
    label = "India Code",
    reference = "Central Acts Repository",
    url = "https://www.indiacode.nic.in/"
  )
  private val sciRef = SourceRef(
    label = "Supreme Court of India",
    reference = "Official Judgments Portal",
    url = "https://www.sci.gov.in/"
  )
  private val meityRef = SourceRef(
    label = "MeitY",
    reference = "DPDP Act & Rules Portal",
    url = "https://www.meity.gov.in/"
  )
  private val prsRef = SourceRef(
    label = "PRS Legislative Research",
    reference = "Statutory Summaries & Bills",
    url = "https://prsindia.org/"
  )

  val allBriefs: Map<String, LessonBrief> = mapOf(
    // =========================================================
    // TRACK 1: KNOW YOUR LAW — UNIT 1 (Words You Hear Every Day)
    // =========================================================
    "kyl_u1_l1" to LessonBrief(
      lessonId = "kyl_u1_l1",
      headline = "Court words made simple before you step inside",
      keyPoints = listOf(
        "Plaintiff: the person who files a civil lawsuit; Defendant: the person answering that claim.",
        "Petitioner: the person filing a writ or appeal; Respondent: the party asked to reply.",
        "Summons: an official court notice telling you when to attend so your side is heard.",
        "Order vs Decree vs Judgment: a judgment gives reasons; an order handles interim steps; a decree settles final suit rights."
      ),
      example = "If a builder skips handover, you are the plaintiff when you sue. An adjournment simply moves your hearing date forward without dismissing the case.",
      whatItMeansForYou = "Never ignore a court summons. Showing up on the date listed protects you from losing in your absence.",
      keyWord = "Summons = Official date notice, not automatic guilt.",
      sources = listOf(
        SourceRef("India Code — CPC 1908", "Sections 2(2), 2(9), 2(14), 27 & Order XVII", indiaCodeRef.url)
      ),
      verifiedDate = VERIFIED_DATE
    ),
    "kyl_u1_l2" to LessonBrief(
      lessonId = "kyl_u1_l2",
      headline = "Police & criminal case terms without the drama",
      keyPoints = listOf(
        "Cognizable offence: a serious crime where police can register an FIR and act without a prior warrant.",
        "FIR (First Information Report): the first police record of a cognizable offence; you get a free copy.",
        "Complaint: a formal allegation made directly to a Magistrate when police action is absent or non-cognizable.",
        "Charge sheet vs Conviction: a charge sheet is only the police report; acquittal clears you, conviction finds you guilty."
      ),
      example = "Bail is temporary release while trial runs — not an acquittal. Even after bail, you must attend court dates.",
      whatItMeansForYou = "Police cannot refuse an FIR for a cognizable crime just because it happened in another area (Zero FIR).",
      keyWord = "Charge sheet = Investigation report, NOT a guilty verdict.",
      sources = listOf(
        SourceRef("India Code — BNSS 2023", "Sections 2(1)(g), 173, 193 & Chapter XXXV", indiaCodeRef.url)
      ),
      verifiedDate = VERIFIED_DATE
    ),
    "kyl_u1_l3" to LessonBrief(
      lessonId = "kyl_u1_l3",
      headline = "Money & property words that protect your wallet",
      keyPoints = listOf(
        "Liability: your legal duty to pay or perform; Damages: money awarded for breach or loss.",
        "Indemnity: a promise to reimburse someone if a specified loss or third-party claim hits them.",
        "Mortgage vs Lien: a mortgage pledges immovable property for a loan; a lien holds goods until a bill is paid.",
        "Title vs Possession & Lease vs Licence: title is ownership, possession is holding/staying; lease transfers exclusive possession, licence only grants permission."
      ),
      example = "A mechanic keeping your repaired scooter until you pay the invoice is exercising a lien — not stealing your scooter.",
      whatItMeansForYou = "Do not confuse holding keys (possession) with owning title. Always verify registered ownership.",
      keyWord = "Lease = Exclusive possession; Licence = Temporary permission.",
      sources = listOf(
        SourceRef("India Code — Contract Act & TPA", "Sections 124, 170 ICA; Sections 54, 58, 105 TPA", indiaCodeRef.url)
      ),
      verifiedDate = VERIFIED_DATE
    ),
    "kyl_u1_l4" to LessonBrief(
      lessonId = "kyl_u1_l4",
      headline = "Seven Latin phrases you actually meet in news & orders",
      keyPoints = listOf(
        "Suo motu: the court opens a case on its own initiative without waiting for a petition.",
        "Prima facie: looks legally valid on the surface before full trial evidence is tested.",
        "Sub judice: currently pending before a judge; Ex parte: heard from one side only due to urgency or absence.",
        "Bona fide (in genuine good faith), Pro bono (free legal service), and Status quo (keep things as they stand)."
      ),
      example = "When a High Court orders 'status quo' on an old tree or building, nobody can cut or demolish it until the next hearing.",
      whatItMeansForYou = "Seeing Latin in headlines is just shorthand for plain procedural rules — check which side got heard.",
      keyWord = "Ex parte = One side heard; Status quo = Freeze things as they are.",
      sources = listOf(
        constitutionRef,
        SourceRef("India Code — CPC 1908", "Order IX & Order XXXIX", indiaCodeRef.url)
      ),
      verifiedDate = VERIFIED_DATE
    ),

    // =========================================================
    // TRACK 1: KNOW YOUR LAW — UNIT 2 (Documents You'll Actually Sign)
    // Every brief MUST include docPeek!
    // =========================================================
    "kyl_u2_l1" to LessonBrief(
      lessonId = "kyl_u2_l1",
      headline = "Stamp paper, affidavits & notaries decoded",
      keyPoints = listOf(
        "Stamp duty is a tax paid via physical stamp paper or official e-Stamp certificates to make documents court-usable.",
        "An affidavit is a written fact statement you swear is true; lying on an affidavit is an offence.",
        "A notary checks your ID and witnesses your signature — notarisation does NOT prove government approval.",
        "Under-stamped documents are blocked from court evidence until the deficit duty and penalty are paid."
      ),
      example = "Changing your spelling or proving your address often needs a signed affidavit on prescribed e-Stamp paper attested by a notary.",
      docPeek = "Affidavit Check: Look for (1) your full ID & address, (2) numbered fact paragraphs you personally know, (3) 'Verification' clause at the bottom, and (4) Notary seal + register serial number.",
      whatItMeansForYou = "Notarising a house sale agreement NEVER replaces Sub-Registrar registration.",
      keyWord = "Notary verifies identity & signature, NOT property ownership.",
      sources = listOf(
        SourceRef("India Code — Stamp & Notaries Acts", "Section 35 Indian Stamp Act 1899; Section 8 Notaries Act 1952", indiaCodeRef.url)
      ),
      verifiedDate = VERIFIED_DATE
    ),
    "kyl_u2_l2" to LessonBrief(
      lessonId = "kyl_u2_l2",
      headline = "Rent & Leave-and-Licence: check these before moving in",
      keyPoints = listOf(
        "A Leave and Licence grants temporary permission to stay without creating long-term tenancy rights.",
        "Leases over 1 year MUST be registered under Section 17 Registration Act — that is why 11-month terms are common.",
        "Lock-in periods bind you for minimum months; leaving early usually costs rent for the leftover lock-in period.",
        "Normal wear and tear (like slight paint fading) cannot lawfully eat up your refundable security deposit."
      ),
      example = "A 24-month unregistered rent deed cannot prove the full 2-year term in court and defaults to a month-to-month arrangement.",
      docPeek = "Rent Agreement Peek: Scan these 5 lines first — (1) Term & 11-month/registration status, (2) Lock-in & notice period (1 vs 2 months), (3) Annual escalation %, (4) Deposit refund deadline, (5) Painting/wear-and-tear wording.",
      whatItMeansForYou = "Click dated move-in photos and send them on email/chat to the landlord on Day 1.",
      keyWord = "Leases > 12 months require Sub-Registrar registration.",
      sources = listOf(
        SourceRef("India Code — TPA, Easements & Registration Acts", "Section 107 & 108(m) TPA; Section 17 Registration Act; Section 52 Easements Act", indiaCodeRef.url)
      ),
      verifiedDate = VERIFIED_DATE
    ),
    "kyl_u2_l3" to LessonBrief(
      lessonId = "kyl_u2_l3",
      headline = "Agreement vs MoU vs NDA & the 5 clauses to read first",
      keyPoints = listOf(
        "A contract is any agreement enforceable by law: free consent, adult parties, lawful price (consideration), and lawful purpose.",
        "An MoU's title does not automatically make it non-binding — firm payment or delivery clauses inside can bind you.",
        "An NDA protects shared secrets; it is valid, whereas post-employment non-competes stopping your livelihood are generally void under Section 27.",
        "After this quiz, you'll play Spot the Risk to test catching sneaky clauses in real contracts."
      ),
      example = "A freelance 'MoU' stating you must deliver 10 designs for ₹50,000 by Friday creates clear contractual duties despite the soft title.",
      docPeek = "Contract Quick-Scan Order: (1) Payment & late-fee terms, (2) Who owns IP/work product, (3) Liability cap, (4) Termination notice & survival, (5) Jurisdiction city / arbitration clause.",
      whatItMeansForYou = "Never skip the last page ('Governing Law & Jurisdiction') — it decides which city's court you must travel to.",
      keyWord = "Substance beats labels; Section 27 voids post-job non-competes.",
      sources = listOf(
        SourceRef("India Code — Indian Contract Act, 1872", "Sections 2(h), 10, 27 & 73", indiaCodeRef.url)
      ),
      verifiedDate = VERIFIED_DATE
    ),
    "kyl_u2_l4" to LessonBrief(
      lessonId = "kyl_u2_l4",
      headline = "Property papers: Sale Deed, Gift Deed, Will & POA",
      keyPoints = listOf(
        "Sale Deed transfers ownership immediately upon registration at the Sub-Registrar office (for sales >= ₹100).",
        "Gift Deed for any immovable property MUST be written, signed, attested by 2 witnesses, and registered.",
        "Will takes effect only after death, needs 2 independent witnesses, and registering it is optional (though wise).",
        "Power of Attorney (POA) lets someone act on your behalf — a POA alone NEVER transfers house ownership."
      ),
      example = "If a beneficiary or their spouse signs a Will as one of the two witnesses, Section 67 Indian Succession Act makes their gift void!",
      docPeek = "Property Paper Peek: Verify (1) Chain of previous Sale Deeds + Encumbrance Certificate, (2) Sub-Registrar seal & index number, (3) Two independent witnesses on Gift Deeds/Wills, (4) No 'POA sale' shortcut.",
      whatItMeansForYou = "Never buy a flat purely on an Agreement to Sell + POA without a registered Sale Deed.",
      keyWord = "POA = Permission to act for owner, NEVER ownership.",
      sources = listOf(
        SourceRef("India Code — TPA, Registration & Succession Acts", "Sections 54 & 123 TPA; Sections 17 & 18 Registration Act; Sections 63 & 67 Succession Act", indiaCodeRef.url)
      ),
      verifiedDate = VERIFIED_DATE
    ),
    "kyl_u2_l5" to LessonBrief(
      lessonId = "kyl_u2_l5",
      headline = "Notices & applications: Legal Notice, Vakalatnama & RTI",
      keyPoints = listOf(
        "Legal Notice: formal written warning stating your claim and giving time to settle before filing suit.",
        "Bounced cheque (Sec. 138 NI Act): send demand notice within 30 days of bank dishonour memo, giving 15 days to pay.",
        "Suing Government (Sec. 80 CPC): requires 2 months' advance written notice unless court allows urgent relief.",
        "Vakalatnama authorises your lawyer in court; RTI (Sec. 6 RTI Act) lets any citizen ask public bodies without giving reasons."
      ),
      example = "Keep the registered post receipt and tracking printout whenever you send a legal notice — courts check delivery dates closely.",
      docPeek = "Notice & Filing Peek: Check (1) Exact dates of invoice/cheque dishonour, (2) Registered AD/speed-post proof, (3) Specific relief demanded & clear deadline (15 or 30 days), (4) Read Vakalatnama powers before signing.",
      whatItMeansForYou = "An RTI request needs no stamp paper, no advocate, and no reason — just ₹10 (₹0 if BPL).",
      keyWord = "Cheque bounce timeline: 30 days notice -> 15 days to pay -> 30 days to file.",
      sources = listOf(
        SourceRef("India Code — NI Act, CPC & RTI Act", "Section 138 NI Act; Section 80 & Order III Rule 4 CPC; Section 6 RTI Act", indiaCodeRef.url)
      ),
      verifiedDate = VERIFIED_DATE
    ),

    // =========================================================
    // TRACK 1: KNOW YOUR LAW — UNIT 3 (Rights You Use Without Knowing)
    // =========================================================
    "kyl_u3_l1" to LessonBrief(
      lessonId = "kyl_u3_l1",
      headline = "How the Constitution protects your everyday life",
      keyPoints = listOf(
        "Article 14 guarantees equality before the law and stops unfair or arbitrary State decisions.",
        "Article 19(1)(a) protects free speech (including online), balanced only by narrow limits in Article 19(2).",
        "Article 21 protects life, dignity, clean environment, and privacy for every person in India — citizen or visitor.",
        "Article 39A + NALSA/DLSA provide free legal aid to eligible people; Articles 32 & 226 let you petition courts directly."
      ),
      example = "If a municipal authority arbitrarily seals your shop without notice or fair hearing, Article 14 and natural justice empower High Court review under Article 226.",
      whatItMeansForYou = "If money is tight, contact your District Legal Services Authority (DLSA) for free representation.",
      keyWord = "Articles 14, 19 & 21 = The Golden Triangle of daily rights.",
      sources = listOf(
        constitutionRef,
        SourceRef("India Code — Legal Services Authorities Act, 1987", "Section 12 Eligibility", indiaCodeRef.url)
      ),
      verifiedDate = VERIFIED_DATE
    ),
    "kyl_u3_l2" to LessonBrief(
      lessonId = "kyl_u3_l2",
      headline = "Know your rights if police stop or arrest you",
      keyPoints = listOf(
        "Right to know reasons: police must tell you the grounds of arrest and whether the offence is bailable (Sec. 47 BNSS).",
        "Inform a loved one: police must notify a friend or relative you name immediately (Sec. 48 BNSS / D.K. Basu).",
        "24-hour rule: an arrested person must reach the nearest Magistrate within 24 hours excluding travel time (Art. 22(2), Sec. 58 BNSS).",
        "Right to silence (Art. 20(3)) & Zero FIR (Sec. 173 BNSS): no forced confession; report serious crime at ANY station."
      ),
      example = "For offences punishable up to 7 years, Section 35 BNSS expects an appearance notice first unless arrest is strictly necessary.",
      whatItMeansForYou = "Stay calm, ask politely for the officer's name/badge, insist on an arrest memo, and call a family member or lawyer.",
      keyWord = "24 hours to Magistrate; Zero FIR at any police station.",
      sources = listOf(
        constitutionRef,
        SourceRef("India Code — BNSS 2023", "Sections 35, 47, 48, 58 & 173 BNSS", indiaCodeRef.url)
      ),
      verifiedDate = VERIFIED_DATE
    ),
    "kyl_u3_l3" to LessonBrief(
      lessonId = "kyl_u3_l3",
      headline = "Consumer rights: broken goods, dark patterns & refunds",
      keyPoints = listOf(
        "Personal buyers of goods or services — online or offline — are protected under the Consumer Protection Act, 2019.",
        "'No refund on sale items' signs cannot excuse defective goods or deficient service.",
        "District Commission hears cases up to ₹50 lakh PAID; State handles >₹50L–₹2Cr; National >₹2Cr.",
        "You can file from your home city or online (e-Daakhil/e-Jagriti) within 2 years — claims up to ₹5 lakh have zero fee."
      ),
      example = "You do not need a lawyer to argue a ₹15,000 phone defect claim; keep invoices, chat logs, and unboxing photos.",
      whatItMeansForYou = "Jurisdiction depends on actual money you paid — not inflated mental-harassment numbers.",
      keyWord = "District <= ₹50L paid; zero filing fee up to ₹5L.",
      sources = listOf(
        SourceRef("India Code — Consumer Protection Act, 2019", "Sections 2(7), 34, 35, 47, 58 & 69; 2021 Rules", indiaCodeRef.url)
      ),
      verifiedDate = VERIFIED_DATE
    ),
    "kyl_u3_l4" to LessonBrief(
      lessonId = "kyl_u3_l4",
      headline = "RTI & public grievances: holding offices accountable",
      keyPoints = listOf(
        "Any Indian citizen can ask a public authority for records under Section 6(1) RTI Act without giving reasons.",
        "Normal reply time is 30 days (Section 7(1)); urgent life-or-liberty requests require reply within 48 hours.",
        "If the PIO misses the deadline, Section 7(6) entitles you to the records free of extra copying cost.",
        "RTI covers government and substantially public-funded bodies; for stalled public services, CPGRAMS tracks complaints."
      ),
      example = "Applicants Below Poverty Line (BPL) pay zero RTI fee; others pay ₹10 for Central public authorities.",
      whatItMeansForYou = "Keep your RTI questions crisp, numbered, and focused on specific records or action-taken reports.",
      keyWord = "30 days standard; 48 hours life/liberty; free if delayed.",
      sources = listOf(
        SourceRef("India Code — Right to Information Act, 2005", "Sections 2(h), 6, 7 & 19", indiaCodeRef.url)
      ),
      verifiedDate = VERIFIED_DATE
    ),
    "kyl_u3_l5" to LessonBrief(
      lessonId = "kyl_u3_l5",
      headline = "Online life: stopping UPI fraud & knowing data rights",
      keyPoints = listOf(
        "If scammed on UPI/cards, call 1930 immediately or report on cybercrime.gov.in AND alert your bank to freeze stolen funds.",
        "IT Act Sections 66C & 66D punish online identity theft and cheating by impersonation (up to 3 years + ₹1 lakh).",
        "Section 66A IT Act is dead law — struck down in Shreya Singhal (2015) for chilling online speech.",
        "DPDP Act 2023 makes you the 'Data Principal' with clear consent rules; DPDP Rules 2025 phase in full duties by May 13, 2027."
      ),
      example = "Reporting a scam within the first hour gives cyber cells and banks a real window to put a lien on the fraudster's account.",
      whatItMeansForYou = "Screenshot the fraud message, save the 12-digit UTR number, and call 1930 first.",
      keyWord = "Golden Hour: Call 1930 + Bank alert right away.",
      sources = listOf(
        meityRef,
        SourceRef("India Code — IT Act 2000", "Sections 66C & 66D", indiaCodeRef.url),
        sciRef
      ),
      verifiedDate = VERIFIED_DATE
    ),

    // =========================================================
    // TRACK 3: CHAMBERS (Existing 7 Nodes Upgraded to Study Briefs)
    // =========================================================
    "u1_l1" to LessonBrief(
      lessonId = "u1_l1",
      headline = "Constitutional Amendments & the Basic Structure Doctrine",
      keyPoints = listOf(
        "Article 368 confers constituent amending power via special majority (plus ratification by half the States for federal provisions).",
        "Parliament may amend any Part including Part III, EXCEPT it cannot damage or destroy the Constitution's Basic Structure.",
        "Even laws placed in the Ninth Schedule after 24 April 1973 remain subject to Basic Structure judicial review."
      ),
      example = "Parliament cannot use Article 368 to abolish judicial review (Art. 32/226), secularism, federalism, or free and fair elections.",
      provisions = listOf(
        "Article 368: Constituent power & special majority procedure for constitutional amendments",
        "Article 13(2) vs 13(4): Constitutional amendments tested against Basic Structure rather than ordinary legislative limits",
        "Article 31B & Ninth Schedule: Tested under Basic Structure post-24 April 1973"
      ),
      cases = listOf(
        CaseNote(
          name = "Kesavananda Bharati v. State of Kerala",
          year = 1973,
          bench = "13-Judge Constitution Bench (7-6)",
          citation = "(1973) 4 SCC 225",
          ratio = "Upheld Parliament's power to amend any part of the Constitution except altering or destroying its Basic Structure."
        ),
        CaseNote(
          name = "Minerva Mills Ltd. v. Union of India",
          year = 1980,
          bench = "5-Judge Constitution Bench",
          citation = "(1980) 3 SCC 625",
          ratio = "Struck down Clauses (4) & (5) of Art. 368; limited amending power and harmony between Part III and Part IV are basic features."
        ),
        CaseNote(
          name = "I.R. Coelho v. State of Tamil Nadu",
          year = 2007,
          bench = "9-Judge Constitution Bench",
          citation = "(2007) 2 SCC 1",
          ratio = "Laws inserted into the Ninth Schedule after 24 April 1973 are open to judicial review on the Basic Structure touchstone."
        )
      ),
      commonTraps = listOf(
        "Golaknath (1967) barred amending Fundamental Rights completely; Kesavananda (1973) overruled that bar while imposing Basic Structure.",
        "Cut-off date for Ninth Schedule Basic Structure immunity loss is 24 April 1973 (date of Kesavananda judgment)."
      ),
      memoryHook = "73-80-07 Spine: Kesavananda (1973, 13J) drew the line -> Minerva (1980, 5J) kept Parliament bounded -> Coelho (2007, 9J) checked Ninth Schedule.",
      sources = listOf(constitutionRef, sciRef),
      verifiedDate = VERIFIED_DATE
    ),
    "u1_l2" to LessonBrief(
      lessonId = "u1_l2",
      headline = "Prerogative Writs under Articles 32 & 226",
      keyPoints = listOf(
        "Article 32 (Supreme Court) is itself a Fundamental Right limited to enforcing Part III rights.",
        "Article 226 (High Courts) is discretionary and wider: covers BOTH Fundamental Rights and ordinary statutory/legal rights.",
        "Five classic writs serve distinct remedial functions: Habeas Corpus, Mandamus, Prohibition, Certiorari, and Quo Warranto."
      ),
      example = "Where a tribunal exceeds jurisdiction in an ongoing hearing, seek Prohibition; once it passes an unlawful final order, seek Certiorari to quash it.",
      provisions = listOf(
        "Article 32: Direct Supreme Court writ jurisdiction for Fundamental Rights (Heart & Soul)",
        "Article 226: High Court writ jurisdiction for Part III and 'for any other purpose' (territorial cause-of-action reach)",
        "Article 227: High Court supervisory power over all courts and tribunals within the territory"
      ),
      cases = listOf(
        CaseNote(
          name = "Hari Vishnu Kamath v. Syed Ahmad Ishaque",
          year = 1955,
          citation = "AIR 1955 SC 233",
          ratio = "Distinguished Prohibition (preventive, pending proceedings) from Certiorari (corrective, quashes error of law apparent on the face of record)."
        ),
        CaseNote(
          name = "University of Mysore v. C.D. Govinda Rao",
          year = 1965,
          citation = "AIR 1965 SC 491",
          ratio = "Quo Warranto lies against a substantive public office holder lacking statutory qualification or valid appointment."
        ),
        CaseNote(
          name = "Gujarat State Financial Corp. v. Lotus Hotels",
          year = 1983,
          citation = "(1983) 3 SCC 379",
          ratio = "Mandamus enforces public/statutory duties and stops arbitrary State instrumentality backouts attracting promissory estoppel."
        )
      ),
      commonTraps = listOf(
        "Do not confuse Prohibition (stops pending tribunal) with Certiorari (quashes completed order — works even after tribunal becomes functus officio).",
        "Quo Warranto applies only to public offices of a substantive character, not private posts."
      ),
      memoryHook = "H-M-P-C-Q: Habeas (produce body) • Mandamus (command duty) • Prohibition (halt before order) • Certiorari (quash after order) • Quo Warranto (show authority).",
      sources = listOf(constitutionRef, sciRef),
      verifiedDate = VERIFIED_DATE
    ),
    "u1_l3" to LessonBrief(
      lessonId = "u1_l3",
      headline = "Article 21: Personal Liberty, Due Process & Privacy",
      keyPoints = listOf(
        "Article 21 applies to EVERY 'person' (citizens and non-citizens alike), protecting life and personal liberty.",
        "Maneka Gandhi (1978) transformed 'procedure established by law' — any law curbing liberty must be fair, just, and reasonable (Art. 14-19-21 triangle).",
        "Puttaswamy (2017) unanimously anchored Privacy in Art. 21 and laid down the 4-part proportionality test for State intrusion."
      ),
      example = "State surveillance or biometric mandate survives Art. 21 scrutiny only with: (1) backing of valid law, (2) legitimate aim, (3) proportionality, and (4) procedural safeguards.",
      provisions = listOf(
        "Article 21: Protection of life and personal liberty — substantive & procedural due process",
        "Article 14 + 19 + 21: Interlinked 'Golden Triangle' testing reasonableness of State action",
        "Puttaswamy 4-Limb Test: Legality, Legitimate Aim, Proportionality, Procedural Safeguards"
      ),
      cases = listOf(
        CaseNote(
          name = "Justice K.S. Puttaswamy (Retd.) v. Union of India",
          year = 2017,
          bench = "9-Judge Constitution Bench",
          citation = "(2017) 10 SCC 1",
          ratio = "Unanimously declared privacy a fundamental right under Art. 21; overruled M.P. Sharma (1954), Kharak Singh (1962), and ADM Jabalpur (1976)."
        ),
        CaseNote(
          name = "Maneka Gandhi v. Union of India",
          year = 1978,
          bench = "7-Judge Constitution Bench",
          citation = "(1978) 1 SCC 248",
          ratio = "Rejected A.K. Gopalan's silo theory; procedure under Art. 21 must be right, just, and fair, not arbitrary or oppressive."
        )
      ),
      commonTraps = listOf(
        "Remember Puttaswamy (2017) was a 9-judge bench that expressly overruled BOTH M.P. Sharma and Kharak Singh on privacy, plus ADM Jabalpur on Art. 21 suspension.",
        "Article 21 protects ALL persons (unlike Art. 19, which is restricted to citizens)."
      ),
      memoryHook = "Maneka (1978, 7J) opened the lock -> Puttaswamy (2017, 9J) built the privacy fortress (L-A-P-S).",
      sources = listOf(constitutionRef, sciRef),
      verifiedDate = VERIFIED_DATE
    ),
    "u2_l1" to LessonBrief(
      lessonId = "u2_l1",
      headline = "BNS 2023 Criminal Liability, Mens Rea & Homicide",
      keyPoints = listOf(
        "BNS 2023 replaced the IPC 1860 while preserving core culpable homicide / murder thresholds and general exceptions.",
        "Sections 100 & 101 BNS retain the classic Reg v. Govinda probability distinction and Virsa Singh four-step inquiry for Clause Thirdly.",
        "Section 4(f) BNS introduces Community Service among statutory punishments (defined & awarded via Sec. 23 BNSS Explanation).",
        "Old -> New Map: IPC 53 -> BNS 4 | IPC 76/79 -> BNS 14/17 | IPC 84 -> BNS 22 | IPC 299/300 -> BNS 100/101."
      ),
      example = "Under Virsa Singh (s.101(c) BNS / ex-300 Thirdly), the prosecution needn't prove the accused knew the injury was fatal — only intentional infliction of that specific injury which objectively suffices to cause death.",
      provisions = listOf(
        "Section 4(f) BNS, 2023 (ex-53 IPC) & Expl. to Section 23 BNSS: Community Service punishment",
        "Sections 14 & 17 BNS, 2023 (ex-76 & 79 IPC): Mistake of fact vs mistake of law maxim",
        "Section 22 BNS, 2023 (ex-84 IPC): Unsoundness of mind (M'Naghten cognitive test)",
        "Sections 100 & 101 BNS, 2023 (ex-299 & 300 IPC): Culpable homicide vs Murder"
      ),
      cases = listOf(
        CaseNote(
          name = "Reg v. Govinda",
          year = 1876,
          citation = "ILR 1 Bom 342",
          ratio = "Melvill J. distinguished culpable homicide ('likely to cause death') from murder ('sufficient in the ordinary course of nature to cause death')."
        ),
        CaseNote(
          name = "Virsa Singh v. State of Punjab",
          year = 1958,
          bench = "3-Judge Bench",
          citation = "AIR 1958 SC 465",
          ratio = "Under Clause Thirdly, intent is tied to inflicting the particular bodily injury; sufficiency to cause death is tested objectively."
        ),
        CaseNote(
          name = "Dahyabhai Chhaganbhai Thakkar v. State of Gujarat",
          year = 1964,
          citation = "AIR 1964 SC 1563",
          ratio = "Crucial point of time for legal insanity (s.84 IPC / s.22 BNS) is the time of committing the act; accused proves it by preponderance of probabilities."
        )
      ),
      commonTraps = listOf(
        "Community Service is listed as a punishment in Section 4(f) BNS and defined in the Explanation to Section 23 BNSS — don't mix up which code enumerates vs defines.",
        "Legal insanity under s.22 BNS tests cognitive incapacity at the time of the act, not mere medical diagnosis or irresistible impulse."
      ),
      memoryHook = "4-14/17-22-100/101 BNS: Punishments (4f) -> Fact/Law (14/17) -> Mind (22) -> Homicide/Murder (100/101).",
      sources = listOf(
        SourceRef("India Code — BNS & BNSS, 2023", "Sections 4, 14, 17, 22, 100, 101 BNS; Section 23 BNSS", indiaCodeRef.url),
        prsRef
      ),
      verifiedDate = VERIFIED_DATE
    ),
    "u2_l2" to LessonBrief(
      lessonId = "u2_l2",
      headline = "Bharatiya Sakshya Adhiniyam (BSA), 2023: Electronic Evidence",
      keyPoints = listOf(
        "Section 63 BSA (succeeding Section 65B Evidence Act) governs admissibility of electronic records produced from devices/servers.",
        "Section 63(4) & the Schedule require a two-part certificate: Part A (device custodian/controller) AND Part B (expert verifying hash value).",
        "Section 57 Explanations 4–7 expand Primary Evidence to cover multi-device files, stored copies, and simultaneous video recordings.",
        "Under Arjun Panditrao (2020) and Sec. 57 Expl., producing the original device itself in court as primary evidence needs NO Sec. 63 certificate."
      ),
      example = "Submitting a copy of CCTV footage on a pen drive requires a Sec. 63(4) certificate (Part A + Part B hash); producing the original NVR/DVR hard drive is primary evidence.",
      provisions = listOf(
        "Section 57 BSA, 2023 (Explanations 4–7): Expanded primary evidence rules for electronic & digital records",
        "Section 61 BSA, 2023: Admissibility of electronic/digital records on par with documents",
        "Section 63 BSA, 2023 & Schedule (Part A + Part B): Conditions & mandatory hash-value certification for secondary electronic output",
        "Section 193 BNSS, 2023: Police charge-sheet report including chain-of-custody sequence for electronic devices"
      ),
      cases = listOf(
        CaseNote(
          name = "Arjun Panditrao Khotkar v. Kailash Kushanrao Gorantyal",
          year = 2020,
          bench = "3-Judge Bench",
          citation = "(2020) 7 SCC 1",
          ratio = "Certificate (now s.63 BSA) is mandatory only for secondary electronic output; unnecessary when the original electronic record/device is produced as primary evidence."
        )
      ),
      commonTraps = listOf(
        "BSA Section 63 expands old s.65B IEA to explicitly cover 'communication devices' and requires BOTH custodian (Part A) and expert hash (Part B) certification.",
        "Do NOT conflate Community Service (s.4(f) BNS / s.23 BNSS) with BSA evidence rules."
      ),
      memoryHook = "BSA 57 = Original Device (Primary, no cert); BSA 63 = Copy/Printout (Secondary, Part A + Part B hash cert).",
      sources = listOf(
        SourceRef("India Code — BSA & BNSS, 2023", "Sections 57, 61, 63 & Schedule BSA; Section 193 BNSS", indiaCodeRef.url),
        sciRef
      ),
      verifiedDate = VERIFIED_DATE
    ),
    "u3_l1" to LessonBrief(
      lessonId = "u3_l1",
      headline = "Indian Contract Act: Capacity, Frustration, Damages & Sec. 27",
      keyPoints = listOf(
        "Section 10 requires free consent, competent parties, lawful consideration/object; oral contracts stay enforceable unless statute demands writing/registration.",
        "Minor's agreement (Sec. 11) is void ab initio (Mohori Bibee, 1903) — cannot be ratified upon attaining majority.",
        "Supervening impossibility / illegality triggers Section 56 Frustration only when the foundational basis collapses — mere commercial hardship does not suffice.",
        "Section 73 excludes remote/indirect damages (Hadley v. Baxendale); Section 27 voids post-employment non-competes while preserving valid confidentiality/NDAs."
      ),
      example = "A steep price rise in raw materials makes a supply contract unprofitable, NOT impossible under Section 56 (Satyabrata Ghose).",
      provisions = listOf(
        "Sections 10 & 11, Indian Contract Act, 1872: Essentials & competency (majority/sound mind)",
        "Section 27, ICA, 1872: Agreements in restraint of trade void (post-employment non-compete ban vs NDA)",
        "Section 56, ICA, 1872: Doctrine of Frustration (supervening physical or legal impossibility)",
        "Section 73, ICA, 1872: Remoteness limit — natural & foreseen damages only"
      ),
      cases = listOf(
        CaseNote(
          name = "Mohori Bibee v. Dharmodas Ghose",
          year = 1903,
          citation = "(1903) 30 IA 114",
          ratio = "Privy Council held a minor's agreement under Sec. 11 ICA is void ab initio, not merely voidable."
        ),
        CaseNote(
          name = "Satyabrata Ghose v. Mugneeram Bangur & Co.",
          year = 1954,
          citation = "AIR 1954 SC 44",
          ratio = "Sec. 56 covers practical impossibility destroying the contract's foundation, not mere temporary delay or commercial difficulty."
        ),
        CaseNote(
          name = "Hadley v. Baxendale",
          year = 1854,
          citation = "(1854) 9 Exch 341",
          ratio = "Damages cover losses arising naturally in the usual course or reasonably contemplated by both parties at contract formation."
        )
      ),
      commonTraps = listOf(
        "A minor's contract is void ab initio, NOT voidable at the minor's option.",
        "Commercial unprofitability or inflation does NOT trigger Section 56 frustration."
      ),
      memoryHook = "10-11-27-56-73: Essentials (10) -> Minor Void (11) -> Trade Restraint Void (27) -> Frustration (56) -> Direct Damages Only (73).",
      sources = listOf(
        SourceRef("India Code — Indian Contract Act, 1872", "Sections 10, 11, 27, 56 & 73", indiaCodeRef.url)
      ),
      verifiedDate = VERIFIED_DATE
    ),
    "u3_l2" to LessonBrief(
      lessonId = "u3_l2",
      headline = "Cyber Speech, IT Offences & DPDP 2023 / Rules 2025 Timeline",
      keyPoints = listOf(
        "Shreya Singhal (2015) struck down Section 66A IT Act in toto for vagueness and overbreadth under Art. 19(1)(a)/(2).",
        "Sections 66C & 66D IT Act, 2000 remain active offences for identity theft and cheating by personation using computer resources.",
        "DPDP Act, 2023 defines Data Principal (s.2(j)) and mandates free, specific, informed, unconditional, unambiguous consent (s.6).",
        "Commencement accuracy: DPDP Rules 2025 (G.S.R. 846(E), Nov 13/14, 2025) phase in Board setup first, Consent Managers Nov 2026, and full Data Fiduciary obligations on May 13, 2027 (interim regime: Sec. 43A IT Act / SPDI Rules 2011)."
      ),
      example = "Avoid claiming general DPDP fiduciary penalties are already live today — check the May 13, 2027 phased enforcement date under the DPDP Rules, 2025.",
      provisions = listOf(
        "Sections 66C & 66D, Information Technology Act, 2000: Identity theft & personation cheating",
        "Sections 2(j) & 6, DPDP Act, 2023: Data Principal definition & affirmative consent standard",
        "DPDP Rules, 2025 (G.S.R. 846(E)): Phased timeline — DPBI Nov 2025, Consent Managers Nov 2026, Full Fiduciary/Principal rules May 13, 2027"
      ),
      cases = listOf(
        CaseNote(
          name = "Shreya Singhal v. Union of India",
          year = 2015,
          citation = "(2015) 5 SCC 1",
          ratio = "Struck down Section 66A IT Act as unconstitutional under Art. 19(1)(a); read down Section 79(3)(b) intermediary takedown to court/govt orders."
        )
      ),
      commonTraps = listOf(
        "Section 66A is void since 2015, whereas Sections 66C and 66D remain valid criminal provisions.",
        "Full DPDP Act/Rules fiduciary duties commence on May 13, 2027 under the 18-month rollout schedule notified in Nov 2025."
      ),
      memoryHook = "66A = Struck Down | 66C/D = Live Fraud | DPDP Rules 2025 -> 2025 (Board) -> 2026 (Consent Mgr) -> May 2027 (Full Duties).",
      sources = listOf(meityRef, indiaCodeRef, sciRef),
      verifiedDate = VERIFIED_DATE
    )
  ) + (
    kylContractsBriefs +
      kylPropertyBriefs +
      kylProcedureBriefs +
      chambersUnit1ExpansionBriefs +
      chambersUnit2ExpansionBriefs +
      chambersUnit3ExpansionBriefs +
      chambersReadingLawBriefs
    ).associateBy { it.lessonId }

  fun getBrief(lessonId: String): LessonBrief? = allBriefs[lessonId]
}
