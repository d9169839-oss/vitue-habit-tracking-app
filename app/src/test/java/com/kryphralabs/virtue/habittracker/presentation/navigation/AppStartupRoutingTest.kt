package com.kryphralabs.virtue.habittracker.presentation.navigation

import com.kryphralabs.virtue.habittracker.domain.model.User
import com.kryphralabs.virtue.habittracker.presentation.auth.SessionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppStartupRoutingTest {

    @Test
    fun loadingSessionStaysOnSplash() {
        assertNull(
            resolvePostSplashDestination(
                session = SessionState.Loading,
                hasSeenWelcomeOnboarding = false
            )
        )
        assertNull(
            resolvePostSplashDestination(
                session = SessionState.Loading,
                hasSeenWelcomeOnboarding = true
            )
        )
    }

    @Test
    fun firstInstallSignedOutRoutesToWelcomeOnboardingAfterSplash() {
        assertEquals(
            AppRoutes.ONBOARDING,
            resolvePostSplashDestination(
                session = SessionState.SignedOut,
                hasSeenWelcomeOnboarding = false
            )
        )
    }

    @Test
    fun returningSignedOutUserSkipsWelcomeOnboardingAndRoutesToAuthGateway() {
        assertEquals(
            AppRoutes.AUTH_GATEWAY,
            resolvePostSplashDestination(
                session = SessionState.SignedOut,
                hasSeenWelcomeOnboarding = true
            )
        )
    }

    @Test
    fun signedInUserRoutesDirectlyToHome() {
        val user = User(id = "uid-1", email = "member@virtue.app", displayName = "Member")
        assertEquals(
            AppRoutes.HOME,
            resolvePostSplashDestination(
                session = SessionState.SignedIn(user),
                hasSeenWelcomeOnboarding = false
            )
        )
        assertEquals(
            AppRoutes.HOME,
            resolvePostSplashDestination(
                session = SessionState.SignedIn(user),
                hasSeenWelcomeOnboarding = true
            )
        )
    }

    @Test
    fun initialStartDestinationLandsDirectlyOnHomeForCachedSignedInUser() {
        val user = User(id = "uid-1", email = "member@virtue.app", displayName = "Member")
        assertEquals(
            AppRoutes.HOME,
            resolveInitialStartDestination(
                initialSession = SessionState.SignedIn(user),
                hasSeenWelcomeOnboarding = false
            )
        )
        assertEquals(
            AppRoutes.SPLASH,
            resolveInitialStartDestination(
                initialSession = SessionState.Loading,
                hasSeenWelcomeOnboarding = true
            )
        )
        assertEquals(
            AppRoutes.ONBOARDING,
            resolveInitialStartDestination(
                initialSession = SessionState.SignedOut,
                hasSeenWelcomeOnboarding = false
            )
        )
        assertEquals(
            AppRoutes.AUTH_GATEWAY,
            resolveInitialStartDestination(
                initialSession = SessionState.SignedOut,
                hasSeenWelcomeOnboarding = true
            )
        )
    }
}
