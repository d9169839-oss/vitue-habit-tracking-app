package com.kryphralabs.virtue.habittracker.presentation.auth

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.NotificationsOff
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCategory
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramTemplate
import com.kryphralabs.virtue.habittracker.presentation.components.CoverCard
import com.kryphralabs.virtue.habittracker.presentation.components.IconTile
import com.kryphralabs.virtue.habittracker.presentation.components.ProgressBarThin
import com.kryphralabs.virtue.habittracker.presentation.habitVisualForTitle
import com.kryphralabs.virtue.habittracker.presentation.home.CheckMark
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlock
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingReminderCadence
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingSanctuaryDraft
import com.kryphralabs.virtue.habittracker.presentation.programs.cover
import com.kryphralabs.virtue.habittracker.presentation.programs.label
import com.kryphralabs.virtue.habittracker.presentation.programs.programIcon
import com.kryphralabs.virtue.habittracker.presentation.theme.EditorialSerifFontFamily
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.glass
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.delay

private const val MAX_PREVIEW_HABITS = 2
private const val TICK_DELAY_MILLIS = 800L

/** Hour of the morning message in the "Morning & Evening" rhythm. */
private const val MORNING_MESSAGE_HOUR = 9

private data class PreviewHabit(val title: String, val block: HabitTimeBlock)

/**
 * What is waiting behind sign-in: the habits, plan and reminder chosen during onboarding, or a short
 * sample day for people who skipped it. The first habit ticks itself once, then nothing moves.
 */
@Composable
internal fun FirstDayPreview(
    draft: OnboardingSanctuaryDraft?,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    val ownDraft = draft?.takeIf { it.completedPreAuthSetup }
    val sampleTitles = listOf(
        stringResource(R.string.editor_idea_morning_glass_water),
        stringResource(R.string.editor_idea_10_minute_walk)
    )
    val habits = remember(ownDraft, sampleTitles) {
        if (ownDraft == null) {
            sampleTitles.map { PreviewHabit(it, HabitTimeBlock.inferFromText(it)) }
        } else {
            ownDraft.starterHabits
                .map { (title, description) -> PreviewHabit(title, HabitTimeBlock.inferFromText(title, description)) }
                .sortedBy { it.block }
        }
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Brand()
        Headline(
            title = stringResource(
                when {
                    ownDraft == null -> R.string.first_day_sample_title
                    habits.isEmpty() -> R.string.first_day_space_title
                    else -> R.string.first_day_title
                }
            ),
            body = stringResource(if (ownDraft == null) R.string.first_day_sample_body else R.string.first_day_body),
            isCompact = isCompact
        )
        if (habits.isNotEmpty()) {
            DayPreview(
                label = stringResource(if (ownDraft == null) R.string.first_day_sample_label else R.string.first_day_label),
                habits = habits
            )
        }
        if (ownDraft == null) {
            PlanSamples()
        } else {
            SuggestedPlan(ownDraft)
            ReminderLine(ownDraft.reminderCadence)
        }
    }
}

@Composable
private fun Brand() {
    Row(
        modifier = Modifier.semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(painterResource(R.drawable.ic_virtue_logo), contentDescription = null, modifier = Modifier.size(34.dp))
        Text(
            text = stringResource(R.string.auth_virtue),
            fontFamily = EditorialSerifFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 19.sp,
            letterSpacing = 6.sp,
            color = LocalVirtueColors.current.textPrimary
        )
    }
}

@Composable
private fun Headline(title: String, body: String, isCompact: Boolean) {
    val colors = LocalVirtueColors.current
    Column(
        modifier = Modifier.padding(top = if (isCompact) 2.dp else 12.dp, bottom = if (isCompact) 0.dp else 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            fontFamily = EditorialSerifFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isCompact) 30.sp else 37.sp,
            lineHeight = if (isCompact) 33.sp else 40.sp,
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() }
        )
        Text(text = body, style = MaterialTheme.typography.bodyLarge, fontSize = 15.sp, color = colors.textMuted)
    }
}

@Composable
private fun DayPreview(label: String, habits: List<PreviewHabit>) {
    val colors = LocalVirtueColors.current
    val shown = habits.take(MAX_PREVIEW_HABITS)
    var isTicked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(TICK_DELAY_MILLIS)
        isTicked = true
    }
    val done = if (isTicked) 1 else 0

    Column(
        modifier = Modifier.padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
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
    shown.forEachIndexed { index, habit -> PreviewRow(habit, isDone = index == 0 && isTicked) }
    val hidden = habits.size - shown.size
    if (hidden > 0) {
        Text(
            text = pluralStringResource(R.plurals.first_day_more_habits, hidden, hidden),
            style = MaterialTheme.typography.labelMedium,
            color = colors.textMuted,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

/** Looks like a habit on Home, but it is a picture of one: nothing here can be tapped. */
@Composable
private fun PreviewRow(habit: PreviewHabit, isDone: Boolean) {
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
                text = stringResource(if (isDone) R.string.home_state_done else habit.block.label),
                style = MaterialTheme.typography.labelMedium,
                color = if (isDone) colors.success else colors.textMuted
            )
        }
        CheckMark(isDone = isDone, isRest = false, modifier = Modifier.size(44.dp))
    }
}

@Composable
private fun SuggestedPlan(draft: OnboardingSanctuaryDraft) {
    val colors = LocalVirtueColors.current
    val template: ProgramTemplate = draft.recommendedProgramId?.let(ProgramCatalog::find) ?: return
    // Repeat the wording the person saw during onboarding when it is about the same plan.
    val focus = draft.primaryFocus?.takeIf { it.recommendedProgramId == template.id }
    CoverCard(
        gradient = template.category.cover(colors),
        faintIcon = programIcon(template.id),
        faintIconSize = 130.dp,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 112.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .semantics(mergeDescendants = true) { }
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = stringResource(R.string.first_day_plan),
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.4.sp,
                color = colors.onCover
            )
            Text(
                text = focus?.let { stringResource(it.recommendedProgramTitle) } ?: template.title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onCover
            )
            Text(
                text = focus?.let { stringResource(it.recommendedProgramMeta) }
                    ?: stringResource(R.string.programs_meta_minutes, template.durationDays, template.defaultMinutesPerDay),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onCover
            )
        }
    }
}

@Composable
private fun ReminderLine(cadence: OnboardingReminderCadence) {
    val colors = LocalVirtueColors.current
    val format = remember { DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT) }
    val main = LocalTime.of(cadence.primaryHour, cadence.primaryMinute).format(format)
    val text = when {
        !cadence.remindersEnabled -> stringResource(R.string.first_day_no_reminders)
        cadence.dailyMotivationEnabled -> stringResource(
            R.string.first_day_two_reminders,
            LocalTime.of(MORNING_MESSAGE_HOUR, 0).format(format),
            main
        )
        else -> stringResource(R.string.first_day_one_reminder, main)
    }
    Row(
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (cadence.remindersEnabled) Icons.Outlined.NotificationsNone else Icons.Outlined.NotificationsOff,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(18.dp)
        )
        Text(text, style = MaterialTheme.typography.labelLarge, color = colors.textMuted)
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
