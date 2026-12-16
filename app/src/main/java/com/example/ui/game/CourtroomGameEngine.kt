package com.example.ui.game

import android.content.Context
import com.example.R
import com.example.ui.theme.AppStrings
import kotlin.math.min

enum class CourtroomDifficulty(
  val label: String,
  val roundDurationSeconds: Float,
  val totalRounds: Int,
  val startingPatience: Int,
  val basePoints: Int
) {
  JUNIOR_COUNSEL("Junior Counsel", 16f, 8, 4, 25),
  SENIOR_ADVOCATE("Senior Advocate", 12f, 10, 3, 40),
  SUPREME_BENCH("Supreme Bench", 9f, 12, 3, 60);

  fun localizedLabel(context: Context): String = when (this) {
    JUNIOR_COUNSEL -> AppStrings.get(context, R.string.courtroom_diff_junior)
    SENIOR_ADVOCATE -> AppStrings.get(context, R.string.courtroom_diff_senior)
    SUPREME_BENCH -> AppStrings.get(context, R.string.courtroom_diff_supreme)
  }
}

enum class ObjectionRuling(
  val actionLabel: String,
  val shortTag: String
) {
  ADMIT("Admit Evidence", "ADMIT"),
  HEARSAY("Objection: Hearsay", "HEARSAY"),
  LEADING("Objection: Leading", "LEADING"),
  STATUTORY_BAR("Objection: Statutory Bar", "STATUTORY BAR");

  fun localizedActionLabel(context: Context): String = when (this) {
    ADMIT -> AppStrings.get(context, R.string.courtroom_ruling_admit_action)
    HEARSAY -> AppStrings.get(context, R.string.courtroom_ruling_hearsay_action)
    LEADING -> AppStrings.get(context, R.string.courtroom_ruling_leading_action)
    STATUTORY_BAR -> AppStrings.get(context, R.string.courtroom_ruling_statutory_action)
  }

  fun localizedSubtitle(context: Context): String = when (this) {
    ADMIT -> AppStrings.get(context, R.string.courtroom_ruling_admit_sub)
    HEARSAY -> AppStrings.get(context, R.string.courtroom_ruling_hearsay_sub)
    LEADING -> AppStrings.get(context, R.string.courtroom_ruling_leading_sub)
    STATUTORY_BAR -> AppStrings.get(context, R.string.courtroom_ruling_statutory_sub)
  }
}

data class CourtroomScenario(
  val id: String,
  val witnessOrCounsel: String,
  val docketContext: String,
  val statement: String,
  val expectedRuling: ObjectionRuling,
  val benchCitation: String,
  val clueTier1: String,
  val clueTier2: String
)

enum class CourtroomPhase {
  TITLE,
  PLAYING,
  PAUSED,
  VICTORY,
  MISTRIAL
}

enum class VerdictOutcome {
  ADMITTED,
  SUSTAINED,
  OVERRULED,
  EXPIRED
}

data class VerdictBanner(
  val isSustained: Boolean,
  val headline: String,
  val explanation: String,
  val outcome: VerdictOutcome? = null,
  val roundPoints: Int = 0,
  val expectedRuling: ObjectionRuling? = null,
  val benchCitation: String = ""
) {
  fun localizedHeadline(context: Context): String = when (outcome) {
    VerdictOutcome.ADMITTED -> AppStrings.get(context, R.string.courtroom_verdict_admitted_headline, roundPoints)
    VerdictOutcome.SUSTAINED -> AppStrings.get(context, R.string.courtroom_verdict_sustained_headline, roundPoints)
    VerdictOutcome.OVERRULED -> AppStrings.get(
      context,
      R.string.courtroom_verdict_overruled_headline,
      expectedRuling?.localizedActionLabel(context) ?: ""
    )
    VerdictOutcome.EXPIRED -> AppStrings.get(context, R.string.courtroom_verdict_expired_headline)
    null -> headline
  }

  fun localizedExplanation(context: Context): String = when (outcome) {
    VerdictOutcome.ADMITTED -> AppStrings.get(context, R.string.courtroom_verdict_admitted_exp, benchCitation)
    VerdictOutcome.SUSTAINED -> AppStrings.get(context, R.string.courtroom_verdict_sustained_exp, benchCitation)
    VerdictOutcome.OVERRULED -> AppStrings.get(
      context,
      R.string.courtroom_verdict_overruled_exp,
      expectedRuling?.localizedActionLabel(context) ?: "",
      benchCitation
    )
    VerdictOutcome.EXPIRED -> AppStrings.get(context, R.string.courtroom_verdict_expired_exp, benchCitation)
    null -> explanation
  }
}

data class CourtroomGameState(
  val phase: CourtroomPhase = CourtroomPhase.TITLE,
  val difficulty: CourtroomDifficulty = CourtroomDifficulty.JUNIOR_COUNSEL,
  val deck: List<CourtroomScenario> = emptyList(),
  val currentRoundIndex: Int = 0,
  val timeRemainingSec: Float = 16f,
  val patienceRemaining: Int = 4,
  val score: Int = 0,
  val streak: Int = 0,
  val maxStreak: Int = 0,
  val roundsCleared: Int = 0,
  val hintTierUnlocked: Int = 0, // 0 = none, 1 = procedural cue, 2 = statutory clue
  val lastVerdict: VerdictBanner? = null,
  val highScore: Int = 0,
  val soundMuted: Boolean = false
) {
  val currentScenario: CourtroomScenario?
    get() = deck.getOrNull(currentRoundIndex)

  val multiplier: Int
    get() = (1 + streak / 2).coerceAtMost(4)

  val timeProgress: Float
    get() = if (difficulty.roundDurationSeconds > 0f) {
      (timeRemainingSec / difficulty.roundDurationSeconds).coerceIn(0f, 1f)
    } else 0f

  val accuracyPercent: Int
    get() = if (currentRoundIndex == 0 && phase == CourtroomPhase.PLAYING) 100
    else {
      val attempted = when (phase) {
        CourtroomPhase.VICTORY, CourtroomPhase.MISTRIAL ->
          (roundsCleared + (difficulty.startingPatience - patienceRemaining)).coerceAtLeast(1)
        else -> (currentRoundIndex + if (lastVerdict != null) 1 else 0).coerceAtLeast(1)
      }
      ((roundsCleared.toFloat() / attempted.toFloat()) * 100f).toInt().coerceIn(0, 100)
    }

  val xpEarned: Int
    get() = (score / 5).coerceAtLeast(if (roundsCleared > 0) 10 else 0)

  val gemsEarned: Int
    get() = when {
      phase == CourtroomPhase.VICTORY -> 15 + (maxStreak * 2)
      roundsCleared >= 4 -> 6 + maxStreak
      roundsCleared > 0 -> 3
      else -> 0
    }
}

object CourtroomScenarioBank {
  val allScenarios: List<CourtroomScenario> = listOf(
    CourtroomScenario(
      id = "cr_01",
      witnessOrCounsel = "Opposing Counsel (Direct Exam)",
      docketContext = "Civil Recovery Suit • Witness Box",
      statement = "\"You saw the defendant sign the disputed promissory note on 14 March, didn't you, Mr. Rao?\"",
      expectedRuling = ObjectionRuling.LEADING,
      benchCitation = "Section 146, Bharatiya Sakshya Adhiniyam (BSA), 2023 (formerly Sec. 141–142 IEA) prohibits leading questions in examination-in-chief without Court permission.",
      clueTier1 = "Look at how the question suggests the exact 'yes' answer during examination-in-chief.",
      clueTier2 = "Under BSA Section 146, counsel cannot suggest the desired answer on a disputed fact during direct exam."
    ),
    CourtroomScenario(
      id = "cr_02",
      witnessOrCounsel = "PW-2 Witness Testimony",
      docketContext = "Criminal Trial • Street Accident",
      statement = "\"I was indoors, Your Honour, but my neighbour told me later that the red car jumped the signal at high speed.\"",
      expectedRuling = ObjectionRuling.HEARSAY,
      benchCitation = "Section 55, BSA 2023 (formerly Sec. 60 IEA) mandates that oral evidence must be direct — what the witness personally saw or heard.",
      clueTier1 = "Ask yourself whether the witness perceived the event directly with their own senses.",
      clueTier2 = "Secondhand repetition of what a neighbour said out of court violates the Direct Oral Evidence rule (Sec. 55 BSA)."
    ),
    CourtroomScenario(
      id = "cr_03",
      witnessOrCounsel = "Investigating Officer",
      docketContext = "Constitutional Safeguards • Custodial Trial",
      statement = "\"We compel the accused to take the stand and prove their innocence by explaining every bank deposit.\"",
      expectedRuling = ObjectionRuling.STATUTORY_BAR,
      benchCitation = "Article 20(3), Constitution of India protects an accused against testimonial compulsion and self-incrimination.",
      clueTier1 = "Check fundamental constitutional rights of an accused person during criminal proceedings.",
      clueTier2 = "Article 20(3) bars compelling any person accused of an offence to be a witness against themselves."
    ),
    CourtroomScenario(
      id = "cr_04",
      witnessOrCounsel = "PW-1 Eye-Witness",
      docketContext = "Commercial Fraud Hearing",
      statement = "\"I personally signed the ledger at 4:10 PM, locked the safe, and handed the duplicate key to the branch manager.\"",
      expectedRuling = ObjectionRuling.ADMIT,
      benchCitation = "Direct oral evidence of facts perceived personally by the witness is admissible under Section 55, BSA 2023.",
      clueTier1 = "Does this witness state first-hand actions without hearsay or improper prompting?",
      clueTier2 = "Personal actions perceived firsthand by the witness are properly admissible oral evidence."
    ),
    CourtroomScenario(
      id = "cr_05",
      witnessOrCounsel = "Defense Counsel (Evidence Tender)",
      docketContext = "Cyber Fraud Trial • Electronic Record",
      statement = "\"My Lord, I tender an uncertified screenshot printout of a WhatsApp chat from my clerk's phone with no Sec. 63 certificate.\"",
      expectedRuling = ObjectionRuling.STATUTORY_BAR,
      benchCitation = "Section 63, Bharatiya Sakshya Adhiniyam, 2023 (formerly Sec. 65B IEA) requires certification for admissibility of secondary electronic records.",
      clueTier1 = "Electronic secondary printouts require a statutory authentication prerequisite.",
      clueTier2 = "Without a Section 63 BSA (65B IEA) certificate, secondary electronic output is barred."
    ),
    CourtroomScenario(
      id = "cr_06",
      witnessOrCounsel = "Prosecutor (Direct Exam)",
      docketContext = "Property Trespass Case",
      statement = "\"Tell the Court — isn't it true you heard the accused threaten to demolish the boundary wall before midnight?\"",
      expectedRuling = ObjectionRuling.LEADING,
      benchCitation = "Under Section 146 BSA 2023, putting the conclusion in the witness's mouth during chief examination is an improper leading question.",
      clueTier1 = "Notice the phrasing 'isn't it true...' on direct examination.",
      clueTier2 = "Leading questions on disputed facts are impermissible in examination-in-chief without leave."
    ),
    CourtroomScenario(
      id = "cr_07",
      witnessOrCounsel = "DW-3 Expert Valuer",
      docketContext = "Contract Damages Assessment",
      statement = "\"Having personally inspected the warehouse and audited the original invoices produced today, I assess loss at ₹4.2 lakh.\"",
      expectedRuling = ObjectionRuling.ADMIT,
      benchCitation = "Section 39, BSA 2023 (Sec. 45 IEA) renders relevant the opinion of qualified experts grounded on personal inspection & primary records.",
      clueTier1 = "Check if the expert relies on personal inspection and primary records already in court.",
      clueTier2 = "Expert valuation backed by personal inspection and produced original invoices is admissible."
    ),
    CourtroomScenario(
      id = "cr_08",
      witnessOrCounsel = "PW-4 Bystander",
      docketContext = "Negligence Suit",
      statement = "\"My cousin read a blog post claiming the bridge contractor skipped safety inspections two months earlier.\"",
      expectedRuling = ObjectionRuling.HEARSAY,
      benchCitation = "Double hearsay lacking direct perception is inadmissible under Section 55, BSA 2023.",
      clueTier1 = "Count how many layers separate the witness from actual knowledge of the inspection.",
      clueTier2 = "Testifying about what a cousin read on a blog is classic inadmissible hearsay."
    ),
    CourtroomScenario(
      id = "cr_09",
      witnessOrCounsel = "Police Witness (Prosecution)",
      docketContext = "Criminal Trial • Confession",
      statement = "\"Your Honour, while in police custody without any Magistrate present, the accused verbally confessed guilt to me.\"",
      expectedRuling = ObjectionRuling.STATUTORY_BAR,
      benchCitation = "Section 23(1)-(2), BSA 2023 (formerly Sec. 25–26 IEA) bars confessions made to a police officer or in police custody without a Magistrate.",
      clueTier1 = "Examine custodial confession admissibility rules under the Evidence Act / BSA.",
      clueTier2 = "Confessions to a police officer or in custody without a Magistrate are statutorily barred (Sec. 23 BSA)."
    ),
    CourtroomScenario(
      id = "cr_10",
      witnessOrCounsel = "Cross-Examining Counsel",
      docketContext = "Cross-Examination • Contract Dispute",
      statement = "\"Mr. Mehta, you received the cancellation notice by registered post on 5 May, correct?\"",
      expectedRuling = ObjectionRuling.ADMIT,
      benchCitation = "Section 146(3) BSA 2023 explicitly PERMITS leading questions during cross-examination!",
      clueTier1 = "Check the stage of examination! Is this examination-in-chief or cross-examination?",
      clueTier2 = "Leading questions ARE permitted in cross-examination under Section 146 BSA 2023."
    ),
    CourtroomScenario(
      id = "cr_11",
      witnessOrCounsel = "State Counsel",
      docketContext = "Writ Petition • Preventive Detention",
      statement = "\"The detainee was arrested yesterday and may be held indefinitely without being produced before a Magistrate.\"",
      expectedRuling = ObjectionRuling.STATUTORY_BAR,
      benchCitation = "Article 22(2) Constitution of India & Section 58 BNSS 2023 mandate production before a Magistrate within 24 hours.",
      clueTier1 = "Check the constitutional 24-hour rule on arrest and detention.",
      clueTier2 = "Article 22(2) strictly requires producing an arrested person before a Magistrate within 24 hours."
    ),
    CourtroomScenario(
      id = "cr_12",
      witnessOrCounsel = "Witness Statement (Dying Declaration)",
      docketContext = "Sessions Trial • Medical Record",
      statement = "\"The hospital doctor recorded in the patient's own conscious words the exact cause of the fatal injury before death.\"",
      expectedRuling = ObjectionRuling.ADMIT,
      benchCitation = "Section 26(a), BSA 2023 (formerly Sec. 32(1) IEA) admits dying declarations stating the cause of death as a statutory hearsay exception.",
      clueTier1 = "Think about exceptions to the hearsay rule when a declarant speaks regarding cause of death.",
      clueTier2 = "A properly recorded dying declaration is admissible under Section 26(a) BSA 2023."
    )
  )
}

class CourtroomGameEngine(
  private val scenarios: List<CourtroomScenario> = CourtroomScenarioBank.allScenarios
) {
  fun createInitialState(
    difficulty: CourtroomDifficulty = CourtroomDifficulty.JUNIOR_COUNSEL,
    highScore: Int = 0,
    soundMuted: Boolean = false
  ): CourtroomGameState {
    return CourtroomGameState(
      phase = CourtroomPhase.TITLE,
      difficulty = difficulty,
      highScore = highScore,
      soundMuted = soundMuted
    )
  }

  fun startNewGame(
    difficulty: CourtroomDifficulty,
    highScore: Int,
    soundMuted: Boolean
  ): CourtroomGameState {
    val shuffled = scenarios.shuffled().take(difficulty.totalRounds)
    return CourtroomGameState(
      phase = CourtroomPhase.PLAYING,
      difficulty = difficulty,
      deck = shuffled,
      currentRoundIndex = 0,
      timeRemainingSec = difficulty.roundDurationSeconds,
      patienceRemaining = difficulty.startingPatience,
      score = 0,
      streak = 0,
      maxStreak = 0,
      roundsCleared = 0,
      hintTierUnlocked = 0,
      lastVerdict = null,
      highScore = highScore,
      soundMuted = soundMuted
    )
  }

  fun tick(state: CourtroomGameState, rawDeltaSeconds: Float): CourtroomGameState {
    if (state.phase != CourtroomPhase.PLAYING || state.lastVerdict != null) return state
    val dt = min(rawDeltaSeconds.coerceAtLeast(0f), 0.05f)
    val nextTime = (state.timeRemainingSec - dt).coerceAtLeast(0f)
    if (nextTime > 0f) {
      return state.copy(timeRemainingSec = nextTime)
    }
    val scenario = state.currentScenario ?: return state
    val newPatience = (state.patienceRemaining - 1).coerceAtLeast(0)
    val nextPhase = if (newPatience <= 0) CourtroomPhase.MISTRIAL else CourtroomPhase.PLAYING
    return state.copy(
      phase = nextPhase,
      timeRemainingSec = 0f,
      patienceRemaining = newPatience,
      streak = 0,
      lastVerdict = VerdictBanner(
        isSustained = false,
        headline = "Time Expired — Gavel Down!",
        explanation = "Expected: ${scenario.expectedRuling.actionLabel}. ${scenario.benchCitation}",
        outcome = VerdictOutcome.EXPIRED,
        expectedRuling = scenario.expectedRuling,
        benchCitation = scenario.benchCitation
      )
    )
  }

  fun submitRuling(state: CourtroomGameState, chosen: ObjectionRuling): CourtroomGameState {
    if (state.phase != CourtroomPhase.PLAYING || state.lastVerdict != null) return state
    val scenario = state.currentScenario ?: return state
    val isCorrect = chosen == scenario.expectedRuling

    if (isCorrect) {
      val speedBonus = (state.timeRemainingSec * 2f).toInt().coerceAtLeast(0)
      val hintPenalty = state.hintTierUnlocked * 5
      val roundPoints = ((state.difficulty.basePoints * state.multiplier) + speedBonus - hintPenalty)
        .coerceAtLeast(10)
      val nextStreak = state.streak + 1
      val nextMaxStreak = maxOf(state.maxStreak, nextStreak)
      val nextScore = state.score + roundPoints
      val nextHigh = maxOf(state.highScore, nextScore)
      return state.copy(
        score = nextScore,
        streak = nextStreak,
        maxStreak = nextMaxStreak,
        roundsCleared = state.roundsCleared + 1,
        highScore = nextHigh,
        lastVerdict = VerdictBanner(
          isSustained = true,
          headline = if (chosen == ObjectionRuling.ADMIT) "Evidence Admitted! +$roundPoints"
          else "Objection Sustained! +$roundPoints",
          explanation = scenario.benchCitation,
          outcome = if (chosen == ObjectionRuling.ADMIT) VerdictOutcome.ADMITTED else VerdictOutcome.SUSTAINED,
          roundPoints = roundPoints,
          expectedRuling = scenario.expectedRuling,
          benchCitation = scenario.benchCitation
        )
      )
    } else {
      val nextPatience = (state.patienceRemaining - 1).coerceAtLeast(0)
      val nextPhase = if (nextPatience <= 0) CourtroomPhase.MISTRIAL else CourtroomPhase.PLAYING
      return state.copy(
        phase = nextPhase,
        patienceRemaining = nextPatience,
        streak = 0,
        lastVerdict = VerdictBanner(
          isSustained = false,
          headline = "Overruled! Bench Patience -1",
          explanation = "Correct ruling: ${scenario.expectedRuling.actionLabel}. ${scenario.benchCitation}",
          outcome = VerdictOutcome.OVERRULED,
          expectedRuling = scenario.expectedRuling,
          benchCitation = scenario.benchCitation
        )
      )
    }
  }

  fun advanceAfterVerdict(state: CourtroomGameState): CourtroomGameState {
    if (state.phase == CourtroomPhase.MISTRIAL) return state
    val nextIndex = state.currentRoundIndex + 1
    if (nextIndex >= state.deck.size) {
      return state.copy(
        phase = CourtroomPhase.VICTORY,
        lastVerdict = null
      )
    }
    return state.copy(
      currentRoundIndex = nextIndex,
      timeRemainingSec = state.difficulty.roundDurationSeconds,
      hintTierUnlocked = 0,
      lastVerdict = null
    )
  }

  fun revealNextHint(state: CourtroomGameState): CourtroomGameState {
    if (state.phase != CourtroomPhase.PLAYING || state.lastVerdict != null) return state
    return state.copy(hintTierUnlocked = (state.hintTierUnlocked + 1).coerceAtMost(2))
  }

  fun togglePause(state: CourtroomGameState): CourtroomGameState {
    return when (state.phase) {
      CourtroomPhase.PLAYING -> state.copy(phase = CourtroomPhase.PAUSED)
      CourtroomPhase.PAUSED -> state.copy(phase = CourtroomPhase.PLAYING)
      else -> state
    }
  }

  fun toggleMute(state: CourtroomGameState): CourtroomGameState {
    return state.copy(soundMuted = !state.soundMuted)
  }
}
