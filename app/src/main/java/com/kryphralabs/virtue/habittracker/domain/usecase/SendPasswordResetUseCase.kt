package com.kryphralabs.virtue.habittracker.domain.usecase
import com.kryphralabs.virtue.habittracker.domain.repository.AuthRepository
import javax.inject.Inject
class SendPasswordResetUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String): Result<Unit> {
        val normalized = email.trim()
        if (!EmailValidator.isValid(normalized)) return Result.failure(IllegalArgumentException("Enter a valid email address."))
        return repository.sendPasswordReset(normalized)
    }
}
