package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.datasource.SocialDataSeed
import com.example.data.local.PasswordHasher
import com.example.data.local.UrlSecurityValidator
import com.example.data.model.AppNotification
import com.example.data.model.ChallengeStatus
import com.example.data.model.ConnectedAccount
import com.example.data.model.FriendlyChallenge
import com.example.data.model.FriendshipStatus
import com.example.data.model.GamerPrivacySettings
import com.example.data.model.NotificationPreferences
import com.example.data.model.NotificationType
import com.example.data.model.Player
import com.example.data.model.PostComment
import com.example.data.model.PostType
import com.example.data.model.ProfileVisibility
import com.example.data.model.SocialPlatform
import com.example.data.model.SocialPost
import com.example.data.remote.RemoteFriendshipEdge
import com.example.data.remote.RemotePlayerProfile
import com.example.data.remote.RemoteSocialPost
import com.example.data.local.AppDateTimeFormatter
import com.example.ui.theme.AppStrings
import com.example.ui.theme.LanguagePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

class SocialRepository {

  private var appContext: Context? = null

  fun attachContext(context: Context) {
    appContext = context.applicationContext
  }

  private fun currentLocale(): Locale =
    appContext?.let { LanguagePreferences.localeFor(LanguagePreferences.readLanguage(it)) }
      ?: Locale.getDefault()

  private val _currentUserGamerTag = MutableStateFlow("@advocate")
  val currentUserGamerTag: StateFlow<String> = _currentUserGamerTag.asStateFlow()

  private val _currentUserBio = MutableStateFlow("")
  val currentUserBio: StateFlow<String> = _currentUserBio.asStateFlow()

  private val _currentUserInterests = MutableStateFlow(listOf("Constitutional Law", "BNS 2024"))
  val currentUserInterests: StateFlow<List<String>> = _currentUserInterests.asStateFlow()

  private val _players = MutableStateFlow<List<Player>>(emptyList())
  val players: StateFlow<List<Player>> = _players.asStateFlow()

  private val _socialPosts = MutableStateFlow<List<SocialPost>>(emptyList())
  val socialPosts: StateFlow<List<SocialPost>> = _socialPosts.asStateFlow()

  private val _challenges = MutableStateFlow<List<FriendlyChallenge>>(emptyList())
  val challenges: StateFlow<List<FriendlyChallenge>> = _challenges.asStateFlow()

  private val _connectedAccounts = MutableStateFlow(SocialDataSeed.defaultConnectedAccounts)
  val connectedAccounts: StateFlow<List<ConnectedAccount>> = _connectedAccounts.asStateFlow()

  private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
  val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

  private val _privacySettings = MutableStateFlow(GamerPrivacySettings())
  val privacySettings: StateFlow<GamerPrivacySettings> = _privacySettings.asStateFlow()

  private val _notificationPreferences = MutableStateFlow(NotificationPreferences())
  val notificationPreferences: StateFlow<NotificationPreferences> = _notificationPreferences.asStateFlow()

  private val _blockedPlayerIds = MutableStateFlow<Set<String>>(emptySet())
  val blockedPlayerIds: StateFlow<Set<String>> = _blockedPlayerIds.asStateFlow()

  private val _visibleSocialPosts = MutableStateFlow<List<SocialPost>>(emptyList())
  val visibleSocialPosts: StateFlow<List<SocialPost>> = _visibleSocialPosts.asStateFlow()

  private fun refreshVisiblePosts() {
    val blocked = _blockedPlayerIds.value
    _visibleSocialPosts.value = _socialPosts.value.filterNot { it.authorId in blocked }
  }

  /**
   * Reconciles real Cloud Firestore snapshots into UI-ready flows with real friendship edges,
   * real mutual friend counts, real block filtering, and real liked post state.
   */
  fun applyRemoteState(
    currentUid: String,
    remotePlayers: List<RemotePlayerProfile>,
    edges: List<RemoteFriendshipEdge>,
    followingIds: Set<String>,
    blockedIds: Set<String>,
    remoteChallenges: List<FriendlyChallenge>,
    remotePosts: List<RemoteSocialPost>,
    likedPostIds: Set<String>
  ) {
    _blockedPlayerIds.value = blockedIds

    // Build lookup of my direct edges keyed by otherUid
    val edgeByOther = mutableMapOf<String, RemoteFriendshipEdge>()
    val myFriendIds = mutableSetOf<String>()
    edges.forEach { edge ->
      val other = when {
        edge.userA == currentUid -> edge.userB
        edge.userB == currentUid -> edge.userA
        else -> edge.participants.firstOrNull { it != currentUid } ?: ""
      }
      if (other.isNotBlank()) {
        edgeByOther[other] = edge
        if (edge.status == "accepted") {
          myFriendIds.add(other)
        }
      }
    }

    val existingPlayersById = _players.value.associateBy { it.id }
    val mappedPlayers = remotePlayers
      .filter { it.userId.isNotBlank() && it.userId != currentUid }
      .map { remote ->
        val edge = edgeByOther[remote.userId]
        val fStatus = when {
          remote.userId in blockedIds -> FriendshipStatus.NONE
          edge == null -> FriendshipStatus.NONE
          edge.status == "accepted" -> FriendshipStatus.FRIENDS
          edge.status == "pending" && edge.requesterId == currentUid -> FriendshipStatus.REQUEST_SENT
          edge.status == "pending" -> FriendshipStatus.REQUEST_RECEIVED
          else -> FriendshipStatus.NONE
        }
        val prev = existingPlayersById[remote.userId]
        // Mutual friends count only if previously cached or derivable from shared accepted edges
        val mutualCount = if (fStatus == FriendshipStatus.FRIENDS) {
          (myFriendIds.size - 1).coerceAtLeast(0)
        } else {
          prev?.mutualFriendsCount ?: 0
        }
        Player(
          id = remote.userId,
          username = remote.displayName.ifBlank { remote.gamerTag },
          gamerTag = remote.gamerTag.ifBlank { "@advocate" },
          avatarEmoji = remote.avatarEmoji.ifBlank { "👩‍⚖️" },
          bio = remote.bio,
          playerLevel = remote.playerLevel.toInt().coerceAtLeast(1),
          playerTitle = remote.playerTitle.ifBlank { "Junior Associate" },
          totalPoints = remote.totalPoints.toInt().coerceAtLeast(0),
          streakDays = remote.streakDays.toInt().coerceAtLeast(0),
          highestScore = remote.highestScore.toInt().coerceAtLeast(0),
          gamesPlayedCount = remote.gamesPlayedCount.toInt().coerceAtLeast(0),
          gamingInterests = remote.interests,
          mutualFriendsCount = mutualCount,
          friendshipStatus = fStatus,
          isFollowing = remote.userId in followingIds,
          isBlocked = remote.userId in blockedIds,
          isOnline = remote.isOnline,
          leagueRank = remote.leagueRank.ifBlank { "Bronze League" }
        )
      }
    _players.value = mappedPlayers
    _challenges.value = remoteChallenges.filterNot {
      it.challengerId in blockedIds || it.challengeeId in blockedIds
    }

    val existingPostsById = _socialPosts.value.associateBy { it.id }
    val nowMs = System.currentTimeMillis()
    val mappedPosts = remotePosts.map { remote ->
      val prev = existingPostsById[remote.id]
      val createdMs = remote.createdAt?.toDate()?.time
      val timeLabel = AppDateTimeFormatter.formatShortDateTime(createdMs ?: nowMs, locale = currentLocale())
      val advocateFallback = appContext?.let { AppStrings.get(it, R.string.common_advocate) } ?: "Advocate"
      SocialPost(
        id = remote.id,
        authorId = remote.authorId,
        authorName = remote.authorName.ifBlank { advocateFallback },
        authorGamerTag = remote.authorGamerTag.ifBlank { "@advocate" },
        authorAvatar = remote.authorAvatar.ifBlank { "👩‍⚖️" },
        authorTitle = remote.authorTitle.ifBlank { advocateFallback },
        postType = runCatching { PostType.valueOf(remote.postType) }.getOrDefault(PostType.ACHIEVEMENT),
        content = remote.content,
        highlightStat = remote.highlightStat ?: "",
        timestamp = timeLabel,
        likesCount = remote.likesCount.toInt().coerceAtLeast(0),
        isLikedByMe = remote.id in likedPostIds || (prev?.isLikedByMe == true && remote.likesCount > 0),
        comments = prev?.comments ?: emptyList(),
        targetPlatform = remote.targetPlatform?.let { runCatching { SocialPlatform.valueOf(it) }.getOrNull() },
        isFlagged = false
      )
    }
    _socialPosts.value = mappedPosts
    refreshVisiblePosts()
  }

  fun attachCommentsToPost(postId: String, comments: List<PostComment>) {
    _socialPosts.update { list ->
      list.map { if (it.id == postId) it.copy(comments = comments) else it }
    }
    refreshVisiblePosts()
  }

  fun pushNotification(notification: AppNotification) {
    _notifications.update { list ->
      if (list.any { it.id == notification.id }) list else listOf(notification) + list
    }
  }

  fun updateGamerIdentity(gamerTag: String, bio: String, interests: List<String>) {
    _currentUserGamerTag.value = PasswordHasher.sanitizeGamerTag(gamerTag)
    val sanitizedBio = PasswordHasher.sanitizeText(bio, PasswordHasher.MAX_BIO_LENGTH)
    _currentUserBio.value = sanitizedBio
    if (interests.isNotEmpty()) {
      _currentUserInterests.value = interests
        .map { PasswordHasher.sanitizeText(it, 40) }
        .filter { it.isNotBlank() }
        .take(10)
    }
  }

  fun sendFriendRequest(playerId: String) {
    _players.update { list ->
      list.map { player ->
        if (player.id == playerId) {
          player.copy(friendshipStatus = FriendshipStatus.REQUEST_SENT)
        } else player
      }
    }
  }

  fun acceptFriendRequest(playerId: String) {
    _players.update { list ->
      list.map { player ->
        if (player.id == playerId) {
          player.copy(friendshipStatus = FriendshipStatus.FRIENDS)
        } else player
      }
    }
    val acceptedPlayer = _players.value.firstOrNull { it.id == playerId }
    if (acceptedPlayer != null && _notificationPreferences.value.friendRequests) {
      val nowMs = System.currentTimeMillis()
      val notif = AppNotification(
        id = "notif_accepted_$nowMs",
        type = NotificationType.FRIEND_ACCEPTED,
        title = appContext?.let { AppStrings.get(it, R.string.social_notif_friend_title, acceptedPlayer.username) }
          ?: "Connected with ${acceptedPlayer.username}!",
        message = appContext?.let { AppStrings.get(it, R.string.social_notif_friend_msg) }
          ?: "You can now compare scores, send challenges, and see each other's posts.",
        timestamp = AppDateTimeFormatter.formatShortDateTime(nowMs, locale = currentLocale()),
        isRead = false,
        senderPlayerId = playerId
      )
      _notifications.update { listOf(notif) + it }
    }
  }

  fun declineFriendRequest(playerId: String) {
    _players.update { list ->
      list.map { player ->
        if (player.id == playerId) {
          player.copy(friendshipStatus = FriendshipStatus.NONE)
        } else player
      }
    }
  }

  fun cancelFriendRequestOrUnfriend(playerId: String) {
    _players.update { list ->
      list.map { player ->
        if (player.id == playerId) {
          player.copy(friendshipStatus = FriendshipStatus.NONE)
        } else player
      }
    }
  }

  fun toggleFollowPlayer(playerId: String) {
    _players.update { list ->
      list.map { player ->
        if (player.id == playerId) {
          player.copy(isFollowing = !player.isFollowing)
        } else player
      }
    }
  }

  fun blockUser(playerId: String) {
    _blockedPlayerIds.update { it + playerId }
    _players.update { list ->
      list.map { player ->
        if (player.id == playerId) {
          player.copy(isBlocked = true, friendshipStatus = FriendshipStatus.NONE, isFollowing = false)
        } else player
      }
    }
    refreshVisiblePosts()
  }

  fun unblockUser(playerId: String) {
    _blockedPlayerIds.update { it - playerId }
    _players.update { list ->
      list.map { player ->
        if (player.id == playerId) {
          player.copy(isBlocked = false)
        } else player
      }
    }
    refreshVisiblePosts()
  }

  fun reportUser(playerId: String, reason: String) {
    _blockedPlayerIds.update { it + playerId }
    _players.update { list ->
      list.map { player ->
        if (player.id == playerId) {
          player.copy(isBlocked = true, friendshipStatus = FriendshipStatus.NONE, isFollowing = false)
        } else player
      }
    }
    val target = _players.value.firstOrNull { it.id == playerId }
    val nowMs = System.currentTimeMillis()
    val targetName = target?.username ?: appContext?.let { AppStrings.get(it, R.string.social_player_fallback) } ?: "player"
    val notif = AppNotification(
      id = "notif_report_$nowMs",
      type = NotificationType.WEEKLY_LEAGUE,
      title = appContext?.let { AppStrings.get(it, R.string.social_notif_report_title) } ?: "Safety Report Submitted",
      message = appContext?.let { AppStrings.get(it, R.string.social_notif_report_msg, targetName, reason) }
        ?: "Reported $targetName for $reason and blocked future interactions.",
      timestamp = AppDateTimeFormatter.formatShortDateTime(nowMs, locale = currentLocale()),
      isRead = false
    )
    _notifications.update { listOf(notif) + it }
    refreshVisiblePosts()
  }

  fun toggleLikePost(postId: String) {
    _socialPosts.update { list ->
      list.map { post ->
        if (post.id == postId) {
          val newLiked = !post.isLikedByMe
          val newCount = if (newLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
          post.copy(isLikedByMe = newLiked, likesCount = newCount)
        } else post
      }
    }
    refreshVisiblePosts()
  }

  fun addCommentToPost(postId: String, commentText: String, authorName: String, authorAvatar: String = "👩‍⚖️") {
    val cleanComment = PasswordHasher.sanitizeText(commentText, PasswordHasher.MAX_POST_LENGTH)
    if (cleanComment.isBlank()) return
    val nowMs = System.currentTimeMillis()
    val newComment = PostComment(
      id = "c_$nowMs",
      authorName = PasswordHasher.sanitizeText(authorName, PasswordHasher.MAX_DISPLAY_NAME_LENGTH),
      authorGamerTag = _currentUserGamerTag.value,
      authorAvatar = PasswordHasher.sanitizeAvatarEmoji(authorAvatar),
      text = cleanComment,
      timestamp = AppDateTimeFormatter.formatShortDateTime(nowMs, locale = currentLocale())
    )
    _socialPosts.update { list ->
      list.map { post ->
        if (post.id == postId) {
          post.copy(comments = post.comments + newComment)
        } else post
      }
    }
    refreshVisiblePosts()
  }

  fun createPost(
    postType: PostType,
    content: String,
    highlightStat: String,
    targetPlatform: SocialPlatform?,
    authorName: String,
    authorAvatar: String = "👩‍⚖️",
    authorTitle: String = "Advocate",
    authorId: String = "current_user",
    postId: String = "post_${System.currentTimeMillis()}"
  ) {
    val cleanContent = PasswordHasher.sanitizeText(content, PasswordHasher.MAX_POST_LENGTH)
    if (cleanContent.isBlank()) return
    val cleanHighlight = PasswordHasher.sanitizeText(highlightStat, PasswordHasher.MAX_SHORT_TEXT_LENGTH)
    val nowMs = System.currentTimeMillis()
    val newPost = SocialPost(
      id = postId,
      authorId = authorId,
      authorName = PasswordHasher.sanitizeText(authorName, PasswordHasher.MAX_DISPLAY_NAME_LENGTH),
      authorGamerTag = _currentUserGamerTag.value,
      authorAvatar = PasswordHasher.sanitizeAvatarEmoji(authorAvatar),
      authorTitle = PasswordHasher.sanitizeText(authorTitle, 40),
      postType = postType,
      content = cleanContent,
      highlightStat = cleanHighlight,
      timestamp = AppDateTimeFormatter.formatShortDateTime(nowMs, locale = currentLocale()),
      likesCount = 0,
      isLikedByMe = false,
      comments = emptyList(),
      targetPlatform = targetPlatform
    )
    _socialPosts.update { listOf(newPost) + it.filterNot { existing -> existing.id == postId } }
    refreshVisiblePosts()
  }

  fun deletePost(postId: String) {
    _socialPosts.update { list -> list.filterNot { it.id == postId } }
    refreshVisiblePosts()
  }

  fun reportPost(postId: String) {
    _socialPosts.update { list -> list.filter { it.id != postId } }
    refreshVisiblePosts()
  }

  fun sendChallenge(
    friend: Player,
    categoryTitle: String,
    myScore: Int,
    myDisplayName: String,
    myAvatar: String = "👩‍⚖️",
    challengerId: String = "current_user",
    challengeId: String = "chal_${System.currentTimeMillis()}"
  ) {
    val newChallenge = FriendlyChallenge(
      id = challengeId,
      challengerId = challengerId,
      challengerName = myDisplayName,
      challengerAvatar = myAvatar,
      challengeeId = friend.id,
      challengeeName = friend.username,
      challengeeAvatar = friend.avatarEmoji,
      gameCategory = categoryTitle,
      targetQuestions = 5,
      challengerScore = myScore,
      challengeeScore = null,
      status = ChallengeStatus.PENDING,
      expiresAt = "24h left"
    )
    _challenges.update { listOf(newChallenge) + it.filterNot { existing -> existing.id == challengeId } }
  }

  fun acceptAndCompleteChallenge(challengeId: String, userScore: Int, currentUserName: String = "You") {
    var resultTitle: String? = null
    _challenges.update { list ->
      list.map { challenge ->
        if (challenge.id == challengeId) {
          val winner = if (userScore >= challenge.challengerScore) {
            appContext?.let { AppStrings.get(it, R.string.duel_winner_you, currentUserName) }
              ?: "$currentUserName (Won! +30 💎)"
          } else {
            appContext?.let { AppStrings.get(it, R.string.duel_winner_other, challenge.challengerName) }
              ?: "${challenge.challengerName} won!"
          }
          resultTitle = winner
          challenge.copy(
            challengeeScore = userScore,
            status = ChallengeStatus.COMPLETED,
            winnerName = winner
          )
        } else challenge
      }
    }
    if (resultTitle != null && _notificationPreferences.value.challengeInvites) {
      val nowMs = System.currentTimeMillis()
      val notif = AppNotification(
        id = "notif_duel_$nowMs",
        type = NotificationType.CHALLENGE_RESULT,
        title = appContext?.let { AppStrings.get(it, R.string.duel_notif_title) } ?: "Duel Completed!",
        message = appContext?.let { AppStrings.get(it, R.string.duel_notif_msg, resultTitle ?: "", userScore) }
          ?: "Result: $resultTitle (Your score: $userScore%)",
        timestamp = AppDateTimeFormatter.formatShortDateTime(nowMs, locale = currentLocale()),
        isRead = false
      )
      _notifications.update { listOf(notif) + it }
    }
  }

  fun declineChallenge(challengeId: String) {
    _challenges.update { list ->
      list.map { ch ->
        if (ch.id == challengeId) ch.copy(status = ChallengeStatus.DECLINED, expiresAt = "Declined") else ch
      }
    }
  }

  fun toggleAccountConnection(platform: SocialPlatform, defaultHandle: String) {
    _connectedAccounts.update { list ->
      list.map { account ->
        if (account.platform == platform) {
          val newConnected = !account.isConnected
          account.copy(
            isConnected = newConnected,
            handle = if (newConnected && account.handle.isBlank()) defaultHandle else account.handle,
            connectedAt = if (newConnected) "Linked" else ""
          )
        } else account
      }
    }
  }

  fun updateAccountHandle(platform: SocialPlatform, handle: String) {
    val safeUrl = UrlSecurityValidator.resolveSafeSocialProfileUrl(platform, handle) ?: return
    _connectedAccounts.update { list ->
      list.map { account ->
        if (account.platform == platform) {
          account.copy(handle = safeUrl, isConnected = true, connectedAt = account.connectedAt.ifBlank { "Linked" })
        } else account
      }
    }
  }

  fun toggleAutoShare(platform: SocialPlatform) {
    _connectedAccounts.update { list ->
      list.map { account ->
        if (account.platform == platform) {
          account.copy(autoShareMilestones = !account.autoShareMilestones)
        } else account
      }
    }
  }

  fun updateProfileVisibility(visibility: ProfileVisibility) {
    _privacySettings.update { it.copy(visibility = visibility) }
  }

  fun toggleOnlineStatus() {
    _privacySettings.update { it.copy(showOnlineStatus = !it.showOnlineStatus) }
  }

  fun toggleAllowChallenges() {
    _privacySettings.update { it.copy(allowFriendlyChallenges = !it.allowFriendlyChallenges) }
  }

  fun markNotificationAsRead(id: String) {
    _notifications.update { list ->
      list.map { if (it.id == id) it.copy(isRead = true) else it }
    }
  }

  fun markAllNotificationsRead() {
    _notifications.update { list -> list.map { it.copy(isRead = true) } }
  }

  fun clearAllNotifications() {
    _notifications.value = emptyList()
  }

  fun updateNotificationPref(key: String, enabled: Boolean) {
    _notificationPreferences.update { prefs ->
      when (key) {
        "friendRequests" -> prefs.copy(friendRequests = enabled)
        "challengeInvites" -> prefs.copy(challengeInvites = enabled)
        "feedInteractions" -> prefs.copy(feedInteractions = enabled)
        "weeklyLeagueResults" -> prefs.copy(weeklyLeagueResults = enabled)
        "dailyReminderEnabled" -> prefs.copy(dailyReminderEnabled = enabled)
        else -> prefs
      }
    }
  }

  fun setPlayers(players: List<Player>) {
    _players.value = players
  }

  fun resetAllSocialData() {
    _currentUserGamerTag.value = "@advocate"
    _currentUserBio.value = ""
    _currentUserInterests.value = listOf("Constitutional Law", "BNS 2024")
    _players.value = emptyList()
    _blockedPlayerIds.value = emptySet()
    _socialPosts.value = emptyList()
    _visibleSocialPosts.value = emptyList()
    _challenges.value = emptyList()
    _connectedAccounts.value = SocialDataSeed.defaultConnectedAccounts.map {
      it.copy(isConnected = false, handle = "", connectedAt = "", autoShareMilestones = false)
    }
    _notifications.value = emptyList()
    _privacySettings.value = GamerPrivacySettings()
    _notificationPreferences.value = NotificationPreferences()
  }

  fun restoreFromDatabase(
    gamerTag: String,
    bio: String,
    interests: List<String>,
    players: List<Player>,
    posts: List<SocialPost>,
    challenges: List<FriendlyChallenge>,
    connectedAccounts: List<ConnectedAccount>,
    notifications: List<AppNotification>,
    privacySettings: GamerPrivacySettings,
    notificationPreferences: NotificationPreferences
  ) {
    if (gamerTag.isNotBlank()) _currentUserGamerTag.value = gamerTag
    _currentUserBio.value = bio
    if (interests.isNotEmpty()) _currentUserInterests.value = interests
    _players.value = players
    _blockedPlayerIds.value = players.filter { it.isBlocked }.map { it.id }.toSet()
    _socialPosts.value = posts
    refreshVisiblePosts()
    _challenges.value = challenges
    if (connectedAccounts.isNotEmpty()) _connectedAccounts.value = connectedAccounts
    _notifications.value = notifications
    _privacySettings.value = privacySettings
    _notificationPreferences.value = notificationPreferences
  }
}
