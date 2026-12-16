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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DailyHabit
import com.example.data.model.HabitTimeSlot
import com.example.ui.theme.LocalizedDialog
import com.example.ui.theme.MsAttorneyTheme
import com.example.ui.theme.accessibleFocusRing

@Composable
fun AddHabitDialog(
  isVisible: Boolean,
  initialHabit: DailyHabit? = null,
  onDismiss: () -> Unit,
  onAddHabit: (String, String, HabitTimeSlot) -> Unit,
  onEditHabit: (habitId: String, title: String, description: String, slot: HabitTimeSlot) -> Unit = { _, _, _, _ -> }
) {
  if (!isVisible) return

  val context = LocalContext.current
  val colors = MsAttorneyTheme.colors
  var title by remember(initialHabit) { mutableStateOf(initialHabit?.title ?: "") }
  var description by remember(initialHabit) { mutableStateOf(initialHabit?.description ?: "") }
  var selectedSlot by remember(initialHabit) { mutableStateOf(initialHabit?.timeSlot ?: HabitTimeSlot.MORNING) }
  val isEditing = initialHabit != null

  LocalizedDialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = colors.surfaceRaised,
      border = BorderStroke(1.dp, colors.borderSubtle),
      tonalElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
        .testTag("add_habit_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(24.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (isEditing) {
              stringResource(R.string.add_habit_edit_title)
            } else {
              stringResource(R.string.add_habit_create_title)
            },
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp
            ),
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
          )
          IconButton(
            onClick = onDismiss,
            modifier = Modifier
              .size(48.dp)
              .accessibleFocusRing(shape = CircleShape)
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = stringResource(R.string.common_close),
              tint = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text(stringResource(R.string.add_habit_title_label)) },
          placeholder = { Text(stringResource(R.string.add_habit_title_placeholder)) },
          colors = MsAttorneyTheme.outlinedFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .accessibleFocusRing(shape = RoundedCornerShape(8.dp))
            .testTag("habit_title_input"),
          singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text(stringResource(R.string.add_habit_desc_label)) },
          placeholder = { Text(stringResource(R.string.add_habit_desc_placeholder)) },
          colors = MsAttorneyTheme.outlinedFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .accessibleFocusRing(shape = RoundedCornerShape(8.dp))
            .testTag("habit_desc_input"),
          singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = stringResource(R.string.add_habit_time_of_day),
          fontSize = 13.sp,
          fontWeight = FontWeight.SemiBold,
          color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          HabitTimeSlot.entries.forEach { slot ->
            val isSelected = selectedSlot == slot
            Box(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .accessibleFocusRing(shape = RoundedCornerShape(8.dp))
                .border(
                  width = if (isSelected) 1.5.dp else 1.dp,
                  color = if (isSelected) colors.infoAccent else colors.borderSubtle,
                  shape = RoundedCornerShape(8.dp)
                )
                .background(if (isSelected) colors.infoContainer else Color.Transparent)
                .clickable { selectedSlot = slot }
                .padding(horizontal = 4.dp, vertical = 10.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = slot.localizedLabel(context),
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) colors.textPrimary else colors.textSecondary,
                textAlign = TextAlign.Center
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
          onClick = {
            if (title.isNotBlank()) {
              if (initialHabit != null) {
                onEditHabit(initialHabit.id, title, description, selectedSlot)
              } else {
                onAddHabit(title, description, selectedSlot)
              }
            }
          },
          enabled = title.isNotBlank(),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .accessibleFocusRing(shape = RoundedCornerShape(12.dp))
            .testTag("save_habit_button"),
          colors = MsAttorneyTheme.primaryButtonColors(),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text(
            if (isEditing) {
              stringResource(R.string.add_habit_save_changes)
            } else {
              stringResource(R.string.add_habit_add_button)
            },
            fontWeight = FontWeight.Bold
          )
        }
      }
    }
  }
}
