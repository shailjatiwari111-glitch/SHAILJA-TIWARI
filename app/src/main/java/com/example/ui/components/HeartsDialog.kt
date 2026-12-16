package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.UserProfile
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.accessibleFocusRing

@Composable
fun HeartsDialog(
  isVisible: Boolean,
  userProfile: UserProfile,
  onDismiss: () -> Unit,
  onPracticeMistakes: () -> Unit,
  onRefillWithGems: () -> Unit
) {
  if (!isVisible) return

  val colors = MsAttorneyTheme.colors

  LocalizedDialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth(0.92f)
        .padding(16.dp)
        .clip(RoundedCornerShape(24.dp)),
      color = colors.surfaceRaised,
      border = BorderStroke(1.dp, colors.borderSubtle),
      tonalElevation = 10.dp
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End
        ) {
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

        Box(
          modifier = Modifier
            .size(80.dp)
            .clip(CircleShape)
            .background(colors.infoContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = stringResource(R.string.hearts_dialog_cd),
            tint = colors.infoAccent,
            modifier = Modifier.size(46.dp)
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = stringResource(R.string.hearts_dialog_count, userProfile.hearts, userProfile.maxHearts),
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = if (userProfile.hearts == userProfile.maxHearts) {
            stringResource(R.string.hearts_dialog_full_desc)
          } else {
            stringResource(R.string.hearts_dialog_lost_desc)
          },
          fontSize = 13.sp,
          color = colors.textSecondary,
          lineHeight = 18.sp,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          for (i in 1..userProfile.maxHearts) {
            val filled = i <= userProfile.hearts
            Icon(
              imageVector = Icons.Default.Favorite,
              contentDescription = null,
              tint = if (filled) colors.infoAccent else colors.disabledContainer,
              modifier = Modifier.size(32.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
          onClick = {
            onPracticeMistakes()
            onDismiss()
          },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(shape = RoundedCornerShape(14.dp))
            .testTag("practice_for_hearts_button"),
          colors = MsAttorneyTheme.primaryButtonColors(),
          shape = RoundedCornerShape(14.dp)
        ) {
          Icon(Icons.Default.FitnessCenter, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text(stringResource(R.string.hearts_dialog_practice_btn), fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        val canRefill = userProfile.hearts < userProfile.maxHearts && userProfile.gems >= 100
        OutlinedButton(
          onClick = {
            onRefillWithGems()
            onDismiss()
          },
          enabled = canRefill,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(shape = RoundedCornerShape(14.dp))
            .testTag("refill_hearts_gems_button"),
          shape = RoundedCornerShape(14.dp),
          colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
          border = MsAttorneyTheme.secondaryOutlinedBorder(enabled = canRefill)
        ) {
          Text("💎", fontSize = 16.sp)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (userProfile.hearts == userProfile.maxHearts) {
              stringResource(R.string.hearts_dialog_already_full)
            } else {
              stringResource(R.string.hearts_dialog_refill_btn)
            },
            fontWeight = FontWeight.Bold
          )
        }
      }
    }
  }
}
