package com.kryphralabs.virtue.habittracker.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Handles AlarmManager wakeup broadcasts as well as device reboot / time change events
 * so daily motivation notifications and habit reminders stay active for signed-in users.
 *
 * Uses [goAsync] and an IO coroutine so SharedPreferences, FirebaseAuth, WorkManager,
 * and AlarmManager binder calls never block the main thread during boot or alarm delivery.
 */
class HabitReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val rawSlot = intent.getStringExtra(HabitReminderScheduler.KEY_SLOT)
        val appContext = context.applicationContext
        val pendingResult = goAsync()

        receiverScope.launch {
            try {
                val scheduler = HabitReminderScheduler(appContext)
                val signedIn = runCatching { FirebaseAuth.getInstance().currentUser != null }
                    .getOrDefault(false)
                if (!signedIn) {
                    scheduler.cancelAllReminders()
                    return@launch
                }
                if (!scheduler.isRemindersEnabled()) return@launch

                when (action) {
                    Intent.ACTION_BOOT_COMPLETED,
                    Intent.ACTION_MY_PACKAGE_REPLACED,
                    Intent.ACTION_TIME_CHANGED,
                    Intent.ACTION_TIMEZONE_CHANGED -> {
                        scheduler.scheduleNextReminder()
                    }
                    HabitReminderScheduler.ACTION_TRIGGER_HABIT_REMINDER -> {
                        val slot = when (rawSlot) {
                            HabitReminderScheduler.SLOT_MORNING,
                            HabitReminderScheduler.SLOT_AFTERNOON,
                            HabitReminderScheduler.SLOT_EVENING -> rawSlot
                            else -> HabitReminderScheduler.SLOT_EVENING
                        }
                        val inputData = Data.Builder()
                            .putString(HabitReminderScheduler.KEY_SLOT, slot)
                            .build()
                        val request = OneTimeWorkRequestBuilder<HabitReminderWorker>()
                            .setInputData(inputData)
                            .addTag(HabitReminderScheduler.WORK_TAG)
                            .build()
                        WorkManager.getInstance(appContext).enqueueUniqueWork(
                            "habit_reminder_alarm_trigger_$slot",
                            ExistingWorkPolicy.REPLACE,
                            request
                        )
                        // Always schedule the next cycle immediately.
                        scheduler.scheduleNextReminder()
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private companion object {
        val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}
