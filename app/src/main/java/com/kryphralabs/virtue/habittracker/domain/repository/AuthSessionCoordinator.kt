package com.kryphralabs.virtue.habittracker.domain.repository

import com.kryphralabs.virtue.habittracker.domain.model.User

/**
 * Thrown when sign-out is blocked because unsynced local changes could not be uploaded to the cloud
 * (either because the device is offline or because the upload failed) and the user has not
 * explicitly confirmed discarding them.
 */
class UnsyncedChangesException(
    val pendingCount: Int,
    val isOffline: Boolean,
    cause: Throwable? = null
) : IllegalStateException(
    if (isOffline) {
        "You have $pendingCount unsynced change(s) while offline."
    } else {
        "Could not sync $pendingCount pending change(s) before signing out."
    },
    cause
)

/**
 * Coordinates post-authentication and session teardown actions such as local cache
 * preparation, cloud synchronization, and account data deletion.
 *
 * Separating session coordination from identity authentication adheres to the
 * Single Responsibility Principle (SRP).
 */
fun interface AuthSessionCoordinator {
    suspend fun onSessionStarted(user: User)
    suspend fun pendingSyncCount(): Int = 0
    suspend fun onBeforeSignOut(forceDiscardUnsynced: Boolean = false) = Unit
    suspend fun onDeleteAccountData() = Unit
    suspend fun onAccountDeleted() = Unit
}
