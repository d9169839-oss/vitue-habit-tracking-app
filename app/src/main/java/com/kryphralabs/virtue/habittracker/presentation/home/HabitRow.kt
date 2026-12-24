package com.kryphralabs.virtue.habittracker.presentation.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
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
import com.kryphralabs.virtue.habittracker.presentation.components.StreakBadge
import com.kryphralabs.virtue.habittracker.presentation.habitVisualForTitle
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.glass

private val RowShape = RoundedCornerShape(22.dp)

/**
 * One habit. A tap anywhere toggles done, a long press opens details, and a swipe marks done or rest.
 * TalkBack gets the same choices as custom actions.
 */
@Composable
fun HabitRow(
    entry: HabitDayEntry,
    onToggle: () -> Unit,
    onRest: () -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val onSwipeDone by rememberUpdatedState { if (entry.status != HabitDayStatus.COMPLETED) onToggle() }
    val onSwipeRest by rememberUpdatedState { if (entry.status != HabitDayStatus.NOT_COMPLETED) onRest() }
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
        HabitRowContent(entry, onToggle, onRest, onOpenDetails)
    }
}

@Composable
private fun HabitRowContent(
    entry: HabitDayEntry,
    onToggle: () -> Unit,
    onRest: () -> Unit,
    onOpenDetails: () -> Unit
) {
    val colors = LocalVirtueColors.current
    val isDone = entry.status == HabitDayStatus.COMPLETED
    val isRest = entry.status == HabitDayStatus.NOT_COMPLETED
    val tint by animateColorAsState(
        if (isDone) colors.successContainer else colors.successContainer.copy(alpha = 0f),
        tween(200),
        label = "rowTint"
    )
    val state = stringResource(
        when {
            isDone -> R.string.home_state_done
            isRest -> R.string.home_state_rest
            else -> R.string.home_state_open
        }
    )
    val toggleLabel = stringResource(if (isDone) R.string.home_action_mark_open else R.string.home_action_mark_done)
    val restLabel = stringResource(R.string.home_action_rest)
    val detailsLabel = stringResource(R.string.home_action_details)
    val (icon, _) = habitVisualForTitle(entry.habit.title)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass(RowShape, tint = tint)
            .combinedClickable(
                role = Role.Checkbox,
                onClickLabel = toggleLabel,
                onLongClickLabel = detailsLabel,
                onLongClick = onOpenDetails,
                onClick = onToggle
            )
            .semantics(mergeDescendants = true) {
                stateDescription = state
                customActions = listOf(
                    CustomAccessibilityAction(restLabel) { onRest(); true },
                    CustomAccessibilityAction(detailsLabel) { onOpenDetails(); true }
                )
            }
            .defaultMinSize(minHeight = 72.dp)
            .padding(start = 14.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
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
            if (isDone || isRest) {
                Text(
                    text = state,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isDone) colors.success else colors.textMuted
                )
            }
        }
        StreakBadge(entry.currentStreak, compact = true)
        CheckCircle(isDone = isDone, isRest = isRest)
    }
}

/** Decorative: the whole row is the control. */
@Composable
private fun CheckCircle(isDone: Boolean, isRest: Boolean) {
    val colors = LocalVirtueColors.current
    val fill by animateColorAsState(
        if (isDone) colors.success else colors.success.copy(alpha = 0f),
        tween(200),
        label = "checkFill"
    )
    Box(
        modifier = Modifier
            .size(48.dp)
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
