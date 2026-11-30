package com.virtue.habittracker.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.virtue.habittracker.domain.model.HabitDayEntry
import com.virtue.habittracker.domain.usecase.ArchiveHabitUseCase
import com.virtue.habittracker.domain.usecase.CreateHabitUseCase
import com.virtue.habittracker.domain.usecase.ObserveHabitsForDayUseCase
import com.virtue.habittracker.domain.usecase.SetHabitCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeHabitsForDay: ObserveHabitsForDayUseCase,
    private val createHabit: CreateHabitUseCase,
    private val setHabitCompletion: SetHabitCompletionUseCase,
    private val archiveHabitUseCase: ArchiveHabitUseCase,
    private val clearHabitCheckInUseCase: com.virtue.habittracker.domain.usecase.ClearHabitCheckInUseCase,
    private val habitRepository: com.virtue.habittracker.domain.repository.HabitRepository,
    private val reminderScheduler: com.virtue.habittracker.reminders.HabitReminderScheduler
) : ViewModel() {
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()
    private val _hasLoadedInitialData = MutableStateFlow(false)
    val hasLoadedInitialData = _hasLoadedInitialData.asStateFlow()
    val selectedDate = _selectedDate.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val habits = selectedDate.flatMapLatest { observeHabitsForDay(it.toEpochDay()) }
        // The first Room emission (including a legitimate empty list) completes loading.
        .onEach {
            _isLoading.value = false
            _hasLoadedInitialData.value = true
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        // Failsafe guarantees the startup overlay never stalls if local/cloud hydration delays.
        viewModelScope.launch {
            kotlinx.coroutines.delay(2_500)
            _isLoading.value = false
            _hasLoadedInitialData.value = true
        }
    }

    fun selectDate(date: LocalDate) {
        val safeDate = if (date.isAfter(LocalDate.now())) LocalDate.now() else date
        if (safeDate != _selectedDate.value) {
            _isLoading.value = true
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
                    reminderScheduler.scheduleNextReminder()
                    onSuccess()
                }
                .onFailure { onError(it.message ?: "Could not create habit.") }
        }
    }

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

    fun toggleCompletion(entry: HabitDayEntry) {
        viewModelScope.launch {
            val completed = entry.status != com.virtue.habittracker.domain.model.HabitDayStatus.COMPLETED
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
