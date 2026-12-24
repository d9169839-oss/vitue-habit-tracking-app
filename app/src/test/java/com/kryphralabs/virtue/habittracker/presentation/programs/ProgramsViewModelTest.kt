package com.kryphralabs.virtue.habittracker.presentation.programs

import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramActivityStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCategory
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramEnrollment
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramEquipment
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramExperience
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramPreferences
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramProgress
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramStatus
import com.kryphralabs.virtue.habittracker.domain.repository.ProgramRepository
import com.kryphralabs.virtue.habittracker.domain.usecase.program.DeleteProgramUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.program.ReplanProgramUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.program.SetProgramActivityStatusUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.program.SetProgramStatusUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.program.StartProgramUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProgramsViewModelTest {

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
    fun initialLoadingClearsOnlyAfterFirstRepositoryEmission() = runTest(testDispatcher) {
        val repo = FakeProgramRepository()
        val vm = buildViewModel(repo)
        val job = backgroundScope.launch { vm.uiState.collect {} }

        advanceUntilIdle()
        assertTrue(vm.uiState.value.isInitialLoading)

        val progress = sampleProgress("enr-1")
        repo.programsFlow.emit(listOf(progress))
        advanceUntilIdle()

        assertFalse(vm.uiState.value.isInitialLoading)
        assertEquals(listOf(progress), vm.uiState.value.programs)
        job.cancel()
    }

    @Test
    fun selectCategoryUpdatesUiStateAndSupportsResetToAll() = runTest(testDispatcher) {
        val repo = FakeProgramRepository()
        val vm = buildViewModel(repo)
        val job = backgroundScope.launch { vm.uiState.collect {} }
        repo.programsFlow.emit(emptyList())
        advanceUntilIdle()

        vm.selectCategory(ProgramCategory.PERSONAL_DEVELOPMENT)
        advanceUntilIdle()
        assertEquals(ProgramCategory.PERSONAL_DEVELOPMENT, vm.uiState.value.selectedCategory)

        vm.selectCategory(null)
        advanceUntilIdle()
        assertNull(vm.uiState.value.selectedCategory)
        job.cancel()
    }

    @Test
    fun startProgramSucceedsForValidCatalogTemplateAndSurfacesErrorsForUnknownTemplate() = runTest(testDispatcher) {
        val repo = FakeProgramRepository()
        val vm = buildViewModel(repo)
        val job = backgroundScope.launch { vm.uiState.collect {} }
        repo.programsFlow.emit(emptyList())
        advanceUntilIdle()

        val validTemplateId = ProgramCatalog.all.first().id
        val prefs = ProgramPreferences(
            availableMinutesPerDay = 30,
            availableDaysPerWeek = 5,
            experience = ProgramExperience.BEGINNER,
            equipment = ProgramEquipment.NONE
        )

        vm.startProgram(validTemplateId, 20_000L, prefs)
        advanceUntilIdle()
        assertEquals(listOf(validTemplateId), repo.startedTemplates)
        assertNull(vm.uiState.value.message)
        assertFalse(vm.uiState.value.isStarting)

        vm.startProgram("non-existent-template-id", 20_000L, prefs)
        advanceUntilIdle()
        assertEquals("This program is not available.", vm.uiState.value.message)
        assertFalse(vm.uiState.value.isStarting)

        vm.clearMessage()
        advanceUntilIdle()
        assertNull(vm.uiState.value.message)
        job.cancel()
    }

    @Test
    fun repositoryFailuresProduceUserFacingMessagesAcrossMutations() = runTest(testDispatcher) {
        val repo = FakeProgramRepository(failAllMutations = true)
        val vm = buildViewModel(repo)
        val job = backgroundScope.launch { vm.uiState.collect {} }
        repo.programsFlow.emit(emptyList())
        advanceUntilIdle()

        vm.setActivityStatus("act-1", ProgramActivityStatus.COMPLETED)
        advanceUntilIdle()
        assertEquals("Progress was not saved. Please try again.", vm.uiState.value.message)

        vm.setEnrollmentStatus("enr-1", ProgramStatus.PAUSED)
        advanceUntilIdle()
        assertEquals("Could not update the program status.", vm.uiState.value.message)

        vm.deleteEnrollment("enr-1")
        advanceUntilIdle()
        assertEquals("Could not remove this program.", vm.uiState.value.message)

        vm.replanProgram("enr-1", ProgramPreferences())
        advanceUntilIdle()
        assertEquals("Mutation failed", vm.uiState.value.message)
        assertFalse(vm.uiState.value.isStarting)
        job.cancel()
    }

    private fun buildViewModel(repo: ProgramRepository) = ProgramsViewModel(
        repository = repo,
        startProgramUseCase = StartProgramUseCase(repo),
        setActivityStatusUseCase = SetProgramActivityStatusUseCase(repo),
        setProgramStatusUseCase = SetProgramStatusUseCase(repo),
        deleteProgramUseCase = DeleteProgramUseCase(repo),
        replanProgramUseCase = ReplanProgramUseCase(repo)
    )

    private fun sampleProgress(id: String = "enr-1") = ProgramProgress(
        enrollment = ProgramEnrollment(
            id = id,
            templateId = ProgramCatalog.all.first().id,
            templateVersion = 1,
            titleSnapshot = ProgramCatalog.all.first().title,
            category = ProgramCatalog.all.first().category,
            durationDays = 30,
            startEpochDay = 20_000L,
            status = ProgramStatus.ACTIVE,
            preferences = ProgramPreferences(),
            isPremium = false,
            createdAtMillis = 1L,
            updatedAtMillis = 1L
        ),
        activities = emptyList()
    )

    private class FakeProgramRepository(
        private val failAllMutations: Boolean = false
    ) : ProgramRepository {
        val programsFlow = MutableSharedFlow<List<ProgramProgress>>(replay = 1)
        val startedTemplates = mutableListOf<String>()

        override fun observePrograms(): Flow<List<ProgramProgress>> = programsFlow

        override suspend fun startProgram(
            templateId: String,
            startEpochDay: Long,
            preferences: ProgramPreferences
        ): String {
            if (failAllMutations) error("Mutation failed")
            startedTemplates += templateId
            return "enr-$templateId"
        }

        override suspend fun setActivityStatus(activityId: String, status: ProgramActivityStatus) {
            if (failAllMutations) error("Mutation failed")
        }

        override suspend fun setEnrollmentStatus(enrollmentId: String, status: ProgramStatus) {
            if (failAllMutations) error("Mutation failed")
        }

        override suspend fun replanProgram(enrollmentId: String, preferences: ProgramPreferences) {
            if (failAllMutations) error("Mutation failed")
        }

        override suspend fun deleteEnrollment(enrollmentId: String) {
            if (failAllMutations) error("Mutation failed")
        }
    }
}
