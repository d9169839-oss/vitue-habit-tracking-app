package com.virtue.habittracker.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.virtue.habittracker.presentation.history.HistoryRange
import com.virtue.habittracker.presentation.history.HistoryViewModel
import com.virtue.habittracker.presentation.theme.VirtueLuxury
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

private enum class HabitFilter { ACTIVE, ARCHIVED }

private data class AggregateInsightStyle(
    val badgeText: String,
    val badgeColor: Color,
    val headlineText: String
)

@Composable
fun HistoryTab(
    modifier: Modifier,
    visible: Boolean,
    vm: HistoryViewModel,
    onNavigateToHome: () -> Unit = {}
) {
    val selectedRange by vm.selectedRange.collectAsStateWithLifecycle()
    val customDate by vm.customDate.collectAsStateWithLifecycle()
    val rangeSummary by vm.rangeSummary.collectAsStateWithLifecycle()
    val weeklyProgress by vm.weeklyProgress.collectAsStateWithLifecycle()
    val selectedChartDay by vm.selectedChartDay.collectAsStateWithLifecycle()
    val isLoading by vm.isLoading.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDatePicker by remember { mutableStateOf(false) }
    var habitFilter by remember { mutableStateOf(HabitFilter.ACTIVE) }

    val allItems = rangeSummary.habitPerformanceList
    val activeCount = allItems.count { it.entry.habit.inactiveFromEpochDay == null }
    val archivedCount = allItems.count { it.entry.habit.inactiveFromEpochDay != null }

    val activePerformance = allItems.filter {
        val isArchived = it.entry.habit.inactiveFromEpochDay != null
        if (habitFilter == HabitFilter.ACTIVE) !isArchived else isArchived
    }

    val animatedOverallProgress by animateFloatAsState(
        targetValue = rangeSummary.overallPercentage / 100f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "historyOverallProgress"
    )

    val insightStyle = remember(rangeSummary.totalRecordedDays, rangeSummary.overallPercentage) {
        when {
            rangeSummary.totalRecordedDays == 0 -> AggregateInsightStyle(
                badgeText = "Awaiting",
                badgeColor = VirtueLuxury.StoneMuted,
                headlineText = "Complete your first check-in to unlock telemetry"
            )
            rangeSummary.overallPercentage >= 80 -> AggregateInsightStyle(
                badgeText = "Optimal",
                badgeColor = VirtueLuxury.BotanicalSage,
                headlineText = "Exemplary consistency across focal rituals"
            )
            rangeSummary.overallPercentage >= 50 -> AggregateInsightStyle(
                badgeText = "Steady",
                badgeColor = VirtueLuxury.Hearth,
                headlineText = "Disciplined momentum across your routines"
            )
            else -> AggregateInsightStyle(
                badgeText = "Rebuilding",
                badgeColor = Color(0xFFD19A52),
                headlineText = "Opportunity to refine your daily cadence"
            )
        }
    }

    val rangeDescription = when (selectedRange) {
        HistoryRange.SEVEN_DAYS -> "Last 7 days"
        HistoryRange.THIRTY_DAYS -> "Last 30 days"
        HistoryRange.NINETY_DAYS -> "Last 90 days"
        HistoryRange.ALL_TIME -> "All recorded history"
        HistoryRange.SPECIFIC_DATE -> customDate?.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")) ?: "Selected date"
    }

    Box(
        modifier = modifier
            .offset(x = if (visible) 0.dp else 10_000.dp)
            .background(VirtueLuxury.ForestNight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Editorial Screen Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "PERFORMANCE & TELEMETRY",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = VirtueLuxury.Hearth,
                        letterSpacing = 1.8.sp
                    )
                    Text(
                        text = "Your History",
                        style = MaterialTheme.typography.headlineMedium,
                        color = VirtueLuxury.AlabasterText
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = VirtueLuxury.SmokedCard,
                    border = BorderStroke(1.dp, VirtueLuxury.GlassBorderStrong)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(insightStyle.badgeColor, CircleShape)
                        )
                        Text(
                            text = rangeDescription,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = VirtueLuxury.HearthGlow,
                            fontSize = 10.5.sp,
                            letterSpacing = 0.4.sp
                        )
                    }
                }
            }

            // Top Filter Tabs (7D, 30D, 90D, All, Custom Date)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HistoryTabChip(
                    label = "7D",
                    selected = selectedRange == HistoryRange.SEVEN_DAYS,
                    onClick = { vm.selectRange(HistoryRange.SEVEN_DAYS) },
                    modifier = Modifier.weight(1f)
                )
                HistoryTabChip(
                    label = "30D",
                    selected = selectedRange == HistoryRange.THIRTY_DAYS,
                    onClick = { vm.selectRange(HistoryRange.THIRTY_DAYS) },
                    modifier = Modifier.weight(1f)
                )
                HistoryTabChip(
                    label = "90D",
                    selected = selectedRange == HistoryRange.NINETY_DAYS,
                    onClick = { vm.selectRange(HistoryRange.NINETY_DAYS) },
                    modifier = Modifier.weight(1f)
                )
                HistoryTabChip(
                    label = "All",
                    selected = selectedRange == HistoryRange.ALL_TIME,
                    onClick = { vm.selectRange(HistoryRange.ALL_TIME) },
                    modifier = Modifier.weight(1f)
                )
                HistoryTabChip(
                    label = if (selectedRange == HistoryRange.SPECIFIC_DATE && customDate != null) {
                        customDate!!.format(DateTimeFormatter.ofPattern("MMM d"))
                    } else {
                        "Date"
                    },
                    showCalendarIcon = true,
                    selected = selectedRange == HistoryRange.SPECIFIC_DATE,
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1.35f)
                )
            }

            // AGGREGATE METRIC: Overall completion Hero Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    1.dp,
                    Brush.verticalGradient(
                        colors = listOf(
                            VirtueLuxury.HearthGlow.copy(alpha = 0.36f),
                            VirtueLuxury.GlassBorder
                        )
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = VirtueLuxury.HeroCardGradient,
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "AGGREGATE DISCIPLINE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = VirtueLuxury.Hearth,
                                letterSpacing = 1.5.sp
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Overall completion",
                                style = MaterialTheme.typography.headlineSmall,
                                color = VirtueLuxury.AlabasterText
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            insightStyle.badgeColor.copy(alpha = 0.25f),
                                            VirtueLuxury.ElevatedSurface
                                        )
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(1.dp, VirtueLuxury.GlassBorderSubtle, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Insights,
                                contentDescription = null,
                                tint = insightStyle.badgeColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Gauge + Dynamic Text insight
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(86.dp)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            insightStyle.badgeColor.copy(alpha = 0.16f),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { animatedOverallProgress },
                                modifier = Modifier.fillMaxSize(),
                                color = insightStyle.badgeColor,
                                trackColor = VirtueLuxury.InputSurface,
                                strokeWidth = 7.5.dp
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${rangeSummary.overallPercentage}%",
                                    fontFamily = VirtueLuxury.EditorialSerif,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VirtueLuxury.AlabasterText
                                )
                                Text(
                                    text = insightStyle.badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 9.5.sp,
                                    color = insightStyle.badgeColor
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = insightStyle.headlineText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = VirtueLuxury.AlabasterText
                            )
                            Text(
                                text = "Computed across ${rangeSummary.totalRecordedDays} recorded ritual-days",
                                style = MaterialTheme.typography.bodySmall,
                                color = VirtueLuxury.StoneMuted
                            )
                        }
                    }

                    // 3 Inline Metric Stats: Done, Missed, Idle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricStatItem(
                            icon = "✓",
                            label = "Done",
                            count = rangeSummary.completedCount,
                            sublabel = "Completed",
                            accent = VirtueLuxury.BotanicalSage
                        )
                        MetricStatItem(
                            icon = "–",
                            label = "Skipped",
                            count = rangeSummary.missedCount,
                            sublabel = "Rested",
                            accent = VirtueLuxury.RestNeutral
                        )
                        MetricStatItem(
                            icon = "○",
                            label = "Idle",
                            count = rangeSummary.unrecordedCount,
                            sublabel = "Unrecorded",
                            accent = VirtueLuxury.Hearth
                        )
                    }
                }
            }

            // Your consistency Bar Chart Card
            val selectedPoint = weeklyProgress.find { it.date == selectedChartDay } ?: weeklyProgress.lastOrNull()
            val weekRangeLabel = if (weeklyProgress.isNotEmpty()) {
                val firstDay = weeklyProgress.first().date.format(DateTimeFormatter.ofPattern("MMM d"))
                val lastDay = weeklyProgress.last().date.format(DateTimeFormatter.ofPattern("MMM d"))
                "$firstDay – $lastDay • Tap any bar to inspect"
            } else {
                "Tap a bar to inspect that day's history"
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Weekly Cadence",
                                style = MaterialTheme.typography.headlineSmall,
                                color = VirtueLuxury.AlabasterText
                            )
                            Text(
                                text = weekRangeLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = VirtueLuxury.StoneMuted
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (vm.canMoveToNextWeek()) {
                                Surface(
                                    onClick = { vm.goToCurrentWeek() },
                                    shape = RoundedCornerShape(50),
                                    color = VirtueLuxury.HearthContainer,
                                    border = BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.40f))
                                ) {
                                    Text(
                                        text = "Today",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = VirtueLuxury.HearthGlow,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = { vm.previousWeek() },
                                shape = CircleShape,
                                color = VirtueLuxury.ElevatedSurface,
                                border = BorderStroke(1.dp, VirtueLuxury.GlassBorder),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.ChevronLeft,
                                        contentDescription = "Previous week",
                                        tint = VirtueLuxury.HearthGlow,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = { vm.nextWeek() },
                                enabled = vm.canMoveToNextWeek(),
                                shape = CircleShape,
                                color = if (vm.canMoveToNextWeek()) VirtueLuxury.ElevatedSurface else VirtueLuxury.InputSurface,
                                border = BorderStroke(1.dp, VirtueLuxury.GlassBorder),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = "Next week",
                                        tint = if (vm.canMoveToNextWeek()) VirtueLuxury.HearthGlow else VirtueLuxury.PewterSubtle,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Selected Bar Information Banner
                    selectedPoint?.let { point ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VirtueLuxury.InputSurface,
                            border = BorderStroke(1.dp, VirtueLuxury.GlassBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("•", color = VirtueLuxury.Hearth, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (point.totalActiveHabits == 0) {
                                        "${point.date.format(DateTimeFormatter.ofPattern("EEE, MMM d"))} • No active rituals scheduled"
                                    } else {
                                        "${point.date.format(DateTimeFormatter.ofPattern("EEE, MMM d"))} • ${point.completionRatePercent}% (${point.completedCount} of ${point.completedCount + point.notCompletedCount + point.unrecordedCount} done, ${point.notCompletedCount} missed)"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = VirtueLuxury.AlabasterText,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 0.2.sp
                                )
                            }
                        }
                    }

                    // Bar Chart Rendering
                    if (weeklyProgress.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            weeklyProgress.forEach { point ->
                                val isSelected = point.date == selectedChartDay
                                val isToday = point.date == LocalDate.now()
                                val hasCompletions = point.completedCount > 0
                                val targetRatio = if (!hasCompletions) {
                                    0.12f
                                } else {
                                    (point.completionRatePercent / 100f).coerceIn(0.22f, 1f)
                                }
                                val barHeightRatio by animateFloatAsState(
                                    targetValue = targetRatio,
                                    animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
                                    label = "barHeight"
                                )
                                val barColor = when {
                                    !hasCompletions && isSelected -> Color(0xFF332D24)
                                    !hasCompletions -> VirtueLuxury.ElevatedSurface
                                    isSelected -> VirtueLuxury.Hearth
                                    else -> VirtueLuxury.BotanicalSage.copy(alpha = 0.62f)
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { vm.selectChartDay(point.date) }
                                        .padding(vertical = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.74f)
                                            .height((96 * barHeightRatio).dp)
                                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                            .background(barColor),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        if (hasCompletions) {
                                            Text(
                                                text = point.completedCount.toString(),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) VirtueLuxury.OnHearth else VirtueLuxury.AlabasterText,
                                                modifier = Modifier.padding(bottom = 3.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = point.date.format(DateTimeFormatter.ofPattern("EEE")),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.5.sp,
                                        letterSpacing = 0.3.sp,
                                        color = when {
                                            isSelected -> VirtueLuxury.HearthGlow
                                            isToday -> VirtueLuxury.BotanicalSage
                                            else -> VirtueLuxury.StoneMuted
                                        }
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = when {
                                            isSelected -> VirtueLuxury.Hearth.copy(alpha = 0.18f)
                                            isToday -> VirtueLuxury.BotanicalSage.copy(alpha = 0.18f)
                                            else -> Color.Transparent
                                        }
                                    ) {
                                        Text(
                                            text = point.date.dayOfMonth.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 10.sp,
                                            color = when {
                                                isSelected -> VirtueLuxury.HearthGlow
                                                isToday -> VirtueLuxury.BotanicalSage
                                                else -> VirtueLuxury.PewterSubtle
                                            },
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Habit Performance Section Header + Active / Archived Filter Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ritual Ledger",
                    style = MaterialTheme.typography.headlineSmall,
                    color = VirtueLuxury.AlabasterText
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (habitFilter == HabitFilter.ACTIVE) VirtueLuxury.HearthContainer else VirtueLuxury.SmokedCard,
                        border = BorderStroke(
                            1.dp,
                            if (habitFilter == HabitFilter.ACTIVE) VirtueLuxury.Hearth.copy(alpha = 0.55f) else VirtueLuxury.GlassBorder
                        ),
                        modifier = Modifier.clickable { habitFilter = HabitFilter.ACTIVE }
                    ) {
                        Text(
                            text = "Active ($activeCount)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (habitFilter == HabitFilter.ACTIVE) VirtueLuxury.HearthGlow else VirtueLuxury.StoneMuted,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (habitFilter == HabitFilter.ARCHIVED) VirtueLuxury.HearthContainer else VirtueLuxury.SmokedCard,
                        border = BorderStroke(
                            1.dp,
                            if (habitFilter == HabitFilter.ARCHIVED) VirtueLuxury.Hearth.copy(alpha = 0.55f) else VirtueLuxury.GlassBorder
                        ),
                        modifier = Modifier.clickable { habitFilter = HabitFilter.ARCHIVED }
                    ) {
                        Text(
                            text = "Archived ($archivedCount)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (habitFilter == HabitFilter.ARCHIVED) VirtueLuxury.HearthGlow else VirtueLuxury.StoneMuted,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Habit Performance List or Filter-Aware Empty State
            if (isLoading && allItems.isEmpty()) {
                SectionLoading(message = "Loading ritual ledger…")
            } else if (activePerformance.isEmpty()) {
                HabitLedgerEmptyCard(
                    habitFilter = habitFilter,
                    activeCount = activeCount,
                    archivedCount = archivedCount,
                    rangeDescription = rangeDescription,
                    onNavigateToHome = onNavigateToHome,
                    onSwitchFilter = { habitFilter = it },
                    onResetRange = { vm.selectRange(HistoryRange.SEVEN_DAYS) }
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    activePerformance.forEach { item ->
                        key(item.entry.habit.id) {
                            HabitPerformanceCard(
                                item = item,
                                onReactivateResume = {
                                    vm.reactivateHabitResume(item.entry.habit.id)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("\"${item.entry.habit.title}\" restored with previous history")
                                    }
                                },
                                onReactivateFreshStart = {
                                    vm.reactivateHabitFreshStart(item.entry.habit.id)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("\"${item.entry.habit.title}\" restarted from zero")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = 96.dp)
        )
    }

    // Date Picker Dialog when tapping "Date"
    if (showDatePicker) {
        val initialMillis = (customDate ?: LocalDate.now()).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            colors = DatePickerDefaults.colors(containerColor = VirtueLuxury.SmokedCard),
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val selected = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        vm.selectCustomDate(selected)
                    }
                    showDatePicker = false
                }) {
                    Text("Select Date", fontWeight = FontWeight.Bold, color = VirtueLuxury.HearthGlow)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = VirtueLuxury.StoneMuted)
                }
            }
        ) {
            DatePicker(
                state = pickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = VirtueLuxury.SmokedCard,
                    titleContentColor = VirtueLuxury.Hearth,
                    headlineContentColor = VirtueLuxury.AlabasterText,
                    weekdayContentColor = VirtueLuxury.StoneMuted,
                    subheadContentColor = VirtueLuxury.HearthGlow,
                    dayContentColor = VirtueLuxury.AlabasterText,
                    selectedDayContainerColor = VirtueLuxury.Hearth,
                    selectedDayContentColor = VirtueLuxury.OnHearth,
                    todayContentColor = VirtueLuxury.BotanicalSage,
                    todayDateBorderColor = VirtueLuxury.BotanicalSage
                )
            )
        }
    }
}

@Composable
private fun HistoryTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showCalendarIcon: Boolean = false
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (selected) VirtueLuxury.Hearth else VirtueLuxury.SmokedCard,
        border = if (selected) null else BorderStroke(1.dp, VirtueLuxury.GlassBorder)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (showCalendarIcon) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = if (selected) VirtueLuxury.OnHearth else VirtueLuxury.StoneMuted,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp,
                color = if (selected) VirtueLuxury.OnHearth else VirtueLuxury.StoneMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MetricStatItem(
    icon: String,
    label: String,
    count: Int,
    sublabel: String,
    accent: Color
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(icon, color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.9.sp,
                color = accent
            )
        }
        Text(
            text = count.toString(),
            fontFamily = VirtueLuxury.EditorialSerif,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = VirtueLuxury.AlabasterText
        )
        Text(
            text = sublabel,
            style = MaterialTheme.typography.labelSmall,
            color = VirtueLuxury.StoneMuted,
            letterSpacing = 0.2.sp
        )
    }
}

@Composable
private fun HabitPerformanceCard(
    item: com.virtue.habittracker.presentation.history.HabitPerformanceItem,
    onReactivateResume: () -> Unit = {},
    onReactivateFreshStart: () -> Unit = {}
) {
    val targetProgress = if (item.totalDays == 0) 0f else item.completedDays.toFloat() / item.totalDays.toFloat()
    val progressFloat by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "habitPerformanceBar"
    )
    val isArchived = item.entry.habit.inactiveFromEpochDay != null
    var expanded by remember { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "chevronRotation"
    )
    val (icon, iconColor) = habitVisualForTitle(item.entry.habit.title)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            1.dp,
            if (isArchived) VirtueLuxury.Hearth.copy(alpha = 0.36f) else VirtueLuxury.GlassBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    iconColor.copy(alpha = 0.22f),
                                    VirtueLuxury.ElevatedSurface
                                )
                            ),
                            shape = CircleShape
                        )
                        .border(1.dp, VirtueLuxury.GlassBorderSubtle, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.entry.habit.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = VirtueLuxury.AlabasterText
                        )
                        if (item.entry.currentStreak > 0 && !isArchived) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = VirtueLuxury.RewardContainer,
                                border = BorderStroke(1.dp, VirtueLuxury.RewardGold.copy(alpha = 0.42f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = VirtueLuxury.RewardGold,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "${item.entry.currentStreak}",
                                        color = VirtueLuxury.RewardGoldBright,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = "${item.completedDays}/${item.totalDays} recorded days • " +
                            if (isArchived) "Archived (tap to restore)"
                            else if (item.entry.currentStreak > 0) "${item.entry.currentStreak}-day streak"
                            else "Tap for breakdown",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isArchived) VirtueLuxury.HearthGlow else VirtueLuxury.StoneMuted
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${item.completionPercentage}%",
                        fontFamily = VirtueLuxury.EditorialSerif,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isArchived) VirtueLuxury.HearthGlow else VirtueLuxury.BotanicalSage
                    )
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (expanded) "Collapse" else "Expand",
                        tint = if (isArchived) VirtueLuxury.HearthGlow else VirtueLuxury.PewterSubtle,
                        modifier = Modifier
                            .size(19.dp)
                            .rotate(chevronRotation)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progressFloat },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (isArchived) VirtueLuxury.Hearth else VirtueLuxury.BotanicalSage,
                trackColor = VirtueLuxury.InputSurface
            )

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = VirtueLuxury.GlassBorderSubtle, thickness = 1.dp)

                    if (isArchived) {
                        Text(
                            text = "Restore Ritual — Preserve history or restart fresh?",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = VirtueLuxury.HearthGlow,
                            letterSpacing = 0.2.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onReactivateResume()
                                    expanded = false
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VirtueLuxury.SageContainer,
                                    contentColor = VirtueLuxury.BotanicalSage
                                ),
                                border = BorderStroke(1.dp, VirtueLuxury.BotanicalSage.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Restore,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Keep history",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = {
                                    onReactivateFreshStart()
                                    expanded = false
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VirtueLuxury.HearthContainer,
                                    contentColor = VirtueLuxury.HearthGlow
                                ),
                                border = BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Fresh start",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        val missedDays = (item.totalDays - item.completedDays).coerceAtLeast(0)
                        val createdDate = LocalDate.ofEpochDay(item.entry.habit.createdEpochDay)
                            .format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "✓ ${item.completedDays} completed • – $missedDays skipped",
                                style = MaterialTheme.typography.labelMedium,
                                color = VirtueLuxury.AlabasterText,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.2.sp
                            )
                            Text(
                                text = "Est. $createdDate",
                                style = MaterialTheme.typography.labelSmall,
                                color = VirtueLuxury.StoneMuted
                            )
                        }
                        if (item.entry.habit.description.isNotBlank()) {
                            Text(
                                text = item.entry.habit.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = VirtueLuxury.StoneMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitLedgerEmptyCard(
    habitFilter: HabitFilter,
    activeCount: Int,
    archivedCount: Int,
    rangeDescription: String,
    onNavigateToHome: () -> Unit,
    onSwitchFilter: (HabitFilter) -> Unit,
    onResetRange: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(
                colors = listOf(
                    VirtueLuxury.HearthGlow.copy(alpha = 0.32f),
                    VirtueLuxury.GlassBorder
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when {
                // 1. ACTIVE filter & 0 habits exist in the entire app
                habitFilter == HabitFilter.ACTIVE && activeCount == 0 && archivedCount == 0 -> {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        VirtueLuxury.HearthContainer,
                                        VirtueLuxury.ElevatedSurface
                                    )
                                ),
                                shape = CircleShape
                            )
                            .border(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddCircleOutline,
                            contentDescription = null,
                            tint = VirtueLuxury.HearthGlow,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = "No Rituals Established Yet",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = VirtueLuxury.AlabasterText,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Your ritual ledger tracks consistency, daily streaks, and completion telemetry over time. Establish your first focal ritual on Home to start recording your personal discipline ledger.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VirtueLuxury.StoneMuted,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = onNavigateToHome,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VirtueLuxury.Hearth,
                            contentColor = VirtueLuxury.OnHearth
                        ),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Begin Your First Ritual",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VirtueLuxury.InputSurface,
                        border = BorderStroke(1.dp, VirtueLuxury.GlassBorderSubtle)
                    ) {
                        Text(
                            text = "✦ Rituals crafted on Home automatically sync to your history",
                            style = MaterialTheme.typography.labelSmall,
                            color = VirtueLuxury.BotanicalSage,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                // 2. ACTIVE filter & all habits are archived (activeCount == 0, archivedCount > 0)
                habitFilter == HabitFilter.ACTIVE && activeCount == 0 -> {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        VirtueLuxury.HearthContainer,
                                        VirtueLuxury.ElevatedSurface
                                    )
                                ),
                                shape = CircleShape
                            )
                            .border(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = VirtueLuxury.HearthGlow,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = "All Rituals are Archived",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = VirtueLuxury.AlabasterText,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "You currently have no rituals actively in progress. You have $archivedCount preserved ritual${if (archivedCount > 1) "s" else ""} in your archive that can be restored with previous streaks or restarted fresh.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VirtueLuxury.StoneMuted,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(Modifier.height(4.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onSwitchFilter(HabitFilter.ARCHIVED) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VirtueLuxury.Hearth,
                                contentColor = VirtueLuxury.OnHearth
                            ),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 11.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Archive,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "View Archived ($archivedCount)",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = onNavigateToHome,
                            border = BorderStroke(1.dp, VirtueLuxury.GlassBorderStrong),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 11.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = VirtueLuxury.HearthGlow,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "New Ritual",
                                color = VirtueLuxury.AlabasterText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // 3. ARCHIVED filter & 0 archived habits
                habitFilter == HabitFilter.ARCHIVED && archivedCount == 0 -> {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        VirtueLuxury.ElevatedSurface,
                                        VirtueLuxury.SmokedCard
                                    )
                                ),
                                shape = CircleShape
                            )
                            .border(1.dp, VirtueLuxury.GlassBorderStrong, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Archive,
                            contentDescription = null,
                            tint = VirtueLuxury.BotanicalSage,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = "Archive Ledger is Empty",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = VirtueLuxury.AlabasterText,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = if (activeCount > 0) {
                            "All $activeCount of your established rituals are currently active and thriving. When you pause or retire a ritual from Home, its full telemetry will rest here safely for restoration."
                        } else {
                            "Rituals you archive from Home in the future will rest here so you can restore them or start fresh anytime."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = VirtueLuxury.StoneMuted,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(Modifier.height(4.dp))

                    if (activeCount > 0) {
                        Button(
                            onClick = { onSwitchFilter(HabitFilter.ACTIVE) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VirtueLuxury.HearthContainer,
                                contentColor = VirtueLuxury.HearthGlow
                            ),
                            border = BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 11.dp)
                        ) {
                            Text(
                                text = "Return to Active Rituals ($activeCount)",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Button(
                            onClick = onNavigateToHome,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VirtueLuxury.Hearth,
                                contentColor = VirtueLuxury.OnHearth
                            ),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 11.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Create Your First Ritual",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 4. Fallback (e.g., date filter with no recorded items for that date)
                else -> {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(VirtueLuxury.ElevatedSurface, CircleShape)
                            .border(1.dp, VirtueLuxury.GlassBorderStrong, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = VirtueLuxury.HearthGlow,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = "No Telemetry For This Period",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = VirtueLuxury.AlabasterText,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "No ritual activity was recorded for $rangeDescription. Log your ritual completions on Home to build your historical ledger.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VirtueLuxury.StoneMuted,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(Modifier.height(4.dp))

                    OutlinedButton(
                        onClick = onResetRange,
                        border = BorderStroke(1.dp, VirtueLuxury.GlassBorderStrong),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "View 7-Day Overview",
                            color = VirtueLuxury.HearthGlow,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
