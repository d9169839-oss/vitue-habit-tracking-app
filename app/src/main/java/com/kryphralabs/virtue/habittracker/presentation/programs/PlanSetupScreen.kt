package com.kryphralabs.virtue.habittracker.presentation.programs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramEquipment
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramPreferences
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramTemplate
import com.kryphralabs.virtue.habittracker.presentation.components.FilterChip
import com.kryphralabs.virtue.habittracker.presentation.components.GlassIconButton
import com.kryphralabs.virtue.habittracker.presentation.components.PrimaryButton
import com.kryphralabs.virtue.habittracker.presentation.theme.GlassCard
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import java.time.LocalDate
import kotlin.math.abs

/** One screen to fit a plan into someone's week. Everything has a sensible answer already chosen. */
@Composable
internal fun PlanSetupScreen(
    template: ProgramTemplate,
    initialPreferences: ProgramPreferences,
    initialStartEpochDay: Long,
    isAdjusting: Boolean,
    isSaving: Boolean,
    onBack: () -> Unit,
    onContinue: (ProgramPreferences, startEpochDay: Long) -> Unit
) {
    val colors = LocalVirtueColors.current
    val spec = remember(template.id) { ProgramCatalog.findDefinition(template.id)?.onboarding }
    val minuteChoices = spec?.step3MinuteChoices ?: listOf(template.defaultMinutesPerDay)
    val dayChoices = spec?.step3DayChoices ?: listOf(initialPreferences.availableDaysPerWeek)
    val today = remember { LocalDate.now().toEpochDay() }

    var minutes by rememberSaveable(template.id) { mutableIntStateOf(minuteChoices.closestTo(initialPreferences.availableMinutesPerDay)) }
    var days by rememberSaveable(template.id) { mutableIntStateOf(dayChoices.closestTo(initialPreferences.availableDaysPerWeek)) }
    var equipment by rememberSaveable(template.id) { mutableStateOf(initialPreferences.equipment) }
    var startDay by rememberSaveable(template.id) { mutableLongStateOf(maxOf(initialStartEpochDay, today)) }

    Column(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassIconButton(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.auth_back), onBack)
                Text(
                    text = template.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textMuted,
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = stringResource(if (isAdjusting) R.string.plan_setup_change_title else R.string.plan_setup_title),
                style = MaterialTheme.typography.headlineLarge,
                color = colors.textPrimary,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp).semantics { heading() }
            )
            Question(stringResource(R.string.plan_setup_minutes)) {
                minuteChoices.forEach { choice ->
                    FilterChip(stringResource(R.string.detail_daily_value, choice), minutes == choice, { minutes = choice })
                }
            }
            Question(stringResource(R.string.plan_setup_days)) {
                dayChoices.forEach { choice ->
                    val label = if (choice == 7) stringResource(R.string.plan_setup_every_day) else choice.toString()
                    FilterChip(label, days == choice, { days = choice })
                }
            }
            if (spec?.showEquipmentSelector == true) {
                Question(stringResource(R.string.plan_setup_equipment)) {
                    ProgramEquipment.entries.forEach { choice ->
                        FilterChip(choice.displayName(), equipment == choice, { equipment = choice })
                    }
                }
            }
            if (!isAdjusting) {
                Question(stringResource(R.string.plan_setup_start)) {
                    FilterChip(stringResource(R.string.plan_setup_start_today), startDay == today, { startDay = today })
                    FilterChip(stringResource(R.string.plan_setup_start_tomorrow), startDay == today + 1, { startDay = today + 1 })
                }
            }
            Text(
                text = template.safetyNote,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }
        PrimaryButton(
            text = stringResource(if (isAdjusting) R.string.editor_save else R.string.detail_start),
            enabled = !isSaving,
            onClick = {
                onContinue(
                    initialPreferences.copy(
                        availableMinutesPerDay = minutes,
                        availableDaysPerWeek = days,
                        equipment = equipment
                    ),
                    if (isAdjusting) initialStartEpochDay else startDay
                )
            },
            minHeight = 52.dp,
            modifier = Modifier.navigationBarsPadding().padding(16.dp).fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Question(title: String, choices: @Composable () -> Unit) {
    GlassCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = LocalVirtueColors.current.textPrimary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) { choices() }
        }
    }
}

private fun List<Int>.closestTo(value: Int): Int = minBy { abs(it - value) }
