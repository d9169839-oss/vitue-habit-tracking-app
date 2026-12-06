package com.virtue.habittracker.presentation.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.virtue.habittracker.R
import com.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.virtue.habittracker.presentation.theme.VirtueLuxury
import kotlinx.coroutines.launch

/**
 * Enterprise Pre-Authentication First-Install Onboarding Experience.
 *
 * Shown once on a fresh install directly after the branded Splash Screen, introducing Virtue's
 * philosophy, 12 guided blueprints, and private cloud telemetry before routing the user to
 * account creation or sign-in.
 */
@Composable
fun WelcomeOnboardingScreen(
    onGetStarted: () -> Unit,
    onSignIn: () -> Unit,
    onSkip: () -> Unit
) {
    val pageCount = 3
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == pageCount - 1

    BackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch {
            pagerState.animateScrollToPage(pagerState.currentPage - 1)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = VirtueLuxury.OnboardingBackdropGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        val horizontalPad = if (maxWidth < 360.dp) 18.dp else 24.dp

        // Subtle ambient luxury glow at top of canvas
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
            // Top Bar: Brand mark + Skip action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPad, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_virtue_logo),
                        contentDescription = "Virtue Crest",
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "VIRTUE",
                        color = VirtueLuxury.AlabasterText,
                        fontFamily = VirtueLuxury.EditorialSerif,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 4.sp
                    )
                }

                if (!isLastPage) {
                    TextButton(onClick = onSkip) {
                        Text(
                            text = "Skip",
                            color = VirtueLuxury.StoneMuted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VirtueLuxury.HearthContainer,
                        border = BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "PRIVATE ACCESS",
                            color = VirtueLuxury.HearthGlow,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Swipeable Editorial Slides
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = horizontalPad, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    when (page) {
                        0 -> SanctuaryPhilosophySlide()
                        1 -> GuidedBlueprintsSlide()
                        else -> PrivateTelemetrySlide()
                    }
                }
            }

            // Bottom Action Dock: Stepper Pills + Primary / Secondary CTAs
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = VirtueLuxury.SmokedSurface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, VirtueLuxury.GlassBorder),
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPad, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Interactive Stepper Pills
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(pageCount) { index ->
                            val isSelected = index == pagerState.currentPage
                            val isPassed = index < pagerState.currentPage
                            val pillWidth by animateDpAsState(
                                targetValue = if (isSelected) 32.dp else 9.dp,
                                animationSpec = tween(260, easing = FastOutSlowInEasing),
                                label = "welcomeDotWidth"
                            )
                            val pillColor by animateColorAsState(
                                targetValue = when {
                                    isSelected -> VirtueLuxury.Hearth
                                    isPassed -> VirtueLuxury.BotanicalSage
                                    else -> VirtueLuxury.ElevatedSurface
                                },
                                animationSpec = tween(260),
                                label = "welcomeDotColor"
                            )
                            Box(
                                modifier = Modifier
                                    .height(6.dp)
                                    .width(pillWidth)
                                    .clip(RoundedCornerShape(50))
                                    .background(pillColor)
                                    .clickable {
                                        scope.launch { pagerState.animateScrollToPage(index) }
                                    }
                            )
                        }
                    }

                    // Primary CTA
                    Button(
                        onClick = {
                            if (isLastPage) {
                                onGetStarted()
                            } else {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VirtueLuxury.Hearth,
                            contentColor = VirtueLuxury.OnHearth
                        )
                    ) {
                        AnimatedContent(
                            targetState = isLastPage,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                            label = "welcomeCtaText"
                        ) { finalSlide ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (finalSlide) "Get Started" else "Continue",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    letterSpacing = 0.4.sp
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Secondary CTA for returning members
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Already have an account?",
                            color = VirtueLuxury.StoneMuted,
                            fontSize = 13.5.sp
                        )
                        TextButton(onClick = onSignIn) {
                            Text(
                                text = "Sign in",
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

@Composable
private fun SanctuaryPhilosophySlide() {
    WelcomeEyebrowPill(
        text = "01 · YOUR PERSONAL SANCTUARY",
        accent = VirtueLuxury.Hearth
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Heal your habits.\nBecome your calmest self.",
            style = MaterialTheme.typography.headlineLarge,
            color = VirtueLuxury.AlabasterText,
            lineHeight = 38.sp
        )
        Text(
            text = "Virtue replaces harsh streak guilt with calm, restorative daily rituals—helping you rebuild trust with yourself one gentle promise at a time.",
            style = MaterialTheme.typography.bodyLarge,
            color = VirtueLuxury.StoneMuted,
            lineHeight = 23.sp
        )
    }

    // Visual Showcase Card: Calm Daily Ritual Preview
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(
                listOf(VirtueLuxury.HearthGlow.copy(alpha = 0.36f), VirtueLuxury.GlassBorder)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VirtueLuxury.HeroCardGradient)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TODAY'S SANCTUARY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VirtueLuxury.Hearth,
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        text = "Daily Ritual Rhythm",
                        style = MaterialTheme.typography.titleMedium,
                        color = VirtueLuxury.AlabasterText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VirtueLuxury.SageContainer,
                    border = BorderStroke(1.dp, VirtueLuxury.BotanicalSage.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "2 / 3 Honored",
                        color = VirtueLuxury.BotanicalSage,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            PreviewRitualRow(
                title = "Morning Hydration & Sunlight",
                subtitle = "10 min circadian reset",
                completed = true
            )
            PreviewRitualRow(
                title = "90-Min Deep Focus Sprint",
                subtitle = "Single-task flow, zero distractions",
                completed = true
            )
            PreviewRitualRow(
                title = "Evening Digital Sunset",
                subtitle = "Unwind 45 min before sleep",
                completed = false
            )
        }
    }
}

@Composable
private fun GuidedBlueprintsSlide() {
    WelcomeEyebrowPill(
        text = "02 · 12 BESPOKE CURRICULA",
        accent = VirtueLuxury.BotanicalSage
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Science-backed blueprints\nfor mind, body & calm.",
            style = MaterialTheme.typography.headlineLarge,
            color = VirtueLuxury.AlabasterText,
            lineHeight = 38.sp
        )
        Text(
            text = "Enroll in personalized 30–90 day protocols built on exercise physiology, CBT-I sleep science, mindfulness, and dermatology—with guided timers.",
            style = MaterialTheme.typography.bodyLarge,
            color = VirtueLuxury.StoneMuted,
            lineHeight = 23.sp
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "SIGNATURE PROTOCOLS INCLUDED",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = VirtueLuxury.Hearth,
                letterSpacing = 1.6.sp
            )

            BlueprintHighlightRow(
                icon = Icons.Filled.Bedtime,
                accent = VirtueLuxury.SlateAccent,
                title = "Circadian Sleep Restoration",
                meta = "CBT-I • 30 Days • Sleep Architecture"
            )
            BlueprintHighlightRow(
                icon = Icons.Filled.FitnessCenter,
                accent = VirtueLuxury.Hearth,
                title = "Build Lean Muscle & Longevity",
                meta = "Hypertrophy • 60–90 Days • Guided Timer"
            )
            BlueprintHighlightRow(
                icon = Icons.Filled.SelfImprovement,
                accent = VirtueLuxury.BotanicalSage,
                title = "Mindfulness & Dopamine Reset",
                meta = "CBT • 30 Days • Calm Nervous System"
            )
            BlueprintHighlightRow(
                icon = Icons.Filled.FaceRetouchingNatural,
                accent = VirtueLuxury.HearthGlow,
                title = "Skincare & Executive Grooming",
                meta = "Dermatology • AM/PM Barrier Rituals"
            )
        }
    }
}

@Composable
private fun PrivateTelemetrySlide() {
    WelcomeEyebrowPill(
        text = "03 · TELEMETRY & PRIVACY",
        accent = VirtueLuxury.HearthGlow
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Quiet consistency,\nprivately synced.",
            style = MaterialTheme.typography.headlineLarge,
            color = VirtueLuxury.AlabasterText,
            lineHeight = 38.sp
        )
        Text(
            text = "Review your weekly cadence, honor rest days without shame, and keep every ritual backed up across devices in your private cloud vault.",
            style = MaterialTheme.typography.bodyLarge,
            color = VirtueLuxury.StoneMuted,
            lineHeight = 23.sp
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "WEEKLY CADENCE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VirtueLuxury.Hearth,
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        text = "86% Consistency",
                        style = MaterialTheme.typography.titleMedium,
                        color = VirtueLuxury.AlabasterText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Icon(
                    imageVector = Icons.Filled.Insights,
                    contentDescription = null,
                    tint = VirtueLuxury.BotanicalSage,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Mini weekly cadence visual bars
            val sampleBars = listOf(
                "Mon" to 0.72f,
                "Tue" to 0.88f,
                "Wed" to 0.65f,
                "Thu" to 1.0f,
                "Fri" to 0.92f,
                "Sat" to 0.80f,
                "Sun" to 0.95f
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                sampleBars.forEachIndexed { index, (day, ratio) ->
                    val isHighlight = index == sampleBars.lastIndex
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.72f)
                                .height((58 * ratio).dp)
                                .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                .background(
                                    if (isHighlight) VirtueLuxury.Hearth
                                    else VirtueLuxury.BotanicalSage.copy(alpha = 0.62f)
                                )
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = day,
                            fontSize = 10.sp,
                            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Medium,
                            color = if (isHighlight) VirtueLuxury.HearthGlow else VirtueLuxury.StoneMuted
                        )
                    }
                }
            }

            // Trust & Privacy Guarantees
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TrustFeatureRow(
                    icon = Icons.Filled.CloudDone,
                    tint = VirtueLuxury.BotanicalSage,
                    text = "Offline-first speed with automatic private cloud sync"
                )
                TrustFeatureRow(
                    icon = Icons.Filled.Lock,
                    tint = VirtueLuxury.Hearth,
                    text = "Zero ads, zero data selling — delete your vault anytime"
                )
                TrustFeatureRow(
                    icon = Icons.Filled.AutoAwesome,
                    tint = VirtueLuxury.HearthGlow,
                    text = "Smart, gentle reminders tailored to your quiet hours"
                )
            }
        }
    }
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
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun PreviewRitualRow(
    title: String,
    subtitle: String,
    completed: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (completed) VirtueLuxury.SageContainer.copy(alpha = 0.72f) else VirtueLuxury.ElevatedSurface,
        border = BorderStroke(
            1.dp,
            if (completed) VirtueLuxury.BotanicalSage.copy(alpha = 0.45f) else VirtueLuxury.GlassBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(
                        if (completed) VirtueLuxury.BotanicalSage else Color.Transparent,
                        CircleShape
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (completed) VirtueLuxury.BotanicalSage else VirtueLuxury.StoneMuted.copy(alpha = 0.55f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (completed) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = VirtueLuxury.OnHearth,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = VirtueLuxury.AlabasterText,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    color = VirtueLuxury.StoneMuted,
                    fontSize = 11.5.sp
                )
            }
        }
    }
}

@Composable
private fun BlueprintHighlightRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    meta: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(VirtueLuxury.ElevatedSurface)
            .border(1.dp, VirtueLuxury.GlassBorderSubtle, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(accent.copy(alpha = 0.15f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = VirtueLuxury.AlabasterText,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = meta,
                color = VirtueLuxury.StoneMuted,
                fontSize = 11.sp
            )
        }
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
            onGetStarted = {},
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
            onGetStarted = {},
            onSignIn = {},
            onSkip = {}
        )
    }
}
