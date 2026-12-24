package com.kryphralabs.virtue.habittracker.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class HabitStreakCalculatorTest {

    @Test
    fun consecutiveCompletedDaysCountNormally() {
        val statuses = mapOf(
            10L to HabitDayStatus.COMPLETED,
            11L to HabitDayStatus.COMPLETED,
            12L to HabitDayStatus.COMPLETED
        )

        assertEquals(3, calculateForgivingStreak(epochDay = 12L, statusesByDay = statuses))
    }

    @Test
    fun gentleRestDayPausesAndPreservesStreakWithoutInflatingCount() {
        val statuses = mapOf(
            10L to HabitDayStatus.COMPLETED,
            11L to HabitDayStatus.COMPLETED,
            12L to HabitDayStatus.NOT_COMPLETED, // Gentle rest day
            13L to HabitDayStatus.COMPLETED
        )

        // Taking rest on day 12 preserves the 2-day streak without inflating it to 3.
        assertEquals(2, calculateForgivingStreak(epochDay = 12L, statusesByDay = statuses))
        // Resuming on day 13 extends the active streak to 3 completed days.
        assertEquals(3, calculateForgivingStreak(epochDay = 13L, statusesByDay = statuses))
    }

    @Test
    fun weekendTwoDayRestBridgesStreakWhileThreeConsecutiveRestDaysReset() {
        val weekendRest = mapOf(
            10L to HabitDayStatus.COMPLETED,
            11L to HabitDayStatus.COMPLETED,
            12L to HabitDayStatus.NOT_COMPLETED,
            13L to HabitDayStatus.NOT_COMPLETED,
            14L to HabitDayStatus.COMPLETED
        )
        assertEquals(2, calculateForgivingStreak(epochDay = 13L, statusesByDay = weekendRest))
        assertEquals(3, calculateForgivingStreak(epochDay = 14L, statusesByDay = weekendRest))

        val extendedBreak = mapOf(
            10L to HabitDayStatus.COMPLETED,
            11L to HabitDayStatus.NOT_COMPLETED,
            12L to HabitDayStatus.NOT_COMPLETED,
            13L to HabitDayStatus.NOT_COMPLETED
        )
        assertEquals(0, calculateForgivingStreak(epochDay = 13L, statusesByDay = extendedBreak))
    }

    @Test
    fun restOnlyHistoryNeverFabricatesStreak() {
        val statuses = mapOf(
            10L to HabitDayStatus.NOT_COMPLETED,
            11L to HabitDayStatus.NOT_COMPLETED
        )
        assertEquals(0, calculateForgivingStreak(epochDay = 11L, statusesByDay = statuses))
    }

    @Test
    fun openTodayLookbackKeepsYesterdaysLiveStreakVisibleWhilePastUnrecordedBreaks() {
        val statuses = mapOf(
            10L to HabitDayStatus.COMPLETED,
            11L to HabitDayStatus.COMPLETED,
            12L to HabitDayStatus.COMPLETED
        )

        // Viewing day 13 (today, still unrecorded): live 3-day momentum remains visible.
        assertEquals(
            3,
            calculateForgivingStreak(
                epochDay = 13L,
                statusesByDay = statuses,
                allowOpenDayLookback = true
            )
        )
        // Viewing a past unrecorded day: streak is accurately 0.
        assertEquals(
            0,
            calculateForgivingStreak(
                epochDay = 13L,
                statusesByDay = statuses,
                allowOpenDayLookback = false
            )
        )
        // If yesterday was also unrecorded (day 14), even today's lookback returns 0.
        assertEquals(
            0,
            calculateForgivingStreak(
                epochDay = 14L,
                statusesByDay = statuses,
                allowOpenDayLookback = true
            )
        )
    }
}
