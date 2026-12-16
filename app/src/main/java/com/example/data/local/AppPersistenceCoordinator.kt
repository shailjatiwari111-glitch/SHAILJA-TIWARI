package com.example.data.local

import com.example.data.datasource.LegalDataSeed
import com.example.data.model.AppNotification
import com.example.data.model.CategoryPerformance
import com.example.data.model.ChallengeStatus
import com.example.data.model.ConnectedAccount
import com.example.data.model.DailyActivity
import com.example.data.model.DailyHabit
import com.example.data.model.Difficulty
import com.example.data.model.FriendlyChallenge
import com.example.data.model.FriendshipStatus
import com.example.data.model.GamerPrivacySettings
import com.example.data.model.GemTransaction
import com.example.data.model.HabitTimeSlot
import com.example.data.model.LegalCategory
import com.example.data.model.LegalLearningUnit
import com.example.data.model.LegalQuestion
import com.example.data.model.MistakeItem
import com.example.data.model.NotificationPreferences
import com.example.data.model.NotificationType
import com.example.data.model.Player
import com.example.data.model.PostComment
import com.example.data.model.PostType
import com.example.data.model.ProfileVisibility
import com.example.data.model.QuestionHistoryItem
import com.example.data.model.ScratchCard
import com.example.data.model.SocialPlatform
import com.example.data.model.SocialPost
import com.example.data.model.UserProfile
import com.example.data.repository.LegalRepository
import com.example.data.repository.SocialRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Coordinates durable SQLite persistence between Room [MsAttorneyDao] v2 and repositories,
 * plus full GDPR/DPDP JSON data export.
 */
class AppPersistenceCoordinator(
  private val dao: MsAttorneyDao
) {

  suspend fun loadOrSeedAll(
    legalRepo: LegalRepository,
    socialRepo: SocialRepository,
    currentScratchCards: List<ScratchCard>
  ): List<ScratchCard> = withContext(Dispatchers.IO) {
    val cachedRemoteQuestions = dao.getAllCachedQuestions().mapNotNull { entity ->
      val cat = runCatching { LegalCategory.valueOf(entity.categoryName) }.getOrNull() ?: return@mapNotNull null
      val options = decodeStringArrayJson(entity.optionsJson)
      if (options.size < 2) return@mapNotNull null
      LegalQuestion(
        id = entity.id,
        category = cat,
        questionText = entity.questionText,
        options = options,
        correctAnswerIndex = entity.correctAnswerIndex.coerceIn(0, options.lastIndex),
        explanation = entity.explanation,
        legalSource = entity.legalSource,
        difficulty = runCatching { Difficulty.valueOf(entity.difficultyName) }.getOrDefault(Difficulty.MEDIUM),
        hint = entity.hint,
        verifiedDate = entity.verifiedDate
      )
    }
    legalRepo.mergeRemoteQuestions(cachedRemoteQuestions)

    val storedProfile = dao.getProfile()
    if (storedProfile == null) {
      saveAll(legalRepo, socialRepo, currentScratchCards)
      return@withContext currentScratchCards
    }

    val currentActiveUid = legalRepo.userProfile.value.id.takeIf { it != "current_user" } ?: "current_user"
    val restoredProfile = UserProfile(
      id = currentActiveUid,
      displayName = PasswordHasher.sanitizeText(storedProfile.displayName, PasswordHasher.MAX_DISPLAY_NAME_LENGTH),
      email = PasswordHasher.sanitizeText(storedProfile.email, PasswordHasher.MAX_EMAIL_LENGTH),
      goal = PasswordHasher.sanitizeText(storedProfile.goal, PasswordHasher.MAX_SHORT_TEXT_LENGTH),
      totalPoints = storedProfile.totalPoints,
      level = storedProfile.level,
      streakDays = storedProfile.streakDays,
      hearts = storedProfile.hearts,
      maxHearts = storedProfile.maxHearts,
      gems = storedProfile.gems,
      currentLeague = storedProfile.currentLeague,
      streakFreezeCount = storedProfile.streakFreezeCount,
      hasDoubleXp = storedProfile.hasDoubleXp,
      isGuest = storedProfile.isGuest,
      isPro = false,
      avatarEmoji = PasswordHasher.sanitizeAvatarEmoji(storedProfile.avatarEmoji),
      avatarUri = storedProfile.avatarUri,
      lastHeartUpdateMs = storedProfile.lastHeartUpdateMs,
      lastActiveEpochDay = storedProfile.lastActiveEpochDay,
      lastScratchEpochDay = storedProfile.lastScratchEpochDay
    )

    val completedIds = storedProfile.completedQuestionIdsCsv
      .split(",")
      .map { it.trim() }
      .filter { it.isNotBlank() }
      .toSet()

    val habits = dao.getAllHabits().map { entity ->
      DailyHabit(
        id = entity.id,
        title = entity.title,
        description = entity.description,
        timeSlot = runCatching { HabitTimeSlot.valueOf(entity.timeSlotName) }.getOrDefault(HabitTimeSlot.MORNING),
        isCompleted = entity.isCompleted,
        streakDays = entity.streakDays
      )
    }
    val habitHistory = dao.getAllHabitHistory().map { it.habitId to it.epochDay }

    val questionsById = legalRepo.questions.value.associateBy { it.id }
    val mistakes = dao.getAllMistakes().mapNotNull { entity ->
      val q = questionsById[entity.questionId] ?: return@mapNotNull null
      MistakeItem(
        question = q,
        wrongAnswerIndex = entity.wrongAnswerIndex,
        missedCount = entity.missedCount,
        lastAttemptTimestamp = entity.lastAttemptTimestamp,
        isMastered = entity.isMastered,
        easeFactor = entity.easeFactor,
        intervalDays = entity.intervalDays,
        repetitions = entity.repetitions,
        nextReviewEpochDay = entity.nextReviewEpochDay,
        consecutiveCorrect = entity.consecutiveCorrect
      )
    }

    val activities = dao.getAllDailyActivity().map { entity ->
      DailyActivity(
        epochDay = entity.epochDay,
        dayLabel = "",
        xpEarned = entity.xpEarned,
        questionsAnswered = entity.questionsAnswered,
        habitsCompleted = entity.habitsCompleted
      )
    }

    val catStats = dao.getAllCategoryStats().mapNotNull { entity ->
      val cat = runCatching { LegalCategory.valueOf(entity.categoryName) }.getOrNull() ?: return@mapNotNull null
      cat to CategoryPerformance(cat, entity.attemptedCount, entity.correctCount)
    }.toMap()

    val gemTransactions = dao.getAllGemTransactions().map { entity ->
      GemTransaction(
        id = entity.id,
        amountDelta = entity.amountDelta,
        balanceAfter = entity.balanceAfter,
        reason = entity.reason,
        createdAtMs = entity.createdAtMs
      )
    }

    val questionHistory = dao.getAllQuestionHistory().map { entity ->
      QuestionHistoryItem(
        id = entity.id,
        questionId = entity.questionId,
        categoryName = entity.categoryName,
        isCorrect = entity.isCorrect,
        modeLabel = entity.modeLabel,
        answeredAtMs = entity.answeredAtMs
      )
    }

    val achStateById = dao.getAllAchievements().associateBy { it.id }
    val achievements = LegalDataSeed.defaultAchievements.map { base ->
      achStateById[base.id]?.let { base.copy(isUnlocked = it.isUnlocked) } ?: base
    }

    val questStateById = dao.getAllDailyQuests().associateBy { it.id }
    val quests = LegalDataSeed.defaultDailyQuests.map { base ->
      questStateById[base.id]?.let {
        base.copy(currentProgress = it.currentProgress, isClaimed = it.isClaimed)
      } ?: base
    }

    val nodeStateById = dao.getAllLessonNodes().associateBy { it.id }
    val units: List<LegalLearningUnit> = LegalDataSeed.defaultLearningUnits.map { unit ->
      unit.copy(
        lessons = unit.lessons.map { node ->
          nodeStateById[node.id]?.let { saved ->
            node.copy(
              crowns = saved.crowns,
              isCompleted = saved.isCompleted,
              isCurrentActive = saved.isCurrentActive,
              isLocked = saved.isLocked
            )
          } ?: node
        }
      )
    }

    val chalStateById = dao.getAllProductivityChallenges().associateBy { it.id }
    val prodChallenges = LegalDataSeed.defaultChallenges.map { base ->
      chalStateById[base.id]?.let { base.copy(isCompleted = it.isCompleted) } ?: base
    }

    legalRepo.restoreFromDatabase(
      profile = restoredProfile,
      attempted = storedProfile.totalAttempted,
      correct = storedProfile.totalCorrect,
      completedIds = completedIds,
      habits = habits,
      mistakes = mistakes,
      activities = activities,
      categoryStats = catStats,
      achievements = achievements,
      quests = quests,
      units = units,
      challenges = prodChallenges,
      habitHistory = habitHistory,
      gemTransactions = gemTransactions,
      questionHistory = questionHistory,
      cachedQuestions = cachedRemoteQuestions
    )

    // Restore Social Hub
    val players = dao.getAllPlayers().map { entity ->
      Player(
        id = entity.id,
        username = entity.username,
        gamerTag = entity.gamerTag,
        avatarEmoji = entity.avatarEmoji,
        bio = entity.bio,
        playerLevel = entity.playerLevel,
        playerTitle = entity.playerTitle,
        totalPoints = entity.totalPoints,
        streakDays = entity.streakDays,
        highestScore = entity.highestScore,
        gamesPlayedCount = entity.gamesPlayedCount,
        gamingInterests = entity.interestsCsv.split("|").filter { it.isNotBlank() },
        mutualFriendsCount = entity.mutualFriendsCount,
        friendshipStatus = runCatching { FriendshipStatus.valueOf(entity.friendshipStatusName) }.getOrDefault(FriendshipStatus.NONE),
        isFollowing = entity.isFollowing,
        isBlocked = entity.isBlocked,
        isOnline = entity.isOnline,
        leagueRank = entity.leagueRank
      )
    }

    val posts = dao.getAllSocialPosts().map { entity ->
      SocialPost(
        id = entity.id,
        authorId = entity.authorId,
        authorName = entity.authorName,
        authorGamerTag = entity.authorGamerTag,
        authorAvatar = entity.authorAvatar,
        authorTitle = entity.authorTitle,
        postType = runCatching { PostType.valueOf(entity.postTypeName) }.getOrDefault(PostType.ACHIEVEMENT),
        content = entity.content,
        highlightStat = entity.highlightStat,
        timestamp = entity.timestamp,
        likesCount = entity.likesCount,
        isLikedByMe = entity.isLikedByMe,
        comments = decodeCommentsJson(entity.commentsJson),
        targetPlatform = entity.targetPlatformName?.let { runCatching { SocialPlatform.valueOf(it) }.getOrNull() },
        isFlagged = entity.isFlagged
      )
    }

    val friendlyChallenges = dao.getAllFriendlyChallenges().map { entity ->
      FriendlyChallenge(
        id = entity.id,
        challengerId = entity.challengerId,
        challengerName = entity.challengerName,
        challengerAvatar = entity.challengerAvatar,
        challengeeId = entity.challengeeId,
        challengeeName = entity.challengeeName,
        challengeeAvatar = entity.challengeeAvatar,
        gameCategory = entity.gameCategory,
        targetQuestions = entity.targetQuestions,
        challengerScore = entity.challengerScore,
        challengeeScore = entity.challengeeScore,
        status = runCatching { ChallengeStatus.valueOf(entity.statusName) }.getOrDefault(ChallengeStatus.PENDING),
        expiresAt = entity.expiresAt,
        winnerName = entity.winnerName
      )
    }

    val connectedAccounts = dao.getAllConnectedAccounts().mapNotNull { entity ->
      val plat = runCatching { SocialPlatform.valueOf(entity.platformName) }.getOrNull() ?: return@mapNotNull null
      ConnectedAccount(
        platform = plat,
        isConnected = entity.isConnected,
        handle = entity.handle,
        connectedAt = entity.connectedAt,
        autoShareMilestones = entity.autoShareMilestones
      )
    }

    val notifications = dao.getAllNotifications().map { entity ->
      AppNotification(
        id = entity.id,
        type = runCatching { NotificationType.valueOf(entity.typeName) }.getOrDefault(NotificationType.WEEKLY_LEAGUE),
        title = entity.title,
        message = entity.message,
        timestamp = entity.timestamp,
        isRead = entity.isRead,
        senderPlayerId = entity.senderPlayerId
      )
    }

    val settings = dao.getAppSettings()
    val privacy = if (settings != null) {
      GamerPrivacySettings(
        visibility = runCatching { ProfileVisibility.valueOf(settings.visibilityName) }.getOrDefault(ProfileVisibility.PUBLIC),
        showOnlineStatus = settings.showOnlineStatus,
        allowFriendlyChallenges = settings.allowFriendlyChallenges,
        showInSuggestedPlayers = settings.showInSuggestedPlayers,
        allowTaggingInPosts = settings.allowTaggingInPosts
      )
    } else GamerPrivacySettings()

    val notifPrefs = if (settings != null) {
      NotificationPreferences(
        friendRequests = settings.prefFriendRequests,
        challengeInvites = settings.prefChallengeInvites,
        feedInteractions = settings.prefFeedInteractions,
        weeklyLeagueResults = settings.prefWeeklyLeagueResults,
        dailyReminderEnabled = settings.dailyReminderEnabled,
        reminderHour = settings.reminderHour,
        reminderMinute = settings.reminderMinute
      )
    } else NotificationPreferences()

    socialRepo.restoreFromDatabase(
      gamerTag = PasswordHasher.sanitizeGamerTag(storedProfile.gamerTag),
      bio = PasswordHasher.sanitizeText(storedProfile.bio, PasswordHasher.MAX_BIO_LENGTH),
      interests = storedProfile.interestsCsv.split("|").map { PasswordHasher.sanitizeText(it, 40) }.filter { it.isNotBlank() },
      players = players,
      posts = posts,
      challenges = friendlyChallenges,
      connectedAccounts = connectedAccounts,
      notifications = notifications,
      privacySettings = privacy,
      notificationPreferences = notifPrefs
    )

    // Restore scratch cards
    val savedCardsById = dao.getAllScratchCards().associateBy { it.cardId }
    if (savedCardsById.isEmpty()) {
      currentScratchCards
    } else {
      currentScratchCards.map { card ->
        savedCardsById[card.id]?.let { saved ->
          val q = questionsById[saved.questionId] ?: card.question
          ScratchCard.fromQuestion(
            slotId = card.id,
            question = q,
            isScratched = saved.isScratched,
            scratchProgress = if (saved.isScratched) 100f else 0f,
            isAnswered = saved.isAnswered,
            selectedAnswerIndex = saved.selectedAnswerIndex,
            isCorrect = saved.isCorrect,
            bonusPoints = card.bonusPoints
          )
        } ?: card
      }
    }
  }

  suspend fun saveAll(
    legalRepo: LegalRepository,
    socialRepo: SocialRepository,
    scratchCards: List<ScratchCard>
  ) = withContext(Dispatchers.IO) {
    val profile = legalRepo.userProfile.value
    dao.upsertProfile(
      UserProfileEntity(
        id = "current_user",
        displayName = PasswordHasher.sanitizeText(profile.displayName, PasswordHasher.MAX_DISPLAY_NAME_LENGTH),
        email = PasswordHasher.sanitizeText(profile.email, PasswordHasher.MAX_EMAIL_LENGTH),
        goal = PasswordHasher.sanitizeText(profile.goal, PasswordHasher.MAX_SHORT_TEXT_LENGTH),
        totalPoints = profile.totalPoints,
        level = profile.level,
        streakDays = profile.streakDays,
        hearts = profile.hearts,
        maxHearts = profile.maxHearts,
        gems = profile.gems,
        currentLeague = profile.currentLeague,
        streakFreezeCount = profile.streakFreezeCount,
        hasDoubleXp = profile.hasDoubleXp,
        isGuest = profile.isGuest,
        lastHeartUpdateMs = profile.lastHeartUpdateMs,
        lastActiveEpochDay = profile.lastActiveEpochDay,
        totalAttempted = legalRepo.totalAnswersAttempted.value,
        totalCorrect = legalRepo.totalAnswersCorrect.value,
        completedQuestionIdsCsv = legalRepo.completedQuestionIds.value.joinToString(","),
        avatarEmoji = PasswordHasher.sanitizeAvatarEmoji(profile.avatarEmoji),
        gamerTag = PasswordHasher.sanitizeGamerTag(socialRepo.currentUserGamerTag.value),
        bio = PasswordHasher.sanitizeText(socialRepo.currentUserBio.value, PasswordHasher.MAX_BIO_LENGTH),
        interestsCsv = socialRepo.currentUserInterests.value.joinToString("|"),
        avatarUri = profile.avatarUri,
        lastScratchEpochDay = profile.lastScratchEpochDay
      )
    )

    dao.replaceHabits(
      legalRepo.habits.value.map {
        HabitEntity(it.id, it.title, it.description, it.timeSlot.name, it.isCompleted, it.streakDays)
      }
    )

    dao.replaceHabitHistory(
      legalRepo.habitHistory.value.map { (habitId, epochDay) ->
        HabitHistoryEntity(id = "${habitId}_${epochDay}", habitId = habitId, epochDay = epochDay)
      }
    )

    dao.replaceMistakes(
      legalRepo.mistakes.value.map {
        MistakeEntity(
          questionId = it.question.id,
          wrongAnswerIndex = it.wrongAnswerIndex,
          missedCount = it.missedCount,
          lastAttemptTimestamp = it.lastAttemptTimestamp,
          isMastered = it.isMastered,
          easeFactor = it.easeFactor,
          intervalDays = it.intervalDays,
          repetitions = it.repetitions,
          nextReviewEpochDay = it.nextReviewEpochDay,
          consecutiveCorrect = it.consecutiveCorrect
        )
      }
    )

    dao.upsertAllDailyActivity(
      legalRepo.dailyActivities.value.map {
        DailyActivityEntity(it.epochDay, it.xpEarned, it.questionsAnswered, it.habitsCompleted)
      }
    )

    dao.upsertCategoryStats(
      legalRepo.categoryStats.value.values.map {
        CategoryStatEntity(it.category.name, it.attempted, it.correct)
      }
    )

    dao.upsertGemTransactions(
      legalRepo.gemTransactions.value.map {
        GemTransactionEntity(it.id, it.amountDelta, it.balanceAfter, it.reason, it.createdAtMs)
      }
    )

    dao.upsertQuestionHistory(
      legalRepo.questionHistory.value.map {
        QuestionHistoryEntity(it.id, it.questionId, it.categoryName, it.isCorrect, it.modeLabel, it.answeredAtMs)
      }
    )

    val seedIds = LegalDataSeed.questions.map { it.id }.toSet()
    val extraQuestions = legalRepo.questions.value.filterNot { it.id in seedIds }
    if (extraQuestions.isNotEmpty()) {
      dao.upsertCachedQuestions(
        extraQuestions.map { q ->
          CachedQuestionEntity(
            id = q.id,
            categoryName = q.category.name,
            questionText = q.questionText,
            optionsJson = JSONArray(q.options).toString(),
            correctAnswerIndex = q.correctAnswerIndex,
            explanation = q.explanation,
            legalSource = q.legalSource,
            difficultyName = q.difficulty.name,
            hint = q.hint,
            verifiedDate = q.verifiedDate
          )
        }
      )
    }

    dao.upsertAchievements(
      legalRepo.achievements.value.map { AchievementEntity(it.id, it.isUnlocked) }
    )

    dao.upsertDailyQuests(
      legalRepo.dailyQuests.value.map { DailyQuestEntity(it.id, it.currentProgress, it.isClaimed) }
    )

    dao.upsertLessonNodes(
      legalRepo.learningUnits.value.flatMap { it.lessons }.map {
        LessonNodeEntity(it.id, it.crowns, it.isCompleted, it.isCurrentActive, it.isLocked)
      }
    )

    dao.upsertProductivityChallenges(
      legalRepo.challenges.value.map { ProductivityChallengeEntity(it.id, it.isCompleted) }
    )

    dao.upsertScratchCards(
      scratchCards.map {
        ScratchCardStateEntity(it.id, it.question.id, it.isScratched, it.isAnswered, it.selectedAnswerIndex, it.isCorrect)
      }
    )

    dao.upsertPlayers(
      socialRepo.players.value.map {
        PlayerEntity(
          id = it.id,
          username = it.username,
          gamerTag = it.gamerTag,
          avatarEmoji = it.avatarEmoji,
          bio = it.bio,
          playerLevel = it.playerLevel,
          playerTitle = it.playerTitle,
          totalPoints = it.totalPoints,
          streakDays = it.streakDays,
          highestScore = it.highestScore,
          gamesPlayedCount = it.gamesPlayedCount,
          interestsCsv = it.gamingInterests.joinToString("|"),
          mutualFriendsCount = it.mutualFriendsCount,
          friendshipStatusName = it.friendshipStatus.name,
          isFollowing = it.isFollowing,
          isBlocked = it.isBlocked,
          isOnline = it.isOnline,
          leagueRank = it.leagueRank
        )
      }
    )

    val baseOrder = System.currentTimeMillis()
    dao.replaceSocialPosts(
      socialRepo.socialPosts.value.mapIndexed { index, post ->
        SocialPostEntity(
          id = post.id,
          authorId = post.authorId,
          authorName = post.authorName,
          authorGamerTag = post.authorGamerTag,
          authorAvatar = post.authorAvatar,
          authorTitle = post.authorTitle,
          postTypeName = post.postType.name,
          content = post.content,
          highlightStat = post.highlightStat,
          timestamp = post.timestamp,
          likesCount = post.likesCount,
          isLikedByMe = post.isLikedByMe,
          commentsJson = encodeCommentsJson(post.comments),
          targetPlatformName = post.targetPlatform?.name,
          isFlagged = post.isFlagged,
          createdOrderMs = baseOrder - index
        )
      }
    )

    dao.replaceFriendlyChallenges(
      socialRepo.challenges.value.mapIndexed { index, ch ->
        FriendlyChallengeEntity(
          id = ch.id,
          challengerId = ch.challengerId,
          challengerName = ch.challengerName,
          challengerAvatar = ch.challengerAvatar,
          challengeeId = ch.challengeeId,
          challengeeName = ch.challengeeName,
          challengeeAvatar = ch.challengeeAvatar,
          gameCategory = ch.gameCategory,
          targetQuestions = ch.targetQuestions,
          challengerScore = ch.challengerScore,
          challengeeScore = ch.challengeeScore,
          statusName = ch.status.name,
          expiresAt = ch.expiresAt,
          winnerName = ch.winnerName,
          createdAtMs = baseOrder - index
        )
      }
    )

    dao.upsertConnectedAccounts(
      socialRepo.connectedAccounts.value.map {
        ConnectedAccountEntity(it.platform.name, it.isConnected, it.handle, it.connectedAt, it.autoShareMilestones)
      }
    )

    dao.replaceNotifications(
      socialRepo.notifications.value.mapIndexed { index, notif ->
        NotificationEntity(
          id = notif.id,
          typeName = notif.type.name,
          title = notif.title,
          message = notif.message,
          timestamp = notif.timestamp,
          isRead = notif.isRead,
          senderPlayerId = notif.senderPlayerId,
          createdAtMs = baseOrder - index
        )
      }
    )

    val privacy = socialRepo.privacySettings.value
    val prefs = socialRepo.notificationPreferences.value
    dao.upsertAppSettings(
      AppSettingsEntity(
        id = 1,
        visibilityName = privacy.visibility.name,
        showOnlineStatus = privacy.showOnlineStatus,
        allowFriendlyChallenges = privacy.allowFriendlyChallenges,
        showInSuggestedPlayers = privacy.showInSuggestedPlayers,
        allowTaggingInPosts = privacy.allowTaggingInPosts,
        prefFriendRequests = prefs.friendRequests,
        prefChallengeInvites = prefs.challengeInvites,
        prefFeedInteractions = prefs.feedInteractions,
        prefWeeklyLeagueResults = prefs.weeklyLeagueResults,
        dailyReminderEnabled = prefs.dailyReminderEnabled,
        reminderHour = prefs.reminderHour,
        reminderMinute = prefs.reminderMinute
      )
    )
  }

  suspend fun exportAllUserDataJson(
    legalRepo: LegalRepository,
    socialRepo: SocialRepository
  ): String = withContext(Dispatchers.IO) {
    val profile = legalRepo.userProfile.value
    val root = JSONObject().apply {
      put("exportedAtMs", System.currentTimeMillis())
      put("app", "Ms. Attorney")
      put(
        "profile",
        JSONObject().apply {
          put("id", profile.id)
          put("displayName", profile.displayName)
          put("email", profile.email)
          put("goal", profile.goal)
          put("gamerTag", socialRepo.currentUserGamerTag.value)
          put("bio", socialRepo.currentUserBio.value)
          put("interests", JSONArray(socialRepo.currentUserInterests.value))
          put("totalPoints", profile.totalPoints)
          put("level", profile.level)
          put("streakDays", profile.streakDays)
          put("gems", profile.gems)
          put("hearts", profile.hearts)
          put("currentLeague", profile.currentLeague)
        }
      )
      put(
        "stats",
        JSONObject().apply {
          put("totalAnswersAttempted", legalRepo.totalAnswersAttempted.value)
          put("totalAnswersCorrect", legalRepo.totalAnswersCorrect.value)
          put("completedQuestionsCount", legalRepo.completedQuestionIds.value.size)
        }
      )
      put(
        "habits",
        JSONArray().apply {
          legalRepo.habits.value.forEach { h ->
            put(
              JSONObject().apply {
                put("title", h.title)
                put("timeSlot", h.timeSlot.name)
                put("streakDays", h.streakDays)
                put("isCompletedToday", h.isCompleted)
              }
            )
          }
        }
      )
      put(
        "mistakes",
        JSONArray().apply {
          legalRepo.mistakes.value.forEach { m ->
            put(
              JSONObject().apply {
                put("questionId", m.question.id)
                put("category", m.question.category.title)
                put("missedCount", m.missedCount)
                put("isMastered", m.isMastered)
                put("intervalDays", m.intervalDays)
                put("nextReviewEpochDay", m.nextReviewEpochDay)
              }
            )
          }
        }
      )
      put(
        "gemTransactions",
        JSONArray().apply {
          legalRepo.gemTransactions.value.forEach { tx ->
            put(
              JSONObject().apply {
                put("amountDelta", tx.amountDelta)
                put("balanceAfter", tx.balanceAfter)
                put("reason", tx.reason)
                put("createdAtMs", tx.createdAtMs)
              }
            )
          }
        }
      )
      put(
        "questionHistory",
        JSONArray().apply {
          legalRepo.questionHistory.value.forEach { h ->
            put(
              JSONObject().apply {
                put("questionId", h.questionId)
                put("category", h.categoryName)
                put("isCorrect", h.isCorrect)
                put("mode", h.modeLabel)
                put("answeredAtMs", h.answeredAtMs)
              }
            )
          }
        }
      )
    }
    root.toString(2)
  }

  suspend fun wipeAllData() = withContext(Dispatchers.IO) {
    dao.wipeAllUserData()
  }

  private fun decodeStringArrayJson(raw: String): List<String> {
    if (raw.isBlank()) return emptyList()
    return try {
      val arr = JSONArray(raw)
      (0 until arr.length()).map { arr.getString(it) }
    } catch (_: Exception) {
      emptyList()
    }
  }

  private fun encodeCommentsJson(comments: List<PostComment>): String {
    val arr = JSONArray()
    comments.forEach { c ->
      arr.put(
        JSONObject().apply {
          put("id", c.id)
          put("authorName", c.authorName)
          put("authorGamerTag", c.authorGamerTag)
          put("authorAvatar", c.authorAvatar)
          put("text", c.text)
          put("timestamp", c.timestamp)
        }
      )
    }
    return arr.toString()
  }

  private fun decodeCommentsJson(raw: String): List<PostComment> {
    if (raw.isBlank()) return emptyList()
    return try {
      val arr = JSONArray(raw)
      (0 until arr.length()).map { i ->
        val obj = arr.getJSONObject(i)
        PostComment(
          id = obj.getString("id"),
          authorName = obj.getString("authorName"),
          authorGamerTag = obj.optString("authorGamerTag", ""),
          authorAvatar = obj.optString("authorAvatar", "👩‍⚖️"),
          text = obj.getString("text"),
          timestamp = obj.optString("timestamp", "Just now")
        )
      }
    } catch (_: Exception) {
      emptyList()
    }
  }
}
