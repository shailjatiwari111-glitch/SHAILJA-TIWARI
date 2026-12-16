package com.example.auth

import android.content.Context
import com.example.R
import com.example.data.local.AppPersistenceCoordinator
import com.example.data.local.MsAttorneyDatabase
import com.example.data.model.LegalCategory
import com.example.data.model.LegalQuestion
import com.example.data.repository.LegalRepository
import com.example.data.repository.SocialRepository
import com.example.ui.theme.AppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class OnboardingRole(
  val label: String,
  val subtitle: String,
  val profileGoal: String
) {
  LAW_STUDENT(
    label = "Law student",
    subtitle = "LL.B / Bar prep & core concepts",
    profileGoal = "LL.B / Law Student Semester Mastery"
  ),
  JUNIOR_ADVOCATE(
    label = "Junior advocate",
    subtitle = "Practice, procedure & courtroom edge",
    profileGoal = "Bar Council & High Court Litigation"
  ),
  OTHER(
    label = "Other",
    subtitle = "Legal curiosity & everyday mastery",
    profileGoal = "General Legal Literacy & Advocacy"
  );

  val modeChipLabel: String
    get() = when (this) {
      LAW_STUDENT -> "Law student"
      JUNIOR_ADVOCATE -> "Junior advocate"
      OTHER -> "Everyday learner"
    }

  val isLawRole: Boolean
    get() = this == LAW_STUDENT || this == JUNIOR_ADVOCATE

  fun localizedLabel(context: Context): String = when (this) {
    LAW_STUDENT -> AppStrings.get(context, R.string.role_law_student_label)
    JUNIOR_ADVOCATE -> AppStrings.get(context, R.string.role_junior_advocate_label)
    OTHER -> AppStrings.get(context, R.string.role_other_label)
  }

  fun localizedSubtitle(context: Context): String = when (this) {
    LAW_STUDENT -> AppStrings.get(context, R.string.role_law_student_sub)
    JUNIOR_ADVOCATE -> AppStrings.get(context, R.string.role_junior_advocate_sub)
    OTHER -> AppStrings.get(context, R.string.role_other_sub)
  }

  fun localizedModeChipLabel(context: Context): String = when (this) {
    LAW_STUDENT -> AppStrings.get(context, R.string.role_law_student_label)
    JUNIOR_ADVOCATE -> AppStrings.get(context, R.string.role_junior_advocate_label)
    OTHER -> AppStrings.get(context, R.string.role_everyday_chip)
  }

  fun localizedProfileGoal(context: Context): String = when (this) {
    LAW_STUDENT -> AppStrings.get(context, R.string.goal_law_semester)
    JUNIOR_ADVOCATE -> AppStrings.get(context, R.string.goal_law_litigation)
    OTHER -> AppStrings.get(context, R.string.goal_law_literacy)
  }
}

enum class OnboardingFocus(
  val label: String,
  val subtitle: String,
  val primaryCategory: LegalCategory,
  val fallbackCategories: List<LegalCategory>,
  val interestTag: String
) {
  CONTRACTS(
    label = "Contracts",
    subtitle = "Agreements, consent, frustration & damages",
    primaryCategory = LegalCategory.CONTRACT_LAW,
    fallbackCategories = listOf(LegalCategory.CIVIL_LAW, LegalCategory.GENERAL_KNOWLEDGE),
    interestTag = "Contract Law"
  ),
  LITIGATION(
    label = "Litigation",
    subtitle = "Civil procedure, writs & courtroom remedies",
    primaryCategory = LegalCategory.CIVIL_LAW,
    fallbackCategories = listOf(LegalCategory.CONSTITUTION, LegalCategory.LEGAL_DRAFTING),
    interestTag = "Litigation & Procedure"
  ),
  CRIMINAL(
    label = "Criminal",
    subtitle = "BNS 2023, BNSS & electronic evidence",
    primaryCategory = LegalCategory.CRIMINAL_LAW,
    fallbackCategories = listOf(LegalCategory.CONSTITUTION, LegalCategory.GENERAL_KNOWLEDGE),
    interestTag = "Criminal Law"
  );

  fun localizedLabel(context: Context): String = when (this) {
    CONTRACTS -> AppStrings.get(context, R.string.focus_contracts_label)
    LITIGATION -> AppStrings.get(context, R.string.focus_litigation_label)
    CRIMINAL -> AppStrings.get(context, R.string.focus_criminal_label)
  }

  fun localizedSubtitle(context: Context): String = when (this) {
    CONTRACTS -> AppStrings.get(context, R.string.focus_contracts_sub)
    LITIGATION -> AppStrings.get(context, R.string.focus_litigation_sub)
    CRIMINAL -> AppStrings.get(context, R.string.focus_criminal_sub)
  }
}

data class OnboardingState(
  val hasCompletedOnboarding: Boolean = false,
  val isGuestModeActive: Boolean = false,
  val hasCompletedSampleDrill: Boolean = false,
  val selectedRole: OnboardingRole? = null,
  val selectedFocus: OnboardingFocus? = null
)

data class SampleDrillAnswer(
  val question: LegalQuestion,
  val selectedOptionIndex: Int
)

object OnboardingPreferences {

  const val GUEST_OWNER_UID = "guest_local"
  private const val PREFS_NAME = "ms_attorney_onboarding_prefs"
  private const val OWNER_PREFS_NAME = "ms_attorney_owner_prefs"

  private const val KEY_COMPLETED_ONBOARDING = "has_completed_onboarding"
  private const val KEY_GUEST_MODE_ACTIVE = "is_guest_mode_active"
  private const val KEY_SAMPLE_DRILL_COMPLETED = "has_completed_sample_drill"
  private const val KEY_SELECTED_ROLE = "selected_role"
  private const val KEY_SELECTED_FOCUS = "selected_focus"
  private const val KEY_SAMPLE_DRILL_PERSISTED = "sample_drill_persisted_to_room"

  private fun prefs(context: Context) =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private fun ownerPrefs(context: Context) =
    context.applicationContext.getSharedPreferences(OWNER_PREFS_NAME, Context.MODE_PRIVATE)

  fun readState(context: Context): OnboardingState {
    val p = prefs(context)
    val role = p.getString(KEY_SELECTED_ROLE, null)?.let { name ->
      runCatching { OnboardingRole.valueOf(name) }.getOrNull()
    }
    val focus = p.getString(KEY_SELECTED_FOCUS, null)?.let { name ->
      runCatching { OnboardingFocus.valueOf(name) }.getOrNull()
    }
    return OnboardingState(
      hasCompletedOnboarding = p.getBoolean(KEY_COMPLETED_ONBOARDING, false),
      isGuestModeActive = p.getBoolean(KEY_GUEST_MODE_ACTIVE, false),
      hasCompletedSampleDrill = p.getBoolean(KEY_SAMPLE_DRILL_COMPLETED, false),
      selectedRole = role,
      selectedFocus = focus
    )
  }

  fun saveRoleAndFocus(
    context: Context,
    role: OnboardingRole,
    focus: OnboardingFocus
  ): OnboardingState {
    prefs(context).edit()
      .putString(KEY_SELECTED_ROLE, role.name)
      .putString(KEY_SELECTED_FOCUS, focus.name)
      .commit()
    return readState(context)
  }

  fun setSelectedRole(context: Context, role: OnboardingRole): OnboardingState {
    prefs(context).edit()
      .putString(KEY_SELECTED_ROLE, role.name)
      .commit()
    return readState(context)
  }

  fun saveOptionalRoleAndFocus(
    context: Context,
    role: OnboardingRole?,
    focus: OnboardingFocus?
  ): OnboardingState {
    val editor = prefs(context).edit()
    if (role != null) {
      editor.putString(KEY_SELECTED_ROLE, role.name)
    }
    if (focus != null) {
      editor.putString(KEY_SELECTED_FOCUS, focus.name)
    }
    editor.commit()
    return readState(context)
  }

  fun markSampleDrillCompleted(context: Context): OnboardingState {
    prefs(context).edit()
      .putBoolean(KEY_SAMPLE_DRILL_COMPLETED, true)
      .commit()
    return readState(context)
  }

  fun enterGuestMode(context: Context): OnboardingState {
    prefs(context).edit()
      .putBoolean(KEY_COMPLETED_ONBOARDING, true)
      .putBoolean(KEY_GUEST_MODE_ACTIVE, true)
      .commit()
    return readState(context)
  }

  fun exitGuestMode(context: Context): OnboardingState {
    prefs(context).edit()
      .putBoolean(KEY_GUEST_MODE_ACTIVE, false)
      .commit()
    return readState(context)
  }

  fun completeOnboardingForSignedInUser(context: Context): OnboardingState {
    prefs(context).edit()
      .putBoolean(KEY_COMPLETED_ONBOARDING, true)
      .putBoolean(KEY_GUEST_MODE_ACTIVE, false)
      .commit()
    return readState(context)
  }

  fun markSampleDrillNotPersisted(context: Context) {
    prefs(context).edit().putBoolean(KEY_SAMPLE_DRILL_PERSISTED, false).commit()
  }

  fun hasPendingGuestSync(context: Context): Boolean =
    ownerPrefs(context).getBoolean("pending_guest_sync", false)

  fun clearPendingGuestSync(context: Context) {
    ownerPrefs(context).edit().putBoolean("pending_guest_sync", false).commit()
  }

  fun resetAll(context: Context) {
    prefs(context).edit().clear().commit()
  }

  fun buildSampleDrillQuestions(
    allQuestions: List<LegalQuestion>,
    focus: OnboardingFocus?,
    count: Int = 3
  ): List<LegalQuestion> {
    if (allQuestions.isEmpty()) return emptyList()
    val chosenFocus = focus ?: OnboardingFocus.CONTRACTS
    val primary = allQuestions.filter { it.category == chosenFocus.primaryCategory }
    val secondary = chosenFocus.fallbackCategories.flatMap { cat ->
      allQuestions.filter { it.category == cat }
    }
    return (primary + secondary + allQuestions)
      .distinctBy { it.id }
      .take(count)
  }

  /**
   * Persists the unauthenticated sample drill outcomes, selected role/focus, and XP/mistakes into
   * local Room storage under [GUEST_OWNER_UID] so progress is preserved both for Guest Mode and
   * for automatic Cloud Firestore sync if the user signs in with Google immediately afterward.
   */
  suspend fun persistSampleDrillProgressLocally(
    context: Context,
    role: OnboardingRole?,
    focus: OnboardingFocus?,
    answers: List<SampleDrillAnswer>,
    completionBonusXp: Int = 20
  ) = withContext(Dispatchers.IO) {
    val appCtx = context.applicationContext
    val p = prefs(appCtx)
    val alreadyPersisted = p.getBoolean(KEY_SAMPLE_DRILL_PERSISTED, false)

    val db = MsAttorneyDatabase.getInstance(appCtx)
    val coordinator = AppPersistenceCoordinator(db.dao())
    val legalRepo = LegalRepository()
    val socialRepo = SocialRepository()

    val op = ownerPrefs(appCtx)
    val previousOwner = op.getString("active_owner_uid", null)
    if (previousOwner != null && previousOwner != GUEST_OWNER_UID && previousOwner != "current_user") {
      coordinator.wipeAllData()
    }
    op.edit()
      .putString("active_owner_uid", GUEST_OWNER_UID)
      .putBoolean("pending_guest_sync", true)
      .commit()

    coordinator.loadOrSeedAll(legalRepo, socialRepo, emptyList())
    legalRepo.setGuestIdentity()

    val resolvedRole = role ?: readState(appCtx).selectedRole
    val resolvedFocus = focus ?: readState(appCtx).selectedFocus

    val resolvedGoal = resolvedRole?.profileGoal ?: legalRepo.userProfile.value.goal
    legalRepo.updateProfile(
      displayName = legalRepo.userProfile.value.displayName,
      goal = resolvedGoal,
      email = "",
      markAsRegistered = false
    )

    if (resolvedFocus != null) {
      val currentInterests = socialRepo.currentUserInterests.value
      val mergedInterests = (listOf(resolvedFocus.interestTag) + currentInterests)
        .distinct()
        .take(5)
      socialRepo.updateGamerIdentity(
        gamerTag = socialRepo.currentUserGamerTag.value,
        bio = resolvedRole?.let { "${it.label} focusing on ${resolvedFocus.label}" }
          ?: socialRepo.currentUserBio.value,
        interests = mergedInterests
      )
    }

    if (!alreadyPersisted && answers.isNotEmpty()) {
      var correctCount = 0
      val baseTime = System.currentTimeMillis()
      answers.forEachIndexed { idx, answer ->
        val isCorrect = legalRepo.submitAnswer(
          question = answer.question,
          selectedIndex = answer.selectedOptionIndex,
          isRetryFromMistakes = false,
          modeLabel = "Sample Drill",
          nowMs = baseTime + idx
        )
        if (isCorrect) correctCount++
      }
      if (completionBonusXp > 0) {
        legalRepo.addPoints(completionBonusXp)
      }
      val pct = ((correctCount.toFloat() / answers.size.coerceAtLeast(1)) * 100).toInt()
      legalRepo.recordSessionCompleted(pct)
      p.edit().putBoolean(KEY_SAMPLE_DRILL_PERSISTED, true).commit()
    }

    coordinator.saveAll(legalRepo, socialRepo, emptyList())
  }
}
