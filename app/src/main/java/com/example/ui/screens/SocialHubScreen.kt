package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PostType
import com.example.data.model.SocialPost
import com.example.ui.theme.AppStrings
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmIvoryMuted
import com.example.ui.theme.appScreenBackground

@Composable
fun SocialHubScreen(
  posts: List<SocialPost>,
  currentUserId: String = "",
  weeklyQuestionsSolved: Int = 0,
  weeklyStudyGoal: Int = 25,
  onToggleLike: (postId: String) -> Unit,
  onAddComment: (postId: String, commentText: String) -> Unit,
  onExpandComments: (postId: String) -> Unit = {},
  onOpenCreatePost: () -> Unit,
  onOpenShareMilestone: () -> Unit,
  onOpenSocialConnect: () -> Unit,
  onDeletePost: (postId: String) -> Unit = {},
  onReportPost: (postId: String) -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  var activeCommentPostId by remember { mutableStateOf<String?>(null) }
  var commentInputText by remember { mutableStateOf("") }
  var selectedFilter by remember { mutableStateOf<PostType?>(null) }
  val filteredPosts = if (selectedFilter == null) posts else posts.filter { it.postType == selectedFilter }

  Column(
    modifier = modifier
      .fillMaxSize()
      .appScreenBackground()
      .padding(horizontal = 16.dp, vertical = 10.dp)
      .testTag("social_hub_screen")
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.social_hub_title),
          fontSize = 20.sp,
          fontWeight = FontWeight.ExtraBold,
          color = colors.textPrimary
        )
        Text(
          text = stringResource(R.string.social_hub_subtitle),
          fontSize = 12.sp,
          color = colors.textSecondary
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceRaised,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .clip(RoundedCornerShape(12.dp))
          .clickable { onOpenSocialConnect() }
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "🌐 ${stringResource(R.string.social_hub_connect_btn)}",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    val safeGoal = weeklyStudyGoal.coerceAtLeast(1)
    val weeklyProgress = (weeklyQuestionsSolved.toFloat() / safeGoal).coerceIn(0f, 1f)
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = colors.heroCardSurface),
      border = MsAttorneyTheme.cardBorder(),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = stringResource(R.string.social_hub_weekly_target),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = WarmIvory,
            modifier = Modifier.weight(1f)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.social_hub_weekly_questions_ratio, weeklyQuestionsSolved, safeGoal),
            fontSize = 11.sp,
            color = WarmIvory
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
          progress = { weeklyProgress },
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
          color = colors.infoAccent,
          trackColor = colors.streakChipBg
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = if (weeklyQuestionsSolved >= safeGoal) {
            stringResource(R.string.social_hub_weekly_goal_reached)
          } else {
            stringResource(R.string.social_hub_weekly_goal_remaining, safeGoal - weeklyQuestionsSolved)
          },
          fontSize = 10.sp,
          color = WarmIvoryMuted
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Button(
        onClick = onOpenCreatePost,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
        colors = MsAttorneyTheme.secondaryButtonColors(),
        shape = RoundedCornerShape(12.dp)
      ) {
        Icon(Icons.Default.PostAdd, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = stringResource(R.string.social_hub_new_post_btn), fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }

      Button(
        onClick = onOpenShareMilestone,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp),
        colors = MsAttorneyTheme.primaryButtonColors(),
        shape = RoundedCornerShape(12.dp)
      ) {
        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = stringResource(R.string.social_hub_share_cd), fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    val chipColors = FilterChipDefaults.filterChipColors(
      containerColor = colors.surface,
      labelColor = colors.textPrimary,
      selectedContainerColor = if (colors.isDark) colors.surfaceRaised else DeepNavy,
      selectedLabelColor = WarmIvory
    )
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      item {
        FilterChip(
          selected = selectedFilter == null,
          onClick = { selectedFilter = null },
          label = { Text(stringResource(R.string.social_hub_filter_all), fontSize = 11.sp) },
          colors = chipColors,
          modifier = Modifier.heightIn(min = 48.dp)
        )
      }
      items(PostType.entries) { type ->
        FilterChip(
          selected = selectedFilter == type,
          onClick = { selectedFilter = if (selectedFilter == type) null else type },
          label = { Text("${type.icon} ${type.localizedShortLabel(context)}", fontSize = 11.sp) },
          colors = chipColors,
          modifier = Modifier.heightIn(min = 48.dp)
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      if (filteredPosts.isEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = BorderStroke(1.dp, colors.borderSubtle),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = if (selectedFilter != null) {
                stringResource(R.string.social_hub_no_posts_filtered)
              } else {
                stringResource(R.string.social_hub_empty_feed)
              },
              fontSize = 12.sp,
              color = colors.textSecondary,
              modifier = Modifier.padding(16.dp)
            )
          }
        }
      }
      items(filteredPosts, key = { it.id }) { post ->
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = colors.surface),
          border = BorderStroke(1.dp, colors.borderSubtle),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
              ) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceRaised)
                    .border(1.dp, colors.borderSubtle, CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Text(text = post.authorAvatar, fontSize = 20.sp)
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                  Text(
                    text = post.authorName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                  )
                  Text(
                    text = "${post.authorGamerTag} • ${post.timestamp}",
                    fontSize = 10.sp,
                    color = colors.textSecondary
                  )
                }
              }

              Spacer(modifier = Modifier.width(8.dp))

              Surface(
                shape = RoundedCornerShape(8.dp),
                color = colors.surfaceRaised,
                border = BorderStroke(1.dp, colors.borderSubtle)
              ) {
                Text(
                  text = "${post.postType.icon} ${post.postType.localizedShortLabel(context)}",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = colors.textPrimary,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (post.highlightStat.isNotBlank()) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.surfaceRaised,
                border = BorderStroke(1.dp, colors.borderSubtle),
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "🎯 ${post.highlightStat}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                  )
                }
              }
              Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
              text = post.content,
              fontSize = 12.sp,
              color = colors.textPrimary,
              lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = { onToggleLike(post.id) },
                  modifier = Modifier.size(48.dp)
                ) {
                  Icon(
                    imageVector = if (post.isLikedByMe) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = stringResource(R.string.social_hub_like_cd),
                    tint = if (post.isLikedByMe) colors.infoAccent else colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                  )
                }
                Text(
                  text = "${post.likesCount}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (post.isLikedByMe) colors.textPrimary else colors.textSecondary
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                  onClick = {
                    val opening = activeCommentPostId != post.id
                    activeCommentPostId = if (opening) post.id else null
                    if (opening) onExpandComments(post.id)
                  },
                  modifier = Modifier.size(48.dp)
                ) {
                  Icon(
                    Icons.Default.AddComment,
                    contentDescription = stringResource(R.string.social_hub_comment_cd),
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                  )
                }
                Text(
                  text = "${post.comments.size}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = colors.textSecondary
                )
              }

              if (currentUserId.isNotBlank() && post.authorId == currentUserId) {
                IconButton(
                  onClick = {
                    onDeletePost(post.id)
                    Toast.makeText(
                      context,
                      AppStrings.get(context, R.string.social_hub_post_deleted_toast),
                      Toast.LENGTH_SHORT
                    ).show()
                  },
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("delete_post_${post.id}")
                ) {
                  Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(R.string.social_hub_delete_post_cd),
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                  )
                }
              } else {
                IconButton(
                  onClick = {
                    onReportPost(post.id)
                    Toast.makeText(
                      context,
                      AppStrings.get(context, R.string.social_hub_reported_toast),
                      Toast.LENGTH_SHORT
                    ).show()
                  },
                  modifier = Modifier.size(48.dp)
                ) {
                  Icon(
                    Icons.Default.Flag,
                    contentDescription = stringResource(R.string.social_hub_report_post_cd),
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
            }

            if (post.comments.isNotEmpty() || activeCommentPostId == post.id) {
              Spacer(modifier = Modifier.height(8.dp))
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .background(colors.surfaceRaised)
                  .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                post.comments.forEach { comment ->
                  Row(verticalAlignment = Alignment.Top) {
                    Text(text = comment.authorAvatar, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                          text = comment.authorName,
                          fontSize = 10.sp,
                          fontWeight = FontWeight.Bold,
                          color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                          text = comment.timestamp,
                          fontSize = 9.sp,
                          color = colors.textSecondary
                        )
                      }
                      Text(
                        text = comment.text,
                        fontSize = 11.sp,
                        color = colors.textPrimary
                      )
                    }
                  }
                }

                if (activeCommentPostId == post.id) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    OutlinedTextField(
                      value = commentInputText,
                      onValueChange = { commentInputText = it },
                      placeholder = { Text(stringResource(R.string.social_hub_comment_placeholder), fontSize = 11.sp) },
                      singleLine = true,
                      modifier = Modifier.weight(1f),
                      shape = RoundedCornerShape(8.dp),
                      colors = MsAttorneyTheme.outlinedFieldColors(),
                      textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                      onClick = {
                        if (commentInputText.isNotBlank()) {
                          onAddComment(post.id, commentInputText)
                          commentInputText = ""
                        }
                      },
                      modifier = Modifier.size(48.dp)
                    ) {
                      Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.social_hub_send_comment_cd),
                        tint = colors.infoAccent
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
