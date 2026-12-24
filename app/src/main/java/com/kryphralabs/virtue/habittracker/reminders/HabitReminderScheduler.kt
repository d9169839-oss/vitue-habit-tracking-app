package com.kryphralabs.virtue.habittracker.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Schedules daily motivational notifications and habit reminders in the device's local time zone.
 *
 * Uses a dual-layer reliability approach:
 * 1. Android [AlarmManager] (`setExactAndAllowWhileIdle` / `setWindow`) so Xiaomi/MIUI/Samsung
 *    devices fire on time even during Doze mode.
 * 2. [WorkManager] one-time and periodic work requests as a durable background fallback.
 *
 * Schedules:
 * - Morning Motivation & Daily Habit Kickoff (9:00 AM daily)
 * - Afternoon Habit Momentum Check (2:00 PM daily)
 * - User's Preferred Primary Evening Habit Check-In (defaults to 8:00 PM or custom hour:minute)
 */
@Singleton
class HabitReminderScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /** Pre-warms SharedPreferences off the main thread so Profile opens with zero disk I/O. */
    fun warmCache() {
        prefs.getBoolean(KEY_ENABLED, true)
    }

    fun isRemindersEnabled(): Boolean = prefs.getBoolean(KEY_ENABLED, true)

    fun setRemindersEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        if (enabled) {
            scheduleNextReminder()
        } else {
            cancelAllReminders()
        }
    }

    fun isDailyMotivationEnabled(): Boolean = prefs.getBoolean(KEY_MOTIVATION_ENABLED, true)

    fun setDailyMotivationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MOTIVATION_ENABLED, enabled).apply()
        if (isRemindersEnabled()) {
            scheduleNextReminder()
        }
    }

    fun getReminderTime(): LocalTime {
        val hour = prefs.getInt(KEY_HOUR, DEFAULT_HOUR).coerceIn(0, 23)
        val minute = prefs.getInt(KEY_MINUTE, DEFAULT_MINUTE).coerceIn(0, 59)
        return LocalTime.of(hour, minute)
    }

    fun setReminderTime(hour: Int, minute: Int) {
        prefs.edit()
            .putInt(KEY_HOUR, hour.coerceIn(0, 23))
            .putInt(KEY_MINUTE, minute.coerceIn(0, 59))
            .apply()
        if (isRemindersEnabled()) {
            scheduleNextReminder()
        }
    }

    /**
     * Enqueues an immediate test/instant notification check via WorkManager so the user
     * can verify notifications immediately on their device.
     */
    fun triggerImmediateReminderNow() {
        val inputData = Data.Builder()
            .putString(KEY_SLOT, SLOT_EVENING)
            .putBoolean(KEY_FORCE_SHOW, true)
            .build()
        val request = OneTimeWorkRequestBuilder<HabitReminderWorker>()
            .setInputData(inputData)
            .addTag(WORK_TAG)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "habit_reminder_instant_now",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun scheduleNextReminder(forceReschedule: Boolean = true) {
        if (!isRemindersEnabled()) return

        // Ensure notification channel is registered immediately so Android Settings displays it
        HabitNotificationHelper.ensureChannel(context)

        val now = LocalDateTime.now()
        val primaryTime = getReminderTime()

        // 1. Primary user-selected reminder time (e.g. 8:00 PM or custom time)
        val nextPrimary = nextOccurrence(now, primaryTime)
        scheduleSlot(nextPrimary, SLOT_EVENING, ALARM_REQ_EVENING, forceReschedule)

        // 2. Daily Morning Motivation & Habit Kickoff (9:00 AM) and Midday Check-In (2:00 PM)
        if (isDailyMotivationEnabled()) {
            val morningTime = LocalTime.of(MORNING_MOTIVATION_HOUR, 0)
            if (morningTime != primaryTime) {
                val nextMorning = nextOccurrence(now, morningTime)
                scheduleSlot(nextMorning, SLOT_MORNING, ALARM_REQ_MORNING, forceReschedule)
            }

            val afternoonTime = LocalTime.of(AFTERNOON_CHECKIN_HOUR, 0)
            if (afternoonTime != primaryTime) {
                val nextAfternoon = nextOccurrence(now, afternoonTime)
                scheduleSlot(nextAfternoon, SLOT_AFTERNOON, ALARM_REQ_AFTERNOON, forceReschedule)
            }
        }

        // 3. Periodic 6-hour safety net worker so devices that clear alarms still check in daily
        val periodicRequest = PeriodicWorkRequestBuilder<HabitReminderWorker>(6, TimeUnit.HOURS)
            .setInitialDelay(3, TimeUnit.HOURS)
            .setInputData(
                Data.Builder()
                    .putString(KEY_SLOT, SLOT_PERIODIC)
                    .build()
            )
            .addTag(WORK_TAG)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "habit_reminder_periodic_safety_net",
            ExistingPeriodicWorkPolicy.KEEP,
            periodicRequest
        )
    }

    private fun scheduleSlot(
        dateTime: LocalDateTime,
        slot: String,
        alarmRequestCode: Int,
        forceReschedule: Boolean
    ) {
        val now = LocalDateTime.now()
        val delayMillis = Duration.between(now, dateTime).toMillis().coerceAtLeast(1_000L)

        // A) Schedule WorkManager OneTimeWorkRequest
        val inputData = Data.Builder()
            .putString(KEY_SLOT, slot)
            .build()
        val request = OneTimeWorkRequestBuilder<HabitReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .addTag(WORK_TAG)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "habit_reminder_${slot}_${dateTime.toLocalDate()}",
            if (forceReschedule) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
            request
        )

        // B) Schedule AlarmManager wakeup broadcast for reliable delivery in Doze mode
        scheduleAlarmManagerBroadcast(dateTime, slot, alarmRequestCode)
    }

    private fun scheduleAlarmManagerBroadcast(
        dateTime: LocalDateTime,
        slot: String,
        requestCode: Int
    ) {
        runCatching {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val triggerAtMillis = dateTime
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()

            val intent = Intent(context, HabitReminderAlarmReceiver::class.java).apply {
                action = ACTION_TRIGGER_HABIT_REMINDER
                putExtra(KEY_SLOT, slot)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Idle-aware alarm requires no special exact-alarm permission and wakes the device in Doze mode
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    /** Cancels all scheduled WorkManager reminder tasks, AlarmManager broadcasts, and active notifications. */
    fun cancelAllReminders() {
        WorkManager.getInstance(context).cancelAllWorkByTag(WORK_TAG)
        runCatching { NotificationManagerCompat.from(context).cancelAll() }
        runCatching {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            listOf(ALARM_REQ_MORNING, ALARM_REQ_AFTERNOON, ALARM_REQ_EVENING).forEach { code ->
                val intent = Intent(context, HabitReminderAlarmReceiver::class.java).apply {
                    action = ACTION_TRIGGER_HABIT_REMINDER
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    code,
                    intent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                if (pendingIntent != null) {
                    alarmManager.cancel(pendingIntent)
                    pendingIntent.cancel()
                }
            }
        }
    }

    /** Cancels all scheduled reminders/notifications and permanently erases stored reminder preferences. */
    fun clearAllPreferencesAndCancel() {
        cancelAllReminders()
        prefs.edit().clear().apply()
    }

    fun hasDeliveredSlotToday(slot: String, epochDay: Long = LocalDate.now().toEpochDay()): Boolean {
        return prefs.getLong("delivered_${slot}_day", -1L) == epochDay
    }

    fun markSlotDeliveredToday(slot: String, epochDay: Long = LocalDate.now().toEpochDay()) {
        prefs.edit().putLong("delivered_${slot}_day", epochDay).apply()
    }

    private fun nextOccurrence(now: LocalDateTime, targetTime: LocalTime): LocalDateTime {
        val todayAtTime = LocalDate.now().atTime(targetTime)
        return if (now.isBefore(todayAtTime)) {
            todayAtTime
        } else {
            LocalDate.now().plusDays(1).atTime(targetTime)
        }
    }

    companion object {
        private const val PREFS_NAME = "habit_reminder_prefs"
        private const val KEY_ENABLED = "reminders_enabled"
        private const val KEY_MOTIVATION_ENABLED = "daily_motivation_enabled"
        private const val KEY_HOUR = "reminder_hour"
        private const val KEY_MINUTE = "reminder_minute"
        private const val DEFAULT_HOUR = 20
        private const val DEFAULT_MINUTE = 0
        private const val MORNING_MOTIVATION_HOUR = 9
        private const val AFTERNOON_CHECKIN_HOUR = 14
        internal const val WORK_TAG = "daily_habit_reminder_tag"

        const val ACTION_TRIGGER_HABIT_REMINDER = "com.kryphralabs.virtue.habittracker.ACTION_TRIGGER_HABIT_REMINDER"
        const val KEY_SLOT = "reminder_slot"
        const val KEY_FORCE_SHOW = "force_show"
        const val SLOT_MORNING = "morning"
        const val SLOT_AFTERNOON = "afternoon"
        const val SLOT_EVENING = "evening"
        const val SLOT_PERIODIC = "periodic"

        private const val ALARM_REQ_MORNING = 9001
        private const val ALARM_REQ_AFTERNOON = 9002
        private const val ALARM_REQ_EVENING = 9003
    }
}
