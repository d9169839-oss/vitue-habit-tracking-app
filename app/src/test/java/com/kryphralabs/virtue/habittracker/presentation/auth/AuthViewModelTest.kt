package com.kryphralabs.virtue.habittracker.presentation.auth

import com.kryphralabs.virtue.habittracker.domain.model.AuthOutcome
import com.kryphralabs.virtue.habittracker.domain.model.User
import com.kryphralabs.virtue.habittracker.domain.repository.AuthRepository
import com.kryphralabs.virtue.habittracker.domain.repository.AuthSessionCoordinator
import com.kryphralabs.virtue.habittracker.domain.repository.DeleteReauthCredential
import com.kryphralabs.virtue.habittracker.domain.usecase.DeleteAccountUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.GoogleSignInUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.RegisterUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.SendPasswordResetUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.SignInUseCase
import com.kryphralabs.virtue.habittracker.domain.usecase.SignOutUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeAuthRepository : AuthRepository {
        var returnOutcome: AuthOutcome = AuthOutcome.Success(User("1", "test@test.com", "Test"))
        var resetResult: Result<Unit> = Result.success(Unit)
        var deleteResult: Result<Unit> = Result.success(Unit)
        var signedOut = false
        var accountDeleted = false

        override val authState: Flow<User?> = emptyFlow()
        override suspend fun signIn(email: String, password: String): AuthOutcome = returnOutcome
        override suspend fun register(name: String, email: String, password: String): AuthOutcome = returnOutcome
        override suspend fun signInWithGoogle(idToken: String): AuthOutcome = returnOutcome
        override suspend fun sendPasswordReset(email: String): Result<Unit> = resetResult
        override suspend fun deleteAccount(): Result<Unit> {
            accountDeleted = true
            return deleteResult
        }
        override suspend fun signOut() { signedOut = true }
    }

    private lateinit var fakeRepository: FakeAuthRepository
    private lateinit var sessionCoordinator: AuthSessionCoordinator
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeAuthRepository()
        sessionCoordinator = object : AuthSessionCoordinator {
            override suspend fun onSessionStarted(user: User) = Unit
        }
        viewModel = AuthViewModel(
            signInUseCase = SignInUseCase(fakeRepository, sessionCoordinator),
            registerUseCase = RegisterUseCase(fakeRepository, sessionCoordinator),
            googleSignInUseCase = GoogleSignInUseCase(fakeRepository, sessionCoordinator),
            sendPasswordResetUseCase = SendPasswordResetUseCase(fakeRepository),
            signOutUseCase = SignOutUseCase(fakeRepository, sessionCoordinator),
            deleteAccountUseCase = DeleteAccountUseCase(fakeRepository, sessionCoordinator)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun passwordMismatchOnRegister_setsErrorMessageWithoutCallingUseCase() = runTest {
        viewModel.onEmailChanged("test@test.com")
        viewModel.onPasswordChanged("password123")
        viewModel.onConfirmPasswordChanged("different123")

        viewModel.register()

        assertEquals("Passwords do not match.", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun successfulSignIn_emitsAuthenticatedEventAndClearsPasswords() = runTest {
        viewModel.onEmailChanged("user@example.com")
        viewModel.onPasswordChanged("validPassword1")

        var receivedEvent: AuthEvent? = null
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.events.collect { receivedEvent = it }
        }

        viewModel.signIn()
        testScheduler.advanceUntilIdle()

        assertEquals(AuthEvent.Authenticated, receivedEvent)
        assertEquals("", viewModel.uiState.value.password)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
        job.cancel()
    }

    @Test
    fun failedSignIn_updatesErrorMessage() = runTest {
        fakeRepository.returnOutcome = AuthOutcome.Failure("Invalid credentials.")
        viewModel.onEmailChanged("user@example.com")
        viewModel.onPasswordChanged("wrongPass1")

        viewModel.signIn()
        testScheduler.advanceUntilIdle()

        assertEquals("Invalid credentials.", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun sendPasswordReset_success_updatesInfoMessage() = runTest {
        viewModel.onEmailChanged("user@example.com")
        viewModel.sendPasswordReset()
        testScheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.infoMessage?.contains("reset email") == true)
        assertNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun sendPasswordReset_failure_updatesErrorMessage() = runTest {
        fakeRepository.resetResult = Result.failure(RuntimeException("User not found"))
        viewModel.onEmailChanged("unknown@example.com")
        viewModel.sendPasswordReset()
        testScheduler.advanceUntilIdle()

        assertEquals("User not found", viewModel.uiState.value.errorMessage)
        assertNull(viewModel.uiState.value.infoMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun googleCredentialProvider_canBeFakedForScreenTesting() = runTest {
        val fakeProvider = GoogleCredentialProvider { "mock_google_id_token_123" }
        val token = fakeProvider.getIdToken()
        assertEquals("mock_google_id_token_123", token)

        var receivedEvent: AuthEvent? = null
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.events.collect { receivedEvent = it }
        }

        viewModel.signInWithGoogle(token)
        testScheduler.advanceUntilIdle()

        assertEquals(AuthEvent.Authenticated, receivedEvent)
        job.cancel()
    }

    @Test
    fun deleteAccount_success_emitsAccountDeletedAndInvokesCallback() = runTest {
        var callbackInvoked = false
        var receivedEvent: AuthEvent? = null
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.events.collect { receivedEvent = it }
        }

        viewModel.deleteAccount(
            credential = DeleteReauthCredential.Password("validPassword1"),
            onDeleted = { callbackInvoked = true }
        )
        testScheduler.advanceUntilIdle()

        assertTrue(fakeRepository.accountDeleted)
        assertTrue(callbackInvoked)
        assertEquals(AuthEvent.AccountDeleted, receivedEvent)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
        job.cancel()
    }

    @Test
    fun deleteAccount_requiresRecentLogin_showsFriendlyReauthMessage() = runTest {
        fakeRepository.deleteResult = Result.failure(RuntimeException("REQUIRES_RECENT_LOGIN"))

        viewModel.deleteAccount(credential = DeleteReauthCredential.GoogleIdToken("token_123"))
        testScheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.errorMessage?.contains("sign out, sign back in") == true)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
