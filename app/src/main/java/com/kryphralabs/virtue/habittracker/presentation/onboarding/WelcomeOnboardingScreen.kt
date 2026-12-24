package com.kryphralabs.virtue.habittracker.presentation.onboarding

import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLuxury
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueCanvasBackground
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueGlassCard

/**
 * Empathetic, goal-personalized 4-step First-Install Onboarding Experience.
 *
 * Replaces static brochure slides with a warm 60-second conversation:
 * 1. Welcome + interactive tactile "first win" micro-ritual.
 * 2. Empathetic intake ("What feels heaviest right now?") with instant human reassurance.
 * 3. Tailored tiny starter rituals (2 pre-selected) + matched guided plan preview.
 * 4. Gentle check-in rhythm choice + personalized Sanctuary summary before saving an account.
 */
@Composable
fun WelcomeOnboardingScreen(
    onCompleteSetup: (OnboardingSanctuaryDraft) -> Unit,
    onSignIn: () -> Unit,
    onSkip: () -> Unit
) {
    val totalSteps = 4
    var currentStep by remember { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current
    val resources = LocalResources.current

    var triedFirstBreath by remember { mutableStateOf(false) }
    val selectedFocusAreas = remember { mutableStateListOf<OnboardingFocusArea>() }
    val selectedHabitTitles = remember { mutableStateListOf<Int>() }
    var hasEditedHabitSelection by remember { mutableStateOf(false) }
    var reminderCadence by remember { mutableStateOf(OnboardingReminderCadence.EVENING_ONLY) }

    val tailoredTemplates = remember(selectedFocusAreas.toList()) {
        OnboardingRecommendations.recommendedStarterHabitsFor(selectedFocusAreas.toList())
    }
    val primaryFocus = remember(selectedFocusAreas.toList()) {
        OnboardingRecommendations.primaryRecommendedFocus(selectedFocusAreas.toList())
    }

    // Keep default 2 tiny rituals aligned with the user's chosen focus until they customize manually.
    LaunchedEffect(tailoredTemplates) {
        if (!hasEditedHabitSelection) {
            selectedHabitTitles.clear()
            selectedHabitTitles.addAll(OnboardingRecommendations.defaultSelectedHabitTitles(tailoredTemplates))
        } else {
            val validTitles = tailoredTemplates.map { it.title }.toSet()
            selectedHabitTitles.retainAll { it in validTitles }
            if (selectedHabitTitles.isEmpty()) {
                selectedHabitTitles.addAll(OnboardingRecommendations.defaultSelectedHabitTitles(tailoredTemplates))
            }
        }
    }

    BackHandler(enabled = currentStep > 0) {
        currentStep--
    }

    fun finishWithDraft() {
        val chosenPairs = tailoredTemplates
            .filter { it.title in selectedHabitTitles }
            .map { resources.getString(it.title) to resources.getString(it.description) }
        val draft = OnboardingSanctuaryDraft(
            focusAreaIds = selectedFocusAreas.map { it.id },
            starterHabits = chosenPairs,
            recommendedProgramId = primaryFocus.recommendedProgramId,
            reminderCadence = reminderCadence,
            completedPreAuthSetup = true
        )
        onCompleteSetup(draft)
    }

    val isDark = VirtueLuxury.isDark
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .virtueCanvasBackground()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        val horizontalPad = if (maxWidth < 360.dp) 18.dp else 24.dp
        val isCompactHeight = maxHeight < 700.dp

        // Subtle warm ambient glow at top of canvas
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(340.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            VirtueLuxury.Hearth.copy(alpha = 0.10f),
                            VirtueLuxury.BotanicalSage.copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar: Brand Crest + Step Progress / Skip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPad, vertical = if (isCompactHeight) 10.dp else 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_virtue_logo),
                        contentDescription = stringResource(R.string.welcome_virtue_crest),
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = stringResource(R.string.welcome_virtue),
                        color = VirtueLuxury.AlabasterText,
                        fontFamily = VirtueLuxury.EditorialSerif,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 4.sp
                    )
                }

                TextButton(onClick = onSkip) {
                    Text(
                        text = stringResource(R.string.welcome_skip),
                        color = VirtueLuxury.StoneMuted,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Animated Step Content
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    fadeIn(tween(240, easing = FastOutSlowInEasing)) togetherWith fadeOut(tween(170))
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "welcomeOnboardingStep"
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = horizontalPad,
                            vertical = if (isCompactHeight) 6.dp else 10.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 14.dp else 18.dp)
                ) {
                    when (step) {
                        0 -> WarmWelcomeStep(
                            triedFirstBreath = triedFirstBreath,
                            onTryFirstBreath = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                triedFirstBreath = !triedFirstBreath
                            }
                        )
                        1 -> FocusIntakeStep(
                            selectedFocusAreas = selectedFocusAreas,
                            onToggleFocus = { area ->
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (selectedFocusAreas.contains(area)) {
                                    selectedFocusAreas.remove(area)
                                } else {
                                    if (selectedFocusAreas.size >= 2) {
                                        selectedFocusAreas.removeAt(0)
                                    }
                                    selectedFocusAreas.add(area)
                                }
                                hasEditedHabitSelection = false
                            }
                        )
                        2 -> CuratedTinyRitualsStep(
                            primaryFocus = primaryFocus,
                            templates = tailoredTemplates,
                            selectedTitles = selectedHabitTitles,
                            onToggleHabit = { title ->
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                hasEditedHabitSelection = true
                                if (selectedHabitTitles.contains(title)) {
                                    selectedHabitTitles.remove(title)
                                } else {
                                    selectedHabitTitles.add(title)
                                }
                            }
                        )
                        else -> GentleCheckInAndReadyStep(
                            selectedCount = selectedHabitTitles.size,
                            primaryFocus = primaryFocus,
                            selectedCadence = reminderCadence,
                            onSelectCadence = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                reminderCadence = it
                            }
                        )
                    }
                }
            }

            // Bottom Action Dock: Stepper Pills + Primary CTA + Returning User Sign-In
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = VirtueLuxury.SmokedSurface,
                border = BorderStroke(1.dp, VirtueLuxury.GlassBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = horizontalPad,
                            vertical = if (isCompactHeight) 12.dp else 15.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    // Stepper Pills
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(totalSteps) { index ->
                            val isSelected = index == currentStep
                            val isPassed = index < currentStep
                            val pillWidth by animateDpAsState(
                                targetValue = if (isSelected) 30.dp else 9.dp,
                                animationSpec = tween(250, easing = FastOutSlowInEasing),
                                label = "welcomeDotWidth"
                            )
                            val pillColor by animateColorAsState(
                                targetValue = when {
                                    isSelected -> VirtueLuxury.Hearth
                                    isPassed -> VirtueLuxury.BotanicalSage
                                    else -> VirtueLuxury.ElevatedSurface
                                },
                                animationSpec = tween(250),
                                label = "welcomeDotColor"
                            )
                            Box(
                                modifier = Modifier
                                    .height(6.dp)
                                    .width(pillWidth)
                                    .clip(RoundedCornerShape(50))
                                    .background(pillColor)
                                    .clickable {
                                        if (index <= currentStep) currentStep = index
                                    }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (currentStep > 0) {
                            IconButton(
                                onClick = { currentStep-- },
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(VirtueLuxury.ElevatedSurface, RoundedCornerShape(16.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.welcome_previous_step),
                                    tint = VirtueLuxury.AlabasterText
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (currentStep < totalSteps - 1) {
                                    currentStep++
                                } else {
                                    finishWithDraft()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VirtueLuxury.Hearth,
                                contentColor = VirtueLuxury.OnHearth
                            )
                        ) {
                            val ctaLabel = when (currentStep) {
                                0 -> stringResource(R.string.welcome_personalize_my_space)
                                1 -> if (selectedFocusAreas.isEmpty()) stringResource(R.string.welcome_skip_show_essentials) else stringResource(R.string.welcome_see_my_starter_rituals)
                                2 -> if (selectedHabitTitles.isNotEmpty()) {
                                    pluralStringResource(R.plurals.welcome_continue_with_rituals, selectedHabitTitles.size, selectedHabitTitles.size)
                                } else {
                                    stringResource(R.string.welcome_continue_without_starters)
                                }
                                else -> stringResource(R.string.welcome_save_my_sanctuary)
                            }
                            Text(
                                text = ctaLabel,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = 0.2.sp
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (currentStep == 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(R.string.welcome_already_have_account),
                                color = VirtueLuxury.StoneMuted,
                                fontSize = 13.5.sp
                            )
                            TextButton(onClick = onSignIn) {
                                Text(
                                    text = stringResource(R.string.welcome_sign),
                                    color = VirtueLuxury.HearthGlow,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WarmWelcomeStep(
    triedFirstBreath: Boolean,
    onTryFirstBreath: () -> Unit
) {
    WelcomeEyebrowPill(
        text = stringResource(R.string.welcome_welcome_home_zero_streak_guilt),
        accent = VirtueLuxury.Hearth
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.welcome_build_gentle_habits_at_own),
            style = MaterialTheme.typography.headlineLarge,
            color = VirtueLuxury.AlabasterText,
            lineHeight = 38.sp
        )
        Text(
            text = stringResource(R.string.welcome_most_habit_trackers_turn_self),
            style = MaterialTheme.typography.bodyLarge,
            color = VirtueLuxury.StoneMuted,
            lineHeight = 23.sp
        )
    }

    // Interactive "First Win" Card — lets the user feel Virtue's calm tactile reward on Screen 1
    val isDark = VirtueLuxury.isDark
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isDark) Modifier
                else Modifier.virtueGlassCard(shape = RoundedCornerShape(24.dp))
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = if (isDark) {
            BorderStroke(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        if (triedFirstBreath) VirtueLuxury.BotanicalSage.copy(alpha = 0.55f)
                        else VirtueLuxury.HearthGlow.copy(alpha = 0.36f),
                        VirtueLuxury.GlassBorder
                    )
                )
            )
        } else {
            null
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isDark) Modifier.background(VirtueLuxury.HeroCardGradient) else Modifier)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.welcome_try_first_tiny_win),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (triedFirstBreath) VirtueLuxury.BotanicalSage else VirtueLuxury.Hearth,
                    letterSpacing = 1.5.sp
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (triedFirstBreath) VirtueLuxury.SageContainer else VirtueLuxury.HearthContainer,
                    border = BorderStroke(
                        1.dp,
                        if (triedFirstBreath) VirtueLuxury.BotanicalSage.copy(alpha = 0.45f)
                        else VirtueLuxury.Hearth.copy(alpha = 0.32f)
                    )
                ) {
                    Text(
                        text = if (triedFirstBreath) stringResource(R.string.welcome_honored) else stringResource(R.string.welcome_tap_try),
                        color = if (triedFirstBreath) VirtueLuxury.BotanicalSage else VirtueLuxury.HearthGlow,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onTryFirstBreath),
                shape = RoundedCornerShape(18.dp),
                color = if (triedFirstBreath) VirtueLuxury.SageContainer.copy(alpha = 0.80f) else VirtueLuxury.ElevatedSurface,
                border = BorderStroke(
                    1.2.dp,
                    if (triedFirstBreath) VirtueLuxury.BotanicalSage.copy(alpha = 0.65f) else VirtueLuxury.GlassBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 15.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                if (triedFirstBreath) VirtueLuxury.BotanicalSage else Color.Transparent,
                                CircleShape
                            )
                            .border(
                                width = 1.8.dp,
                                color = if (triedFirstBreath) VirtueLuxury.BotanicalSage else VirtueLuxury.Hearth.copy(alpha = 0.65f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (triedFirstBreath) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = stringResource(R.string.welcome_completed),
                                tint = VirtueLuxury.OnBotanicalSage,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.welcome_take_one_slow_deep_breath),
                            color = VirtueLuxury.AlabasterText,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (triedFirstBreath) {
                                stringResource(R.string.welcome_thats_how_virtue_feels_calm)
                            } else {
                                stringResource(R.string.welcome_drop_shoulders_exhale_slowly_then)
                            },
                            color = if (triedFirstBreath) VirtueLuxury.BotanicalSage else VirtueLuxury.StoneMuted,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                TrustFeatureRow(
                    icon = Icons.Filled.Favorite,
                    tint = VirtueLuxury.BotanicalSage,
                    text = stringResource(R.string.welcome_gentle_rest_days_pause_streak)
                )
                TrustFeatureRow(
                    icon = Icons.Filled.AutoAwesome,
                    tint = VirtueLuxury.Hearth,
                    text = stringResource(R.string.welcome_12_science_backed_wellness_plans)
                )
                TrustFeatureRow(
                    icon = Icons.Filled.Lock,
                    tint = VirtueLuxury.HearthGlow,
                    text = stringResource(R.string.welcome_zero_ads_zero_tracking_private)
                )
            }
        }
    }
}

@Composable
private fun FocusIntakeStep(
    selectedFocusAreas: List<OnboardingFocusArea>,
    onToggleFocus: (OnboardingFocusArea) -> Unit
) {
    WelcomeEyebrowPill(
        text = stringResource(R.string.welcome_step_1_3_shaped_around),
        accent = VirtueLuxury.BotanicalSage
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.welcome_what_feels_heaviest_right_now),
            style = MaterialTheme.typography.headlineLarge,
            color = VirtueLuxury.AlabasterText,
            lineHeight = 38.sp
        )
        Text(
            text = stringResource(R.string.welcome_choose_1_or_2_areas),
            style = MaterialTheme.typography.bodyMedium,
            color = VirtueLuxury.StoneMuted,
            lineHeight = 21.sp
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OnboardingFocusArea.entries.forEach { area ->
            val isSelected = selectedFocusAreas.contains(area)
            val accent = focusAreaAccent(area)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onToggleFocus(area) },
                shape = RoundedCornerShape(18.dp),
                color = if (isSelected) VirtueLuxury.SageContainer.copy(alpha = 0.78f) else VirtueLuxury.SmokedCard,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) VirtueLuxury.BotanicalSage.copy(alpha = 0.72f) else VirtueLuxury.GlassBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(accent.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = focusAreaIcon(area),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(area.title),
                            color = VirtueLuxury.AlabasterText,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(area.subtitle),
                            color = VirtueLuxury.StoneMuted,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                    Icon(
                        imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.AddCircleOutline,
                        contentDescription = null,
                        tint = if (isSelected) VirtueLuxury.BotanicalSage else VirtueLuxury.StoneMuted.copy(alpha = 0.7f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }

    // Immediate human empathy response once a user opens up about their focus
    val latestChosen = selectedFocusAreas.lastOrNull()
    AnimatedVisibility(
        visible = latestChosen != null,
        enter = fadeIn(tween(220)) + expandVertically()
    ) {
        latestChosen?.let { area ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = VirtueLuxury.HearthContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = VirtueLuxury.HearthGlow,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = stringResource(area.reassuranceCopy),
                        color = VirtueLuxury.AlabasterText.copy(alpha = 0.92f),
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CuratedTinyRitualsStep(
    primaryFocus: OnboardingFocusArea,
    templates: List<StarterHabitTemplate>,
    selectedTitles: List<Int>,
    onToggleHabit: (Int) -> Unit
) {
    WelcomeEyebrowPill(
        text = stringResource(R.string.welcome_step_2_3_start_small),
        accent = VirtueLuxury.Hearth
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.welcome_two_tiny_wins_are_more),
            style = MaterialTheme.typography.headlineLarge,
            color = VirtueLuxury.AlabasterText,
            lineHeight = 38.sp
        )
        Text(
            text = stringResource(R.string.welcome_people_stick_habits_when_they),
            style = MaterialTheme.typography.bodyMedium,
            color = VirtueLuxury.StoneMuted,
            lineHeight = 21.sp
        )
    }

    val isDark = VirtueLuxury.isDark
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isDark) Modifier else Modifier.virtueGlassCard(shape = RoundedCornerShape(22.dp))),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) VirtueLuxury.SmokedCard else Color.Transparent),
        border = if (isDark) BorderStroke(1.dp, VirtueLuxury.GlassBorder) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.welcome_suggested, stringResource(primaryFocus.tagLabel)),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VirtueLuxury.Hearth,
                    letterSpacing = 1.4.sp
                )
                Text(
                    text = stringResource(R.string.welcome_chosen, selectedTitles.size),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VirtueLuxury.BotanicalSage
                )
            }

            templates.forEach { template ->
                val isSelected = selectedTitles.contains(template.title)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onToggleHabit(template.title) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) VirtueLuxury.SageContainer else VirtueLuxury.ElevatedSurface,
                    border = BorderStroke(
                        width = if (isSelected) 1.3.dp else 1.dp,
                        color = if (isSelected) VirtueLuxury.BotanicalSage.copy(alpha = 0.65f) else VirtueLuxury.GlassBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 13.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.AddCircleOutline,
                            contentDescription = null,
                            tint = if (isSelected) VirtueLuxury.BotanicalSage else VirtueLuxury.StoneMuted,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(template.title),
                                color = VirtueLuxury.AlabasterText,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = stringResource(template.description),
                                color = VirtueLuxury.StoneMuted,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VirtueLuxury.HearthContainer,
                            border = BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = stringResource(template.durationLabel),
                                color = VirtueLuxury.HearthGlow,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Matched Guided Plan preview card
    val planAccent = focusAreaAccent(primaryFocus)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = VirtueLuxury.SmokedCard,
        border = BorderStroke(1.dp, planAccent.copy(alpha = 0.38f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(planAccent.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = focusAreaIcon(primaryFocus),
                    contentDescription = null,
                    tint = planAccent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.welcome_recommended_plan_waiting_programs),
                    color = planAccent,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
                Text(
                    text = stringResource(primaryFocus.recommendedProgramTitle),
                    color = VirtueLuxury.AlabasterText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(primaryFocus.recommendedProgramMeta),
                    color = VirtueLuxury.StoneMuted,
                    fontSize = 11.5.sp
                )
            }
        }
    }
}

@Composable
private fun GentleCheckInAndReadyStep(
    selectedCount: Int,
    primaryFocus: OnboardingFocusArea,
    selectedCadence: OnboardingReminderCadence,
    onSelectCadence: (OnboardingReminderCadence) -> Unit
) {
    WelcomeEyebrowPill(
        text = stringResource(R.string.welcome_step_3_3_gentle_rhythm),
        accent = VirtueLuxury.HearthGlow
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.welcome_when_should_virtue_gently_check),
            style = MaterialTheme.typography.headlineLarge,
            color = VirtueLuxury.AlabasterText,
            lineHeight = 38.sp
        )
        Text(
            text = stringResource(R.string.welcome_no_nagging_alerts_or_streak),
            style = MaterialTheme.typography.bodyMedium,
            color = VirtueLuxury.StoneMuted,
            lineHeight = 21.sp
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        OnboardingReminderCadence.entries.forEach { cadence ->
            val isSelected = cadence == selectedCadence
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectCadence(cadence) },
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) VirtueLuxury.SageContainer.copy(alpha = 0.78f) else VirtueLuxury.SmokedCard,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) VirtueLuxury.BotanicalSage.copy(alpha = 0.70f) else VirtueLuxury.GlassBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = when (cadence) {
                            OnboardingReminderCadence.MORNING_AND_EVENING -> Icons.Filled.NotificationsNone
                            OnboardingReminderCadence.MORNING_ONLY -> Icons.Filled.WbSunny
                            OnboardingReminderCadence.EVENING_ONLY -> Icons.Filled.Bedtime
                            OnboardingReminderCadence.QUIET_MODE -> Icons.Filled.NotificationsOff
                        },
                        contentDescription = null,
                        tint = if (isSelected) VirtueLuxury.BotanicalSage else VirtueLuxury.HearthGlow,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(cadence.title),
                            color = VirtueLuxury.AlabasterText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(cadence.subtitle),
                            color = VirtueLuxury.StoneMuted,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = stringResource(R.string.welcome_selected),
                            tint = VirtueLuxury.BotanicalSage,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    // Sanctuary Readiness Summary Card (earned value directly preceding sign-in)
    val isDark = VirtueLuxury.isDark
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isDark) Modifier
                else Modifier.virtueGlassCard(shape = RoundedCornerShape(22.dp))
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = if (isDark) BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.42f)) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isDark) Modifier.background(VirtueLuxury.HeroCardGradient) else Modifier)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.welcome_personal_sanctuary_ready),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = VirtueLuxury.Hearth,
                letterSpacing = 1.4.sp
            )
            TrustFeatureRow(
                icon = Icons.Filled.CheckCircle,
                tint = VirtueLuxury.BotanicalSage,
                text = if (selectedCount > 0) {
                    pluralStringResource(R.plurals.welcome_rituals_ready_home, selectedCount, selectedCount)
                } else {
                    stringResource(R.string.welcome_clean_calm_home_space_ready)
                }
            )
            TrustFeatureRow(
                icon = Icons.Filled.AutoAwesome,
                tint = VirtueLuxury.Hearth,
                text = stringResource(R.string.welcome_matched_plan_highlighted, stringResource(primaryFocus.recommendedProgramTitle))
            )
            TrustFeatureRow(
                icon = Icons.Filled.CloudDone,
                tint = VirtueLuxury.HearthGlow,
                text = stringResource(R.string.welcome_works_offline_syncs_privately_once)
            )
        }
    }
}

private fun focusAreaIcon(area: OnboardingFocusArea): ImageVector = when (area) {
    OnboardingFocusArea.BETTER_SLEEP -> Icons.Filled.Bedtime
    OnboardingFocusArea.CALM_MIND -> Icons.Filled.SelfImprovement
    OnboardingFocusArea.LESS_SCROLLING -> Icons.Filled.PhoneAndroid
    OnboardingFocusArea.STRENGTH_ENERGY -> Icons.Filled.FitnessCenter
    OnboardingFocusArea.DAILY_SELF_CARE -> Icons.Filled.FaceRetouchingNatural
    OnboardingFocusArea.GENTLE_STRUCTURE -> Icons.Filled.AutoAwesome
}

@Composable
private fun focusAreaAccent(area: OnboardingFocusArea): Color = when (area) {
    OnboardingFocusArea.BETTER_SLEEP -> VirtueLuxury.SlateAccent
    OnboardingFocusArea.CALM_MIND -> VirtueLuxury.BotanicalSage
    OnboardingFocusArea.LESS_SCROLLING -> VirtueLuxury.HearthGlow
    OnboardingFocusArea.STRENGTH_ENERGY -> VirtueLuxury.Hearth
    OnboardingFocusArea.DAILY_SELF_CARE -> VirtueLuxury.AmberAccent
    OnboardingFocusArea.GENTLE_STRUCTURE -> VirtueLuxury.Hearth
}

@Composable
private fun WelcomeEyebrowPill(text: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.36f))
    ) {
        Text(
            text = text,
            color = accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.4.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun TrustFeatureRow(
    icon: ImageVector,
    tint: Color,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            color = VirtueLuxury.StoneMuted,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            textAlign = TextAlign.Start
        )
    }
}

@Preview(name = "Welcome Onboarding - Dark", showBackground = true, backgroundColor = 0xFF0C110F)
@Composable
private fun WelcomeOnboardingPreview() {
    VirtueHabitTheme(darkTheme = true) {
        WelcomeOnboardingScreen(
            onCompleteSetup = {},
            onSignIn = {},
            onSkip = {}
        )
    }
}

@Preview(name = "Welcome Onboarding - Light", showBackground = true, backgroundColor = 0xFFF5F1E9)
@Composable
private fun WelcomeOnboardingLightPreview() {
    VirtueHabitTheme(darkTheme = false) {
        WelcomeOnboardingScreen(
            onCompleteSetup = {},
            onSignIn = {},
            onSkip = {}
        )
    }
}
