package com.example.ui.components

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.datasource.LegalDataSeed
import com.example.data.model.LegalCategory
import com.example.data.model.LegalLearningUnit
import com.example.data.model.LessonNode
import com.example.data.model.PathTrack
import com.example.data.repository.LegalRepository
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.accessibleFocusRing

@Composable
fun LegalLearningPath(
  units: List<LegalLearningUnit>,
  onStartLesson: (LessonNode) -> Unit,
  modifier: Modifier = Modifier,
  playableLessonIds: Set<String> = LegalRepository.playableLessonIdsFor(units, LegalDataSeed.questions),
  onComingSoonLessonClick: ((LessonNode) -> Unit)? = null
) {
  val colors = MsAttorneyTheme.colors
  val language = LocalAppLanguage.current
  var showDocketArchive by remember { mutableStateOf(false) }
  val unitsWithPlayableLessons = remember(units, playableLessonIds) {
    units.filter { unit -> unit.lessons.any { it.id in playableLessonIds } }
  }
  val isDocketOnly = unitsWithPlayableLessons.isNotEmpty() &&
    unitsWithPlayableLessons.all { it.track == PathTrack.DOCKET }
  val visibleUnits = if (isDocketOnly && unitsWithPlayableLessons.size > 3 && !showDocketArchive) {
    unitsWithPlayableLessons.take(3)
  } else {
    unitsWithPlayableLessons
  }
  val archivedDocketCount = if (isDocketOnly) (unitsWithPlayableLessons.size - 3).coerceAtLeast(0) else 0

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(20.dp)
  ) {
    visibleUnits.forEach { unit ->
      val isChambers = unit.track == PathTrack.CHAMBERS
      val isDocket = unit.track == PathTrack.DOCKET
      val unitCategory = unit.lessons.firstOrNull()?.category ?: LegalCategory.CONSTITUTION
      val unitAccent = colors.topicAccent(unitCategory)
      val onUnitAccent = colors.onTopicAccent(unitCategory)
      val unitContainer = colors.topicContainer(unitCategory)
      val onUnitContainer = colors.onTopicContainer(unitCategory)

      // 1. Unit Header Section Banner
      if (isChambers) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("chambers_unit_banner_${unit.unitNumber}"),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = colors.chambersBannerBg),
          border = BorderStroke(1.dp, colors.accentGold),
          elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
          Column(
            modifier = Modifier
              .padding(16.dp)
              .testTag("learning_unit_banner_${unit.track.name.lowercase()}_${unit.unitNumber}")
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = stringResource(R.string.learning_path_chambers_label),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = MsAttorneyTheme.hindiAwareLetterSpacing(1.8.sp),
                color = colors.streakChipFg
              )
              Surface(
                shape = RoundedCornerShape(50),
                color = colors.chambersSealBg,
                border = BorderStroke(1.dp, colors.accentGold)
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = stringResource(R.string.learning_path_chambers_unit_cd),
                    tint = colors.chambersSealFg,
                    modifier = Modifier.size(12.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = unit.bannerEmoji,
                    fontSize = 12.sp
                  )
                }
              }
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 1.dp, color = colors.accentGold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = unit.localizedTitle(language),
              fontFamily = MsAttorneyTheme.displayFontFamily,
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold,
              color = colors.onNavSelected
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = unit.localizedDescription(language),
              fontSize = 12.sp,
              color = colors.onNavUnselected
            )
          }
        }
      } else {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("learning_unit_banner_${unit.track.name.lowercase()}_${unit.unitNumber}"),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = unitAccent),
          border = MsAttorneyTheme.cardBorder(),
          elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = unit.localizedTitle(language).uppercase(),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = onUnitAccent,
                  letterSpacing = MsAttorneyTheme.hindiAwareLetterSpacing(1.sp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = unit.localizedDescription(language),
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = onUnitAccent
                )
              }

              Surface(
                shape = RoundedCornerShape(12.dp),
                color = unitContainer,
                border = MsAttorneyTheme.cardBorder(),
                modifier = Modifier.padding(start = 8.dp)
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(unit.bannerEmoji, fontSize = 16.sp)
                  Spacer(modifier = Modifier.width(4.dp))
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = stringResource(R.string.learning_path_guidebook_cd),
                    tint = onUnitContainer,
                    modifier = Modifier.size(14.dp)
                  )
                }
              }
            }
          }
        }
      }

      // 2. Stepping Winding Lesson Path Nodes
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        unit.lessons.forEachIndexed { index, lesson ->
          val isPlayable = lesson.id in playableLessonIds
          val isComingSoon = !isPlayable
          val effectiveLocked = if (isDocket || isComingSoon) false else lesson.isLocked
          val effectiveActive = if (isDocket || isComingSoon) false else lesson.isCurrentActive
          val lessonAccent = if (isChambers) colors.accentGold else colors.topicAccent(lesson.category)
          val lessonContainer = if (isChambers) colors.chambersSealBg else colors.topicContainer(lesson.category)
          val xOffset = when (index % 4) {
            1 -> 44.dp
            3 -> (-44).dp
            else -> 0.dp
          }
          val lessonTitle = lesson.localizedTitle(language)
          val stateLabel = when {
            isComingSoon -> stringResource(R.string.learning_path_state_coming_soon)
            effectiveLocked -> stringResource(R.string.learning_path_state_locked)
            lesson.isCompleted -> stringResource(R.string.learning_path_state_completed)
            effectiveActive -> stringResource(R.string.learning_path_state_active)
            else -> stringResource(R.string.learning_path_state_open)
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(x = xOffset)
          ) {
            if (effectiveActive) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, lessonAccent),
                shadowElevation = 3.dp,
                modifier = Modifier
                  .padding(bottom = 6.dp)
                  .testTag("active_lesson_bubble")
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = stringResource(R.string.learning_path_start),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = stringResource(R.string.learning_path_xp_reward, lesson.xpReward),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.goldTextOnLight
                  )
                }
              }
            }

            val nodeDesc = stringResource(R.string.learning_path_node_cd, lessonTitle, stateLabel)
            Box(
              modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .accessibleFocusRing(shape = CircleShape)
                .background(
                  when {
                    isComingSoon -> colors.goldContainer
                    lesson.isCompleted -> lessonAccent
                    effectiveActive || isDocket -> lessonContainer
                    !effectiveLocked -> lessonContainer
                    else -> colors.disabledContainer
                  }
                )
                .border(
                  width = if (effectiveActive) 3.dp else 1.5.dp,
                  color = when {
                    isComingSoon -> colors.accentGold
                    lesson.isCompleted -> colors.borderSubtle
                    effectiveActive || isDocket || !effectiveLocked -> lessonAccent
                    else -> colors.borderSubtle
                  },
                  shape = CircleShape
                )
                .clickable(enabled = isComingSoon || !effectiveLocked) {
                  if (isComingSoon) {
                    (onComingSoonLessonClick ?: onStartLesson).invoke(lesson)
                  } else {
                    onStartLesson(lesson)
                  }
                }
                .semantics {
                  contentDescription = nodeDesc
                }
                .testTag("lesson_node_${lesson.id}"),
              contentAlignment = Alignment.Center
            ) {
              when {
                isComingSoon -> {
                  Text(text = lesson.iconEmoji, fontSize = 24.sp)
                }

                lesson.isCompleted -> {
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = lesson.iconEmoji, fontSize = 20.sp)
                    Row {
                      repeat(lesson.crowns) {
                        Text("⭐", fontSize = 8.sp)
                      }
                    }
                  }
                }

                !effectiveLocked -> {
                  Text(text = lesson.iconEmoji, fontSize = 26.sp)
                }

                else -> {
                  Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = stringResource(R.string.learning_path_locked_cd),
                    tint = colors.disabledContent,
                    modifier = Modifier.size(22.dp)
                  )
                }
              }
            }

            if (isComingSoon) {
              Spacer(modifier = Modifier.height(2.dp))
              Box(
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(50))
                  .clickable {
                    (onComingSoonLessonClick ?: onStartLesson).invoke(lesson)
                  }
                  .testTag("coming_soon_badge_${lesson.id}"),
                contentAlignment = Alignment.Center
              ) {
                Surface(
                  shape = RoundedCornerShape(50),
                  color = colors.goldContainer,
                  border = BorderStroke(1.dp, colors.accentGold)
                ) {
                  Text(
                    text = stringResource(R.string.common_coming_soon),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onGoldContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = lessonTitle,
              fontSize = 11.sp,
              fontWeight = if (effectiveActive) FontWeight.Bold else FontWeight.Medium,
              color = if (effectiveLocked && !isComingSoon) colors.disabledContent else colors.textPrimary,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 12.dp)
            )
          }
        }
      }
    }

    if (archivedDocketCount > 0) {
      OutlinedButton(
        onClick = { showDocketArchive = !showDocketArchive },
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .testTag("docket_archive_toggle"),
        shape = RoundedCornerShape(12.dp),
        colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
        border = MsAttorneyTheme.secondaryOutlinedBorder()
      ) {
        Text(
          text = if (showDocketArchive) {
            stringResource(R.string.learning_path_hide_archive)
          } else {
            pluralStringResource(R.plurals.learning_path_archive_editions, archivedDocketCount, archivedDocketCount)
          },
          fontSize = 13.sp,
          fontWeight = FontWeight.SemiBold
        )
      }
    }
  }
}
