package com.kryphralabs.virtue.habittracker.presentation

import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import java.time.LocalDate
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.kryphralabs.virtue.habittracker.presentation.components.FloatingNavBar
import com.kryphralabs.virtue.habittracker.presentation.components.NavTab
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramStatus
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.presentation.auth.AuthStateViewModel
import com.kryphralabs.virtue.habittracker.presentation.auth.SessionState
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlock
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlockPreferences
import com.kryphralabs.virtue.habittracker.presentation.home.HomeViewModel
import com.kryphralabs.virtue.habittracker.presentation.navigation.KeepAliveTabs
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingPreferences
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingSuggestions
import com.kryphralabs.virtue.habittracker.presentation.onboarding.VirtueOnboardingScreen
import com.kryphralabs.virtue.habittracker.presentation.programs.ProgramsTab
import com.kryphralabs.virtue.habittracker.presentation.programs.ProgramsViewModel
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueGlassTokens
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLuxury
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueCanvasBackground
import com.kryphralabs.virtue.habittracker.reminders.HabitReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private const val DATA_WAIT_MILLIS = 1_200L

private enum class AppTab { HOME, PROGRAMS, HISTORY, PROFILE }

/**
 * App-level composition only: owns the bottom tabs, shared banners, and
 * floating bottom navigation chrome.
 */
@Composable
fun App(
    onSignOut: () -> Unit,
    homeFocusSignal: Long = 0L,
    onReady: () -> Unit = {},
    homeViewModel: HomeViewModel = hiltViewModel(),
    programsViewModel: ProgramsViewModel = hiltViewModel(),
    sessionViewModel: AuthStateViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val programsState by programsViewModel.uiState.collectAsStateWithLifecycle()
    val activePlans = remember(programsState.programs) {
        programsState.programs.filter { it.enrollment.status == ProgramStatus.ACTIVE }
    }
    // Single atomic state guarantees habits and loading flags never skew across frames.
    val homeHabitsState by homeViewModel.habitsState.collectAsStateWithLifecycle()
    val hasLoadedInitialHomeData = homeHabitsState.hasLoadedInitialData
    val habits = homeHabitsState.habits
    val sessionState by sessionViewModel.state.collectAsStateWithLifecycle()
    val currentUser = (sessionState as? SessionState.SignedIn)?.user
    val userId = currentUser?.id
    val displayName = currentUser?.displayName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.app_virtue_member)

    // Post-auth Quick Guide modal is now strictly on-demand from Profile (never a redundant second tour).
    var showOnboarding by remember(userId) { mutableStateOf(false) }
    var recommendedProgramId by remember(userId) {
        mutableStateOf(OnboardingPreferences.getRecommendedProgramForUser(context, userId))
    }
    val pendingAnswers by remember { OnboardingPreferences.answers(context) }.collectAsStateWithLifecycle()
    var isFirstVisit by remember(userId) {
        mutableStateOf(userId != null && OnboardingPreferences.isFirstVisit(context, userId))
    }
    val hasLoadedEverything = userId != null && hasLoadedInitialHomeData && !programsState.isInitialLoading
    LaunchedEffect(hasLoadedInitialHomeData, programsState.isInitialLoading) {
        if (hasLoadedInitialHomeData && !programsState.isInitialLoading) onReady()
    }
    var isAddingAnswers by remember { mutableStateOf(false) }

    // Puts the first day into the account. Whatever cannot be saved stays on the phone for next time.
    LaunchedEffect(userId, hasLoadedEverything, isAddingAnswers, pendingAnswers?.isNewAccount) {
        val answers = pendingAnswers ?: return@LaunchedEffect
        if (userId == null || !hasLoadedEverything || !(answers.isNewAccount || isAddingAnswers)) return@LaunchedEffect
        if (answers.isNewAccount) {
            isFirstVisit = true
            OnboardingPreferences.setFirstVisit(context, userId, true)
            withContext(Dispatchers.IO) {
                runCatching {
                    val scheduler = HabitReminderScheduler(context.applicationContext)
                    answers.reminder?.let { scheduler.setReminderTime(it.hour, it.minute) }
                    // One message a day, as promised, and none for people who were never asked.
                    scheduler.setDailyMotivationEnabled(false)
                    scheduler.setRemindersEnabled(answers.wantsReminder)
                }
            }
        }
        val existing = habits.map { it.habit.title.lowercase() }.toSet()
        val isSaved = !answers.hasContent || answers.chosenHabits
            .filterNot { it.title.lowercase() in existing }
            .map { habit ->
                HabitTimeBlockPreferences.setForTitle(context, habit.title, habit.block)
                homeViewModel.addHabitAndWait(habit.title)
            }
            .all { it }
        if (!isSaved) return@LaunchedEffect
        answers.plan?.takeIf { answers.hasContent }?.let { plan ->
            OnboardingPreferences.saveRecommendedProgramForUser(context, userId, plan.id)
            if (activePlans.none { it.enrollment.templateId == plan.id }) {
                programsViewModel.startProgram(
                    plan.id,
                    LocalDate.now().toEpochDay(),
                    OnboardingSuggestions.preferencesFor(plan, answers.minutes)
                )
            }
        }
        isAddingAnswers = false
        OnboardingPreferences.clearAnswers(context)
    }

    // Answers that were never finished say nothing about an account that already exists.
    LaunchedEffect(userId, pendingAnswers) {
        val answers = pendingAnswers
        if (userId != null && answers != null && !answers.isNewAccount && !answers.hasContent) {
            OnboardingPreferences.clearAnswers(context)
        }
    }

    val appViewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current)
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.HOME) }

    var programsFullScreen by remember { mutableStateOf(false) }
    var targetActiveEnrollmentId by remember { mutableStateOf<String?>(null) }
    var navigationLoadingMessage by remember { mutableStateOf<String?>(null) }

    val selectTab: (AppTab) -> Unit = { tab ->
        if (tab != AppTab.PROGRAMS) programsFullScreen = false
        selectedTab = tab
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

    // Building Home costs far more than reading its data, so it is built once, with the data in it. The
    // logo covers this moment. If the data takes long, as on a first sync, Home shows its loading state.
    var hasWaitedForData by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(DATA_WAIT_MILLIS)
        hasWaitedForData = true
    }
    val canShowContent = hasWaitedForData || (hasLoadedInitialHomeData && !programsState.isInitialLoading)

    Box(Modifier.fillMaxSize()) {
        // Kept as a finished picture, so scrolling does not paint the full-screen glows on every frame.
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .virtueCanvasBackground()
        )
        if (!canShowContent) return@Box
        Column(
            Modifier
                .fillMaxSize()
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
                    text = stringResource(R.string.app_offline_mode_local_changes_will),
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
                    text = stringResource(R.string.app_back_online_cloud_sync_active),
                    background = VirtueLuxury.SageContainer,
                    accent = VirtueLuxury.BotanicalSage
                )
            }

            KeepAliveTabs(
                selected = selectedTab,
                tabs = AppTab.entries,
                canPreload = hasLoadedInitialHomeData,
                resetKey = homeFocusSignal,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { tab, isShown ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    when (tab) {
                        AppTab.HOME -> HomeTab(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
                            vm = homeViewModel,
                            userDisplayName = displayName,
                            activePlans = activePlans,
                            isFirstVisit = isFirstVisit,
                            onFirstVisitDone = {
                                isFirstVisit = false
                                userId?.let { OnboardingPreferences.setFirstVisit(context, it, false) }
                            },
                            onOpenActiveProgram = { enrollmentId ->
                                targetActiveEnrollmentId = enrollmentId
                                programsFullScreen = true
                                selectTab(AppTab.PROGRAMS)
                            }
                        )
                        AppTab.PROGRAMS -> ProgramsTab(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
                            visible = isShown,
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
                        AppTab.HISTORY -> HistoryTab(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
                            vm = hiltViewModel(viewModelStoreOwner = appViewModelStoreOwner),
                            onNavigateToHome = { selectTab(AppTab.HOME) }
                        )
                        AppTab.PROFILE -> ProfileTab(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
                            isOnline = isOnline,
                            onSignOut = onSignOut,
                            onAccountDeleted = onSignOut,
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
            FloatingNavBar(
                selectedTab = selectedTab.navTab,
                onTabSelected = { tab -> selectTab(AppTab.entries.first { it.navTab == tab }) }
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
                    showOnboarding = false
                    if (openProgramsTab) {
                        selectTab(AppTab.PROGRAMS)
                    }
                }
            )
        }

        val answers = pendingAnswers
        if (hasLoadedEverything && answers != null && answers.hasContent && !answers.isNewAccount && !isAddingAnswers) {
            AlertDialog(
                onDismissRequest = { OnboardingPreferences.clearAnswers(context) },
                title = { Text(stringResource(R.string.add_answers_title), style = MaterialTheme.typography.headlineSmall) },
                text = {
                    val names = answers.chosenHabits.map { it.title } + listOfNotNull(answers.plan?.title)
                    Text(names.joinToString("\n"), style = MaterialTheme.typography.bodyMedium)
                },
                confirmButton = {
                    TextButton(onClick = { isAddingAnswers = true }) {
                        Text(stringResource(R.string.add_answers_yes), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { OnboardingPreferences.clearAnswers(context) }) {
                        Text(stringResource(R.string.add_answers_no))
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
    val defaultMessage = stringResource(R.string.app_returning)
    var lastMessage by remember { mutableStateOf(defaultMessage) }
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

private val AppTab.navTab: NavTab
    get() = when (this) {
        AppTab.HOME -> NavTab.HOME
        AppTab.PROGRAMS -> NavTab.PROGRAMS
        AppTab.HISTORY -> NavTab.HISTORY
        AppTab.PROFILE -> NavTab.PROFILE
    }
