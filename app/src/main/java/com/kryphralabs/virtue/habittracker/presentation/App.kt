package com.kryphralabs.virtue.habittracker.presentation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import java.time.LocalDate
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.presentation.auth.AuthStateViewModel
import com.kryphralabs.virtue.habittracker.presentation.auth.SessionState
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlock
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlockPreferences
import com.kryphralabs.virtue.habittracker.presentation.home.HomeViewModel
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingPreferences
import com.kryphralabs.virtue.habittracker.presentation.onboarding.VirtueOnboardingScreen
import com.kryphralabs.virtue.habittracker.presentation.programs.ProgramsTab
import com.kryphralabs.virtue.habittracker.presentation.programs.ProgramsViewModel
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueGlassTokens
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLuxury
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueCanvasBackground
import com.kryphralabs.virtue.habittracker.reminders.HabitReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private enum class AppTab(val route: String) {
    HOME("tab_home"),
    PROGRAMS("tab_programs"),
    HISTORY("tab_history"),
    PROFILE("tab_profile");

    companion object {
        fun fromRoute(route: String?): AppTab =
            entries.firstOrNull { it.route == route } ?: HOME
    }
}

/**
 * App-level composition only: owns native Jetpack Navigation bottom tabs, shared banners, and
 * floating bottom navigation chrome.
 */
@Composable
fun App(
    onSignOut: () -> Unit,
    homeFocusSignal: Long = 0L,
    homeViewModel: HomeViewModel = hiltViewModel(),
    programsViewModel: ProgramsViewModel = hiltViewModel(),
    sessionViewModel: AuthStateViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    // Single atomic state guarantees habits and loading flags never skew across frames.
    val homeHabitsState by homeViewModel.habitsState.collectAsStateWithLifecycle()
    val hasLoadedInitialHomeData = homeHabitsState.hasLoadedInitialData
    val habits = homeHabitsState.habits
    val sessionState by sessionViewModel.state.collectAsStateWithLifecycle()
    val currentUser = (sessionState as? SessionState.SignedIn)?.user
    val userId = currentUser?.id
    val displayName = currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "Virtue Member"

    // Post-auth Quick Guide modal is now strictly on-demand from Profile (never a redundant second tour).
    var showOnboarding by remember(userId) { mutableStateOf(false) }
    var recommendedProgramId by remember(userId) {
        mutableStateOf(OnboardingPreferences.getRecommendedProgramForUser(context, userId))
    }
    var showNotificationRationaleDialog by remember(userId) { mutableStateOf(false) }

    // Apply any pre-auth interactive onboarding choices once on first sign-in so Home opens
    // pre-populated and personalized — zero duplicate onboarding tour.
    LaunchedEffect(userId, hasLoadedInitialHomeData) {
        if (userId == null || !hasLoadedInitialHomeData) return@LaunchedEffect
        val pendingDraft = OnboardingPreferences.getPendingDraft(context)
        val alreadyCompleted = OnboardingPreferences.hasCompletedOnboarding(context, userId)

        if (pendingDraft != null) {
            pendingDraft.recommendedProgramId?.let { templateId ->
                OnboardingPreferences.saveRecommendedProgramForUser(context, userId, templateId)
                recommendedProgramId = templateId
            }

            if (!alreadyCompleted && habits.isEmpty()) {
                val cadence = pendingDraft.reminderCadence
                withContext(Dispatchers.IO) {
                    runCatching {
                        val scheduler = HabitReminderScheduler(context.applicationContext)
                        scheduler.setDailyMotivationEnabled(cadence.dailyMotivationEnabled)
                        scheduler.setReminderTime(cadence.primaryHour, cadence.primaryMinute)
                        scheduler.setRemindersEnabled(cadence.remindersEnabled)
                    }
                }
                pendingDraft.starterHabits.forEach { (title, description) ->
                    val alreadyExists = habits.any { it.habit.title.equals(title, ignoreCase = true) }
                    if (!alreadyExists) {
                        val inferredBlock = HabitTimeBlock.inferFromText(title, description)
                        HabitTimeBlockPreferences.setForTitle(context, title, inferredBlock)
                        homeViewModel.addHabit(
                            title = title,
                            description = description,
                            onError = {}
                        )
                    }
                }
            }

            OnboardingPreferences.markOnboardingCompleted(context, userId)
            OnboardingPreferences.clearPendingDraft(context)
        } else if (!alreadyCompleted) {
            OnboardingPreferences.markOnboardingCompleted(context, userId)
        }
    }

    // Enterprise native Android bottom navigation: dedicated Jetpack Navigation Compose NavHost
    // with multi-back-stack state preservation (saveState/restoreState/launchSingleTop) and
    // zero-delay two-frame optimistic bottom-bar commit so tapping a tab highlights immediately
    // on frame 1 before NavHost composes the destination on the next vsync.
    val appViewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current)
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentNavTab = AppTab.fromRoute(navBackStackEntry?.destination?.route)
    var pendingNavTab by remember { mutableStateOf<AppTab?>(null) }
    val selectedTab = pendingNavTab ?: currentNavTab

    var programsFullScreen by remember { mutableStateOf(false) }
    var targetActiveEnrollmentId by remember { mutableStateOf<String?>(null) }
    var navigationLoadingMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentNavTab) {
        if (currentNavTab != AppTab.PROGRAMS) {
            programsFullScreen = false
        }
    }

    LaunchedEffect(pendingNavTab) {
        val target = pendingNavTab ?: return@LaunchedEffect
        if (target == currentNavTab) {
            pendingNavTab = null
            return@LaunchedEffect
        }
        // Let the updated bottom-bar active state paint on this frame before composing the target tab.
        withFrameNanos {}
        tabNavController.navigate(target.route) {
            popUpTo(tabNavController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
        pendingNavTab = null
    }

    val selectTab: (AppTab) -> Unit = remember(tabNavController) {
        { tab ->
            if (tab != AppTab.PROGRAMS) {
                programsFullScreen = false
            }
            pendingNavTab = tab
        }
    }
    val isOnline = rememberInternetConnectivity()
    var showOnlineBanner by remember { mutableStateOf(false) }
    var hasBeenOffline by remember { mutableStateOf(!isOnline) }

    BackHandler(enabled = selectedTab != AppTab.HOME && !programsFullScreen) {
        selectTab(AppTab.HOME)
    }

    // Tapping a notification or home-screen widget brings the user straight to Today on Home.
    LaunchedEffect(homeFocusSignal) {
        if (homeFocusSignal > 0L) {
            programsFullScreen = false
            targetActiveEnrollmentId = null
            navigationLoadingMessage = null
            selectTab(AppTab.HOME)
            homeViewModel.selectDate(LocalDate.now())
        }
    }

    // Request POST_NOTIFICATIONS calmly via a warm Virtue rationale dialog (never cold-firing a
    // raw system prompt on arrival, and respecting users who chose Quiet Mode during onboarding).
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* User choice is respected; reminders can always be managed in Profile. */ }

    LaunchedEffect(userId, showOnboarding, hasLoadedInitialHomeData) {
        if (userId == null || showOnboarding || !hasLoadedInitialHomeData) return@LaunchedEffect
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return@LaunchedEffect
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) return@LaunchedEffect

        // Wait briefly so pre-auth cadence preferences apply and Home settles calmly.
        delay(700L)
        val shouldShowRationale = withContext(Dispatchers.IO) {
            val prefs = context.getSharedPreferences("notification_permission", Context.MODE_PRIVATE)
            if (prefs.getBoolean("requested", false)) return@withContext false
            runCatching { HabitReminderScheduler(context.applicationContext).isRemindersEnabled() }
                .getOrDefault(true)
        }
        if (!shouldShowRationale) return@LaunchedEffect
        showNotificationRationaleDialog = true
    }

    LaunchedEffect(isOnline) {
        if (!isOnline) {
            hasBeenOffline = true
            showOnlineBanner = false
        } else if (hasBeenOffline) {
            showOnlineBanner = true
            delay(2_500)
            showOnlineBanner = false
            hasBeenOffline = false
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .virtueCanvasBackground()
                .statusBarsPadding()
                .padding(top = 2.dp)
        ) {
            // Smoothly animated offline / online connectivity banners
            AnimatedVisibility(
                visible = !isOnline,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                ConnectivityBanner(
                    text = "Offline mode • Local changes will sync automatically",
                    background = VirtueLuxury.TerracottaContainer,
                    accent = VirtueLuxury.TerracottaError
                )
            }
            AnimatedVisibility(
                visible = isOnline && showOnlineBanner,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                ConnectivityBanner(
                    text = "Back online • Cloud sync active",
                    background = VirtueLuxury.SageContainer,
                    accent = VirtueLuxury.BotanicalSage
                )
            }

            // Native Jetpack Navigation Compose NavHost for top-level tabs:
            // Only the active tab lives in composition (zero 4-screen recomposition overhead),
            // while ViewModels stay scoped to App and scroll state is preserved by saveState/restoreState.
            NavHost(
                navController = tabNavController,
                startDestination = AppTab.HOME.route,
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = { ExitTransition.None },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                composable(AppTab.HOME.route) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        HomeTab(
                            modifier = Modifier.widthIn(max = 1100.dp).fillMaxSize(),
                            visible = true,
                            vm = homeViewModel,
                            userDisplayName = displayName,
                            recommendedProgramId = recommendedProgramId,
                            onOpenHistory = { selectTab(AppTab.HISTORY) },
                            onOpenPrograms = {
                                targetActiveEnrollmentId = null
                                selectTab(AppTab.PROGRAMS)
                            },
                            onOpenActiveProgram = { enrollmentId ->
                                targetActiveEnrollmentId = enrollmentId
                                programsFullScreen = true
                                selectTab(AppTab.PROGRAMS)
                            }
                        )
                    }
                }
                composable(AppTab.PROGRAMS.route) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        ProgramsTab(
                            modifier = Modifier.widthIn(max = 1100.dp).fillMaxSize(),
                            visible = true,
                            recommendedProgramId = recommendedProgramId,
                            onFullScreenChange = { programsFullScreen = it },
                            openActiveEnrollmentId = targetActiveEnrollmentId,
                            onConsumedOpenActiveEnrollment = { targetActiveEnrollmentId = null },
                            onNavigationLoadingChange = { navigationLoadingMessage = it },
                            onBackToHome = {
                                programsFullScreen = false
                                targetActiveEnrollmentId = null
                                selectTab(AppTab.HOME)
                            },
                            vm = programsViewModel
                        )
                    }
                }
                composable(AppTab.HISTORY.route) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        HistoryTab(
                            modifier = Modifier.widthIn(max = 1100.dp).fillMaxSize(),
                            visible = true,
                            vm = hiltViewModel(viewModelStoreOwner = appViewModelStoreOwner),
                            onNavigateToHome = { selectTab(AppTab.HOME) }
                        )
                    }
                }
                composable(AppTab.PROFILE.route) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        ProfileTab(
                            modifier = Modifier.widthIn(max = 1100.dp).fillMaxSize(),
                            visible = true,
                            isOnline = isOnline,
                            onSignOut = onSignOut,
                            onAccountDeleted = onSignOut,
                            onOpenHistory = { selectTab(AppTab.HISTORY) },
                            onOpenPrograms = { selectTab(AppTab.PROGRAMS) },
                            onOpenOnboardingTour = {
                                showOnboarding = true
                            },
                            authViewModel = hiltViewModel(viewModelStoreOwner = appViewModelStoreOwner),
                            sessionViewModel = sessionViewModel
                        )
                    }
                }
            }
        }

        // Floating Dribbble-style Liquid Glass Capsule Bottom Navigation Bar
        // Positioned over the scrolling content so cards visibly glide beneath the translucent glass.
        AnimatedVisibility(
            visible = !programsFullScreen,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(tween(220)),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(180))
        ) {
            AppBottomNavigation(
                selectedTab = selectedTab,
                onTabSelected = selectTab
            )
        }

        // Immediate frosted loading veil when navigating back from heavy full-screen flows (e.g. Active Program)
        NavigationTransitionOverlay(message = navigationLoadingMessage)

        // Optional Quick Guide & Starter Ritual Picker opened on-demand from Profile.
        AnimatedVisibility(
            visible = hasLoadedInitialHomeData && showOnboarding,
            enter = fadeIn(tween(280)),
            exit = fadeOut(tween(220))
        ) {
            VirtueOnboardingScreen(
                userDisplayName = displayName,
                existingHabitCount = habits.size,
                onCreateStarterHabit = { title, description ->
                    val alreadyExists = habits.any { it.habit.title.equals(title, ignoreCase = true) }
                    if (!alreadyExists) {
                        val inferredBlock = HabitTimeBlock.inferFromText(title, description)
                        HabitTimeBlockPreferences.setForTitle(context, title, inferredBlock)
                        homeViewModel.addHabit(
                            title = title,
                            description = description,
                            onError = {}
                        )
                    }
                },
                onFinishOnboarding = { openProgramsTab ->
                    OnboardingPreferences.markOnboardingCompleted(context, userId)
                    showOnboarding = false
                    if (openProgramsTab) {
                        selectTab(AppTab.PROGRAMS)
                    }
                }
            )
        }

        if (showNotificationRationaleDialog) {
            AlertDialog(
                onDismissRequest = {
                    showNotificationRationaleDialog = false
                    context.getSharedPreferences("notification_permission", Context.MODE_PRIVATE)
                        .edit().putBoolean("requested", true).apply()
                },
                containerColor = VirtueLuxury.SmokedCard,
                titleContentColor = VirtueLuxury.AlabasterText,
                textContentColor = VirtueLuxury.StoneMuted,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = "Gentle check-ins, never spam",
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                text = {
                    Text(
                        text = "Virtue can send a calm reminder at your chosen time to help keep small promises alive. Rest days are always respected, and you can adjust or pause anytime in Profile.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showNotificationRationaleDialog = false
                            context.getSharedPreferences("notification_permission", Context.MODE_PRIVATE)
                                .edit().putBoolean("requested", true).apply()
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VirtueLuxury.Hearth,
                            contentColor = VirtueLuxury.OnHearth
                        )
                    ) {
                        Text("Allow gentle reminders", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showNotificationRationaleDialog = false
                            context.getSharedPreferences("notification_permission", Context.MODE_PRIVATE)
                                .edit().putBoolean("requested", true).apply()
                        }
                    ) {
                        Text("Not right now", color = VirtueLuxury.StoneMuted)
                    }
                }
            )
        }
    }
}

@Composable
private fun NavigationTransitionOverlay(
    message: String?
) {
    var lastMessage by remember { mutableStateOf("Returning…") }
    if (message != null) {
        lastMessage = message
    }
    val isDark = VirtueLuxury.isDark
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(70)),
        exit = fadeOut(tween(150))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isDark) VirtueGlassTokens.DarkVeilScrim else VirtueGlassTokens.LightVeilScrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (isDark) VirtueLuxury.SmokedCard else VirtueGlassTokens.LightVeilCard,
                border = BorderStroke(
                    1.dp,
                    if (isDark) VirtueLuxury.Hearth.copy(alpha = 0.42f) else VirtueLuxury.GlassBorderStrong
                ),
                shadowElevation = if (isDark) 16.dp else 12.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.2.dp,
                        strokeCap = StrokeCap.Round,
                        color = if (isDark) VirtueLuxury.HearthGlow else VirtueGlassTokens.LightAccentText,
                        trackColor = VirtueLuxury.Hearth.copy(alpha = 0.18f)
                    )
                    Text(
                        text = lastMessage,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = VirtueLuxury.AlabasterText
                    )
                }
            }
        }
    }
}

private data class GlassNavTabSpec(
    val tab: AppTab,
    val label: String,
    val iconRes: Int
)

private val GlassNavTabs = listOf(
    GlassNavTabSpec(AppTab.HOME, "Home", R.drawable.ic_home),
    GlassNavTabSpec(AppTab.PROGRAMS, "Programs", R.drawable.ic_program),
    GlassNavTabSpec(AppTab.HISTORY, "History", R.drawable.ic_history),
    GlassNavTabSpec(AppTab.PROFILE, "Profile", R.drawable.ic_profile)
)

@Composable
private fun AppBottomNavigation(
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val navTab = when (selectedTab) {
        AppTab.HOME -> com.kryphralabs.virtue.habittracker.presentation.components.NavTab.HOME
        AppTab.PROGRAMS -> com.kryphralabs.virtue.habittracker.presentation.components.NavTab.PROGRAMS
        AppTab.HISTORY -> com.kryphralabs.virtue.habittracker.presentation.components.NavTab.HISTORY
        AppTab.PROFILE -> com.kryphralabs.virtue.habittracker.presentation.components.NavTab.PROFILE
    }

    com.kryphralabs.virtue.habittracker.presentation.components.FloatingNavBar(
        selectedTab = navTab,
        onTabSelected = { selected ->
            val targetAppTab = when (selected) {
                com.kryphralabs.virtue.habittracker.presentation.components.NavTab.HOME -> AppTab.HOME
                com.kryphralabs.virtue.habittracker.presentation.components.NavTab.PROGRAMS -> AppTab.PROGRAMS
                com.kryphralabs.virtue.habittracker.presentation.components.NavTab.HISTORY -> AppTab.HISTORY
                com.kryphralabs.virtue.habittracker.presentation.components.NavTab.PROFILE -> AppTab.PROFILE
            }
            onTabSelected(targetAppTab)
        },
        modifier = modifier
    )
}

@Preview(name = "Nav Bar - Dark", showBackground = true, backgroundColor = 0xFF0C110F)
@Composable
private fun AppBottomNavigationDarkPreview() {
    VirtueHabitTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(VirtueLuxury.ForestNight),
            contentAlignment = Alignment.BottomCenter
        ) {
            AppBottomNavigation(
                selectedTab = AppTab.HOME,
                onTabSelected = {}
            )
        }
    }
}

@Preview(name = "Nav Bar - Light Glass", showBackground = true, backgroundColor = 0xFFEFE5D6)
@Composable
private fun AppBottomNavigationLightPreview() {
    VirtueHabitTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .virtueCanvasBackground(),
            contentAlignment = Alignment.BottomCenter
        ) {
            AppBottomNavigation(
                selectedTab = AppTab.HOME,
                onTabSelected = {}
            )
        }
    }
}
