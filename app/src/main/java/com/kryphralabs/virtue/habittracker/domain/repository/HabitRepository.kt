package com.kryphralabs.virtue.habittracker.domain.repository

import com.kryphralabs.virtue.habittracker.domain.model.HabitDayEntry
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    /** Habits active on this date, used by the daily practice screen. */
    fun observeHabitsForDay(epochDay: Long): Flow<List<HabitDayEntry>>

    /** All habits created by this date, including archived habits, for historical review. */
    fun observeHistoryForDay(epochDay: Long): Flow<List<HabitDayEntry>>

    /**
     * All habits created by [endEpochDay] and their daily status/streak across the inclusive
     * [startEpochDay]..[endEpochDay] range, backed by a single Room subscription.
     */
    fun observeHistoryForRange(
        startEpochDay: Long,
        endEpochDay: Long
    ): Flow<Map<Long, List<HabitDayEntry>>>

    suspend fun createHabit(title: String, description: String, createdEpochDay: Long)
    suspend fun updateHabit(habitId: String, title: String, description: String)
    suspend fun setCompletion(habitId: String, epochDay: Long, completed: Boolean)
    suspend fun clearCompletion(habitId: String, epochDay: Long)
    suspend fun archiveHabit(habitId: String, inactiveFromEpochDay: Long)
    suspend fun unarchiveHabit(habitId: String)
    suspend fun reactivateHabitFreshStart(habitId: String, newCreatedEpochDay: Long)
}
