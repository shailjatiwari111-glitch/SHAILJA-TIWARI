package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.PasswordHasher
import com.example.data.local.UrlSecurityValidator
import com.example.data.model.AchievementShareCard
import com.example.data.model.SocialPlatform
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.AntiqueGoldPressed
import com.example.ui.theme.AppStrings
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.NavySurfaceRaised
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmIvoryMuted
import com.example.ui.theme.accessibleFocusRing

@Composable
fun ShareAchievementDialog(
  isVisible: Boolean,
  cardData: AchievementShareCard,
  onDismiss: () -> Unit,
  onPostToCommunityFeed: (caption: String, platform: SocialPlatform?) -> Unit
) {
  if (!isVisible) return

  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  val currentLanguage = LocalAppLanguage.current
  val clipboardManager = LocalClipboardManager.current
  var selectedPlatform by remember { mutableStateOf<SocialPlatform?>(SocialPlatform.LINKEDIN) }
  var customCaption by remember { mutableStateOf("") }
  var copiedToast by remember { mutableStateOf(false) }
  var showEnlargedQr by remember { mutableStateOf(false) }

  LaunchedEffect(selectedPlatform, cardData, currentLanguage) {
    customCaption = when (selectedPlatform) {
      SocialPlatform.LINKEDIN -> AppStrings.get(
        context,
        R.string.share_dialog_caption_linkedin,
        cardData.achievementTitle,
        cardData.scoreOrPoints,
        cardData.shareUrl
      )
      SocialPlatform.INSTAGRAM -> AppStrings.get(
        context,
        R.string.share_dialog_caption_instagram,
        cardData.achievementTitle,
        cardData.scoreOrPoints
      )
      SocialPlatform.FACEBOOK -> AppStrings.get(
        context,
        R.string.share_dialog_caption_facebook,
        cardData.achievementTitle,
        cardData.shareUrl
      )
      SocialPlatform.X_TWITTER -> AppStrings.get(
        context,
        R.string.share_dialog_caption_x,
        cardData.achievementTitle,
        cardData.scoreOrPoints,
        cardData.shareUrl
      )
      null -> AppStrings.get(
        context,
        R.string.share_dialog_caption_default,
        cardData.achievementTitle,
        cardData.scoreOrPoints,
        cardData.shareUrl
      )
    }
  }

  LocalizedDialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = colors.background,
      border = BorderStroke(1.dp, colors.borderSubtle),
      tonalElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 14.dp)
        .testTag("share_achievement_dialog")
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
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.share_dialog_title),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
            Text(
              text = stringResource(R.string.share_dialog_subtitle),
              fontSize = 12.sp,
              color = colors.textSecondary
            )
          }
          IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
            Icon(
              Icons.Default.Close,
              contentDescription = stringResource(R.string.common_close),
              tint = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = Color.Transparent),
          border = MsAttorneyTheme.cardBorder(),
          modifier = Modifier.fillMaxWidth()
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .background(
                brush = Brush.verticalGradient(
                  colors = listOf(colors.heroCardSurface, NavySurfaceRaised, colors.heroCardSurface)
                )
              )
              .padding(18.dp)
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                  .clip(RoundedCornerShape(20.dp))
                  .background(WarmIvory.copy(alpha = 0.12f))
                  .padding(horizontal = 10.dp, vertical = 4.dp)
              ) {
                Text(
                  text = "⚖️ ${stringResource(R.string.card_renderer_brand)}",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = GoldOnDark
                )
              }

              Spacer(modifier = Modifier.height(12.dp))

              Box(
                modifier = Modifier
                  .size(68.dp)
                  .clip(CircleShape)
                  .background(Brush.radialGradient(listOf(AntiqueGold, AntiqueGoldPressed)))
                  .border(3.dp, WarmIvory.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = cardData.badgeIcon,
                  fontSize = 32.sp
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              Text(
                text = cardData.achievementTitle,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = WarmIvory,
                textAlign = TextAlign.Center
              )
              Text(
                text = cardData.achievementDesc,
                fontSize = 11.sp,
                color = WarmIvoryMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
              )

              Spacer(modifier = Modifier.height(10.dp))

              Surface(
                shape = RoundedCornerShape(12.dp),
                color = AntiqueGold.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, GoldOnDark.copy(alpha = 0.55f))
              ) {
                Text(
                  text = cardData.scoreOrPoints,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = GoldOnDark,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
              }

              Spacer(modifier = Modifier.height(14.dp))

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(WarmIvory.copy(alpha = 0.08f))
                  .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.weight(1f)
                ) {
                  UserAvatar(
                    displayName = cardData.playerDisplayName,
                    avatarUri = cardData.playerAvatarUri,
                    avatarEmoji = cardData.playerAvatarEmoji,
                    size = 34.dp,
                    showRing = true
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text(
                      text = cardData.playerDisplayName,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = WarmIvory
                    )
                    Text(
                      text = cardData.playerGamerTag,
                      fontSize = 10.sp,
                      color = GoldOnDark
                    )
                  }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { showEnlargedQr = true }
                    .padding(4.dp)
                ) {
                  RealQrCodeCanvas(
                    data = cardData.shareUrl,
                    sizeDp = 42.dp
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Column {
                    Text(
                      text = stringResource(R.string.share_dialog_real_qr),
                      fontSize = 9.sp,
                      fontWeight = FontWeight.Bold,
                      color = GoldOnDark
                    )
                    Text(
                      text = stringResource(R.string.share_dialog_tap_scan),
                      fontSize = 8.sp,
                      color = WarmIvoryMuted
                    )
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = stringResource(R.string.share_dialog_select_dest),
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = colors.textPrimary,
          modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          SocialPlatform.entries.forEach { platform ->
            val isSelected = selectedPlatform == platform
            Surface(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { selectedPlatform = platform }
                .border(
                  width = if (isSelected) 2.dp else 1.dp,
                  color = if (isSelected) colors.infoAccent else colors.borderSubtle,
                  shape = RoundedCornerShape(12.dp)
                ),
              color = if (isSelected) colors.infoContainer else colors.surface
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
              ) {
                Text(text = platform.iconEmoji, fontSize = 18.sp)
                Text(
                  text = platform.displayName,
                  fontSize = 10.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  color = if (isSelected) colors.onInfoContainer else colors.textPrimary,
                  textAlign = TextAlign.Center
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = stringResource(R.string.share_dialog_edit_caption),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.share_dialog_chars_count, customCaption.length),
            fontSize = 10.sp,
            color = colors.textSecondary
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
          value = customCaption,
          onValueChange = { customCaption = it.take(PasswordHasher.MAX_POST_LENGTH) },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 90.dp)
            .accessibleFocusRing(RoundedCornerShape(12.dp))
            .testTag("share_caption_input"),
          textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
          shape = RoundedCornerShape(12.dp),
          colors = MsAttorneyTheme.outlinedFieldColors()
        )

        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stringResource(R.string.share_dialog_trademark_note),
          fontSize = 10.sp,
          color = colors.textSecondary,
          lineHeight = 13.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
          onClick = {
            onPostToCommunityFeed(customCaption, selectedPlatform)
            if (selectedPlatform == SocialPlatform.INSTAGRAM) {
              if (!com.example.ui.util.AchievementCardRenderer.launchShareCardWithImage(context, cardData, customCaption)) {
                shareToPlatform(context, selectedPlatform, customCaption, cardData.shareUrl)
              }
            } else {
              shareToPlatform(context, selectedPlatform, customCaption, cardData.shareUrl)
            }
            onDismiss()
          },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(RoundedCornerShape(12.dp))
            .testTag("share_now_button"),
          colors = MsAttorneyTheme.primaryButtonColors(),
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(
              R.string.share_dialog_share_to,
              selectedPlatform?.displayName ?: stringResource(R.string.share_dialog_all_apps)
            ),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
          onClick = {
            val launched = com.example.ui.util.AchievementCardRenderer.launchShareCardWithImage(
              context = context,
              card = cardData,
              caption = customCaption
            )
            if (!launched) {
              Toast.makeText(
                context,
                AppStrings.get(context, R.string.share_dialog_png_fallback_toast),
                Toast.LENGTH_SHORT
              ).show()
              shareNative(context, customCaption)
            }
          },
          colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
          border = MsAttorneyTheme.secondaryOutlinedBorder(),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(RoundedCornerShape(12.dp))
            .testTag("share_image_card_button"),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text(
            text = stringResource(R.string.share_dialog_share_png),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedButton(
            onClick = {
              clipboardManager.setText(AnnotatedString(customCaption))
              copiedToast = true
              Toast.makeText(
                context,
                AppStrings.get(context, R.string.share_dialog_caption_copied_toast),
                Toast.LENGTH_SHORT
              ).show()
            },
            colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
            border = MsAttorneyTheme.secondaryOutlinedBorder(),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .accessibleFocusRing(RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (copiedToast) {
                stringResource(R.string.me_copied_check)
              } else {
                stringResource(R.string.share_dialog_copy_text)
              },
              fontSize = 11.sp
            )
          }

          OutlinedButton(
            onClick = {
              shareNative(context, customCaption)
            },
            colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
            border = MsAttorneyTheme.secondaryOutlinedBorder(),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .accessibleFocusRing(RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp)
          ) {
            Text(text = stringResource(R.string.share_dialog_system_share), fontSize = 11.sp)
          }
        }
      }
    }
  }

  if (showEnlargedQr) {
    LocalizedDialog(onDismissRequest = { showEnlargedQr = false }) {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.background,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.padding(16.dp)
      ) {
        Column(
          modifier = Modifier
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = stringResource(R.string.share_dialog_qr_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.share_dialog_qr_sub),
            fontSize = 11.sp,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(16.dp))
          RealQrCodeCanvas(
            data = cardData.shareUrl,
            sizeDp = 200.dp
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = cardData.shareUrl,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.infoAccent,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(16.dp))
          Button(
            onClick = { showEnlargedQr = false },
            colors = MsAttorneyTheme.primaryButtonColors(),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .accessibleFocusRing(RoundedCornerShape(10.dp)),
            shape = RoundedCornerShape(10.dp)
          ) {
            Text(stringResource(R.string.share_dialog_done), fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

private fun shareToPlatform(
  context: Context,
  platform: SocialPlatform?,
  text: String,
  profileUrl: String
) {
  val safeCaption = PasswordHasher.sanitizeText(text, PasswordHasher.MAX_POST_LENGTH)
  val safeUrl = UrlSecurityValidator.validateHttpsUrl(profileUrl) ?: "https://msattorney.game"
  try {
    when (platform) {
      SocialPlatform.LINKEDIN -> {
        val encodedUrl = Uri.encode(safeUrl)
        val linkedInWeb = "https://www.linkedin.com/sharing/share-offsite/?url=$encodedUrl"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(linkedInWeb))
        context.startActivity(intent)
      }
      SocialPlatform.X_TWITTER -> {
        val encodedText = Uri.encode(safeCaption)
        val tweetUrl = "https://twitter.com/intent/tweet?text=$encodedText"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(tweetUrl))
        context.startActivity(intent)
      }
      SocialPlatform.FACEBOOK -> {
        val encodedUrl = Uri.encode(safeUrl)
        val encodedText = Uri.encode(safeCaption)
        val fbUrl = "https://www.facebook.com/sharer/sharer.php?u=$encodedUrl&quote=$encodedText"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fbUrl))
        context.startActivity(intent)
      }
      SocialPlatform.INSTAGRAM -> {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        clipboard.setPrimaryClip(
          android.content.ClipData.newPlainText(
            AppStrings.get(context, R.string.share_dialog_clipboard_label),
            safeCaption
          )
        )
        Toast.makeText(
          context,
          AppStrings.get(context, R.string.share_dialog_ig_opening_toast),
          Toast.LENGTH_SHORT
        ).show()
        val launchIntent = context.packageManager.getLaunchIntentForPackage("com.instagram.android")
        if (launchIntent != null) {
          context.startActivity(launchIntent)
        } else {
          shareNative(context, safeCaption)
        }
      }
      null -> {
        shareNative(context, safeCaption)
      }
    }
  } catch (_: Exception) {
    shareNative(context, safeCaption)
  }
}

private fun shareNative(context: Context, text: String) {
  try {
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, AppStrings.get(context, R.string.share_dialog_subject))
      putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(
      Intent.createChooser(intent, AppStrings.get(context, R.string.share_dialog_chooser_title))
    )
  } catch (_: Exception) {
    Toast.makeText(
      context,
      AppStrings.get(context, R.string.share_dialog_no_app_toast),
      Toast.LENGTH_SHORT
    ).show()
  }
}
