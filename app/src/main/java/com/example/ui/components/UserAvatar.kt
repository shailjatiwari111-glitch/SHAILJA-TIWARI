package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.UserProfile
import com.example.ui.theme.AppStrings
import com.example.ui.theme.MsAttorneyTheme
import java.io.File

@Composable
fun UserAvatar(
  profile: UserProfile,
  size: Dp = 64.dp,
  showRing: Boolean = true,
  modifier: Modifier = Modifier
) {
  UserAvatar(
    displayName = profile.displayName,
    avatarUri = profile.avatarUri,
    avatarEmoji = profile.avatarEmoji,
    size = size,
    showRing = showRing,
    modifier = modifier
  )
}

@Composable
fun UserAvatar(
  displayName: String,
  avatarUri: String,
  avatarEmoji: String,
  size: Dp = 64.dp,
  showRing: Boolean = true,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors

  val localPhotoFile = remember(avatarUri) {
    avatarUri.trim()
      .takeIf { it.isNotBlank() && !it.startsWith("content://", ignoreCase = true) }
      ?.let(::File)
      ?.takeIf { it.isFile && it.exists() }
  }

  var loadFailed by remember(avatarUri, localPhotoFile?.lastModified()) {
    mutableStateOf(false)
  }

  val ringWidth = if (size >= 48.dp) 1.5.dp else 1.dp
  val ringModifier = if (showRing) {
    Modifier.border(ringWidth, colors.accentGold, CircleShape)
  } else {
    Modifier
  }

  val emojiSizeSp = (size.value * 0.48f).coerceAtLeast(14f).sp
  val initialsSizeSp = (size.value * 0.38f).coerceAtLeast(12f).sp
  val initials = remember(displayName) {
    displayName.trim()
      .split(Regex("\\s+"))
      .filter { it.isNotBlank() }
      .take(2)
      .joinToString("") { it.first().uppercaseChar().toString() }
      .ifBlank { "MA" }
  }
  val resolvedName = displayName.ifBlank { AppStrings.get(context, R.string.avatar_default_advocate) }
  val avatarDescription = AppStrings.get(context, R.string.avatar_cd_named, resolvedName)

  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(colors.surfaceRaised)
      .then(ringModifier)
      .semantics {
        contentDescription = avatarDescription
      },
    contentAlignment = Alignment.Center
  ) {
    if (localPhotoFile != null && !loadFailed) {
      val cacheKey = "${localPhotoFile.absolutePath}_${localPhotoFile.lastModified()}"
      val imageRequest = remember(cacheKey) {
        ImageRequest.Builder(context)
          .data(localPhotoFile)
          .memoryCacheKey(cacheKey)
          .diskCacheKey(cacheKey)
          .crossfade(false)
          .build()
      }
      AsyncImage(
        model = imageRequest,
        contentDescription = avatarDescription,
        contentScale = ContentScale.Crop,
        onError = { loadFailed = true },
        modifier = Modifier
          .fillMaxSize()
          .clip(CircleShape)
      )
    } else if (avatarEmoji.isNotBlank()) {
      Text(
        text = avatarEmoji,
        fontSize = emojiSizeSp
      )
    } else {
      Text(
        text = initials,
        fontSize = initialsSizeSp,
        fontWeight = FontWeight.Bold,
        color = colors.textPrimary
      )
    }
  }
}
