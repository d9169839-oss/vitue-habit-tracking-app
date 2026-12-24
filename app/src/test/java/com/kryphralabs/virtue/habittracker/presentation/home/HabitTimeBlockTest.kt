package com.kryphralabs.virtue.habittracker.presentation.home

import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HabitTimeBlockTest {

    @Test
    fun fromKeyMatchesCaseInsensitivelyAndReturnsNullForUnknown() {
        assertEquals(HabitTimeBlock.MORNING, HabitTimeBlock.fromKey("morning"))
        assertEquals(HabitTimeBlock.MIDDAY, HabitTimeBlock.fromKey("MIDDAY"))
        assertEquals(HabitTimeBlock.EVENING, HabitTimeBlock.fromKey("Evening"))
        assertEquals(HabitTimeBlock.ANYTIME, HabitTimeBlock.fromKey("ANYTIME"))
        assertNull(HabitTimeBlock.fromKey("midnight"))
        assertNull(HabitTimeBlock.fromKey(null))
    }

    @Test
    fun currentForTimeAndOrderedForTimePrioritizeActiveWindow() {
        assertEquals(HabitTimeBlock.MORNING, HabitTimeBlock.currentForTime(LocalTime.of(8, 30)))
        assertEquals(
            listOf(HabitTimeBlock.MORNING, HabitTimeBlock.MIDDAY, HabitTimeBlock.EVENING, HabitTimeBlock.ANYTIME),
            HabitTimeBlock.orderedForTime(LocalTime.of(8, 30))
        )

        assertEquals(HabitTimeBlock.MIDDAY, HabitTimeBlock.currentForTime(LocalTime.of(14, 0)))
        assertEquals(
            listOf(HabitTimeBlock.MIDDAY, HabitTimeBlock.EVENING, HabitTimeBlock.MORNING, HabitTimeBlock.ANYTIME),
            HabitTimeBlock.orderedForTime(LocalTime.of(14, 0))
        )

        assertEquals(HabitTimeBlock.EVENING, HabitTimeBlock.currentForTime(LocalTime.of(20, 15)))
        assertEquals(
            listOf(HabitTimeBlock.EVENING, HabitTimeBlock.MORNING, HabitTimeBlock.MIDDAY, HabitTimeBlock.ANYTIME),
            HabitTimeBlock.orderedForTime(LocalTime.of(20, 15))
        )
    }

    @Test
    fun inferFromTextClassifiesCommonRitualsAccurately() {
        assertEquals(HabitTimeBlock.MORNING, HabitTimeBlock.inferFromText("10-Min Morning Sunlight"))
        assertEquals(HabitTimeBlock.MORNING, HabitTimeBlock.inferFromText("Cold Shower", "Right after waking"))
        assertEquals(HabitTimeBlock.MIDDAY, HabitTimeBlock.inferFromText("Deep Work Sprint", "Afternoon focus"))
        assertEquals(HabitTimeBlock.EVENING, HabitTimeBlock.inferFromText("Evening Reflection", "Before bedtime"))
        assertEquals(HabitTimeBlock.ANYTIME, HabitTimeBlock.inferFromText("Practice Piano"))
    }

    @Test
    fun snapshotResolvePrefersIdOverTitleOverHeuristic() {
        val snapshot = HabitTimeBlockSnapshot(
            byId = mapOf("h-1" to HabitTimeBlock.EVENING),
            byTitle = mapOf("morning hydration" to HabitTimeBlock.MIDDAY)
        )

        // ID override beats both title override and text heuristic ("Morning").
        assertEquals(
            HabitTimeBlock.EVENING,
            snapshot.resolve(habitId = "h-1", title = "Morning Hydration")
        )
        // Title override beats text heuristic when ID is not mapped.
        assertEquals(
            HabitTimeBlock.MIDDAY,
            snapshot.resolve(habitId = "h-2", title = "  Morning Hydration  ")
        )
        // Falls back to heuristic when neither ID nor title is explicitly mapped.
        assertEquals(
            HabitTimeBlock.MORNING,
            snapshot.resolve(habitId = "h-3", title = "Morning Sunlight")
        )
    }
}
