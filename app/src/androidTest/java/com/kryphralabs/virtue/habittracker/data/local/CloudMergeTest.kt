package com.kryphralabs.virtue.habittracker.data.local

import androidx.room.InvalidationTracker
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** The cloud repeats all its data after each start. That must not reload screens or lose anything. */
@RunWith(AndroidJUnit4::class)
class CloudMergeTest {
    private val database = Room.inMemoryDatabaseBuilder(
        InstrumentationRegistry.getInstrumentation().targetContext,
        HabitDatabase::class.java
    ).build()
    private val habits = database.habitDao()
    private val programs = database.programDao()

    private val habit = HabitEntity("h", "Walk", "", 100, null)
    private val checkIns = (100L..160L).map { HabitCheckInEntity("h", it, true, 1) }
    private val activities = (1..30).map { day ->
        ProgramActivityEntity("a$day", "e", day, 100L + day, "Phase", "Day $day", "", 10, "PENDING", 1)
    }

    @After
    fun close() = database.close()

    @Test
    fun repeatedCloudDataWritesNothing() = runBlocking {
        habits.mergeHabitsFromCloud(listOf(habit))
        habits.mergeCheckInsFromCloud(checkIns, emptyList())
        programs.mergeActivitiesFromCloud(activities)

        val reloads = AtomicInteger()
        database.invalidationTracker.addObserver(
            object : InvalidationTracker.Observer("habits", "habit_check_ins", "program_activities") {
                override fun onInvalidated(tables: Set<String>) {
                    reloads.incrementAndGet()
                }
            }
        )
        habits.mergeHabitsFromCloud(listOf(habit))
        habits.mergeCheckInsFromCloud(checkIns, listOf("h" to 90L))
        programs.mergeActivitiesFromCloud(activities)
        Thread.sleep(500)

        assertEquals(0, reloads.get())
    }

    @Test
    fun changesFromAnotherPhoneArrive() = runBlocking {
        habits.mergeCheckInsFromCloud(checkIns, emptyList())
        habits.mergeCheckInsFromCloud(listOf(checkIns[0].copy(completed = false, updatedAtMillis = 2)), listOf("h" to 101L))
        assertEquals(false, habits.getCheckIn("h", 100)?.completed)
        assertEquals(null, habits.getCheckIn("h", 101))

        programs.mergeActivitiesFromCloud(activities)
        programs.mergeActivitiesFromCloud(listOf(activities[4].copy(status = "COMPLETED", updatedAtMillis = 2)))
        val stored = programs.getActivitiesForEnrollment("e")
        assertEquals(30, stored.size)
        assertEquals(listOf(5), stored.filter { it.status == "COMPLETED" }.map { it.dayIndex })
    }
}
