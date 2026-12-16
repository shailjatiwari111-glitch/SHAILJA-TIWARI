package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.FeatureFlags
import com.example.R
import com.example.data.datasource.HelpSeed
import com.example.data.local.UrlSecurityValidator
import com.example.data.model.CaseNote
import com.example.data.model.LessonBrief
import com.example.data.model.LessonNode
import com.example.data.model.LessonType
import com.example.data.model.PathTrack
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.PreserveAppLanguage
import com.example.ui.theme.accessibleFocusRing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonBriefSheet(
  node: LessonNode,
  brief: LessonBrief,
  track: PathTrack,
  onDismiss: () -> Unit,
  onStartQuiz: () -> Unit,
  onOpenHelpSafety: ((String) -> Unit)? = null
) {
  val colors = MsAttorneyTheme.colors
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = colors.surface,
    contentColor = colors.textPrimary,
    modifier = Modifier.testTag("lesson_brief_sheet")
  ) {
    PreserveAppLanguage {
      LessonBriefContent(
        node = node,
        brief = brief,
        track = track,
        onDismiss = onDismiss,
        onStartQuiz = onStartQuiz,
        onOpenHelpSafety = onOpenHelpSafety
      )
    }
  }
}

@Composable
fun LessonBriefContent(
  node: LessonNode,
  brief: LessonBrief,
  track: PathTrack,
  onDismiss: () -> Unit,
  onStartQuiz: () -> Unit,
  onOpenHelpSafety: ((String) -> Unit)? = null
) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  val currentLanguage = LocalAppLanguage.current
  val isChambers = track == PathTrack.CHAMBERS
  val topicAccent = colors.topicAccent(node.category)
  val topicContainer = colors.topicContainer(node.category)
  val onTopicContainer = colors.onTopicContainer(node.category)
  val primarySourceLabel = brief.sources.firstOrNull()?.localizedLabel(currentLanguage)
    ?: stringResource(R.string.brief_official_source_default)

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp)
      .padding(bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
      if (isChambers) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = colors.chambersBannerBg,
          border = BorderStroke(1.dp, colors.accentGold),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = stringResource(
                  R.string.brief_chambers_header,
                  node.category.localizedTitle(context).uppercase()
                ),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = MsAttorneyTheme.hindiAwareLetterSpacing(1.6.sp),
                color = colors.streakChipFg
              )
              Surface(
                shape = RoundedCornerShape(50),
                color = colors.chambersSealBg,
                border = BorderStroke(1.dp, colors.accentGold),
                modifier = Modifier.testTag("chambers_verified_seal")
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = stringResource(R.string.brief_verified_cd),
                    tint = colors.chambersSealFg,
                    modifier = Modifier.size(12.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = stringResource(R.string.common_verified),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.chambersSealFg
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = colors.accentGold)
            Spacer(modifier = Modifier.height(10.dp))

            Text(
              text = brief.localizedHeadline(currentLanguage),
              fontFamily = MsAttorneyTheme.displayFontFamily,
              fontSize = 21.sp,
              lineHeight = 28.sp,
              fontWeight = FontWeight.Bold,
              color = colors.onNavSelected
            )
            val subText = node.localizedSubtitle(currentLanguage)
            if (subText.isNotBlank()) {
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = subText,
                fontSize = 12.sp,
                color = colors.onNavUnselected
              )
            }
          }
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          val lessonTypeLabel = when (node.lessonType) {
            LessonType.WORD -> stringResource(R.string.lesson_type_word)
            LessonType.DOCUMENT -> stringResource(R.string.lesson_type_document)
            LessonType.CONCEPT -> stringResource(R.string.lesson_type_concept)
            LessonType.RIGHTS -> stringResource(R.string.lesson_type_rights)
            LessonType.NEWS -> stringResource(R.string.lesson_type_news)
            LessonType.STATUTE -> stringResource(R.string.lesson_type_statute)
            LessonType.CASE -> stringResource(R.string.lesson_type_case)
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Surface(
              shape = RoundedCornerShape(50),
              color = topicContainer,
              border = BorderStroke(1.dp, topicAccent)
            ) {
              Text(
                text = "${node.iconEmoji} $lessonTypeLabel",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = onTopicContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
              )
            }
            Text(
              text = node.category.localizedTitle(context),
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.textSecondary
            )
          }

          Text(
            text = brief.localizedHeadline(currentLanguage),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = colors.textPrimary
          )
        }
      }

      if (currentLanguage == AppLanguage.HINDI && !brief.hasHindiTranslation()) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = colors.goldContainer,
          border = BorderStroke(1.dp, colors.accentGold),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("hindi_english_only_chip")
        ) {
          Text(
            text = stringResource(R.string.brief_english_only_notice),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.onGoldContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
          )
        }
      }

      brief.localizedKeyWord(currentLanguage)?.takeIf { it.isNotBlank() }?.let { kw ->
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = colors.infoContainer,
          border = MsAttorneyTheme.cardBorder(),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = stringResource(R.string.brief_key_legal_term),
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = MsAttorneyTheme.hindiAwareLetterSpacing(1.sp),
              color = colors.infoAccent
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = kw,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = colors.onInfoContainer
            )
          }
        }
      }

      BriefSectionCard(
        title = if (isChambers) {
          stringResource(R.string.brief_core_principles)
        } else {
          stringResource(R.string.brief_key_takeaways)
        },
        isChambers = isChambers
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          brief.localizedKeyPoints(currentLanguage).forEach { point ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.Top
            ) {
              Text(
                text = "•",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isChambers) colors.goldTextOnLight else topicAccent,
                modifier = Modifier.padding(end = 8.dp)
              )
              Text(
                text = point,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
              )
            }
          }
        }
      }

      brief.localizedExample(currentLanguage)?.takeIf { it.isNotBlank() }?.let { exampleText ->
        BriefSectionCard(title = stringResource(R.string.brief_everyday_example), isChambers = isChambers) {
          Text(
            text = exampleText,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = colors.textPrimary
          )
        }
      }

      brief.localizedDocPeek(currentLanguage)?.takeIf { it.isNotBlank() }?.let { peek ->
        BriefSectionCard(title = stringResource(R.string.brief_doc_peek), isChambers = isChambers) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.surfaceRaised,
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("brief_doc_peek_box")
          ) {
            Text(
              text = peek,
              fontSize = 12.sp,
              lineHeight = 18.sp,
              fontStyle = FontStyle.Italic,
              color = colors.textPrimary,
              modifier = Modifier.padding(12.dp)
            )
          }
        }
      }

      brief.localizedWhatItMeansForYou(currentLanguage)?.takeIf { it.isNotBlank() }?.let { meaning ->
        BriefSectionCard(title = stringResource(R.string.brief_what_it_means), isChambers = isChambers) {
          Text(
            text = meaning,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = colors.textPrimary
          )
        }
      }

      val provisions = brief.localizedProvisions(currentLanguage)
      if (provisions.isNotEmpty()) {
        BriefSectionCard(title = stringResource(R.string.brief_statutory_provisions), isChambers = isChambers) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            provisions.forEach { provision ->
              Text(
                text = "• $provision",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = colors.textPrimary
              )
            }
          }
        }
      }

      if (brief.cases.isNotEmpty()) {
        BriefSectionCard(title = stringResource(R.string.brief_leading_cases), isChambers = isChambers) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            brief.cases.forEach { note ->
              CaseNoteRow(note = note, language = currentLanguage)
            }
          }
        }
      }

      val traps = brief.localizedCommonTraps(currentLanguage)
      if (traps.isNotEmpty()) {
        BriefSectionCard(title = stringResource(R.string.brief_common_traps), isChambers = isChambers) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            traps.forEach { trap ->
              Text(
                text = "⚠ $trap",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = colors.textPrimary
              )
            }
          }
        }
      }

      brief.localizedMemoryHook(currentLanguage)?.takeIf { it.isNotBlank() }?.let { hook ->
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = colors.goldContainer,
          border = BorderStroke(1.dp, colors.accentGold),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = stringResource(R.string.brief_memory_hook),
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = MsAttorneyTheme.hindiAwareLetterSpacing(1.sp),
              color = colors.onGoldContainer
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = hook,
              fontSize = 13.sp,
              lineHeight = 19.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.onGoldContainer
            )
          }
        }
      }

      if (brief.sources.isNotEmpty()) {
        BriefSectionCard(title = stringResource(R.string.brief_official_sources), isChambers = isChambers) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            brief.sources.forEach { source ->
              val srcLabel = source.localizedLabel(currentLanguage)
              val srcRef = source.localizedReference(currentLanguage)
              val safeUrl = source.url?.let { UrlSecurityValidator.validateOfficialSourceUrl(it) }
              if (safeUrl != null) {
                val openSourceDesc = stringResource(R.string.brief_open_source_cd, srcLabel, srcRef)
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                      runCatching {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))
                        context.startActivity(intent)
                      }
                    }
                    .padding(horizontal = 4.dp, vertical = 6.dp)
                    .semantics {
                      contentDescription = openSourceDesc
                    },
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = srcLabel,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = colors.infoAccent,
                      textDecoration = TextDecoration.Underline
                    )
                    Text(
                      text = srcRef,
                      fontSize = 11.sp,
                      color = colors.textSecondary
                    )
                  }
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    tint = colors.infoAccent,
                    modifier = Modifier.size(16.dp)
                  )
                }
              } else {
                Column(modifier = Modifier.padding(vertical = 2.dp)) {
                  Text(
                    text = srcLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                  )
                  Text(
                    text = srcRef,
                    fontSize = 11.sp,
                    color = colors.textSecondary
                  )
                }
              }
            }
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = stringResource(R.string.brief_verified_footer, brief.verifiedDate, primarySourceLabel),
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          color = colors.textSecondary,
          modifier = Modifier.testTag("brief_verified_footer")
        )
        Text(
          text = stringResource(R.string.common_disclaimer_info_only),
          fontSize = 11.sp,
          color = colors.textSecondary,
          modifier = Modifier.testTag("brief_disclaimer_footer")
        )
      }

      val linkedSituationId = HelpSeed.lessonHelp[node.id]
      if (FeatureFlags.enableHelpSafety && linkedSituationId != null && onOpenHelpSafety != null) {
        TextButton(
          onClick = { onOpenHelpSafety(linkedSituationId) },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(RoundedCornerShape(10.dp))
            .testTag("brief_need_help_button")
        ) {
          Text(
            text = stringResource(R.string.brief_need_help_button),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = colors.infoAccent
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .accessibleFocusRing(RoundedCornerShape(12.dp))
            .testTag("brief_read_later_button"),
          shape = RoundedCornerShape(12.dp),
          colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
          border = MsAttorneyTheme.secondaryOutlinedBorder()
        ) {
          Text(
            text = stringResource(R.string.brief_read_later),
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
          )
        }

        Button(
          onClick = onStartQuiz,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .accessibleFocusRing(RoundedCornerShape(12.dp))
            .testTag("brief_start_quiz_button"),
          shape = RoundedCornerShape(12.dp),
          colors = MsAttorneyTheme.primaryButtonColors()
        ) {
          Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.brief_start_quiz),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
          )
        }
      }
    }
}

@Composable
private fun BriefSectionCard(
  title: String,
  isChambers: Boolean,
  content: @Composable () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isChambers) colors.chambersPaperSurface else colors.surfaceRaised
    ),
    border = MsAttorneyTheme.cardBorder(),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(IntrinsicSize.Min)
    ) {
      if (isChambers) {
        Box(
          modifier = Modifier
            .width(4.dp)
            .fillMaxHeight()
            .background(colors.accentGold)
        )
      }
      Column(
        modifier = Modifier
          .weight(1f)
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Text(
          text = title,
          fontFamily = if (isChambers) MsAttorneyTheme.displayFontFamily else null,
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary
        )
        content()
      }
    }
  }
}

@Composable
private fun CaseNoteRow(note: CaseNote, language: AppLanguage) {
  val colors = MsAttorneyTheme.colors
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = colors.surface,
    border = BorderStroke(1.dp, colors.borderSubtle),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Text(
        text = "${note.name} (${note.year})",
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = colors.textPrimary
      )
      val meta = listOfNotNull(note.bench, note.citation).joinToString(" • ")
      if (meta.isNotBlank()) {
        Text(
          text = meta,
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          color = colors.infoAccent
        )
      }
      Text(
        text = note.localizedRatio(language),
        fontSize = 12.sp,
        lineHeight = 18.sp,
        color = colors.textSecondary
      )
    }
  }
}
