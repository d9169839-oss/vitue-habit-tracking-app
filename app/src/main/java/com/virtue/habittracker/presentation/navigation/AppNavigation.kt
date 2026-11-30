package com.virtue.habittracker.presentation.navigation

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.virtue.habittracker.presentation.App
import com.virtue.habittracker.presentation.VitueSplashScreen
import com.virtue.habittracker.presentation.auth.AuthEvent
import com.virtue.habittracker.presentation.auth.AuthGatewayScreen
import com.virtue.habittracker.presentation.auth.AuthStateViewModel
import com.virtue.habittracker.presentation.auth.AuthViewModel
import com.virtue.habittracker.presentation.auth.ForgotPasswordScreen
import com.virtue.habittracker.presentation.auth.LoginScreen
import com.virtue.habittracker.presentation.auth.RegisterScreen
import com.virtue.habittracker.presentation.auth.SessionState
import com.virtue.habittracker.presentation.onboarding.OnboardingPreferences
import com.virtue.habittracker.presentation.onboarding.WelcomeOnboardingScreen
import com.virtue.habittracker.presentation.theme.VirtueLuxury
import kotlinx.coroutines.delay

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
 * Enterprise-level cold start & authentication navigation flow:
 * 1. Branded Splash Screen (~750ms reveal, zero blink) while session resolves in parallel.
 * 2. First-Install Welcome Onboarding (swipeable 3-slide brand story) -> Atmospheric Auth Gateway.
 * 3. Returning Signed-Out User -> Atmospheric Auth Gateway (looping video + Google / Email card)
 *    with smooth transitions into Email Sign-Up, Email Sign-In, and Password Recovery.
 * 4. Returning Signed-In User -> Smooth crossfade directly into Home Sanctuary.
 */
@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val sessionViewModel: AuthStateViewModel = hiltViewModel()
    val session by sessionViewModel.state.collectAsStateWithLifecycle()

    // Short intentional brand beat so the editorial reveal completes smoothly without sluggish delay.
    var minSplashElapsed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(750)
        minSplashElapsed = true
    }

    LaunchedEffect(session, minSplashElapsed) {
        if (session is SessionState.SignedIn) {
            // Existing signed-in accounts should not be shown first-install welcome slides after future sign-out.
            OnboardingPreferences.markWelcomeOnboardingSeen(context)
        }

        if (!minSplashElapsed) return@LaunchedEffect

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
            startDestination = AppRoutes.SPLASH,
            enterTransition = { fadeIn(tween(300, easing = FastOutSlowInEasing)) },
            exitTransition = { fadeOut(tween(220, easing = FastOutSlowInEasing)) },
            popEnterTransition = { fadeIn(tween(260, easing = FastOutSlowInEasing)) },
            popExitTransition = { fadeOut(tween(200, easing = FastOutSlowInEasing)) }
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
                    onGetStarted = enterAuthGateway,
                    onSignIn = enterAuthGateway,
                    onSkip = enterAuthGateway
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
