package com.kryphralabs.virtue.habittracker.presentation.programs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramTemplate
import com.kryphralabs.virtue.habittracker.presentation.components.CoverCard
import com.kryphralabs.virtue.habittracker.presentation.components.PrimaryButton
import com.kryphralabs.virtue.habittracker.presentation.theme.GlassCard
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import java.util.Locale

/** Plan preview: cover, description, phases, weekly syllabus and one primary button. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProgramDetailScreen(
    template: ProgramTemplate,
    isEnrolled: Boolean,
    onBack: () -> Unit,
    onPersonalize: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onBack,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        contentColor = LocalVirtueColors.current.textPrimary
    ) {
        ProgramDetailContent(template, isEnrolled, onPersonalize)
    }
}

@Composable
internal fun ProgramDetailContent(
    template: ProgramTemplate,
    isEnrolled: Boolean,
    onPersonalize: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalVirtueColors.current
    val modules = remember(template.id) { ProgramCatalog.findDefinition(template.id)?.dailyModules.orEmpty() }

    Column(modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CoverCard(
                gradient = template.category.cover(colors),
                faintIcon = programIcon(template.id),
                faintIconSize = 170.dp,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 176.dp)
            ) {
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text(
                        text = stringResource(template.category.label).uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.6.sp,
                        color = colors.onCover
                    )
                    Text(
                        text = template.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.onCover,
                        modifier = Modifier.semantics { heading() }
                    )
                }
            }
            Text(
                text = template.description,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textMuted,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            GlassCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp).height(IntrinsicSize.Min)) {
                    Fact(
                        stringResource(R.string.detail_duration),
                        stringResource(R.string.detail_duration_value, template.durationDays),
                        Modifier.weight(1f)
                    )
                    Fact(
                        stringResource(R.string.detail_daily),
                        stringResource(R.string.detail_daily_value, template.defaultMinutesPerDay),
                        Modifier.weight(1f)
                    )
                    Fact(
                        stringResource(R.string.detail_equipment),
                        template.equipment.displayName(),
                        Modifier.weight(1f)
                    )
                }
            }
            if (modules.isNotEmpty()) {
                Section(stringResource(R.string.detail_syllabus)) {
                    modules.forEachIndexed { index, module ->
                        if (index > 0) HorizontalDivider(color = colors.track)
                        Entry(
                            title = stringResource(R.string.detail_session, index + 1, module.titleSuffix),
                            meta = null,
                            body = module.focusNote
                        )
                    }
                }
            }
            Section(stringResource(R.string.detail_phases)) {
                template.phases.forEachIndexed { index, phase ->
                    if (index > 0) HorizontalDivider(color = colors.track)
                    Entry(
                        title = phase.title,
                        meta = stringResource(R.string.detail_phase_days, phase.startDay, phase.endDay),
                        body = phase.instructions
                    )
                }
            }
            Section(stringResource(R.string.detail_safety)) {
                Text(
                    text = template.safetyNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMuted,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        }
        PrimaryButton(
            text = stringResource(if (isEnrolled) R.string.detail_continue else R.string.detail_start),
            onClick = onPersonalize,
            minHeight = 52.dp,
            modifier = Modifier
                .navigationBarsPadding()
                .padding(16.dp)
                .fillMaxWidth()
        )
    }
}

@Composable
private fun Fact(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = LocalVirtueColors.current
    Column(
        modifier = modifier.fillMaxHeight().semantics(mergeDescendants = true) { },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = LocalVirtueColors.current.textPrimary,
            modifier = Modifier.padding(horizontal = 4.dp).semantics { heading() }
        )
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) { content() }
        }
    }
}

@Composable
private fun Entry(title: String, meta: String?, body: String) {
    val colors = LocalVirtueColors.current
    Column(Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
        if (meta != null) Text(meta, style = MaterialTheme.typography.labelMedium, color = colors.accent)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
    }
}
