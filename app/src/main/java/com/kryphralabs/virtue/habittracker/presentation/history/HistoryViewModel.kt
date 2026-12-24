package com.kryphralabs.virtue.habittracker.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayEntry
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayStatus
import com.kryphralabs.virtue.habittracker.domain.usecase.ObserveHabitHistoryForDayUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HistoryRange {
    SEVEN_DAYS,
    THIRTY_DAYS,
    NINETY_DAYS,
    ALL_TIME,
    SPECIFIC_DATE
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val observeHistoryForDay: ObserveHabitHistoryForDayUseCase,
    private val habitRepository: com.kryphralabs.virtue.habittracker.domain.repository.HabitRepository
) : ViewModel() {

    private val _selectedRange = MutableStateFlow(HistoryRange.SEVEN_DAYS)
    val selectedRange = _selectedRange.asStateFlow()

    private val _customDate = MutableStateFlow<LocalDate?>(null)
    val customDate = _customDate.asStateFlow()

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()
    private val _isWeeklyProgressLoading = MutableStateFlow(true)
    val isWeeklyProgressLoading = _isWeeklyProgressLoading.asStateFlow()
    val selectedDate = _selectedDate.asStateFlow()

    private val _selectedChartDay = MutableStateFlow(LocalDate.now())
    val selectedChartDay = _selectedChartDay.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val entries = selectedDate
        .flatMapLatest { observeHistoryForDay(it.toEpochDay()) }
        .onEach { _isLoading.value = false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /**
     * A Monday-to-Sunday series derived from persisted habit history using a single Room range query.
     * Every calendar day is represented, and the percentage uses all habits active that day as its denominator.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val weeklyProgress = selectedDate
        .map { selected ->
            val weekStart = selected.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            weekStart to weekStart.plusDays(6)
        }
        .distinctUntilChanged()
        .flatMapLatest { (weekStart, weekEnd) ->
            val dates = (0..6).map { weekStart.plusDays(it.toLong()) }
            habitRepository.observeHistoryForRange(weekStart.toEpochDay(), weekEnd.toEpochDay())
                .map { entriesByDay ->
                    dates.map { day ->
                        val dayEntries = entriesByDay[day.toEpochDay()].orEmpty()
                        val active = dayEntries.filter { it.isActiveOnDate }
                        val completed = active.count { it.status == HabitDayStatus.COMPLETED }
                        val notCompleted = active.count { it.status == HabitDayStatus.NOT_COMPLETED }
                        val unrecorded = active.count { it.status == HabitDayStatus.UNRECORDED }
                        DailyProgressPoint(
                            date = day,
                            completedCount = completed,
                            notCompletedCount = notCompleted,
                            unrecordedCount = unrecorded,
                            completionRatePercent = if (active.isEmpty()) 0 else completed * 100 / active.size,
                            totalActiveHabits = active.size
                        )
                    }
                }
        }
        .onEach { _isWeeklyProgressLoading.value = false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /**
     * 12-week Monday-aligned consistency heatmap (84 calendar days ending on this week's Sunday)
     * powered by a single Room range subscription.
     */
    val heatmapDays = run {
        val today = LocalDate.now()
        val thisWeekMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val startMonday = thisWeekMonday.minusWeeks(11)
        val endSunday = thisWeekMonday.plusDays(6)
        val totalDays = java.time.temporal.ChronoUnit.DAYS.between(startMonday, endSunday).toInt() + 1
        val allDates = (0 until totalDays).map { startMonday.plusDays(it.toLong()) }
        habitRepository.observeHistoryForRange(startMonday.toEpochDay(), today.toEpochDay())
            .map { entriesByDay ->
                allDates.map { day ->
                    if (day.isAfter(today)) {
                        HeatmapDayCell(
                            date = day,
                            completedCount = 0,
                            totalActiveCount = 0,
                            completionRatePercent = 0,
                            intensityLevel = 0,
                            isFuture = true
                        )
                    } else {
                        val active = entriesByDay[day.toEpochDay()].orEmpty().filter { it.isActiveOnDate }
                        val completed = active.count { it.status == HabitDayStatus.COMPLETED }
                        val rate = if (active.isEmpty()) 0 else (completed * 100) / active.size
                        val level = when {
                            completed == 0 || active.isEmpty() -> 0
                            rate >= 100 -> 4
                            rate >= 70 -> 3
                            rate >= 40 -> 2
                            else -> 1
                        }
                        HeatmapDayCell(
                            date = day,
                            completedCount = completed,
                            totalActiveCount = active.size,
                            completionRatePercent = rate,
                            intensityLevel = level,
                            isFuture = false
                        )
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    }

    /**
     * Multi-day range summary statistics calculated from a single Room range subscription
     * instead of combining up to 180 per-day streams.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val rangeSummary = combine(selectedRange, customDate, selectedDate) { range, custom, currentSelected ->
        val today = LocalDate.now()
        when (range) {
            HistoryRange.SEVEN_DAYS -> today.minusDays(6) to today
            HistoryRange.THIRTY_DAYS -> today.minusDays(29) to today
            HistoryRange.NINETY_DAYS -> today.minusDays(89) to today
            HistoryRange.ALL_TIME -> today.minusDays(179) to today
            HistoryRange.SPECIFIC_DATE -> {
                val target = custom ?: currentSelected
                target to target
            }
        }
    }.distinctUntilChanged().flatMapLatest { (startDate, endDate) ->
        val startEpochDay = startDate.toEpochDay()
        val endEpochDay = endDate.toEpochDay()
        habitRepository.observeHistoryForRange(startEpochDay, endEpochDay).map { entriesByDay ->
            var totalCompleted = 0
            var totalMissed = 0
            var totalUnrecorded = 0

            val habitStats = mutableMapOf<String, Pair<Int, Int>>()
            val habitDetails = mutableMapOf<String, HabitDayEntry>()

            for (epochDay in startEpochDay..endEpochDay) {
                val dayEntries = entriesByDay[epochDay].orEmpty()
                dayEntries.forEach { entry ->
                    val habitId = entry.habit.id
                    habitDetails[habitId] = entry

                    if (entry.isActiveOnDate) {
                        val current = habitStats.getOrDefault(habitId, Pair(0, 0))
                        val isCompleted = entry.status == HabitDayStatus.COMPLETED
                        habitStats[habitId] = Pair(
                            current.first + (if (isCompleted) 1 else 0),
                            current.second + 1
                        )
                        when (entry.status) {
                            HabitDayStatus.COMPLETED -> totalCompleted++
                            HabitDayStatus.NOT_COMPLETED -> totalMissed++
                            HabitDayStatus.UNRECORDED -> totalUnrecorded++
                        }
                    } else if (entry.status == HabitDayStatus.COMPLETED || entry.status == HabitDayStatus.NOT_COMPLETED) {
                        val current = habitStats.getOrDefault(habitId, Pair(0, 0))
                        val isCompleted = entry.status == HabitDayStatus.COMPLETED
                        habitStats[habitId] = Pair(
                            current.first + (if (isCompleted) 1 else 0),
                            current.second + 1
                        )
                        if (isCompleted) totalCompleted++ else totalMissed++
                    }
                }
            }

            val recordedTotal = totalCompleted + totalMissed
            val overallPercentage = if (recordedTotal == 0) 0 else (totalCompleted * 100) / recordedTotal

            RangeSummaryData(
                completedCount = totalCompleted,
                missedCount = totalMissed,
                unrecordedCount = totalUnrecorded,
                overallPercentage = overallPercentage,
                totalRecordedDays = recordedTotal,
                habitPerformanceList = habitDetails.values.map { entry ->
                    val (completed, total) = habitStats[entry.habit.id] ?: Pair(0, 0)
                    val percent = if (total == 0) 0 else (completed * 100) / total
                    HabitPerformanceItem(
                        entry = entry,
                        completedDays = completed,
                        totalDays = total,
                        completionPercentage = percent
                    )
                }.sortedByDescending { it.completionPercentage }
            )
        }
    }
    .onEach { _isLoading.value = false }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RangeSummaryData())

    init {
        // Resolve initial loading flags once, then release so WhileSubscribed(5_000) stops Room queries when off-tab.
        viewModelScope.launch {
            rangeSummary.first()
            _isLoading.value = false
        }
        viewModelScope.launch {
            weeklyProgress.first()
            _isWeeklyProgressLoading.value = false
        }
    }

    fun selectRange(range: HistoryRange) {
        _selectedRange.value = range
        if (range != HistoryRange.SPECIFIC_DATE) {
            _customDate.value = null
        }
    }

    fun selectCustomDate(date: LocalDate) {
        val validDate = if (date.isAfter(LocalDate.now())) LocalDate.now() else date
        _customDate.value = validDate
        _selectedDate.value = validDate
        _selectedChartDay.value = validDate
        _selectedRange.value = HistoryRange.SPECIFIC_DATE
    }

    fun selectChartDay(date: LocalDate) {
        _selectedChartDay.value = date
        if (_selectedRange.value == HistoryRange.SPECIFIC_DATE) {
            _selectedDate.value = date
        } else {
            val safeDate = if (date.isAfter(LocalDate.now())) LocalDate.now() else date
            val currentWeekStart = _selectedDate.value.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val targetWeekStart = safeDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            if (currentWeekStart != targetWeekStart) {
                _isWeeklyProgressLoading.value = true
            }
            _selectedDate.value = safeDate
        }
    }

    fun selectDate(date: LocalDate) {
        // History is a snapshot of the past or today; future dates have no habit history yet.
        val safeDate = if (date.isAfter(LocalDate.now())) LocalDate.now() else date
        if (safeDate != _selectedDate.value) {
            val currentWeekStart = _selectedDate.value.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val targetWeekStart = safeDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            if (_selectedRange.value == HistoryRange.SPECIFIC_DATE) {
                _isLoading.value = true
            }
            if (currentWeekStart != targetWeekStart) {
                _isWeeklyProgressLoading.value = true
            }
            _selectedDate.value = safeDate
        }
    }

    fun previousDay() {
        selectDate(_selectedDate.value.minusDays(1))
    }

    fun nextDay() {
        val current = _selectedDate.value
        if (current.isBefore(LocalDate.now())) {
            selectDate(current.plusDays(1))
        }
    }

    fun goToToday() {
        selectDate(LocalDate.now())
        _selectedChartDay.value = LocalDate.now()
    }

    /** Move through complete Monday-to-Sunday weeks; users cannot land on arbitrary dates. */
    fun previousWeek() {
        // Keep the daily snapshot on the same weekday while the chart moves by a full week.
        val next = _selectedDate.value.minusWeeks(1)
        selectDate(next)
        _selectedChartDay.value = next
    }

    fun nextWeek() {
        val current = _selectedDate.value
        val currentWeekStart = current.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val thisWeekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        if (currentWeekStart.isBefore(thisWeekStart)) {
            val next = minOf(LocalDate.now(), current.plusWeeks(1))
            selectDate(next)
            _selectedChartDay.value = next
        }
    }

    fun goToCurrentWeek() {
        val now = LocalDate.now()
        selectDate(now)
        _selectedChartDay.value = now
    }

    fun canMoveToNextWeek(): Boolean {
        val selectedWeekStart = _selectedDate.value.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val thisWeekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return selectedWeekStart.isBefore(thisWeekStart)
    }

    fun reactivateHabitResume(habitId: String) {
        viewModelScope.launch {
            habitRepository.unarchiveHabit(habitId)
        }
    }

    fun reactivateHabitFreshStart(habitId: String) {
        viewModelScope.launch {
            habitRepository.reactivateHabitFreshStart(habitId, LocalDate.now().toEpochDay())
        }
    }
}

data class DailyProgressPoint(
    val date: LocalDate,
    val completedCount: Int,
    val notCompletedCount: Int,
    val unrecordedCount: Int,
    val completionRatePercent: Int,
    val totalActiveHabits: Int = 0
)

data class RangeSummaryData(
    val completedCount: Int = 0,
    val missedCount: Int = 0,
    val unrecordedCount: Int = 0,
    val overallPercentage: Int = 0,
    val totalRecordedDays: Int = 0,
    val habitPerformanceList: List<HabitPerformanceItem> = emptyList()
)

data class HabitPerformanceItem(
    val entry: HabitDayEntry,
    val completedDays: Int,
    val totalDays: Int,
    val completionPercentage: Int
)

data class HeatmapDayCell(
    val date: LocalDate,
    val completedCount: Int,
    val totalActiveCount: Int,
    val completionRatePercent: Int,
    val intensityLevel: Int,
    val isFuture: Boolean = false
)
