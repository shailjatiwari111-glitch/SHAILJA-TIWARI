package com.example.data.repository

import com.example.FeatureFlags
import com.example.data.datasource.LegalDataSeed
import com.example.data.model.Achievement
import com.example.data.model.CategoryPerformance
import com.example.data.model.DailyActivity
import com.example.data.model.DailyHabit
import com.example.data.model.DailyQuest
import com.example.data.model.ExamPack
import com.example.data.model.GemShopItem
import com.example.data.model.GemTransaction
import com.example.data.model.HabitTimeSlot
import com.example.data.model.LeaderboardItem
import com.example.data.model.LegalCategory
import com.example.data.model.LegalLearningUnit
import com.example.data.model.LegalQuestion
import com.example.data.model.LessonNode
import com.example.data.model.MistakeItem
import com.example.data.model.PathTrack
import com.example.data.model.ProductivityChallenge
import com.example.data.model.QuestionHistoryItem
import com.example.data.model.QuizMode
import com.example.data.model.UserProfile
import com.example.data.remote.RemotePlayerProfile
import com.example.data.remote.RemoteUserAccount
import com.example.data.local.AppDateTimeFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

class LegalRepository(
  initialQuestions: List<LegalQuestion> = LegalDataSeed.questions,
  private val defaultUnits: List<LegalLearningUnit> = LegalDataSeed.defaultLearningUnits
) {

  private val _userProfile = MutableStateFlow(
    UserProfile(lastActiveEpochDay = currentEpochDay())
  )
  val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

  private val _questions = MutableStateFlow(initialQuestions)
  val questions: StateFlow<List<LegalQuestion>> = _questions.asStateFlow()

  private val _playableLessonIds = MutableStateFlow(playableLessonIdsFor(defaultUnits, initialQuestions))
  val playableLessonIds: StateFlow<Set<String>> = _playableLessonIds.asStateFlow()

  fun questionsForLesson(node: LessonNode): List<LegalQuestion> =
    questionsForLesson(node, _questions.value)

  fun isLessonPlayable(node: LessonNode): Boolean =
    questionsForLesson(node, _questions.value).isNotEmpty()

  private fun syncPlayableLessonIds() {
    _playableLessonIds.value = playableLessonIdsFor(_learningUnits.value, _questions.value)
  }

  private val _habits = MutableStateFlow(LegalDataSeed.defaultHabits)
  val habits: StateFlow<List<DailyHabit>> = _habits.asStateFlow()

  private val _habitHistory = MutableStateFlow<List<Pair<String, Long>>>(emptyList())
  val habitHistory: StateFlow<List<Pair<String, Long>>> = _habitHistory.asStateFlow()

  private val _challenges = MutableStateFlow(LegalDataSeed.defaultChallenges)
  val challenges: StateFlow<List<ProductivityChallenge>> = _challenges.asStateFlow()

  private val _mistakes = MutableStateFlow<List<MistakeItem>>(emptyList())
  val mistakes: StateFlow<List<MistakeItem>> = _mistakes.asStateFlow()

  private val _achievements = MutableStateFlow(LegalDataSeed.defaultAchievements)
  val achievements: StateFlow<List<Achievement>> = _achievements.asStateFlow()

  private val _completedQuestionIds = MutableStateFlow<Set<String>>(emptySet())
  val completedQuestionIds: StateFlow<Set<String>> = _completedQuestionIds.asStateFlow()

  // Zeroed real statistics & per-category performance
  private val _totalAnswersAttempted = MutableStateFlow(0)
  val totalAnswersAttempted: StateFlow<Int> = _totalAnswersAttempted.asStateFlow()

  private val _totalAnswersCorrect = MutableStateFlow(0)
  val totalAnswersCorrect: StateFlow<Int> = _totalAnswersCorrect.asStateFlow()

  private val _categoryStats = MutableStateFlow<Map<LegalCategory, CategoryPerformance>>(emptyMap())
  val categoryStats: StateFlow<Map<LegalCategory, CategoryPerformance>> = _categoryStats.asStateFlow()

  private val _dailyActivities = MutableStateFlow(buildRolling7DayWindow(emptyList()))
  val dailyActivities: StateFlow<List<DailyActivity>> = _dailyActivities.asStateFlow()

  private val _gemTransactions = MutableStateFlow<List<GemTransaction>>(emptyList())
  val gemTransactions: StateFlow<List<GemTransaction>> = _gemTransactions.asStateFlow()

  private val _questionHistory = MutableStateFlow<List<QuestionHistoryItem>>(emptyList())
  val questionHistory: StateFlow<List<QuestionHistoryItem>> = _questionHistory.asStateFlow()

  private val _selectedQuizMode = MutableStateFlow(QuizMode.CATEGORY)
  val selectedQuizMode: StateFlow<QuizMode> = _selectedQuizMode.asStateFlow()

  private val _highestScorePercent = MutableStateFlow(0)
  val highestScorePercent: StateFlow<Int> = _highestScorePercent.asStateFlow()

  private val _gamesPlayedCount = MutableStateFlow(0)
  val gamesPlayedCount: StateFlow<Int> = _gamesPlayedCount.asStateFlow()

  // Learning Path, Daily Quests & Gem Shop
  private val _examPacks = MutableStateFlow(LegalDataSeed.defaultExamPacks)
  val examPacks: StateFlow<List<ExamPack>> = _examPacks.asStateFlow()

  private val _learningUnits = MutableStateFlow(
    normalizeLearningUnits(defaultUnits, questions = initialQuestions)
  )
  val learningUnits: StateFlow<List<LegalLearningUnit>> = _learningUnits.asStateFlow()

  private val _dailyQuests = MutableStateFlow(LegalDataSeed.defaultDailyQuests)
  val dailyQuests: StateFlow<List<DailyQuest>> = _dailyQuests.asStateFlow()

  private val _gemShopItems = MutableStateFlow(LegalDataSeed.defaultGemShopItems)
  val gemShopItems: StateFlow<List<GemShopItem>> = _gemShopItems.asStateFlow()

  private val awardedHabitXpTodayKeys = mutableSetOf<String>()

  fun setQuizMode(mode: QuizMode) {
    _selectedQuizMode.value = mode
  }

  fun getQuestionsByCategory(category: LegalCategory): List<LegalQuestion> {
    return _questions.value.filter { it.category == category }
  }

  fun getQuestionsForMode(mode: QuizMode, category: LegalCategory? = null): List<LegalQuestion> {
    val all = _questions.value
    return when (mode) {
      QuizMode.CATEGORY -> {
        val list = if (category != null) all.filter { it.category == category } else all
        if (list.isEmpty()) all else list
      }
      QuizMode.RANDOM_MIX -> all.shuffled().take(10)
      QuizMode.TIMED_BLITZ -> all.shuffled().take(7)
      QuizMode.MOCK_EXAM -> all.shuffled().take(20)
    }
  }

  fun getQuestionById(id: String): LegalQuestion? {
    return _questions.value.find { it.id == id }
  }

  fun mergeRemoteQuestions(remoteQuestions: List<LegalQuestion>) {
    if (remoteQuestions.isEmpty()) return
    _questions.update { existing ->
      val byId = existing.associateBy { it.id }.toMutableMap()
      remoteQuestions.forEach { byId[it.id] = it }
      byId.values.toList()
    }
    _learningUnits.value = normalizeLearningUnits(_learningUnits.value)
    syncPlayableLessonIds()
  }

  fun currentEpochDay(nowMs: Long = System.currentTimeMillis()): Long {
    return AppDateTimeFormatter.currentEpochDay(nowMs)
  }

  private fun formatDayLabel(epochDay: Long): String {
    return AppDateTimeFormatter.formatDayAbbrev(epochDay)
  }

  private fun buildRolling7DayWindow(
    stored: List<DailyActivity>,
    todayEpochDay: Long = currentEpochDay()
  ): List<DailyActivity> {
    val byDay = stored.associateBy { it.epochDay }
    return (6 downTo 0).map { daysAgo ->
      val day = todayEpochDay - daysAgo
      byDay[day]?.copy(dayLabel = formatDayLabel(day))
        ?: DailyActivity(epochDay = day, dayLabel = formatDayLabel(day))
    }
  }

  fun syncClockAndStreak(nowMs: Long = System.currentTimeMillis()) {
    val profile = _userProfile.value
    // 1. Passive Heart Regeneration (30 mins = 1,800,000 ms per heart)
    if (profile.hearts < profile.maxHearts && profile.lastHeartUpdateMs > 0L) {
      val elapsed = nowMs - profile.lastHeartUpdateMs
      val regenIntervalMs = 30L * 60L * 1000L
      val recovered = (elapsed / regenIntervalMs).toInt()
      if (recovered > 0) {
        val newHearts = minOf(profile.maxHearts, profile.hearts + recovered)
        val updatedTimestamp =
          if (newHearts >= profile.maxHearts) nowMs
          else profile.lastHeartUpdateMs + (recovered * regenIntervalMs)
        _userProfile.update { it.copy(hearts = newHearts, lastHeartUpdateMs = updatedTimestamp) }
      }
    }

    // 2. Day rollover check
    val today = currentEpochDay(nowMs)
    val lastDay = _userProfile.value.lastActiveEpochDay
    if (lastDay > 0L && today > lastDay) {
      val dayGap = today - lastDay
      var updatedStreak = _userProfile.value.streakDays
      var freezes = _userProfile.value.streakFreezeCount
      if (FeatureFlags.enableStreakFreeze && dayGap == 2L && freezes > 0) {
        freezes -= 1
      } else if (dayGap >= 2L) {
        updatedStreak = 0
      }

      _userProfile.update {
        it.copy(
          streakDays = updatedStreak,
          streakFreezeCount = freezes,
          lastActiveEpochDay = today
        )
      }
      _habits.update { list -> list.map { it.copy(isCompleted = false) } }
      _dailyQuests.value = LegalDataSeed.defaultDailyQuests.map { quest ->
        quest.copy(currentProgress = 0, isClaimed = false)
      }
      _dailyActivities.update { buildRolling7DayWindow(it, today) }
    } else {
      if (lastDay == 0L) {
        _userProfile.update { it.copy(lastActiveEpochDay = today) }
      }
      if (_dailyActivities.value.lastOrNull()?.epochDay != today) {
        _dailyActivities.update { buildRolling7DayWindow(it, today) }
      }
    }
  }

  /**
   * Returns true if a new calendar day has begun since [UserProfile.lastScratchEpochDay],
   * updating [UserProfile.lastScratchEpochDay] to today.
   */
  fun refreshDailyScratchCardsIfNeeded(nowMs: Long = System.currentTimeMillis()): Boolean {
    val today = currentEpochDay(nowMs)
    val lastScratch = _userProfile.value.lastScratchEpochDay
    if (lastScratch < today) {
      _userProfile.update { it.copy(lastScratchEpochDay = today) }
      return true
    }
    return false
  }

  private fun recordTodayActivity(
    xpDelta: Int = 0,
    questionsDelta: Int = 0,
    habitsCompletedNow: Int? = null,
    nowMs: Long = System.currentTimeMillis()
  ) {
    val today = currentEpochDay(nowMs)

    _dailyActivities.update { currentList ->
      val normalized = buildRolling7DayWindow(currentList, today)
      normalized.map { day ->
        if (day.epochDay == today) {
          day.copy(
            xpEarned = (day.xpEarned + xpDelta).coerceAtLeast(0),
            questionsAnswered = (day.questionsAnswered + questionsDelta).coerceAtLeast(0),
            habitsCompleted = habitsCompletedNow ?: day.habitsCompleted
          )
        } else {
          day
        }
      }
    }

    _userProfile.update { current ->
      val todayTotal = _dailyActivities.value.lastOrNull()?.xpEarned ?: 0
      val nextStreak = if (xpDelta > 0 && current.streakDays == 0) 1
      else if (xpDelta > 0 && todayTotal == xpDelta && current.lastActiveEpochDay < today) current.streakDays + 1
      else current.streakDays
      current.copy(
        streakDays = nextStreak,
        lastActiveEpochDay = today
      )
    }

    if (_userProfile.value.streakDays >= 5) {
      unlockAchievement("ach_consistency")
    }
  }

  fun submitAnswer(
    question: LegalQuestion,
    selectedIndex: Int,
    isRetryFromMistakes: Boolean = false,
    modeLabel: String = _selectedQuizMode.value.label,
    nowMs: Long = System.currentTimeMillis()
  ): Boolean {
    val isCorrect = selectedIndex == question.correctAnswerIndex
    val today = currentEpochDay(nowMs)
    _totalAnswersAttempted.update { it + 1 }

    _categoryStats.update { map ->
      val prev = map[question.category] ?: CategoryPerformance(question.category)
      map + (question.category to prev.copy(
        attempted = prev.attempted + 1,
        correct = prev.correct + if (isCorrect) 1 else 0
      ))
    }

    _questionHistory.update { list ->
      val item = QuestionHistoryItem(
        id = "qh_${nowMs}_${question.id}",
        questionId = question.id,
        categoryName = question.category.name,
        isCorrect = isCorrect,
        modeLabel = modeLabel,
        answeredAtMs = nowMs
      )
      (listOf(item) + list).take(200)
    }

    _dailyQuests.update { list ->
      list.map { q ->
        if (q.id == "quest_solve_5") {
          q.copy(currentProgress = minOf(q.targetProgress, q.currentProgress + 1))
        } else q
      }
    }

    if (isCorrect) {
      _totalAnswersCorrect.update { it + 1 }
      _completedQuestionIds.update { it + question.id }

      val basePoints = if (isRetryFromMistakes) 5 else 10
      val multiplier = if (FeatureFlags.enableDoubleXp && _userProfile.value.hasDoubleXp) 2 else 1
      val pointsToAdd = basePoints * multiplier
      addPoints(pointsToAdd)
      addGems(2, reason = "Correct answer (${question.category.code})")

      recordTodayActivity(xpDelta = pointsToAdd, questionsDelta = 1, nowMs = nowMs)

      if (FeatureFlags.enableHeartsLimit && isRetryFromMistakes) {
        _userProfile.update {
          it.copy(
            hearts = minOf(it.maxHearts, it.hearts + 1),
            lastHeartUpdateMs = nowMs
          )
        }
      }

      // SM-2 spaced repetition progression: requires 2 consecutive correct answers to master
      _mistakes.update { list ->
        list.map { item ->
          if (item.question.id == question.id) {
            val nextConsecutive = item.consecutiveCorrect + 1
            val nextRep = item.repetitions + 1
            val nextEase = (item.easeFactor + 0.1f).coerceAtMost(2.8f)
            val nextInterval = when (nextRep) {
              1 -> 1
              2 -> 6
              else -> (item.intervalDays * nextEase).roundToInt().coerceAtLeast(6)
            }
            item.copy(
              lastAttemptTimestamp = nowMs,
              repetitions = nextRep,
              easeFactor = nextEase,
              intervalDays = nextInterval,
              nextReviewEpochDay = today + nextInterval,
              consecutiveCorrect = nextConsecutive,
              isMastered = nextConsecutive >= 2
            )
          } else item
        }
      }

      val masteredCount = _mistakes.value.count { it.isMastered }
      if (masteredCount >= 1) {
        unlockAchievement("ach_mistake_master")
      }
      val constCorrect = _categoryStats.value[LegalCategory.CONSTITUTION]?.correct ?: 0
      if (constCorrect >= 3) {
        unlockAchievement("ach_const_scholar")
      }
      unlockAchievement("ach_first_verdict")
    } else {
      if (FeatureFlags.enableHeartsLimit) {
        _userProfile.update {
          val nextHearts = maxOf(0, it.hearts - 1)
          val ts = if (it.hearts == it.maxHearts) nowMs else it.lastHeartUpdateMs
          it.copy(hearts = nextHearts, lastHeartUpdateMs = ts)
        }
      }

      recordTodayActivity(xpDelta = 0, questionsDelta = 1, nowMs = nowMs)

      // SM-2 reset on incorrect answer
      _mistakes.update { list ->
        val existing = list.find { it.question.id == question.id }
        if (existing != null) {
          list.map { item ->
            if (item.question.id == question.id) {
              item.copy(
                wrongAnswerIndex = selectedIndex,
                missedCount = item.missedCount + 1,
                lastAttemptTimestamp = nowMs,
                isMastered = false,
                easeFactor = (item.easeFactor - 0.2f).coerceAtLeast(1.3f),
                intervalDays = 1,
                repetitions = 0,
                nextReviewEpochDay = today + 1,
                consecutiveCorrect = 0
              )
            } else item
          }
        } else {
          list + MistakeItem(
            question = question,
            wrongAnswerIndex = selectedIndex,
            missedCount = 1,
            lastAttemptTimestamp = nowMs,
            isMastered = false,
            easeFactor = 2.5f,
            intervalDays = 1,
            repetitions = 0,
            nextReviewEpochDay = today + 1,
            consecutiveCorrect = 0
          )
        }
      }
    }

    return isCorrect
  }

  fun recordSessionCompleted(scorePercent: Int) {
    _gamesPlayedCount.update { it + 1 }
    _highestScorePercent.update { maxOf(it, scorePercent.coerceIn(0, 100)) }
  }

  fun recordSpotTheRiskDrillOutcome(
    drillId: String,
    topic: LegalCategory,
    isRewriteCorrect: Boolean,
    xpDelta: Int,
    nowMs: Long = System.currentTimeMillis()
  ) {
    _totalAnswersAttempted.update { it + 1 }
    if (isRewriteCorrect) {
      _totalAnswersCorrect.update { it + 1 }
      unlockAchievement("ach_first_verdict")
    }
    _categoryStats.update { map ->
      val prev = map[topic] ?: CategoryPerformance(topic)
      map + (topic to prev.copy(
        attempted = prev.attempted + 1,
        correct = prev.correct + if (isRewriteCorrect) 1 else 0
      ))
    }
    _questionHistory.update { list ->
      val item = QuestionHistoryItem(
        id = "qh_${nowMs}_${drillId}",
        questionId = drillId,
        categoryName = topic.name,
        isCorrect = isRewriteCorrect,
        modeLabel = "Spot the Risk",
        answeredAtMs = nowMs
      )
      (listOf(item) + list).take(200)
    }
    if (xpDelta > 0) {
      addPoints(xpDelta)
    }
    recordTodayActivity(xpDelta = xpDelta, questionsDelta = 1, nowMs = nowMs)
    syncClockAndStreak(nowMs)
  }

  fun completeSpotTheRiskSession(
    completionBonusXp: Int,
    accuracyPercent: Int,
    nowMs: Long = System.currentTimeMillis()
  ) {
    if (completionBonusXp > 0) {
      addPoints(completionBonusXp)
      recordTodayActivity(xpDelta = completionBonusXp, questionsDelta = 0, nowMs = nowMs)
    }
    recordSessionCompleted(accuracyPercent)
    syncClockAndStreak(nowMs)
  }

  fun recordScratchCardRevealed() {
    _dailyQuests.update { list ->
      list.map { q ->
        if (q.id == "quest_scratch") {
          q.copy(currentProgress = minOf(q.targetProgress, q.currentProgress + 1))
        } else q
      }
    }
  }

  fun toggleHabit(habitId: String, nowMs: Long = System.currentTimeMillis()) {
    val today = currentEpochDay(nowMs)
    var earnedXp = 0
    _habits.update { list ->
      list.map { habit ->
        if (habit.id == habitId) {
          val nextState = !habit.isCompleted
          if (nextState) {
            val xpKey = "${habitId}_${today}"
            if (awardedHabitXpTodayKeys.add(xpKey)) {
              earnedXp = 10
              addPoints(10)
            }
            _habitHistory.update { hist ->
              if (hist.any { it.first == habitId && it.second == today }) hist
              else hist + (habitId to today)
            }
          } else {
            _habitHistory.update { hist ->
              hist.filterNot { it.first == habitId && it.second == today }
            }
          }
          val realStreak = computeConsecutiveStreak(habitId, today)
          habit.copy(
            isCompleted = nextState,
            streakDays = realStreak
          )
        } else habit
      }
    }

    val completedCount = _habits.value.count { it.isCompleted }
    recordTodayActivity(xpDelta = earnedXp, habitsCompletedNow = completedCount, nowMs = nowMs)

    _dailyQuests.update { list ->
      list.map { q ->
        if (q.id == "quest_habits") {
          q.copy(currentProgress = minOf(q.targetProgress, completedCount))
        } else q
      }
    }

    if (_habits.value.isNotEmpty() && _habits.value.all { it.isCompleted }) {
      unlockAchievement("ach_wellness")
    }
  }

  private fun computeConsecutiveStreak(habitId: String, todayEpochDay: Long): Int {
    val days = _habitHistory.value
      .filter { it.first == habitId }
      .map { it.second }
      .toSet()
    if (days.isEmpty()) return 0
    var cursor = if (todayEpochDay in days) todayEpochDay else todayEpochDay - 1
    var streak = 0
    while (cursor in days) {
      streak++
      cursor--
    }
    return streak
  }

  fun addCustomHabit(title: String, description: String, timeSlot: HabitTimeSlot) {
    val newHabit = DailyHabit(
      id = "habit_${System.currentTimeMillis()}",
      title = title.trim(),
      description = description.trim(),
      timeSlot = timeSlot,
      isCompleted = false,
      streakDays = 0
    )
    _habits.update { it + newHabit }
  }

  fun editHabit(habitId: String, title: String, description: String, timeSlot: HabitTimeSlot) {
    val cleanTitle = title.trim()
    if (cleanTitle.isBlank()) return
    _habits.update { list ->
      list.map { habit ->
        if (habit.id == habitId) {
          habit.copy(
            title = cleanTitle,
            description = description.trim(),
            timeSlot = timeSlot
          )
        } else habit
      }
    }
  }

  fun deleteHabit(habitId: String) {
    _habits.update { list -> list.filterNot { it.id == habitId } }
    _habitHistory.update { hist -> hist.filterNot { it.first == habitId } }
    val completedCount = _habits.value.count { it.isCompleted }
    _dailyQuests.update { list ->
      list.map { q ->
        if (q.id == "quest_habits") {
          q.copy(currentProgress = minOf(q.targetProgress, completedCount))
        } else q
      }
    }
  }

  fun completeChallenge(challengeId: String) {
    var awardedPoints = 0
    _challenges.update { list ->
      list.map { challenge ->
        if (challenge.id == challengeId && !challenge.isCompleted) {
          awardedPoints += challenge.points
          challenge.copy(isCompleted = true)
        } else challenge
      }
    }
    if (awardedPoints > 0) {
      addPoints(awardedPoints)
      recordTodayActivity(xpDelta = awardedPoints)
    }
  }

  fun addPoints(amount: Int) {
    _userProfile.update { current ->
      val newPoints = current.totalPoints + amount
      val newLevel = calculateLevel(newPoints)
      current.copy(
        totalPoints = newPoints,
        level = newLevel,
        currentLeague = leagueForPoints(newPoints)
      )
    }

    if (_userProfile.value.totalPoints >= 500) {
      unlockAchievement("ach_bar_ace")
    }
  }

  private fun calculateLevel(points: Int): Int = com.example.data.model.LevelCurve.levelFor(points)

  private fun leagueForPoints(points: Int): String = when {
    points >= 1000 -> "Diamond League"
    points >= 600 -> "Sapphire League"
    points >= 300 -> "Gold League"
    points >= 100 -> "Silver League"
    else -> "Bronze League"
  }

  fun setProfile(profile: UserProfile) {
    _userProfile.value = profile
  }

  fun setHabits(habits: List<DailyHabit>) {
    _habits.value = habits
  }

  fun updateAvatarEmoji(avatarEmoji: String) {
    _userProfile.update { it.copy(avatarEmoji = avatarEmoji) }
  }

  fun updateAvatarUri(avatarUri: String): Boolean {
    if (avatarUri.startsWith("content://", ignoreCase = true)) return false
    if (avatarUri.startsWith("http://", ignoreCase = true) ||
      avatarUri.startsWith("https://", ignoreCase = true)
    ) {
      return false
    }
    _userProfile.update { it.copy(avatarUri = avatarUri) }
    return _userProfile.value.avatarUri == avatarUri
  }

  fun updateProfile(
    displayName: String,
    goal: String,
    email: String,
    markAsRegistered: Boolean = true
  ) {
    _userProfile.update {
      it.copy(
        displayName = displayName.trim().ifBlank { it.displayName },
        goal = goal.trim().ifBlank { it.goal },
        email = email.trim().ifBlank { it.email },
        isGuest = if (markAsRegistered) false else it.isGuest
      )
    }
  }

  fun setGuestIdentity(displayName: String = "Guest Advocate") {
    _userProfile.update { current ->
      current.copy(
        id = "guest_local",
        displayName = if (current.displayName == "Advocate") displayName else current.displayName,
        isGuest = true
      )
    }
  }

  fun setAuthenticatedIdentity(uid: String, displayName: String, email: String) {
    _userProfile.update { current ->
      current.copy(
        id = uid,
        displayName = if (current.displayName == "Advocate" ||
          current.displayName == "Guest Advocate" ||
          current.displayName.startsWith("Advocate (")
        ) {
          displayName.ifBlank { "Advocate" }
        } else current.displayName,
        email = email.ifBlank { current.email },
        isGuest = false
      )
    }
  }

  /**
   * Non-destructively merges a signed-in Firestore account with any local guest progress without
   * overwriting higher existing cloud XP, streaks, scores, or completed drills.
   */
  fun mergeWithRemoteAccount(remote: RemoteUserAccount) {
    val defaultGoal = "Judicial Services & High Court Practice"
    _userProfile.update { current ->
      val mergedPoints = maxOf(current.totalPoints, remote.totalPoints.toInt())
      val mergedLevel = maxOf(calculateLevel(mergedPoints), remote.level.toInt().coerceAtLeast(1))
      val mergedStreak = maxOf(current.streakDays, remote.streakDays.toInt())
      val mergedActiveDay = maxOf(current.lastActiveEpochDay, remote.lastActiveEpochDay)
      val resolvedName = when {
        current.displayName.isNotBlank() &&
          current.displayName != "Advocate" &&
          current.displayName != "Guest Advocate" -> current.displayName
        remote.displayName.isNotBlank() -> remote.displayName
        else -> current.displayName
      }
      val resolvedGoal = when {
        remote.goal.isNotBlank() && remote.goal != defaultGoal &&
          (current.goal.isBlank() || current.goal == defaultGoal) -> remote.goal
        current.goal.isNotBlank() && current.goal != defaultGoal -> current.goal
        remote.goal.isNotBlank() -> remote.goal
        else -> current.goal
      }
      current.copy(
        displayName = resolvedName,
        email = remote.email.ifBlank { current.email },
        goal = resolvedGoal,
        totalPoints = mergedPoints,
        level = mergedLevel,
        currentLeague = leagueForPoints(mergedPoints),
        streakDays = mergedStreak,
        gems = maxOf(current.gems, remote.gems.toInt()),
        lastActiveEpochDay = mergedActiveDay,
        lastScratchEpochDay = maxOf(current.lastScratchEpochDay, remote.lastScratchEpochDay),
        avatarEmoji = current.avatarEmoji.ifBlank { remote.avatarEmoji.ifBlank { "👩‍⚖️" } },
        isGuest = false
      )
    }
    _highestScorePercent.update { maxOf(it, remote.highestScore.toInt()) }
    _gamesPlayedCount.update { maxOf(it, remote.gamesPlayedCount.toInt()) }
  }

  private fun unlockAchievement(id: String) {
    var unlockedPoints = 0
    _achievements.update { list ->
      list.map { achievement ->
        if (achievement.id == id && !achievement.isUnlocked) {
          unlockedPoints += achievement.points
          achievement.copy(isUnlocked = true)
        } else achievement
      }
    }
    if (unlockedPoints > 0) {
      addPoints(unlockedPoints)
    }
  }

  /**
   * Builds a strictly real Cloud Firestore leaderboard from [remotePlayers] plus the
   * current authenticated user's verified local/cloud XP metrics. Zero fake/demo entries.
   */
  fun getLeaderboard(
    period: String = "All-Time",
    remotePlayers: List<RemotePlayerProfile> = emptyList()
  ): List<LeaderboardItem> {
    val currentUser = _userProfile.value
    val today = currentEpochDay()
    val myPeriodPoints = when (period) {
      "Daily" -> _dailyActivities.value.lastOrNull()?.xpEarned ?: 0
      "Weekly" -> _dailyActivities.value.sumOf { it.xpEarned }
      else -> currentUser.totalPoints
    }

    val currentUserRow = LeaderboardItem(
      rank = 1,
      name = "${currentUser.displayName} (You)",
      points = myPeriodPoints,
      streak = currentUser.streakDays,
      challengesCompleted = _gamesPlayedCount.value,
      isCurrentUser = true,
      badgeTitle = currentUser.levelTitle
    )

    val otherRows = remotePlayers
      .filter { it.userId != currentUser.id && it.id != currentUser.id }
      .map { remote ->
        val remotePoints = when (period) {
          "Daily" -> if (remote.lastXpEpochDay == today) remote.dailyXp.toInt() else 0
          "Weekly" -> remote.weeklyXp.toInt()
          else -> remote.totalPoints.toInt()
        }
        LeaderboardItem(
          rank = 0,
          name = remote.displayName.ifBlank { remote.gamerTag },
          points = remotePoints,
          streak = remote.streakDays.toInt(),
          challengesCompleted = remote.gamesPlayedCount.toInt(),
          isCurrentUser = false,
          badgeTitle = remote.playerTitle
        )
      }

    return (listOf(currentUserRow) + otherRows)
      .sortedByDescending { it.points }
      .mapIndexed { index, item -> item.copy(rank = index + 1) }
  }

  fun resetAndWipeAllUserData() {
    val today = currentEpochDay()
    _userProfile.update { current ->
      UserProfile(
        id = current.id,
        displayName = "Advocate",
        email = current.email,
        goal = "Judicial Services & High Court Practice",
        totalPoints = 0,
        level = 1,
        streakDays = 0,
        hearts = 5,
        gems = 100,
        isPro = false,
        avatarEmoji = "👩‍⚖️",
        avatarUri = "",
        lastActiveEpochDay = today,
        lastScratchEpochDay = 0L
      )
    }
    _completedQuestionIds.value = emptySet()
    _totalAnswersAttempted.value = 0
    _totalAnswersCorrect.value = 0
    _mistakes.value = emptyList()
    _categoryStats.value = emptyMap()
    _gemTransactions.value = emptyList()
    _questionHistory.value = emptyList()
    _habitHistory.value = emptyList()
    _highestScorePercent.value = 0
    _gamesPlayedCount.value = 0
    _dailyActivities.value = buildRolling7DayWindow(emptyList(), today)
    _habits.value = LegalDataSeed.defaultHabits.map { it.copy(isCompleted = false, streakDays = 0) }
    _challenges.value = LegalDataSeed.defaultChallenges.map { it.copy(isCompleted = false) }
    _achievements.value = LegalDataSeed.defaultAchievements.map { it.copy(isUnlocked = false) }
    _dailyQuests.value = LegalDataSeed.defaultDailyQuests.map { it.copy(currentProgress = 0, isClaimed = false) }
    _learningUnits.value = normalizeLearningUnits(defaultUnits)
    syncPlayableLessonIds()
    awardedHabitXpTodayKeys.clear()
  }

  fun addGems(amount: Int, reason: String = "Study Reward") {
    if (amount == 0) return
    var nextBalance = 0
    _userProfile.update {
      nextBalance = (it.gems + amount).coerceAtLeast(0)
      it.copy(gems = nextBalance)
    }
    val tx = GemTransaction(
      id = "gem_${System.currentTimeMillis()}_${_gemTransactions.value.size}",
      amountDelta = amount,
      balanceAfter = nextBalance,
      reason = reason
    )
    _gemTransactions.update { (listOf(tx) + it).take(100) }
  }

  fun refillHearts() {
    _userProfile.update { it.copy(hearts = it.maxHearts, lastHeartUpdateMs = System.currentTimeMillis()) }
  }

  fun practiceToRefillHeart() {
    _userProfile.update {
      it.copy(
        hearts = minOf(it.maxHearts, it.hearts + 1),
        lastHeartUpdateMs = System.currentTimeMillis()
      )
    }
  }

  fun purchaseGemShopItem(itemId: String): Boolean {
    val item = _gemShopItems.value.find { it.id == itemId } ?: return false
    if (itemId == "item_double_xp" && _userProfile.value.hasDoubleXp) return false
    val currentGems = _userProfile.value.gems
    if (currentGems < item.gemCost) return false

    addGems(-item.gemCost, reason = "Redeemed: ${item.title}")

    when (itemId) {
      "item_refill_hearts" -> refillHearts()
      "item_streak_freeze" -> _userProfile.update { it.copy(streakFreezeCount = it.streakFreezeCount + 1) }
      "item_double_xp" -> _userProfile.update { it.copy(hasDoubleXp = true) }
      "item_gold_robes" -> unlockAchievement("ach_bar_ace")
      "item_bonus_scratch" -> {
        // Scratch card reset & fresh questions are dealt by LegalViewModel upon true return
      }
    }
    return true
  }

  fun claimDailyQuest(questId: String) {
    _dailyQuests.update { list ->
      list.map { quest ->
        if (quest.id == questId && quest.isCompleted && !quest.isClaimed) {
          addGems(quest.gemReward, reason = "Daily Quest: ${quest.title}")
          quest.copy(isClaimed = true)
        } else quest
      }
    }
  }

  fun completeLessonNode(nodeId: String) {
    val currentUnits = _learningUnits.value
    val completedUnit = currentUnits.firstOrNull { unit -> unit.lessons.any { it.id == nodeId } } ?: return
    val track = completedUnit.track

    val nextNodeId: String? = if (track == PathTrack.DOCKET) {
      null
    } else {
      val playableIds = playableLessonIdsFor(currentUnits, _questions.value)
      val trackLessons = currentUnits
        .filter { it.track == track }
        .flatMap { it.lessons }
      val completedIndex = trackLessons.indexOfFirst { it.id == nodeId }
      if (completedIndex != -1) {
        trackLessons
          .drop(completedIndex + 1)
          .firstOrNull { it.id in playableIds }
          ?.id
      } else null
    }

    _learningUnits.update { units ->
      val updated = units.map { unit ->
        if (unit.track != track) {
          unit
        } else {
          unit.copy(
            lessons = unit.lessons.map { lesson ->
              when (lesson.id) {
                nodeId -> lesson.copy(
                  isCompleted = true,
                  isCurrentActive = false,
                  isLocked = false,
                  crowns = minOf(lesson.maxCrowns, lesson.crowns + 1)
                )
                nextNodeId -> lesson.copy(
                  isLocked = false,
                  isCurrentActive = track != PathTrack.DOCKET && !lesson.isCompleted
                )
                else -> lesson
              }
            }
          )
        }
      }
      normalizeLearningUnits(updated, preferredActiveIdByTrack = nextNodeId?.let { mapOf(track to it) } ?: emptyMap())
    }
    syncPlayableLessonIds()
    addPoints(15)
    addGems(10, reason = "Unit Node Completed")
    recordTodayActivity(xpDelta = 15)
  }

  private fun normalizeLearningUnits(
    units: List<LegalLearningUnit>,
    preferredActiveIdByTrack: Map<PathTrack, String> = emptyMap(),
    questions: List<LegalQuestion> = _questions.value
  ): List<LegalLearningUnit> {
    if (units.isEmpty()) return emptyList()
    val playableIds = playableLessonIdsFor(units, questions)
    val activeNodeIdByTrack = mutableMapOf<PathTrack, String?>()
    val unlockByPreviousCompletedIds = mutableSetOf<String>()
    val firstPlayableInUnitIds = mutableSetOf<String>()

    listOf(PathTrack.CHAMBERS, PathTrack.KNOW_YOUR_LAW).forEach { track ->
      val trackUnits = units.filter { it.track == track }
      trackUnits.forEach { unit ->
        unit.lessons.firstOrNull { it.id in playableIds }?.let { firstPlayableInUnitIds.add(it.id) }
      }
      val trackLessons = trackUnits.flatMap { it.lessons }
      val playableTrackLessons = trackLessons.filter { it.id in playableIds }

      playableTrackLessons.forEachIndexed { idx, lesson ->
        if (idx > 0 && playableTrackLessons[idx - 1].isCompleted) {
          unlockByPreviousCompletedIds.add(lesson.id)
        }
      }

      val effectiveTrackLessons = playableTrackLessons.map { lesson ->
        if (lesson.id in firstPlayableInUnitIds || lesson.id in unlockByPreviousCompletedIds) {
          lesson.copy(isLocked = false)
        } else lesson
      }

      val preferred = preferredActiveIdByTrack[track]
        ?.takeIf { id -> effectiveTrackLessons.any { it.id == id && !it.isCompleted && !it.isLocked } }
      val existingActive = effectiveTrackLessons
        .firstOrNull { it.isCurrentActive && !it.isCompleted && !it.isLocked }
        ?.id
      val firstOpenIncomplete = effectiveTrackLessons
        .firstOrNull { !it.isCompleted && !it.isLocked }
        ?.id
      val fallbackAnyIncomplete = effectiveTrackLessons
        .firstOrNull { !it.isCompleted }
        ?.id
      activeNodeIdByTrack[track] = preferred ?: existingActive ?: firstOpenIncomplete ?: fallbackAnyIncomplete
    }

    return units.map { unit ->
      when (unit.track) {
        PathTrack.DOCKET -> unit.copy(
          lessons = unit.lessons.map { lesson ->
            lesson.copy(isLocked = false, isCurrentActive = false)
          }
        )
        PathTrack.KNOW_YOUR_LAW, PathTrack.CHAMBERS -> {
          val activeId = activeNodeIdByTrack[unit.track]
          unit.copy(
            lessons = unit.lessons.mapIndexed { idx, lesson ->
              val isPlayable = lesson.id in playableIds
              if (!isPlayable) {
                lesson.copy(
                  isLocked = if (idx == 0) false else lesson.isLocked,
                  isCurrentActive = false
                )
              } else {
                val forceUnlocked =
                  idx == 0 ||
                    lesson.id in firstPlayableInUnitIds ||
                    lesson.id in unlockByPreviousCompletedIds ||
                    lesson.id == activeId ||
                    lesson.isCompleted
                lesson.copy(
                  isLocked = if (forceUnlocked) false else lesson.isLocked,
                  isCurrentActive = lesson.id == activeId
                )
              }
            }
          )
        }
      }
    }
  }

  fun restoreFromDatabase(
    profile: UserProfile,
    attempted: Int,
    correct: Int,
    completedIds: Set<String>,
    habits: List<DailyHabit>,
    mistakes: List<MistakeItem>,
    activities: List<DailyActivity>,
    categoryStats: Map<LegalCategory, CategoryPerformance>,
    achievements: List<Achievement>,
    quests: List<DailyQuest>,
    units: List<LegalLearningUnit>,
    challenges: List<ProductivityChallenge>,
    habitHistory: List<Pair<String, Long>> = emptyList(),
    gemTransactions: List<GemTransaction> = emptyList(),
    questionHistory: List<QuestionHistoryItem> = emptyList(),
    cachedQuestions: List<LegalQuestion> = emptyList()
  ) {
    mergeRemoteQuestions(cachedQuestions)
    _userProfile.value = profile
    _totalAnswersAttempted.value = attempted
    _totalAnswersCorrect.value = correct
    _completedQuestionIds.value = completedIds
    _habitHistory.value = habitHistory
    if (habits.isNotEmpty()) _habits.value = habits
    _mistakes.value = mistakes
    _dailyActivities.value = buildRolling7DayWindow(activities)
    _categoryStats.value = categoryStats
    _gemTransactions.value = gemTransactions
    _questionHistory.value = questionHistory
    if (achievements.isNotEmpty()) _achievements.value = achievements
    if (quests.isNotEmpty()) _dailyQuests.value = quests
    if (units.isNotEmpty()) _learningUnits.value = normalizeLearningUnits(units)
    syncPlayableLessonIds()
    if (challenges.isNotEmpty()) _challenges.value = challenges
    val today = currentEpochDay()
    awardedHabitXpTodayKeys.clear()
    habitHistory.filter { it.second == today }.forEach { (habitId, day) ->
      awardedHabitXpTodayKeys.add("${habitId}_${day}")
    }
  }

  companion object {
    fun questionsForLesson(
      node: LessonNode,
      allQuestions: List<LegalQuestion>
    ): List<LegalQuestion> {
      if (allQuestions.isEmpty()) return emptyList()
      val explicitTag = node.topicTag?.takeIf { it.isNotBlank() }
      return if (explicitTag != null) {
        allQuestions.filter { it.topicTag == explicitTag }
      } else {
        val byIdTag = allQuestions.filter { it.topicTag == node.id }
        byIdTag.ifEmpty { allQuestions.filter { it.category == node.category } }
      }
    }

    fun playableLessonIdsFor(
      units: List<LegalLearningUnit>,
      allQuestions: List<LegalQuestion>
    ): Set<String> {
      if (units.isEmpty() || allQuestions.isEmpty()) return emptySet()
      return units
        .flatMap { it.lessons }
        .filter { questionsForLesson(it, allQuestions).isNotEmpty() }
        .map { it.id }
        .toSet()
    }
  }
}
