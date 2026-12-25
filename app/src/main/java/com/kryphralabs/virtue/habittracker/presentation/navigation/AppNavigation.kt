package com.kryphralabs.virtue.habittracker.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kryphralabs.virtue.habittracker.presentation.App
import com.kryphralabs.virtue.habittracker.presentation.VitueSplashScreen
import com.kryphralabs.virtue.habittracker.presentation.auth.AuthStateViewModel
import com.kryphralabs.virtue.habittracker.presentation.auth.AuthUiState
import com.kryphralabs.virtue.habittracker.presentation.auth.AuthViewModel
import com.kryphralabs.virtue.habittracker.presentation.auth.CreateAccountScreen
import com.kryphralabs.virtue.habittracker.presentation.auth.ResetPasswordScreen
import com.kryphralabs.virtue.habittracker.presentation.auth.SessionState
import com.kryphralabs.virtue.habittracker.presentation.auth.SignInScreen
import com.kryphralabs.virtue.habittracker.presentation.auth.SignUpScreen
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingAnswers
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingFlow
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingPreferences
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingStep
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLuxury

internal object AppRoutes {
    const val SPLASH = "session_check"
    const val ONBOARDING = "welcome_onboarding"
    const val AUTH_GATEWAY = "auth_gateway"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT = "forgot"
    const val HOME = "home"
}

/**
 * Where to go once it is known whether somebody is signed in. People part-way through onboarding
 * return to where they were; people who signed in here before get "Welcome back".
 */
internal fun resolvePostSplashDestination(
    session: SessionState,
    hasSeenWelcomeOnboarding: Boolean,
    savedStep: OnboardingStep? = null
): String? = when (session) {
    SessionState.Loading -> null
    is SessionState.SignedIn -> AppRoutes.HOME
    SessionState.SignedOut -> when {
        savedStep == OnboardingStep.READY || savedStep == OnboardingStep.SKIPPED -> AppRoutes.AUTH_GATEWAY
        savedStep != null && savedStep != OnboardingStep.WELCOME -> AppRoutes.ONBOARDING
        hasSeenWelcomeOnboarding -> AppRoutes.LOGIN
        else -> AppRoutes.ONBOARDING
    }
}

/** Known on the first frame, so signed-in people never see the splash hop. */
internal fun resolveInitialStartDestination(
    initialSession: SessionState,
    hasSeenWelcomeOnboarding: Boolean,
    savedStep: OnboardingStep? = null
): String = resolvePostSplashDestination(initialSession, hasSeenWelcomeOnboarding, savedStep) ?: AppRoutes.SPLASH

private val AuthRoutes = setOf(AppRoutes.AUTH_GATEWAY, AppRoutes.LOGIN, AppRoutes.REGISTER, AppRoutes.FORGOT)

/** Splash, onboarding, sign-up and sign-in, then the app itself. */
@Composable
fun AppNavigation(
    homeFocusSignal: Long = 0L,
    /** The first screen has everything it needs to be shown. */
    onReady: () -> Unit = {}
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val sessionViewModel: AuthStateViewModel = hiltViewModel()
    val session by sessionViewModel.state.collectAsStateWithLifecycle()
    val answers by remember { OnboardingPreferences.answers(context) }.collectAsStateWithLifecycle()
    val startDestination = remember {
        resolveInitialStartDestination(
            initialSession = sessionViewModel.state.value,
            hasSeenWelcomeOnboarding = OnboardingPreferences.hasSeenWelcomeOnboarding(context),
            savedStep = answers?.step
        )
    }

    fun replaceAll(route: String) = navController.navigate(route) {
        popUpTo(navController.graph.id) { inclusive = true }
        launchSingleTop = true
    }

    fun open(route: String) = navController.navigate(route) { launchSingleTop = true }

    fun openOnboarding(step: OnboardingStep) {
        OnboardingPreferences.saveAnswers(context, (answers ?: OnboardingAnswers()).copy(step = step))
        replaceAll(AppRoutes.ONBOARDING)
    }

    /** Leaves a sign-in screen once its own work is finished, not merely when Firebase reports a user. */
    @Composable
    fun OpenHomeWhenSignedIn(state: AuthUiState) {
        LaunchedEffect(session, state.isLoading) {
            if (session !is SessionState.SignedIn || state.isLoading) return@LaunchedEffect
            OnboardingPreferences.markWelcomeOnboardingSeen(context)
            if (state.isNewAccount) {
                // Kept even without answers: a new account still gets its first-visit tip and quiet reminders.
                OnboardingPreferences.saveAnswers(context, (answers ?: OnboardingAnswers()).copy(isNewAccount = true))
            }
            replaceAll(AppRoutes.HOME)
        }
    }

    LaunchedEffect(session) {
        if (session is SessionState.SignedIn) OnboardingPreferences.markWelcomeOnboardingSeen(context)

        val currentRoute = navController.currentDestination?.route
        val targetDestination = when {
            currentRoute == AppRoutes.SPLASH -> resolvePostSplashDestination(
                session = session,
                hasSeenWelcomeOnboarding = OnboardingPreferences.hasSeenWelcomeOnboarding(context),
                savedStep = answers?.step
            )
            session is SessionState.SignedIn && currentRoute != AppRoutes.HOME && currentRoute !in AuthRoutes -> AppRoutes.HOME
            session == SessionState.SignedOut && currentRoute == AppRoutes.HOME -> AppRoutes.LOGIN
            else -> null
        }
        if (targetDestination != null && currentRoute != targetDestination) replaceAll(targetDestination)
    }

    Surface(modifier = Modifier.fillMaxSize(), color = VirtueLuxury.ForestNight) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = { slideInHorizontally(tween(200)) { it / 6 } + fadeIn(tween(200)) },
            exitTransition = { fadeOut(tween(150)) },
            popEnterTransition = { fadeIn(tween(200)) },
            popExitTransition = { slideOutHorizontally(tween(200)) { it / 6 } + fadeOut(tween(200)) }
        ) {
            composable(AppRoutes.SPLASH) {
                VitueSplashScreen()
            }

            composable(AppRoutes.ONBOARDING) {
                LaunchedEffect(Unit) { onReady() }
                OnboardingFlow(
                    answers = answers ?: OnboardingAnswers(),
                    onAnswers = { OnboardingPreferences.saveAnswers(context, it) },
                    onFinish = {
                        OnboardingPreferences.saveAnswers(context, it)
                        replaceAll(AppRoutes.AUTH_GATEWAY)
                    },
                    onSignIn = { open(AppRoutes.LOGIN) }
                )
            }

            composable(AppRoutes.AUTH_GATEWAY) {
                LaunchedEffect(Unit) { onReady() }
                val vm: AuthViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                OpenHomeWhenSignedIn(state)
                BackHandler(enabled = !state.isLoading) {
                    val isSkipped = answers?.step == OnboardingStep.SKIPPED
                    openOnboarding(if (isSkipped) OnboardingStep.NEED else OnboardingStep.REMINDER)
                }
                SignUpScreen(
                    state = state,
                    answers = answers,
                    onGoogleToken = vm::signInWithGoogle,
                    onError = vm::showError,
                    onEmail = { open(AppRoutes.REGISTER) },
                    onSignIn = { open(AppRoutes.LOGIN) }
                )
            }

            composable(AppRoutes.REGISTER) {
                val vm: AuthViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                OpenHomeWhenSignedIn(state)
                CreateAccountScreen(
                    state = state,
                    answers = answers,
                    onName = vm::onNameChanged,
                    onEmail = vm::onEmailChanged,
                    // One password field with a show button takes the place of typing it twice.
                    onPassword = { vm.onPasswordChanged(it); vm.onConfirmPasswordChanged(it) },
                    onCreate = vm::register,
                    onSignIn = {
                        navController.navigate(AppRoutes.LOGIN) {
                            popUpTo(AppRoutes.REGISTER) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(AppRoutes.LOGIN) {
                LaunchedEffect(Unit) { onReady() }
                val vm: AuthViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                OpenHomeWhenSignedIn(state)
                SignInScreen(
                    state = state,
                    onEmail = vm::onEmailChanged,
                    onPassword = vm::onPasswordChanged,
                    onSignIn = vm::signIn,
                    onForgot = { vm.clearMessages(); open(AppRoutes.FORGOT) },
                    onGoogleToken = vm::signInWithGoogle,
                    onError = vm::showError,
                    onBuildFirstDay = {
                        // Someone who already built one goes back to it instead of starting over.
                        if (answers?.hasContent == true) replaceAll(AppRoutes.AUTH_GATEWAY) else openOnboarding(OnboardingStep.NEED)
                    },
                    onBack = if (navController.previousBackStackEntry != null) {
                        { navController.popBackStack() }
                    } else {
                        null
                    }
                )
            }

            composable(AppRoutes.FORGOT) { entry ->
                // Shares the sign-in form, so the email typed there is already filled in.
                val vm: AuthViewModel = hiltViewModel(remember(entry) { navController.previousBackStackEntry ?: entry })
                val state by vm.uiState.collectAsStateWithLifecycle()
                ResetPasswordScreen(
                    state = state,
                    onEmail = vm::onEmailChanged,
                    onSend = vm::sendPasswordReset,
                    onBack = { vm.clearMessages(); navController.popBackStack() }
                )
            }

            composable(AppRoutes.HOME) {
                App(
                    homeFocusSignal = homeFocusSignal,
                    onReady = onReady,
                    onSignOut = { replaceAll(AppRoutes.LOGIN) }
                )
            }
        }
    }
}
