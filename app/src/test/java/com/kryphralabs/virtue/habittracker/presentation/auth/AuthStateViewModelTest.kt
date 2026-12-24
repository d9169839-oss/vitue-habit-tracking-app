package com.kryphralabs.virtue.habittracker.presentation.auth

import com.kryphralabs.virtue.habittracker.domain.model.AuthOutcome
import com.kryphralabs.virtue.habittracker.domain.model.User
import com.kryphralabs.virtue.habittracker.domain.repository.AccountReauthMethod
import com.kryphralabs.virtue.habittracker.domain.repository.AuthRepository
import com.kryphralabs.virtue.habittracker.domain.repository.DeleteReauthCredential
import com.kryphralabs.virtue.habittracker.domain.usecase.ObserveAuthStateUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthStateViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun transitionsFromLoadingToSignedOutToSignedInAndBack() = runTest(testDispatcher) {
        val authFlow = MutableSharedFlow<User?>(replay = 0)
        val vm = AuthStateViewModel(ObserveAuthStateUseCase(FakeAuthRepository(authFlow)))

        assertEquals(SessionState.Loading, vm.state.value)

        advanceUntilIdle()
        assertEquals(SessionState.Loading, vm.state.value)

        authFlow.emit(null)
        advanceUntilIdle()
        assertEquals(SessionState.SignedOut, vm.state.value)

        val user = User(id = "uid-42", email = "member@virtue.app", displayName = "Virtue Member")
        authFlow.emit(user)
        advanceUntilIdle()
        assertEquals(SessionState.SignedIn(user), vm.state.value)

        authFlow.emit(null)
        advanceUntilIdle()
        assertEquals(SessionState.SignedOut, vm.state.value)
    }

    private class FakeAuthRepository(
        override val authState: Flow<User?>
    ) : AuthRepository {
        override suspend fun signIn(email: String, password: String): AuthOutcome = error("unused")
        override suspend fun register(name: String, email: String, password: String): AuthOutcome = error("unused")
        override suspend fun signInWithGoogle(idToken: String): AuthOutcome = error("unused")
        override suspend fun sendPasswordReset(email: String): Result<Unit> = Result.success(Unit)
        override fun currentReauthMethod(): AccountReauthMethod = AccountReauthMethod.PASSWORD
        override suspend fun reauthenticate(credential: DeleteReauthCredential): Result<Unit> = Result.success(Unit)
        override suspend fun deleteAccount(): Result<Unit> = Result.success(Unit)
        override suspend fun signOut() = Unit
    }
}
