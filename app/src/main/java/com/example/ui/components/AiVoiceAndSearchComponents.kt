package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.core.text.HtmlCompat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ai.GroundedWebSource
import com.example.ai.LiveVoiceState
import com.example.data.local.UrlSecurityValidator
import com.example.ui.theme.DarkBgTop
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.InfoAccentDark
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.NavyBorderSubtleDark
import com.example.ui.theme.NavySurfaceDark
import com.example.ui.theme.NavySurfaceRaised
import com.example.ui.theme.SlateIndigo
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmIvoryMuted
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainerDark
import com.example.ui.theme.WarningTextDark
import com.example.ui.theme.accessibleFocusRing

/**
 * Displays verified HTTPS Google Search Grounding sources and the required Google Search
 * suggestions widget (`searchEntryPoint.renderedContent`) when provided by Firebase AI Logic.
 */
private val SEARCH_ANCHOR_REGEX = Regex(
  """<a\s+[^>]*href=["'](https://[^"']+)["'][^>]*>(.*?)</a>""",
  setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
)

private fun extractSearchSuggestionLinks(html: String?): List<GroundedWebSource> {
  if (html.isNullOrBlank()) return emptyList()
  return SEARCH_ANCHOR_REGEX.findAll(html).mapNotNull { match ->
    val url = HtmlCompat.fromHtml(match.groupValues[1], HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim()
    val label = HtmlCompat.fromHtml(match.groupValues[2], HtmlCompat.FROM_HTML_MODE_LEGACY)
      .toString()
      .replace(Regex("""\s+"""), " ")
      .trim()
    if (UrlSecurityValidator.isValidHttpsUrl(url) && label.isNotBlank()) {
      GroundedWebSource(title = label, uri = url)
    } else null
  }.distinctBy { it.uri }.toList()
}

@Composable
fun GroundedSourcesAndSearchSuggestionsCard(
  sources: List<GroundedWebSource>,
  searchEntryPointHtml: String?
) {
  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current
  val searchSuggestions = extractSearchSuggestionLinks(searchEntryPointHtml)
  if (sources.isEmpty() && searchSuggestions.isEmpty()) return

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 8.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    if (sources.isNotEmpty()) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Default.Public,
          contentDescription = null,
          tint = colors.infoAccent,
          modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = stringResource(R.string.ai_sources_title),
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = colors.infoAccent
        )
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        sources.forEachIndexed { idx, source ->
          Surface(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(10.dp))
              .accessibleFocusRing(shape = RoundedCornerShape(10.dp))
              .border(1.dp, colors.border, RoundedCornerShape(10.dp))
              .clickable {
                if (UrlSecurityValidator.isValidHttpsUrl(source.uri)) {
                  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(source.uri)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                  }
                  try {
                    context.startActivity(intent)
                  } catch (_: Exception) {
                  }
                }
              }
              .testTag("ai_grounded_source_$idx"),
            color = colors.infoContainer
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = source.title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onInfoContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 160.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = stringResource(R.string.ai_open_source_cd),
                tint = colors.infoAccent,
                modifier = Modifier.size(11.dp)
              )
            }
          }
        }
      }
    }

    if (searchSuggestions.isNotEmpty()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        searchSuggestions.forEachIndexed { idx, suggestion ->
          Surface(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(10.dp))
              .accessibleFocusRing(shape = RoundedCornerShape(10.dp))
              .border(1.dp, colors.borderSubtle, RoundedCornerShape(10.dp))
              .clickable {
                if (UrlSecurityValidator.isValidHttpsUrl(suggestion.uri)) {
                  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(suggestion.uri)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                  }
                  try {
                    context.startActivity(intent)
                  } catch (_: Exception) {
                  }
                }
              }
              .testTag("ai_search_suggestion_$idx"),
            color = colors.infoContainer
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = suggestion.title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onInfoContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 180.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = stringResource(R.string.ai_open_suggestion_cd),
                tint = colors.infoAccent,
                modifier = Modifier.size(11.dp)
              )
            }
          }
        }
      }
    }
  }
}

/**
 * Interactive Gemini Live API bidirectional Voice Conversation Dialog.
 */
@Composable
fun LiveVoiceTutorDialog(
  isVisible: Boolean,
  liveState: LiveVoiceState,
  onRetryConnect: () -> Unit,
  onEndSession: () -> Unit
) {
  if (!isVisible) return

  LocalizedDialog(
    onDismissRequest = onEndSession,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Card(
      modifier = Modifier
        .padding(16.dp)
        .widthIn(max = 460.dp)
        .fillMaxWidth()
        .testTag("live_voice_tutor_dialog"),
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = NavySurfaceDark),
      border = MsAttorneyTheme.cardBorder(color = NavyBorderSubtleDark)
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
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
                .background(NavySurfaceRaised)
                .border(1.dp, NavyBorderSubtleDark, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.RecordVoiceOver,
                contentDescription = null,
                tint = InfoAccentDark,
                modifier = Modifier.size(20.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = stringResource(R.string.ai_live_voice_title),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = WarmIvory
              )
              Text(
                text = stringResource(R.string.ai_live_voice_tagline),
                fontSize = 11.sp,
                color = WarmIvoryMuted
              )
            }
          }

          IconButton(
            onClick = onEndSession,
            modifier = Modifier
              .size(48.dp)
              .accessibleFocusRing(shape = CircleShape)
              .testTag("live_voice_close_button")
          ) {
            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.ai_live_voice_close_cd), tint = WarmIvory)
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
          color = NavySurfaceRaised,
          border = BorderStroke(1.dp, NavyBorderSubtleDark)
        ) {
          Text(
            text = stringResource(R.string.ai_live_voice_disclaimer),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = WarmIvory,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (liveState) {
          LiveVoiceState.Idle -> {
            Text(
              text = stringResource(R.string.ai_live_voice_idle),
              fontSize = 13.sp,
              color = WarmIvoryMuted
            )
          }

          LiveVoiceState.Connecting -> {
            CircularProgressIndicator(color = InfoAccentDark, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = stringResource(R.string.ai_live_voice_connecting),
              fontSize = 13.sp,
              color = WarmIvoryMuted
            )
          }

          is LiveVoiceState.Active -> {
            VoiceAcousticPulseBar()
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = stringResource(R.string.ai_live_voice_listening),
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = InfoAccentDark
            )
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp, max = 230.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(DarkBgTop)
                .border(1.dp, NavyBorderSubtleDark, RoundedCornerShape(14.dp))
                .padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              if (liveState.history.isEmpty() &&
                liveState.currentInputLine.isBlank() &&
                liveState.currentOutputLine.isBlank()
              ) {
                item {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Default.GraphicEq,
                      contentDescription = null,
                      tint = InfoAccentDark,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = stringResource(R.string.ai_live_voice_example),
                      fontSize = 12.sp,
                      color = WarmIvoryMuted
                    )
                  }
                }
              }

              items(liveState.history, key = { it.id }) { line ->
                TranscriptBubble(isUser = line.isUser, text = line.text)
              }

              if (liveState.currentInputLine.isNotBlank()) {
                item(key = "live_in_cur") {
                  TranscriptBubble(isUser = true, text = liveState.currentInputLine)
                }
              }
              if (liveState.currentOutputLine.isNotBlank()) {
                item(key = "live_out_cur") {
                  TranscriptBubble(isUser = false, text = liveState.currentOutputLine)
                }
              }
            }
          }

          is LiveVoiceState.Error -> {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(14.dp),
              color = WarningContainerDark,
              border = BorderStroke(1.dp, WarningAmber)
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.ErrorOutline,
                  contentDescription = null,
                  tint = WarningTextDark
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = liveState.message,
                  fontSize = 12.sp,
                  color = WarningTextDark,
                  modifier = Modifier.weight(1f)
                )
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
              onClick = onRetryConnect,
              modifier = Modifier
                .heightIn(min = 48.dp)
                .accessibleFocusRing(shape = RoundedCornerShape(12.dp)),
              colors = MsAttorneyTheme.primaryButtonColors()
            ) {
              Icon(Icons.Default.Refresh, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text(stringResource(R.string.ai_live_voice_retry), fontWeight = FontWeight.Bold)
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
          onClick = onEndSession,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(shape = RoundedCornerShape(14.dp))
            .testTag("live_voice_end_button"),
          shape = RoundedCornerShape(14.dp),
          colors = MsAttorneyTheme.secondaryButtonColors(),
          border = BorderStroke(1.dp, NavyBorderSubtleDark)
        ) {
          Icon(Icons.Default.CallEnd, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(stringResource(R.string.ai_live_voice_end), fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun TranscriptBubble(isUser: Boolean, text: String) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(10.dp),
    color = if (isUser) SlateIndigo else NavySurfaceRaised
  ) {
    Text(
      text = stringResource(if (isUser) R.string.ai_live_voice_user_prefix else R.string.ai_live_voice_tutor_prefix) + text,
      fontSize = 12.sp,
      lineHeight = 17.sp,
      color = WarmIvory,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
    )
  }
}

@Composable
private fun VoiceAcousticPulseBar() {
  val transition = rememberInfiniteTransition(label = "voice_bars")
  val phase by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 900),
      repeatMode = RepeatMode.Reverse
    ),
    label = "voice_phase"
  )

  Canvas(
    modifier = Modifier
      .fillMaxWidth(0.75f)
      .height(32.dp)
  ) {
    val barCount = 14
    val spacing = size.width / barCount
    val barWidth = spacing * 0.55f
    for (i in 0 until barCount) {
      val factor = kotlin.math.abs(
        kotlin.math.sin(((i * 0.65f) + phase * 3.14f).toDouble())
      ).toFloat()
      val h = (size.height * (0.25f + 0.75f * factor)).coerceAtLeast(6f)
      val x = i * spacing + (spacing - barWidth) / 2f
      val y = (size.height - h) / 2f
      drawRoundRect(
        color = InfoAccentDark,
        topLeft = Offset(x, y),
        size = Size(barWidth, h),
        cornerRadius = CornerRadius(6f, 6f)
      )
    }
  }
}
