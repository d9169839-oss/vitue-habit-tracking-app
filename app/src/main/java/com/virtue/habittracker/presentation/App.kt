package com.virtue.habittracker.presentation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import java.time.LocalDate
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.virtue.habittracker.R
import com.virtue.habittracker.presentation.auth.AuthStateViewModel
import com.virtue.habittracker.presentation.auth.SessionState
import com.virtue.habittracker.presentation.home.HabitTimeBlock
import com.virtue.habittracker.presentation.home.HabitTimeBlockPreferences
import com.virtue.habittracker.presentation.home.HomeViewModel
import com.virtue.habittracker.presentation.onboarding.OnboardingPreferences
import com.virtue.habittracker.presentation.onboarding.VirtueOnboardingScreen
import com.virtue.habittracker.presentation.programs.ProgramsTab
import com.virtue.habittracker.presentation.theme.VirtueGlassTokens
import com.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.virtue.habittracker.presentation.theme.VirtueLuxury
import com.virtue.habittracker.presentation.theme.virtueCanvasBackground
import com.virtue.habittracker.reminders.HabitReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private enum class AppTab { HOME, PROGRAMS, HISTORY, PROFILE }

/**
 * App-level composition only: owns tab selection, shared banners and bottom navigation.
 * Each feature screen and the connectivity observer live in focused files.
 */
@Composable
fun App(
    onSignOut: () -> Unit,
    homeFocusSignal: Long = 0L,
    homeViewModel: HomeViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
    sessionViewModel: AuthStateViewModel = androidx.hilt.navigation.compose.hiltViewModel()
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

    var selectedTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    // Lazily mount each tab only once visited, then keep it warm in a zero-overdraw GPU layer.
    // Cold start only composes HOME (zero startup RAM bloat), while switching between tabs is
    // an instant <16ms RenderThread crossfade with zero Compose tree teardown/re-inflation.
    val mountedTabs = remember { mutableStateListOf(AppTab.HOME) }
    LaunchedEffect(selectedTab) {
        if (selectedTab !in mountedTabs) mountedTabs.add(selectedTab)
    }
    var programsFullScreen by remember { mutableStateOf(false) }
    var targetActiveEnrollmentId by remember { mutableStateOf<String?>(null) }
    var navigationLoadingMessage by remember { mutableStateOf<String?>(null) }
    val selectTab: (AppTab) -> Unit = { tab ->
        if (tab !in mountedTabs) mountedTabs.add(tab)
        if (tab != AppTab.PROGRAMS) {
            programsFullScreen = false
        }
        selectedTab = tab
    }
    val isOnline = rememberInternetConnectivity()
    var showOnlineBanner by remember { mutableStateOf(false) }
    var hasBeenOffline by remember { mutableStateOf(!isOnline) }

    // Tapping a notification or home-screen widget brings the user straight to Today on Home.
    LaunchedEffect(homeFocusSignal) {
        if (homeFocusSignal > 0L) {
            programsFullScreen = false
            targetActiveEnrollmentId = null
            navigationLoadingMessage = null
            selectedTab = AppTab.HOME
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

        val prefs = context.getSharedPreferences("notification_permission", Context.MODE_PRIVATE)
        if (prefs.getBoolean("requested", false)) return@LaunchedEffect
        // Wait briefly so pre-auth cadence preferences apply and Home settles calmly.
        delay(700L)
        val wantsReminders = withContext(Dispatchers.IO) {
            runCatching { HabitReminderScheduler(context.applicationContext).isRemindersEnabled() }
                .getOrDefault(true)
        }
        if (!wantsReminders) return@LaunchedEffect
        showNotificationRationaleDialog = true
    }

    // Whenever the user is on any tab other than HOME, pressing Back returns to HOME.
    // When on HOME, BackHandler is disabled so system Back exits/closes the app.
    BackHandler(enabled = selectedTab != AppTab.HOME && !showOnboarding) {
        selectedTab = AppTab.HOME
        programsFullScreen = false
        targetActiveEnrollmentId = null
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

            // Lazy-mounted warm tab host with silky 160ms GPU crossfade + subtle scale settle.
            // Inactive tabs skip GPU drawing completely, hide accessibility semantics from TalkBack,
            // and never receive touch pass-through from the active foreground tab.
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                if (AppTab.HOME in mountedTabs) {
                    TabTransitionContainer(
                        isSelected = selectedTab == AppTab.HOME,
                        animateInitialEnter = false
                    ) {
                        HomeTab(
                            modifier = Modifier.widthIn(max = 1100.dp).fillMaxSize(),
                            visible = selectedTab == AppTab.HOME,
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
                if (AppTab.PROGRAMS in mountedTabs) {
                    TabTransitionContainer(
                        isSelected = selectedTab == AppTab.PROGRAMS,
                        animateInitialEnter = true
                    ) {
                        ProgramsTab(
                            modifier = Modifier.widthIn(max = 1100.dp).fillMaxSize(),
                            visible = selectedTab == AppTab.PROGRAMS,
                            recommendedProgramId = recommendedProgramId,
                            onFullScreenChange = { programsFullScreen = it },
                            openActiveEnrollmentId = targetActiveEnrollmentId,
                            onConsumedOpenActiveEnrollment = { targetActiveEnrollmentId = null },
                            onNavigationLoadingChange = { navigationLoadingMessage = it },
                            onBackToHome = {
                                programsFullScreen = false
                                targetActiveEnrollmentId = null
                                selectTab(AppTab.HOME)
                            }
                        )
                    }
                }
                if (AppTab.HISTORY in mountedTabs) {
                    TabTransitionContainer(
                        isSelected = selectedTab == AppTab.HISTORY,
                        animateInitialEnter = true
                    ) {
                        HistoryTab(
                            modifier = Modifier.widthIn(max = 1100.dp).fillMaxSize(),
                            visible = selectedTab == AppTab.HISTORY,
                            onNavigateToHome = { selectTab(AppTab.HOME) }
                        )
                    }
                }
                if (AppTab.PROFILE in mountedTabs) {
                    TabTransitionContainer(
                        isSelected = selectedTab == AppTab.PROFILE,
                        animateInitialEnter = true
                    ) {
                        ProfileTab(
                            modifier = Modifier.widthIn(max = 1100.dp).fillMaxSize(),
                            visible = selectedTab == AppTab.PROFILE,
                            isOnline = isOnline,
                            onSignOut = onSignOut,
                            onAccountDeleted = onSignOut,
                            onOpenHistory = { selectTab(AppTab.HISTORY) },
                            onOpenPrograms = { selectTab(AppTab.PROGRAMS) },
                            onOpenOnboardingTour = {
                                showOnboarding = true
                            }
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
private fun TabTransitionContainer(
    isSelected: Boolean,
    animateInitialEnter: Boolean,
    content: @Composable () -> Unit
) {
    var entered by remember { mutableStateOf(!animateInitialEnter) }
    LaunchedEffect(Unit) {
        if (!entered) entered = true
    }
    val showTab = isSelected && entered
    val tabAlpha by animateFloatAsState(
        targetValue = if (showTab) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (showTab) 160 else 110,
            easing = FastOutSlowInEasing
        ),
        label = "tabTransitionAlpha"
    )
    val tabScale by animateFloatAsState(
        targetValue = if (showTab) 1f else 0.985f,
        animationSpec = tween(
            durationMillis = if (showTab) 160 else 110,
            easing = FastOutSlowInEasing
        ),
        label = "tabTransitionScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(if (isSelected) 1f else 0f)
            .graphicsLayer {
                alpha = tabAlpha
                scaleX = tabScale
                scaleY = tabScale
            }
            .drawWithContent {
                if (tabAlpha > 0.005f) drawContent()
            }
            .then(
                if (isSelected) {
                    // Stops hit-test pass-through to inactive tabs at zIndex 0 without intercepting child gestures.
                    Modifier.pointerInput(Unit) {}
                } else {
                    Modifier.clearAndSetSemantics {}
                }
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        content()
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
    val haptics = LocalHapticFeedback.current
    val isDark = VirtueLuxury.isDark
    val layout = VirtueLuxury.layout
    val outerCapsuleShape = CircleShape

    val glassBaseColor = if (isDark) {
        VirtueGlassTokens.DarkNavOuterGlass
    } else {
        VirtueGlassTokens.LightNavOuterGlass
    }
    val glassSheenColors = if (isDark) {
        listOf(
            VirtueGlassTokens.DarkNavSheenTop,
            VirtueGlassTokens.DarkNavSheenMid,
            VirtueLuxury.Hearth.copy(alpha = 0.08f)
        )
    } else {
        listOf(
            Color.White.copy(alpha = 0.50f),
            VirtueGlassTokens.LightNavSheenMid,
            Color.White.copy(alpha = 0.30f)
        )
    }
    val glassRimColors = if (isDark) {
        listOf(
            VirtueGlassTokens.DarkNavRimTop,
            Color.White.copy(alpha = 0.06f),
            VirtueLuxury.Hearth.copy(alpha = 0.16f)
        )
    } else {
        listOf(
            VirtueGlassTokens.LightNavRimTop,
            VirtueGlassTokens.LightNavRimMid,
            VirtueGlassTokens.LightNavRimBottom
        )
    }
    val shadowAmbient = if (isDark) Color.Black.copy(alpha = 0.80f) else VirtueGlassTokens.LightGlassShadowAmbient
    val shadowSpot = if (isDark) Color.Black.copy(alpha = 0.90f) else VirtueGlassTokens.LightGlassShadowSpot

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isDark) {
                    Modifier.background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                VirtueLuxury.ForestNight.copy(alpha = 0.62f),
                                VirtueLuxury.ForestNight.copy(alpha = 0.88f)
                            )
                        )
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = layout.bottomNavHorizontalPadding,
                    vertical = layout.bottomNavVerticalPadding
                )
                .height(layout.bottomNavHeight)
                .shadow(
                    elevation = if (isDark) 24.dp else 16.dp,
                    shape = outerCapsuleShape,
                    ambientColor = shadowAmbient,
                    spotColor = shadowSpot
                )
                .clip(outerCapsuleShape)
                // Layer 1: Translucent crystal glass base (smoked forest dark / milky frosted silk light)
                .background(glassBaseColor)
                // Layer 2: Diagonal liquid-glass specular refraction sheen
                .background(
                    brush = Brush.linearGradient(
                        colors = glassSheenColors,
                        start = Offset(0f, 0f),
                        end = Offset(520f, 190f)
                    )
                )
                // Layer 3: Optical specular glass rim catch-light
                .border(
                    BorderStroke(
                        width = if (isDark) 1.dp else 1.2.dp,
                        brush = Brush.verticalGradient(colors = glassRimColors)
                    ),
                    shape = outerCapsuleShape
                )
                .padding(
                    horizontal = if (layout.isCompact) 6.dp else 8.dp,
                    vertical = if (layout.isCompact) 5.dp else 7.dp
                )
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassNavTabs.forEach { spec ->
                    val isSelected = selectedTab == spec.tab
                    val iconTint by animateColorAsState(
                        targetValue = when {
                            isSelected && isDark -> VirtueLuxury.HearthGlow
                            isSelected -> VirtueGlassTokens.LightAccentText
                            isDark -> VirtueLuxury.AlabasterText.copy(alpha = 0.52f)
                            else -> VirtueLuxury.AlabasterText.copy(alpha = 0.66f)
                        },
                        animationSpec = tween(220),
                        label = "glassNavIconTint"
                    )

                    val selectedPillModifier = when {
                        isSelected && isDark -> Modifier
                            .clip(CircleShape)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        VirtueLuxury.Hearth.copy(alpha = 0.22f),
                                        VirtueLuxury.BotanicalSage.copy(alpha = 0.08f)
                                    )
                                ),
                                shape = CircleShape
                            )
                            .border(
                                BorderStroke(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            VirtueLuxury.HearthGlow.copy(alpha = 0.44f),
                                            VirtueLuxury.GlassBorderSubtle
                                        )
                                    )
                                ),
                                shape = CircleShape
                            )
                        isSelected -> Modifier
                            .shadow(
                                elevation = 8.dp,
                                shape = CircleShape,
                                ambientColor = VirtueGlassTokens.LightGlassShadowAmbient,
                                spotColor = VirtueGlassTokens.LightGlassShadowSpot
                            )
                            .clip(CircleShape)
                            .background(VirtueGlassTokens.LightNavActivePill, CircleShape)
                            .border(1.dp, Color.White, CircleShape)
                        else -> Modifier.clip(CircleShape)
                    }

                    Box(
                        modifier = Modifier
                            .height(if (layout.isCompact) 42.dp else 50.dp)
                            .then(selectedPillModifier)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = {
                                    if (!isSelected) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onTabSelected(spec.tab)
                                    }
                                }
                            )
                            .animateContentSize(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                            .padding(
                                horizontal = if (isSelected) {
                                    if (layout.isCompact) 14.dp else 18.dp
                                } else {
                                    if (layout.isCompact) 11.dp else 15.dp
                                },
                                vertical = if (layout.isCompact) 7.dp else 10.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(spec.iconRes),
                                contentDescription = spec.label,
                                tint = iconTint,
                                modifier = Modifier.size(if (layout.isCompact) 18.dp else 20.dp)
                            )
                            if (isSelected) {
                                Spacer(Modifier.width(if (layout.isCompact) 6.dp else 8.dp))
                                Text(
                                    text = spec.label,
                                    color = if (isDark) VirtueLuxury.AlabasterText else VirtueGlassTokens.LightAccentText,
                                    fontSize = if (layout.isCompact) 11.5.sp else 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.2.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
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
