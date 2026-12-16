package com.example.data.datasource

import com.example.data.model.AppNotification
import com.example.data.model.ConnectedAccount
import com.example.data.model.FriendlyChallenge
import com.example.data.model.Player
import com.example.data.model.SocialPlatform
import com.example.data.model.SocialPost

object SocialDataSeed {

  /**
   * Default external share/profile link preferences: NEVER pre-connected out of the box.
   */
  val defaultConnectedAccounts: List<ConnectedAccount> = listOf(
    ConnectedAccount(
      platform = SocialPlatform.LINKEDIN,
      isConnected = false,
      handle = "",
      connectedAt = "",
      autoShareMilestones = false
    ),
    ConnectedAccount(
      platform = SocialPlatform.INSTAGRAM,
      isConnected = false,
      handle = "",
      connectedAt = "",
      autoShareMilestones = false
    ),
    ConnectedAccount(
      platform = SocialPlatform.FACEBOOK,
      isConnected = false,
      handle = "",
      connectedAt = "",
      autoShareMilestones = false
    ),
    ConnectedAccount(
      platform = SocialPlatform.X_TWITTER,
      isConnected = false,
      handle = "",
      connectedAt = "",
      autoShareMilestones = false
    )
  )

  // Live multi-user players, feed posts, challenges, and notifications come strictly from Firestore / user actions.
  val seedPlayers: List<Player> = emptyList()
  val seedSocialPosts: List<SocialPost> = emptyList()
  val seedChallenges: List<FriendlyChallenge> = emptyList()
  val seedNotifications: List<AppNotification> = emptyList()
}
