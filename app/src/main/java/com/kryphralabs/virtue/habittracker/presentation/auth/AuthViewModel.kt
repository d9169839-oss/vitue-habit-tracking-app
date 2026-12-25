package com.kryphralabs.virtue.habittracker.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kryphralabs.virtue.habittracker.domain.model.AuthFailure
import com.kryphralabs.virtue.habittracker.domain.model.AuthOutcome
import com.kryphralabs.virtue.habittracker.domain.repository.AccountReauthMethod
import com.kryphralabs.virtue.habittracker.domain.repository.DeleteReauthCredential
import com.kryphralabs.virtue.habittracker.domain.usecase.DeleteAccountUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.GoogleSignInUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.RegisterUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.SendPasswordResetUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.SignInUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.SignOutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
    private val registerUseCase: RegisterUseCase,
    private val googleSignInUseCase: GoogleSignInUseCase,
    private val sendPasswordResetUseCase: SendPasswordResetUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase? = null
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()
    private val _events = MutableSharedFlow<AuthEvent>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()
    fun showError(message: String) = _uiState.update { it.copy(errorMessage = message, failure = AuthFailure.OTHER) }
    fun clearMessages() = _uiState.update { it.copy(errorMessage = null, failure = null, infoMessage = null) }
    fun onNameChanged(value: String) = _uiState.update { it.copy(name = value, errorMessage = null, failure = null) }
    fun onEmailChanged(value: String) = _uiState.update { it.copy(email = value, errorMessage = null, failure = null) }
    fun onPasswordChanged(value: String) = _uiState.update { it.copy(password = value, errorMessage = null, failure = null) }
    fun onConfirmPasswordChanged(value: String) = _uiState.update { it.copy(confirmPassword = value, errorMessage = null, failure = null) }
    fun signIn() = execute { signInUseCase(_uiState.value.email, _uiState.value.password) }
    fun register() {
        if (_uiState.value.password != _uiState.value.confirmPassword) {
            _uiState.update { it.copy(errorMessage = "Passwords do not match.", failure = AuthFailure.PASSWORD_RULE) }
            return
        }
        execute { registerUseCase(_uiState.value.name, _uiState.value.email, _uiState.value.password) }
    }
    fun signInWithGoogle(idToken: String) = execute { googleSignInUseCase(idToken) }
    suspend fun pendingSyncCount(): Int = signOutUseCase.pendingSyncCount()

    fun signOut(
        forceDiscardUnsynced: Boolean = false,
        onComplete: () -> Unit = {},
        onUnsyncedFailure: (pendingCount: Int, isOffline: Boolean, message: String) -> Unit = { _, _, _ -> }
    ) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, failure = null, infoMessage = null) }
            try {
                signOutUseCase(forceDiscardUnsynced)
                    .onSuccess {
                        _uiState.update { AuthUiState() }
                        onComplete()
                    }
                    .onFailure { error ->
                        val unsynced = error as? com.kryphralabs.virtue.habittracker.domain.repository.UnsyncedChangesException
                        val msg = error.localizedMessage?.takeIf(String::isNotBlank)
                            ?: "Could not sync pending changes before signing out."
                        _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                        if (unsynced != null) {
                            onUnsyncedFailure(unsynced.pendingCount, unsynced.isOffline, msg)
                        }
                    }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Could not sign out. Please try again."
                    )
                }
            }
        }
    }
    fun requiredDeleteReauthMethod(): AccountReauthMethod =
        deleteAccountUseCase?.requiredReauthMethod() ?: AccountReauthMethod.UNSUPPORTED

    fun deleteAccount(credential: DeleteReauthCredential, onDeleted: () -> Unit = {}) {
        if (_uiState.value.isLoading) return
        val useCase = deleteAccountUseCase ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, failure = null, infoMessage = null) }
            try {
                useCase(credential)
                    .onSuccess {
                        _uiState.update { AuthUiState() }
                        _events.emit(AuthEvent.AccountDeleted)
                        onDeleted()
                    }
                    .onFailure { error ->
                        val raw = error.localizedMessage.orEmpty()
                        val msg = when {
                            raw.contains("recent", ignoreCase = true) || raw.contains("REQUIRES_RECENT_LOGIN", ignoreCase = true) ->
                                "For security, please sign out, sign back in, and then delete your account."
                            raw.contains("USER_MISMATCH", ignoreCase = true) || raw.contains("mismatch", ignoreCase = true) ->
                                "Please verify using the same account currently signed into Virtue."
                            else ->
                                raw.ifBlank { "Could not delete account. Please check your connection and try again." }
                        }
                        _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                    }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Could not delete account."
                    )
                }
            }
        }
    }
    fun sendPasswordReset() {
        val email = _uiState.value.email
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, failure = null, infoMessage = null) }
            try {
                sendPasswordResetUseCase(email)
                    .onSuccess { _uiState.update { it.copy(isLoading = false, infoMessage = "If an account exists for that email, a reset email has been requested.") } }
                    .onFailure { error ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = normalizeAuthError(error.message ?: "Could not request a password reset.")
                            )
                        }
                    }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = normalizeAuthError(error.localizedMessage ?: "Could not request a password reset.")
                    )
                }
            }
        }
    }
    private fun execute(operation: suspend () -> AuthOutcome) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, failure = null, infoMessage = null) }
            // Unexpected infrastructure errors become UI state rather than crashing the screen.
            val outcome = try {
                operation()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                AuthOutcome.Failure(
                    normalizeAuthError(
                        error.localizedMessage?.takeIf(String::isNotBlank)
                            ?: "Authentication failed. Please try again."
                    )
                )
            }
            when (outcome) {
                is AuthOutcome.Success -> {
                    _uiState.update { it.copy(isLoading = false, password = "", confirmPassword = "", isNewAccount = outcome.isNewAccount) }
                    _events.emit(AuthEvent.Authenticated)
                }
                is AuthOutcome.Failure -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = normalizeAuthError(outcome.message),
                        failure = if (isNetworkIssue(outcome.message)) AuthFailure.OFFLINE else outcome.reason
                    )
                }
            }
        }
    }

    private fun isNetworkIssue(rawMessage: String): Boolean {
        val lower = rawMessage.lowercase()
        return lower.contains("network error") ||
            lower.contains("unable to resolve host") ||
            lower.contains("failed to connect") ||
            lower.contains("no internet") ||
            lower.contains("network is unreachable") ||
            lower.contains("sockettimeout") ||
            lower.contains("connection reset")
    }

    private fun normalizeAuthError(rawMessage: String): String {
        return if (isNetworkIssue(rawMessage)) {
            "You're offline. Connect to the internet and try again."
        } else {
            rawMessage
        }
    }

    override fun onCleared() {
        _uiState.update { it.copy(password = "", confirmPassword = "") }
        super.onCleared()
    }
}
