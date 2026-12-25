package com.kryphralabs.virtue.habittracker.data.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.kryphralabs.virtue.habittracker.domain.model.AuthFailure
import com.kryphralabs.virtue.habittracker.domain.model.AuthOutcome
import com.kryphralabs.virtue.habittracker.domain.model.User
import com.kryphralabs.virtue.habittracker.domain.repository.AccountReauthMethod
import com.kryphralabs.virtue.habittracker.domain.repository.AuthRepository
import com.kryphralabs.virtue.habittracker.domain.repository.DeleteReauthCredential
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await

/**
 * Manages Firebase Authentication operations and observes authentication state.
 *
 * Adhering to SRP, this repository exclusively translates authentication operations
 * with the identity provider (Firebase Auth). Post-authentication concerns (such as
 * local cache isolation and cloud sync scheduling) are delegated to domain use cases
 * and [com.kryphralabs.virtue.habittracker.domain.repository.AuthSessionCoordinator].
 */
class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    // Bridges the window between createUserWithEmailAndPassword() and updateProfile().await()
    // so authState immediately reflects the newly registered user's display name.
    private val profileRefreshSignal = MutableStateFlow(0L)
    @Volatile
    private var pendingDisplayName: Pair<String, String>? = null

    private val rawAuthState: Flow<User?> = callbackFlow {
        // Emit cached session immediately so returning users don't wait an extra async tick on Splash.
        firebaseAuth.currentUser?.let { current ->
            trySend(User(current.uid, current.email, current.displayName))
        }
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val current = auth.currentUser
            trySend(current?.let { User(it.uid, it.email, it.displayName) })
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override fun currentCachedUser(): User? {
        val current = firebaseAuth.currentUser ?: return null
        val fallbackName = pendingDisplayName?.takeIf { it.first == current.uid }?.second
        val resolvedName = current.displayName?.takeIf(String::isNotBlank) ?: fallbackName
        return User(current.uid, current.email, resolvedName)
    }

    override val authState: Flow<User?> = combine(rawAuthState, profileRefreshSignal) { _, _ ->
        val current = firebaseAuth.currentUser ?: return@combine null
        val fallbackName = pendingDisplayName?.takeIf { it.first == current.uid }?.second
        val resolvedName = current.displayName?.takeIf(String::isNotBlank) ?: fallbackName
        if (!current.displayName.isNullOrBlank() && pendingDisplayName?.first == current.uid) {
            pendingDisplayName = null
        }
        User(current.uid, current.email, resolvedName)
    }

    override suspend fun signIn(email: String, password: String): AuthOutcome = safely {
        pendingDisplayName = null
        firebaseAuth.signInWithEmailAndPassword(email, password).await()
        currentUser()
    }

    override suspend fun register(name: String, email: String, password: String): AuthOutcome = safely {
        firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        val createdUser = firebaseAuth.currentUser
        if (createdUser != null && name.isNotBlank()) {
            pendingDisplayName = createdUser.uid to name
            // Firebase Authentication stores the display name; the profile document mirrors it.
            runCatching {
                createdUser.updateProfile(
                    UserProfileChangeRequest.Builder().setDisplayName(name).build()
                ).await()
                createdUser.reload().await()
            }
            profileRefreshSignal.value = profileRefreshSignal.value + 1L
        }
        currentUser(fallbackDisplayName = name, isNewAccount = true)
    }

    override suspend fun signInWithGoogle(idToken: String): AuthOutcome = safely {
        pendingDisplayName = null
        val result = firebaseAuth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
        currentUser(isNewAccount = result.additionalUserInfo?.isNewUser == true)
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> = try {
        firebaseAuth.sendPasswordResetEmail(email).await()
        Result.success(Unit)
    } catch (error: Exception) {
        Result.failure(IllegalStateException(mapFriendlyAuthError(error), error))
    }

    override fun currentReauthMethod(): AccountReauthMethod {
        val providers = buildList<String> {
            val user = firebaseAuth.currentUser
            if (user != null) {
                for (info in user.providerData) {
                    add(info.providerId)
                }
            }
        }
        return when {
            EmailAuthProvider.PROVIDER_ID in providers -> AccountReauthMethod.PASSWORD
            GoogleAuthProvider.PROVIDER_ID in providers -> AccountReauthMethod.GOOGLE
            else -> AccountReauthMethod.UNSUPPORTED
        }
    }

    override suspend fun reauthenticate(credential: DeleteReauthCredential): Result<Unit> = runCatching {
        val user = firebaseAuth.currentUser
            ?: throw IllegalStateException("No authenticated user found.")
        val authCredential = when (credential) {
            is DeleteReauthCredential.Password -> {
                val email = user.email?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("No email address is linked to this account.")
                EmailAuthProvider.getCredential(email, credential.password)
            }
            is DeleteReauthCredential.GoogleIdToken -> {
                GoogleAuthProvider.getCredential(credential.idToken, null)
            }
        }
        try {
            user.reauthenticate(authCredential).await()
        } catch (error: FirebaseAuthInvalidCredentialsException) {
            val message = when (credential) {
                is DeleteReauthCredential.Password -> "Incorrect password. Please try again."
                is DeleteReauthCredential.GoogleIdToken ->
                    "Verification failed. Please select the same Google account signed into Virtue."
            }
            throw IllegalStateException(message, error)
        } catch (error: Exception) {
            throw IllegalStateException(mapFriendlyAuthError(error), error)
        }
    }

    override suspend fun deleteAccount(): Result<Unit> = runCatching {
        val user = firebaseAuth.currentUser
            ?: throw IllegalStateException("No authenticated user found.")
        pendingDisplayName = null
        user.delete().await()
    }

    override suspend fun signOut() {
        pendingDisplayName = null
        firebaseAuth.signOut()
    }

    private fun currentUser(fallbackDisplayName: String? = null, isNewAccount: Boolean = false): AuthOutcome {
        val user = firebaseAuth.currentUser
            ?: return AuthOutcome.Failure("No authenticated session was found.")
        val resolvedName = user.displayName?.takeIf(String::isNotBlank)
            ?: fallbackDisplayName?.takeIf(String::isNotBlank)
        return AuthOutcome.Success(User(user.uid, user.email, resolvedName), isNewAccount)
    }

    private suspend fun safely(block: suspend () -> AuthOutcome): AuthOutcome = try {
        block()
    } catch (error: Exception) {
        AuthOutcome.Failure(mapFriendlyAuthError(error), error.reason())
    }

    private fun Exception.reason(): AuthFailure = when (this) {
        is FirebaseNetworkException -> AuthFailure.OFFLINE
        is FirebaseAuthUserCollisionException -> AuthFailure.EMAIL_TAKEN
        // A subclass of the credentials error, so it has to come first.
        is FirebaseAuthWeakPasswordException -> AuthFailure.PASSWORD_RULE
        is FirebaseAuthInvalidUserException ->
            if (errorCode == "ERROR_USER_DISABLED") AuthFailure.OTHER else AuthFailure.WRONG_CREDENTIALS
        is FirebaseAuthInvalidCredentialsException ->
            if (errorCode == "ERROR_INVALID_EMAIL") AuthFailure.EMAIL_INVALID else AuthFailure.WRONG_CREDENTIALS
        else -> AuthFailure.OTHER
    }

    private fun mapFriendlyAuthError(error: Exception): String = when (error) {
        is FirebaseNetworkException ->
            "Network error. Please check your internet connection and try again."
        is FirebaseTooManyRequestsException ->
            "Too many attempts. Please wait a moment and try again."
        is FirebaseAuthUserCollisionException ->
            "An account with this email already exists. Try signing in instead."
        is FirebaseAuthWeakPasswordException ->
            "Choose a stronger password with at least 8 characters and a number."
        is FirebaseAuthInvalidUserException ->
            if (error.errorCode == "ERROR_USER_DISABLED") {
                "This account has been disabled. Contact support for help."
            } else {
                "We couldn't find an account matching those details."
            }
        is FirebaseAuthInvalidCredentialsException ->
            "Invalid email or password. Please check your credentials and try again."
        is FirebaseAuthException -> when (error.errorCode) {
            "ERROR_USER_DISABLED" -> "This account has been disabled. Contact support for help."
            "ERROR_OPERATION_NOT_ALLOWED" -> "This sign-in method is currently unavailable."
            "ERROR_REQUIRES_RECENT_LOGIN" -> "Please sign in again to verify your identity."
            "ERROR_INVALID_EMAIL" -> "Enter a valid email address."
            else -> "Something went wrong on our side. Please try again."
        }
        else -> "Something went wrong on our side. Please try again."
    }
}
