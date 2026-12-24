package com.kryphralabs.virtue.habittracker.domain.usecase

import com.kryphralabs.virtue.habittracker.domain.repository.AccountReauthMethod
import com.kryphralabs.virtue.habittracker.domain.repository.AuthRepository
import com.kryphralabs.virtue.habittracker.domain.repository.AuthSessionCoordinator
import com.kryphralabs.virtue.habittracker.domain.repository.DeleteReauthCredential
import javax.inject.Inject

/**
 * Re-authenticates the user FIRST so Firebase Auth deletion will not fail with
 * REQUIRES_RECENT_LOGIN after cloud data has already been erased, then deletes cloud data,
 * deletes the Firebase Authentication account, and wipes local device storage.
 */
class DeleteAccountUseCase @Inject constructor(
    private val repository: AuthRepository,
    private val sessionCoordinator: AuthSessionCoordinator
) {
    fun requiredReauthMethod(): AccountReauthMethod = repository.currentReauthMethod()

    suspend operator fun invoke(credential: DeleteReauthCredential): Result<Unit> = runCatching {
        when (credential) {
            is DeleteReauthCredential.Password -> {
                if (credential.password.isBlank()) {
                    throw IllegalArgumentException("Please enter your current password to confirm account deletion.")
                }
            }
            is DeleteReauthCredential.GoogleIdToken -> {
                if (credential.idToken.isBlank()) {
                    throw IllegalArgumentException("Google verification is required before deleting your account.")
                }
            }
        }
        // Step 1: Verify fresh identity BEFORE touching any cloud or local user data.
        repository.reauthenticate(credential).getOrThrow()
        // Step 2: Purge cloud documents while the authenticated session is still valid.
        sessionCoordinator.onDeleteAccountData()
        // Step 3: Delete Firebase Authentication identity.
        repository.deleteAccount().getOrThrow()
        // Step 4: Wipe local Room tables, preferences, and background jobs.
        sessionCoordinator.onAccountDeleted()
    }
}
