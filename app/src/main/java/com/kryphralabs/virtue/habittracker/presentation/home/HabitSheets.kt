package com.kryphralabs.virtue.habittracker.presentation.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayEntry
import com.kryphralabs.virtue.habittracker.presentation.components.FilterChip
import com.kryphralabs.virtue.habittracker.presentation.components.Overline
import com.kryphralabs.virtue.habittracker.presentation.components.PrimaryButton
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors

private const val MAX_NAME = 60
private const val MAX_DESCRIPTION = 240

private val HabitIdeas = listOf(
    R.string.editor_idea_morning_glass_water to R.string.editor_idea_one_easy_win_first_5,
    R.string.editor_idea_5_minute_morning_daylight to R.string.editor_idea_step_window_or_outside_natural,
    R.string.editor_idea_10_minute_walk to R.string.editor_idea_gentle_steps_or_stretching_showing,
    R.string.editor_idea_evening_screen_wind_down to R.string.editor_idea_put_away_endless_feeds_30
)

/** What the editor saves. [habitId] is null for a new habit. */
data class HabitDraft(
    val habitId: String?,
    val title: String,
    val description: String,
    val timeBlock: HabitTimeBlock
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitEditorSheet(
    initial: HabitDraft,
    onDismiss: () -> Unit,
    onSave: (HabitDraft, onError: (String) -> Unit) -> Unit
) {
    val colors = LocalVirtueColors.current
    val isNew = initial.habitId == null
    var title by rememberSaveable { mutableStateOf(initial.title) }
    var description by rememberSaveable { mutableStateOf(initial.description) }
    var block by rememberSaveable { mutableStateOf(initial.timeBlock) }
    // A new habit follows the wording of its name until the person picks a time.
    var hasPickedBlock by rememberSaveable { mutableStateOf(!isNew) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    val nameError = stringResource(R.string.editor_error_name)
    val nameLengthError = stringResource(R.string.editor_error_name_length)
    val descriptionLengthError = stringResource(R.string.editor_error_description_length)

    fun edit(newTitle: String = title, newDescription: String = description) {
        title = newTitle
        description = newDescription
        error = null
        if (!hasPickedBlock) block = HabitTimeBlock.inferFromText(newTitle, newDescription)
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = colors.textPrimary,
        unfocusedTextColor = colors.textPrimary,
        focusedBorderColor = colors.accent,
        unfocusedBorderColor = colors.textMuted,
        focusedLabelColor = colors.accent,
        unfocusedLabelColor = colors.textMuted,
        cursorColor = colors.accent
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(if (isNew) R.string.editor_title_new else R.string.editor_title_edit),
                style = MaterialTheme.typography.headlineMedium
            )
            OutlinedTextField(
                value = title,
                onValueChange = { edit(newTitle = it) },
                label = { Text(stringResource(R.string.editor_name)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { edit(newDescription = it) },
                label = { Text(stringResource(R.string.editor_description)) },
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            if (isNew) {
                Overline(stringResource(R.string.editor_ideas))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HabitIdeas.forEach { (ideaRes, detailRes) ->
                        val idea = stringResource(ideaRes)
                        val detail = stringResource(detailRes)
                        FilterChip(text = idea, selected = title == idea, onClick = { edit(idea, detail) })
                    }
                }
            }
            Overline(stringResource(R.string.editor_time))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HabitTimeBlock.entries.forEach { option ->
                    FilterChip(
                        text = stringResource(option.label),
                        selected = block == option,
                        onClick = { block = option; hasPickedBlock = true }
                    )
                }
            }
            error?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.danger,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
            PrimaryButton(
                text = stringResource(if (isNew) R.string.editor_create else R.string.editor_save),
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanDescription = description.trim()
                    error = when {
                        cleanTitle.isEmpty() -> nameError
                        cleanTitle.length > MAX_NAME -> nameLengthError
                        cleanDescription.length > MAX_DESCRIPTION -> descriptionLengthError
                        else -> null
                    }
                    if (error == null) {
                        onSave(HabitDraft(initial.habitId, cleanTitle, cleanDescription, block)) { error = it }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                minHeight = 52.dp
            )
        }
    }
}

/** Opened with a long press on a habit. */
@Composable
fun HabitDetailSheet(
    entry: HabitDayEntry,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onRest: () -> Unit,
    onArchive: () -> Unit
) {
    val colors = LocalVirtueColors.current
    ModalBottomSheet(onDismissRequest = onDismiss, contentColor = colors.textPrimary) {
        Column(Modifier.navigationBarsPadding().padding(bottom = 12.dp)) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(entry.habit.title, style = MaterialTheme.typography.headlineMedium)
                if (entry.habit.description.isNotBlank()) {
                    Text(entry.habit.description, style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
                }
            }
            SheetAction(Icons.Outlined.Edit, stringResource(R.string.home_action_edit), onEdit)
            SheetAction(Icons.Outlined.Bedtime, stringResource(R.string.home_action_rest), onRest)
            SheetAction(Icons.Outlined.Archive, stringResource(R.string.home_action_archive), onArchive)
        }
    }
}

@Composable
private fun SheetAction(icon: ImageVector, text: String, onClick: () -> Unit) {
    val colors = LocalVirtueColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .defaultMinSize(minHeight = 56.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(icon, contentDescription = null, tint = colors.accent, modifier = Modifier.size(22.dp))
        Text(text, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
    }
}
