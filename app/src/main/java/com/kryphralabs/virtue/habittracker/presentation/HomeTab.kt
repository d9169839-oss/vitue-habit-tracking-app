package com.kryphralabs.virtue.habittracker.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayEntry
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayStatus
import com.kryphralabs.virtue.habittracker.presentation.components.FilterChip
import com.kryphralabs.virtue.habittracker.presentation.components.FloatingNavBar
import com.kryphralabs.virtue.habittracker.presentation.components.NavTab
import com.kryphralabs.virtue.habittracker.presentation.components.PrimaryButton
import com.kryphralabs.virtue.habittracker.presentation.components.ProgressBarThin
import com.kryphralabs.virtue.habittracker.presentation.components.ProgressRing
import com.kryphralabs.virtue.habittracker.presentation.components.StreakBadge
import com.kryphralabs.virtue.habittracker.presentation.components.UndoSnackbar
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlock
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlockPreferences
import com.kryphralabs.virtue.habittracker.presentation.home.HomeViewModel
import com.kryphralabs.virtue.habittracker.presentation.theme.CleanSansFontFamily
import com.kryphralabs.virtue.habittracker.presentation.theme.GlassCard
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueLayout
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueSpacing
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLayoutMetrics
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueSpacing
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueTypography
import com.kryphralabs.virtue.habittracker.presentation.theme.scaledVirtueTypography
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueCanvasBackground
import kotlin.math.roundToInt
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val WEEK_DAYS = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

@Composable
fun HomeTab(
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    vm: HomeViewModel,
    userDisplayName: String,
    recommendedProgramId: String? = null,
    onOpenHistory: () -> Unit,
    onOpenPrograms: () -> Unit,
    onOpenActiveProgram: (String) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalVirtueColors.current
    val spacing = LocalVirtueSpacing.current
    val layout = LocalVirtueLayout.current
    val scope = rememberCoroutineScope()

    val habitsState by vm.habitsState.collectAsStateWithLifecycle()
    val selectedDate by vm.selectedDate.collectAsStateWithLifecycle()

    val habits = habitsState.habits
    val isLoading = habitsState.isLoading
    val hasLoadedInitialData = habitsState.hasLoadedInitialData

    val completedCount = habits.count { it.status == HabitDayStatus.COMPLETED }
    val totalCount = habits.size
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

    // Week strip state
    var showWeekStrip by remember { mutableStateOf(false) }

    // Time-of-day grouping
    val timeBlocks = HabitTimeBlock.orderedForTime(java.time.LocalTime.now())
    val snapshot by HabitTimeBlockPreferences.snapshot.collectAsStateWithLifecycle()
    val habitsByTimeBlock = timeBlocks.associateWith { block ->
        habits.filter { entry ->
            snapshot.resolve(entry.habit.id, entry.habit.title, entry.habit.description) == block
        }
    }

    // Greeting based on time of day
    val hour = java.time.LocalTime.now().hour
    val greeting = when {
        hour in 5 until 12 -> "Good morning, $userDisplayName"
        hour in 12 until 17 -> "Good afternoon, $userDisplayName"
        else -> "Good evening, $userDisplayName"
    }

    val dateTitle = selectedDate.formatLocalized()

    Box(
        modifier = modifier
            .fillMaxSize()
            .virtueCanvasBackground()
            .padding(top = spacing.screenHorizontalPadding)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Compact app bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.screenHorizontalPadding, vertical = 8.dp)
            ) {
                    Column(
                    modifier = Modifier,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = greeting,
                        style = scaledVirtueTypography(VirtueTypography, layout.typographyScale).bodySmall,
                        color = colors.accent
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { /* toggle week strip */ }
                    ) {
                        Text(
                            text = dateTitle,
                            style = scaledVirtueTypography(VirtueTypography, layout.typographyScale).headlineMedium,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(
                            onClick = {}
                        ) {
                                Icon(
                                imageVector = if (showWeekStrip) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = colors.accent
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clickable { }
                ) {
                    Icon(
                        imageVector = Icons.Filled.FitnessCenter,
                        contentDescription = "Go Premium",
                        tint = colors.primaryButton
                    )
                }
            }

            // 2. Progress line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.screenHorizontalPadding, vertical = 16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$completedCount of $totalCount completed",
                            style = scaledVirtueTypography(VirtueTypography, layout.typographyScale).bodyMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${(progress * 100).roundToInt()}%",
                            style = scaledVirtueTypography(VirtueTypography, layout.typographyScale).titleMedium,
                            color = colors.accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    ProgressBarThin(
                        progress = progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
            }

            // Filter chips (only when 8+ habits)
            if (habits.size >= 8) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.screenHorizontalPadding, vertical = 8.dp)
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        timeBlocks.forEach { block ->
                            FilterChip(
                                text = block.label,
                                selected = false,
                                onClick = {},
                                modifier = Modifier
                            )
                        }
                    }
                }
            }

            // 3. Habit list grouped by time of day
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.screenHorizontalPadding)
                        .height(200.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = colors.accent
                    )
                }
            } else if (habits.isEmpty()) {
                EmptyState()
            } else {
                // The parent Column already scrolls; a nested LazyColumn would be measured with
                // infinite height and crash as soon as any habit exists.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.screenHorizontalPadding, vertical = 8.dp)
                ) {
                    timeBlocks.forEach { block ->
                        val blockHabits = habitsByTimeBlock[block] ?: emptyList()
                        if (blockHabits.isEmpty()) return@forEach

                        key("section_${block.storageKey}") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = block.label,
                                        style = scaledVirtueTypography(VirtueTypography, layout.typographyScale).labelSmall,
                                        color = colors.accent,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.2.sp
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = block.cadenceSubtitle,
                                        style = scaledVirtueTypography(VirtueTypography, layout.typographyScale).bodySmall,
                                        color = colors.textMuted
                                    )
                                }
                            }
                        }

                        blockHabits.forEach { entry ->
                            key(entry.habit.id) {
                                HabitRow(
                                    entry = entry,
                                    isDone = entry.status == HabitDayStatus.COMPLETED,
                                    onToggle = { vm.toggleCompletion(entry) },
                                    colors = colors,
                                    layout = layout,
                                    spacing = spacing
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(layout.bottomContentClearance))
        }

        // 4. Docked plan card
        if (recommendedProgramId != null) {
            AnimatedVisibility(
                visible = true,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(tween(220)),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(180)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = layout.bottomNavHeight + 16.dp)
            ) {
                DockedPlanCard(
                    onClick = { onOpenActiveProgram(recommendedProgramId) },
                    colors = colors,
                    layout = layout
                )
            }
        }

        // 5. New habit FAB
        AnimatedVisibility(
            visible = true,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(tween(220)),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = layout.bottomNavHeight + 24.dp, end = 20.dp)
        ) {
            NewHabitFab(
                onClick = {},
                colors = colors
            )
        }

        // 6. Floating nav bar
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            FloatingNavBar(
                selectedTab = NavTab.HOME,
                onTabSelected = { tab ->
                    when (tab) {
                        NavTab.HISTORY -> onOpenHistory()
                        NavTab.PROGRAMS -> onOpenPrograms()
                        NavTab.PROFILE -> { /* profile handled by App */ }
                        NavTab.HOME -> {}
                    }
                }
            )
        }
    }
}

/**
 * Compact habit row per AGENTS.md section 4.3.
 */
@Composable
private fun HabitRow(
    entry: HabitDayEntry,
    isDone: Boolean,
    onToggle: () -> Unit,
    colors: VirtueColors,
    layout: VirtueLayoutMetrics,
    spacing: VirtueSpacing
) {
    val habit = entry.habit
    val streak = entry.currentStreak

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .padding(vertical = 4.dp)
            .clickable(
                onClick = onToggle,
                role = androidx.compose.ui.semantics.Role.Button
            )
            .semantics {
                contentDescription = "${habit.title}, ${if (isDone) "completed" else "not completed yet"}, double tap to mark done"
            },
        shape = RoundedCornerShape(24.dp),
        elevation = 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.accent.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.FitnessCenter,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                val textStyle = if (isDone) {
                    scaledVirtueTypography(VirtueTypography, layout.typographyScale).titleMedium.copy(
                        color = colors.textPrimary.copy(alpha = 0.55f),
                        textDecoration = TextDecoration.LineThrough
                    )
                } else {
                    scaledVirtueTypography(VirtueTypography, layout.typographyScale).titleMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None)) {
                            append(habit.title)
                        }
                    },
                    style = textStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (streak >= 3) {
                    StreakBadgeComponent(
                        streakDays = streak,
                        colors = colors
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isDone) colors.success else colors.card, CircleShape)
                    .border(if (isDone) BorderStroke(0.dp, Color.Transparent) else BorderStroke(1.dp, colors.cardBorder), CircleShape)
                    .clickable(onClick = onToggle)
            ) {
                if (isDone) {
                    Icon(
                        imageVector = Icons.Filled.Done,
                        contentDescription = "Done",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

/**
 * StreakBadge component using new theme colors.
 */
@Composable
private fun StreakBadgeComponent(
    streakDays: Int,
    colors: VirtueColors
) {
    if (streakDays < 3) return
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(colors.accent.copy(alpha = 0.18f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${streakDays}d streak",
            fontFamily = CleanSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = colors.accent
        )
    }
}

/**
 * Empty state.
 */
@Composable
private fun EmptyState() {
    val colors = LocalVirtueColors.current
    val layout = LocalVirtueLayout.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = LocalVirtueSpacing.current.screenHorizontalPadding)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "No habits yet",
                tint = colors.textMuted,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Add your first habit",
                style = scaledVirtueTypography(VirtueTypography, layout.typographyScale).headlineSmall,
                color = colors.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Start building small promises to yourself",
                style = scaledVirtueTypography(VirtueTypography, layout.typographyScale).bodyMedium,
                color = colors.textMuted
            )
            Spacer(modifier = Modifier.height(24.dp))
            PrimaryButton(
                text = "New habit",
                onClick = {},
                modifier = Modifier.widthIn(200.dp, 320.dp)
            )
        }
    }
}

/**
 * Docked plan card - 60dp tall, just above nav bar.
 */
@Composable
private fun DockedPlanCard(
    onClick: () -> Unit,
    colors: VirtueColors,
    layout: VirtueLayoutMetrics
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProgressRing(
                progress = 0.5f,
                size = 32.dp,
                strokeWidth = 4.dp,
                progressColor = colors.accent,
                content = {
                    Text(
                        text = "50%",
                        style = scaledVirtueTypography(VirtueTypography, layout.typographyScale).bodySmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textPrimary
                    )
                }
            )
            Column {
                Text(
                    text = "Personal Development",
                    style = scaledVirtueTypography(VirtueTypography, layout.typographyScale).titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    maxLines = 1
                )
                Text(
                    text = "Day 3 · 50% complete",
                    style = scaledVirtueTypography(VirtueTypography, layout.typographyScale).bodySmall,
                    color = colors.textMuted,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "Open plan",
                    tint = colors.textMuted,
                    modifier = Modifier.clickable(onClick = onClick)
                )
        }
    }
}

/**
 * New habit extended FAB - 52dp, primary colors, plus icon + "New habit" label.
 */
@Composable
private fun NewHabitFab(
    onClick: () -> Unit,
    colors: VirtueColors
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(colors.primaryButton, RoundedCornerShape(50))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                tint = colors.onPrimaryButton,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = "New habit",
                fontFamily = CleanSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = colors.onPrimaryButton
            )
        }
    }
}

private fun java.time.LocalDate.formatLocalized(): String {
    val month = java.time.Month.of(this.monthValue).getDisplayName(TextStyle.SHORT, Locale.getDefault())
    return "Today, $month ${this.dayOfMonth}"
}
