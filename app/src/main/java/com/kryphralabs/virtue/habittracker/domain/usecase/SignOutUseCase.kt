package com.kryphralabs.virtue.habittracker.domain.usecase

import com.kryphralabs.virtue.habittracker.domain.model.User
import com.kryphralabs.virtue.habittracker.domain.repository.AuthRepository
import com.kryphralabs.virtue.habittracker.domain.repository.AuthSessionCoordinator
import javax.inject.Inject

class SignOutUseCase @Inject constructor(
    private val repository: AuthRepository,
    private val sessionCoordinator: AuthSessionCoordinator
) {
    constructor(repository: AuthRepository) : this(
        repository = repository,
        sessionCoordinator = object : AuthSessionCoordinator {
            override suspend fun onSessionStarted(user: User) = Unit
        }
    )

    suspend fun pendingSyncCount(): Int = sessionCoordinator.pendingSyncCount()

    suspend operator fun invoke(forceDiscardUnsynced: Boolean = false): Result<Unit> = runCatching {
        sessionCoordinator.onBeforeSignOut(forceDiscardUnsynced)
        repository.signOut()
    }
}
