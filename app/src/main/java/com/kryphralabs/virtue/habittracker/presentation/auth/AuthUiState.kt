package com.kryphralabs.virtue.habittracker.presentation.auth

import com.kryphralabs.virtue.habittracker.domain.model.AuthFailure

data class AuthUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    /** What [errorMessage] is about, so it can sit next to that field. */
    val failure: AuthFailure? = null,
    /** True after an account was created, false after signing in to one that existed. */
    val isNewAccount: Boolean = false
)

sealed interface AuthEvent {
    data object Authenticated : AuthEvent
    data object AccountDeleted : AuthEvent
}
