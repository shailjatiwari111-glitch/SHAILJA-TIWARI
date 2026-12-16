package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.data.model.FriendshipStatus
import com.example.data.model.Player
import com.example.data.model.localizedCategoryName
import com.example.data.model.localizedLeagueName
import com.example.data.model.localizedLevelTitle
import com.example.ui.theme.AppStrings
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.accessibleFocusRing

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerProfileDialog(
  player: Player?,
  onDismiss: () -> Unit,
  onSendFriendRequest: (playerId: String) -> Unit,
  onAcceptFriendRequest: (playerId: String) -> Unit,
  onCancelRequestOrUnfriend: (playerId: String) -> Unit = {},
  onToggleFollow: (playerId: String) -> Unit,
  onSendChallenge: (player: Player) -> Unit,
  onBlockPlayer: (playerId: String) -> Unit,
  onReportPlayer: (playerId: String, reason: String) -> Unit
) {
  if (player == null) return
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors

  LocalizedDialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = colors.background,
      border = BorderStroke(1.dp, colors.borderSubtle),
      tonalElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 16.dp)
        .testTag("player_profile_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = stringResource(R.string.player_dialog_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
          )
          IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
            Icon(
              Icons.Default.Close,
              contentDescription = stringResource(R.string.common_close),
              tint = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
          modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(colors.infoContainer)
            .border(1.5.dp, colors.borderSubtle, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Text(text = player.avatarEmoji, fontSize = 36.sp)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = player.username,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary,
          textAlign = TextAlign.Center
        )
        Text(
          text = stringResource(
            R.string.player_dialog_tag_level,
            player.gamerTag,
            player.playerLevel,
            localizedLevelTitle(context, player.playerLevel, player.playerTitle)
          ),
          fontSize = 12.sp,
          color = colors.textSecondary,
          textAlign = TextAlign.Center
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(top = 6.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.surfaceRaised,
            border = BorderStroke(1.dp, colors.borderSubtle)
          ) {
            Text(
              text = "🏅 ${localizedLeagueName(context, player.leagueRank)}",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.textPrimary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (player.isOnline) colors.infoContainer else colors.surface,
            border = BorderStroke(1.dp, colors.borderSubtle)
          ) {
            Text(
              text = if (player.isOnline) {
                stringResource(R.string.player_dialog_online)
              } else {
                stringResource(R.string.player_dialog_offline)
              },
              fontSize = 10.sp,
              fontWeight = FontWeight.Medium,
              color = if (player.isOnline) colors.onInfoContainer else colors.textSecondary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = player.bio,
          fontSize = 12.sp,
          color = colors.textPrimary,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 8.dp)
        )

        if (player.mutualFriendsCount > 0) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.player_dialog_mutual, player.mutualFriendsCount),
            fontSize = 11.sp,
            color = colors.infoAccent,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = colors.surface),
          border = BorderStroke(1.dp, colors.borderSubtle),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceAround
          ) {
            StatItem(
              label = stringResource(R.string.friends_stat_xp),
              value = stringResource(R.string.player_dialog_xp_value, player.totalPoints),
              modifier = Modifier.weight(1f)
            )
            StatItem(
              label = stringResource(R.string.player_dialog_best_score),
              value = "${player.highestScore}%",
              modifier = Modifier.weight(1f)
            )
            StatItem(
              label = stringResource(R.string.friends_stat_streak),
              value = stringResource(R.string.player_dialog_streak_value, player.streakDays),
              modifier = Modifier.weight(1f)
            )
            StatItem(
              label = stringResource(R.string.player_dialog_games),
              value = "${player.gamesPlayedCount}",
              modifier = Modifier.weight(1f)
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = stringResource(R.string.player_dialog_interests),
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = colors.textPrimary,
          modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          player.gamingInterests.forEach { interest ->
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = colors.surfaceRaised,
              border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
              Text(
                text = localizedCategoryName(context, interest),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          when (player.friendshipStatus) {
            FriendshipStatus.NONE -> {
              Button(
                onClick = { onSendFriendRequest(player.id) },
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .accessibleFocusRing(RoundedCornerShape(12.dp)),
                colors = MsAttorneyTheme.secondaryButtonColors(),
                shape = RoundedCornerShape(12.dp)
              ) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = stringResource(R.string.player_dialog_add_friend), fontSize = 12.sp)
              }
            }
            FriendshipStatus.REQUEST_SENT -> {
              OutlinedButton(
                onClick = {
                  onCancelRequestOrUnfriend(player.id)
                  onDismiss()
                },
                colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
                border = MsAttorneyTheme.secondaryOutlinedBorder(),
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .accessibleFocusRing(RoundedCornerShape(12.dp))
                  .testTag("cancel_friend_request_button"),
                shape = RoundedCornerShape(12.dp)
              ) {
                Text(text = stringResource(R.string.player_dialog_cancel_request), fontSize = 12.sp)
              }
            }
            FriendshipStatus.REQUEST_RECEIVED -> {
              Button(
                onClick = { onAcceptFriendRequest(player.id) },
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .accessibleFocusRing(RoundedCornerShape(12.dp)),
                colors = MsAttorneyTheme.secondaryButtonColors(),
                shape = RoundedCornerShape(12.dp)
              ) {
                Text(text = stringResource(R.string.player_dialog_accept_request), fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
            }
            FriendshipStatus.FRIENDS -> {
              OutlinedButton(
                onClick = { onToggleFollow(player.id) },
                colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
                border = MsAttorneyTheme.secondaryOutlinedBorder(),
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .accessibleFocusRing(RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp)
              ) {
                Text(
                  text = if (player.isFollowing) {
                    stringResource(R.string.player_dialog_following)
                  } else {
                    stringResource(R.string.player_dialog_follow)
                  },
                  fontSize = 12.sp
                )
              }
            }
          }

          Button(
            onClick = {
              onSendChallenge(player)
              onDismiss()
            },
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .accessibleFocusRing(RoundedCornerShape(12.dp)),
            colors = MsAttorneyTheme.primaryButtonColors(),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(Icons.Default.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = stringResource(R.string.player_dialog_challenge_btn), fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          TextButton(
            onClick = {
              onReportPlayer(player.id, AppStrings.get(context, R.string.player_dialog_report_reason))
              onDismiss()
            },
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.Flag, contentDescription = null, tint = colors.onWarningContainer, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = stringResource(R.string.player_dialog_report),
              color = colors.onWarningContainer,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold
            )
          }

          if (player.friendshipStatus == FriendshipStatus.FRIENDS) {
            TextButton(
              onClick = {
                onCancelRequestOrUnfriend(player.id)
                onDismiss()
              },
              modifier = Modifier.heightIn(min = 48.dp)
            ) {
              Text(
                text = stringResource(R.string.player_dialog_unfriend),
                color = colors.onWarningContainer,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
              )
            }
          }

          TextButton(
            onClick = {
              onBlockPlayer(player.id)
              onDismiss()
            },
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.Block, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = stringResource(R.string.player_dialog_block),
              color = colors.textSecondary,
              fontSize = 11.sp
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StatItem(
  label: String,
  value: String,
  modifier: Modifier = Modifier
) {
  val colors = MsAttorneyTheme.colors
  Column(
    modifier = modifier.padding(horizontal = 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
      text = value,
      fontSize = 13.sp,
      fontWeight = FontWeight.Bold,
      color = colors.textPrimary,
      textAlign = TextAlign.Center
    )
    Text(
      text = label,
      fontSize = 10.sp,
      color = colors.textSecondary,
      textAlign = TextAlign.Center
    )
  }
}
