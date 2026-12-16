package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LessonNode
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.PreserveAppLanguage
import com.example.ui.theme.accessibleFocusRing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComingSoonLessonSheet(
  node: LessonNode,
  onDismiss: () -> Unit
) {
  val colors = MsAttorneyTheme.colors
  val language = LocalAppLanguage.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val lessonTitle = node.localizedTitle(language)
  val lessonSubtitle = node.localizedSubtitle(language)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = colors.surface,
    contentColor = colors.textPrimary,
    modifier = Modifier.testTag("coming_soon_sheet")
  ) {
    PreserveAppLanguage {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = colors.goldContainer,
        border = BorderStroke(1.dp, colors.accentGold),
        modifier = Modifier.testTag("coming_soon_sheet_badge")
      ) {
        Text(
          text = stringResource(R.string.common_coming_soon),
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = colors.onGoldContainer,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Text(
          text = node.iconEmoji,
          fontSize = 26.sp
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = lessonTitle,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
          )
          if (lessonSubtitle.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = lessonSubtitle,
              fontSize = 12.sp,
              lineHeight = 17.sp,
              color = colors.textSecondary
            )
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceRaised,
        border = MsAttorneyTheme.cardBorder(),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = stringResource(R.string.coming_soon_message),
          fontSize = 14.sp,
          lineHeight = 21.sp,
          color = colors.textPrimary,
          modifier = Modifier
            .padding(14.dp)
            .testTag("coming_soon_message")
        )
      }

      Button(
        onClick = onDismiss,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .accessibleFocusRing(RoundedCornerShape(12.dp))
          .testTag("coming_soon_dismiss_button"),
        shape = RoundedCornerShape(12.dp),
        colors = MsAttorneyTheme.primaryButtonColors()
      ) {
        Text(
          text = stringResource(R.string.common_got_it),
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp
        )
      }
    }
    }
  }
}
