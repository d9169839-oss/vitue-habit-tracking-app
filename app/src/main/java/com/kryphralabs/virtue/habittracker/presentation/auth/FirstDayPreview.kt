package com.kryphralabs.virtue.habittracker.presentation.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCategory
import com.kryphralabs.virtue.habittracker.presentation.components.CoverCard
import com.kryphralabs.virtue.habittracker.presentation.components.IconTile
import com.kryphralabs.virtue.habittracker.presentation.components.ProgressBarThin
import com.kryphralabs.virtue.habittracker.presentation.habitVisualForTitle
import com.kryphralabs.virtue.habittracker.presentation.home.CheckMark
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlock
import com.kryphralabs.virtue.habittracker.presentation.onboarding.DraftHabit
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingAnswers
import com.kryphralabs.virtue.habittracker.presentation.onboarding.PageTitle
import com.kryphralabs.virtue.habittracker.presentation.onboarding.PlanCover
import com.kryphralabs.virtue.habittracker.presentation.onboarding.meta
import com.kryphralabs.virtue.habittracker.presentation.onboarding.planMinutesMeta
import com.kryphralabs.virtue.habittracker.presentation.onboarding.text
import com.kryphralabs.virtue.habittracker.presentation.programs.cover
import com.kryphralabs.virtue.habittracker.presentation.programs.label
import com.kryphralabs.virtue.habittracker.presentation.programs.programIcon
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.glass
import kotlinx.coroutines.delay

private const val TICK_DELAY_MILLIS = 600L

/**
 * What is waiting behind sign-up: the habits, plan and reminder chosen during onboarding, or a short
 * sample day for people who skipped it. The first habit ticks itself once, then nothing moves.
 */
@Composable
internal fun FirstDayPreview(answers: OnboardingAnswers?) {
    val sample = listOf(
        DraftHabit(stringResource(R.string.welcome_week_water), HabitTimeBlock.MORNING),
        DraftHabit(stringResource(R.string.welcome_week_walk), HabitTimeBlock.ANYTIME)
    )
    PageTitle(
        title = stringResource(if (answers == null) R.string.first_day_sample_title else R.string.first_day_title),
        body = stringResource(if (answers == null) R.string.first_day_sample_body else R.string.first_day_body)
    )
    DayPreview(
        label = stringResource(if (answers == null) R.string.first_day_sample_label else R.string.first_day_label),
        habits = answers?.chosenHabits?.sortedBy { it.block } ?: sample
    )
    if (answers == null) {
        PlanSamples()
    } else {
        answers.plan?.let { PlanCover(it, stringResource(R.string.first_day_plan), planMinutesMeta(it, answers.minutes)) }
        answers.reminderTime?.let { ReminderLine(it.text()) }
    }
}

@Composable
private fun DayPreview(label: String, habits: List<DraftHabit>) {
    if (habits.isEmpty()) return
    val colors = LocalVirtueColors.current
    var isTicked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(TICK_DELAY_MILLIS)
        isTicked = true
    }
    val done = if (isTicked) 1 else 0

    Column(Modifier.padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Text(
                text = stringResource(R.string.first_day_count, done, habits.size),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.accent
            )
        }
        ProgressBarThin(progress = done.toFloat() / habits.size)
    }
    habits.forEachIndexed { index, habit -> PreviewRow(habit, isDone = index == 0 && isTicked) }
}

/** Looks like a habit on Home, but it is a picture of one: nothing here can be tapped. */
@Composable
private fun PreviewRow(habit: DraftHabit, isDone: Boolean) {
    val colors = LocalVirtueColors.current
    val (icon, _) = habitVisualForTitle(habit.title)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(22.dp), tint = if (isDone) colors.successContainer else Color.Transparent)
            .semantics(mergeDescendants = true) { }
            .defaultMinSize(minHeight = 68.dp)
            .padding(start = 14.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconTile(icon = icon, size = 40.dp, tint = colors.success)
        Column(Modifier.weight(1f)) {
            Text(
                text = habit.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.alpha(if (isDone) 0.55f else 1f)
            )
            Text(
                text = if (isDone) stringResource(R.string.home_state_done) else habit.meta(),
                style = MaterialTheme.typography.labelMedium,
                color = if (isDone) colors.success else colors.textMuted
            )
        }
        CheckMark(isDone = isDone, isRest = false, modifier = Modifier.size(44.dp))
    }
}

@Composable
private fun ReminderLine(time: String) {
    val muted = LocalVirtueColors.current.textMuted
    Row(
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Outlined.NotificationsNone, contentDescription = null, tint = muted, modifier = Modifier.size(18.dp))
        Text(stringResource(R.string.first_day_one_reminder, time), style = MaterialTheme.typography.labelLarge, color = muted)
    }
}

@Composable
private fun PlanSamples() {
    val colors = LocalVirtueColors.current
    Text(
        text = stringResource(R.string.first_day_sample_plans, ProgramCatalog.all.size),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = colors.textPrimary,
        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 6.dp)
    )
    val samples = remember {
        listOf(ProgramCategory.FITNESS, ProgramCategory.MINDFULNESS, ProgramCategory.SELF_GROOMING)
            .mapNotNull { category -> ProgramCatalog.all.firstOrNull { it.category == category } }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        samples.forEach { template ->
            CoverCard(
                gradient = template.category.cover(colors),
                faintIcon = programIcon(template.id),
                faintIconSize = 80.dp,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.weight(1f).heightIn(min = 92.dp)
            ) {
                Text(
                    text = stringResource(template.category.label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onCover,
                    modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }
    }
}
