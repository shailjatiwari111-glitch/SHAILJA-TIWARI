package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Player
import com.example.data.model.localizedChallengeCategory
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.accessibleFocusRing

@Composable
fun FriendChallengeDialog(
  friend: Player?,
  isVisible: Boolean,
  onDismiss: () -> Unit,
  onStartChallengeRound: (friend: Player, categoryTitle: String) -> Unit
) {
  if (!isVisible || friend == null) return

  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  val categories = listOf(
    "Constitutional Blitz (5 Qs)",
    "BNS 2024 Criminal Speedrun",
    "Commercial Arbitration Duel",
    "Cyber & Privacy Law Showdown"
  )
  var selectedCategoryIndex by remember { mutableIntStateOf(0) }

  LocalizedDialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = colors.surfaceRaised,
      border = BorderStroke(1.dp, colors.borderSubtle),
      tonalElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 16.dp)
        .testTag("friend_challenge_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(20.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Text(text = "⚔️", fontSize = 22.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = stringResource(R.string.friend_challenge_title),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
              )
              Text(
                text = stringResource(R.string.friend_challenge_sub, friend.username),
                fontSize = 12.sp,
                color = colors.textSecondary
              )
            }
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier
              .size(48.dp)
              .accessibleFocusRing(shape = CircleShape)
          ) {
            Icon(
              Icons.Default.Close,
              contentDescription = stringResource(R.string.common_close),
              tint = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = colors.infoContainer,
          border = BorderStroke(1.dp, colors.borderSubtle),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(text = "⏱️", fontSize = 16.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.friend_challenge_async_note, friend.username),
              fontSize = 11.sp,
              color = colors.onInfoContainer
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = stringResource(R.string.friend_challenge_pick_cat),
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          categories.forEachIndexed { index, cat ->
            val isSelected = selectedCategoryIndex == index
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .accessibleFocusRing(shape = RoundedCornerShape(10.dp))
                .clickable { selectedCategoryIndex = index },
              color = if (isSelected) colors.infoContainer else colors.surface,
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) colors.infoAccent else colors.borderSubtle
              )
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = localizedChallengeCategory(context, cat),
                  fontSize = 12.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  color = if (isSelected) colors.textPrimary else colors.textSecondary,
                  modifier = Modifier.weight(1f)
                )
                if (isSelected) {
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(text = "✓", color = colors.infoAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
          onClick = {
            onStartChallengeRound(friend, categories[selectedCategoryIndex])
            onDismiss()
          },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(shape = RoundedCornerShape(12.dp))
            .testTag("submit_challenge_button"),
          colors = MsAttorneyTheme.primaryButtonColors(),
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(Icons.Default.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.friend_challenge_submit_btn),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
          )
        }
      }
    }
  }
}
