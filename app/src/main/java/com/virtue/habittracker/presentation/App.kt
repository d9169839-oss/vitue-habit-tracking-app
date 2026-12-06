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
import androidx.compose.animation.core.Spring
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.virtue.habittracker.R
import com.virtue.habittracker.presentation.auth.AuthStateViewModel
import com.virtue.habittracker.presentation.auth.AuthViewModel
import com.virtue.habittracker.presentation.auth.SessionState
import com.virtue.habittracker.presentation.history.HistoryViewModel
import com.virtue.habittracker.presentation.home.HomeViewModel
import com.virtue.habittracker.presentation.onboarding.OnboardingPreferences
import com.virtue.habittracker.presentation.onboarding.VirtueOnboardingScreen
import com.virtue.habittracker.presentation.programs.ProgramsTab
import com.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.virtue.habittracker.presentation.theme.VirtueLuxury
import kotlinx.coroutines.delay

private enum class AppTab { HOME, PROGRAMS, HISTORY, PROFILE }

/**
 * App-level composition only: owns tab selection, shared banners and bottom navigation.
 * Each feature screen and the connectivity observer live in focused files.
 */
@Composable
fun App(
    onSignOut: () -> Unit,
    homeViewModel: HomeViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
    authViewModel: AuthViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
    historyViewModel: HistoryViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
    sessionViewModel: AuthStateViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val context = LocalContext.current
    // HomeTab remains composed underneath the splash so its Room Flow can emit the first snapshot.
    val hasLoadedInitialHomeData by homeViewModel.hasLoadedInitialData.collectAsStateWithLifecycle()
    val habits by homeViewModel.habits.collectAsStateWithLifecycle()
    val sessionState by sessionViewModel.state.collectAsStateWithLifecycle()
    val currentUser = (sessionState as? SessionState.SignedIn)?.user
    val userId = currentUser?.id
    val displayName = currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "Virtue Member"

    var showOnboarding by remember(userId) {
        mutableStateOf(!OnboardingPreferences.hasCompletedOnboarding(context, userId))
    }
    var isManualTourReplay by remember(userId) { mutableStateOf(false) }

    // Returning users who already have habits synced from cloud should not be interrupted
    // by the first-time starter ritual picker when signing in on a new device.
    LaunchedEffect(userId, hasLoadedInitialHomeData, habits.size, isManualTourReplay) {
        if (hasLoadedInitialHomeData && habits.isNotEmpty() && showOnboarding && !isManualTourReplay) {
            OnboardingPreferences.markOnboardingCompleted(context, userId)
            showOnboarding = false
        }
    }

    var selectedTab by remember { mutableStateOf(AppTab.HOME) }
    var programsFullScreen by remember { mutableStateOf(false) }
    var targetActiveEnrollmentId by remember { mutableStateOf<String?>(null) }
    val isOnline = rememberInternetConnectivity()
    var showOnlineBanner by remember { mutableStateOf(false) }
    var hasBeenOffline by remember { mutableStateOf(!isOnline) }

    // Request POST_NOTIFICATIONS only after the user is signed in, finished onboarding,
    // and landed on Home — never during cold start or auth screens.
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
        prefs.edit().putBoolean("requested", true).apply()
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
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
                .background(VirtueLuxury.ForestNight)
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

            // All destinations stay composed to preserve their state and fast tab switching.
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                HomeTab(
                    modifier = Modifier.widthIn(max = 1100.dp).fillMaxSize(),
                    visible = selectedTab == AppTab.HOME,
                    vm = homeViewModel,
                    historyViewModel = historyViewModel,
                    onOpenHistory = { selectedTab = AppTab.HISTORY },
                    onOpenPrograms = {
                        targetActiveEnrollmentId = null
                        selectedTab = AppTab.PROGRAMS
                    },
                    onOpenActiveProgram = { enrollmentId ->
                        targetActiveEnrollmentId = enrollmentId
                        programsFullScreen = true
                        selectedTab = AppTab.PROGRAMS
                    }
                )
                HistoryTab(
                    modifier = Modifier.widthIn(max = 1100.dp).fillMaxSize(),
                    visible = selectedTab == AppTab.HISTORY,
                    vm = historyViewModel,
                    onNavigateToHome = { selectedTab = AppTab.HOME }
                )
                ProgramsTab(
                    modifier = Modifier.widthIn(max = 1100.dp).fillMaxSize(),
                    visible = selectedTab == AppTab.PROGRAMS,
                    onFullScreenChange = { programsFullScreen = it },
                    openActiveEnrollmentId = targetActiveEnrollmentId,
                    onConsumedOpenActiveEnrollment = { targetActiveEnrollmentId = null },
                    onBackToHome = {
                        programsFullScreen = false
                        targetActiveEnrollmentId = null
                        selectedTab = AppTab.HOME
                    }
                )
                ProfileTab(
                    modifier = Modifier.widthIn(max = 1100.dp).fillMaxSize(),
                    visible = selectedTab == AppTab.PROFILE,
                    onSignOut = onSignOut,
                    onAccountDeleted = onSignOut,
                    onOpenHistory = { selectedTab = AppTab.HISTORY },
                    onOpenPrograms = { selectedTab = AppTab.PROGRAMS },
                    onOpenOnboardingTour = {
                        isManualTourReplay = true
                        showOnboarding = true
                    },
                    authViewModel = authViewModel
                )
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
                onTabSelected = { selectedTab = it }
            )
        }

        // Home renders immediately with skeleton placeholders while habits load—never re-shows a second splash.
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
                        homeViewModel.addHabit(
                            title = title,
                            description = description,
                            onError = {}
                        )
                    }
                },
                onFinishOnboarding = { openProgramsTab ->
                    OnboardingPreferences.markOnboardingCompleted(context, userId)
                    isManualTourReplay = false
                    showOnboarding = false
                    if (openProgramsTab) {
                        selectedTab = AppTab.PROGRAMS
                    }
                }
            )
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
        Color(0xFF141B17).copy(alpha = 0.72f)
    } else {
        Color(0xFFFDFBF7).copy(alpha = 0.90f)
    }
    val glassSheenColors = if (isDark) {
        listOf(
            Color(0xFFF2EDE4).copy(alpha = 0.12f),
            Color(0xFFF2EDE4).copy(alpha = 0.03f),
            VirtueLuxury.Hearth.copy(alpha = 0.08f)
        )
    } else {
        listOf(
            Color.White.copy(alpha = 0.65f),
            Color(0xFFF5F1E9).copy(alpha = 0.18f),
            VirtueLuxury.Hearth.copy(alpha = 0.07f)
        )
    }
    val glassRimColors = if (isDark) {
        listOf(
            Color(0xFFF2EDE4).copy(alpha = 0.30f),
            Color.White.copy(alpha = 0.06f),
            VirtueLuxury.Hearth.copy(alpha = 0.16f)
        )
    } else {
        listOf(
            Color.White.copy(alpha = 0.85f),
            VirtueLuxury.GlassBorder,
            VirtueLuxury.Hearth.copy(alpha = 0.24f)
        )
    }
    val shadowAmbient = if (isDark) Color.Black.copy(alpha = 0.80f) else Color(0xFF1B2620).copy(alpha = 0.18f)
    val shadowSpot = if (isDark) Color.Black.copy(alpha = 0.90f) else Color(0xFF1B2620).copy(alpha = 0.24f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        VirtueLuxury.ForestNight.copy(alpha = 0.62f),
                        VirtueLuxury.ForestNight.copy(alpha = 0.88f)
                    )
                )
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
                    elevation = if (isDark) 24.dp else 14.dp,
                    shape = outerCapsuleShape,
                    ambientColor = shadowAmbient,
                    spotColor = shadowSpot
                )
                .clip(outerCapsuleShape)
                // Layer 1: Translucent crystal glass base (smoked forest dark / frosted porcelain light)
                .background(glassBaseColor)
                // Layer 2: Diagonal liquid-glass specular refraction sheen
                .background(
                    brush = Brush.linearGradient(
                        colors = glassSheenColors,
                        start = Offset(0f, 0f),
                        end = Offset(520f, 190f)
                    )
                )
                // Layer 3: 1dp optical rim catch-light
                .border(
                    BorderStroke(
                        width = 1.dp,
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
                        targetValue = if (isSelected) {
                            VirtueLuxury.HearthGlow
                        } else {
                            VirtueLuxury.AlabasterText.copy(alpha = if (isDark) 0.52f else 0.56f)
                        },
                        animationSpec = tween(220),
                        label = "glassNavIconTint"
                    )

                    Box(
                        modifier = Modifier
                            .height(if (layout.isCompact) 42.dp else 50.dp)
                            .clip(CircleShape)
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .background(
                                            brush = Brush.linearGradient(
                                                colors = listOf(
                                                    VirtueLuxury.Hearth.copy(alpha = if (isDark) 0.22f else 0.16f),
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
                                                        VirtueLuxury.HearthGlow.copy(alpha = if (isDark) 0.44f else 0.34f),
                                                        VirtueLuxury.GlassBorderSubtle
                                                    )
                                                )
                                            ),
                                            shape = CircleShape
                                        )
                                } else {
                                    Modifier
                                }
                            )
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
                                    if (layout.isCompact) 13.dp else 16.dp
                                } else {
                                    if (layout.isCompact) 11.dp else 14.dp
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
                                    color = VirtueLuxury.AlabasterText,
                                    fontSize = if (layout.isCompact) 11.5.sp else 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.3.sp,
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

@Preview(name = "Nav Bar - Light", showBackground = true, backgroundColor = 0xFFF5F1E9)
@Composable
private fun AppBottomNavigationLightPreview() {
    VirtueHabitTheme(darkTheme = false) {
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
