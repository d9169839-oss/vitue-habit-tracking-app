package com.kryphralabs.virtue.habittracker.presentation.programs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramActivityStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramProgress
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ScheduledProgramActivity
import com.kryphralabs.virtue.habittracker.presentation.components.GlassIconButton
import com.kryphralabs.virtue.habittracker.presentation.components.Overline
import com.kryphralabs.virtue.habittracker.presentation.components.PrimaryButton
import com.kryphralabs.virtue.habittracker.presentation.components.ProgressRing
import com.kryphralabs.virtue.habittracker.presentation.components.SecondaryGlassButton
import com.kryphralabs.virtue.habittracker.presentation.theme.GlassCard
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Days listed under today before "Show all days". */
private const val UPCOMING_DAYS = 6

/** A plan in progress: where you are, today's steps to tick off, and the days ahead. */
@Composable
internal fun ActiveProgramScreen(
    progress: ProgramProgress,
    onBack: () -> Unit,
    onAdjust: () -> Unit,
    onActivityStatus: (String, ProgramActivityStatus) -> Unit,
    onProgramStatus: (ProgramStatus) -> Unit,
    onDelete: () -> Unit,
    startTodaySession: Boolean = false,
    onSessionStarted: () -> Unit = {}
) {
    val enrollment = progress.enrollment
    val today = LocalDate.now().toEpochDay()
    val todayActivity = progress.todayActivities.firstOrNull()
    var timerActivityId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAllDays by rememberSaveable { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    LaunchedEffect(startTodaySession) {
        if (startTodaySession) {
            timerActivityId = progress.todaySessions
                .firstOrNull { it.status != ProgramActivityStatus.COMPLETED }?.id
            onSessionStarted()
        }
    }

    val otherDays = remember(progress.activities, showAllDays, today) {
        if (showAllDays) {
            progress.activities.filter { it.epochDay != today }
        } else {
            progress.activities.filter { it.epochDay > today }.take(UPCOMING_DAYS)
        }
    }
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomInset + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            PlanHeader(
                title = enrollment.titleSnapshot,
                status = enrollment.status,
                onBack = onBack,
                onAdjust = onAdjust,
                onProgramStatus = onProgramStatus,
                onDelete = { showDelete = true }
            )
        }
        item(key = "progress") { PlanProgress(progress) }
        item(key = "today") {
            when {
                enrollment.status == ProgramStatus.PAUSED ->
                    MessageCard(
                        title = stringResource(R.string.plan_paused_title),
                        body = stringResource(R.string.plan_paused_body),
                        action = stringResource(R.string.plan_resume),
                        onAction = { onProgramStatus(ProgramStatus.ACTIVE) }
                    )
                todayActivity == null && today < enrollment.startEpochDay ->
                    MessageCard(
                        title = stringResource(R.string.plan_not_started_title, enrollment.startEpochDay.dayText()),
                        body = stringResource(R.string.plan_not_started_body)
                    )
                todayActivity == null ->
                    MessageCard(
                        title = stringResource(R.string.plan_over_title),
                        body = stringResource(R.string.plan_over_body)
                    )
                todayActivity.estimatedMinutes == 0 ->
                    MessageCard(
                        title = stringResource(R.string.plan_rest_title),
                        body = stringResource(R.string.plan_rest_body)
                    )
                else -> TodayCard(
                    activity = todayActivity,
                    templateId = enrollment.templateId,
                    onStartTimer = { timerActivityId = todayActivity.id },
                    onStatus = { onActivityStatus(todayActivity.id, it) }
                )
            }
        }
        if (otherDays.isNotEmpty() || showAllDays) {
            item(key = "days_title") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(if (showAllDays) R.string.plan_all_days else R.string.plan_coming_up),
                        style = MaterialTheme.typography.headlineSmall,
                        color = LocalVirtueColors.current.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                    TextButton(onClick = { showAllDays = !showAllDays }) {
                        Text(
                            text = stringResource(if (showAllDays) R.string.plan_show_less else R.string.plan_show_all),
                            style = MaterialTheme.typography.labelLarge,
                            color = LocalVirtueColors.current.accent
                        )
                    }
                }
            }
            items(otherDays, key = { it.id }) { activity ->
                DayRow(
                    activity = activity,
                    templateId = enrollment.templateId,
                    canLog = activity.epochDay < today,
                    onStatus = { onActivityStatus(activity.id, it) }
                )
            }
        }
    }

    progress.activities.firstOrNull { it.id == timerActivityId }?.let { activity ->
        SessionTimerSheet(
            activity = activity,
            templateId = enrollment.templateId,
            onDismiss = { timerActivityId = null },
            onFinish = {
                onActivityStatus(activity.id, ProgramActivityStatus.COMPLETED)
                timerActivityId = null
            }
        )
    }

    if (showDelete) {
        val colors = LocalVirtueColors.current
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text(stringResource(R.string.plan_remove_title), style = MaterialTheme.typography.headlineSmall) },
            text = { Text(stringResource(R.string.plan_remove_body), style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = { showDelete = false; onDelete() }) {
                    Text(stringResource(R.string.plan_remove), color = colors.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}

@Composable
private fun PlanHeader(
    title: String,
    status: ProgramStatus,
    onBack: () -> Unit,
    onAdjust: () -> Unit,
    onProgramStatus: (ProgramStatus) -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    fun choose(action: () -> Unit) {
        menuOpen = false
        action()
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassIconButton(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.auth_back), onBack)
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = LocalVirtueColors.current.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).semantics { heading() }
        )
        Box {
            GlassIconButton(Icons.Outlined.MoreVert, stringResource(R.string.plan_more), { menuOpen = true })
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem({ Text(stringResource(R.string.plan_change)) }, { choose(onAdjust) })
                if (status == ProgramStatus.PAUSED) {
                    DropdownMenuItem(
                        { Text(stringResource(R.string.plan_resume)) },
                        { choose { onProgramStatus(ProgramStatus.ACTIVE) } }
                    )
                } else {
                    DropdownMenuItem(
                        { Text(stringResource(R.string.plan_pause)) },
                        { choose { onProgramStatus(ProgramStatus.PAUSED) } }
                    )
                }
                DropdownMenuItem(
                    { Text(stringResource(R.string.plan_finish)) },
                    { choose { onProgramStatus(ProgramStatus.COMPLETED) } }
                )
                DropdownMenuItem(
                    { Text(stringResource(R.string.plan_remove), color = LocalVirtueColors.current.danger) },
                    { choose(onDelete) }
                )
            }
        }
    }
}

@Composable
private fun PlanProgress(progress: ProgramProgress) {
    val colors = LocalVirtueColors.current
    GlassCard(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp).semantics(mergeDescendants = true) { },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProgressRing(progress = progress.progressPercent / 100f, size = 64.dp, strokeWidth = 7.dp) {
                Text(
                    text = stringResource(R.string.percent, progress.progressPercent),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.programs_day_of, progress.currentDay(), progress.enrollment.durationDays),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = stringResource(R.string.plan_sessions_done, progress.completedCount, progress.totalCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMuted
                )
            }
        }
    }
}

@Composable
private fun MessageCard(title: String, body: String, action: String? = null, onAction: () -> Unit = {}) {
    val colors = LocalVirtueColors.current
    GlassCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
            if (action != null) PrimaryButton(action, onAction, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun TodayCard(
    activity: ScheduledProgramActivity,
    templateId: String,
    onStartTimer: () -> Unit,
    onStatus: (ProgramActivityStatus) -> Unit
) {
    val colors = LocalVirtueColors.current
    val haptics = LocalHapticFeedback.current
    val isDone = activity.status == ProgramActivityStatus.COMPLETED
    val isSkipped = activity.status == ProgramActivityStatus.SKIPPED
    val session = activity.session(templateId)
    val ticks = rememberStepTicks(activity.id)

    GlassCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Overline(stringResource(R.string.plan_today))
                    Text(
                        text = stringResource(R.string.detail_daily_value, activity.estimatedMinutes),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textMuted
                    )
                }
                Text(session.title, style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
            }
            session.steps.forEachIndexed { index, step ->
                StepRow(
                    text = step,
                    isDone = isDone || index in ticks.done,
                    enabled = !isDone,
                    onToggle = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        ticks.toggle(index)
                        // The last tick finishes the session: there is nothing left to press.
                        if (ticks.done.size == session.steps.size) onStatus(ProgramActivityStatus.COMPLETED)
                    }
                )
            }
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isDone || isSkipped) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Outlined.CheckCircle else Icons.Outlined.Bedtime,
                            contentDescription = null,
                            tint = if (isDone) colors.success else colors.textMuted
                        )
                        Text(
                            text = stringResource(if (isDone) R.string.plan_done_today else R.string.plan_skipped_today),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isDone) colors.success else colors.textMuted,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            ticks.clear()
                            onStatus(ProgramActivityStatus.PENDING)
                        }) { Text(stringResource(R.string.action_undo), color = colors.accent) }
                    }
                } else {
                    PrimaryButton(
                        text = stringResource(R.string.plan_start_timer, activity.estimatedMinutes),
                        icon = Icons.Outlined.Timer,
                        onClick = onStartTimer,
                        minHeight = 52.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SecondaryGlassButton(
                            text = stringResource(R.string.home_option_done),
                            onClick = { onStatus(ProgramActivityStatus.COMPLETED) },
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryGlassButton(
                            text = stringResource(R.string.plan_skip_today),
                            onClick = { onStatus(ProgramActivityStatus.SKIPPED) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

/** One short action with a circle to tick. */
@Composable
internal fun StepRow(text: String, isDone: Boolean, enabled: Boolean, onToggle: () -> Unit) {
    val colors = LocalVirtueColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleableStep(isDone, enabled, onToggle)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = if (isDone) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (isDone) colors.success else colors.accent,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isDone) colors.textMuted else colors.textPrimary
        )
    }
}

@Composable
private fun DayRow(
    activity: ScheduledProgramActivity,
    templateId: String,
    canLog: Boolean,
    onStatus: (ProgramActivityStatus) -> Unit
) {
    val colors = LocalVirtueColors.current
    val isRest = activity.estimatedMinutes == 0
    val isDone = activity.status == ProgramActivityStatus.COMPLETED
    val session = activity.session(templateId)
    var expanded by rememberSaveable(activity.id) { mutableStateOf(false) }
    GlassCard(Modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isRest) Modifier else Modifier.clickable(role = Role.Button) { expanded = !expanded })
                    .semantics(mergeDescendants = true) { }
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(Modifier.weight(1f)) {
                    Text(session.title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                    Text(
                        text = stringResource(R.string.plan_day_line, activity.dayIndex, activity.epochDay.dayText()),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textMuted
                    )
                }
                Text(
                    text = when {
                        isDone -> stringResource(R.string.home_state_done)
                        activity.status == ProgramActivityStatus.SKIPPED -> stringResource(R.string.plan_skipped)
                        isRest -> stringResource(R.string.plan_rest)
                        else -> stringResource(R.string.detail_daily_value, activity.estimatedMinutes)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isDone) colors.success else colors.textMuted
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(200)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(100))
            ) {
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StepList(session.steps)
                    if (canLog && !isDone) {
                        SecondaryGlassButton(
                            text = stringResource(R.string.home_option_done),
                            onClick = { onStatus(ProgramActivityStatus.COMPLETED) },
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

/** Numbered steps to read, where nothing can be ticked. */
@Composable
internal fun StepList(steps: List<String>) {
    val colors = LocalVirtueColors.current
    steps.forEachIndexed { index, step ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("${index + 1}", style = MaterialTheme.typography.titleSmall, color = colors.accent)
            Text(step, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
        }
    }
}

private fun Long.dayText(): String =
    LocalDate.ofEpochDay(this).format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
