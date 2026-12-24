package com.kryphralabs.virtue.habittracker.domain.repository

import com.kryphralabs.virtue.habittracker.domain.model.AuthOutcome
import com.kryphralabs.virtue.habittracker.domain.model.User
import kotlinx.coroutines.flow.Flow

enum class AccountReauthMethod {
    PASSWORD,
    GOOGLE,
    UNSUPPORTED
}

sealed interface DeleteReauthCredential {
    data class Password(val password: String) : DeleteReauthCredential
    data class GoogleIdToken(val idToken: String) : DeleteReauthCredential
}

interface AuthRepository {
    val authState: Flow<User?>
    fun currentCachedUser(): User? = null
    suspend fun signIn(email: String, password: String): AuthOutcome
    // Name is profile data; password is passed only to Firebase Authentication.
    suspend fun register(name: String, email: String, password: String): AuthOutcome
    suspend fun signInWithGoogle(idToken: String): AuthOutcome
    suspend fun sendPasswordReset(email: String): Result<Unit>
    fun currentReauthMethod(): AccountReauthMethod = AccountReauthMethod.PASSWORD
    suspend fun reauthenticate(credential: DeleteReauthCredential): Result<Unit> = Result.success(Unit)
    suspend fun deleteAccount(): Result<Unit>
    suspend fun signOut()
}
