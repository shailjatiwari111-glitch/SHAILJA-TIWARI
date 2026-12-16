package com.example.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.FeatureFlags
import com.example.R
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.SlateIndigo
import com.example.ui.theme.WarmIvory
import com.example.ui.viewmodel.AppTab

@Composable
fun AppBottomBar(
  currentTab: AppTab,
  onTabSelected: (AppTab) -> Unit,
  unmasteredMistakesCount: Int = 0,
  pendingFriendRequestsCount: Int = 0
) {
  val colors = MsAttorneyTheme.colors
  val showPlayReviewMeOnly =
    !FeatureFlags.enableGamesHub && !FeatureFlags.enableFriends && !FeatureFlags.enableSocialHub
  val isPlay = currentTab == AppTab.HOME ||
    (!FeatureFlags.enableGamesHub && (currentTab == AppTab.LEARN || currentTab == AppTab.SPOT_THE_RISK))
  val isGames = FeatureFlags.enableGamesHub &&
    (currentTab == AppTab.GAMES || currentTab == AppTab.LEARN || currentTab == AppTab.TASKS || currentTab == AppTab.MISTAKES)
  val isReview = !FeatureFlags.enableGamesHub && currentTab == AppTab.MISTAKES
  val isFriends = currentTab == AppTab.FRIENDS
  val isSocial = currentTab == AppTab.SOCIAL_HUB
  val isMe = currentTab == AppTab.PROFILE || currentTab == AppTab.PROGRESS || currentTab == AppTab.HELP
  val homeLabel = if (showPlayReviewMeOnly) {
    stringResource(R.string.nav_play)
  } else {
    stringResource(R.string.nav_home)
  }
  val reviewLabel = stringResource(R.string.nav_review)
  val profileLabel = if (showPlayReviewMeOnly) {
    stringResource(R.string.nav_me)
  } else {
    stringResource(R.string.nav_profile)
  }

  NavigationBar(
    modifier = Modifier
      .navigationBarsPadding()
      .testTag("app_bottom_bar"),
    containerColor = colors.navContainer,
    tonalElevation = 0.dp
  ) {
    NavigationBarItem(
      selected = isPlay,
      onClick = { onTabSelected(AppTab.HOME) },
      icon = {
        Icon(
          imageVector = if (isPlay) Icons.Filled.Home else Icons.Outlined.Home,
          contentDescription = homeLabel
        )
      },
      label = {
        Text(
          text = homeLabel,
          fontSize = 11.sp,
          fontWeight = if (isPlay) FontWeight.Bold else FontWeight.Normal
        )
      },
      modifier = Modifier.testTag("nav_item_home"),
      colors = navigationBarItemColors()
    )

    if (FeatureFlags.enableGamesHub) {
      NavigationBarItem(
        selected = isGames,
        onClick = { onTabSelected(AppTab.GAMES) },
        icon = {
          GamesTabIcon(isSelected = isGames, unmasteredMistakesCount = unmasteredMistakesCount)
        },
        label = {
          Text(
            text = stringResource(R.string.nav_games),
            fontSize = 11.sp,
            fontWeight = if (isGames) FontWeight.Bold else FontWeight.Normal
          )
        },
        modifier = Modifier.testTag("nav_item_games"),
        colors = navigationBarItemColors()
      )
    } else {
      NavigationBarItem(
        selected = isReview,
        onClick = { onTabSelected(AppTab.MISTAKES) },
        icon = {
          ReviewTabIcon(isSelected = isReview, unmasteredMistakesCount = unmasteredMistakesCount)
        },
        label = {
          Text(
            text = reviewLabel,
            fontSize = 11.sp,
            fontWeight = if (isReview) FontWeight.Bold else FontWeight.Normal
          )
        },
        modifier = Modifier.testTag("nav_item_mistakes"),
        colors = navigationBarItemColors()
      )
    }

    if (FeatureFlags.enableFriends) {
      NavigationBarItem(
        selected = isFriends,
        onClick = { onTabSelected(AppTab.FRIENDS) },
        icon = {
          FriendsTabIcon(isSelected = isFriends, pendingFriendRequestsCount = pendingFriendRequestsCount)
        },
        label = {
          Text(
            text = stringResource(R.string.nav_friends),
            fontSize = 11.sp,
            fontWeight = if (isFriends) FontWeight.Bold else FontWeight.Normal
          )
        },
        modifier = Modifier.testTag("nav_item_friends"),
        colors = navigationBarItemColors()
      )
    }

    if (FeatureFlags.enableSocialHub) {
      NavigationBarItem(
        selected = isSocial,
        onClick = { onTabSelected(AppTab.SOCIAL_HUB) },
        icon = {
          Icon(
            imageVector = if (isSocial) Icons.Filled.DynamicFeed else Icons.Outlined.DynamicFeed,
            contentDescription = stringResource(R.string.nav_social_hub)
          )
        },
        label = {
          Text(
            text = stringResource(R.string.nav_social_hub),
            fontSize = 11.sp,
            fontWeight = if (isSocial) FontWeight.Bold else FontWeight.Normal
          )
        },
        modifier = Modifier.testTag("nav_item_social_hub"),
        colors = navigationBarItemColors()
      )
    }

    NavigationBarItem(
      selected = isMe,
      onClick = { onTabSelected(AppTab.PROFILE) },
      icon = {
        Icon(
          imageVector = if (isMe) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle,
          contentDescription = profileLabel
        )
      },
      label = {
        Text(
          text = profileLabel,
          fontSize = 11.sp,
          fontWeight = if (isMe) FontWeight.Bold else FontWeight.Normal
        )
      },
      modifier = Modifier.testTag("nav_item_profile"),
      colors = navigationBarItemColors()
    )
  }
}

@Composable
fun AppNavigationRail(
  currentTab: AppTab,
  onTabSelected: (AppTab) -> Unit,
  unmasteredMistakesCount: Int = 0,
  pendingFriendRequestsCount: Int = 0
) {
  val colors = MsAttorneyTheme.colors
  val showPlayReviewMeOnly =
    !FeatureFlags.enableGamesHub && !FeatureFlags.enableFriends && !FeatureFlags.enableSocialHub
  val isPlay = currentTab == AppTab.HOME ||
    (!FeatureFlags.enableGamesHub && (currentTab == AppTab.LEARN || currentTab == AppTab.SPOT_THE_RISK))
  val isGames = FeatureFlags.enableGamesHub &&
    (currentTab == AppTab.GAMES || currentTab == AppTab.LEARN || currentTab == AppTab.TASKS || currentTab == AppTab.MISTAKES)
  val isReview = !FeatureFlags.enableGamesHub && currentTab == AppTab.MISTAKES
  val isFriends = currentTab == AppTab.FRIENDS
  val isSocial = currentTab == AppTab.SOCIAL_HUB
  val isMe = currentTab == AppTab.PROFILE || currentTab == AppTab.PROGRESS || currentTab == AppTab.HELP
  val homeLabel = if (showPlayReviewMeOnly) {
    stringResource(R.string.nav_play)
  } else {
    stringResource(R.string.nav_home)
  }
  val reviewLabel = stringResource(R.string.nav_review)
  val profileLabel = if (showPlayReviewMeOnly) {
    stringResource(R.string.nav_me)
  } else {
    stringResource(R.string.nav_profile)
  }

  NavigationRail(
    modifier = Modifier
      .statusBarsPadding()
      .navigationBarsPadding()
      .testTag("app_navigation_rail"),
    containerColor = colors.navContainer
  ) {
    Spacer(modifier = Modifier.height(12.dp))
    NavigationRailItem(
      selected = isPlay,
      onClick = { onTabSelected(AppTab.HOME) },
      icon = {
        Icon(
          imageVector = if (isPlay) Icons.Filled.Home else Icons.Outlined.Home,
          contentDescription = homeLabel
        )
      },
      label = { Text(homeLabel, fontSize = 11.sp) },
      modifier = Modifier.testTag("nav_item_home"),
      colors = navigationRailItemColors()
    )
    if (FeatureFlags.enableGamesHub) {
      NavigationRailItem(
        selected = isGames,
        onClick = { onTabSelected(AppTab.GAMES) },
        icon = {
          GamesTabIcon(isSelected = isGames, unmasteredMistakesCount = unmasteredMistakesCount)
        },
        label = { Text(stringResource(R.string.nav_games), fontSize = 11.sp) },
        modifier = Modifier.testTag("nav_item_games"),
        colors = navigationRailItemColors()
      )
    } else {
      NavigationRailItem(
        selected = isReview,
        onClick = { onTabSelected(AppTab.MISTAKES) },
        icon = {
          ReviewTabIcon(isSelected = isReview, unmasteredMistakesCount = unmasteredMistakesCount)
        },
        label = { Text(reviewLabel, fontSize = 11.sp) },
        modifier = Modifier.testTag("nav_item_mistakes"),
        colors = navigationRailItemColors()
      )
    }
    if (FeatureFlags.enableFriends) {
      NavigationRailItem(
        selected = isFriends,
        onClick = { onTabSelected(AppTab.FRIENDS) },
        icon = {
          FriendsTabIcon(isSelected = isFriends, pendingFriendRequestsCount = pendingFriendRequestsCount)
        },
        label = { Text(stringResource(R.string.nav_friends), fontSize = 11.sp) },
        modifier = Modifier.testTag("nav_item_friends"),
        colors = navigationRailItemColors()
      )
    }
    if (FeatureFlags.enableSocialHub) {
      NavigationRailItem(
        selected = isSocial,
        onClick = { onTabSelected(AppTab.SOCIAL_HUB) },
        icon = {
          Icon(
            imageVector = if (isSocial) Icons.Filled.DynamicFeed else Icons.Outlined.DynamicFeed,
            contentDescription = stringResource(R.string.nav_social_hub)
          )
        },
        label = { Text(stringResource(R.string.nav_social_short), fontSize = 11.sp) },
        modifier = Modifier.testTag("nav_item_social_hub"),
        colors = navigationRailItemColors()
      )
    }
    NavigationRailItem(
      selected = isMe,
      onClick = { onTabSelected(AppTab.PROFILE) },
      icon = {
        Icon(
          imageVector = if (isMe) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle,
          contentDescription = profileLabel
        )
      },
      label = { Text(profileLabel, fontSize = 11.sp) },
      modifier = Modifier.testTag("nav_item_profile"),
      colors = navigationRailItemColors()
    )
  }
}

@Composable
private fun ReviewTabIcon(isSelected: Boolean, unmasteredMistakesCount: Int) {
  val colors = MsAttorneyTheme.colors
  val reviewDesc = stringResource(R.string.nav_review)
  if (unmasteredMistakesCount > 0) {
    BadgedBox(
      badge = {
        Badge(containerColor = SlateIndigo, contentColor = WarmIvory) {
          Text(text = "$unmasteredMistakesCount")
        }
      }
    ) {
      Icon(
        imageVector = if (isSelected) Icons.Filled.EditNote else Icons.Outlined.EditNote,
        contentDescription = reviewDesc
      )
    }
  } else {
    Icon(
      imageVector = if (isSelected) Icons.Filled.EditNote else Icons.Outlined.EditNote,
      contentDescription = reviewDesc
    )
  }
}

@Composable
private fun GamesTabIcon(isSelected: Boolean, unmasteredMistakesCount: Int) {
  val gamesDesc = stringResource(R.string.nav_games)
  if (unmasteredMistakesCount > 0) {
    BadgedBox(
      badge = {
        Badge(containerColor = SlateIndigo, contentColor = WarmIvory) {
          Text(text = "$unmasteredMistakesCount")
        }
      }
    ) {
      Icon(
        imageVector = if (isSelected) Icons.Filled.SportsEsports else Icons.Outlined.SportsEsports,
        contentDescription = gamesDesc
      )
    }
  } else {
    Icon(
      imageVector = if (isSelected) Icons.Filled.SportsEsports else Icons.Outlined.SportsEsports,
      contentDescription = gamesDesc
    )
  }
}

@Composable
private fun FriendsTabIcon(isSelected: Boolean, pendingFriendRequestsCount: Int) {
  val friendsDesc = stringResource(R.string.nav_friends)
  if (pendingFriendRequestsCount > 0) {
    BadgedBox(
      badge = {
        Badge(containerColor = SlateIndigo, contentColor = WarmIvory) {
          Text(text = "$pendingFriendRequestsCount")
        }
      }
    ) {
      Icon(
        imageVector = if (isSelected) Icons.Filled.People else Icons.Outlined.People,
        contentDescription = friendsDesc
      )
    }
  } else {
    Icon(
      imageVector = if (isSelected) Icons.Filled.People else Icons.Outlined.People,
      contentDescription = friendsDesc
    )
  }
}

@Composable
private fun navigationBarItemColors() = NavigationBarItemDefaults.colors(
  selectedIconColor = MsAttorneyTheme.colors.onNavSelected,
  selectedTextColor = MsAttorneyTheme.colors.onNavSelected,
  indicatorColor = MsAttorneyTheme.colors.navIndicator,
  unselectedIconColor = MsAttorneyTheme.colors.onNavUnselected,
  unselectedTextColor = MsAttorneyTheme.colors.onNavUnselected
)

@Composable
private fun navigationRailItemColors() = NavigationRailItemDefaults.colors(
  selectedIconColor = MsAttorneyTheme.colors.onNavSelected,
  selectedTextColor = MsAttorneyTheme.colors.onNavSelected,
  indicatorColor = MsAttorneyTheme.colors.navIndicator,
  unselectedIconColor = MsAttorneyTheme.colors.onNavUnselected,
  unselectedTextColor = MsAttorneyTheme.colors.onNavUnselected
)
