package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.AppStrings
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldOnDark
import com.example.ui.theme.LocalizedAlertDialog
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.NavySurfaceRaised
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.accessibleFocusRing

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrustAndComplianceDialog(
  isVisible: Boolean,
  onDismiss: () -> Unit,
  onResetAndDeleteData: () -> Unit,
  onExportDataJson: () -> Unit = {},
  userDisplayName: String = "Advocate"
) {
  if (!isVisible) return

  val colors = MsAttorneyTheme.colors
  var selectedSection by remember { mutableIntStateOf(0) } // 0: Privacy, 1: Free Guarantee & Terms, 2: Fair Play, 3: Age & Safety, 4: Data & Delete, 5: Support
  var showDeleteConfirmDialog by remember { mutableStateOf(false) }

  val sections = listOf(
    stringResource(R.string.trust_tab_privacy),
    stringResource(R.string.trust_tab_terms),
    stringResource(R.string.trust_tab_fair_play),
    stringResource(R.string.trust_tab_safety),
    stringResource(R.string.trust_tab_data),
    stringResource(R.string.trust_tab_support)
  )

  LocalizedDialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = colors.background,
      border = BorderStroke(1.dp, colors.borderSubtle),
      tonalElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp)
        .testTag("trust_compliance_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(colors.infoContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.Shield, contentDescription = null, tint = colors.onInfoContainer, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = stringResource(R.string.trust_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
              )
              Text(
                text = stringResource(R.string.trust_subtitle),
                fontSize = 11.sp,
                color = colors.textSecondary
              )
            }
          }
          IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.common_close), tint = colors.textPrimary)
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Wrapping Category Chips (no maxLines = 1 truncation for Hindi or 200% font scale)
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          sections.forEachIndexed { index, title ->
            val isSelected = selectedSection == index
            Surface(
              modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable { selectedSection = index }
                .then(
                  if (!isSelected) Modifier.border(1.dp, colors.borderSubtle, RoundedCornerShape(8.dp))
                  else Modifier
                ),
              color = if (isSelected) colors.primary else colors.surface
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
              ) {
                Text(
                  text = title,
                  fontSize = 11.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  color = if (isSelected) colors.onPrimary else colors.textPrimary,
                  textAlign = TextAlign.Center
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Section Content
        Column(
          modifier = Modifier
            .weight(1f, fill = false)
            .height(340.dp)
            .verticalScroll(rememberScrollState())
        ) {
          when (selectedSection) {
            0 -> PrivacyPolicySection()
            1 -> TermsAndFreeGuaranteeSection()
            2 -> FairPlayAndCommunitySection()
            3 -> AgeProtectionAndSafetySection()
            4 -> DataManagementSection(
              onExportDataJson = onExportDataJson,
              onTriggerDelete = { showDeleteConfirmDialog = true }
            )
            5 -> UserSupportAndGrievanceSection()
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
          onClick = onDismiss,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(RoundedCornerShape(12.dp)),
          colors = MsAttorneyTheme.primaryButtonColors(),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text(text = stringResource(R.string.trust_close_continue), fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }

  // Account & Data Deletion Confirmation Modal
  if (showDeleteConfirmDialog) {
    LocalizedAlertDialog(
      onDismissRequest = { showDeleteConfirmDialog = false },
      containerColor = colors.surfaceRaised,
      titleContentColor = colors.textPrimary,
      textContentColor = colors.textPrimary,
      icon = { Icon(Icons.Default.DeleteForever, contentDescription = null, tint = colors.onWarningContainer) },
      title = { Text(text = stringResource(R.string.trust_delete_title), fontWeight = FontWeight.Bold) },
      text = {
        Text(
          text = stringResource(R.string.trust_delete_body),
          fontSize = 12.sp,
          color = colors.textPrimary
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirmDialog = false
            onResetAndDeleteData()
            onDismiss()
          },
          colors = MsAttorneyTheme.secondaryButtonColors()
        ) {
          Text(stringResource(R.string.trust_delete_confirm), fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showDeleteConfirmDialog = false },
          colors = MsAttorneyTheme.secondaryOutlinedButtonColors()
        ) {
          Text(stringResource(R.string.common_cancel))
        }
      }
    )
  }
}

@Composable
private fun PrivacyPolicySection() {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    PolicyCard(
      title = stringResource(R.string.trust_privacy_card_title),
      icon = "🔒",
      content = stringResource(R.string.trust_privacy_card_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_privacy_b1_title),
      detail = stringResource(R.string.trust_privacy_b1_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_privacy_b2_title),
      detail = stringResource(R.string.trust_privacy_b2_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_privacy_b3_title),
      detail = stringResource(R.string.trust_privacy_b3_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_privacy_b4_title),
      detail = stringResource(R.string.trust_privacy_b4_body)
    )
  }
}

@Composable
private fun TermsAndFreeGuaranteeSection() {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    PolicyCard(
      title = stringResource(R.string.trust_terms_card_title),
      icon = "🎁",
      content = stringResource(R.string.trust_terms_card_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_terms_b1_title),
      detail = stringResource(R.string.trust_terms_b1_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_terms_b2_title),
      detail = stringResource(R.string.trust_terms_b2_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_terms_b3_title),
      detail = stringResource(R.string.trust_terms_b3_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_terms_b4_title),
      detail = stringResource(R.string.trust_terms_b4_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_terms_b5_title),
      detail = stringResource(R.string.trust_terms_b5_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_terms_b6_title),
      detail = stringResource(R.string.trust_terms_b6_body)
    )
  }
}

@Composable
private fun FairPlayAndCommunitySection() {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    PolicyCard(
      title = stringResource(R.string.trust_fair_card_title),
      icon = "⚖️",
      content = stringResource(R.string.trust_fair_card_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_fair_b1_title),
      detail = stringResource(R.string.trust_fair_b1_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_fair_b2_title),
      detail = stringResource(R.string.trust_fair_b2_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_fair_b3_title),
      detail = stringResource(R.string.trust_fair_b3_body)
    )
  }
}

@Composable
private fun AgeProtectionAndSafetySection() {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    PolicyCard(
      title = stringResource(R.string.trust_safety_card_title),
      icon = "🛡️",
      content = stringResource(R.string.trust_safety_card_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_safety_b1_title),
      detail = stringResource(R.string.trust_safety_b1_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_safety_b2_title),
      detail = stringResource(R.string.trust_safety_b2_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_safety_b3_title),
      detail = stringResource(R.string.trust_safety_b3_body)
    )
  }
}

@Composable
private fun DataManagementSection(
  onExportDataJson: () -> Unit,
  onTriggerDelete: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    PolicyCard(
      title = stringResource(R.string.trust_data_card_title),
      icon = "📂",
      content = stringResource(R.string.trust_data_card_body)
    )

    ComplianceBullet(
      title = stringResource(R.string.trust_data_portability_title),
      detail = stringResource(R.string.trust_data_portability_body)
    )

    OutlinedButton(
      onClick = onExportDataJson,
      colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
      border = MsAttorneyTheme.secondaryOutlinedBorder(),
      shape = RoundedCornerShape(10.dp),
      modifier = Modifier
        .fillMaxWidth()
        .accessibleFocusRing(RoundedCornerShape(10.dp))
        .testTag("export_data_json_button")
    ) {
      Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text(text = stringResource(R.string.trust_data_export_btn), fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }

    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = colors.warningContainer),
      border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.45f)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Text(
          text = stringResource(R.string.trust_data_erasure_title),
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          color = colors.onWarningContainer
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = stringResource(R.string.trust_data_erasure_body),
          fontSize = 11.sp,
          color = colors.onWarningContainer
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(
          onClick = onTriggerDelete,
          colors = MsAttorneyTheme.secondaryButtonColors(),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier
            .fillMaxWidth()
            .accessibleFocusRing(RoundedCornerShape(8.dp))
            .testTag("delete_account_data_button")
        ) {
          Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = stringResource(R.string.trust_data_erasure_btn), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun UserSupportAndGrievanceSection() {
  val colors = MsAttorneyTheme.colors
  val context = androidx.compose.ui.platform.LocalContext.current
  val defaultCareName = stringResource(R.string.customer_care_name)
  val defaultCareEmail = stringResource(R.string.customer_care_email)
  val fallbackAddressNotice = stringResource(R.string.customer_care_address_fallback)

  val careName = BuildConfig.CUSTOMER_CARE_NAME.trim().ifBlank { defaultCareName }
  val careEmail = BuildConfig.CUSTOMER_CARE_EMAIL.trim().ifBlank { defaultCareEmail }
  val careAddress = BuildConfig.CUSTOMER_CARE_ADDRESS.trim().ifBlank { fallbackAddressNotice }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    PolicyCard(
      title = stringResource(R.string.trust_support_card_title),
      icon = "📬",
      content = stringResource(R.string.trust_support_card_body)
    )

    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = colors.surface),
      border = BorderStroke(1.dp, colors.borderSubtle),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SupportItem(
          label = stringResource(R.string.trust_support_contact_label),
          value = careName
        )
        SupportItem(
          label = stringResource(R.string.trust_support_email_label),
          value = stringResource(R.string.trust_support_email_value, careEmail),
          testTag = "customer_care_email_item",
          onClick = {
            try {
              val subject = AppStrings.get(context, R.string.trust_support_email_subject)
              val chooserTitle = AppStrings.get(context, R.string.trust_support_email_chooser)
              val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$careEmail?subject=" + Uri.encode(subject))
              }
              context.startActivity(Intent.createChooser(intent, chooserTitle))
            } catch (_: Exception) {
              android.widget.Toast.makeText(
                context,
                AppStrings.get(context, R.string.help_no_email_app),
                android.widget.Toast.LENGTH_SHORT
              ).show()
            }
          }
        )
        SupportItem(
          label = stringResource(R.string.trust_support_address_label),
          value = careAddress
        )
        SupportItem(
          label = stringResource(R.string.trust_support_release_label),
          value = stringResource(
            R.string.trust_support_release_value,
            BuildConfig.VERSION_NAME,
            BuildConfig.VERSION_CODE
          )
        )
        SupportItem(
          label = stringResource(R.string.trust_support_response_label),
          value = stringResource(R.string.trust_support_response_value)
        )
      }
    }

    Text(
      text = stringResource(R.string.trust_support_disclaimer),
      fontSize = 10.sp,
      color = colors.textSecondary,
      lineHeight = 14.sp,
      modifier = Modifier.padding(horizontal = 4.dp)
    )
  }
}

@Composable
private fun PolicyCard(title: String, icon: String, content: String) {
  val colors = MsAttorneyTheme.colors
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = colors.heroCardSurface),
    border = MsAttorneyTheme.cardBorder(),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = icon, fontSize = 16.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = WarmIvory)
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(text = content, fontSize = 11.sp, color = WarmIvory, lineHeight = 16.sp)
    }
  }
}

@Composable
private fun ComplianceBullet(title: String, detail: String) {
  val colors = MsAttorneyTheme.colors
  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = colors.surface),
    border = BorderStroke(1.dp, colors.borderSubtle),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(10.dp)) {
      Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
      Spacer(modifier = Modifier.height(2.dp))
      Text(text = detail, fontSize = 11.sp, color = colors.textPrimary, lineHeight = 15.sp)
    }
  }
}

@Composable
private fun SupportItem(
  label: String,
  value: String,
  testTag: String? = null,
  onClick: (() -> Unit)? = null
) {
  val colors = MsAttorneyTheme.colors
  val baseModifier = Modifier
    .fillMaxWidth()
    .let { if (testTag != null) it.testTag(testTag) else it }
  Column(
    verticalArrangement = Arrangement.Center,
    modifier = if (onClick != null) {
      baseModifier
        .heightIn(min = 48.dp)
        .clickable { onClick() }
        .padding(vertical = 4.dp)
    } else {
      baseModifier
    }
  ) {
    Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = colors.textSecondary)
    Text(
      text = value,
      fontSize = 12.sp,
      fontWeight = FontWeight.Bold,
      color = if (onClick != null) colors.infoAccent else colors.textPrimary
    )
  }
}
