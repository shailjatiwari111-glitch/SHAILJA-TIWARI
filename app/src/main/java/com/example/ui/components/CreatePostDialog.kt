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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.local.PasswordHasher
import com.example.data.model.PostType
import com.example.data.model.SocialPlatform
import com.example.ui.theme.AppStrings
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.accessibleFocusRing

@Composable
fun CreatePostDialog(
  isVisible: Boolean,
  onDismiss: () -> Unit,
  onCreatePost: (postType: PostType, content: String, highlightStat: String, platform: SocialPlatform?) -> Unit
) {
  if (!isVisible) return

  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  val defaultHighlight = AppStrings.get(context, R.string.create_post_default_highlight)
  var selectedType by remember { mutableStateOf(PostType.ACHIEVEMENT) }
  var contentText by remember { mutableStateOf("") }
  var highlightStat by remember { mutableStateOf(defaultHighlight) }
  var selectedPlatform by remember { mutableStateOf<SocialPlatform?>(null) }

  LocalizedDialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = colors.surfaceRaised,
      border = BorderStroke(1.dp, colors.borderSubtle),
      tonalElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 16.dp)
        .testTag("create_post_dialog")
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
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.create_post_title),
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
            Text(
              text = stringResource(R.string.create_post_subtitle),
              fontSize = 12.sp,
              color = colors.textSecondary
            )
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

        Text(
          text = stringResource(R.string.create_post_category_label),
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          listOf(
            PostType.ACHIEVEMENT,
            PostType.HIGH_SCORE,
            PostType.MILESTONE,
            PostType.GAME_COMPLETION
          ).forEach { type ->
            val isSelected = selectedType == type
            Surface(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .accessibleFocusRing(shape = RoundedCornerShape(10.dp))
                .clickable { selectedType = type },
              color = if (isSelected) colors.infoContainer else colors.surface,
              border = BorderStroke(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) colors.infoAccent else colors.borderSubtle
              ),
              shape = RoundedCornerShape(10.dp)
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
              ) {
                Text(text = type.icon, fontSize = 16.sp)
                Text(
                  text = type.localizedShortLabel(context),
                  fontSize = 10.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  color = if (isSelected) colors.textPrimary else colors.textSecondary,
                  textAlign = TextAlign.Center
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = stringResource(R.string.create_post_highlight_label),
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
          value = highlightStat,
          onValueChange = { highlightStat = it.take(PasswordHasher.MAX_SHORT_TEXT_LENGTH) },
          modifier = Modifier
            .fillMaxWidth()
            .accessibleFocusRing(shape = RoundedCornerShape(10.dp)),
          singleLine = true,
          shape = RoundedCornerShape(10.dp),
          colors = MsAttorneyTheme.outlinedFieldColors(),
          textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = stringResource(R.string.create_post_message_label),
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
          value = contentText,
          onValueChange = { contentText = it.take(PasswordHasher.MAX_POST_LENGTH) },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 100.dp)
            .accessibleFocusRing(shape = RoundedCornerShape(10.dp))
            .testTag("post_content_input"),
          placeholder = {
            Text(stringResource(R.string.create_post_message_placeholder), fontSize = 12.sp)
          },
          shape = RoundedCornerShape(10.dp),
          colors = MsAttorneyTheme.outlinedFieldColors(),
          textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
          onClick = {
            if (contentText.isNotBlank()) {
              onCreatePost(selectedType, contentText, highlightStat, selectedPlatform)
              onDismiss()
            }
          },
          enabled = contentText.isNotBlank(),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(shape = RoundedCornerShape(12.dp))
            .testTag("publish_post_button"),
          colors = MsAttorneyTheme.primaryButtonColors(),
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.create_post_publish_btn),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
          )
        }
      }
    }
  }
}
