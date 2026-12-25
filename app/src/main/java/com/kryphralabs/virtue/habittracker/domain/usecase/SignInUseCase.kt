package com.kryphralabs.virtue.habittracker.domain.usecase

import com.kryphralabs.virtue.habittracker.domain.model.AuthFailure
import com.kryphralabs.virtue.habittracker.domain.model.AuthOutcome
import com.kryphralabs.virtue.habittracker.domain.repository.AuthRepository
import com.kryphralabs.virtue.habittracker.domain.repository.AuthSessionCoordinator
import javax.inject.Inject

class SignInUseCase @Inject constructor(
    private val repository: AuthRepository,
    private val sessionCoordinator: AuthSessionCoordinator
) {
    suspend operator fun invoke(email: String, password: String): AuthOutcome {
        val normalizedEmail = email.trim()
        if (!EmailValidator.isValid(normalizedEmail)) {
            return AuthOutcome.Failure("Enter a valid email address.", AuthFailure.EMAIL_INVALID)
        }
        if (password.isBlank()) {
            return AuthOutcome.Failure("Enter your password.", AuthFailure.WRONG_CREDENTIALS)
        }
        val outcome = repository.signIn(normalizedEmail, password)
        if (outcome is AuthOutcome.Success) {
            sessionCoordinator.onSessionStarted(outcome.user)
        }
        return outcome
    }
}
