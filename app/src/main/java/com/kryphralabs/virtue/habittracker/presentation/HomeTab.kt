package com.kryphralabs.virtue.habittracker.presentation

import com.kryphralabs.virtue.habittracker.presentation.programs.todaySessions
import com.kryphralabs.virtue.habittracker.presentation.programs.session
import com.kryphralabs.virtue.habittracker.presentation.programs.isDoneToday
import com.kryphralabs.virtue.habittracker.presentation.components.GlassIconButton
import androidx.compose.runtime.derivedStateOf
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayEntry
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramProgress
import com.kryphralabs.virtue.habittracker.presentation.components.FilterChip
import com.kryphralabs.virtue.habittracker.presentation.components.IconTile
import com.kryphralabs.virtue.habittracker.presentation.components.Overline
import com.kryphralabs.virtue.habittracker.presentation.components.PrimaryButton
import com.kryphralabs.virtue.habittracker.presentation.components.ProgressBarThin
import com.kryphralabs.virtue.habittracker.presentation.components.ProgressRing
import com.kryphralabs.virtue.habittracker.presentation.components.UndoSnackbar
import com.kryphralabs.virtue.habittracker.presentation.components.bleedHorizontally
import com.kryphralabs.virtue.habittracker.presentation.components.floatingNavBarClearance
import com.kryphralabs.virtue.habittracker.presentation.home.HabitDetailSheet
import com.kryphralabs.virtue.habittracker.presentation.home.HabitDraft
import com.kryphralabs.virtue.habittracker.presentation.home.HabitEditorSheet
import com.kryphralabs.virtue.habittracker.presentation.home.EXPAND_MILLIS
import com.kryphralabs.virtue.habittracker.presentation.home.HabitRow
import com.kryphralabs.virtue.habittracker.presentation.home.HabitRowActions
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlock
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlockPreferences
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlockSnapshot
import com.kryphralabs.virtue.habittracker.presentation.home.HomeHabitsState
import com.kryphralabs.virtue.habittracker.presentation.home.HomeViewModel
import com.kryphralabs.virtue.habittracker.presentation.home.WeekStrip
import com.kryphralabs.virtue.habittracker.presentation.programs.currentDay
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.floatingGlass
import com.kryphralabs.virtue.habittracker.presentation.theme.softShadow
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val UNDO_VISIBLE_MILLIS = 5_000L
private const val FILTER_CHIPS_MIN_HABITS = 8

/** A change on Home that can be taken back. [id] restarts the timer when two changes read the same. */
private data class UndoNotice(val id: Long, val message: String, val undo: () -> Unit)

@Composable
fun HomeTab(
    modifier: Modifier = Modifier,
    vm: HomeViewModel,
    userDisplayName: String,
    activePlans: List<ProgramProgress>,
    isFirstVisit: Boolean = false,
    onFirstVisitDone: () -> Unit = {},
    onOpenActiveProgram: (enrollmentId: String) -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val accessibility = LocalAccessibilityManager.current
    val habitsState by vm.habitsState.collectAsStateWithLifecycle()
    val selectedDate by vm.selectedDate.collectAsStateWithLifecycle()
    val timeBlocks by HabitTimeBlockPreferences.snapshot.collectAsStateWithLifecycle()

    var today by remember { mutableStateOf(LocalDate.now()) }
    LifecycleResumeEffect(Unit) {
        // Roll over at midnight for people who were looking at today, not at an older day.
        val now = LocalDate.now()
        if (now != today) {
            if (vm.selectedDate.value == today) vm.selectDate(now)
            today = now
        }
        onPauseOrDispose { }
    }

    var editorDraft by remember { mutableStateOf<HabitDraft?>(null) }
    var detailEntry by remember { mutableStateOf<HabitDayEntry?>(null) }
    var notice by remember { mutableStateOf<UndoNotice?>(null) }
    LaunchedEffect(notice) {
        if (notice != null) {
            // Longer for people who asked Android for more time to act on messages.
            delay(
                accessibility?.calculateRecommendedTimeoutMillis(UNDO_VISIBLE_MILLIS, containsText = true, containsControls = true)
                    ?: UNDO_VISIBLE_MILLIS
            )
            notice = null
        }
    }

    val markedDone = stringResource(R.string.home_marked_done)
    val markedRest = stringResource(R.string.home_marked_rest)
    val archived = stringResource(R.string.home_archived)

    fun restore(entry: HabitDayEntry) {
        when (entry.status) {
            HabitDayStatus.COMPLETED -> vm.toggleCompletion(entry.copy(status = HabitDayStatus.UNRECORDED))
            HabitDayStatus.NOT_COMPLETED -> vm.markNotCompleted(entry)
            HabitDayStatus.UNRECORDED -> vm.clearCompletion(entry)
        }
    }

    fun show(message: String, undo: () -> Unit) {
        notice = UndoNotice(System.nanoTime(), message) { undo(); notice = null }
    }

    // Leaves the day open again. Recording it as missed is what "rest day" is for.
    fun clear(entry: HabitDayEntry) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        vm.clearCompletion(entry)
        notice = null
    }

    fun toggle(entry: HabitDayEntry) {
        if (entry.status == HabitDayStatus.COMPLETED) {
            clear(entry)
        } else {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            vm.toggleCompletion(entry)
            if (isFirstVisit) onFirstVisitDone()
            show(markedDone) { restore(entry) }
        }
    }

    fun rest(entry: HabitDayEntry) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        vm.markNotCompleted(entry)
        show(markedRest) { restore(entry) }
    }

    fun archive(entry: HabitDayEntry) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        vm.archiveHabit(entry)
        show(archived) { vm.unarchiveHabit(entry.habit.id) }
    }

    HomeContent(
        modifier = modifier,
        state = habitsState,
        selectedDate = selectedDate,
        today = today,
        now = LocalTime.now(),
        userDisplayName = userDisplayName,
        timeBlocks = timeBlocks,
        plans = activePlans,
        isFirstVisit = isFirstVisit,
        onFirstVisitDone = onFirstVisitDone,
        undoMessage = notice?.message,
        onUndo = { notice?.undo?.invoke() },
        onSelectDate = vm::selectDate,
        habitActions = { entry ->
            HabitRowActions(
                onToggleDone = { toggle(entry) },
                onRest = { rest(entry) },
                onClear = { clear(entry) },
                onArchive = { archive(entry) },
                onOpenDetails = { detailEntry = entry }
            )
        },
        onAddHabit = { editorDraft = HabitDraft(null, "", "", HabitTimeBlock.ANYTIME) },
        onOpenPlan = onOpenActiveProgram
    )

    detailEntry?.let { entry ->
        HabitDetailSheet(
            entry = entry,
            onDismiss = { detailEntry = null },
            onEdit = {
                detailEntry = null
                editorDraft = HabitDraft(
                    habitId = entry.habit.id,
                    title = entry.habit.title,
                    description = entry.habit.description,
                    timeBlock = timeBlocks.resolve(entry.habit.id, entry.habit.title, entry.habit.description)
                )
            },
            onRest = { detailEntry = null; rest(entry) },
            onArchive = { detailEntry = null; archive(entry) }
        )
    }

    editorDraft?.let { draft ->
        HabitEditorSheet(
            initial = draft,
            onDismiss = { editorDraft = null },
            onSave = { result, onError ->
                val id = result.habitId
                if (id != null) {
                    HabitTimeBlockPreferences.setForHabitId(context, id, result.timeBlock)
                    vm.updateHabit(id, result.title, result.description) { editorDraft = null }
                } else {
                    HabitTimeBlockPreferences.setForTitle(context, result.title, result.timeBlock)
                    vm.addHabit(result.title, result.description, onError = onError) { editorDraft = null }
                }
            }
        )
    }
}

@Composable
internal fun HomeContent(
    state: HomeHabitsState,
    selectedDate: LocalDate,
    today: LocalDate,
    now: LocalTime,
    userDisplayName: String,
    timeBlocks: HabitTimeBlockSnapshot,
    plans: List<ProgramProgress>,
    undoMessage: String?,
    onUndo: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    habitActions: (HabitDayEntry) -> HabitRowActions,
    onAddHabit: () -> Unit,
    onOpenPlan: (String) -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpandedHabitId: String? = null,
    isFirstVisit: Boolean = false,
    onFirstVisitDone: () -> Unit = {}
) {
    val habits = state.habits
    val done = habits.count { it.status == HabitDayStatus.COMPLETED }
    val currentBlock = HabitTimeBlock.currentForTime(now)
    val groups = remember(habits, timeBlocks, currentBlock) {
        // What can be done now comes first: this part of the day, then anytime habits.
        val order = listOf(currentBlock, HabitTimeBlock.ANYTIME) + HabitTimeBlock.orderedForTime(now)
        val byBlock = habits.groupBy { timeBlocks.resolve(it.habit.id, it.habit.title, it.habit.description) }
        order.distinct().mapNotNull { block -> byBlock[block]?.let { block to it } }
    }
    var filter by rememberSaveable { mutableStateOf<HabitTimeBlock?>(null) }
    val showFilters = habits.size >= FILTER_CHIPS_MIN_HABITS
    val shownGroups = groups.filter { !showFilters || filter == null || it.first == filter }

    // One habit shows its options at a time.
    var expandedHabitId by rememberSaveable(selectedDate) { mutableStateOf(initiallyExpandedHabitId) }
    val listState = rememberLazyListState()
    LaunchedEffect(expandedHabitId) {
        val id = expandedHabitId ?: return@LaunchedEffect
        delay(EXPAND_MILLIS.toLong())
        // Lift the card if its options ended up behind the plan card or the navigation bar.
        val layout = listState.layoutInfo
        val item = layout.visibleItemsInfo.firstOrNull { it.key == id } ?: return@LaunchedEffect
        val hidden = item.offset + item.size - (layout.viewportEndOffset - layout.afterContentPadding)
        if (hidden > 0) listState.animateScrollBy(hidden.toFloat())
    }

    // On a long list the floating button would sit on top of the circles, so it moves to the header.
    val isLongList by remember {
        derivedStateOf { listState.canScrollForward || listState.canScrollBackward }
    }
    val clearance = floatingNavBarClearance()
    val dockHeight = 88.dp + if (plans.isEmpty()) 0.dp else 72.dp

    Box(modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = clearance + dockHeight),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "header") {
                HomeHeader(
                    greeting = greeting(now, userDisplayName, allDone = habits.isNotEmpty() && done == habits.size, isFirstVisit),
                    selectedDate = selectedDate,
                    today = today,
                    onSelectDate = onSelectDate,
                    onAddHabit = onAddHabit.takeIf { isLongList && habits.isNotEmpty() }
                )
            }
            if (habits.isNotEmpty()) {
                item(key = "progress") { DayProgress(done, habits.size) }
            }
            if (showFilters) {
                item(key = "filters") {
                    Row(
                        modifier = Modifier
                            .bleedHorizontally(16.dp)
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(stringResource(R.string.home_filter_all), filter == null, { filter = null })
                        groups.forEach { (block, _) ->
                            FilterChip(stringResource(block.label), filter == block, { filter = block })
                        }
                    }
                }
            }
            when {
                state.isLoading -> item(key = "loading") {
                    SectionLoading(message = stringResource(R.string.home_loading))
                }
                habits.isEmpty() -> item(key = "empty") { EmptyHabits(onAddHabit) }
                else -> shownGroups.forEach { (block, entries) ->
                    item(key = "group_${block.storageKey}") {
                        GroupLabel(
                            label = stringResource(block.label),
                            meta = if (block == HabitTimeBlock.ANYTIME) null else stringResource(block.cadenceSubtitle)
                        )
                    }
                    items(entries, key = { it.habit.id }) { entry ->
                        HabitRow(
                            entry = entry,
                            isExpanded = expandedHabitId == entry.habit.id,
                            onExpandedChange = { expandedHabitId = if (it) entry.habit.id else null },
                            actions = habitActions(entry),
                            modifier = Modifier.animateItem()
                        )
                        if (isFirstVisit && entry == shownGroups.first().second.first()) {
                            FirstHabitTip(onFirstVisitDone, Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = clearance + 12.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedVisibility(undoMessage != null, enter = fadeIn(tween(200)), exit = fadeOut(tween(200))) {
                // Keeps the text on screen while it fades out.
                var lastMessage by remember { mutableStateOf(undoMessage.orEmpty()) }
                if (undoMessage != null) lastMessage = undoMessage
                UndoSnackbar(message = lastMessage, onUndo = onUndo)
            }
            AnimatedVisibility(habits.isNotEmpty() && !isLongList, enter = fadeIn(tween(200)), exit = fadeOut(tween(150))) {
                NewHabitButton(onAddHabit)
            }
            if (plans.isNotEmpty()) DockedPlanCard(plans, onOpenPlan)
        }
    }
}

@Composable
private fun greeting(now: LocalTime, fullName: String, allDone: Boolean, isFirstVisit: Boolean): String {
    val name = fullName.trim().substringBefore(' ')
    return when {
        allDone -> stringResource(R.string.home_all_done)
        isFirstVisit -> stringResource(R.string.home_greeting_first, name)
        now.hour in 5..11 -> stringResource(R.string.home_greeting_morning, name)
        now.hour in 12..16 -> stringResource(R.string.home_greeting_afternoon, name)
        else -> stringResource(R.string.home_greeting_evening, name)
    }
}

/** Shown once, under the first habit of a new account. */
@Composable
private fun FirstHabitTip(onClose: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalVirtueColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.primaryButton)
            .padding(start = 16.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.home_tip),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onPrimaryButton,
            modifier = Modifier.weight(1f).padding(vertical = 6.dp)
        )
        TextButton(onClick = onClose, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
            Text(stringResource(R.string.home_tip_close), fontWeight = FontWeight.Bold, color = colors.onPrimaryButton)
        }
    }
}

@Composable
private fun HomeHeader(
    greeting: String,
    selectedDate: LocalDate,
    today: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    onAddHabit: (() -> Unit)?
) {
    val colors = LocalVirtueColors.current
    val locale = Locale.getDefault()
    var expanded by rememberSaveable { mutableStateOf(false) }
    val chevron by animateFloatAsState(if (expanded) 180f else 0f, tween(200), label = "chevron")
    val date = if (selectedDate == today) {
        stringResource(R.string.home_date_today, selectedDate.format(DateTimeFormatter.ofPattern("MMM d", locale)))
    } else {
        selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d", locale))
    }

    Column(Modifier.padding(top = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.home_choose_date)
                    ) { expanded = !expanded }
                    .defaultMinSize(minHeight = 48.dp)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                AnimatedContent(
                    targetState = greeting,
                    transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) },
                    label = "greeting"
                ) {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = date,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                        color = colors.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                    Icon(
                        Icons.Outlined.KeyboardArrowDown,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(22.dp).rotate(chevron)
                    )
                }
            }
            if (selectedDate != today) {
                FilterChip(stringResource(R.string.home_back_to_today), selected = false, onClick = { onSelectDate(today) })
            }
            if (onAddHabit != null) {
                GlassIconButton(Icons.Outlined.Add, stringResource(R.string.home_new_habit), onAddHabit)
            }
            if (PREMIUM_UI_ENABLED) {
                PrimaryButton(
                    text = stringResource(R.string.go_premium),
                    icon = Icons.Outlined.WorkspacePremium,
                    onClick = {}
                )
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(200)) + fadeIn(tween(200)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
        ) {
            WeekStrip(
                selectedDate = selectedDate,
                today = today,
                onSelect = { onSelectDate(it); expanded = false },
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun DayProgress(done: Int, total: Int) {
    val colors = LocalVirtueColors.current
    val percent = done * 100 / total
    Column(
        modifier = Modifier.padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = stringResource(R.string.home_progress, done, total),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Text(
                text = stringResource(R.string.percent, percent),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (done == total) colors.success else colors.accent
            )
        }
        ProgressBarThin(progress = percent / 100f, fillColor = if (done == total) colors.success else colors.accent)
    }
}

@Composable
private fun GroupLabel(label: String, meta: String?) {
    val muted = LocalVirtueColors.current.textMuted
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, top = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Overline(label.uppercase(Locale.getDefault()), Modifier.semantics { heading() }, color = muted)
        if (meta != null) Text(meta, style = MaterialTheme.typography.labelSmall, color = muted)
    }
}

@Composable
private fun EmptyHabits(onAddHabit: () -> Unit) {
    val colors = LocalVirtueColors.current
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconTile(Icons.Outlined.Spa, size = 72.dp)
        Text(
            text = stringResource(R.string.home_empty_title),
            style = MaterialTheme.typography.headlineMedium,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.home_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textMuted,
            textAlign = TextAlign.Center
        )
        PrimaryButton(
            text = stringResource(R.string.home_new_habit),
            icon = Icons.Outlined.Add,
            onClick = onAddHabit,
            minHeight = 52.dp
        )
    }
}

@Composable
private fun NewHabitButton(onClick: () -> Unit) {
    PrimaryButton(
        text = stringResource(R.string.home_new_habit),
        icon = Icons.Outlined.Add,
        onClick = onClick,
        minHeight = 52.dp,
        modifier = Modifier.softShadow(CircleShape)
    )
}

/** What the plan asks for today. The ring already shows how far along it is. */
@Composable
private fun ProgramProgress.todayLine(): String {
    val session = todaySessions.firstOrNull()
    return when {
        isDoneToday -> stringResource(R.string.home_plan_done, currentDay())
        session == null -> stringResource(R.string.home_plan_rest, currentDay())
        currentDay() == 1 -> stringResource(R.string.home_plan_today)
        else -> stringResource(R.string.home_plan_session, session.session(enrollment.templateId).title, session.estimatedMinutes)
    }
}

/** Active plans, one at a time. Swipe or tap the dots for the next one. */
@Composable
private fun DockedPlanCard(plans: List<ProgramProgress>, onOpenPlan: (String) -> Unit) {
    val colors = LocalVirtueColors.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState { plans.size }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .floatingGlass(RoundedCornerShape(22.dp), fill = colors.card)
            .heightIn(min = 60.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            val plan = plans[page]
            val name = plan.enrollment.titleSnapshot
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.home_open_plan, name)
                    ) { onOpenPlan(plan.enrollment.id) }
                    .heightIn(min = 60.dp)
                    .padding(start = 12.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProgressRing(progress = plan.progressPercent / 100f, size = 36.dp, strokeWidth = 4.dp)
                Column(Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = plan.todayLine(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textMuted
                    )
                }
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = colors.accent)
            }
        }
        if (plans.size > 1) {
            val nextLabel = stringResource(R.string.home_next_plan)
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .semantics { contentDescription = nextLabel }
                    .clickable(role = Role.Button) {
                        scope.launch { pagerState.animateScrollToPage((pagerState.currentPage + 1) % plans.size) }
                    }
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
            ) {
                plans.indices.forEach { index ->
                    Box(
                        Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (index == pagerState.currentPage) colors.accent else colors.track)
                    )
                }
            }
        }
    }
}
