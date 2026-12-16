package com.example.ui.components.help

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.HelpSituation
import com.example.data.model.Helpline
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.accessibleFocusRing

@Composable
fun EmergencyBanner(
  onDial112: () -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = MsAttorneyTheme.colors
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = colors.errorContainer,
    border = BorderStroke(1.5.dp, colors.error),
    modifier = modifier
      .fillMaxWidth()
      .testTag("help_emergency_banner")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(
        modifier = Modifier
          .weight(1f)
          .padding(end = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
      ) {
        Text(
          text = stringResource(R.string.help_emergency_title),
          fontSize = 15.sp,
          fontWeight = FontWeight.ExtraBold,
          color = colors.onErrorContainer
        )
        Text(
          text = stringResource(R.string.help_emergency_sub),
          fontSize = 12.sp,
          lineHeight = 16.sp,
          color = colors.onErrorContainer
        )
      }

      val dial112Desc = stringResource(R.string.help_dial_112_cd)
      Button(
        onClick = onDial112,
        colors = ButtonDefaults.buttonColors(
          containerColor = colors.error,
          contentColor = colors.onError
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .accessibleFocusRing(RoundedCornerShape(12.dp))
          .semantics {
            contentDescription = dial112Desc
          }
          .testTag("help_banner_dial_112")
      ) {
        Icon(
          imageVector = Icons.Default.Call,
          contentDescription = null,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.help_dial_112),
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
}

@Composable
fun SituationGuideCard(
  situation: HelpSituation,
  modifier: Modifier = Modifier
) {
  val colors = MsAttorneyTheme.colors
  val language = LocalAppLanguage.current
  val situationLabel = situation.localizedLabel(language)
  val firstSteps = situation.localizedFirstSteps(language)
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = colors.infoContainer),
    border = MsAttorneyTheme.cardBorder(),
    modifier = modifier
      .fillMaxWidth()
      .testTag("help_situation_guide_card")
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Text(
        text = stringResource(R.string.help_first_steps_prefix, situationLabel),
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = colors.onInfoContainer
      )
      firstSteps.forEachIndexed { idx, step ->
        Text(
          text = "${idx + 1}. $step",
          fontSize = 13.sp,
          lineHeight = 19.sp,
          color = colors.onInfoContainer
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HelplineCard(
  helpline: Helpline,
  isStale: Boolean,
  onCall: (String) -> Unit,
  onCopy: (String) -> Unit,
  onOpenOfficialSite: (String) -> Unit,
  onOpenSource: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = MsAttorneyTheme.colors
  val language = LocalAppLanguage.current
  val verifiedLabel = formatVerifiedDate(helpline.verifiedDate, language)
  val helplineName = helpline.localizedName(language)
  val helplineHours = helpline.localizedHours(language)
  val helplineWhenToCall = helpline.localizedWhenToCall(language)
  val helplineCategoryTitle = helpline.category.localizedTitle(language)
  val spokenMain = spokenNumber(helpline.number)
  val numberDesc = stringResource(R.string.help_number_cd, helplineName, spokenMain)
  val callDesc = stringResource(R.string.help_call_cd, helplineName, spokenMain)
  val copyDesc = stringResource(R.string.help_copy_cd, helplineName, spokenMain)

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = colors.surface),
    border = MsAttorneyTheme.cardBorder(),
    modifier = modifier
      .fillMaxWidth()
      .testTag("helpline_card_${helpline.id}")
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = colors.infoContainer,
          border = MsAttorneyTheme.cardBorder()
        ) {
          Text(
            text = helplineCategoryTitle,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onInfoContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = colors.surfaceRaised,
          border = MsAttorneyTheme.cardBorder()
        ) {
          Text(
            text = helplineHours,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
          )
        }
      }

      Text(
        text = "${helpline.iconEmoji} $helplineName",
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = colors.textPrimary
      )

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = helpline.number,
          fontSize = 28.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = MsAttorneyTheme.hindiAwareLetterSpacing(1.sp),
          color = colors.textPrimary,
          modifier = Modifier
            .semantics {
              contentDescription = numberDesc
            }
            .testTag("helpline_number_${helpline.id}")
        )
        helpline.altNumber?.let { alt ->
          val altDesc = stringResource(R.string.help_alt_number_cd, spokenNumber(alt))
          Text(
            text = stringResource(R.string.help_also_number, alt),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textSecondary,
            modifier = Modifier
              .semantics {
                contentDescription = altDesc
              }
              .testTag("helpline_alt_${helpline.id}")
          )
        }
      }

      Text(
        text = helplineWhenToCall,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = colors.textSecondary
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Button(
          onClick = { onCall(helpline.number) },
          colors = MsAttorneyTheme.primaryButtonColors(),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .accessibleFocusRing(RoundedCornerShape(10.dp))
            .semantics {
              contentDescription = callDesc
            }
            .testTag("helpline_call_${helpline.id}")
        ) {
          Icon(
            imageVector = Icons.Default.Call,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.help_call),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
          )
        }

        OutlinedButton(
          onClick = { onCopy(helpline.number) },
          colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
          border = MsAttorneyTheme.secondaryOutlinedBorder(),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .accessibleFocusRing(RoundedCornerShape(10.dp))
            .semantics {
              contentDescription = copyDesc
            }
            .testTag("helpline_copy_${helpline.id}")
        ) {
          Icon(
            imageVector = Icons.Default.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(15.dp)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = stringResource(R.string.help_copy),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
          )
        }

        OutlinedButton(
          onClick = { onOpenOfficialSite(helpline.officialUrl) },
          colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
          border = MsAttorneyTheme.secondaryOutlinedBorder(),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .accessibleFocusRing(RoundedCornerShape(10.dp))
            .testTag("helpline_official_${helpline.id}")
        ) {
          Text(
            text = stringResource(R.string.help_official_site),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
          )
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(14.dp)
          )
        }

        TextButton(
          onClick = { onOpenSource(helpline.sourceUrl) },
          modifier = Modifier
            .heightIn(min = 48.dp)
            .accessibleFocusRing(RoundedCornerShape(10.dp))
            .testTag("helpline_source_${helpline.id}")
        ) {
          Text(
            text = stringResource(R.string.help_source),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.infoAccent,
            textDecoration = TextDecoration.Underline
          )
        }
      }

      helpline.altNumber?.let { alt ->
        val callAltDesc = stringResource(R.string.help_call_alt_cd, spokenNumber(alt))
        OutlinedButton(
          onClick = { onCall(alt) },
          colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
          border = MsAttorneyTheme.secondaryOutlinedBorder(),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .accessibleFocusRing(RoundedCornerShape(10.dp))
            .semantics {
              contentDescription = callAltDesc
            }
            .testTag("helpline_call_alt_${helpline.id}")
        ) {
          Icon(
            imageVector = Icons.Default.Call,
            contentDescription = null,
            modifier = Modifier.size(15.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.help_call_alt, alt),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
          )
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = colors.surfaceRaised,
          border = MsAttorneyTheme.cardBorder(),
          modifier = Modifier.testTag("helpline_verified_${helpline.id}")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Verified,
              contentDescription = null,
              tint = colors.infoAccent,
              modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = stringResource(R.string.help_verified_date, verifiedLabel),
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.textSecondary
            )
          }
        }

        if (isStale) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = colors.warningContainer,
            border = BorderStroke(1.dp, colors.warning),
            modifier = Modifier.testTag("helpline_stale_${helpline.id}")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = colors.onWarningContainer,
                modifier = Modifier.size(13.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = stringResource(R.string.help_stale_warning),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onWarningContainer
              )
            }
          }
        }
      }
    }
  }
}
