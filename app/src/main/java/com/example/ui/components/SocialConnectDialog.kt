package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Security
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UrlSecurityValidator
import com.example.data.model.ConnectedAccount
import com.example.data.model.SocialPlatform
import com.example.ui.theme.AppStrings
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.accessibleFocusRing

@Composable
fun SocialConnectDialog(
  isVisible: Boolean,
  connectedAccounts: List<ConnectedAccount>,
  gamerTag: String,
  onDismiss: () -> Unit,
  onToggleConnection: (platform: SocialPlatform, defaultHandle: String) -> Unit,
  onToggleAutoShare: (platform: SocialPlatform) -> Unit,
  onUpdateHandle: (platform: SocialPlatform, handle: String) -> Unit = { _, _ -> }
) {
  if (!isVisible) return

  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  var copiedLink by remember { mutableStateOf(false) }
  var editingPlatform by remember { mutableStateOf<SocialPlatform?>(null) }
  var customHandleInput by remember { mutableStateOf("") }

  val publicProfileUrl = "https://msattorney.game/player/${gamerTag.removePrefix("@")}"

  LocalizedDialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = colors.background,
      border = BorderStroke(1.dp, colors.borderSubtle),
      tonalElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 16.dp)
        .testTag("social_connect_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
          .verticalScroll(rememberScrollState())
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.social_connect_title),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
            Text(
              text = stringResource(R.string.social_connect_subtitle),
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
            Icon(
              Icons.Default.Security,
              contentDescription = null,
              tint = colors.onInfoContainer,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.social_connect_security_note),
              fontSize = 11.sp,
              color = colors.onInfoContainer,
              lineHeight = 15.sp
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = colors.surface),
          border = BorderStroke(1.dp, colors.borderSubtle),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            RealQrCodeCanvas(
              data = publicProfileUrl,
              sizeDp = 64.dp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.social_connect_public_link_title),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
              )
              Text(
                text = publicProfileUrl,
                fontSize = 11.sp,
                color = colors.infoAccent,
                fontWeight = FontWeight.Medium
              )
              Spacer(modifier = Modifier.height(6.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                  onClick = {
                    clipboardManager.setText(AnnotatedString(publicProfileUrl))
                    copiedLink = true
                    Toast.makeText(
                      context,
                      AppStrings.get(context, R.string.social_connect_link_copied_toast),
                      Toast.LENGTH_SHORT
                    ).show()
                  },
                  colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
                  border = MsAttorneyTheme.secondaryOutlinedBorder(),
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .accessibleFocusRing(RoundedCornerShape(8.dp)),
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                  Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(12.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = if (copiedLink) {
                      stringResource(R.string.me_copied_check)
                    } else {
                      stringResource(R.string.social_connect_copy)
                    },
                    fontSize = 10.sp
                  )
                }

                Button(
                  onClick = {
                    try {
                      val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                          Intent.EXTRA_SUBJECT,
                          AppStrings.get(context, R.string.social_connect_share_subject)
                        )
                        putExtra(
                          Intent.EXTRA_TEXT,
                          AppStrings.get(context, R.string.social_connect_share_text, publicProfileUrl)
                        )
                      }
                      context.startActivity(
                        Intent.createChooser(
                          intent,
                          AppStrings.get(context, R.string.social_connect_share_chooser)
                        )
                      )
                    } catch (_: Exception) {
                      Toast.makeText(
                        context,
                        AppStrings.get(context, R.string.social_connect_no_app_toast),
                        Toast.LENGTH_SHORT
                      ).show()
                    }
                  },
                  colors = MsAttorneyTheme.primaryButtonColors(),
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .accessibleFocusRing(RoundedCornerShape(8.dp)),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                  Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(12.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = stringResource(R.string.social_connect_share),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = stringResource(R.string.social_connect_accounts_header),
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SocialPlatform.entries.forEach { platform ->
            val account = connectedAccounts.firstOrNull { it.platform == platform }
            val isConnected = account?.isConnected == true
            val isEditing = editingPlatform == platform

            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (isConnected || isEditing) colors.surfaceRaised else colors.surface
              ),
              border = BorderStroke(
                width = if (isConnected || isEditing) 1.5.dp else 1.dp,
                color = if (isConnected || isEditing) colors.infoAccent else colors.borderSubtle
              ),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                      modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.infoContainer),
                      contentAlignment = Alignment.Center
                    ) {
                      Text(text = platform.iconEmoji, fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text(
                        text = platform.displayName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                      )
                      Text(
                        text = if (isConnected) {
                          account.handle.ifBlank { stringResource(R.string.social_connect_connected) }
                        } else {
                          stringResource(R.string.social_connect_not_connected)
                        },
                        fontSize = 11.sp,
                        color = if (isConnected) colors.infoAccent else colors.textSecondary
                      )
                    }
                  }

                  Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (isConnected) {
                      IconButton(
                        onClick = {
                          if (isEditing) {
                            editingPlatform = null
                          } else {
                            editingPlatform = platform
                            customHandleInput = account?.handle.orEmpty()
                          }
                        },
                        modifier = Modifier.size(48.dp)
                      ) {
                        Icon(
                          Icons.Default.Edit,
                          contentDescription = stringResource(R.string.social_connect_edit_cd),
                          tint = colors.textPrimary,
                          modifier = Modifier.size(18.dp)
                        )
                      }

                      if (account?.handle.orEmpty().isNotBlank()) {
                        IconButton(
                          onClick = {
                            openRealSocialProfile(context, platform, account!!.handle)
                          },
                          modifier = Modifier.size(48.dp)
                        ) {
                          Icon(
                            Icons.Default.OpenInBrowser,
                            contentDescription = stringResource(R.string.social_connect_open_cd),
                            tint = colors.infoAccent,
                            modifier = Modifier.size(18.dp)
                          )
                        }
                      }
                    }

                    Button(
                      onClick = {
                        if (isConnected) {
                          editingPlatform = null
                          onToggleConnection(platform, "")
                          Toast.makeText(
                            context,
                            AppStrings.get(context, R.string.social_connect_disconnected_toast, platform.displayName),
                            Toast.LENGTH_SHORT
                          ).show()
                        } else {
                          if (isEditing) {
                            editingPlatform = null
                          } else {
                            editingPlatform = platform
                            customHandleInput = account?.handle.orEmpty()
                          }
                        }
                      },
                      colors = MsAttorneyTheme.secondaryButtonColors(),
                      shape = RoundedCornerShape(8.dp),
                      modifier = Modifier
                        .heightIn(min = 48.dp)
                        .accessibleFocusRing(RoundedCornerShape(8.dp))
                        .testTag("social_connect_${platform.name.lowercase()}_button"),
                      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                      Text(
                        text = if (isConnected) {
                          stringResource(R.string.social_connect_disconnect)
                        } else if (isEditing) {
                          stringResource(R.string.common_cancel)
                        } else {
                          stringResource(R.string.social_connect_connect)
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                      )
                    }
                  }
                }

                if (isEditing) {
                  Spacer(modifier = Modifier.height(10.dp))
                  val hintExample = when (platform) {
                    SocialPlatform.LINKEDIN -> "@yourname or https://www.linkedin.com/in/yourname"
                    SocialPlatform.INSTAGRAM -> "@yourname or https://www.instagram.com/yourname"
                    SocialPlatform.FACEBOOK -> "your.name or https://www.facebook.com/your.name"
                    SocialPlatform.X_TWITTER -> "@yourname or https://x.com/yourname"
                  }
                  OutlinedTextField(
                    value = customHandleInput,
                    onValueChange = { customHandleInput = it },
                    label = {
                      Text(
                        stringResource(R.string.social_connect_handle_label, platform.displayName),
                        fontSize = 11.sp
                      )
                    },
                    placeholder = { Text(hintExample, fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier
                      .fillMaxWidth()
                      .accessibleFocusRing(RoundedCornerShape(10.dp))
                      .testTag("social_handle_input_${platform.name.lowercase()}"),
                    shape = RoundedCornerShape(10.dp),
                    colors = MsAttorneyTheme.outlinedFieldColors()
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    OutlinedButton(
                      onClick = { openPlatformHomeOrApp(context, platform) },
                      colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
                      border = MsAttorneyTheme.secondaryOutlinedBorder(),
                      shape = RoundedCornerShape(8.dp),
                      modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .accessibleFocusRing(RoundedCornerShape(8.dp))
                    ) {
                      Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(14.dp))
                      Spacer(modifier = Modifier.width(4.dp))
                      Text(stringResource(R.string.social_connect_open_app), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                      onClick = {
                        val safeUrl = UrlSecurityValidator.resolveSafeSocialProfileUrl(platform, customHandleInput)
                        if (safeUrl != null) {
                          onUpdateHandle(platform, safeUrl)
                          editingPlatform = null
                          Toast.makeText(
                            context,
                            AppStrings.get(context, R.string.social_connect_linked_toast, platform.displayName, safeUrl),
                            Toast.LENGTH_SHORT
                          ).show()
                        } else {
                          Toast.makeText(
                            context,
                            AppStrings.get(context, R.string.social_connect_invalid_handle_toast, hintExample),
                            Toast.LENGTH_LONG
                          ).show()
                        }
                      },
                      colors = MsAttorneyTheme.primaryButtonColors(),
                      shape = RoundedCornerShape(8.dp),
                      modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .accessibleFocusRing(RoundedCornerShape(8.dp))
                        .testTag("social_save_${platform.name.lowercase()}_button")
                    ) {
                      Text(stringResource(R.string.social_connect_save_connect), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                  }
                }

                if (isConnected) {
                  Spacer(modifier = Modifier.height(8.dp))
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = stringResource(R.string.social_connect_auto_suggest),
                      fontSize = 11.sp,
                      color = colors.textSecondary,
                      modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                      checked = account?.autoShareMilestones == true,
                      onCheckedChange = { onToggleAutoShare(platform) },
                      colors = SwitchDefaults.colors(
                        checkedThumbColor = if (colors.isDark) DeepNavy else WarmIvory,
                        checkedTrackColor = if (colors.isDark) colors.infoAccent else DeepNavy,
                        uncheckedThumbColor = colors.textSecondary,
                        uncheckedTrackColor = colors.surface,
                        uncheckedBorderColor = colors.border
                      )
                    )
                  }
                }
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = stringResource(R.string.social_connect_trademark_footer),
          fontSize = 10.sp,
          color = colors.textSecondary,
          lineHeight = 14.sp
        )
      }
    }
  }
}

private fun openPlatformHomeOrApp(context: Context, platform: SocialPlatform) {
  val (packageName, fallbackWebUrl) = when (platform) {
    SocialPlatform.LINKEDIN -> "com.linkedin.android" to "https://www.linkedin.com/"
    SocialPlatform.INSTAGRAM -> "com.instagram.android" to "https://www.instagram.com/"
    SocialPlatform.FACEBOOK -> "com.facebook.katana" to "https://www.facebook.com/"
    SocialPlatform.X_TWITTER -> "com.twitter.android" to "https://x.com/"
  }
  try {
    val nativeIntent = context.packageManager.getLaunchIntentForPackage(packageName)
    if (nativeIntent != null) {
      context.startActivity(nativeIntent)
      return
    }
  } catch (_: Exception) {
    // Fall back to HTTPS browser URL
  }
  try {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(fallbackWebUrl)))
  } catch (_: Exception) {
    Toast.makeText(
      context,
      AppStrings.get(context, R.string.social_connect_unable_open_toast, platform.displayName),
      Toast.LENGTH_SHORT
    ).show()
  }
}

private fun openRealSocialProfile(context: Context, platform: SocialPlatform, handle: String) {
  val safeUrl = UrlSecurityValidator.resolveSafeSocialProfileUrl(platform, handle)
  if (safeUrl == null) {
    Toast.makeText(
      context,
      AppStrings.get(context, R.string.social_connect_unsafe_url_toast),
      Toast.LENGTH_SHORT
    ).show()
    return
  }
  try {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))
    context.startActivity(intent)
  } catch (_: Exception) {
    Toast.makeText(
      context,
      AppStrings.get(context, R.string.social_connect_no_browser_toast),
      Toast.LENGTH_SHORT
    ).show()
  }
}
