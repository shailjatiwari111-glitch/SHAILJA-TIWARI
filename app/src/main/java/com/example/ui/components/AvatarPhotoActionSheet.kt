package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.PreserveAppLanguage
import com.example.ui.theme.accessibleFocusRing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvatarPhotoActionSheet(
  visible: Boolean,
  hasEditablePhoto: Boolean,
  hasCurrentPhoto: Boolean,
  onDismiss: () -> Unit,
  onChooseFromGallery: () -> Unit,
  onAdjustPhoto: () -> Unit,
  onRemovePhoto: () -> Unit,
  onUseEmojiAvatar: () -> Unit
) {
  if (!visible) return
  val colors = MsAttorneyTheme.colors

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = colors.surfaceRaised,
    contentColor = colors.textPrimary,
    modifier = Modifier.testTag("avatar_photo_action_sheet")
  ) {
    PreserveAppLanguage {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 20.dp)
        .padding(bottom = 20.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Text(
        text = stringResource(R.string.avatar_sheet_title),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = colors.textPrimary
      )
      Spacer(modifier = Modifier.height(2.dp))

      // Launch gallery picker BEFORE dismissing sheet to avoid focus/teardown races
      PhotoActionRow(
        icon = Icons.Default.PhotoLibrary,
        label = stringResource(R.string.avatar_choose_gallery),
        tint = colors.infoAccent,
        textColor = colors.textPrimary,
        tag = "photo_action_choose_gallery",
        onClick = {
          onChooseFromGallery()
          onDismiss()
        }
      )

      val adjustLabel = stringResource(R.string.avatar_adjust_photo)
      PhotoActionRow(
        icon = Icons.Default.Crop,
        label = adjustLabel,
        subtitle = if (hasEditablePhoto) null else stringResource(R.string.avatar_choose_gallery_first),
        enabled = hasEditablePhoto,
        tint = if (hasEditablePhoto) colors.infoAccent else colors.textSecondary,
        textColor = if (hasEditablePhoto) colors.textPrimary else colors.textSecondary,
        accessibilityLabel = if (hasEditablePhoto) {
          adjustLabel
        } else {
          stringResource(R.string.avatar_adjust_disabled_cd)
        },
        tag = "photo_action_adjust_photo",
        onClick = {
          onAdjustPhoto()
          onDismiss()
        }
      )

      if (hasCurrentPhoto) {
        PhotoActionRow(
          icon = Icons.Default.DeleteOutline,
          label = stringResource(R.string.avatar_remove_photo),
          tint = colors.error,
          textColor = colors.error,
          tag = "photo_action_remove_photo",
          onClick = {
            onRemovePhoto()
            onDismiss()
          }
        )
      }

      PhotoActionRow(
        icon = Icons.Default.EmojiEmotions,
        label = stringResource(R.string.avatar_use_emoji),
        tint = colors.goldTextOnLight,
        textColor = colors.textPrimary,
        tag = "photo_action_use_emoji",
        onClick = {
          onUseEmojiAvatar()
          onDismiss()
        }
      )

      Spacer(modifier = Modifier.height(4.dp))
      HorizontalDivider(color = colors.borderSubtle)
      Spacer(modifier = Modifier.height(4.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("photo_privacy_note"),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.Lock,
          contentDescription = null,
          tint = colors.textSecondary,
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.avatar_photo_device_only),
          fontSize = 12.sp,
          color = colors.textSecondary,
          lineHeight = 16.sp
        )
      }
    }
    }
  }
}

@Composable
private fun PhotoActionRow(
  icon: ImageVector,
  label: String,
  tint: Color,
  textColor: Color,
  tag: String,
  subtitle: String? = null,
  enabled: Boolean = true,
  accessibilityLabel: String = label,
  onClick: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(12.dp))
      .accessibleFocusRing(RoundedCornerShape(12.dp))
      .clickable(enabled = enabled, onClick = onClick)
      .semantics {
        contentDescription = accessibilityLabel
        if (!enabled) disabled()
      }
      .testTag(tag),
    color = if (enabled) colors.surface else colors.surface.copy(alpha = 0.65f)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(20.dp)
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          fontSize = 15.sp,
          fontWeight = FontWeight.SemiBold,
          color = textColor
        )
        if (!subtitle.isNullOrBlank()) {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = subtitle,
            fontSize = 12.sp,
            color = colors.textSecondary
          )
        }
      }
    }
  }
}
