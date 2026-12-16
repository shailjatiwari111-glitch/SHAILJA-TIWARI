package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.datasource.HelpSeed
import com.example.data.local.UrlSecurityValidator
import com.example.data.model.HelpGroup
import com.example.ui.components.help.ActionDebouncer
import com.example.ui.components.help.DialHelper
import com.example.ui.components.help.EmergencyBanner
import com.example.ui.components.help.HelplineCard
import com.example.ui.components.help.SituationGuideCard
import com.example.ui.components.help.filterHelplines
import com.example.ui.components.help.isVerifiedStale
import com.example.ui.theme.AppStrings
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.accessibleFocusRing
import com.example.ui.theme.appScreenBackground

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HelpSafetyScreen(
  selectedSituationId: String? = null,
  onSelectSituation: (String?) -> Unit = {},
  onNavigateBack: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  val language = LocalAppLanguage.current
  val clipboardManager = LocalClipboardManager.current
  var searchQuery by rememberSaveable { mutableStateOf("") }
  val debouncer = remember { ActionDebouncer(windowMs = 500L) }

  val filteredHelplines = remember(searchQuery, selectedSituationId) {
    filterHelplines(
      helplines = HelpSeed.helplines,
      query = searchQuery,
      situationId = selectedSituationId,
      situations = HelpSeed.situations
    )
  }

  val activeSituation = remember(selectedSituationId) {
    HelpSeed.situations.firstOrNull { it.id == selectedSituationId }
  }

  val groupedHelplines = remember(filteredHelplines, selectedSituationId) {
    if (selectedSituationId != null) {
      emptyMap()
    } else {
      HelpGroup.entries.mapNotNull { group ->
        val list = filteredHelplines.filter { it.category.group == group }
        if (list.isEmpty()) null else group to list
      }.toMap()
    }
  }

  fun copyNumber(number: String, showToast: Boolean = true) {
    clipboardManager.setText(AnnotatedString(number))
    if (showToast) {
      Toast.makeText(
        context,
        AppStrings.get(context, R.string.help_copied_toast, number),
        Toast.LENGTH_SHORT
      ).show()
    }
  }

  fun dialNumber(number: String) {
    if (!debouncer.allow()) return
    DialHelper.openDialerOrCopy(
      context = context,
      rawNumber = number,
      clipboardCopy = { copyNumber(it, showToast = false) },
      onFallbackMessage = { msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }
    )
  }

  fun openSafeUrl(rawUrl: String) {
    if (!debouncer.allow()) return
    val safeUrl = UrlSecurityValidator.validateHelplineSiteUrl(rawUrl)
    if (safeUrl == null) {
      Toast.makeText(
        context,
        AppStrings.get(context, R.string.help_untrusted_link),
        Toast.LENGTH_SHORT
      ).show()
      return
    }
    try {
      context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
    } catch (_: Exception) {
      Toast.makeText(
        context,
        AppStrings.get(context, R.string.help_no_browser),
        Toast.LENGTH_SHORT
      ).show()
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .appScreenBackground()
      .testTag("help_safety_screen"),
    contentAlignment = Alignment.TopCenter
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp)
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onNavigateBack,
          modifier = Modifier
            .size(48.dp)
            .accessibleFocusRing()
            .testTag("help_back_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.common_back),
            tint = colors.textPrimary
          )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.help_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() }
          )
          Text(
            text = stringResource(R.string.help_subtitle),
            fontSize = 12.sp,
            color = colors.textSecondary
          )
        }
      }

      // Pinned 112 Emergency Banner — always visible even while scrolling
      EmergencyBanner(onDial112 = { dialNumber("112") })

      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        singleLine = true,
        colors = MsAttorneyTheme.outlinedFieldColors(),
        shape = RoundedCornerShape(14.dp),
        leadingIcon = {
          Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = colors.textSecondary
          )
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { searchQuery = "" },
              modifier = Modifier
                .size(48.dp)
                .testTag("help_search_clear")
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(R.string.help_clear_search_cd),
                tint = colors.textSecondary
              )
            }
          }
        },
        placeholder = {
          Text(
            text = stringResource(R.string.help_search_hint),
            fontSize = 13.sp,
            color = colors.textSecondary
          )
        },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("help_search_input")
      )

      LazyColumn(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .testTag("help_helplines_list"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        item(key = "situation_picker") {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = stringResource(R.string.help_what_happened),
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary,
              modifier = Modifier.semantics { heading() }
            )

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              val isAllSelected = selectedSituationId == null
              Surface(
                shape = RoundedCornerShape(50),
                color = if (isAllSelected) colors.primary else colors.surface,
                border = BorderStroke(
                  width = if (isAllSelected) 2.dp else 1.dp,
                  color = if (isAllSelected) colors.accentGold else colors.borderSubtle
                ),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(50))
                  .accessibleFocusRing(RoundedCornerShape(50))
                  .clickable { onSelectSituation(null) }
                  .testTag("help_situation_all")
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                  Text(
                    text = stringResource(R.string.help_show_all),
                    fontSize = 12.sp,
                    fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isAllSelected) colors.onPrimary else colors.textPrimary
                  )
                }
              }

              HelpSeed.situations.forEach { situation ->
                val isSelected = selectedSituationId == situation.id
                Surface(
                  shape = RoundedCornerShape(50),
                  color = if (isSelected) colors.primary else colors.surface,
                  border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) colors.accentGold else colors.borderSubtle
                  ),
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .accessibleFocusRing(RoundedCornerShape(50))
                    .clickable {
                      onSelectSituation(if (isSelected) null else situation.id)
                    }
                    .testTag("help_situation_${situation.id}")
                ) {
                  Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                  ) {
                    Text(
                      text = situation.localizedLabel(language),
                      fontSize = 12.sp,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                      color = if (isSelected) colors.onPrimary else colors.textPrimary
                    )
                  }
                }
              }
            }
          }
        }

        if (activeSituation != null) {
          item(key = "situation_guide_${activeSituation.id}") {
            SituationGuideCard(situation = activeSituation)
          }
        }

        if (filteredHelplines.isEmpty()) {
          item(key = "empty_search_state") {
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = colors.surface),
              border = MsAttorneyTheme.cardBorder(),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("help_empty_state")
            ) {
              Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Text(
                  text = stringResource(R.string.help_empty_search),
                  fontSize = 14.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = colors.textPrimary
                )
              }
            }
          }
        } else if (selectedSituationId != null) {
          items(filteredHelplines, key = { it.id }) { helpline ->
            HelplineCard(
              helpline = helpline,
              isStale = isVerifiedStale(helpline.verifiedDate),
              onCall = { number -> dialNumber(number) },
              onCopy = { number -> if (debouncer.allow()) copyNumber(number) },
              onOpenOfficialSite = { url -> openSafeUrl(url) },
              onOpenSource = { url -> openSafeUrl(url) }
            )
          }
        } else {
          groupedHelplines.forEach { (group, groupItems) ->
            item(key = "group_header_${group.name}") {
              Text(
                text = group.localizedTitle(language),
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.textPrimary,
                modifier = Modifier
                  .padding(top = 6.dp)
                  .semantics { heading() }
                  .testTag("help_group_${group.name.lowercase()}")
              )
            }
            items(groupItems, key = { it.id }) { helpline ->
              HelplineCard(
                helpline = helpline,
                isStale = isVerifiedStale(helpline.verifiedDate),
                onCall = { number -> dialNumber(number) },
                onCopy = { number -> if (debouncer.allow()) copyNumber(number) },
                onOpenOfficialSite = { url -> openSafeUrl(url) },
                onOpenSource = { url -> openSafeUrl(url) }
              )
            }
          }
        }

        item(key = "help_footer") {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceRaised),
            border = MsAttorneyTheme.cardBorder(),
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 6.dp)
              .testTag("help_footer_disclaimer")
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Shield,
                  contentDescription = null,
                  tint = colors.infoAccent,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = stringResource(R.string.help_footer_title),
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = colors.textPrimary
                )
              }
              Text(
                text = stringResource(R.string.help_footer_body),
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = colors.textSecondary
              )

              val supportEmail = BuildConfig.CUSTOMER_CARE_EMAIL.trim()
                .ifBlank { context.getString(R.string.customer_care_email) }
              OutlinedButton(
                onClick = {
                  val tag = selectedSituationId ?: "general"
                  val subject = Uri.encode(AppStrings.get(context, R.string.help_report_subject, tag))
                  try {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                      data = Uri.parse("mailto:$supportEmail?subject=$subject")
                    }
                    context.startActivity(
                      Intent.createChooser(
                        intent,
                        AppStrings.get(context, R.string.help_report_wrong_number)
                      )
                    )
                  } catch (_: Exception) {
                    Toast.makeText(
                      context,
                      AppStrings.get(context, R.string.help_no_email_app),
                      Toast.LENGTH_SHORT
                    ).show()
                  }
                },
                colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
                border = MsAttorneyTheme.secondaryOutlinedBorder(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .accessibleFocusRing(RoundedCornerShape(10.dp))
                  .testTag("help_report_wrong_number")
              ) {
                Text(
                  text = stringResource(R.string.help_report_wrong_number),
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold
                )
              }
            }
          }
        }
      }
    }
  }
}
