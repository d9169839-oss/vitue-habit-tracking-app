package com.virtue.habittracker.presentation.onboarding

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.virtue.habittracker.presentation.theme.VirtueLuxury

/**
 * Manages onboarding completion across two stages:
 * 1. Device-level pre-auth Welcome Onboarding (shown once on first install before Login/Register).
 * 2. Per-user post-auth Starter Ritual Setup (shown once for brand-new accounts with zero habits).
 */
object OnboardingPreferences {
    private const val PREFS_NAME = "virtue_user_onboarding_prefs"
    private const val KEY_WELCOME_SEEN = "completed_welcome_onboarding_v1"
    private const val KEY_PREFIX = "completed_onboarding_"

    fun hasSeenWelcomeOnboarding(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_WELCOME_SEEN, false)
    }

    fun markWelcomeOnboardingSeen(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_WELCOME_SEEN, true).apply()
    }

    fun hasCompletedOnboarding(context: Context, userId: String?): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = KEY_PREFIX + (userId?.takeIf { it.isNotBlank() } ?: "guest")
        return prefs.getBoolean(key, false)
    }

    fun markOnboardingCompleted(context: Context, userId: String?) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = KEY_PREFIX + (userId?.takeIf { it.isNotBlank() } ?: "guest")
        prefs.edit().putBoolean(key, true).apply()
    }
}

data class StarterHabitTemplate(
    val title: String,
    val description: String,
    val tag: String
)

private val OnboardingStarterHabits = listOf(
    StarterHabitTemplate(
        title = "Morning Hydration (500ml Water)",
        description = "Rehydrate immediately after waking before coffee or screens",
        tag = "METABOLIC"
    ),
    StarterHabitTemplate(
        title = "10-Min Morning Sunlight Walk",
        description = "Anchor your circadian cortisol peak and evening melatonin onset",
        tag = "CIRCADIAN"
    ),
    StarterHabitTemplate(
        title = "90-Min Deep Work Focus Sprint",
        description = "Single-task high-value work with phone in another room",
        tag = "COGNITIVE"
    ),
    StarterHabitTemplate(
        title = "AM/PM Skincare & Grooming Ritual",
        description = "Cleanse, moisturize, and SPF protection for executive presence",
        tag = "GROOMING"
    ),
    StarterHabitTemplate(
        title = "Evening Digital Sunset (No Screens)",
        description = "Put away bright screens 45 minutes before target sleep time",
        tag = "SLEEP CBT-I"
    )
)

/**
 * Luxury 4-Stage Interactive App Onboarding Walkthrough inspired by Oura, Equinox+ & Aesop.
 */
@Composable
fun VirtueOnboardingScreen(
    userDisplayName: String,
    existingHabitCount: Int,
    onCreateStarterHabit: (title: String, description: String) -> Unit,
    onFinishOnboarding: (openProgramsTab: Boolean) -> Unit
) {
    var currentStep by remember { mutableIntStateOf(0) }
    val totalSteps = 4

    BackHandler(enabled = currentStep > 0) {
        currentStep--
    }

    val selectedStarters = remember {
        mutableStateListOf<String>().apply {
            if (existingHabitCount == 0) {
                add(OnboardingStarterHabits[0].title)
                add(OnboardingStarterHabits[1].title)
            }
        }
    }

    fun completeWalkthrough(openPrograms: Boolean) {
        selectedStarters.forEach { selectedTitle ->
            val template = OnboardingStarterHabits.firstOrNull { it.title == selectedTitle }
            if (template != null) {
                onCreateStarterHabit(template.title, template.description)
            }
        }
        onFinishOnboarding(openPrograms)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF131B16),
                        VirtueLuxury.ForestNight,
                        VirtueLuxury.ForestNight
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        val isCompactHeight = maxHeight < 700.dp
        val horizontalPad = if (maxWidth < 360.dp) 16.dp else 22.dp

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Bar: Stepper Dots + Skip Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPad, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(totalSteps) { index ->
                        val isSelected = index == currentStep
                        val isCompleted = index < currentStep
                        val pillWidth by animateDpAsState(
                            targetValue = if (isSelected) 32.dp else 10.dp,
                            animationSpec = tween(250),
                            label = "onboardingDotWidth"
                        )
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(pillWidth)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    when {
                                        isSelected -> VirtueLuxury.Hearth
                                        isCompleted -> VirtueLuxury.BotanicalSage
                                        else -> VirtueLuxury.ElevatedSurface
                                    }
                                )
                                .clickable { currentStep = index }
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "0${currentStep + 1} / 0$totalSteps",
                        color = VirtueLuxury.HearthGlow,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp
                    )
                }

                TextButton(
                    onClick = { completeWalkthrough(openPrograms = false) }
                ) {
                    Text(
                        text = "Skip Tour",
                        color = VirtueLuxury.StoneMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Animated Step Body
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "onboardingStepContent"
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = horizontalPad, vertical = if (isCompactHeight) 6.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (step) {
                        0 -> WelcomeArchitectureStep(userDisplayName = userDisplayName)
                        1 -> HabitMasteryAndStarterStep(
                            selectedTitles = selectedStarters,
                            onToggleStarter = { title ->
                                if (selectedStarters.contains(title)) {
                                    selectedStarters.remove(title)
                                } else {
                                    selectedStarters.add(title)
                                }
                            }
                        )
                        2 -> GuidedProgramsTourStep()
                        else -> HistoryTelemetryAndFinishStep()
                    }
                }
            }

            // Pinned Luxury Bottom Dock
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = VirtueLuxury.SmokedSurface,
                border = BorderStroke(1.dp, VirtueLuxury.GlassBorder),
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPad, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                                    contentDescription = "Previous step",
                                    tint = VirtueLuxury.AlabasterText
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (currentStep < totalSteps - 1) {
                                    currentStep++
                                } else {
                                    completeWalkthrough(openPrograms = false)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VirtueLuxury.Hearth,
                                contentColor = VirtueLuxury.OnHearth
                            )
                        ) {
                            Text(
                                text = when (currentStep) {
                                    0 -> "Explore Daily Rituals"
                                    1 -> if (selectedStarters.isNotEmpty()) {
                                        "Save ${selectedStarters.size} Rituals & Continue"
                                    } else {
                                        "Next: Guided Blueprints"
                                    }
                                    2 -> "Next: Telemetry & Sync"
                                    else -> "Enter Your Sanctuary"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = 0.3.sp
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (currentStep == totalSteps - 1) {
                        TextButton(
                            onClick = { completeWalkthrough(openPrograms = true) },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = "Or explore the 12 Guided Blueprints →",
                                color = VirtueLuxury.HearthGlow,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeArchitectureStep(userDisplayName: String) {
    val firstName = userDisplayName.trim().substringBefore(" ").ifBlank { "Member" }

    OnboardingEyebrowBadge(
        text = "PRIVATE ATELIER • UNLIMITED ACCESS",
        accentColor = VirtueLuxury.Hearth
    )

    Text(
        text = "Welcome, $firstName.\nBecome who you choose.",
        style = MaterialTheme.typography.headlineMedium,
        color = VirtueLuxury.AlabasterText,
        lineHeight = 36.sp
    )

    Text(
        text = "Virtue pairs effortless daily ritual tracking with 12 bespoke fitness, mindfulness, and grooming blueprints—grounded in exercise physiology, dermatology, and CBT.",
        style = MaterialTheme.typography.bodyMedium,
        color = VirtueLuxury.StoneMuted,
        lineHeight = 22.sp
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VirtueLuxury.HeroCardGradient)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "THE THREE PILLARS OF MASTERY",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = VirtueLuxury.Hearth,
                letterSpacing = 1.6.sp
            )

            OnboardingFeatureRow(
                icon = Icons.Filled.CheckCircle,
                tint = VirtueLuxury.BotanicalSage,
                title = "1. Home — Daily Ritual Sanctuary",
                subtitle = "Check off daily habits with a single tactile tap and launch Today's Active Program session."
            )

            OnboardingFeatureRow(
                icon = Icons.Filled.FitnessCenter,
                tint = VirtueLuxury.Hearth,
                title = "2. Programs — 12 Bespoke Curricula",
                subtitle = "Calibrate 30–90 day protocols across Strength, Skincare & Grooming, Circadian Sleep, and Deep Focus."
            )

            OnboardingFeatureRow(
                icon = Icons.Filled.Insights,
                tint = VirtueLuxury.HearthGlow,
                title = "3. History — Consistency Telemetry",
                subtitle = "Review your 7-day consistency cadence, active streaks, and restore archived habits anytime."
            )
        }
    }
}

@Composable
private fun HabitMasteryAndStarterStep(
    selectedTitles: List<String>,
    onToggleStarter: (String) -> Unit
) {
    OnboardingEyebrowBadge(
        text = "PILLAR I • DAILY RITUALS",
        accentColor = VirtueLuxury.Hearth
    )

    Text(
        text = "Curate your daily rhythm in seconds.",
        style = MaterialTheme.typography.headlineMedium,
        color = VirtueLuxury.AlabasterText,
        lineHeight = 34.sp
    )

    Text(
        text = "Select any foundational rituals below to pre-load onto your Home sanctuary, or craft custom habits tailored to your routine.",
        style = MaterialTheme.typography.bodyMedium,
        color = VirtueLuxury.StoneMuted,
        lineHeight = 21.sp
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "FOUNDATIONAL RITUALS",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VirtueLuxury.Hearth,
                    letterSpacing = 1.4.sp
                )
                Text(
                    text = "${selectedTitles.size} selected",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VirtueLuxury.BotanicalSage
                )
            }

            OnboardingStarterHabits.forEach { template ->
                val isSelected = selectedTitles.contains(template.title)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onToggleStarter(template.title) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) VirtueLuxury.SageContainer else VirtueLuxury.ElevatedSurface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) VirtueLuxury.BotanicalSage.copy(alpha = 0.65f) else VirtueLuxury.GlassBorder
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
                            imageVector = if (isSelected) {
                                Icons.Filled.CheckCircle
                            } else {
                                Icons.Filled.AddCircleOutline
                            },
                            contentDescription = null,
                            tint = if (isSelected) VirtueLuxury.BotanicalSage else VirtueLuxury.StoneMuted,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = template.title,
                                color = VirtueLuxury.AlabasterText,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = template.description,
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
                                text = template.tag,
                                color = VirtueLuxury.HearthGlow,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuidedProgramsTourStep() {
    OnboardingEyebrowBadge(
        text = "PILLAR II • BESPOKE BLUEPRINTS",
        accentColor = VirtueLuxury.BotanicalSage
    )

    Text(
        text = "Tailored 30–90 day mind, body & grooming protocols.",
        style = MaterialTheme.typography.headlineMedium,
        color = VirtueLuxury.AlabasterText,
        lineHeight = 34.sp
    )

    Text(
        text = "Enroll in any of our 12 guided curricula—from Hypertrophy & Skincare Barrier Rituals to Executive Grooming and CBT-I Sleep Restoration.",
        style = MaterialTheme.typography.bodyMedium,
        color = VirtueLuxury.StoneMuted,
        lineHeight = 21.sp
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "BESPOKE PROGRAM ARCHITECTURE",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = VirtueLuxury.Hearth,
                letterSpacing = 1.4.sp
            )

            OnboardingFeatureRow(
                icon = Icons.Filled.AutoAwesome,
                tint = VirtueLuxury.Hearth,
                title = "Step 1: 4-Stage Diagnostic Calibration",
                subtitle = "Configure your baseline, focus priorities, and weekly schedule to generate personalized metabolic or clinical targets."
            )

            OnboardingFeatureRow(
                icon = Icons.Filled.SelfImprovement,
                tint = VirtueLuxury.BotanicalSage,
                title = "Step 2: 3-Phase Curriculum Roadmap",
                subtitle = "Preview your complete Foundation, Adaptation, and Mastery progression before beginning Day 1."
            )

            OnboardingFeatureRow(
                icon = Icons.Filled.Timer,
                tint = VirtueLuxury.HearthGlow,
                title = "Step 3: Guided Session Timer & Coaching",
                subtitle = "Launch an interactive session timer with step-by-step execution cues on every active training day."
            )
        }
    }
}

@Composable
private fun HistoryTelemetryAndFinishStep() {
    OnboardingEyebrowBadge(
        text = "PILLAR III • TELEMETRY & CLOUD SYNC",
        accentColor = VirtueLuxury.HearthGlow
    )

    Text(
        text = "Quiet consistency, measured effortlessly.",
        style = MaterialTheme.typography.headlineMedium,
        color = VirtueLuxury.AlabasterText,
        lineHeight = 34.sp
    )

    Text(
        text = "Track your weekly consistency velocity, schedule smart daily reminders, and keep your entire practice backed up across devices.",
        style = MaterialTheme.typography.bodyMedium,
        color = VirtueLuxury.StoneMuted,
        lineHeight = 21.sp
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "TELEMETRY & PRIVACY",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = VirtueLuxury.Hearth,
                letterSpacing = 1.4.sp
            )

            OnboardingFeatureRow(
                icon = Icons.Filled.LocalFireDepartment,
                tint = VirtueLuxury.Hearth,
                title = "7-Day Consistency Cadence & Archive",
                subtitle = "Inspect daily completion percentages, active streaks, and restore archived rituals with one tap."
            )

            OnboardingFeatureRow(
                icon = Icons.Filled.Insights,
                tint = VirtueLuxury.BotanicalSage,
                title = "Offline-First Speed + Encrypted Sync",
                subtitle = "Every check-in saves locally in milliseconds and syncs privately to your cloud account."
            )

            OnboardingFeatureRow(
                icon = Icons.Filled.CheckCircle,
                tint = VirtueLuxury.HearthGlow,
                title = "Revisit Anytime",
                subtitle = "Reopen this walkthrough whenever needed under Profile → App Tour & Onboarding Guide."
            )
        }
    }
}

@Composable
private fun OnboardingEyebrowBadge(
    text: String,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = accentColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.38f))
    ) {
        Text(
            text = text,
            color = accentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun OnboardingFeatureRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(tint.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                color = VirtueLuxury.AlabasterText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Text(
                text = subtitle,
                color = VirtueLuxury.StoneMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}
