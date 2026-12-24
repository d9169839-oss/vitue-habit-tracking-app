package com.kryphralabs.virtue.habittracker.reminders

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import com.kryphralabs.virtue.habittracker.data.local.HabitDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate
import java.time.LocalTime

/**
 * Runs in the background, checks Room's local data (including while offline), and delivers a
 * single consolidated daily motivation and habit check-in reminder for the signed-in user.
 */
@HiltWorker
class HabitReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val firebaseAuth: FirebaseAuth,
    private val habitDao: HabitDao,
    private val scheduler: HabitReminderScheduler
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        // Never show reminders or touch local data when no user is signed in.
        if (firebaseAuth.currentUser == null) {
            scheduler.cancelAllReminders()
            return Result.success()
        }

        val forceShow = inputData.getBoolean(HabitReminderScheduler.KEY_FORCE_SHOW, false)
        if (!forceShow && !scheduler.isRemindersEnabled()) return Result.success()

        val slot = inputData.getString(HabitReminderScheduler.KEY_SLOT)
            ?: HabitReminderScheduler.SLOT_EVENING

        // Always keep the next day's reminder slots scheduled without churning existing slots
        scheduler.scheduleNextReminder(forceReschedule = false)

        return try {
            val today = LocalDate.now().toEpochDay()

            // Prevent duplicate firing on the same day if both AlarmManager and WorkManager fire for the same slot
            if (!forceShow && slot != HabitReminderScheduler.SLOT_PERIODIC) {
                if (scheduler.hasDeliveredSlotToday(slot, today)) {
                    return Result.success()
                }
            }

            // If this is the 6-hour periodic safety net, only fire if we passed a scheduled time today without delivering
            val effectiveSlot = if (slot == HabitReminderScheduler.SLOT_PERIODIC) {
                val nowHour = LocalTime.now().hour
                val preferredHour = scheduler.getReminderTime().hour
                when {
                    nowHour >= preferredHour && !scheduler.hasDeliveredSlotToday(HabitReminderScheduler.SLOT_EVENING, today) ->
                        HabitReminderScheduler.SLOT_EVENING
                    nowHour in 9..13 && scheduler.isDailyMotivationEnabled() &&
                        !scheduler.hasDeliveredSlotToday(HabitReminderScheduler.SLOT_MORNING, today) ->
                        HabitReminderScheduler.SLOT_MORNING
                    else -> return Result.success()
                }
            } else {
                slot
            }

            val activeHabits = habitDao.getActiveHabitsForDay(today)
            val completedHabitIds = habitDao.getCheckInsForDay(today)
                .filter { it.completed }
                .mapTo(mutableSetOf()) { it.habitId }

            val activeHabitTitles = activeHabits.map { it.title }
            val pendingHabitTitles = activeHabits
                .filter { it.id !in completedHabitIds }
                .map { it.title }
            val completedCount = activeHabits.size - pendingHabitTitles.size

            val posted = HabitNotificationHelper.showDailyMotivationAndHabitReminders(
                context = applicationContext,
                activeHabitTitles = activeHabitTitles,
                pendingHabitTitles = pendingHabitTitles,
                completedCount = completedCount,
                slot = effectiveSlot
            )

            if (posted && !forceShow) {
                scheduler.markSlotDeliveredToday(effectiveSlot, today)
            }
            Result.success()
        } catch (_: Exception) {
            // WorkManager may retry transient Room failures rather than crashing the process.
            Result.retry()
        }
    }
}
