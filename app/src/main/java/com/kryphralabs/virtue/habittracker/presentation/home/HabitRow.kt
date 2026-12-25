package com.kryphralabs.virtue.habittracker.presentation.home

import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayEntry
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayStatus
import com.kryphralabs.virtue.habittracker.presentation.components.IconTile
import com.kryphralabs.virtue.habittracker.presentation.components.STREAK_BADGE_MIN
import com.kryphralabs.virtue.habittracker.presentation.habitVisualForTitle
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.glass

private val RowShape = RoundedCornerShape(22.dp)

/** How long a habit takes to open or close its options. */
internal const val EXPAND_MILLIS = 200

/** What can be done with a habit, from its row. */
@Immutable
data class HabitRowActions(
    val onToggleDone: () -> Unit,
    val onRest: () -> Unit,
    val onClear: () -> Unit,
    val onArchive: () -> Unit,
    val onOpenDetails: () -> Unit
)

/**
 * One habit. The circle marks it done, a tap on the card opens its options inside the same card, a
 * swipe marks done or rest, and a long press opens details. TalkBack gets the same choices as
 * custom actions.
 */
@Composable
fun HabitRow(
    entry: HabitDayEntry,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    actions: HabitRowActions,
    modifier: Modifier = Modifier
) {
    val onSwipeDone by rememberUpdatedState { if (entry.status != HabitDayStatus.COMPLETED) actions.onToggleDone() }
    val onSwipeRest by rememberUpdatedState { if (entry.status != HabitDayStatus.NOT_COMPLETED) actions.onRest() }
    val dismissState = rememberSwipeToDismissBoxState(positionalThreshold = { it * 0.3f })

    // settledValue changes only after the finger is lifted, so reset() is not cancelled by the drag.
    LaunchedEffect(dismissState.settledValue) {
        when (dismissState.settledValue) {
            SwipeToDismissBoxValue.StartToEnd -> onSwipeDone()
            SwipeToDismissBoxValue.EndToStart -> onSwipeRest()
            SwipeToDismissBoxValue.Settled -> return@LaunchedEffect
        }
        dismissState.reset()
    }

    // Both directions stay enabled: switching one off while the row is still open makes it jump to
    // the opposite side and run the wrong action.
    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        backgroundContent = { SwipeHint(dismissState.dismissDirection) }
    ) {
        HabitCard(entry, isExpanded, onExpandedChange, actions)
    }
}

@Composable
private fun HabitCard(
    entry: HabitDayEntry,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    actions: HabitRowActions
) {
    val colors = LocalVirtueColors.current
    val isDone = entry.status == HabitDayStatus.COMPLETED
    val tint by animateColorAsState(
        if (isDone) colors.successContainer else colors.successContainer.copy(alpha = 0f),
        tween(200),
        label = "rowTint"
    )
    Column(Modifier.fillMaxWidth().glass(RowShape, tint = tint)) {
        HabitSummary(entry, isExpanded, onExpandedChange, actions)
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(tween(EXPAND_MILLIS)) + fadeIn(tween(EXPAND_MILLIS)),
            exit = shrinkVertically(tween(EXPAND_MILLIS)) + fadeOut(tween(EXPAND_MILLIS / 2))
        ) {
            HabitOptions(entry.status, actions, onChosen = { onExpandedChange(false) })
        }
    }
}

@Composable
private fun HabitSummary(
    entry: HabitDayEntry,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    actions: HabitRowActions
) {
    val colors = LocalVirtueColors.current
    val isDone = entry.status == HabitDayStatus.COMPLETED
    val isRest = entry.status == HabitDayStatus.NOT_COMPLETED
    val state = stringResource(
        when {
            isDone -> R.string.home_state_done
            isRest -> R.string.home_state_rest
            else -> R.string.home_state_open
        }
    )
    val toggleLabel = stringResource(if (isDone) R.string.home_option_not_done else R.string.home_option_done)
    val restLabel = stringResource(R.string.home_option_rest)
    val detailsLabel = stringResource(R.string.home_action_details)
    val optionsLabel = stringResource(if (isExpanded) R.string.home_hide_options else R.string.home_show_options)
    val chevron by animateFloatAsState(if (isExpanded) 180f else 0f, tween(EXPAND_MILLIS), label = "chevron")
    val (icon, _) = habitVisualForTitle(entry.habit.title)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                role = Role.Button,
                onClickLabel = optionsLabel,
                onLongClickLabel = detailsLabel,
                onLongClick = actions.onOpenDetails,
                onClick = { onExpandedChange(!isExpanded) }
            )
            .semantics(mergeDescendants = true) {
                stateDescription = state
                customActions = listOf(
                    CustomAccessibilityAction(toggleLabel) { actions.onToggleDone(); true },
                    CustomAccessibilityAction(restLabel) { actions.onRest(); true },
                    CustomAccessibilityAction(detailsLabel) { actions.onOpenDetails(); true }
                )
            }
            .defaultMinSize(minHeight = 72.dp)
            .padding(start = 14.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconTile(icon = icon, size = 40.dp, tint = colors.success)
        Column(Modifier.weight(1f)) {
            Text(
                text = entry.habit.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.alpha(if (isDone) 0.55f else 1f)
            )
            HabitMeta(
                state = state.takeIf { isDone || isRest },
                streak = entry.currentStreak,
                color = if (isDone) colors.success else colors.textMuted
            )
        }
        Icon(
            imageVector = Icons.Outlined.KeyboardArrowDown,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(20.dp).rotate(chevron)
        )
        val circleLabel = stringResource(R.string.home_circle_label, toggleLabel, entry.habit.title)
        CheckMark(
            isDone = isDone,
            isRest = isRest,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .toggleable(value = isDone, role = Role.Checkbox) { actions.onToggleDone() }
                .semantics { contentDescription = circleLabel }
        )
    }
}

/** "Done · 5-day streak" under the name, so the name keeps the full width of the card. */
@Composable
private fun HabitMeta(state: String?, streak: Int, color: Color) {
    val hasStreak = streak >= STREAK_BADGE_MIN
    if (state == null && !hasStreak) return
    val accent = LocalVirtueColors.current.accent
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (state != null) Text(state, style = MaterialTheme.typography.labelMedium, color = color)
        if (hasStreak) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Icon(Icons.Outlined.LocalFireDepartment, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                Text(stringResource(R.string.streak_days, streak), style = MaterialTheme.typography.labelMedium, color = accent)
            }
        }
    }
}

/** The three choices under a habit. The first one always reverses or completes what the card shows. */
@Composable
private fun HabitOptions(status: HabitDayStatus, actions: HabitRowActions, onChosen: () -> Unit) {
    val isDone = status == HabitDayStatus.COMPLETED
    val isRest = status == HabitDayStatus.NOT_COMPLETED
    Column(Modifier.padding(bottom = 6.dp)) {
        HorizontalDivider(Modifier.padding(horizontal = 14.dp), color = LocalVirtueColors.current.track)
        if (isDone) {
            OptionRow(Icons.Outlined.RadioButtonUnchecked, stringResource(R.string.home_option_not_done)) {
                onChosen()
                actions.onClear()
            }
        } else {
            OptionRow(Icons.Outlined.Check, stringResource(R.string.home_option_done)) {
                onChosen()
                actions.onToggleDone()
            }
        }
        if (isRest) {
            OptionRow(Icons.Outlined.Bedtime, stringResource(R.string.home_option_clear_rest)) {
                onChosen()
                actions.onClear()
            }
        } else {
            OptionRow(Icons.Outlined.Bedtime, stringResource(R.string.home_option_rest)) {
                onChosen()
                actions.onRest()
            }
        }
        OptionRow(Icons.Outlined.Archive, stringResource(R.string.home_option_archive)) {
            onChosen()
            actions.onArchive()
        }
    }
}

@Composable
private fun OptionRow(icon: ImageVector, text: String, onClick: () -> Unit) {
    val colors = LocalVirtueColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .defaultMinSize(minHeight = 48.dp)
            // Lines the icons up with the center of the habit's own icon, and the text with its name.
            .padding(start = 24.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Icon(icon, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
        Text(text, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
    }
}

/** The circle at the end of a habit. The caller sets its size and what a tap does. */
@Composable
internal fun CheckMark(isDone: Boolean, isRest: Boolean, modifier: Modifier = Modifier) {
    val colors = LocalVirtueColors.current
    val fill by animateColorAsState(
        if (isDone) colors.success else colors.success.copy(alpha = 0f),
        tween(200),
        label = "checkFill"
    )
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(fill)
            .border(2.dp, if (isDone) colors.success else if (isRest) colors.textMuted else colors.accent, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (isRest) {
            Icon(Icons.Outlined.Bedtime, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(22.dp))
        }
        AnimatedVisibility(
            visible = isDone,
            enter = scaleIn(tween(200), initialScale = 0.5f) + fadeIn(tween(150)),
            exit = scaleOut(tween(150)) + fadeOut(tween(150))
        ) {
            Icon(Icons.Outlined.Check, contentDescription = null, tint = colors.onSuccess, modifier = Modifier.size(26.dp))
        }
    }
}

@Composable
private fun SwipeHint(direction: SwipeToDismissBoxValue) {
    if (direction == SwipeToDismissBoxValue.Settled) return
    val colors = LocalVirtueColors.current
    val isDone = direction == SwipeToDismissBoxValue.StartToEnd
    val content: Color = if (isDone) colors.success else colors.textMuted
    Row(
        modifier = Modifier
            .fillMaxSize()
            .clip(RowShape)
            .background(if (isDone) colors.successContainer else colors.track)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, if (isDone) Alignment.Start else Alignment.End)
    ) {
        Icon(
            imageVector = if (isDone) Icons.Outlined.Check else Icons.Outlined.Bedtime,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = stringResource(if (isDone) R.string.home_state_done else R.string.home_state_rest),
            style = MaterialTheme.typography.labelLarge,
            color = content
        )
    }
}
