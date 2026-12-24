package com.kryphralabs.virtue.habittracker.data.sync

import com.google.firebase.auth.FirebaseAuth
import com.kryphralabs.virtue.habittracker.data.repository.HabitCloudDataSource
import com.kryphralabs.virtue.habittracker.domain.model.User
import com.kryphralabs.virtue.habittracker.domain.repository.AuthSessionCoordinator
import com.kryphralabs.virtue.habittracker.reminders.HabitReminderScheduler
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Concrete coordinator for preparing per-user local cache, scheduling/cancelling
 * background sync and reminders, flushing changes before sign-out, and purging
 * all cloud and local user data on account deletion.
 */
@Singleton
class DefaultAuthSessionCoordinator @Inject constructor(
    private val auth: FirebaseAuth,
    private val habitCloudDataSource: HabitCloudDataSource,
    private val syncScheduler: HabitSyncScheduler,
    private val reminderScheduler: HabitReminderScheduler
) : AuthSessionCoordinator {

    @Volatile
    private var lastDeletingUid: String? = null

    override suspend fun onSessionStarted(user: User) {
        // Profile cache and cloud sync are best-effort; network delays must not block auth.
        runCatching { habitCloudDataSource.prepareForCurrentUser() }
        syncScheduler.enqueueSync()
        syncScheduler.schedulePeriodicSync()
        runCatching { reminderScheduler.scheduleNextReminder() }
    }

    override suspend fun pendingSyncCount(): Int =
        runCatching { habitCloudDataSource.pendingSyncCount() }.getOrDefault(0)

    override suspend fun onBeforeSignOut(forceDiscardUnsynced: Boolean) {
        // Flush and clear FIRST so if unsynced edits block sign-out, sync & reminders stay active.
        habitCloudDataSource.flushAndClearLocalCacheForSignOut(forceDiscardUnsynced)
        runCatching { syncScheduler.cancelAllSyncWork() }
        runCatching { reminderScheduler.cancelAllReminders() }
    }

    override suspend fun onDeleteAccountData() {
        lastDeletingUid = auth.currentUser?.uid
        runCatching { syncScheduler.cancelAllSyncWork() }
        runCatching { reminderScheduler.cancelAllReminders() }
        habitCloudDataSource.deleteRemoteUserData()
    }

    override suspend fun onAccountDeleted() {
        val uid = lastDeletingUid
        lastDeletingUid = null
        runCatching { syncScheduler.cancelAllSyncWork() }
        runCatching { reminderScheduler.clearAllPreferencesAndCancel() }
        runCatching { habitCloudDataSource.clearAllLocalUserData(uid) }
    }
}
