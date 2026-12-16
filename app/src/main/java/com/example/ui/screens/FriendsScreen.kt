package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ChallengeStatus
import com.example.data.model.FriendlyChallenge
import com.example.data.model.FriendshipStatus
import com.example.data.model.Player
import com.example.data.model.UserProfile
import com.example.data.model.localizedChallengeCategory
import com.example.data.model.localizedLevelTitle
import com.example.ui.theme.AppStrings
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.appScreenBackground

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FriendsScreen(
  userProfile: UserProfile,
  players: List<Player>,
  challenges: List<FriendlyChallenge>,
  onSendFriendRequest: (playerId: String) -> Unit,
  onAcceptFriendRequest: (playerId: String) -> Unit,
  onDeclineFriendRequest: (playerId: String) -> Unit,
  onCancelFriendRequest: (playerId: String) -> Unit = {},
  onToggleFollow: (playerId: String) -> Unit,
  onSelectPlayer: (player: Player) -> Unit,
  onChallengePlayer: (player: Player) -> Unit,
  onAcceptChallenge: (challengeId: String) -> Unit,
  onDeclineChallenge: (challengeId: String) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  var selectedTab by remember { mutableIntStateOf(0) }
  var searchQuery by remember { mutableStateOf("") }
  var comparingPlayer by remember { mutableStateOf<Player?>(null) }

  val friends = players.filter { it.friendshipStatus == FriendshipStatus.FRIENDS && !it.isBlocked }
  val incomingRequests = players.filter { it.friendshipStatus == FriendshipStatus.REQUEST_RECEIVED && !it.isBlocked }
  val suggestedPlayers = players.filter {
    it.friendshipStatus != FriendshipStatus.FRIENDS && !it.isBlocked &&
      (searchQuery.isBlank() || it.username.contains(searchQuery, ignoreCase = true) || it.gamerTag.contains(searchQuery, ignoreCase = true))
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .appScreenBackground()
      .padding(horizontal = 16.dp, vertical = 10.dp)
      .testTag("friends_screen")
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.friends_header_title),
          fontSize = 20.sp,
          fontWeight = FontWeight.ExtraBold,
          color = colors.textPrimary
        )
        Text(
          text = stringResource(R.string.friends_header_sub),
          fontSize = 12.sp,
          color = colors.textSecondary
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = {
            try {
              val handle = "@${userProfile.displayName.lowercase().replace(" ", "_")}"
              val inviteText = AppStrings.get(context, R.string.friends_invite_text, handle)
              val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, AppStrings.get(context, R.string.friends_invite_subject))
                putExtra(Intent.EXTRA_TEXT, inviteText)
              }
              context.startActivity(
                Intent.createChooser(intent, AppStrings.get(context, R.string.friends_invite_chooser))
              )
            } catch (_: Exception) {
              Toast.makeText(
                context,
                AppStrings.get(context, R.string.share_dialog_no_app_toast),
                Toast.LENGTH_SHORT
              ).show()
            }
          },
          modifier = Modifier.size(48.dp)
        ) {
          Icon(
            Icons.Default.Share,
            contentDescription = stringResource(R.string.friends_invite_btn_cd),
            tint = colors.textPrimary
          )
        }

        Button(
          onClick = { selectedTab = 1 },
          colors = MsAttorneyTheme.secondaryButtonColors(),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.heightIn(min = 48.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
          Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = stringResource(R.string.friends_find_peers), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      listOf(
        stringResource(R.string.friends_tab_my_friends, friends.size),
        stringResource(R.string.friends_tab_discover),
        stringResource(R.string.friends_tab_requests, incomingRequests.size),
        stringResource(R.string.friends_tab_challenges, challenges.count { it.status == ChallengeStatus.PENDING })
      ).forEachIndexed { index, title ->
        val isSelected = selectedTab == index
        val activeBg = if (colors.isDark) colors.surfaceRaised else DeepNavy
        val activeFg = WarmIvory
        Surface(
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, if (isSelected) colors.infoAccent else colors.borderSubtle, RoundedCornerShape(10.dp))
            .clickable { selectedTab = index },
          color = if (isSelected) activeBg else colors.surface
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
          ) {
            Text(
              text = title,
              fontSize = 11.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              color = if (isSelected) activeFg else colors.textPrimary,
              textAlign = TextAlign.Center
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    comparingPlayer?.let { friend ->
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.heroCardSurface),
        border = MsAttorneyTheme.cardBorder(),
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 12.dp)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = stringResource(R.string.friends_compare_header),
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = WarmIvory,
              modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { comparingPlayer = null }, modifier = Modifier.size(48.dp)) {
              Icon(
                Icons.Default.Close,
                contentDescription = stringResource(R.string.common_close),
                tint = WarmIvory
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              com.example.ui.components.UserAvatar(profile = userProfile, size = 32.dp, showRing = true)
              Spacer(modifier = Modifier.size(4.dp))
              Text(text = stringResource(R.string.friends_you_word), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WarmIvory)
              Text(text = stringResource(R.string.friends_xp_short, userProfile.totalPoints), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = GoldOnDark)
              Text(text = stringResource(R.string.friends_streak_d_fire, userProfile.streakDays), fontSize = 10.sp, color = GoldOnDark)
            }
            Text(text = stringResource(R.string.friends_vs_caps), fontSize = 14.sp, fontWeight = FontWeight.Black, color = colors.infoAccent)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(text = "${friend.avatarEmoji} ${friend.username.split(" ").first()}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WarmIvory)
              Text(text = stringResource(R.string.friends_xp_short, friend.totalPoints), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = GoldOnDark)
              Text(text = stringResource(R.string.friends_streak_d_fire, friend.streakDays), fontSize = 10.sp, color = GoldOnDark)
            }
          }
        }
      }
    }

    when (selectedTab) {
      0 -> {
        val filteredFriends = friends.filter {
          searchQuery.isBlank() ||
            it.username.contains(searchQuery, ignoreCase = true) ||
            it.gamerTag.contains(searchQuery, ignoreCase = true) ||
            it.playerTitle.contains(searchQuery, ignoreCase = true)
        }
        if (friends.isEmpty()) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(32.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(text = "👥", fontSize = 42.sp)
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = stringResource(R.string.friends_no_connected_title),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.friends_empty_sub),
                fontSize = 12.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
              )
              Spacer(modifier = Modifier.height(14.dp))
              Button(
                onClick = { selectedTab = 1 },
                colors = MsAttorneyTheme.primaryButtonColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.heightIn(min = 48.dp)
              ) {
                Text(stringResource(R.string.friends_browse_discover), fontWeight = FontWeight.Bold)
              }
            }
          }
        } else {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(stringResource(R.string.friends_filter_placeholder), fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = colors.textPrimary) },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("search_friends_input"),
            shape = RoundedCornerShape(12.dp),
            colors = MsAttorneyTheme.outlinedFieldColors()
          )
          Spacer(modifier = Modifier.height(8.dp))
          if (filteredFriends.isEmpty()) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = stringResource(R.string.friends_no_search_match, searchQuery),
                fontSize = 13.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
              )
            }
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              items(filteredFriends, key = { it.id }) { friend ->
                Card(
                  shape = RoundedCornerShape(14.dp),
                  colors = CardDefaults.cardColors(containerColor = colors.surface),
                  border = BorderStroke(1.dp, colors.borderSubtle),
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectPlayer(friend) }
                ) {
                  Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Box(
                      modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceRaised)
                        .border(1.dp, colors.borderSubtle, CircleShape),
                      contentAlignment = Alignment.Center
                    ) {
                      Text(text = friend.avatarEmoji, fontSize = 24.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                          text = friend.username,
                          fontSize = 13.sp,
                          fontWeight = FontWeight.Bold,
                          color = colors.textPrimary
                        )
                        if (friend.isOnline) {
                          Spacer(modifier = Modifier.width(6.dp))
                          Box(
                            modifier = Modifier
                              .size(7.dp)
                              .clip(CircleShape)
                              .background(colors.infoAccent)
                          )
                        }
                      }
                      Text(
                        text = stringResource(
                          R.string.friends_tag_level_title,
                          friend.gamerTag,
                          friend.playerLevel,
                          localizedLevelTitle(context, friend.playerLevel, friend.playerTitle)
                        ),
                        fontSize = 11.sp,
                        color = colors.textSecondary
                      )
                      Text(
                        text = stringResource(R.string.friends_xp_best_stat, friend.totalPoints, friend.highestScore),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.goldTextOnLight
                      )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                      IconButton(
                        onClick = { comparingPlayer = friend },
                        modifier = Modifier.size(48.dp)
                      ) {
                        Icon(
                          Icons.AutoMirrored.Filled.CompareArrows,
                          contentDescription = stringResource(R.string.friends_compare_cd),
                          tint = colors.textPrimary
                        )
                      }

                      Button(
                        onClick = { onChallengePlayer(friend) },
                        colors = MsAttorneyTheme.secondaryButtonColors(),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                      ) {
                        Text(text = stringResource(R.string.friends_duel_sword), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      1 -> {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text(stringResource(R.string.friends_search_placeholder), fontSize = 12.sp) },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = colors.textPrimary) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("search_players_input"),
          shape = RoundedCornerShape(12.dp),
          colors = MsAttorneyTheme.outlinedFieldColors()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = if (searchQuery.isBlank()) {
            stringResource(R.string.friends_public_advocates)
          } else {
            stringResource(R.string.friends_search_results)
          },
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        if (suggestedPlayers.isEmpty()) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(24.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = if (searchQuery.isBlank()) {
                stringResource(R.string.friends_discover_empty)
              } else {
                stringResource(R.string.friends_no_search_match, searchQuery)
              },
              fontSize = 12.sp,
              color = colors.textSecondary,
              textAlign = TextAlign.Center
            )
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(suggestedPlayers, key = { it.id }) { player ->
              Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.borderSubtle),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { onSelectPlayer(player) }
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Box(
                    modifier = Modifier
                      .size(44.dp)
                      .clip(CircleShape)
                      .background(colors.surfaceRaised)
                      .border(1.dp, colors.borderSubtle, CircleShape),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(text = player.avatarEmoji, fontSize = 22.sp)
                  }

                  Spacer(modifier = Modifier.width(10.dp))

                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = player.username,
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Bold,
                      color = colors.textPrimary
                    )
                    Text(
                      text = stringResource(R.string.friends_tag_level_short, player.gamerTag, player.playerLevel),
                      fontSize = 10.sp,
                      color = colors.textSecondary
                    )
                    if (player.mutualFriendsCount > 0) {
                      Text(
                        text = stringResource(R.string.friends_mutual_friends_full, player.mutualFriendsCount),
                        fontSize = 10.sp,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Medium
                      )
                    }
                  }

                  when (player.friendshipStatus) {
                    FriendshipStatus.REQUEST_SENT -> {
                      OutlinedButton(
                        onClick = { onCancelFriendRequest(player.id) },
                        shape = RoundedCornerShape(8.dp),
                        colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
                        border = MsAttorneyTheme.secondaryOutlinedBorder(),
                        modifier = Modifier.heightIn(min = 48.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                      ) {
                        Text(text = stringResource(R.string.friends_cancel_btn), fontSize = 11.sp)
                      }
                    }
                    FriendshipStatus.REQUEST_RECEIVED -> {
                      Button(
                        onClick = { onAcceptFriendRequest(player.id) },
                        colors = MsAttorneyTheme.secondaryButtonColors(),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                      ) {
                        Text(text = stringResource(R.string.friends_accept_btn), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                      }
                    }
                    else -> {
                      Button(
                        onClick = { onSendFriendRequest(player.id) },
                        colors = MsAttorneyTheme.secondaryButtonColors(),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                      ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = stringResource(R.string.friends_connect_btn), fontSize = 11.sp)
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      2 -> {
        if (incomingRequests.isEmpty()) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(32.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(text = "🤝", fontSize = 42.sp)
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = stringResource(R.string.friends_no_pending_title),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.friends_no_requests),
                fontSize = 12.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
              )
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(incomingRequests, key = { it.id }) { request ->
              Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = MsAttorneyTheme.cardBorder(),
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Box(
                    modifier = Modifier
                      .size(44.dp)
                      .clip(CircleShape)
                      .background(colors.surfaceRaised)
                      .border(1.dp, colors.borderSubtle, CircleShape),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(text = request.avatarEmoji, fontSize = 22.sp)
                  }

                  Spacer(modifier = Modifier.width(10.dp))

                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = request.username,
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Bold,
                      color = colors.textPrimary
                    )
                    Text(
                      text = stringResource(
                        R.string.friends_tag_level_title,
                        request.gamerTag,
                        request.playerLevel,
                        localizedLevelTitle(context, request.playerLevel, request.playerTitle)
                      ),
                      fontSize = 10.sp,
                      color = colors.textSecondary
                    )
                  }

                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                      onClick = { onAcceptFriendRequest(request.id) },
                      colors = MsAttorneyTheme.secondaryButtonColors(),
                      shape = RoundedCornerShape(8.dp),
                      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                      modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                      Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                      Spacer(modifier = Modifier.width(2.dp))
                      Text(text = stringResource(R.string.friends_accept_btn), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                      onClick = { onDeclineFriendRequest(request.id) },
                      shape = RoundedCornerShape(8.dp),
                      colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
                      border = MsAttorneyTheme.secondaryOutlinedBorder(),
                      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                      modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                      Icon(
                        Icons.Default.Close,
                        contentDescription = stringResource(R.string.friends_decline_btn),
                        modifier = Modifier.size(16.dp)
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      3 -> {
        if (challenges.isEmpty()) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(32.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(text = "⚔️", fontSize = 42.sp)
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = stringResource(R.string.friends_no_challenges_title),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.friends_no_challenges_sub),
                fontSize = 12.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
              )
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(challenges, key = { it.id }) { challenge ->
              val isMyTurn = challenge.challengeeId == userProfile.id && challenge.status == ChallengeStatus.PENDING
              val displayExpires = if (challenge.expiresAt.equals("24h left", ignoreCase = true)) {
                stringResource(R.string.social_expires_24h)
              } else {
                challenge.expiresAt
              }

              Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                  containerColor = if (isMyTurn) colors.surfaceRaised else colors.surface
                ),
                border = MsAttorneyTheme.cardBorder(
                  color = if (isMyTurn) colors.infoAccent else colors.borderSubtle
                ),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = "⚔️ ${localizedChallengeCategory(context, challenge.gameCategory)}",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Bold,
                      color = colors.textPrimary,
                      modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color = colors.surfaceRaised,
                      border = BorderStroke(1.dp, colors.borderSubtle)
                    ) {
                      Text(
                        text = challenge.status.localizedLabel(context),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                      )
                    }
                  }

                  Spacer(modifier = Modifier.height(8.dp))

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = stringResource(
                        R.string.friends_duel_vs,
                        "${challenge.challengerName} (${challenge.challengerScore}%)",
                        challenge.challengeeName
                      ),
                      fontSize = 11.sp,
                      color = colors.textPrimary,
                      modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = displayExpires,
                      fontSize = 10.sp,
                      color = colors.textSecondary
                    )
                  }

                  if (challenge.winnerName != null) {
                    val localizedWinner = if (challenge.winnerName.equals("Declined", ignoreCase = true)) {
                      stringResource(R.string.social_status_declined)
                    } else {
                      challenge.winnerName
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = stringResource(R.string.friends_winner_prefix, localizedWinner),
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = colors.goldTextOnLight
                    )
                  }

                  if (isMyTurn) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                      Button(
                        onClick = { onAcceptChallenge(challenge.id) },
                        modifier = Modifier
                          .weight(1f)
                          .heightIn(min = 48.dp),
                        colors = MsAttorneyTheme.primaryButtonColors(),
                        shape = RoundedCornerShape(8.dp)
                      ) {
                        Text(
                          text = stringResource(R.string.friends_play_duel_target_btn, challenge.challengerScore),
                          fontSize = 11.sp,
                          fontWeight = FontWeight.Bold
                        )
                      }
                      OutlinedButton(
                        onClick = { onDeclineChallenge(challenge.id) },
                        shape = RoundedCornerShape(8.dp),
                        colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
                        border = MsAttorneyTheme.secondaryOutlinedBorder(),
                        modifier = Modifier.heightIn(min = 48.dp)
                      ) {
                        Text(text = stringResource(R.string.friends_decline_btn), fontSize = 11.sp)
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
