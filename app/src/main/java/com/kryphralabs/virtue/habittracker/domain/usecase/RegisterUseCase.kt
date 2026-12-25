package com.kryphralabs.virtue.habittracker.domain.usecase

import com.kryphralabs.virtue.habittracker.domain.model.AuthFailure
import com.kryphralabs.virtue.habittracker.domain.model.AuthOutcome
import com.kryphralabs.virtue.habittracker.domain.repository.AuthRepository
import com.kryphralabs.virtue.habittracker.domain.repository.AuthSessionCoordinator
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository,
    private val sessionCoordinator: AuthSessionCoordinator
) {
    suspend operator fun invoke(name: String, email: String, password: String): AuthOutcome {
        val cleanName = name.trim()
        val normalizedEmail = email.trim()
        if (cleanName.isBlank()) return AuthOutcome.Failure("Enter your name.", AuthFailure.NAME)
        if (cleanName.length > 80) return AuthOutcome.Failure("Name must be 80 characters or fewer.", AuthFailure.NAME)
        if (!EmailValidator.isValid(normalizedEmail)) {
            return AuthOutcome.Failure("Enter a valid email address.", AuthFailure.EMAIL_INVALID)
        }
        if (password.length < 8) return AuthOutcome.Failure("Password must be at least 8 characters.", AuthFailure.PASSWORD_RULE)
        if (password.length > 128) return AuthOutcome.Failure("Password must be 128 characters or fewer.", AuthFailure.PASSWORD_RULE)
        if (password.any(Char::isWhitespace)) return AuthOutcome.Failure("Password cannot contain spaces.", AuthFailure.PASSWORD_RULE)
        if (password.none(Char::isDigit)) return AuthOutcome.Failure("Password must contain at least one number.", AuthFailure.PASSWORD_RULE)
        val outcome = repository.register(cleanName, normalizedEmail, password)
        if (outcome is AuthOutcome.Success) {
            sessionCoordinator.onSessionStarted(outcome.user)
        }
        return outcome
    }
}
