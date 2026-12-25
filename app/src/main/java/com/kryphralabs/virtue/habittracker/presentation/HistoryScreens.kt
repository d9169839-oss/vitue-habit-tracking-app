package com.kryphralabs.virtue.habittracker.presentation

import java.time.format.TextStyle
import java.time.DayOfWeek
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayStatus
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayEntry
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.draw.alpha
import androidx.compose.material3.Icon
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.automirrored.outlined.TrendingFlat
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.presentation.components.AppBar
import com.kryphralabs.virtue.habittracker.presentation.components.FilterChip
import com.kryphralabs.virtue.habittracker.presentation.components.GlassIconButton
import com.kryphralabs.virtue.habittracker.presentation.components.Overline
import com.kryphralabs.virtue.habittracker.presentation.components.PrimaryButton
import com.kryphralabs.virtue.habittracker.presentation.components.ProgressBarThin
import com.kryphralabs.virtue.habittracker.presentation.components.ProgressRing
import com.kryphralabs.virtue.habittracker.presentation.components.SecondaryGlassButton
import com.kryphralabs.virtue.habittracker.presentation.components.SegmentedControl
import com.kryphralabs.virtue.habittracker.presentation.components.STREAK_BADGE_MIN
import com.kryphralabs.virtue.habittracker.presentation.components.floatingNavBarClearance
import com.kryphralabs.virtue.habittracker.presentation.history.DailyProgressPoint
import com.kryphralabs.virtue.habittracker.presentation.history.HabitPerformanceItem
import com.kryphralabs.virtue.habittracker.presentation.history.HeatmapDayCell
import com.kryphralabs.virtue.habittracker.presentation.history.HistoryRange
import com.kryphralabs.virtue.habittracker.presentation.history.HistoryViewModel
import com.kryphralabs.virtue.habittracker.presentation.history.RangeSummaryData
import com.kryphralabs.virtue.habittracker.presentation.theme.GlassCard
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

private val PresetRanges = listOf(
    HistoryRange.SEVEN_DAYS,
    HistoryRange.THIRTY_DAYS,
    HistoryRange.NINETY_DAYS,
    HistoryRange.ALL_TIME
)

private const val DAYS_PER_WEEK = 7
private const val PERFECT_DAY_LEVEL = 4
private const val MIN_DAYS_FOR_PATTERN = 21
private const val CLEAR_LEAD_PERCENT = 5

private fun LocalDate.text(pattern: String): String =
    format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))

@Composable
fun HistoryTab(
    modifier: Modifier = Modifier,
    vm: HistoryViewModel = hiltViewModel(),
    onNavigateToHome: () -> Unit = {}
) {
    val selectedRange by vm.selectedRange.collectAsStateWithLifecycle()
    val customDate by vm.customDate.collectAsStateWithLifecycle()
    val summary by vm.rangeSummary.collectAsStateWithLifecycle()
    val week by vm.weeklyProgress.collectAsStateWithLifecycle()
    val heatmap by vm.heatmapDays.collectAsStateWithLifecycle()
    val selectedDay by vm.selectedChartDay.collectAsStateWithLifecycle()
    val dayEntries by vm.entries.collectAsStateWithLifecycle()
    val isLoading by vm.isLoading.collectAsStateWithLifecycle()

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showDatePicker by remember { mutableStateOf(false) }
    val restored = stringResource(R.string.history_restored)
    val restarted = stringResource(R.string.history_restarted)

    Box(modifier.fillMaxSize()) {
        HistoryContent(
            selectedRange = selectedRange,
            customDate = customDate,
            summary = summary,
            week = week,
            heatmap = heatmap,
            selectedDay = selectedDay,
            dayEntries = dayEntries,
            isLoading = isLoading,
            onSelectRange = vm::selectRange,
            onPickDate = { showDatePicker = true },
            onSelectDay = vm::selectChartDay,
            onRestore = {
                vm.reactivateHabitResume(it)
                scope.launch { snackbar.showSnackbar(restored) }
            },
            onRestart = {
                vm.reactivateHabitFreshStart(it)
                scope.launch { snackbar.showSnackbar(restarted) }
            },
            onNavigateToHome = onNavigateToHome
        )
        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = floatingNavBarClearance() + 12.dp)
        )
    }

    if (showDatePicker) {
        HistoryDatePicker(
            initial = customDate ?: LocalDate.now(),
            onDismiss = { showDatePicker = false },
            onSelect = {
                vm.selectCustomDate(it)
                showDatePicker = false
            }
        )
    }
}

@Composable
internal fun HistoryContent(
    selectedRange: HistoryRange,
    customDate: LocalDate?,
    summary: RangeSummaryData,
    week: List<DailyProgressPoint>,
    heatmap: List<HeatmapDayCell>,
    selectedDay: LocalDate,
    dayEntries: List<HabitDayEntry>,
    isLoading: Boolean,
    onSelectRange: (HistoryRange) -> Unit,
    onPickDate: () -> Unit,
    onSelectDay: (LocalDate) -> Unit,
    onRestore: (habitId: String) -> Unit,
    onRestart: (habitId: String) -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    // A short, fixed screen: building it once keeps scrolling smooth.
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, bottom = floatingNavBarClearance() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AppBar(
            overline = stringResource(R.string.history_overline),
            title = stringResource(R.string.history_title),
            trailingAction = {
                GlassIconButton(
                    icon = Icons.Outlined.CalendarMonth,
                    contentDescription = stringResource(R.string.history_pick_date),
                    onClick = onPickDate
                )
            }
        )
        SegmentedControl(
            items = PresetRanges,
            selectedItem = selectedRange,
            onItemSelected = onSelectRange,
            labelProvider = { range ->
                stringResource(
                    when (range) {
                        HistoryRange.SEVEN_DAYS -> R.string.history_range_7
                        HistoryRange.THIRTY_DAYS -> R.string.history_range_30
                        HistoryRange.NINETY_DAYS -> R.string.history_range_90
                        else -> R.string.history_range_all
                    }
                )
            }
        )
        SummaryCard(rangeLabel(selectedRange, customDate), summary)
        // Before the habits, so it is not lost below a long list.
        RhythmCard(week, heatmap, selectedDay, dayEntries, onSelectDay)
        if (isLoading && summary.habitPerformanceList.isEmpty()) {
            SectionLoading(message = stringResource(R.string.history_loading))
        } else {
            HabitProgress(summary.habitPerformanceList, onRestore, onRestart, onNavigateToHome)
        }
    }
}

@Composable
private fun rangeLabel(range: HistoryRange, customDate: LocalDate?): String = when (range) {
    HistoryRange.SEVEN_DAYS -> stringResource(R.string.history_label_7)
    HistoryRange.THIRTY_DAYS -> stringResource(R.string.history_label_30)
    HistoryRange.NINETY_DAYS -> stringResource(R.string.history_label_90)
    HistoryRange.ALL_TIME -> stringResource(R.string.history_label_all)
    HistoryRange.SPECIFIC_DATE ->
        (customDate ?: LocalDate.now()).text("EEE, MMM d, yyyy").uppercase(Locale.getDefault())
}

@Composable
private fun SummaryCard(label: String, summary: RangeSummaryData) {
    val colors = LocalVirtueColors.current
    val percent = summary.overallPercentage
    val insight = when {
        summary.totalRecordedDays == 0 -> R.string.history_insight_empty
        percent >= 80 -> R.string.history_insight_high
        percent >= 50 -> R.string.history_insight_mid
        else -> R.string.history_insight_low
    }
    GlassCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.semantics(mergeDescendants = true) { },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ProgressRing(
                    progress = percent / 100f,
                    size = 92.dp,
                    strokeWidth = 9.dp,
                    progressColor = colors.success
                ) {
                    Text(
                        text = stringResource(R.string.percent, percent),
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 20.sp,
                        color = colors.textPrimary
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Overline(label)
                    Text(
                        text = stringResource(insight),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    summary.previousPercentage?.let { Trend(percent - it) }
                }
            }
            HorizontalDivider(color = colors.track)
            Row(Modifier.fillMaxWidth()) {
                Stat(summary.completedCount, R.string.history_done, colors.success, Modifier.weight(1f))
                Stat(summary.missedCount, R.string.history_rested, colors.textMuted, Modifier.weight(1f))
                Stat(summary.unrecordedCount, R.string.history_open, colors.accent, Modifier.weight(1f))
            }
        }
    }
}

/** How this period compares with the one before it, in words and not only a color. */
@Composable
private fun Trend(change: Int) {
    val colors = LocalVirtueColors.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
            imageVector = when {
                change > 0 -> Icons.AutoMirrored.Outlined.TrendingUp
                change < 0 -> Icons.AutoMirrored.Outlined.TrendingDown
                else -> Icons.AutoMirrored.Outlined.TrendingFlat
            },
            contentDescription = null,
            tint = if (change > 0) colors.success else colors.textMuted,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = when {
                change > 0 -> stringResource(R.string.history_trend_up, change)
                change < 0 -> stringResource(R.string.history_trend_down, -change)
                else -> stringResource(R.string.history_trend_same)
            },
            style = MaterialTheme.typography.labelMedium,
            color = if (change > 0) colors.success else colors.textMuted
        )
    }
}

@Composable
private fun Stat(value: Int, label: Int, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.semantics(mergeDescendants = true) { },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontSize = 20.sp,
            color = LocalVirtueColors.current.textPrimary
        )
        Text(text = stringResource(label), style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@Composable
private fun HabitProgress(
    items: List<HabitPerformanceItem>,
    onRestore: (String) -> Unit,
    onRestart: (String) -> Unit,
    onNavigateToHome: () -> Unit
) {
    val colors = LocalVirtueColors.current
    val (archived, active) = remember(items) { items.partition { it.entry.habit.inactiveFromEpochDay != null } }
    var wantsArchived by rememberSaveable { mutableStateOf(false) }
    val showArchived = wantsArchived && archived.isNotEmpty()
    val shown = if (showArchived) archived else active

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.history_habit_progress),
            style = MaterialTheme.typography.headlineSmall,
            color = colors.textPrimary,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp).semantics { heading() }
        )
        if (archived.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    text = stringResource(R.string.history_active, active.size),
                    selected = !showArchived,
                    onClick = { wantsArchived = false }
                )
                FilterChip(
                    text = stringResource(R.string.history_archived, archived.size),
                    selected = showArchived,
                    onClick = { wantsArchived = true }
                )
            }
        }
        GlassCard(Modifier.fillMaxWidth()) {
            if (shown.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.history_empty_active),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted,
                        textAlign = TextAlign.Center
                    )
                    PrimaryButton(text = stringResource(R.string.history_go_home), onClick = onNavigateToHome)
                }
            } else {
                Column(Modifier.padding(vertical = 4.dp)) {
                    shown.forEachIndexed { index, item ->
                        if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = colors.track)
                        HabitBlock(item, showArchived, onRestore, onRestart)
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitBlock(
    item: HabitPerformanceItem,
    isArchived: Boolean,
    onRestore: (String) -> Unit,
    onRestart: (String) -> Unit
) {
    val colors = LocalVirtueColors.current
    val habit = item.entry.habit
    var expanded by rememberSaveable(habit.id) { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isArchived) Modifier.clickable(role = Role.Button) { expanded = !expanded } else Modifier)
            .semantics(mergeDescendants = true) { }
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = habit.title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.percent, item.completionPercentage),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                textAlign = TextAlign.End,
                modifier = Modifier.defaultMinSize(minWidth = 40.dp)
            )
        }
        ProgressBarThin(
            progress = item.completionPercentage / 100f,
            height = 6.dp,
            fillColor = colors.success,
            modifier = Modifier.padding(top = 6.dp)
        )
        val streak = item.entry.currentStreak
        val details = listOfNotNull(
            stringResource(R.string.history_days_done, item.completedDays, item.totalDays),
            item.restDays.takeIf { it > 0 }?.let { pluralStringResource(R.plurals.history_rest_days, it, it) },
            streak.takeIf { !isArchived && it >= STREAK_BADGE_MIN }?.let { stringResource(R.string.streak_days, it) }
        )
        Text(
            text = details.joinToString(" · "),
            style = MaterialTheme.typography.labelMedium,
            color = colors.textMuted,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
    AnimatedVisibility(visible = isArchived && expanded) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.history_restore_prompt),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryButton(
                    text = stringResource(R.string.history_keep_history),
                    onClick = { onRestore(habit.id) },
                    modifier = Modifier.weight(1f)
                )
                SecondaryGlassButton(
                    text = stringResource(R.string.history_fresh_start),
                    onClick = { onRestart(habit.id) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RhythmCard(
    week: List<DailyProgressPoint>,
    heatmap: List<HeatmapDayCell>,
    selectedDay: LocalDate,
    dayEntries: List<HabitDayEntry>,
    onSelectDay: (LocalDate) -> Unit
) {
    var showHeatmap by rememberSaveable { mutableStateOf(false) }
    val isThisWeek = week.isEmpty() || week.any { it.date == LocalDate.now() }
    GlassCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SegmentedControl(
                items = listOf(false, true),
                selectedItem = showHeatmap,
                onItemSelected = { showHeatmap = it },
                labelProvider = { isHeatmap ->
                    stringResource(
                        when {
                            isHeatmap -> R.string.history_12_weeks
                            isThisWeek -> R.string.history_this_week
                            else -> R.string.history_week_view
                        }
                    )
                },
                nested = true
            )
            if (showHeatmap) Heatmap(heatmap, selectedDay, onSelectDay) else WeekBars(week, selectedDay, onSelectDay)
            DayHabits(selectedDay, dayEntries)
        }
    }
}

/** What happened on the chosen day, habit by habit. */
@Composable
private fun DayHabits(day: LocalDate, entries: List<HabitDayEntry>) {
    val shown = entries.filter { it.isActiveOnDate || it.status != HabitDayStatus.UNRECORDED }
    if (shown.isEmpty()) return
    val colors = LocalVirtueColors.current
    HorizontalDivider(color = colors.track)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(
                R.string.history_day_summary,
                day.text("EEE, MMM d"),
                shown.count { it.status == HabitDayStatus.COMPLETED },
                shown.size
            ),
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary
        )
        shown.forEach { entry ->
            val (icon, tint, state) = when (entry.status) {
                HabitDayStatus.COMPLETED -> Triple(Icons.Outlined.CheckCircle, colors.success, R.string.home_state_done)
                HabitDayStatus.NOT_COMPLETED -> Triple(Icons.Outlined.Bedtime, colors.textMuted, R.string.home_state_rest)
                HabitDayStatus.UNRECORDED -> Triple(Icons.Outlined.RadioButtonUnchecked, colors.textMuted, R.string.history_open)
            }
            Row(
                modifier = Modifier.semantics(mergeDescendants = true) { },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                Text(
                    text = entry.habit.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(stringResource(state), style = MaterialTheme.typography.labelMedium, color = tint)
            }
        }
    }
}

@Composable
private fun Caption(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium, color = LocalVirtueColors.current.textMuted)
}

@Composable
private fun WeekBars(week: List<DailyProgressPoint>, selectedDay: LocalDate, onSelectDay: (LocalDate) -> Unit) {
    if (week.isEmpty()) return
    val colors = LocalVirtueColors.current
    val selected = week.firstOrNull { it.date == selectedDay } ?: week.first()
    val today = LocalDate.now()
    Caption(stringResource(R.string.history_week_caption, week.first().date.text("MMM d"), week.last().date.text("MMM d")))
    Row(Modifier.fillMaxWidth()) {
        week.forEach { day ->
            val isSelected = day.date == selected.date
            val summary = stringResource(
                R.string.history_day_summary,
                day.date.text("EEEE, MMMM d"),
                day.completedCount,
                day.totalActiveHabits
            )
            val barHeight = if (day.completedCount == 0) 8.dp else (64 * day.completionRatePercent / 100).coerceAtLeast(14).dp
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .selectable(selected = isSelected, enabled = !day.date.isAfter(today), role = Role.Button) { onSelectDay(day.date) }
                    .alpha(if (day.date.isAfter(today)) 0.5f else 1f)
                    .semantics { contentDescription = summary }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(Modifier.height(64.dp), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier
                            .width(24.dp)
                            .height(barHeight)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (day.completedCount == 0) colors.track else colors.success)
                    )
                }
                Text(
                    text = day.date.text("EEE"),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    color = if (isSelected) colors.accent else colors.textMuted,
                    modifier = Modifier.clearAndSetSemantics { }
                )
            }
        }
    }
}

/** One column per week, Monday at the top. */
@Composable
private fun Heatmap(days: List<HeatmapDayCell>, selectedDay: LocalDate, onSelectDay: (LocalDate) -> Unit) {
    if (days.isEmpty()) return
    val colors = LocalVirtueColors.current
    val today = LocalDate.now()
    val strongest = remember(days) { strongestWeekday(days) }
    Column {
        Caption(
            stringResource(
                R.string.history_heat_caption,
                days.count { it.intensityLevel == PERFECT_DAY_LEVEL },
                days.count { it.completedCount > 0 }
            )
        )
        if (strongest != null) {
            Caption(stringResource(R.string.history_strongest, strongest.getDisplayName(TextStyle.FULL, Locale.getDefault())))
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        days.chunked(DAYS_PER_WEEK).forEach { column ->
            Column {
                column.forEach { day ->
                    val summary = stringResource(
                        R.string.history_day_summary,
                        day.date.text("EEEE, MMMM d"),
                        day.completedCount,
                        day.totalActiveCount
                    )
                    val outline = when (day.date) {
                        today -> colors.accent
                        selectedDay -> colors.textPrimary
                        else -> Color.Transparent
                    }
                    // Spacing is part of each cell, so the touch areas have no gaps between them.
                    Box(
                        modifier = Modifier
                            .clickable(enabled = !day.isFuture, role = Role.Button) { onSelectDay(day.date) }
                            .semantics { contentDescription = summary }
                            .padding(2.dp)
                            .size(22.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(heatColor(day, colors.success, colors.track))
                            .border(2.dp, outline, RoundedCornerShape(6.dp))
                    )
                }
            }
        }
    }
}

/** The weekday with the best average, once there are enough weeks for that to mean something. */
internal fun strongestWeekday(days: List<HeatmapDayCell>): DayOfWeek? {
    val counted = days.filter { !it.isFuture && it.totalActiveCount > 0 }
    if (counted.size < MIN_DAYS_FOR_PATTERN) return null
    val averages = counted.groupBy { it.date.dayOfWeek }.mapValues { (_, cells) -> cells.map { it.completionRatePercent }.average() }
    val best = averages.maxBy { it.value }
    return best.key.takeIf { best.value > averages.values.average() + CLEAR_LEAD_PERCENT }
}

/** Partial days get a lighter green; days that have not come yet stay faint. */
private fun heatColor(day: HeatmapDayCell, done: Color, empty: Color): Color = when {
    day.isFuture -> empty.copy(alpha = empty.alpha * 0.4f)
    day.intensityLevel == 0 -> empty
    else -> done.copy(alpha = 0.4f + 0.15f * day.intensityLevel)
}

@Composable
private fun HistoryDatePicker(initial: LocalDate, onDismiss: () -> Unit, onSelect: (LocalDate) -> Unit) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                !Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate().isAfter(LocalDate.now())
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = pickerState.selectedDateMillis != null,
                onClick = {
                    pickerState.selectedDateMillis?.let {
                        onSelect(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                }
            ) { Text(stringResource(R.string.history_select_date)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    ) {
        DatePicker(state = pickerState)
    }
}
