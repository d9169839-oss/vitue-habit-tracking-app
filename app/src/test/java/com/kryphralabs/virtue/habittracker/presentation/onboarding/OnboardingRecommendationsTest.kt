package com.kryphralabs.virtue.habittracker.presentation.onboarding

import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingRecommendationsTest {

    @Test
    fun everyFocusAreaMapsToAnExistingCatalogProgram() {
        OnboardingFocusArea.entries.forEach { area ->
            val template = ProgramCatalog.find(area.recommendedProgramId)
            assertNotNull(
                "Focus area ${area.name} references unknown program ${area.recommendedProgramId}",
                template
            )
        }
    }

    @Test
    fun singleFocusReturnsFourTailoredRitualsAndPreselectsTwoTinyWins() {
        val habits = OnboardingRecommendations.recommendedStarterHabitsFor(
            listOf(OnboardingFocusArea.BETTER_SLEEP)
        )
        val defaults = OnboardingRecommendations.defaultSelectedHabitTitles(habits)

        assertEquals(4, habits.size)
        assertTrue(habits.all { it.focusArea == OnboardingFocusArea.BETTER_SLEEP })
        assertEquals(2, defaults.size)
        assertEquals(habits.take(2).map { it.title }, defaults)
    }

    @Test
    fun twoFocusAreasInterleaveRitualsWithoutDuplicates() {
        val habits = OnboardingRecommendations.recommendedStarterHabitsFor(
            listOf(OnboardingFocusArea.CALM_MIND, OnboardingFocusArea.LESS_SCROLLING)
        )

        assertEquals(4, habits.size)
        assertEquals(4, habits.map { it.title }.distinct().size)
        assertTrue(habits.any { it.focusArea == OnboardingFocusArea.CALM_MIND })
        assertTrue(habits.any { it.focusArea == OnboardingFocusArea.LESS_SCROLLING })
    }

    @Test
    fun emptyFocusFallsBackToGentleStructureAndUniversalStarters() {
        val primary = OnboardingRecommendations.primaryRecommendedFocus(emptyList())
        val habits = OnboardingRecommendations.recommendedStarterHabitsFor(emptyList())

        assertEquals(OnboardingFocusArea.GENTLE_STRUCTURE, primary)
        assertEquals(4, habits.size)
    }

    @Test
    fun reminderCadenceRoundTripsAndQuietModeDisablesReminders() {
        OnboardingReminderCadence.entries.forEach { cadence ->
            assertEquals(cadence, OnboardingReminderCadence.fromId(cadence.id))
        }
        assertFalse(OnboardingReminderCadence.QUIET_MODE.remindersEnabled)
        assertFalse(OnboardingReminderCadence.QUIET_MODE.dailyMotivationEnabled)
        assertTrue(OnboardingReminderCadence.MORNING_AND_EVENING.remindersEnabled)
        assertTrue(OnboardingReminderCadence.MORNING_AND_EVENING.dailyMotivationEnabled)
    }
}
