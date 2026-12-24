package com.kryphralabs.virtue.habittracker.domain.model

data class Habit(
    val id: String,
    val title: String,
    val description: String,
    val createdEpochDay: Long,
    /** First day the habit is inactive; null means it has not been archived. */
    val inactiveFromEpochDay: Long?
)

enum class HabitDayStatus { UNRECORDED, COMPLETED, NOT_COMPLETED }

/**
 * A habit's state on a selected date. History can include archived habits, so isActiveOnDate
 * is kept separate from completion status: an inactive habit may still have historical records.
 */
data class HabitDayEntry(
    val habit: Habit,
    val status: HabitDayStatus,
    val currentStreak: Int = 0,
    val isActiveOnDate: Boolean = true
)

/**
 * Calculates a habit's active momentum streak while honoring Virtue's zero-guilt philosophy:
 * - [HabitDayStatus.COMPLETED] extends the streak by 1 day.
 * - [HabitDayStatus.NOT_COMPLETED] ("Gentle rest") pauses and preserves the streak for up to
 *   [maxConsecutiveRestDays] consecutive days without resetting or artificially inflating it.
 * - [HabitDayStatus.UNRECORDED] ends the streak, except when viewing an open current day with
 *   [allowOpenDayLookback] enabled so yesterday's active momentum remains visible until checked in.
 */
fun calculateForgivingStreak(
    epochDay: Long,
    statusesByDay: Map<Long, HabitDayStatus>,
    allowOpenDayLookback: Boolean = false,
    maxConsecutiveRestDays: Int = 2
): Int {
    var day = epochDay
    if (allowOpenDayLookback) {
        val currentStatus = statusesByDay[day]
        if (currentStatus == null || currentStatus == HabitDayStatus.UNRECORDED) {
            day--
        }
    }

    var streak = 0
    var consecutiveRestDays = 0
    while (true) {
        when (statusesByDay[day]) {
            HabitDayStatus.COMPLETED -> {
                streak++
                consecutiveRestDays = 0
                day--
            }
            HabitDayStatus.NOT_COMPLETED -> {
                consecutiveRestDays++
                if (consecutiveRestDays > maxConsecutiveRestDays) break
                day--
            }
            HabitDayStatus.UNRECORDED, null -> break
        }
    }
    return streak
}
