package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.GemShopItem
import com.example.data.model.UserProfile
import com.example.ui.theme.AppStrings
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.NavySurfaceRaised
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmIvoryMuted
import com.example.ui.theme.accessibleFocusRing

@Composable
fun GemShopDialog(
  isVisible: Boolean,
  userProfile: UserProfile,
  shopItems: List<GemShopItem>,
  onDismiss: () -> Unit,
  onBuyItem: (String) -> Unit,
  onWatchRewardedAd: () -> Unit = {}
) {
  if (!isVisible) return

  val colors = MsAttorneyTheme.colors
  val context = LocalContext.current

  LocalizedDialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth(0.95f)
        .padding(14.dp)
        .clip(RoundedCornerShape(24.dp)),
      color = colors.surfaceRaised,
      border = BorderStroke(1.dp, colors.borderSubtle),
      tonalElevation = 10.dp
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(20.dp)
      ) {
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
                .size(38.dp)
                .clip(CircleShape)
                .background(colors.infoContainer),
              contentAlignment = Alignment.Center
            ) {
              Text("💎", fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = stringResource(R.string.gem_shop_title),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
              )
              Text(
                text = stringResource(R.string.gem_shop_subtitle),
                fontSize = 11.sp,
                color = colors.textSecondary
              )
            }
          }

          IconButton(
            onClick = onDismiss,
            modifier = Modifier
              .size(48.dp)
              .accessibleFocusRing(shape = CircleShape)
          ) {
            Icon(
              Icons.Default.Close,
              contentDescription = stringResource(R.string.common_close),
              tint = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = colors.heroCardSurface),
          border = MsAttorneyTheme.cardBorder()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.gem_shop_balance_label),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = WarmIvoryMuted
              )
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "💎", fontSize = 22.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "${userProfile.gems}",
                  fontSize = 24.sp,
                  fontWeight = FontWeight.Bold,
                  color = WarmIvory
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = stringResource(R.string.gem_shop_gems_unit),
                  fontSize = 14.sp,
                  color = WarmIvoryMuted
                )
              }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
              color = NavySurfaceRaised,
              shape = RoundedCornerShape(10.dp)
            ) {
              Text(
                text = stringResource(R.string.gem_shop_earned_badge),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = WarmIvory,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = stringResource(R.string.gem_shop_powerups_title),
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        shopItems.forEach { item ->
          val itemTitle = item.localizedTitle(context)
          val itemDesc = item.localizedDescription(context)
          val itemBadge = item.localizedBadge(context)
          val isDoubleXpAlreadyActive = item.id == "item_double_xp" && userProfile.hasDoubleXp
          val canAfford = userProfile.gems >= item.gemCost && !isDoubleXpAlreadyActive
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = BorderStroke(1.dp, colors.borderSubtle)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(46.dp)
                  .clip(CircleShape)
                  .background(colors.surfaceRaised),
                contentAlignment = Alignment.Center
              ) {
                Text(text = item.iconEmoji, fontSize = 24.sp)
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = itemTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f, fill = false)
                  )
                  if (!itemBadge.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                      modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.infoContainer)
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                      Text(
                        itemBadge,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onInfoContainer
                      )
                    }
                  }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = itemDesc,
                  fontSize = 11.sp,
                  color = colors.textSecondary,
                  lineHeight = 14.sp
                )
              }

              Spacer(modifier = Modifier.width(8.dp))

              Button(
                onClick = {
                  if (canAfford) {
                    onBuyItem(item.id)
                    Toast.makeText(
                      context,
                      AppStrings.get(context, R.string.gem_shop_item_acquired, itemTitle),
                      Toast.LENGTH_SHORT
                    ).show()
                  } else if (!isDoubleXpAlreadyActive) {
                    Toast.makeText(
                      context,
                      AppStrings.get(context, R.string.gem_shop_need_more_gems, item.gemCost - userProfile.gems),
                      Toast.LENGTH_SHORT
                    ).show()
                  }
                },
                enabled = canAfford,
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .accessibleFocusRing(shape = RoundedCornerShape(10.dp))
                  .testTag("buy_item_${item.id}"),
                colors = if (isDoubleXpAlreadyActive) {
                  ButtonDefaults.buttonColors(
                    disabledContainerColor = colors.infoContainer,
                    disabledContentColor = colors.onInfoContainer
                  )
                } else {
                  MsAttorneyTheme.secondaryButtonColors()
                },
                shape = RoundedCornerShape(10.dp)
              ) {
                if (isDoubleXpAlreadyActive) {
                  Text(
                    text = stringResource(R.string.gem_shop_active),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                  )
                } else {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💎", fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "${item.gemCost}",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold
                    )
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = colors.surface),
          border = MsAttorneyTheme.cardBorder()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.gem_shop_bonus_ad_title),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
              )
              Text(
                text = stringResource(R.string.gem_shop_bonus_ad_desc),
                fontSize = 11.sp,
                color = colors.textSecondary,
                lineHeight = 14.sp
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                onDismiss()
                onWatchRewardedAd()
              },
              colors = MsAttorneyTheme.primaryButtonColors(),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .accessibleFocusRing(shape = RoundedCornerShape(10.dp))
                .testTag("gem_shop_watch_ad_button")
            ) {
              Icon(
                imageVector = Icons.Default.PlayCircleOutline,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(stringResource(R.string.gem_shop_watch_ad), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}
