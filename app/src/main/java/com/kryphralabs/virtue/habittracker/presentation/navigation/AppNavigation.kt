package com.kryphralabs.virtue.habittracker.presentation.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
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
import com.kryphralabs.virtue.habittracker.presentation.auth.AuthEvent
import com.kryphralabs.virtue.habittracker.presentation.auth.AuthGatewayScreen
import com.kryphralabs.virtue.habittracker.presentation.auth.AuthStateViewModel
import com.kryphralabs.virtue.habittracker.presentation.auth.AuthViewModel
import com.kryphralabs.virtue.habittracker.presentation.auth.ForgotPasswordScreen
import com.kryphralabs.virtue.habittracker.presentation.auth.LoginScreen
import com.kryphralabs.virtue.habittracker.presentation.auth.RegisterScreen
import com.kryphralabs.virtue.habittracker.presentation.auth.SessionState
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingPreferences
import com.kryphralabs.virtue.habittracker.presentation.onboarding.WelcomeOnboardingScreen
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
 * Resolves the enterprise first-launch and returning-user startup destination after splash.
 */
internal fun resolvePostSplashDestination(
    session: SessionState,
    hasSeenWelcomeOnboarding: Boolean
): String? = when (session) {
    SessionState.Loading -> null
    is SessionState.SignedIn -> AppRoutes.HOME
    SessionState.SignedOut -> if (hasSeenWelcomeOnboarding) AppRoutes.AUTH_GATEWAY else AppRoutes.ONBOARDING
}

/**
 * Resolves the initial NavHost start destination synchronously on frame 1 so returning signed-in
 * users (including notification & widget launches) land directly on Home with zero splash hop.
 */
internal fun resolveInitialStartDestination(
    initialSession: SessionState,
    hasSeenWelcomeOnboarding: Boolean
): String = resolvePostSplashDestination(initialSession, hasSeenWelcomeOnboarding) ?: AppRoutes.SPLASH

/**
 * Cold start & authentication navigation flow:
 * 1. Returning Signed-In User (including Notification/Widget taps) -> Direct Frame-1 Home Sanctuary.
 * 2. Unknown Session -> Clean static Splash Screen while session state resolves (zero artificial delay).
 * 3. First-Install Welcome Onboarding (swipeable 3-slide brand story) -> Atmospheric Auth Gateway.
 * 4. Returning Signed-Out User -> Atmospheric Auth Gateway (looping video + Google / Email card).
 */
@Composable
fun AppNavigation(
    homeFocusSignal: Long = 0L
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val sessionViewModel: AuthStateViewModel = hiltViewModel()
    val session by sessionViewModel.state.collectAsStateWithLifecycle()
    val startDestination = remember {
        resolveInitialStartDestination(
            initialSession = sessionViewModel.state.value,
            hasSeenWelcomeOnboarding = OnboardingPreferences.hasSeenWelcomeOnboarding(context)
        )
    }

    LaunchedEffect(session) {
        if (session is SessionState.SignedIn) {
            // Existing signed-in accounts should not be shown first-install welcome slides after future sign-out.
            OnboardingPreferences.markWelcomeOnboardingSeen(context)
        }

        val currentRoute = navController.currentDestination?.route
        val targetDestination = when {
            currentRoute == AppRoutes.SPLASH -> resolvePostSplashDestination(
                session = session,
                hasSeenWelcomeOnboarding = OnboardingPreferences.hasSeenWelcomeOnboarding(context)
            )
            session is SessionState.SignedIn && currentRoute != AppRoutes.HOME -> AppRoutes.HOME
            session == SessionState.SignedOut && currentRoute == AppRoutes.HOME -> AppRoutes.AUTH_GATEWAY
            else -> null
        }

        if (targetDestination != null && currentRoute != targetDestination) {
            navController.navigate(targetDestination) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(VirtueLuxury.ForestNight),
        color = VirtueLuxury.ForestNight
    ) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = { fadeIn(tween(180, easing = FastOutSlowInEasing)) },
            exitTransition = { fadeOut(tween(140, easing = FastOutSlowInEasing)) },
            popEnterTransition = { fadeIn(tween(180, easing = FastOutSlowInEasing)) },
            popExitTransition = { fadeOut(tween(140, easing = FastOutSlowInEasing)) }
        ) {
            composable(AppRoutes.SPLASH) {
                VitueSplashScreen()
            }

            composable(AppRoutes.ONBOARDING) {
                val enterAuthGateway: () -> Unit = {
                    OnboardingPreferences.markWelcomeOnboardingSeen(context)
                    navController.navigate(AppRoutes.AUTH_GATEWAY) {
                        popUpTo(AppRoutes.ONBOARDING) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                WelcomeOnboardingScreen(
                    onCompleteSetup = { draft ->
                        OnboardingPreferences.savePendingDraft(context, draft)
                        enterAuthGateway()
                    },
                    onSignIn = {
                        OnboardingPreferences.clearPendingDraft(context)
                        enterAuthGateway()
                    },
                    onSkip = {
                        OnboardingPreferences.clearPendingDraft(context)
                        enterAuthGateway()
                    }
                )
            }

            composable(
                route = AppRoutes.AUTH_GATEWAY,
                enterTransition = { fadeIn(tween(320, easing = FastOutSlowInEasing)) },
                exitTransition = { fadeOut(tween(220)) },
                popEnterTransition = { fadeIn(tween(260, easing = FastOutSlowInEasing)) }
            ) {
                val vm: AuthViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                val pendingDraft = remember { OnboardingPreferences.getPendingDraft(context) }
                LaunchedEffect(vm) {
                    vm.events.collect { event ->
                        if (event == AuthEvent.Authenticated) {
                            OnboardingPreferences.markWelcomeOnboardingSeen(context)
                            navController.navigate(AppRoutes.HOME) {
                                popUpTo(navController.graph.id) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                }
                AuthGatewayScreen(
                    state = state,
                    vm = vm,
                    pendingDraft = pendingDraft,
                    onContinueWithEmail = {
                        navController.navigate(AppRoutes.LOGIN) {
                            launchSingleTop = true
                        }
                    },
                    onGoogle = vm::signInWithGoogle
                )
            }

            composable(
                route = AppRoutes.LOGIN,
                enterTransition = {
                    slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { it / 5 } + fadeIn(tween(260))
                },
                exitTransition = { fadeOut(tween(200)) },
                popExitTransition = {
                    slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 5 } + fadeOut(tween(200))
                }
            ) {
                val vm: AuthViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                val hasPreviousBackStack = navController.previousBackStackEntry != null

                LaunchedEffect(vm) {
                    vm.events.collect { event ->
                        if (event == AuthEvent.Authenticated) {
                            OnboardingPreferences.markWelcomeOnboardingSeen(context)
                            navController.navigate(AppRoutes.HOME) {
                                popUpTo(navController.graph.id) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                }
                LoginScreen(
                    state = state,
                    vm = vm,
                    onRegister = {
                        navController.navigate(AppRoutes.REGISTER) {
                            popUpTo(AppRoutes.LOGIN) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onForgot = {
                        navController.navigate(AppRoutes.FORGOT) {
                            launchSingleTop = true
                        }
                    },
                    onGoogle = vm::signInWithGoogle,
                    onBack = if (hasPreviousBackStack) {
                        { navController.popBackStack() }
                    } else {
                        null
                    }
                )
            }

            composable(
                route = AppRoutes.REGISTER,
                enterTransition = {
                    slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { it / 5 } + fadeIn(tween(260))
                },
                exitTransition = { fadeOut(tween(200)) },
                popExitTransition = {
                    slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 5 } + fadeOut(tween(200))
                }
            ) {
                val vm: AuthViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                val hasPreviousBackStack = navController.previousBackStackEntry != null

                LaunchedEffect(vm) {
                    vm.events.collect { event ->
                        if (event == AuthEvent.Authenticated) {
                            OnboardingPreferences.markWelcomeOnboardingSeen(context)
                            navController.navigate(AppRoutes.HOME) {
                                popUpTo(navController.graph.id) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                }

                RegisterScreen(
                    state = state,
                    vm = vm,
                    onSignIn = {
                        if (hasPreviousBackStack && navController.previousBackStackEntry?.destination?.route == AppRoutes.LOGIN) {
                            navController.popBackStack()
                        } else {
                            navController.navigate(AppRoutes.LOGIN) {
                                popUpTo(AppRoutes.REGISTER) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                    onGoogle = vm::signInWithGoogle,
                    onBack = if (hasPreviousBackStack) {
                        { navController.popBackStack() }
                    } else {
                        null
                    },
                    onForgot = {
                        navController.navigate(AppRoutes.FORGOT) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(
                route = AppRoutes.FORGOT,
                enterTransition = {
                    slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { it / 5 } + fadeIn(tween(260))
                },
                popExitTransition = {
                    slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 5 } + fadeOut(tween(200))
                }
            ) {
                val vm: AuthViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                ForgotPasswordScreen(state, vm) { navController.popBackStack() }
            }

            composable(AppRoutes.HOME) {
                App(
                    homeFocusSignal = homeFocusSignal,
                    onSignOut = {
                        navController.navigate(AppRoutes.AUTH_GATEWAY) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
