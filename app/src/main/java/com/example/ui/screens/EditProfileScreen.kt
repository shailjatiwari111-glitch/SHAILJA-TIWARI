package com.example.ui.screens

import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.FeatureFlags
import com.example.R
import com.example.auth.OnboardingRole
import com.example.data.local.AppDateTimeFormatter
import com.example.data.model.ProfileFormValidator
import com.example.data.model.UserProfile
import com.example.ui.components.AvatarPhotoFlowHost
import com.example.ui.components.UserAvatar
import com.example.ui.components.rememberAvatarPhotoFlow
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalizedAlertDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.accessibleFocusRing
import com.example.ui.theme.appScreenBackground
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditProfileScreen(
  userProfile: UserProfile,
  ownerUid: String,
  currentBio: String,
  currentTopics: List<String>,
  currentGamerTag: String,
  selectedRole: OnboardingRole?,
  isGuestSession: Boolean,
  lastSyncedEpochMs: Long?,
  onBack: () -> Unit,
  onSaveProfile: (
    displayName: String,
    bio: String,
    goal: String,
    topics: List<String>,
    avatarEmoji: String,
    avatarUri: String,
    gamerTag: String
  ) -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  val currentLanguage = LocalAppLanguage.current
  val focusManager = LocalFocusManager.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }
  val isSocialEnabled = FeatureFlags.enableSocialHub || FeatureFlags.enableFriends

  var displayName by rememberSaveable(userProfile.id) { mutableStateOf(userProfile.displayName) }
  var bio by rememberSaveable(userProfile.id) { mutableStateOf(currentBio) }
  var selectedGoal by rememberSaveable(userProfile.id) { mutableStateOf(userProfile.goal) }
  var selectedTopics by rememberSaveable(userProfile.id) {
    mutableStateOf(currentTopics.take(ProfileFormValidator.TOPICS_MAX))
  }
  var selectedEmoji by rememberSaveable(userProfile.id) { mutableStateOf(userProfile.avatarEmoji) }
  var selectedAvatarUri by rememberSaveable(userProfile.id) { mutableStateOf(userProfile.avatarUri) }
  var gamerTag by rememberSaveable(userProfile.id) { mutableStateOf(currentGamerTag) }

  var showDiscardDialog by remember { mutableStateOf(false) }
  var topicLimitMessage by remember { mutableStateOf<String?>(null) }

  val goalOptions = remember(selectedRole, userProfile.goal) {
    ProfileFormValidator.goalOptionsForRole(selectedRole, userProfile.goal)
  }
  val allTopicChoices = remember(currentTopics) {
    (ProfileFormValidator.suggestedTopics + currentTopics).distinct()
  }

  val nameError = ProfileFormValidator.validateDisplayName(context, displayName)
  val bioError = ProfileFormValidator.validateBio(context, bio)
  val topicsError = ProfileFormValidator.validateTopics(context, selectedTopics)
  val gamerTagError = ProfileFormValidator.validateGamerTag(context, gamerTag, isSocialEnabled)
  val isFormValid = nameError == null && bioError == null && topicsError == null && gamerTagError == null

  val isDirty = ProfileFormValidator.hasChanges(
    initialDisplayName = userProfile.displayName,
    initialBio = currentBio,
    initialGoal = userProfile.goal,
    initialTopics = currentTopics.take(ProfileFormValidator.TOPICS_MAX),
    initialAvatarEmoji = userProfile.avatarEmoji,
    initialAvatarUri = userProfile.avatarUri,
    initialGamerTag = currentGamerTag,
    currentDisplayName = displayName,
    currentBio = bio,
    currentGoal = selectedGoal,
    currentTopics = selectedTopics,
    currentAvatarEmoji = selectedEmoji,
    currentAvatarUri = selectedAvatarUri,
    currentGamerTag = gamerTag,
    isSocialEnabled = isSocialEnabled
  )

  val handleBackNavigation = {
    if (isDirty) {
      showDiscardDialog = true
    } else {
      onBack()
    }
  }

  BackHandler { handleBackNavigation() }

  val photoFlow = rememberAvatarPhotoFlow(
    ownerUid = ownerUid,
    currentAvatarPath = selectedAvatarUri,
    onSaved = { savedPath ->
      selectedAvatarUri = savedPath
      scope.launch {
        snackbarHostState.showSnackbar(AppStrings.get(context, R.string.avatar_photo_updated))
      }
    },
    onRemovePhoto = {
      selectedAvatarUri = ""
      scope.launch {
        snackbarHostState.showSnackbar(AppStrings.get(context, R.string.avatar_photo_removed))
      }
    },
    onUseEmojiAvatar = {
      selectedAvatarUri = ""
      scope.launch {
        snackbarHostState.showSnackbar(AppStrings.get(context, R.string.avatar_switched_emoji))
      }
    },
    onError = { message ->
      scope.launch { snackbarHostState.showSnackbar(message) }
    }
  )

  val hasStoredPhoto = remember(selectedAvatarUri) {
    selectedAvatarUri.isNotBlank() && File(selectedAvatarUri).isFile
  }

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .appScreenBackground()
      .testTag("edit_profile_screen"),
    containerColor = Color.Transparent,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.surface,
        shadowElevation = 2.dp
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
            onClick = handleBackNavigation,
            modifier = Modifier
              .size(48.dp)
              .accessibleFocusRing(CircleShape)
              .testTag("edit_profile_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.common_back),
              tint = colors.textPrimary
            )
          }
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.edit_profile_title),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
          )
        }
      }
    },
    bottomBar = {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .imePadding(),
        color = colors.surface,
        shadowElevation = 6.dp
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Button(
            onClick = {
              focusManager.clearFocus()
              onSaveProfile(
                displayName,
                bio,
                selectedGoal,
                selectedTopics,
                selectedEmoji,
                selectedAvatarUri,
                gamerTag
              )
            },
            enabled = isFormValid && isDirty && !photoFlow.isProcessingPhoto,
            modifier = Modifier
              .fillMaxWidth()
              .widthIn(max = 600.dp)
              .heightIn(min = 48.dp)
              .accessibleFocusRing(RoundedCornerShape(12.dp))
              .testTag("edit_profile_save_button"),
            colors = MsAttorneyTheme.primaryButtonColors(),
            shape = RoundedCornerShape(12.dp)
          ) {
            Text(
              text = stringResource(
                if (isGuestSession) R.string.edit_profile_save_device else R.string.edit_profile_save_changes
              ),
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // 1. Photo & Emoji Section
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = colors.surface),
          border = MsAttorneyTheme.cardBorder(),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Box(
              modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .clickable(enabled = !photoFlow.isProcessingPhoto) { photoFlow.openSheet() }
                .testTag("edit_profile_avatar_button"),
              contentAlignment = Alignment.Center
            ) {
              UserAvatar(
                displayName = displayName.ifBlank { userProfile.displayName },
                avatarUri = selectedAvatarUri,
                avatarEmoji = selectedEmoji,
                size = 84.dp,
                showRing = true
              )
              if (photoFlow.isProcessingPhoto) {
                CircularProgressIndicator(
                  modifier = Modifier.size(28.dp),
                  color = colors.accentGold,
                  strokeWidth = 2.5.dp
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
              onClick = { photoFlow.openSheet() },
              enabled = !photoFlow.isProcessingPhoto,
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("edit_profile_change_photo_button"),
              colors = MsAttorneyTheme.secondaryOutlinedButtonColors(),
              border = MsAttorneyTheme.secondaryOutlinedBorder(),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(
                  if (hasStoredPhoto) R.string.edit_profile_change_adjust_photo
                  else R.string.edit_profile_choose_photo
                ),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
              )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center
            ) {
              Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.avatar_photo_device_only),
                fontSize = 12.sp,
                color = colors.textSecondary
              )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = colors.borderSubtle)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
              text = stringResource(R.string.edit_profile_pick_emoji),
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.textPrimary,
              modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              ProfileFormValidator.emojiChoices.forEachIndexed { idx, emoji ->
                val isSelected = !hasStoredPhoto && selectedEmoji == emoji
                val emojiCd = stringResource(R.string.edit_profile_select_emoji_cd, emoji)
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) colors.infoContainer else colors.surfaceRaised)
                    .border(
                      width = if (isSelected) 2.dp else 1.dp,
                      color = if (isSelected) colors.accentGold else colors.borderSubtle,
                      shape = CircleShape
                    )
                    .clickable {
                      selectedEmoji = emoji
                      selectedAvatarUri = ""
                    }
                    .semantics { contentDescription = emojiCd }
                    .testTag("emoji_choice_$idx"),
                  contentAlignment = Alignment.Center
                ) {
                  Text(text = emoji, fontSize = 22.sp)
                }
              }
            }
          }
        }

        // 2. Display Name & Bio
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = colors.surface),
          border = MsAttorneyTheme.cardBorder(),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            Text(
              text = stringResource(R.string.edit_profile_identity),
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )

            OutlinedTextField(
              value = displayName,
              onValueChange = { displayName = it.take(ProfileFormValidator.DISPLAY_NAME_MAX + 5) },
              label = { Text(stringResource(R.string.edit_profile_display_name)) },
              leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
              singleLine = true,
              isError = nameError != null,
              keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
              ),
              supportingText = {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(
                    text = nameError ?: stringResource(R.string.edit_profile_display_name_helper),
                    fontSize = 12.sp,
                    color = if (nameError != null) colors.error else colors.textSecondary
                  )
                  Text(
                    text = "${displayName.trim().length}/${ProfileFormValidator.DISPLAY_NAME_MAX}",
                    fontSize = 12.sp,
                    color = if (nameError != null) colors.error else colors.textSecondary
                  )
                }
              },
              colors = MsAttorneyTheme.outlinedFieldColors(),
              modifier = Modifier
                .fillMaxWidth()
                .accessibleFocusRing(RoundedCornerShape(8.dp))
                .testTag("edit_profile_name_input")
            )

            OutlinedTextField(
              value = bio,
              onValueChange = { bio = it },
              label = { Text(stringResource(R.string.edit_profile_short_bio)) },
              maxLines = 3,
              isError = bioError != null,
              keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
              ),
              keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
              supportingText = {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(
                    text = bioError ?: stringResource(R.string.edit_profile_short_bio_helper),
                    fontSize = 12.sp,
                    color = if (bioError != null) colors.error else colors.textSecondary
                  )
                  Text(
                    text = "${bio.length}/${ProfileFormValidator.BIO_MAX}",
                    fontSize = 12.sp,
                    color = if (bioError != null) colors.error else colors.textSecondary
                  )
                }
              },
              colors = MsAttorneyTheme.outlinedFieldColors(),
              modifier = Modifier
                .fillMaxWidth()
                .accessibleFocusRing(RoundedCornerShape(8.dp))
                .testTag("edit_profile_bio_input")
            )

            if (isSocialEnabled) {
              OutlinedTextField(
                value = gamerTag,
                onValueChange = { gamerTag = it.take(32) },
                label = { Text(stringResource(R.string.edit_profile_gamer_tag)) },
                singleLine = true,
                isError = gamerTagError != null,
                supportingText = {
                  Text(
                    text = gamerTagError ?: stringResource(R.string.edit_profile_gamer_tag_helper),
                    fontSize = 12.sp,
                    color = if (gamerTagError != null) colors.error else colors.textSecondary
                  )
                },
                colors = MsAttorneyTheme.outlinedFieldColors(),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("edit_profile_gamertag_input")
              )
            }
          }
        }

        // 3. Learning Goal (role-aware)
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = colors.surface),
          border = MsAttorneyTheme.cardBorder(),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = stringResource(R.string.edit_profile_learning_goal),
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
            Text(
              text = stringResource(
                if (selectedRole?.isLawRole == true) R.string.edit_profile_goal_law_sub
                else R.string.edit_profile_goal_everyday_sub
              ),
              fontSize = 13.sp,
              color = colors.textSecondary
            )

            goalOptions.forEachIndexed { idx, option ->
              val isSelected = selectedGoal == option.label
              Surface(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .accessibleFocusRing(RoundedCornerShape(10.dp))
                  .border(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) colors.infoAccent else colors.borderSubtle,
                    shape = RoundedCornerShape(10.dp)
                  )
                  .clickable { selectedGoal = option.label }
                  .testTag("goal_option_$idx"),
                color = if (isSelected) colors.infoContainer else colors.surfaceRaised
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = if (isSelected) Icons.Default.Check else Icons.Default.Badge,
                    contentDescription = null,
                    tint = if (isSelected) colors.infoAccent else colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = ProfileFormValidator.localizedGoalLabel(context, option.label),
                      fontSize = 14.sp,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                      color = if (isSelected) colors.onInfoContainer else colors.textPrimary
                    )
                    if (option.isCurrentLegacy) {
                      Text(
                        text = stringResource(R.string.edit_profile_current_goal),
                        fontSize = 12.sp,
                        color = colors.textSecondary
                      )
                    }
                  }
                }
              }
            }
          }
        }

        // 4. Topics I care about (max 5)
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = colors.surface),
          border = MsAttorneyTheme.cardBorder(),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = stringResource(R.string.edit_profile_topics_title),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
              )
              Text(
                text = "${selectedTopics.size}/${ProfileFormValidator.TOPICS_MAX}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.goldTextOnLight
              )
            }

            if (topicLimitMessage != null || topicsError != null) {
              Text(
                text = topicLimitMessage ?: topicsError.orEmpty(),
                fontSize = 12.sp,
                color = colors.error
              )
            }

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              allTopicChoices.forEachIndexed { idx, topic ->
                val isSelected = selectedTopics.contains(topic)
                Surface(
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .accessibleFocusRing(RoundedCornerShape(24.dp))
                    .border(
                      width = if (isSelected) 1.5.dp else 1.dp,
                      color = if (isSelected) colors.infoAccent else colors.borderSubtle,
                      shape = RoundedCornerShape(24.dp)
                    )
                    .clickable {
                      if (isSelected) {
                        topicLimitMessage = null
                        selectedTopics = selectedTopics.filterNot { it == topic }
                      } else if (selectedTopics.size >= ProfileFormValidator.TOPICS_MAX) {
                        topicLimitMessage = AppStrings.get(
                          context,
                          R.string.edit_profile_topics_limit,
                          ProfileFormValidator.TOPICS_MAX
                        )
                      } else {
                        topicLimitMessage = null
                        selectedTopics = selectedTopics + topic
                      }
                    }
                    .testTag("topic_chip_$idx"),
                  color = if (isSelected) colors.infoContainer else colors.surfaceRaised
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    if (isSelected) {
                      Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = colors.onInfoContainer,
                        modifier = Modifier.size(16.dp)
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                      text = ProfileFormValidator.localizedTopicLabel(context, topic),
                      fontSize = 13.sp,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                      color = if (isSelected) colors.onInfoContainer else colors.textPrimary
                    )
                  }
                }
              }
            }
          }
        }

        // 5. Read-only Account Status Section
        val is24h = DateFormat.is24HourFormat(context)
        val dateLocale = if (currentLanguage == AppLanguage.HINDI) {
          Locale.forLanguageTag("hi")
        } else {
          Locale.ENGLISH
        }
        val syncStatusText = when {
          isGuestSession || userProfile.isGuest -> stringResource(R.string.edit_profile_guest_saved)
          lastSyncedEpochMs != null -> stringResource(
            R.string.edit_profile_synced_at,
            AppDateTimeFormatter.formatShortDateTime(lastSyncedEpochMs, is24h, locale = dateLocale)
          )
          else -> stringResource(R.string.edit_profile_offline_sync)
        }

        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = colors.surface),
          border = MsAttorneyTheme.cardBorder(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_profile_account_card")
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = stringResource(R.string.edit_profile_account),
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary
            )
            Text(
              text = stringResource(
                if (isGuestSession || userProfile.isGuest) {
                  R.string.edit_profile_signin_guest
                } else {
                  R.string.edit_profile_signin_google
                }
              ),
              fontSize = 14.sp,
              color = colors.textPrimary
            )
            if (!isGuestSession && !userProfile.isGuest && userProfile.email.isNotBlank()) {
              Text(
                text = stringResource(R.string.edit_profile_email, userProfile.email),
                fontSize = 14.sp,
                color = colors.textSecondary
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = if (lastSyncedEpochMs != null && !isGuestSession) {
                  Icons.Default.CloudDone
                } else {
                  Icons.Default.CloudOff
                },
                contentDescription = null,
                tint = colors.infoAccent,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = syncStatusText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textSecondary,
                modifier = Modifier.testTag("edit_profile_sync_status")
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }

  AvatarPhotoFlowHost(
    state = photoFlow,
    ownerUid = ownerUid
  )

  if (showDiscardDialog) {
    LocalizedAlertDialog(
      onDismissRequest = { showDiscardDialog = false },
      containerColor = colors.surfaceRaised,
      titleContentColor = colors.textPrimary,
      textContentColor = colors.textPrimary,
      title = {
        Text(stringResource(R.string.edit_profile_discard_title), fontWeight = FontWeight.Bold)
      },
      text = {
        Text(
          stringResource(R.string.edit_profile_discard_body),
          fontSize = 14.sp
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDiscardDialog = false
            onBack()
          },
          colors = MsAttorneyTheme.primaryButtonColors(),
          modifier = Modifier.testTag("discard_changes_confirm_button")
        ) {
          Text(stringResource(R.string.edit_profile_discard_btn), fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showDiscardDialog = false },
          modifier = Modifier.testTag("discard_changes_keep_button")
        ) {
          Text(stringResource(R.string.edit_profile_keep_editing), color = colors.textPrimary)
        }
      }
    )
  }
}
