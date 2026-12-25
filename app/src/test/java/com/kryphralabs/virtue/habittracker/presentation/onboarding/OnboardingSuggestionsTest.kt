package com.kryphralabs.virtue.habittracker.presentation.onboarding

import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingSuggestionsTest {
    private val minuteChoices = listOf(2, 5, 10)

    @Test
    fun `every answer leads to habits and a plan with first steps`() {
        OnboardingNeed.entries.forEach { need ->
            assertTrue(need.plans.all { ProgramCatalog.find(it) != null })
            minuteChoices.forEach { minutes ->
                OnboardingSlot.entries.forEach { slot ->
                    val drafts = OnboardingSuggestions.drafts(need, slot, minutes) { "habit $it" }
                    assertTrue(drafts.size in 2..4)
                    assertEquals(2, drafts.count { it.isChosen })
                    assertEquals(drafts.size, drafts.map { it.title }.distinct().size)
                }
                val plan = OnboardingSuggestions.planFor(need, minutes)
                assertEquals("${plan.id} at $minutes", 3, OnboardingSuggestions.firstSteps(plan, minutes).size)
            }
        }
    }

    @Test
    fun `habits longer than a busy day are left out`() {
        val habits = OnboardingSuggestions.habitsFor(OnboardingNeed.STRENGTH, OnboardingSlot.EVENING, 5)
        assertTrue(habits.all { it.minutes <= 5 })
    }

    @Test
    fun `habits for the chosen part of the day come first`() {
        val habits = OnboardingSuggestions.habitsFor(OnboardingNeed.CALM, OnboardingSlot.MORNING, 10)
        assertEquals(HabitTimeBlock.MORNING, habits.first().block)
    }

    @Test
    fun `better sleep always gets the sleep plan`() {
        minuteChoices.forEach {
            assertEquals("cbt-sleep-30", OnboardingSuggestions.planFor(OnboardingNeed.SLEEP, it).id)
        }
    }

    @Test
    fun `a plan that fits the time wins over the preferred one`() {
        assertEquals("dopamine-detox-30", OnboardingSuggestions.planFor(OnboardingNeed.FOCUS, 10).id)
        assertEquals("personal-development-30", OnboardingSuggestions.planFor(OnboardingNeed.FOCUS, 5).id)
    }

    @Test
    fun `going back without changing anything keeps edited habits`() {
        val first = OnboardingAnswers(need = OnboardingNeed.CALM, slot = OnboardingSlot.EVENING).withSuggestions { "habit $it" }
        val edited = first.copy(habits = first.habits + DraftHabit("Mine", HabitTimeBlock.ANYTIME, isChosen = true))
        assertEquals(edited, edited.withSuggestions { "habit $it" })
        assertFalse(edited.copy(minutes = 10).withSuggestions { "habit $it" }.habits.any { it.title == "Mine" })
    }

    @Test
    fun `saying no to the plan or the reminder leaves them out`() {
        val answers = OnboardingAnswers(planId = "mindful-30", reminder = OnboardingSlot.EVENING.defaultReminder)
        assertNull(answers.plan)
        assertNull(answers.reminderTime)
        assertFalse(answers.copy(step = OnboardingStep.SKIPPED, wantsPlan = true).hasContent)
    }
}
