package com.kryphralabs.virtue.habittracker.presentation.home

import com.kryphralabs.virtue.habittracker.domain.model.Habit
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayEntry
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayStatus
import com.kryphralabs.virtue.habittracker.domain.repository.HabitRepository
import com.kryphralabs.virtue.habittracker.domain.usecase.ArchiveHabitUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.ClearHabitCheckInUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.CreateHabitUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.ObserveHabitsForDayUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.SetHabitCompletionUseCase
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.time.Duration.Companion.seconds
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun staysInLoadingSkeletonStateUntilFirstRepositoryEmissionNeverFlashesEmpty() = runTest(testDispatcher) {
        val emissionsByDay = mutableMapOf<Long, MutableSharedFlow<List<HabitDayEntry>>>()
        val fakeRepo = FakeHabitRepository { epochDay ->
            emissionsByDay.getOrPut(epochDay) { MutableSharedFlow(replay = 0) }
        }
        val vm = buildViewModel(fakeRepo)

        val observedStates = mutableListOf<HomeHabitsState>()
        val collectJob = backgroundScope.launch {
            vm.habitsState.collect { observedStates += it }
        }

        // Wait well past the old 2.5s timeout while repository has not emitted yet.
        advanceTimeBy(5.seconds)

        assertTrue("Expected loading skeleton while awaiting initial habits", vm.habitsState.value.isLoading)
        assertFalse(vm.habitsState.value.hasLoadedInitialData)
        assertTrue(vm.habitsState.value.habits.isEmpty())
        assertTrue(
            "Should never emit isLoading=false with emptyList() before repository emits",
            observedStates.none { !it.isLoading && it.habits.isEmpty() }
        )

        val today = LocalDate.now().toEpochDay()
        val activeHabit = HabitDayEntry(
            habit = Habit(
                id = "h-1",
                title = "Morning Sunlight",
                description = "10 minutes outdoors",
                createdEpochDay = today,
                inactiveFromEpochDay = null
            ),
            status = HabitDayStatus.UNRECORDED,
            currentStreak = 3,
            isActiveOnDate = true
        )

        emissionsByDay[today]!!.emit(listOf(activeHabit))
        advanceUntilIdle()

        assertFalse(vm.habitsState.value.isLoading)
        assertTrue(vm.habitsState.value.hasLoadedInitialData)
        assertEquals(listOf(activeHabit), vm.habitsState.value.habits)
        assertTrue(
            "Must transition atomically from loading skeleton to populated list without empty flash",
            observedStates.none { !it.isLoading && it.habits.isEmpty() }
        )

        collectJob.cancel()
    }

    @Test
    fun emitsEmptyStateOnlyAfterRepositoryConfirmsZeroHabits() = runTest(testDispatcher) {
        val today = LocalDate.now().toEpochDay()
        val todayFlow = MutableSharedFlow<List<HabitDayEntry>>(replay = 0)
        val fakeRepo = FakeHabitRepository { todayFlow }
        val vm = buildViewModel(fakeRepo)

        advanceUntilIdle()
        assertTrue(vm.habitsState.value.isLoading)

        todayFlow.emit(emptyList())
        advanceUntilIdle()

        assertFalse(vm.habitsState.value.isLoading)
        assertTrue(vm.habitsState.value.hasLoadedInitialData)
        assertTrue(vm.habitsState.value.habits.isEmpty())
        assertEquals(today, vm.selectedDate.value.toEpochDay())
    }

    @Test
    fun switchingDateShowsLoadingUntilNewDateEmits() = runTest(testDispatcher) {
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)
        val emissionsByDay = mutableMapOf<Long, MutableSharedFlow<List<HabitDayEntry>>>()
        val fakeRepo = FakeHabitRepository { epochDay ->
            emissionsByDay.getOrPut(epochDay) { MutableSharedFlow(replay = 0) }
        }
        val vm = buildViewModel(fakeRepo)
        advanceUntilIdle()

        val habit = HabitDayEntry(
            habit = Habit("h-1", "Hydrate", "", yesterday.toEpochDay(), inactiveFromEpochDay = null),
            status = HabitDayStatus.COMPLETED,
            currentStreak = 1,
            isActiveOnDate = true
        )

        emissionsByDay[today.toEpochDay()]!!.emit(listOf(habit))
        advanceUntilIdle()
        assertFalse(vm.habitsState.value.isLoading)
        assertEquals(1, vm.habitsState.value.habits.size)

        vm.previousDay()
        advanceUntilIdle()

        assertTrue("Switching date must re-enter loading skeleton until new day emits", vm.habitsState.value.isLoading)
        assertTrue(vm.habitsState.value.hasLoadedInitialData)

        emissionsByDay[yesterday.toEpochDay()]!!.emit(listOf(habit))
        advanceUntilIdle()

        assertFalse(vm.habitsState.value.isLoading)
        assertEquals(1, vm.habitsState.value.habits.size)
    }

    private fun buildViewModel(repository: HabitRepository): HomeViewModel {
        return HomeViewModel(
            observeHabitsForDay = ObserveHabitsForDayUseCase(repository),
            createHabit = CreateHabitUseCase(repository),
            setHabitCompletion = SetHabitCompletionUseCase(repository),
            archiveHabitUseCase = ArchiveHabitUseCase(repository),
            clearHabitCheckInUseCase = ClearHabitCheckInUseCase(repository),
            habitRepository = repository,
            onScheduleNextReminder = {}
        )
    }

    private class FakeHabitRepository(
        private val observeDayProvider: (Long) -> Flow<List<HabitDayEntry>>
    ) : HabitRepository {
        override fun observeHabitsForDay(epochDay: Long): Flow<List<HabitDayEntry>> =
            observeDayProvider(epochDay)

        override fun observeHistoryForDay(epochDay: Long): Flow<List<HabitDayEntry>> =
            flowOf(emptyList())

        override fun observeHistoryForRange(
            startEpochDay: Long,
            endEpochDay: Long
        ): Flow<Map<Long, List<HabitDayEntry>>> = flowOf(emptyMap())

        override suspend fun createHabit(title: String, description: String, createdEpochDay: Long) {}
        override suspend fun updateHabit(habitId: String, title: String, description: String) {}
        override suspend fun setCompletion(habitId: String, epochDay: Long, completed: Boolean) {}
        override suspend fun clearCompletion(habitId: String, epochDay: Long) {}
        override suspend fun archiveHabit(habitId: String, inactiveFromEpochDay: Long) {}
        override suspend fun unarchiveHabit(habitId: String) {}
        override suspend fun reactivateHabitFreshStart(habitId: String, newCreatedEpochDay: Long) {}
    }
}
