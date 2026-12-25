package com.kryphralabs.virtue.habittracker.domain.model
sealed interface AuthOutcome {
    data class Success(val user: User, val isNewAccount: Boolean = false) : AuthOutcome
    data class Failure(val message: String, val reason: AuthFailure = AuthFailure.OTHER) : AuthOutcome
}

/** Why signing in or up failed, so the screen can say it next to the right field. */
enum class AuthFailure { NAME, EMAIL_INVALID, EMAIL_TAKEN, PASSWORD_RULE, WRONG_CREDENTIALS, OFFLINE, OTHER }
