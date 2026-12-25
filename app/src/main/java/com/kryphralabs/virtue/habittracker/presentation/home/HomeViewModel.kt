package com.kryphralabs.virtue.habittracker.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayEntry
import com.kryphralabs.virtue.habittracker.domain.usecase.ArchiveHabitUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.CreateHabitUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.ObserveHabitsForDayUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.SetHabitCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Atomic UI state pairing the active habit list with its loading flag so Compose can never
 * observe `isLoading == false` with an unemitted empty list (preventing empty-state flashes).
 */
data class HomeHabitsState(
    val habits: List<HabitDayEntry> = emptyList(),
    val isLoading: Boolean = true,
    val hasLoadedInitialData: Boolean = false
)

@HiltViewModel
class HomeViewModel internal constructor(
    observeHabitsForDay: ObserveHabitsForDayUseCase,
    private val createHabit: CreateHabitUseCase,
    private val setHabitCompletion: SetHabitCompletionUseCase,
    private val archiveHabitUseCase: ArchiveHabitUseCase,
    private val clearHabitCheckInUseCase: com.kryphralabs.virtue.habittracker.domain.usecase.ClearHabitCheckInUseCase,
    private val habitRepository: com.kryphralabs.virtue.habittracker.domain.repository.HabitRepository,
    private val onScheduleNextReminder: () -> Unit
) : ViewModel() {

    @Inject
    constructor(
        observeHabitsForDay: ObserveHabitsForDayUseCase,
        createHabit: CreateHabitUseCase,
        setHabitCompletion: SetHabitCompletionUseCase,
        archiveHabitUseCase: ArchiveHabitUseCase,
        clearHabitCheckInUseCase: com.kryphralabs.virtue.habittracker.domain.usecase.ClearHabitCheckInUseCase,
        habitRepository: com.kryphralabs.virtue.habittracker.domain.repository.HabitRepository,
        reminderScheduler: com.kryphralabs.virtue.habittracker.reminders.HabitReminderScheduler
    ) : this(
        observeHabitsForDay = observeHabitsForDay,
        createHabit = createHabit,
        setHabitCompletion = setHabitCompletion,
        archiveHabitUseCase = archiveHabitUseCase,
        clearHabitCheckInUseCase = clearHabitCheckInUseCase,
        habitRepository = habitRepository,
        onScheduleNextReminder = reminderScheduler::scheduleNextReminder
    )
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate = _selectedDate.asStateFlow()

    @Volatile
    private var hasLoadedOnce = false

    @OptIn(ExperimentalCoroutinesApi::class)
    val habitsState: StateFlow<HomeHabitsState> = selectedDate.flatMapLatest { date ->
        flow {
            emit(
                HomeHabitsState(
                    habits = emptyList(),
                    isLoading = true,
                    hasLoadedInitialData = hasLoadedOnce
                )
            )
            emitAll(
                observeHabitsForDay(date.toEpochDay()).map { entries ->
                    hasLoadedOnce = true
                    HomeHabitsState(
                        habits = entries,
                        isLoading = false,
                        hasLoadedInitialData = true
                    )
                }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = HomeHabitsState(isLoading = true, hasLoadedInitialData = false)
    )

    fun selectDate(date: LocalDate) {
        val safeDate = if (date.isAfter(LocalDate.now())) LocalDate.now() else date
        if (safeDate != _selectedDate.value) {
            _selectedDate.value = safeDate
        }
    }

    fun previousDay() {
        selectDate(_selectedDate.value.minusDays(1))
    }

    fun nextDay() {
        val current = _selectedDate.value
        if (current.isBefore(LocalDate.now())) selectDate(current.plusDays(1))
    }

    fun addHabit(
        title: String,
        description: String,
        onError: (String) -> Unit,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            createHabit(title, description, LocalDate.now().toEpochDay())
                .onSuccess {
                    onScheduleNextReminder()
                    onSuccess()
                }
                .onFailure { onError(it.message ?: "Could not create habit.") }
        }
    }

    /** Adds a habit starting today. False when it could not be saved. */
    suspend fun addHabitAndWait(title: String): Boolean =
        createHabit(title, "", LocalDate.now().toEpochDay()).onSuccess { onScheduleNextReminder() }.isSuccess

    fun updateHabit(
        habitId: String,
        title: String,
        description: String,
        onSuccess: () -> Unit = {}
    ) {
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        if (cleanTitle.isBlank() || cleanTitle.length > 60 || cleanDesc.length > 240) return
        viewModelScope.launch {
            habitRepository.updateHabit(habitId, cleanTitle, cleanDesc)
            onSuccess()
        }
    }

    fun clearCompletion(entry: HabitDayEntry) {
        viewModelScope.launch { clearHabitCheckInUseCase(entry.habit.id, selectedDate.value.toEpochDay()) }
    }

    fun archiveHabit(entry: HabitDayEntry) {
        viewModelScope.launch { archiveHabitUseCase(entry.habit.id, LocalDate.now().toEpochDay()) }
    }

    fun unarchiveHabit(habitId: String) {
        viewModelScope.launch { habitRepository.unarchiveHabit(habitId) }
    }

    fun toggleCompletion(entry: HabitDayEntry) {
        viewModelScope.launch {
            val completed = entry.status != com.kryphralabs.virtue.habittracker.domain.model.HabitDayStatus.COMPLETED
            setHabitCompletion(entry.habit.id, selectedDate.value.toEpochDay(), completed)
        }
    }

    /** Explicitly record a missed day; this differs from leaving the habit unrecorded. */
    fun markNotCompleted(entry: HabitDayEntry) {
        viewModelScope.launch {
            setHabitCompletion(entry.habit.id, selectedDate.value.toEpochDay(), false)
        }
    }
}
