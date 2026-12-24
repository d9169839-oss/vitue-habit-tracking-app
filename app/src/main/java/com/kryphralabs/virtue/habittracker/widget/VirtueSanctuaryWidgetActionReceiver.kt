package com.kryphralabs.virtue.habittracker.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.kryphralabs.virtue.habittracker.data.local.HabitCheckInEntity
import dagger.hilt.android.EntryPointAccessors
import java.time.LocalDate
import kotlinx.coroutines.launch

/**
 * Non-exported internal receiver for Virtue widget actions (habit toggling and widget refresh).
 *
 * Isolating internal state-mutating actions from the exported [VirtueSanctuaryWidgetProvider]
 * ensures third-party apps on the device cannot spoof broadcasts to mutate habit check-ins or
 * trigger widget refresh storms while PendingIntents issued by Virtue continue to work safely.
 */
class VirtueSanctuaryWidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val appContext = context.applicationContext
        when (action) {
            VirtueSanctuaryWidgetProvider.ACTION_TOGGLE_HABIT -> {
                val habitId = intent.getStringExtra(VirtueSanctuaryWidgetProvider.EXTRA_HABIT_ID)
                    ?.takeIf { it.isNotBlank() } ?: return
                val pendingResult = goAsync()
                VirtueSanctuaryWidgetProvider.widgetScope.launch {
                    try {
                        val entryPoint = EntryPointAccessors.fromApplication(
                            appContext,
                            VirtueSanctuaryWidgetProvider.WidgetEntryPoint::class.java
                        )
                        val dao = entryPoint.habitDao()
                        val today = LocalDate.now().toEpochDay()
                        val existing = dao.getCheckIn(habitId, today)
                        val shouldComplete = existing == null || !existing.completed
                        if (shouldComplete) {
                            dao.saveCheckInAndQueue(
                                HabitCheckInEntity(
                                    habitId = habitId,
                                    epochDay = today,
                                    completed = true,
                                    updatedAtMillis = System.currentTimeMillis()
                                )
                            )
                        } else {
                            dao.clearCheckInAndQueue(habitId, today)
                        }
                        entryPoint.syncScheduler().enqueueSync()
                        VirtueSanctuaryWidgetProvider.refreshAllNow(appContext)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            VirtueSanctuaryWidgetProvider.ACTION_REFRESH_WIDGET -> {
                val pendingResult = goAsync()
                VirtueSanctuaryWidgetProvider.widgetScope.launch {
                    try {
                        VirtueSanctuaryWidgetProvider.refreshAllNow(appContext)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
