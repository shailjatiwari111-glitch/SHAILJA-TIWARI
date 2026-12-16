package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.model.DailyQuest
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.accessibleFocusRing

@Composable
fun DailyQuestsCard(
  quests: List<DailyQuest>,
  onClaimQuest: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = colors.surfaceRaised),
    border = BorderStroke(1.dp, colors.borderSubtle),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          Text("🎯", fontSize = 18.sp)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.daily_quests_title),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(
            R.string.daily_quests_complete_ratio,
            quests.count { it.isCompleted },
            quests.size
          ),
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = colors.infoAccent
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      quests.forEach { quest ->
        val progressFraction = (quest.currentProgress.toFloat() / quest.targetProgress.toFloat()).coerceIn(0f, 1f)

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(text = quest.iconEmoji, fontSize = 20.sp)
          Spacer(modifier = Modifier.width(10.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = quest.localizedTitle(context),
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
              progress = { progressFraction },
              modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
              color = colors.infoAccent,
              trackColor = colors.borderSubtle
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = stringResource(
                R.string.daily_quests_progress_slash,
                quest.currentProgress,
                quest.targetProgress
              ),
              fontSize = 10.sp,
              color = colors.textSecondary
            )
          }

          Spacer(modifier = Modifier.width(10.dp))

          if (quest.isClaimed) {
            Box(
              modifier = Modifier
                .clip(CircleShape)
                .background(colors.infoContainer)
                .padding(6.dp)
            ) {
              Icon(
                imageVector = Icons.Default.Check,
                contentDescription = stringResource(R.string.daily_quests_claimed_simple),
                tint = colors.onInfoContainer,
                modifier = Modifier.size(14.dp)
              )
            }
          } else if (quest.isCompleted) {
            Button(
              onClick = { onClaimQuest(quest.id) },
              modifier = Modifier
                .heightIn(min = 48.dp)
                .accessibleFocusRing(shape = RoundedCornerShape(8.dp))
                .testTag("claim_quest_${quest.id}"),
              colors = MsAttorneyTheme.primaryButtonColors(),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              shape = RoundedCornerShape(8.dp)
            ) {
              Text(
                stringResource(R.string.daily_quests_claim_simple, quest.gemReward),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
              )
            }
          } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text("💎", fontSize = 11.sp)
              Spacer(modifier = Modifier.width(2.dp))
              Text(
                text = "${quest.gemReward}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textSecondary
              )
            }
          }
        }
      }
    }
  }
}
