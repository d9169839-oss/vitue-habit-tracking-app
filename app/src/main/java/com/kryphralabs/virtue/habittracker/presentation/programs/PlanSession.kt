package com.kryphralabs.virtue.habittracker.presentation.programs

import android.content.Context
import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.domain.model.program.ScheduledProgramActivity
import com.kryphralabs.virtue.habittracker.domain.model.program.catalog.ProgramSession
import com.kryphralabs.virtue.habittracker.domain.model.program.catalog.ProgramSessions
import com.kryphralabs.virtue.habittracker.presentation.components.PrimaryButton
import com.kryphralabs.virtue.habittracker.presentation.components.ProgressRing
import com.kryphralabs.virtue.habittracker.presentation.components.SecondaryGlassButton
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import java.util.Locale
import kotlinx.coroutines.delay

private const val STEP_PREFS = "virtue_plan_steps"

/** The short version of a scheduled day. Unknown days fall back to their stored text as one step. */
internal fun ScheduledProgramActivity.session(templateId: String): ProgramSession =
    ProgramSessions.find(templateId, title, isRestDay = estimatedMinutes == 0)
        ?: ProgramSession(title, listOf(instructions))

/** Steps ticked for one day of a plan. Kept on this phone only; the plan itself stores just "done". */
internal class StepTicks(private val activityId: String, context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(STEP_PREFS, Context.MODE_PRIVATE)
    var done: Set<Int> by mutableStateOf(
        prefs.getStringSet(activityId, null).orEmpty().mapNotNull(String::toIntOrNull).toSet()
    )
        private set

    fun toggle(index: Int) = save(if (index in done) done - index else done + index)
    fun clear() = save(emptySet())

    private fun save(steps: Set<Int>) {
        done = steps
        prefs.edit {
            if (steps.isEmpty()) remove(activityId) else putStringSet(activityId, steps.map(Int::toString).toSet())
        }
    }
}

@Composable
internal fun rememberStepTicks(activityId: String): StepTicks {
    val context = LocalContext.current
    return remember(activityId) { StepTicks(activityId, context) }
}

internal fun Modifier.toggleableStep(isDone: Boolean, enabled: Boolean, onToggle: () -> Unit): Modifier =
    toggleable(value = isDone, enabled = enabled, role = Role.Checkbox) { onToggle() }

/** Countdown with the day's steps underneath. Leaving it open keeps the right time, even in the background. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SessionTimerSheet(
    activity: ScheduledProgramActivity,
    templateId: String,
    onDismiss: () -> Unit,
    onFinish: () -> Unit
) {
    val colors = LocalVirtueColors.current
    val session = activity.session(templateId)
    val ticks = rememberStepTicks(activity.id)
    val totalMillis = activity.estimatedMinutes.coerceAtLeast(1) * 60_000L
    var isRunning by rememberSaveable(activity.id) { mutableStateOf(true) }
    // Time left when the clock last started, and when that was.
    var leftAtStart by rememberSaveable(activity.id) { mutableLongStateOf(totalMillis) }
    var startedAt by rememberSaveable(activity.id) { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var left by remember(activity.id) { mutableLongStateOf(leftAtStart) }

    LaunchedEffect(isRunning, startedAt) {
        while (isRunning) {
            left = (leftAtStart - (SystemClock.elapsedRealtime() - startedAt)).coerceAtLeast(0L)
            if (left == 0L) break
            delay(250L)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = session.title,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            ProgressRing(
                progress = 1f - left.toFloat() / totalMillis,
                size = 172.dp,
                strokeWidth = 10.dp,
                progressColor = if (left == 0L) colors.success else colors.accent
            ) {
                val seconds = (left + 999) / 1000
                Text(
                    text = if (left == 0L) stringResource(R.string.plan_time_up)
                    else String.format(Locale.getDefault(), "%d:%02d", seconds / 60, seconds % 60),
                    style = MaterialTheme.typography.headlineLarge.copy(fontFeatureSettings = "lnum, tnum"),
                    fontSize = if (left == 0L) 24.sp else 40.sp,
                    lineHeight = 44.sp
                )
            }
            Column(Modifier.fillMaxWidth()) {
                session.steps.forEachIndexed { index, step ->
                    StepRow(step, isDone = index in ticks.done, enabled = true, onToggle = { ticks.toggle(index) })
                }
            }
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (left > 0L) {
                    SecondaryGlassButton(
                        text = stringResource(if (isRunning) R.string.plan_timer_pause else R.string.plan_timer_resume),
                        onClick = {
                            if (isRunning) leftAtStart = left else startedAt = SystemClock.elapsedRealtime()
                            isRunning = !isRunning
                        },
                        minHeight = 52.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
                PrimaryButton(
                    text = stringResource(R.string.plan_timer_finish),
                    onClick = onFinish,
                    minHeight = 52.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
