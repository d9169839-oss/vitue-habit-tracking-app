package com.kryphralabs.virtue.habittracker.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * WorkManager persists these jobs across app closure and device restarts.
 * Network constraints mean the app never needs to block a user action waiting for Firebase.
 */
@Singleton
class HabitSyncScheduler @Inject constructor(
    @param:dagger.hilt.android.qualifiers.ApplicationContext private val context: Context
) {
    // Lazy so constructing ViewModels/Repositories on the main thread never stalls on WorkManager init.
    private val workManager: WorkManager by lazy { WorkManager.getInstance(context) }
    private val connectedConstraint = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    fun enqueueSync() {
        val request = OneTimeWorkRequestBuilder<HabitSyncWorker>()
            // A short debounce collapses rapid taps while APPEND_OR_REPLACE guarantees edits
            // made during an in-flight upload are never dropped.
            .setInitialDelay(1, TimeUnit.SECONDS)
            .setConstraints(connectedConstraint)
            .setBackoffCriteria(
                androidx.work.BackoffPolicy.EXPONENTIAL,
                30,
                TimeUnit.SECONDS
            )
            .build()
        workManager.enqueueUniqueWork(
            ONE_TIME_WORK_NAME,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            request
        )
    }

    /** A low-frequency incremental pull keeps other-device edits eventually consistent. */
    fun schedulePeriodicSync() {
        val request = PeriodicWorkRequestBuilder<HabitSyncWorker>(6, TimeUnit.HOURS)
            .setConstraints(connectedConstraint)
            .build()
        workManager.enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    /** Cancels all pending one-time and periodic background sync jobs (e.g., on sign-out or deletion). */
    fun cancelAllSyncWork() {
        workManager.cancelUniqueWork(ONE_TIME_WORK_NAME)
        workManager.cancelUniqueWork(PERIODIC_WORK_NAME)
    }

    private companion object {
        const val ONE_TIME_WORK_NAME = "virtue-habit-sync"
        const val PERIODIC_WORK_NAME = "virtue-habit-periodic-sync"
    }
}
