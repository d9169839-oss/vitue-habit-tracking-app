package com.kryphralabs.virtue.habittracker.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kryphralabs.virtue.habittracker.presentation.history.HeatmapDayCell
import com.kryphralabs.virtue.habittracker.presentation.history.HistoryRange
import com.kryphralabs.virtue.habittracker.presentation.history.HistoryViewModel
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueGlassPill
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueGlassTokens
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLuxury
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueTabBackdropColor
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueCanvasBackground
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueGlassCard
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.launch

private val HistoryFullDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")
private val HistoryMonthDayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d")
private val HistoryWeekdayMonthDayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d")
private val HistoryFullWeekdayMonthDayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, MMM d")
private val HistoryShortWeekdayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE")
private val HistoryMonthDayYearFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

private enum class HabitFilter { ACTIVE, ARCHIVED }

private data class AggregateInsightStyle(
    val badgeText: String,
    val badgeColor: Color,
    val headlineText: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryTab(
    modifier: Modifier,
    @Suppress("UNUSED_PARAMETER") visible: Boolean,
    vm: HistoryViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
    onNavigateToHome: () -> Unit = {}
) {
    val selectedRange by vm.selectedRange.collectAsStateWithLifecycle()
    val customDate by vm.customDate.collectAsStateWithLifecycle()
    val rangeSummary by vm.rangeSummary.collectAsStateWithLifecycle()
    val weeklyProgress by vm.weeklyProgress.collectAsStateWithLifecycle()
    val heatmapDays by vm.heatmapDays.collectAsStateWithLifecycle()
    val selectedChartDay by vm.selectedChartDay.collectAsStateWithLifecycle()
    val isLoading by vm.isLoading.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDatePicker by remember { mutableStateOf(false) }
    var habitFilter by remember { mutableStateOf(HabitFilter.ACTIVE) }

    val allItems = rangeSummary.habitPerformanceList
    val activeCount = remember(allItems) { allItems.count { it.entry.habit.inactiveFromEpochDay == null } }
    val archivedCount = remember(allItems) { allItems.count { it.entry.habit.inactiveFromEpochDay != null } }

    val activePerformance = remember(allItems, habitFilter) {
        allItems.filter {
            val isArchived = it.entry.habit.inactiveFromEpochDay != null
            if (habitFilter == HabitFilter.ACTIVE) !isArchived else isArchived
        }
    }

    val animatedOverallProgress by animateFloatAsState(
        targetValue = rangeSummary.overallPercentage / 100f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "historyOverallProgress"
    )

    val awaitingColor = VirtueLuxury.StoneMuted
    val optimalColor = VirtueLuxury.BotanicalSage
    val steadyColor = VirtueLuxury.Hearth
    val rebuildingColor = VirtueLuxury.AmberAccent

    val insightStyle = remember(
        rangeSummary.totalRecordedDays,
        rangeSummary.overallPercentage,
        awaitingColor,
        optimalColor,
        steadyColor,
        rebuildingColor
    ) {
        when {
            rangeSummary.totalRecordedDays == 0 -> AggregateInsightStyle(
                badgeText = "Starting",
                badgeColor = awaitingColor,
                headlineText = "Check off your first ritual to see your rhythm grow"
            )
            rangeSummary.overallPercentage >= 80 -> AggregateInsightStyle(
                badgeText = "Thriving",
                badgeColor = optimalColor,
                headlineText = "Steady, grounded rhythm — you're showing up well"
            )
            rangeSummary.overallPercentage >= 50 -> AggregateInsightStyle(
                badgeText = "Steady",
                badgeColor = steadyColor,
                headlineText = "Gentle momentum — small steps are adding up"
            )
            else -> AggregateInsightStyle(
                badgeText = "Fresh Pace",
                badgeColor = rebuildingColor,
                headlineText = "Every fresh day counts — one small win is enough"
            )
        }
    }

    val rangeDescription = when (selectedRange) {
        HistoryRange.SEVEN_DAYS -> "Last 7 days"
        HistoryRange.THIRTY_DAYS -> "Last 30 days"
        HistoryRange.NINETY_DAYS -> "Last 90 days"
        HistoryRange.ALL_TIME -> "All recorded history"
        HistoryRange.SPECIFIC_DATE -> customDate?.format(HistoryFullDateFormatter) ?: "Selected date"
    }

    val colors = LocalVirtueColors.current
    val isDark = colors.isDark
    val layout = VirtueLuxury.layout

    Box(
        modifier = modifier.fillMaxSize().background(colors.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 120.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. AppBar
            item(key = "history_appbar") {
                com.kryphralabs.virtue.habittracker.presentation.components.AppBar(
                    overline = "RHYTHM & INSIGHTS",
                    title = "Your History",
                    trailingAction = {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(colors.card, CircleShape)
                                .border(BorderStroke(1.dp, colors.cardBorder), CircleShape)
                                .clickable { showDatePicker = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = "Select custom date",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )
            }

            // 2. Segmented Range Control
            item(key = "history_range_control") {
                val ranges = listOf(
                    HistoryRange.SEVEN_DAYS,
                    HistoryRange.THIRTY_DAYS,
                    HistoryRange.NINETY_DAYS,
                    HistoryRange.ALL_TIME
                )
                com.kryphralabs.virtue.habittracker.presentation.components.SegmentedControl(
                    items = ranges,
                    selectedItem = selectedRange,
                    onItemSelected = { vm.selectRange(it) },
                    labelProvider = { r ->
                        when (r) {
                            HistoryRange.SEVEN_DAYS -> "7D"
                            HistoryRange.THIRTY_DAYS -> "30D"
                            HistoryRange.NINETY_DAYS -> "90D"
                            HistoryRange.ALL_TIME -> "All"
                            HistoryRange.SPECIFIC_DATE -> "Date"
                        }
                    }
                )
            }

            // 3. Summary Card (92dp Progress Ring + Quote + Stats)
            item(key = "history_summary_card") {
                com.kryphralabs.virtue.habittracker.presentation.theme.GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            com.kryphralabs.virtue.habittracker.presentation.components.ProgressRing(
                                progress = animatedOverallProgress,
                                size = 92.dp,
                                strokeWidth = 8.dp
                            ) {
                                Text(
                                    text = "${rangeSummary.overallPercentage}%",
                                    fontFamily = com.kryphralabs.virtue.habittracker.presentation.theme.EditorialSerifFontFamily,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = rangeDescription.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.4.sp,
                                    color = colors.accent
                                )
                                Text(
                                    text = insightStyle.headlineText,
                                    fontFamily = com.kryphralabs.virtue.habittracker.presentation.theme.EditorialSerifFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                    lineHeight = 22.sp
                                )
                            }
                        }

                        HorizontalDivider(color = colors.cardBorder)

                        // 3 Stats
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${rangeSummary.completedCount}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.success
                                )
                                Text("Done", fontSize = 12.sp, color = colors.textMuted)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${rangeSummary.missedCount}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textMuted
                                )
                                Text("Rested", fontSize = 12.sp, color = colors.textMuted)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${rangeSummary.unrecordedCount}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.accent
                                )
                                Text("Open", fontSize = 12.sp, color = colors.textMuted)
                            }
                        }
                    }
                }
            }

            // AGGREGATE METRIC: Overall completion Hero Card
            item(key = "history_hero", contentType = "hero") {
            val heroCardShape = RoundedCornerShape(if (isDark) 24.dp else 26.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .virtueGlassCard(
                        shape = heroCardShape,
                        darkBackground = VirtueLuxury.HeroCardGradient,
                        darkBorderColor = VirtueLuxury.HearthGlow.copy(alpha = 0.36f),
                        lightElevation = 15.dp
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = layout.cardPaddingHorizontal,
                            vertical = layout.cardPaddingVertical
                        ),
                    verticalArrangement = Arrangement.spacedBy(if (layout.isCompact) 13.dp else 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "YOUR CONSISTENCY",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = VirtueLuxury.Hearth,
                                letterSpacing = 1.4.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Overall completion",
                                style = MaterialTheme.typography.headlineSmall,
                                color = VirtueLuxury.AlabasterText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(if (layout.isCompact) 36.dp else 40.dp)
                                .then(
                                    if (isDark) {
                                        Modifier
                                            .background(
                                                brush = Brush.radialGradient(
                                                    colors = listOf(
                                                        insightStyle.badgeColor.copy(alpha = 0.25f),
                                                        VirtueLuxury.ElevatedSurface
                                                    )
                                                ),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .border(1.dp, VirtueLuxury.GlassBorderSubtle, RoundedCornerShape(12.dp))
                                    } else {
                                        Modifier
                                            .background(VirtueGlassTokens.LightMutedIconWell, RoundedCornerShape(14.dp))
                                            .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Insights,
                                contentDescription = null,
                                tint = insightStyle.badgeColor,
                                modifier = Modifier.size(if (layout.isCompact) 18.dp else 20.dp)
                            )
                        }
                    }

                    // Gauge + Dynamic Text insight
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (layout.isCompact) 14.dp else 18.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(layout.historyRingSize)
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
                                strokeWidth = if (layout.isCompact) 6.dp else 7.5.dp
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${rangeSummary.overallPercentage}%",
                                    fontFamily = VirtueLuxury.EditorialSerif,
                                    fontSize = if (layout.isCompact) 17.sp else 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VirtueLuxury.AlabasterText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = insightStyle.badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = if (layout.isCompact) 8.5.sp else 9.5.sp,
                                    color = insightStyle.badgeColor,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = insightStyle.headlineText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = VirtueLuxury.AlabasterText
                            )
                            Text(
                                text = "Based on ${rangeSummary.totalRecordedDays} check-in days",
                                style = MaterialTheme.typography.bodySmall,
                                color = VirtueLuxury.StoneMuted
                            )
                        }
                    }

                    // 3 Inline Metric Stats: Done, Rested, Open
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricStatItem(
                            icon = "✓",
                            label = "Done",
                            count = rangeSummary.completedCount,
                            sublabel = "Honored",
                            accent = VirtueLuxury.BotanicalSage
                        )
                        MetricStatItem(
                            icon = "–",
                            label = "Rested",
                            count = rangeSummary.missedCount,
                            sublabel = "Gentle rest",
                            accent = VirtueLuxury.RestNeutral
                        )
                        MetricStatItem(
                            icon = "○",
                            label = "Open",
                            count = rangeSummary.unrecordedCount,
                            sublabel = "Unlogged",
                            accent = VirtueLuxury.Hearth
                        )
                    }
                }
            }
            }

            // Your consistency Bar Chart Card
            item(key = "history_weekly_cadence", contentType = "weekly_cadence") {
            val selectedPoint = weeklyProgress.find { it.date == selectedChartDay } ?: weeklyProgress.lastOrNull()
            val weekRangeLabel = if (weeklyProgress.isNotEmpty()) {
                val firstDay = weeklyProgress.first().date.format(HistoryMonthDayFormatter)
                val lastDay = weeklyProgress.last().date.format(HistoryMonthDayFormatter)
                "$firstDay – $lastDay • Tap any bar to inspect"
            } else {
                "Tap a bar to inspect that day's history"
            }

            val cadenceCardShape = RoundedCornerShape(if (isDark) 24.dp else 26.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .virtueGlassCard(
                        shape = cadenceCardShape,
                        lightElevation = 15.dp
                    )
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
                                VirtueGlassPill(
                                    selected = false,
                                    onClick = { vm.goToCurrentWeek() }
                                ) {
                                    Text(
                                        text = "Today",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDark) VirtueLuxury.HearthGlow else VirtueGlassTokens.LightAccentText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            if (isDark) {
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
                            } else {
                                // Unified frosted white "< >" stepper capsule matching the History mockup
                                VirtueGlassPill(selected = false) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .clickable { vm.previousWeek() },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ChevronLeft,
                                                contentDescription = "Previous week",
                                                tint = VirtueLuxury.AlabasterText,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .clickable(enabled = vm.canMoveToNextWeek()) { vm.nextWeek() },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ChevronRight,
                                                contentDescription = "Next week",
                                                tint = if (vm.canMoveToNextWeek()) VirtueLuxury.AlabasterText else VirtueLuxury.PewterSubtle,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Selected Bar Information Banner (frosted white pill in Light Mode)
                    selectedPoint?.let { point ->
                        VirtueGlassPill(
                            selected = false,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "•",
                                    color = if (isDark) VirtueLuxury.Hearth else VirtueLuxury.AlabasterText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (point.totalActiveHabits == 0) {
                                        "${point.date.format(HistoryWeekdayMonthDayFormatter)} • No active rituals scheduled"
                                    } else {
                                        "${point.date.format(HistoryWeekdayMonthDayFormatter)} • ${point.completionRatePercent}% (${point.completedCount} of ${point.completedCount + point.notCompletedCount + point.unrecordedCount} done, ${point.notCompletedCount} rested)"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = VirtueLuxury.AlabasterText,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 0.2.sp
                                )
                            }
                        }
                    }

                    // Bar Chart Rendering (pill-rounded vertical gradient bars in Light Mode)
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
                                    (point.completionRatePercent / 100f).coerceIn(0.26f, 1f)
                                }
                                val barHeightRatio by animateFloatAsState(
                                    targetValue = targetRatio,
                                    animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
                                    label = "barHeight"
                                )
                                val darkBarColor = when {
                                    !hasCompletions && isSelected -> VirtueLuxury.SelectedEmptyBar
                                    !hasCompletions -> VirtueLuxury.ElevatedSurface
                                    isSelected -> VirtueLuxury.Hearth
                                    else -> VirtueLuxury.BotanicalSage.copy(alpha = 0.62f)
                                }
                                val barShape = if (isDark) {
                                    RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
                                } else {
                                    CircleShape
                                }

                                val dayLabel = point.date.format(HistoryFullWeekdayMonthDayFormatter)
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .semantics(mergeDescendants = true) {
                                            role = Role.Button
                                            contentDescription = "$dayLabel, ${point.completedCount} completed, ${point.completionRatePercent} percent"
                                            stateDescription = if (isSelected) "Selected" else "Not selected"
                                        }
                                        .clickable { vm.selectChartDay(point.date) }
                                        .padding(vertical = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(if (isDark) 0.74f else 0.56f)
                                            .height(
                                                if (!isDark && !hasCompletions) 10.dp else (104 * barHeightRatio).dp
                                            )
                                            .clip(barShape)
                                            .then(
                                                when {
                                                    isDark -> Modifier.background(darkBarColor)
                                                    !hasCompletions && isSelected -> Modifier.background(Color(0xFFC3B8AA))
                                                    !hasCompletions -> Modifier.background(VirtueGlassTokens.LightEmptyBarColor)
                                                    isSelected -> Modifier.background(VirtueGlassTokens.CognacPillBrush)
                                                    else -> Modifier.background(VirtueGlassTokens.SageBarBrush)
                                                }
                                            ),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        if (hasCompletions) {
                                            Text(
                                                text = point.completedCount.toString(),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = when {
                                                    !isDark -> Color.White
                                                    isSelected -> VirtueLuxury.OnHearth
                                                    else -> VirtueLuxury.AlabasterText
                                                },
                                                modifier = Modifier.padding(bottom = if (isDark) 3.dp else 5.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = point.date.format(HistoryShortWeekdayFormatter),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.5.sp,
                                        letterSpacing = 0.2.sp,
                                        color = when {
                                            !isDark -> VirtueLuxury.AlabasterText
                                            isSelected -> VirtueLuxury.HearthGlow
                                            isToday -> VirtueLuxury.BotanicalSage
                                            else -> VirtueLuxury.StoneMuted
                                        }
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = when {
                                            !isDark -> Color.Transparent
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
                                                !isDark && isSelected -> VirtueGlassTokens.LightAccentText
                                                !isDark -> VirtueLuxury.StoneMuted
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
            }

            // 12-Week Botanical Consistency Heatmap
            if (heatmapDays.isNotEmpty()) {
                item(key = "history_heatmap", contentType = "heatmap") {
                ConsistencyHeatmapCard(
                    cells = heatmapDays,
                    selectedDate = selectedChartDay,
                    onSelectDay = { cellDate ->
                        vm.selectChartDay(cellDate)
                    }
                )
                }
            }

            // Habit Performance Section Header + Active / Archived Filter Pills (FlowRow prevents collision on 320-360dp)
            item(key = "history_ledger_header", contentType = "ledger_header") {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Habit Progress",
                    style = MaterialTheme.typography.headlineSmall,
                    color = VirtueLuxury.AlabasterText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 8.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VirtueGlassPill(
                        selected = habitFilter == HabitFilter.ACTIVE,
                        onClick = { habitFilter = HabitFilter.ACTIVE }
                    ) {
                        Text(
                            text = "Active ($activeCount)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = when {
                                habitFilter == HabitFilter.ACTIVE && !isDark -> Color.White
                                habitFilter == HabitFilter.ACTIVE -> VirtueLuxury.OnHearth
                                isDark -> VirtueLuxury.StoneMuted
                                else -> VirtueLuxury.AlabasterText
                            },
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                    VirtueGlassPill(
                        selected = habitFilter == HabitFilter.ARCHIVED,
                        onClick = { habitFilter = HabitFilter.ARCHIVED }
                    ) {
                        Text(
                            text = "Archived ($archivedCount)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = when {
                                habitFilter == HabitFilter.ARCHIVED && !isDark -> Color.White
                                habitFilter == HabitFilter.ARCHIVED -> VirtueLuxury.OnHearth
                                isDark -> VirtueLuxury.StoneMuted
                                else -> VirtueLuxury.AlabasterText
                            },
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
            }

            // Habit Performance List or Filter-Aware Empty State (virtualized for smooth 120fps scrolling)
            if (isLoading && allItems.isEmpty()) {
                item(key = "history_loading", contentType = "loading") {
                    SectionLoading(message = "Loading your progress…")
                }
            } else if (activePerformance.isEmpty()) {
                item(key = "history_empty", contentType = "empty") {
                    HabitLedgerEmptyCard(
                        habitFilter = habitFilter,
                        activeCount = activeCount,
                        archivedCount = archivedCount,
                        rangeDescription = rangeDescription,
                        onNavigateToHome = onNavigateToHome,
                        onSwitchFilter = { habitFilter = it },
                        onResetRange = { vm.selectRange(HistoryRange.SEVEN_DAYS) }
                    )
                }
            } else {
                items(
                    items = activePerformance,
                    key = { it.entry.habit.id },
                    contentType = { "habit_performance_card" }
                ) { item ->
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
    val isDark = VirtueLuxury.isDark
    VirtueGlassPill(
        selected = selected,
        onClick = onClick,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (showCalendarIcon && isDark) {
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
                letterSpacing = 0.2.sp,
                color = when {
                    selected && isDark -> VirtueLuxury.OnHearth
                    selected -> Color.White
                    isDark -> VirtueLuxury.StoneMuted
                    else -> VirtueLuxury.AlabasterText
                },
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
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
    item: com.kryphralabs.virtue.habittracker.presentation.history.HabitPerformanceItem,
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

    val isDark = VirtueLuxury.isDark
    val perfCardShape = RoundedCornerShape(if (isDark) 20.dp else 22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .virtueGlassCard(
                shape = perfCardShape,
                darkBorderColor = if (isArchived) VirtueLuxury.Hearth.copy(alpha = 0.36f) else VirtueLuxury.GlassBorder,
                lightElevation = 12.dp
            )
            .animateContentSize()
            .clickable { expanded = !expanded }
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
                            .format(HistoryMonthDayYearFormatter)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "✓ ${item.completedDays} honored • – $missedDays rested",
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
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .virtueGlassCard(
                shape = RoundedCornerShape(24.dp),
                darkBorderColor = VirtueLuxury.HearthGlow.copy(alpha = 0.32f),
                lightElevation = 14.dp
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
                        text = "Your habit progress tracks gentle consistency, streaks, and weekly rhythm over time. Add your first tiny ritual on Home to begin.",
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
                            "All $activeCount of your habits are currently active. Whenever you pause or archive a habit from Home, its history rests safely here so you can restore it anytime."
                        } else {
                            "Habits you archive from Home will rest here so you can restore them or start fresh anytime."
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
                        text = "No Check-Ins For This Period",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = VirtueLuxury.AlabasterText,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "No ritual check-ins were recorded for $rangeDescription. Check in on Home to see your rhythm build here.",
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConsistencyHeatmapCard(
    cells: List<HeatmapDayCell>,
    selectedDate: LocalDate,
    onSelectDay: (LocalDate) -> Unit
) {
    val layout = VirtueLuxury.layout
    val haptics = LocalHapticFeedback.current
    val weeks = remember(cells) { cells.chunked(7) }
    val today = remember { LocalDate.now() }
    val activeCell = remember(cells, selectedDate) {
        cells.firstOrNull { it.date == selectedDate }
            ?: cells.lastOrNull { !it.isFuture }
            ?: cells.lastOrNull()
    }
    val perfectDaysCount = remember(cells) {
        cells.count { !it.isFuture && it.intensityLevel == 4 }
    }
    val activeDaysCount = remember(cells) {
        cells.count { !it.isFuture && it.completedCount > 0 }
    }
    val dayOfWeekLabels = remember { listOf("M", "", "W", "", "F", "", "S") }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .virtueGlassCard(
                shape = RoundedCornerShape(if (VirtueLuxury.isDark) 22.dp else 26.dp),
                lightElevation = 14.dp
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = layout.cardPaddingHorizontal,
                    vertical = layout.cardPaddingVertical
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + 12-week summary pill
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "12-WEEK CONSISTENCY",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = VirtueLuxury.Hearth,
                        letterSpacing = 1.4.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "Ritual Heatmap",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = VirtueLuxury.AlabasterText,
                        maxLines = 1
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (perfectDaysCount > 0) VirtueLuxury.RewardContainer else VirtueLuxury.ElevatedSurface,
                    border = BorderStroke(
                        1.dp,
                        if (perfectDaysCount > 0) VirtueLuxury.RewardGold.copy(alpha = 0.42f) else VirtueLuxury.GlassBorder
                    )
                ) {
                    Text(
                        text = if (perfectDaysCount > 0) {
                            "$perfectDaysCount perfect · $activeDaysCount active"
                        } else {
                            "$activeDaysCount active days"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (perfectDaysCount > 0) VirtueLuxury.RewardGoldBright else VirtueLuxury.StoneMuted,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Month markers row aligned to the 12 week columns
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(18.dp))
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    weeks.forEachIndexed { index, week ->
                        val firstDay = week.firstOrNull()?.date
                        val prevMonth = weeks.getOrNull(index - 1)?.firstOrNull()?.date?.month
                        val showMonth = firstDay != null && (index == 0 || firstDay.month != prevMonth)
                        Text(
                            text = if (showMonth) {
                                firstDay.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                            } else {
                                ""
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VirtueLuxury.PewterSubtle,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Single-Canvas 12-week x 7-day heatmap grid (replaces 84 separate clickable Boxes
            // so opening the History tab inflates in <15ms instead of creating 500+ modifier nodes).
            val isDark = VirtueLuxury.isDark
            val inputSurfaceColor = VirtueLuxury.InputSurface
            val sageColor = VirtueLuxury.BotanicalSage
            val rewardGoldColor = VirtueLuxury.RewardGold
            val levelColors = remember(isDark, inputSurfaceColor, sageColor, rewardGoldColor) {
                listOf(
                    inputSurfaceColor,
                    sageColor.copy(alpha = if (isDark) 0.28f else 0.26f),
                    sageColor.copy(alpha = if (isDark) 0.54f else 0.52f),
                    sageColor.copy(alpha = if (isDark) 0.84f else 0.82f),
                    rewardGoldColor
                )
            }
            val futureCellColor = inputSurfaceColor.copy(alpha = 0.35f)
            val selectedBorderColor = VirtueLuxury.HearthGlow
            val todayBorderColor = VirtueLuxury.AlabasterText.copy(alpha = 0.72f)
            val perfectBorderColor = VirtueLuxury.RewardGold.copy(alpha = 0.65f)
            val subtleBorderColor = VirtueLuxury.GlassBorderSubtle
            val density = LocalDensity.current

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val labelColumnWidth = 14.dp
                val labelGap = 4.dp
                val cellGap = 4.dp
                val colCount = weeks.size.coerceAtLeast(1)
                val gridWidth = (maxWidth - labelColumnWidth - labelGap).coerceAtLeast(120.dp)
                val cellSizeDp = ((gridWidth - cellGap * (colCount - 1)) / colCount).coerceAtLeast(8.dp)
                val gridHeightDp = cellSizeDp * 7 + cellGap * 6

                val cellSizePx = with(density) { cellSizeDp.toPx() }
                val cellGapPx = with(density) { cellGap.toPx() }
                val cornerRadiusPx = with(density) { 4.dp.toPx() }
                val thickStrokePx = with(density) { 1.5.dp.toPx() }
                val thinStrokePx = with(density) { 0.5.dp.toPx() }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(labelGap)
                ) {
                    // Weekday labels aligned cleanly to each row of the single-Canvas grid
                    Column(
                        modifier = Modifier.width(labelColumnWidth),
                        verticalArrangement = Arrangement.spacedBy(cellGap),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        dayOfWeekLabels.forEach { dayLabel ->
                            Box(
                                modifier = Modifier
                                    .height(cellSizeDp)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = VirtueLuxury.PewterSubtle
                                )
                            }
                        }
                    }

                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(gridHeightDp)
                            .pointerInput(weeks, cellSizePx, cellGapPx) {
                                val pitch = cellSizePx + cellGapPx
                                detectTapGestures { offset ->
                                    if (pitch <= 0f) return@detectTapGestures
                                    val col = (offset.x / pitch).toInt()
                                    val row = (offset.y / pitch).toInt()
                                    val inCellX = (offset.x - col * pitch) in 0f..cellSizePx
                                    val inCellY = (offset.y - row * pitch) in 0f..cellSizePx
                                    if (inCellX && inCellY && col in weeks.indices) {
                                        val tappedCell = weeks[col].getOrNull(row)
                                        if (tappedCell != null && !tappedCell.isFuture) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectDay(tappedCell.date)
                                        }
                                    }
                                }
                            }
                    ) {
                        val pitch = cellSizePx + cellGapPx
                        val corner = CornerRadius(cornerRadiusPx, cornerRadiusPx)
                        val cellSize = Size(cellSizePx, cellSizePx)
                        val thickStroke = Stroke(width = thickStrokePx)
                        val thinStroke = Stroke(width = thinStrokePx)

                        weeks.forEachIndexed { colIndex, week ->
                            val x = colIndex * pitch
                            week.forEachIndexed { rowIndex, cell ->
                                val y = rowIndex * pitch
                                val topLeft = Offset(x, y)
                                val fillColor = if (cell.isFuture) {
                                    futureCellColor
                                } else {
                                    levelColors[cell.intensityLevel.coerceIn(0, levelColors.lastIndex)]
                                }
                                drawRoundRect(
                                    color = fillColor,
                                    topLeft = topLeft,
                                    size = cellSize,
                                    cornerRadius = corner
                                )

                                val isSelected = cell.date == selectedDate
                                val isToday = cell.date == today
                                val borderColor = when {
                                    isSelected -> selectedBorderColor
                                    isToday -> todayBorderColor
                                    cell.intensityLevel == 4 && !cell.isFuture -> perfectBorderColor
                                    else -> subtleBorderColor
                                }
                                drawRoundRect(
                                    color = borderColor,
                                    topLeft = topLeft,
                                    size = cellSize,
                                    cornerRadius = corner,
                                    style = if (isSelected || isToday) thickStroke else thinStroke
                                )
                            }
                        }
                    }
                }
            }

            // Interactive selected-day callout + intensity legend (FlowRow wraps cleanly on compact / large-font screens)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                if (activeCell != null) {
                    val dateLabel = activeCell.date.format(HistoryWeekdayMonthDayFormatter)
                    val detailText = when {
                        activeCell.totalActiveCount == 0 -> "$dateLabel · No active rituals"
                        activeCell.intensityLevel == 4 -> "$dateLabel · ${activeCell.completedCount}/${activeCell.totalActiveCount} (Perfect)"
                        else -> "$dateLabel · ${activeCell.completedCount}/${activeCell.totalActiveCount} (${activeCell.completionRatePercent}%)"
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VirtueLuxury.InputSurface,
                        border = BorderStroke(1.dp, VirtueLuxury.GlassBorderSubtle)
                    ) {
                        Text(
                            text = detailText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = if (activeCell.intensityLevel == 4) VirtueLuxury.RewardGoldBright else VirtueLuxury.AlabasterText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Less",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        color = VirtueLuxury.PewterSubtle,
                        maxLines = 1,
                        softWrap = false
                    )
                    listOf(0, 1, 2, 3, 4).forEach { lvl ->
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(RoundedCornerShape(2.5.dp))
                                .background(heatmapColorForLevel(lvl, isFuture = false))
                                .border(0.5.dp, VirtueLuxury.GlassBorderSubtle, RoundedCornerShape(2.5.dp))
                        )
                    }
                    Text(
                        text = "Peak",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        color = VirtueLuxury.PewterSubtle,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun heatmapColorForLevel(level: Int, isFuture: Boolean): Color {
    if (isFuture) return VirtueLuxury.InputSurface.copy(alpha = 0.35f)
    return when (level) {
        0 -> VirtueLuxury.InputSurface
        1 -> VirtueLuxury.BotanicalSage.copy(alpha = if (VirtueLuxury.isDark) 0.28f else 0.26f)
        2 -> VirtueLuxury.BotanicalSage.copy(alpha = if (VirtueLuxury.isDark) 0.54f else 0.52f)
        3 -> VirtueLuxury.BotanicalSage.copy(alpha = if (VirtueLuxury.isDark) 0.84f else 0.82f)
        else -> VirtueLuxury.RewardGold
    }
}

@Preview(
    name = "History Light Glass (412x915dp)",
    device = "spec:width=412dp,height=915dp,dpi=420",
    showBackground = true,
    backgroundColor = 0xFFF2EDE3
)
@Composable
private fun HistoryLightGlassPreview() {
    VirtueHabitTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .virtueCanvasBackground()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        text = "Your History",
                        style = MaterialTheme.typography.headlineMedium,
                        color = VirtueLuxury.AlabasterText
                    )
                }
                VirtueGlassPill(selected = false) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(VirtueLuxury.AlabasterText, CircleShape)
                        )
                        Text(
                            text = "Last 7 days",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = VirtueLuxury.AlabasterText
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HistoryTabChip("7D", true, {}, Modifier.weight(1f))
                HistoryTabChip("30D", false, {}, Modifier.weight(1f))
                HistoryTabChip("90D", false, {}, Modifier.weight(1f))
                HistoryTabChip("All", false, {}, Modifier.weight(1f))
                HistoryTabChip("Date", false, {}, Modifier.weight(1.3f))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .virtueGlassCard(shape = RoundedCornerShape(26.dp), lightElevation = 15.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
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
                                letterSpacing = 1.4.sp
                            )
                            Text(
                                text = "Overall completion",
                                style = MaterialTheme.typography.headlineSmall,
                                color = VirtueLuxury.AlabasterText
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(VirtueGlassTokens.LightMutedIconWell, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Insights,
                                contentDescription = null,
                                tint = VirtueLuxury.BotanicalSage,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(modifier = Modifier.size(84.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                progress = { 0.93f },
                                modifier = Modifier.fillMaxSize(),
                                color = VirtueLuxury.BotanicalSage,
                                trackColor = Color(0x20216D4A),
                                strokeWidth = 7.dp
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "93%",
                                    fontFamily = VirtueLuxury.EditorialSerif,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VirtueLuxury.AlabasterText
                                )
                                Text(
                                    text = "OPTIMAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VirtueLuxury.BotanicalSage
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Exemplary consistency across focal rituals",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = VirtueLuxury.AlabasterText
                            )
                            Text(
                                text = "Computed across 15 recorded ritual-days",
                                style = MaterialTheme.typography.bodySmall,
                                color = VirtueLuxury.StoneMuted
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricStatItem("✓", "Done", 14, "Completed", VirtueLuxury.BotanicalSage)
                        MetricStatItem("–", "Skipped", 1, "Rested", VirtueLuxury.RestNeutral)
                        MetricStatItem("○", "Idle", 6, "Unrecorded", VirtueLuxury.Hearth)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .virtueGlassCard(shape = RoundedCornerShape(26.dp), lightElevation = 15.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Weekly Cadence", style = MaterialTheme.typography.headlineSmall, color = VirtueLuxury.AlabasterText)
                            Text("Nov 30 – Dec 6 • Tap any bar to inspect", style = MaterialTheme.typography.bodySmall, color = VirtueLuxury.StoneMuted)
                        }
                        VirtueGlassPill(selected = false) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                                Icon(Icons.Filled.ChevronLeft, null, tint = VirtueLuxury.AlabasterText, modifier = Modifier.size(16.dp))
                                Icon(Icons.Filled.ChevronRight, null, tint = VirtueLuxury.AlabasterText, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    VirtueGlassPill(selected = false, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "• Fri, Dec 4 • 100% (3 of 3 done, 0 missed)",
                            style = MaterialTheme.typography.labelMedium,
                            color = VirtueLuxury.AlabasterText,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }

                    val sampleDays = listOf(
                        Triple("Mon", "30", 3),
                        Triple("Tue", "1", 0),
                        Triple("Wed", "2", 3),
                        Triple("Thu", "3", 0),
                        Triple("Fri", "4", 3),
                        Triple("Sat", "5", 0),
                        Triple("Sun", "6", 0)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().height(145.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        sampleDays.forEachIndexed { idx, (dow, dom, count) ->
                            val isSelected = idx == 4
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.56f)
                                        .height(if (count > 0) 96.dp else 10.dp)
                                        .clip(CircleShape)
                                        .then(
                                            when {
                                                count == 0 -> Modifier.background(VirtueGlassTokens.LightEmptyBarColor)
                                                isSelected -> Modifier.background(VirtueGlassTokens.CognacPillBrush)
                                                else -> Modifier.background(VirtueGlassTokens.SageBarBrush)
                                            }
                                        ),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    if (count > 0) {
                                        Text(
                                            text = "$count",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(bottom = 5.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(dow, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = VirtueLuxury.AlabasterText)
                                Text(dom, style = MaterialTheme.typography.labelSmall, color = VirtueLuxury.StoneMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}
