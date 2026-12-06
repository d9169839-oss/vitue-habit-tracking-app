package com.virtue.habittracker.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.virtue.habittracker.presentation.theme.VirtueHabitTheme
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.virtue.habittracker.domain.model.HabitDayEntry
import com.virtue.habittracker.domain.model.HabitDayStatus
import com.virtue.habittracker.domain.model.program.ProgramStatus
import com.virtue.habittracker.domain.model.summarizeHabitDay
import com.virtue.habittracker.presentation.history.HistoryViewModel
import com.virtue.habittracker.presentation.home.HabitTimeBlock
import com.virtue.habittracker.presentation.home.HabitTimeBlockPreferences
import com.virtue.habittracker.presentation.home.HomeViewModel
import com.virtue.habittracker.presentation.programs.ProgramsViewModel
import com.virtue.habittracker.presentation.theme.VirtueLuxury
import com.virtue.habittracker.widget.VirtueSanctuaryWidgetProvider
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class StarterHabitPreset(
    val title: String,
    val description: String
)

private val StarterHabitPresets = listOf(
    StarterHabitPreset("Morning Hydration (500ml)", "Drink a full glass of water within 15 minutes of waking"),
    StarterHabitPreset("AM Skincare & Grooming", "Cleanse, moisturize, and apply daily broad-spectrum SPF"),
    StarterHabitPreset("10-Min Morning Sunlight", "Step outside for natural daylight to anchor circadian rhythm"),
    StarterHabitPreset("20-Min Deep Reading", "Read 10+ pages of non-fiction or skill-building material"),
    StarterHabitPreset("8,000 Daily Steps Walk", "Complete a brisk outdoor walk for metabolic and mental clarity"),
    StarterHabitPreset("Digital Sunset (No Screens)", "Put phone away 30 minutes before sleep window")
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeTab(
    modifier: Modifier,
    visible: Boolean,
    vm: HomeViewModel,
    historyViewModel: HistoryViewModel,
    onOpenHistory: () -> Unit,
    onOpenPrograms: () -> Unit = {},
    onOpenActiveProgram: (enrollmentId: String) -> Unit = { onOpenPrograms() },
    programsViewModel: ProgramsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val date by vm.selectedDate.collectAsStateWithLifecycle()
    val habits by vm.habits.collectAsStateWithLifecycle()
    val isLoading by vm.isLoading.collectAsStateWithLifecycle()
    val programsState by programsViewModel.uiState.collectAsStateWithLifecycle()
    val timeBlockSnapshot by HabitTimeBlockPreferences.snapshot.collectAsStateWithLifecycle()
    val activePrograms = remember(programsState.programs) {
        programsState.programs.filter { it.enrollment.status == ProgramStatus.ACTIVE }
    }
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingHabitId by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dialogTimeBlock by remember { mutableStateOf(HabitTimeBlock.ANYTIME) }
    var hasManualTimeBlock by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }
    var selectedTimeFilter by remember { mutableStateOf<HabitTimeBlock?>(null) }

    LaunchedEffect(Unit) {
        HabitTimeBlockPreferences.ensureLoaded(context)
        vm.selectDate(LocalDate.now())
    }

    // Keep the interactive Android Home Screen Widget synced whenever today's habits update.
    LaunchedEffect(habits, date) {
        if (date == LocalDate.now()) {
            VirtueSanctuaryWidgetProvider.requestRefresh(context)
        }
    }

    val summary = summarizeHabitDay(date.toEpochDay(), habits)
    val totalHabits = habits.size
    val progressPercentage = if (totalHabits == 0) 0 else (summary.completedCount * 100) / totalHabits
    val targetProgressFloat = if (totalHabits == 0) 0f else summary.completedCount.toFloat() / totalHabits.toFloat()
    val animatedProgressFloat by animateFloatAsState(
        targetValue = targetProgressFloat,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "homeDailyProgress"
    )
    val remainingHabits = totalHabits - summary.completedCount
    val allCompleted = totalHabits > 0 && remainingHabits == 0

    // Enhancement #6: Subtle Perfect-Day gilded celebration shimmer + double-beat haptic
    var previousAllCompleted by remember(date) { mutableStateOf<Boolean?>(null) }
    val celebrationShimmer = remember { Animatable(0f) }
    var isCelebrating by remember { mutableStateOf(false) }

    LaunchedEffect(allCompleted, totalHabits, date) {
        val prev = previousAllCompleted
        previousAllCompleted = allCompleted
        if (prev == false && allCompleted) {
            isCelebrating = true
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(95.milliseconds)
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            celebrationShimmer.snapTo(0f)
            celebrationShimmer.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1_350, easing = LinearOutSlowInEasing)
            )
            isCelebrating = false
        }
    }

    val activeNowBlock = remember { HabitTimeBlock.currentForTime() }
    val orderedBlocks = remember { HabitTimeBlock.orderedForTime() }
    val habitsByBlock = remember(habits, timeBlockSnapshot) {
        habits.groupBy { entry ->
            timeBlockSnapshot.resolve(
                habitId = entry.habit.id,
                title = entry.habit.title,
                description = entry.habit.description
            )
        }
    }
    val visibleSections = remember(habitsByBlock, selectedTimeFilter, orderedBlocks) {
        if (selectedTimeFilter != null) {
            val chosen = selectedTimeFilter!!
            val items = habitsByBlock[chosen].orEmpty()
            if (items.isEmpty()) emptyList() else listOf(chosen to items)
        } else {
            orderedBlocks.mapNotNull { block ->
                val items = habitsByBlock[block].orEmpty()
                if (items.isEmpty()) null else block to items
            }
        }
    }

    val greetingEyebrow = remember {
        val hour = LocalTime.now().hour
        when {
            hour < 12 -> "MORNING SANCTUARY"
            hour < 17 -> "AFTERNOON CADENCE"
            else -> "EVENING REFLECTION"
        }
    }

    Box(
        modifier = modifier
            .offset(x = if (visible) 0.dp else 10_000.dp)
            .background(VirtueLuxury.ForestNight)
    ) {
        val layout = VirtueLuxury.layout
        val skeletonShimmer = rememberSkeletonShimmerBrush()
        val heroRingColor = if (allCompleted) VirtueLuxury.RewardGold else VirtueLuxury.Hearth
        val celebrationGlowAlpha by animateFloatAsState(
            targetValue = if (allCompleted) 0.26f else 0.14f,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            label = "heroCelebrationGlow"
        )
        val heroShimmerColor = VirtueLuxury.RewardGoldBright

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = layout.screenHorizontalPadding,
                end = layout.screenHorizontalPadding,
                top = if (layout.isShortScreen) 2.dp else 6.dp,
                bottom = layout.bottomContentClearance
            ),
            verticalArrangement = Arrangement.spacedBy(layout.sectionSpacing)
        ) {
            // Editorial Header Row + Date Stepper + History Shortcut
            item(key = "home_header", contentType = "header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = if (layout.isShortScreen) 2.dp else 6.dp),
                verticalArrangement = Arrangement.spacedBy(if (layout.isShortScreen) 7.dp else 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = greetingEyebrow,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = VirtueLuxury.Hearth,
                            letterSpacing = 1.6.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Today is yours.",
                            style = MaterialTheme.typography.headlineMedium,
                            color = VirtueLuxury.AlabasterText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Smoked-glass History shortcut pill aligned cleanly with header
                    Surface(
                        onClick = onOpenHistory,
                        shape = RoundedCornerShape(50),
                        color = VirtueLuxury.SmokedCard,
                        border = BorderStroke(1.dp, VirtueLuxury.GlassBorderStrong)
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = if (layout.isCompact) 11.dp else 13.dp,
                                vertical = if (layout.isCompact) 6.dp else 7.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = "History",
                                tint = VirtueLuxury.HearthGlow,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "History",
                                color = VirtueLuxury.AlabasterText,
                                fontSize = if (layout.isCompact) 11.5.sp else 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.3.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { vm.previousDay() },
                        shape = CircleShape,
                        color = VirtueLuxury.SmokedCard,
                        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder),
                        modifier = Modifier.size(if (layout.isCompact) 32.dp else 34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.ChevronLeft,
                                contentDescription = "Previous day",
                                tint = VirtueLuxury.HearthGlow,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = { vm.selectDate(LocalDate.now()) },
                        shape = RoundedCornerShape(50),
                        color = VirtueLuxury.SmokedCard,
                        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = if (layout.isCompact) 11.dp else 13.dp,
                                vertical = if (layout.isCompact) 6.dp else 7.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarToday,
                                contentDescription = null,
                                tint = VirtueLuxury.Hearth,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (date == LocalDate.now()) {
                                    "Today, " + date.format(DateTimeFormatter.ofPattern("MMM d"))
                                } else {
                                    date.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = VirtueLuxury.AlabasterText,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    if (date.isBefore(LocalDate.now())) {
                        Surface(
                            onClick = { vm.nextDay() },
                            shape = CircleShape,
                            color = VirtueLuxury.SmokedCard,
                            border = BorderStroke(1.dp, VirtueLuxury.GlassBorder),
                            modifier = Modifier.size(if (layout.isCompact) 32.dp else 34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = "Next day",
                                    tint = VirtueLuxury.HearthGlow,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Surface(
                            onClick = { vm.selectDate(LocalDate.now()) },
                            shape = RoundedCornerShape(50),
                            color = VirtueLuxury.HearthContainer,
                            border = BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "Return to Today",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = VirtueLuxury.HearthGlow,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
            }

            // Hero Daily Sanctuary Card (Shimmer Skeleton while habits load, live card once loaded)
            item(key = "home_hero", contentType = "hero") {
            if (isLoading) {
                HomeHeroSkeletonCard(
                    shimmerBrush = skeletonShimmer,
                    modifier = Modifier.padding(bottom = if (layout.isShortScreen) 2.dp else 6.dp)
                )
            } else {
                HomeHeroCard(
                    completedCount = summary.completedCount,
                    skippedCount = summary.notCompletedCount,
                    leftCount = summary.unrecordedCount,
                    totalHabits = totalHabits,
                    remainingHabits = remainingHabits,
                    progressPercentage = progressPercentage,
                    animatedProgressFloat = animatedProgressFloat,
                    allCompleted = allCompleted,
                    isToday = date == LocalDate.now(),
                    heroRingColor = heroRingColor,
                    celebrationGlowAlpha = celebrationGlowAlpha,
                    isCelebrating = isCelebrating,
                    celebrationShimmerProgress = celebrationShimmer.value,
                    heroShimmerColor = heroShimmerColor,
                    modifier = Modifier.padding(bottom = if (layout.isShortScreen) 2.dp else 6.dp)
                )
            }
            }

            // Sleek Compact Active Program Strip (Horizontal carousel when >1 active program)
            if (activePrograms.isNotEmpty()) {
                item(key = "home_active_programs", contentType = "programs_strip") {
                val isMultiProgram = activePrograms.size > 1
                Column(
                    modifier = Modifier.padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isMultiProgram) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ACTIVE BLUEPRINTS (${activePrograms.size})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = VirtueLuxury.Hearth,
                                letterSpacing = 1.4.sp
                            )
                            Text(
                                text = "Swipe →",
                                style = MaterialTheme.typography.labelSmall,
                                color = VirtueLuxury.StoneMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (isMultiProgram) Modifier.horizontalScroll(rememberScrollState()) else Modifier),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        activePrograms.forEach { activeProgram ->
                            val activeDayActivity = activeProgram.activities.firstOrNull { it.epochDay == date.toEpochDay() }
                                ?: activeProgram.todayActivities.firstOrNull()
                            Card(
                                onClick = { onOpenActiveProgram(activeProgram.enrollment.id) },
                                modifier = if (isMultiProgram) Modifier.width(308.dp) else Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                border = BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.34f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            brush = Brush.linearGradient(
                                                colors = listOf(
                                                    VirtueLuxury.BannerTintStart,
                                                    VirtueLuxury.SmokedCard
                                                )
                                            ),
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .background(VirtueLuxury.HearthContainer, RoundedCornerShape(12.dp))
                                            .border(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.30f), RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${activeProgram.progressPercent}%",
                                            color = VirtueLuxury.HearthGlow,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = activeProgram.enrollment.titleSnapshot,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = VirtueLuxury.AlabasterText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (activeDayActivity != null) {
                                                "Day ${activeDayActivity.dayIndex} • ${activeDayActivity.title}"
                                            } else {
                                                "Tap to open active session log"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = VirtueLuxury.StoneMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontSize = 11.5.sp
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = VirtueLuxury.ElevatedSurface,
                                        border = BorderStroke(1.dp, VirtueLuxury.GlassBorderStrong)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "Open",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp,
                                                color = VirtueLuxury.HearthGlow,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = "Open program",
                                                tint = VirtueLuxury.HearthGlow,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                }
            } else if (!programsState.isInitialLoading) {
                item(key = "home_programs_discovery", contentType = "programs_banner") {
                // Editorial Program Discovery Banner when user has 0 active programs
                Card(
                    onClick = onOpenPrograms,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = if (layout.isShortScreen) 2.dp else 6.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.dp, VirtueLuxury.GlassBorderStrong)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(VirtueLuxury.BannerTintStart, VirtueLuxury.SmokedCard)
                                ),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(
                                horizontal = if (layout.isCompact) 12.dp else 14.dp,
                                vertical = if (layout.isShortScreen) 9.dp else 12.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (layout.isCompact) 34.dp else 38.dp)
                                .background(VirtueLuxury.HearthContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = VirtueLuxury.Hearth,
                                modifier = Modifier.size(if (layout.isCompact) 16.dp else 18.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "12 Guided Mastery Blueprints",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = VirtueLuxury.AlabasterText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Strength, Skincare, Executive Grooming & Sleep",
                                style = MaterialTheme.typography.bodySmall,
                                color = VirtueLuxury.StoneMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VirtueLuxury.HearthContainer,
                            border = BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.40f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Explore",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = VirtueLuxury.HearthGlow,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = VirtueLuxury.HearthGlow,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
                }
            }

            // Habits List Header & Brushed Gold Add Button
            item(key = "home_rituals_header", contentType = "rituals_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = if (layout.isShortScreen) 2.dp else 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Daily Rituals",
                        style = MaterialTheme.typography.headlineSmall,
                        color = VirtueLuxury.AlabasterText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VirtueLuxury.SmokedCard,
                        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
                    ) {
                        Text(
                            text = if (isLoading) "…" else "$totalHabits",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = VirtueLuxury.HearthGlow,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Button(
                    onClick = {
                        editingHabitId = null
                        title = ""
                        description = ""
                        dialogTimeBlock = activeNowBlock
                        hasManualTimeBlock = false
                        formError = null
                        showAddDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VirtueLuxury.Hearth,
                        contentColor = VirtueLuxury.OnHearth
                    ),
                    contentPadding = PaddingValues(
                        horizontal = if (layout.isCompact) 13.dp else 16.dp,
                        vertical = if (layout.isCompact) 7.dp else 8.dp
                    ),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "+ Add habit",
                        fontWeight = FontWeight.Bold,
                        fontSize = if (layout.isCompact) 12.sp else 13.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            }

            // Enhancement #4: Compact Time-of-Day Filter Strip (or Skeleton Pills while loading)
            if (isLoading) {
                item(key = "home_filters_skeleton", contentType = "filter_skeleton") {
                    HabitFilterRowSkeleton(
                        shimmerBrush = skeletonShimmer,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            } else if (habits.isNotEmpty()) {
                item(key = "home_time_filters", contentType = "filter_pills") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TimeBlockFilterPill(
                            label = "All",
                            count = totalHabits,
                            selected = selectedTimeFilter == null,
                            icon = null,
                            onClick = { selectedTimeFilter = null }
                        )
                        orderedBlocks.forEach { block ->
                            val count = habitsByBlock[block]?.size ?: 0
                            if (count > 0 || block != HabitTimeBlock.ANYTIME) {
                                TimeBlockFilterPill(
                                    label = block.label,
                                    count = count,
                                    selected = selectedTimeFilter == block,
                                    icon = timeBlockIcon(block),
                                    onClick = {
                                        selectedTimeFilter = if (selectedTimeFilter == block) null else block
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Habits List: Shimmer Skeleton Loading -> Empty State -> Virtualized Time-of-Day Habit Sections
            if (isLoading) {
                item(key = "home_section_skeleton", contentType = "section_skeleton") {
                    HabitSectionHeaderSkeleton(shimmerBrush = skeletonShimmer)
                }
                val skeletonWidths = listOf(
                    0.64f to 0.82f,
                    0.52f to 0.74f,
                    0.72f to 0.68f,
                    0.58f to 0.84f,
                    0.66f to 0.70f
                )
                items(
                    count = skeletonWidths.size,
                    key = { idx -> "habit_skeleton_$idx" },
                    contentType = { "habit_skeleton" }
                ) { idx ->
                    val (titleFrac, subtitleFrac) = skeletonWidths[idx]
                    HabitCardSkeleton(
                        shimmerBrush = skeletonShimmer,
                        titleWidthFraction = titleFrac,
                        subtitleWidthFraction = subtitleFrac
                    )
                }
            } else if (habits.isEmpty()) {
                item(key = "home_empty_card", contentType = "empty_card") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = if (VirtueLuxury.isDark) 0.dp else 2.dp
                        ),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(VirtueLuxury.HearthContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = VirtueLuxury.Hearth,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = "Curate your first ritual.",
                                style = MaterialTheme.typography.headlineSmall,
                                color = VirtueLuxury.AlabasterText
                            )
                            Text(
                                text = "Select a foundational habit below to add it in one tap, or craft a custom daily commitment.",
                                color = VirtueLuxury.StoneMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StarterHabitPresets.take(4).forEach { preset ->
                                    Surface(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            vm.addHabit(
                                                title = preset.title,
                                                description = preset.description,
                                                onError = {}
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = VirtueLuxury.ElevatedSurface,
                                        border = BorderStroke(1.dp, VirtueLuxury.GlassBorderStrong)
                                    ) {
                                        Text(
                                            text = "+ ${preset.title}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = VirtueLuxury.AlabasterText,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(2.dp))
                            Button(
                                onClick = {
                                    editingHabitId = null
                                    title = ""
                                    description = ""
                                    dialogTimeBlock = activeNowBlock
                                    hasManualTimeBlock = false
                                    formError = null
                                    showAddDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VirtueLuxury.Hearth,
                                    contentColor = VirtueLuxury.OnHearth
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("+ Create custom habit", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else if (visibleSections.isEmpty() && selectedTimeFilter != null) {
                item(key = "home_filtered_empty_card", contentType = "filtered_empty") {
                    val chosenBlock = selectedTimeFilter!!
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = if (VirtueLuxury.isDark) 0.dp else 2.dp
                        ),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = timeBlockIcon(chosenBlock),
                                contentDescription = null,
                                tint = VirtueLuxury.HearthGlow,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "No ${chosenBlock.label.lowercase()} rituals yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = VirtueLuxury.AlabasterText,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Assign any ritual to ${chosenBlock.label} from Edit, or add a new one.",
                                style = MaterialTheme.typography.bodySmall,
                                color = VirtueLuxury.StoneMuted
                            )
                            TextButton(onClick = { selectedTimeFilter = null }) {
                                Text(
                                    text = "Show all rituals",
                                    color = VirtueLuxury.HearthGlow,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            } else {
                // Virtualized LazyColumn items grouped by Time of Day so even 50+ habits stay 60/120fps
                val showSectionHeaders = visibleSections.size > 1 || selectedTimeFilter == null
                visibleSections.forEachIndexed { sectionIndex, (block, sectionHabits) ->
                    if (showSectionHeaders) {
                        item(
                            key = "section_${block.storageKey}",
                            contentType = "section_header"
                        ) {
                            Box(modifier = Modifier.padding(top = if (sectionIndex == 0) 0.dp else 8.dp)) {
                                TimeBlockSectionHeader(
                                    block = block,
                                    completedCount = sectionHabits.count { it.status == HabitDayStatus.COMPLETED },
                                    totalCount = sectionHabits.size,
                                    isCurrentPeriod = block == activeNowBlock
                                )
                            }
                        }
                    }

                    items(
                        items = sectionHabits,
                        key = { it.habit.id },
                        contentType = { "habit_card" }
                    ) { entry ->
                        SwipeableHabitRow(
                            entry = entry,
                            onSwipeComplete = {
                                val previousStatus = entry.status
                                if (previousStatus != HabitDayStatus.COMPLETED) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    vm.toggleCompletion(entry.copy(status = HabitDayStatus.UNRECORDED))
                                    scope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        val res = snackbarHostState.showSnackbar(
                                            message = "Honored \"${entry.habit.title}\"",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (res == SnackbarResult.ActionPerformed) {
                                            if (previousStatus == HabitDayStatus.NOT_COMPLETED) {
                                                vm.markNotCompleted(entry)
                                            } else {
                                                vm.clearCompletion(entry)
                                            }
                                        }
                                    }
                                }
                            },
                            onSwipeRest = {
                                val previousStatus = entry.status
                                if (previousStatus != HabitDayStatus.NOT_COMPLETED) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.markNotCompleted(entry)
                                    scope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        val res = snackbarHostState.showSnackbar(
                                            message = "Marked \"${entry.habit.title}\" as Rest",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (res == SnackbarResult.ActionPerformed) {
                                            if (previousStatus == HabitDayStatus.COMPLETED) {
                                                vm.toggleCompletion(
                                                    entry.copy(status = HabitDayStatus.UNRECORDED)
                                                )
                                            } else {
                                                vm.clearCompletion(entry)
                                            }
                                        }
                                    }
                                }
                            }
                        ) {
                            HabitCard(
                                entry = entry,
                                isFuture = false,
                                canArchive = true,
                                onToggle = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    vm.toggleCompletion(entry)
                                },
                                onMarkNotCompleted = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.markNotCompleted(entry)
                                },
                                onArchive = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val archivedHabitId = entry.habit.id
                                    val archivedHabitTitle = entry.habit.title
                                    vm.archiveHabit(entry)
                                    scope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        val result = snackbarHostState.showSnackbar(
                                            message = "\"$archivedHabitTitle\" archived to History",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            historyViewModel.reactivateHabitResume(archivedHabitId)
                                        }
                                    }
                                },
                                onClear = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.clearCompletion(entry)
                                },
                                onEdit = {
                                    editingHabitId = entry.habit.id
                                    title = entry.habit.title
                                    description = entry.habit.description
                                    dialogTimeBlock = timeBlockSnapshot.resolve(
                                        habitId = entry.habit.id,
                                        title = entry.habit.title,
                                        description = entry.habit.description
                                    )
                                    hasManualTimeBlock = true
                                    formError = null
                                    showAddDialog = true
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

    if (showAddDialog) {
        val textFieldColors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = VirtueLuxury.AlabasterText,
            unfocusedTextColor = VirtueLuxury.AlabasterText,
            focusedBorderColor = VirtueLuxury.Hearth,
            unfocusedBorderColor = VirtueLuxury.GlassBorderStrong,
            focusedLabelColor = VirtueLuxury.HearthGlow,
            unfocusedLabelColor = VirtueLuxury.StoneMuted,
            cursorColor = VirtueLuxury.Hearth,
            focusedContainerColor = VirtueLuxury.InputSurface,
            unfocusedContainerColor = VirtueLuxury.InputSurface
        )

        AlertDialog(
            onDismissRequest = {
                showAddDialog = false
                editingHabitId = null
            },
            containerColor = VirtueLuxury.SmokedCard,
            titleContentColor = VirtueLuxury.AlabasterText,
            textContentColor = VirtueLuxury.StoneMuted,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    if (editingHabitId != null) "Refine ritual" else "Create a daily ritual",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (editingHabitId == null) {
                        Text(
                            text = "CURATED TEMPLATES",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = VirtueLuxury.Hearth,
                            letterSpacing = 1.3.sp
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StarterHabitPresets.forEach { preset ->
                                val isChosen = title == preset.title
                                Surface(
                                    onClick = {
                                        title = preset.title
                                        description = preset.description
                                        if (!hasManualTimeBlock) {
                                            dialogTimeBlock = HabitTimeBlock.inferFromText(preset.title, preset.description)
                                        }
                                        formError = null
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = if (isChosen) VirtueLuxury.HearthContainer else VirtueLuxury.InputSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isChosen) VirtueLuxury.Hearth else VirtueLuxury.GlassBorder
                                    )
                                ) {
                                    Text(
                                        text = preset.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isChosen) VirtueLuxury.HearthGlow else VirtueLuxury.AlabasterText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            if (!hasManualTimeBlock) {
                                dialogTimeBlock = HabitTimeBlock.inferFromText(it, description)
                            }
                            formError = null
                        },
                        label = { Text("Ritual name (e.g. AM Skincare & SPF)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it; formError = null },
                        label = { Text("Intention or daily target (optional)") },
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Time-of-Day Rhythm Picker
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "TIME OF DAY",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = VirtueLuxury.Hearth,
                            letterSpacing = 1.3.sp
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HabitTimeBlock.entries.forEach { block ->
                                val isSelected = dialogTimeBlock == block
                                Surface(
                                    onClick = {
                                        dialogTimeBlock = block
                                        hasManualTimeBlock = true
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) VirtueLuxury.HearthContainer else VirtueLuxury.InputSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) VirtueLuxury.Hearth else VirtueLuxury.GlassBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = timeBlockIcon(block),
                                            contentDescription = null,
                                            tint = if (isSelected) VirtueLuxury.HearthGlow else VirtueLuxury.StoneMuted,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = block.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) VirtueLuxury.HearthGlow else VirtueLuxury.AlabasterText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = formError != null) {
                        formError?.let { err ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = VirtueLuxury.TerracottaContainer,
                                border = BorderStroke(1.dp, VirtueLuxury.TerracottaError.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = VirtueLuxury.TerracottaError,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = err,
                                        color = VirtueLuxury.OnTerracottaContainer,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanTitle = title.trim()
                        when {
                            cleanTitle.isBlank() -> formError = "Give your ritual a name."
                            cleanTitle.length > 60 -> formError = "Names must be 60 characters or fewer."
                            description.length > 240 -> formError = "Descriptions must be 240 characters or fewer."
                            else -> {
                                val targetId = editingHabitId
                                val chosenBlock = dialogTimeBlock
                                if (targetId != null) {
                                    HabitTimeBlockPreferences.setForHabitId(context, targetId, chosenBlock)
                                    vm.updateHabit(
                                        habitId = targetId,
                                        title = cleanTitle,
                                        description = description.trim(),
                                        onSuccess = {
                                            showAddDialog = false
                                            editingHabitId = null
                                        }
                                    )
                                } else {
                                    HabitTimeBlockPreferences.setForTitle(context, cleanTitle, chosenBlock)
                                    vm.addHabit(
                                        title = cleanTitle,
                                        description = description.trim(),
                                        onError = { formError = it },
                                        onSuccess = { showAddDialog = false }
                                    )
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VirtueLuxury.Hearth,
                        contentColor = VirtueLuxury.OnHearth
                    )
                ) {
                    Text(
                        if (editingHabitId != null) "Save changes" else "Create ritual",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddDialog = false
                        editingHabitId = null
                    }
                ) {
                    Text("Cancel", color = VirtueLuxury.StoneMuted)
                }
            }
        )
    }
}

@Composable
private fun HabitCard(
    entry: HabitDayEntry,
    isFuture: Boolean,
    canArchive: Boolean,
    onToggle: () -> Unit,
    onMarkNotCompleted: () -> Unit,
    onArchive: () -> Unit,
    onClear: () -> Unit,
    onEdit: () -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "habitCardChevron"
    )
    val (icon, iconColor) = habitVisualForTitle(entry.habit.title)

    val cardBorderColor by animateColorAsState(
        targetValue = when (entry.status) {
            HabitDayStatus.COMPLETED -> VirtueLuxury.BotanicalSage.copy(alpha = 0.42f)
            HabitDayStatus.NOT_COMPLETED -> VirtueLuxury.RestNeutral.copy(alpha = 0.35f)
            HabitDayStatus.UNRECORDED -> VirtueLuxury.GlassBorder
        },
        animationSpec = tween(220),
        label = "habitCardBorder"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (VirtueLuxury.isDark) 0.dp else 2.dp
        ),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, cardBorderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Subtle matte glass icon medallion
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    iconColor.copy(alpha = 0.20f),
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

                // Full-width title + subtle brushed gold streak pill + intention subtitle
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = entry.habit.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (entry.status == HabitDayStatus.COMPLETED) {
                                VirtueLuxury.AlabasterText.copy(alpha = 0.88f)
                            } else {
                                VirtueLuxury.AlabasterText
                            },
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        if (entry.currentStreak > 0) {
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
                                        contentDescription = "Streak",
                                        tint = VirtueLuxury.RewardGold,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "${entry.currentStreak}d",
                                        color = VirtueLuxury.RewardGoldBright,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = entry.habit.description.ifBlank { "Daily ritual • Tap card for options" },
                        style = MaterialTheme.typography.bodySmall,
                        color = VirtueLuxury.StoneMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Tactile 38dp Metallic / Botanical Glass Check-Ring + Subtle Options Chevron
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    when (entry.status) {
                        HabitDayStatus.COMPLETED -> {
                            Surface(
                                onClick = { if (!isFuture) onClear() },
                                shape = CircleShape,
                                color = VirtueLuxury.BotanicalSage,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Completed — tap to undo",
                                        tint = VirtueLuxury.OnBotanicalSage,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                        HabitDayStatus.NOT_COMPLETED -> {
                            Surface(
                                onClick = { expanded = !expanded },
                                shape = CircleShape,
                                color = VirtueLuxury.RestContainer,
                                border = BorderStroke(1.2.dp, VirtueLuxury.RestNeutral.copy(alpha = 0.55f)),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "–",
                                        color = VirtueLuxury.RestNeutral,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        HabitDayStatus.UNRECORDED -> {
                            Surface(
                                onClick = { if (!isFuture) onToggle() },
                                shape = CircleShape,
                                color = VirtueLuxury.ElevatedSurface,
                                border = BorderStroke(1.4.dp, VirtueLuxury.Hearth.copy(alpha = 0.62f)),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .border(
                                                1.dp,
                                                VirtueLuxury.Hearth.copy(alpha = 0.45f),
                                                CircleShape
                                            )
                                    )
                                }
                            }
                        }
                    }

                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (expanded) "Collapse options" else "More options",
                        tint = VirtueLuxury.PewterSubtle,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(chevronRotation)
                    )
                }
            }

            // Expandable action drawer on card tap
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 11.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(
                        color = VirtueLuxury.GlassBorderSubtle,
                        thickness = 1.dp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (entry.status) {
                            HabitDayStatus.COMPLETED -> {
                                Button(
                                    onClick = {
                                        onClear()
                                        expanded = false
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VirtueLuxury.ElevatedSurface,
                                        contentColor = VirtueLuxury.HearthGlow
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Undo,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Undo completion", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            HabitDayStatus.NOT_COMPLETED -> {
                                Button(
                                    onClick = {
                                        onClear()
                                        expanded = false
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VirtueLuxury.ElevatedSurface,
                                        contentColor = VirtueLuxury.HearthGlow
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Undo,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Reset status", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            HabitDayStatus.UNRECORDED -> {
                                Button(
                                    onClick = {
                                        onMarkNotCompleted()
                                        expanded = false
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VirtueLuxury.RestContainer,
                                        contentColor = VirtueLuxury.RestNeutral
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Rest / skip today", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            TextButton(
                                onClick = {
                                    onEdit()
                                    expanded = false
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("Edit", color = VirtueLuxury.AlabasterText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                            if (entry.status != HabitDayStatus.UNRECORDED) {
                                TextButton(
                                    onClick = {
                                        onClear()
                                        expanded = false
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Clear", color = VirtueLuxury.StoneMuted, fontSize = 12.sp)
                                }
                            }
                            if (canArchive) {
                                TextButton(
                                    onClick = {
                                        onArchive()
                                        expanded = false
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Archive", color = VirtueLuxury.Hearth, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeroCard(
    completedCount: Int,
    skippedCount: Int,
    leftCount: Int,
    totalHabits: Int,
    remainingHabits: Int,
    progressPercentage: Int,
    animatedProgressFloat: Float,
    allCompleted: Boolean,
    isToday: Boolean,
    heroRingColor: Color,
    celebrationGlowAlpha: Float,
    isCelebrating: Boolean,
    celebrationShimmerProgress: Float,
    heroShimmerColor: Color,
    modifier: Modifier = Modifier
) {
    val layout = VirtueLuxury.layout

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (VirtueLuxury.isDark) 0.dp else 3.dp
        ),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(
                colors = listOf(
                    if (allCompleted) {
                        VirtueLuxury.RewardGoldBright.copy(alpha = 0.65f)
                    } else {
                        VirtueLuxury.HearthGlow.copy(alpha = 0.42f)
                    },
                    VirtueLuxury.GlassBorder
                )
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    brush = if (allCompleted) VirtueLuxury.RewardCardGradient else VirtueLuxury.HeroCardGradient,
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = layout.cardPaddingHorizontal,
                        vertical = layout.cardPaddingVertical
                    ),
                verticalArrangement = Arrangement.spacedBy(if (layout.isCompact) 11.dp else 15.dp)
            ) {
                // Top section: Adaptive Mastery Ring & Overflow-Proof Completion Summary
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (layout.isCompact) 12.dp else 16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(layout.heroRingSize)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        heroRingColor.copy(alpha = celebrationGlowAlpha),
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { animatedProgressFloat },
                            modifier = Modifier.fillMaxSize(),
                            color = heroRingColor,
                            trackColor = VirtueLuxury.InputSurface,
                            strokeWidth = layout.heroRingStroke
                        )
                        Text(
                            text = "$progressPercentage%",
                            fontFamily = VirtueLuxury.EditorialSerif,
                            fontSize = if (layout.isCompact) 15.sp else 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VirtueLuxury.AlabasterText,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(if (layout.isCompact) 4.dp else 6.dp)
                    ) {
                        // Status pill stacked above headline so headline gets 100% column width on all screen sizes & font scales
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (allCompleted) VirtueLuxury.RewardContainer else VirtueLuxury.HearthContainer,
                            border = BorderStroke(
                                1.dp,
                                if (allCompleted) {
                                    VirtueLuxury.RewardGold.copy(alpha = 0.55f)
                                } else {
                                    VirtueLuxury.Hearth.copy(alpha = 0.38f)
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(heroRingColor, CircleShape)
                                )
                                Text(
                                    text = when {
                                        allCompleted -> "Perfect Day"
                                        isToday -> "Today"
                                        else -> "Selected"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.6.sp,
                                    color = if (allCompleted) VirtueLuxury.RewardGoldBright else VirtueLuxury.HearthGlow,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Text(
                            text = "$completedCount of $totalHabits completed",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = VirtueLuxury.AlabasterText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = when {
                                totalHabits == 0 -> "Plant a small daily ritual to begin your journey."
                                remainingHabits > 0 -> "$remainingHabits ritual${if (remainingHabits > 1) "s" else ""} waiting gently in today's sanctuary."
                                else -> "Every ritual honored today. Rest well—you earned it."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (allCompleted) {
                                VirtueLuxury.RewardGoldBright
                            } else {
                                VirtueLuxury.StoneMuted
                            },
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Symmetric 2-line stacked metric tiles: zero mid-word wrapping across 320dp–600dp & 1.5x fontScale
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (layout.isCompact) 8.dp else 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactStatusPill(
                        count = completedCount,
                        label = "Done",
                        symbol = "✓",
                        accent = VirtueLuxury.BotanicalSage,
                        modifier = Modifier.weight(1f)
                    )
                    CompactStatusPill(
                        count = skippedCount,
                        label = "Skipped",
                        symbol = "–",
                        accent = VirtueLuxury.RestNeutral,
                        modifier = Modifier.weight(1f)
                    )
                    CompactStatusPill(
                        count = leftCount,
                        label = "Left",
                        symbol = "•",
                        accent = VirtueLuxury.Hearth,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Refined Linear Progress Bar
                LinearProgressIndicator(
                    progress = { animatedProgressFloat },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = heroRingColor,
                    trackColor = VirtueLuxury.InputSurface
                )
            }

            // Diagonal gilded champagne shimmer sweep on Perfect Day achievement
            if (isCelebrating) {
                val sweep = celebrationShimmerProgress
                val fade = (1f - kotlin.math.abs(sweep - 0.5f) * 2f).coerceIn(0f, 1f)
                Canvas(modifier = Modifier.matchParentSize()) {
                    val bandWidth = size.width * 0.42f
                    val startX = -bandWidth + (size.width + bandWidth * 2f) * sweep
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                heroShimmerColor.copy(alpha = 0.24f * fade),
                                Color.Transparent
                            ),
                            start = Offset(startX, 0f),
                            end = Offset(startX + bandWidth, size.height)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactStatusPill(
    count: Int,
    label: String,
    symbol: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val layout = VirtueLuxury.layout
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (layout.isCompact) 6.dp else 10.dp,
                    vertical = if (layout.isCompact) 7.dp else 8.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "$symbol $count",
                color = accent,
                fontSize = if (layout.isCompact) 13.5.sp else 14.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = label,
                color = VirtueLuxury.AlabasterText,
                fontSize = if (layout.isCompact) 11.sp else 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.2.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun timeBlockIcon(block: HabitTimeBlock): ImageVector = when (block) {
    HabitTimeBlock.MORNING -> Icons.Filled.WbSunny
    HabitTimeBlock.MIDDAY -> Icons.Filled.LightMode
    HabitTimeBlock.EVENING -> Icons.Filled.NightsStay
    HabitTimeBlock.ANYTIME -> Icons.Filled.Schedule
}

@Composable
private fun TimeBlockFilterPill(
    label: String,
    count: Int,
    selected: Boolean,
    icon: ImageVector?,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) VirtueLuxury.HearthContainer else VirtueLuxury.SmokedCard,
        border = BorderStroke(
            1.dp,
            if (selected) VirtueLuxury.Hearth.copy(alpha = 0.58f) else VirtueLuxury.GlassBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) VirtueLuxury.HearthGlow else VirtueLuxury.StoneMuted,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = if (count > 0) "$label · $count" else label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) VirtueLuxury.HearthGlow else VirtueLuxury.StoneMuted,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun TimeBlockSectionHeader(
    block: HabitTimeBlock,
    completedCount: Int,
    totalCount: Int,
    isCurrentPeriod: Boolean
) {
    val layout = VirtueLuxury.layout
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = timeBlockIcon(block),
                contentDescription = null,
                tint = if (isCurrentPeriod) VirtueLuxury.HearthGlow else VirtueLuxury.StoneMuted,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = block.label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.3.sp,
                color = if (isCurrentPeriod) VirtueLuxury.AlabasterText else VirtueLuxury.StoneMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isCurrentPeriod) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VirtueLuxury.HearthContainer,
                    border = BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.42f))
                ) {
                    Text(
                        text = "NOW",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp,
                        color = VirtueLuxury.HearthGlow,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Text(
            text = if (layout.isCompact) {
                "$completedCount/$totalCount"
            } else {
                "$completedCount/$totalCount · ${block.cadenceSubtitle}"
            },
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.5.sp,
            maxLines = 1,
            softWrap = false,
            color = if (completedCount == totalCount && totalCount > 0) {
                VirtueLuxury.BotanicalSage
            } else {
                VirtueLuxury.PewterSubtle
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableHabitRow(
    entry: HabitDayEntry,
    onSwipeComplete: () -> Unit,
    onSwipeRest: () -> Unit,
    content: @Composable () -> Unit
) {
    val currentSwipeComplete by rememberUpdatedState(onSwipeComplete)
    val currentSwipeRest by rememberUpdatedState(onSwipeRest)

    val dismissState = rememberSwipeToDismissBoxState(
        positionalThreshold = { totalDistance -> totalDistance * 0.26f }
    )

    LaunchedEffect(dismissState.currentValue) {
        when (dismissState.currentValue) {
            SwipeToDismissBoxValue.StartToEnd -> {
                currentSwipeComplete()
                dismissState.reset()
            }
            SwipeToDismissBoxValue.EndToStart -> {
                currentSwipeRest()
                dismissState.reset()
            }
            SwipeToDismissBoxValue.Settled -> Unit
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = entry.status != HabitDayStatus.COMPLETED,
        enableDismissFromEndToStart = entry.status != HabitDayStatus.NOT_COMPLETED,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val bgColor by animateColorAsState(
                targetValue = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> VirtueLuxury.SageContainer
                    SwipeToDismissBoxValue.EndToStart -> VirtueLuxury.RestContainer
                    SwipeToDismissBoxValue.Settled -> Color.Transparent
                },
                animationSpec = tween(180),
                label = "swipeBackgroundColor"
            )
            val borderColor = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> VirtueLuxury.BotanicalSage.copy(alpha = 0.45f)
                SwipeToDismissBoxValue.EndToStart -> VirtueLuxury.RestNeutral.copy(alpha = 0.40f)
                SwipeToDismissBoxValue.Settled -> Color.Transparent
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(bgColor)
                    .border(1.dp, borderColor, RoundedCornerShape(18.dp))
                    .padding(horizontal = 20.dp)
            ) {
                when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        Row(
                            modifier = Modifier.align(Alignment.CenterStart),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = VirtueLuxury.BotanicalSage,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Honor ritual",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = VirtueLuxury.BotanicalSage
                            )
                        }
                    }
                    SwipeToDismissBoxValue.EndToStart -> {
                        Row(
                            modifier = Modifier.align(Alignment.CenterEnd),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Gentle rest",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = VirtueLuxury.RestNeutral
                            )
                            Icon(
                                imageVector = Icons.Filled.Bedtime,
                                contentDescription = null,
                                tint = VirtueLuxury.RestNeutral,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    SwipeToDismissBoxValue.Settled -> Unit
                }
            }
        },
        content = { content() }
    )
}

@Composable
private fun HomeResponsivePreviewContent(darkTheme: Boolean) {
    VirtueHabitTheme(darkTheme = darkTheme) {
        val layout = VirtueLuxury.layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(VirtueLuxury.ForestNight)
                .padding(
                    horizontal = layout.screenHorizontalPadding,
                    vertical = if (layout.isShortScreen) 10.dp else 14.dp
                ),
            verticalArrangement = Arrangement.spacedBy(layout.sectionSpacing)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "EVENING REFLECTION",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = VirtueLuxury.Hearth,
                        letterSpacing = 1.6.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Today is yours.",
                        style = MaterialTheme.typography.headlineMedium,
                        color = VirtueLuxury.AlabasterText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VirtueLuxury.SmokedCard,
                    border = BorderStroke(1.dp, VirtueLuxury.GlassBorderStrong)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = if (layout.isCompact) 11.dp else 13.dp,
                            vertical = if (layout.isCompact) 6.dp else 7.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = VirtueLuxury.HearthGlow,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "History",
                            color = VirtueLuxury.AlabasterText,
                            fontSize = if (layout.isCompact) 11.5.sp else 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            HomeHeroCard(
                completedCount = 0,
                skippedCount = 0,
                leftCount = 2,
                totalHabits = 2,
                remainingHabits = 2,
                progressPercentage = 0,
                animatedProgressFloat = 0f,
                allCompleted = false,
                isToday = true,
                heroRingColor = VirtueLuxury.Hearth,
                celebrationGlowAlpha = 0.14f,
                isCelebrating = false,
                celebrationShimmerProgress = 0f,
                heroShimmerColor = VirtueLuxury.RewardGoldBright
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Daily Rituals",
                        style = MaterialTheme.typography.headlineSmall,
                        color = VirtueLuxury.AlabasterText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VirtueLuxury.SmokedCard,
                        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
                    ) {
                        Text(
                            text = "2",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = VirtueLuxury.HearthGlow,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VirtueLuxury.Hearth,
                        contentColor = VirtueLuxury.OnHearth
                    ),
                    contentPadding = PaddingValues(
                        horizontal = if (layout.isCompact) 13.dp else 16.dp,
                        vertical = if (layout.isCompact) 7.dp else 8.dp
                    ),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "+ Add habit",
                        fontWeight = FontWeight.Bold,
                        fontSize = if (layout.isCompact) 12.sp else 13.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            TimeBlockSectionHeader(
                block = HabitTimeBlock.MORNING,
                completedCount = 1,
                totalCount = 2,
                isCurrentPeriod = true
            )
        }
    }
}

@Preview(
    name = "Compact 720x1280 @ 320dpi (360x640dp) - Dark",
    device = "spec:width=360dp,height=640dp,dpi=320",
    showBackground = true,
    backgroundColor = 0xFF0C110F
)
@Composable
private fun HomeResponsiveCompactDarkPreview() {
    HomeResponsivePreviewContent(darkTheme = true)
}

@Preview(
    name = "Compact 360x640dp + 1.3x Accessibility Font - Dark",
    device = "spec:width=360dp,height=640dp,dpi=320",
    fontScale = 1.3f,
    showBackground = true,
    backgroundColor = 0xFF0C110F
)
@Composable
private fun HomeResponsiveLargeFontDarkPreview() {
    HomeResponsivePreviewContent(darkTheme = true)
}

@Preview(
    name = "Compact 720x1280 @ 320dpi (360x640dp) - Light",
    device = "spec:width=360dp,height=640dp,dpi=320",
    showBackground = true,
    backgroundColor = 0xFFF2EDE3
)
@Composable
private fun HomeResponsiveCompactLightPreview() {
    HomeResponsivePreviewContent(darkTheme = false)
}

@Preview(
    name = "Standard Phone (412x915dp) - Dark",
    device = "spec:width=412dp,height=915dp,dpi=420",
    showBackground = true,
    backgroundColor = 0xFF0C110F
)
@Composable
private fun HomeResponsiveStandardDarkPreview() {
    HomeResponsivePreviewContent(darkTheme = true)
}

