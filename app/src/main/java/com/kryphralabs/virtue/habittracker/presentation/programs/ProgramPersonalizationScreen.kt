package com.kryphralabs.virtue.habittracker.presentation.programs

import androidx.compose.ui.res.stringResource
import com.kryphralabs.virtue.habittracker.R
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kryphralabs.virtue.habittracker.domain.model.program.BiologicalSex
import com.kryphralabs.virtue.habittracker.domain.model.program.Biometrics
import com.kryphralabs.virtue.habittracker.domain.model.program.DailyOccupation
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramEquipment
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramPreferences
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramTemplate
import com.kryphralabs.virtue.habittracker.domain.model.program.ScheduledProgramActivity
import com.kryphralabs.virtue.habittracker.domain.model.program.WorkActivityLevel
import com.kryphralabs.virtue.habittracker.domain.model.program.catalog.AssessmentOptionSpec
import com.kryphralabs.virtue.habittracker.domain.model.program.catalog.BuildLeanMuscleProgram
import com.kryphralabs.virtue.habittracker.domain.model.program.catalog.ProgramDiagnosticSummary
import com.kryphralabs.virtue.habittracker.domain.model.program.catalog.ProgramOnboardingSpec
import com.kryphralabs.virtue.habittracker.domain.service.ProgramPersonalizationEngine
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLuxury
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueTabBackdropColor
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueGlassCard
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val StepSectionTitles = listOf(R.string.setup_baseline, R.string.setup_focus, R.string.setup_cadence, R.string.setup_blueprint)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProgramPersonalizationScreen(
    template: ProgramTemplate,
    initialPreferences: ProgramPreferences,
    initialStartEpochDay: Long,
    isAdjusting: Boolean,
    isSaving: Boolean = false,
    onBack: () -> Unit,
    onContinue: (ProgramPreferences, Long, Boolean) -> Unit
) {
    val definition = remember(template.id) {
        ProgramCatalog.findDefinition(template.id) ?: BuildLeanMuscleProgram
    }
    val onboarding = definition.onboarding
    val accentColor = VirtueLuxury.Hearth
    val previewEngine = remember { ProgramPersonalizationEngine() }

    var currentStep by remember(template.id) { mutableIntStateOf(1) }
    val haptics = LocalHapticFeedback.current

    BackHandler(enabled = currentStep > 1) {
        currentStep--
    }

    // Biometrics state (used when onboarding.usesBiometricPhysicalStep1 == true)
    var sex by remember(initialPreferences, template.id) { mutableStateOf(initialPreferences.biometrics.sex) }
    var age by remember(initialPreferences, template.id) { mutableIntStateOf(initialPreferences.biometrics.age) }
    var heightCm by remember(initialPreferences, template.id) { mutableStateOf(initialPreferences.biometrics.heightCm) }
    var weightKg by remember(initialPreferences, template.id) { mutableStateOf(initialPreferences.biometrics.weightKg) }
    var occupation by remember(initialPreferences, template.id) { mutableStateOf(initialPreferences.biometrics.occupation) }

    // Bespoke Step 1 & Step 2 option indices for this program (persisted in ProgramPreferences)
    var step1PrimaryIndex by remember(initialPreferences, template.id) {
        mutableIntStateOf(
            initialPreferences.step1PrimaryIndex.coerceIn(
                0,
                (onboarding.step1PrimaryOptions.size - 1).coerceAtLeast(0)
            )
        )
    }
    var step1SecondaryIndex by remember(initialPreferences, template.id) {
        mutableIntStateOf(
            initialPreferences.step1SecondaryIndex.coerceIn(
                0,
                (onboarding.step1SecondaryOptions.size - 1).coerceAtLeast(0)
            )
        )
    }
    var step2PrimaryIndex by remember(initialPreferences, template.id) {
        val maxIdx = (onboarding.step2PrimaryOptions.size - 1).coerceAtLeast(0)
        val savedIdx = initialPreferences.step2PrimaryIndex.coerceIn(0, maxIdx)
        val mappedIdx = onboarding.step2PrimaryOptions.indexOfFirst { it.mappedExperience == initialPreferences.experience }
        mutableIntStateOf(if (savedIdx != 0 || mappedIdx < 0) savedIdx else mappedIdx)
    }
    var step2SecondaryIndex by remember(initialPreferences, template.id) {
        val maxIdx = (onboarding.step2SecondaryOptions.size - 1).coerceAtLeast(0)
        val savedIdx = initialPreferences.step2SecondaryIndex.coerceIn(0, maxIdx)
        val mappedIdx = onboarding.step2SecondaryOptions.indexOfFirst { it.mappedWorkLevel == initialPreferences.workActivityLevel }
        mutableIntStateOf(if (savedIdx != 0 || mappedIdx < 0) savedIdx else mappedIdx)
    }

    // Core scheduling preferences updated dynamically by the program's bespoke options
    var experience by remember(initialPreferences, template.id) { mutableStateOf(initialPreferences.experience) }
    var workActivityLevel by remember(initialPreferences, template.id) { mutableStateOf(initialPreferences.workActivityLevel) }
    var minutes by remember(initialPreferences, template.id) {
        val defaultMin = if (initialPreferences.availableMinutesPerDay in onboarding.step3MinuteChoices) {
            initialPreferences.availableMinutesPerDay
        } else {
            template.defaultMinutesPerDay
        }
        mutableIntStateOf(defaultMin)
    }
    var days by remember(initialPreferences, template.id) {
        val defaultDays = if (initialPreferences.availableDaysPerWeek in onboarding.step3DayChoices) {
            initialPreferences.availableDaysPerWeek
        } else {
            onboarding.step3DayChoices.getOrElse(1) { 5 }
        }
        mutableIntStateOf(defaultDays)
    }
    var equipment by remember(initialPreferences, template.id) { mutableStateOf(initialPreferences.equipment) }
    var startEpochDay by remember(initialStartEpochDay, template.id) { mutableStateOf(initialStartEpochDay) }
    var showDatePicker by remember { mutableStateOf(false) }

    val biometrics = Biometrics(sex, age, heightCm, weightKg, occupation)

    val currentPreferences = ProgramPreferences(
        biometrics = biometrics,
        availableMinutesPerDay = minutes,
        availableDaysPerWeek = days,
        experience = experience,
        workActivityLevel = workActivityLevel,
        equipment = equipment,
        step1PrimaryIndex = step1PrimaryIndex,
        step1SecondaryIndex = step1SecondaryIndex,
        step2PrimaryIndex = step2PrimaryIndex,
        step2SecondaryIndex = step2SecondaryIndex
    )

    val applyOptionMappings: (AssessmentOptionSpec) -> Unit = { spec ->
        spec.mappedExperience?.let { experience = it }
        spec.mappedWorkLevel?.let { workActivityLevel = it }
        spec.mappedEquipment?.let { equipment = it }
    }

    val diagnosticSummary = remember(
        definition,
        currentPreferences,
        step1PrimaryIndex,
        step1SecondaryIndex,
        step2PrimaryIndex,
        step2SecondaryIndex
    ) {
        definition.buildDiagnosticSummary(
            preferences = currentPreferences,
            step1PrimaryIndex = step1PrimaryIndex,
            step1SecondaryIndex = step1SecondaryIndex,
            step2PrimaryIndex = step2PrimaryIndex,
            step2SecondaryIndex = step2SecondaryIndex
        )
    }

    val previewActivities = remember(currentStep, template, startEpochDay, currentPreferences, isAdjusting) {
        if (currentStep != 4) {
            emptyList()
        } else {
            val generated = previewEngine.buildSchedule(
                template = template,
                enrollmentId = "preview-${template.id}",
                startEpochDay = startEpochDay,
                preferences = currentPreferences
            )
            if (isAdjusting) {
                generated.filter { it.epochDay >= LocalDate.now().toEpochDay() }.take(7)
            } else {
                generated.take(7)
            }
        }
    }

    val ctaLabel = when (currentStep) {
        1 -> stringResource(R.string.setup_continue, stringResource(StepSectionTitles[1]))
        2 -> stringResource(R.string.setup_continue, stringResource(StepSectionTitles[2]))
        3 -> stringResource(R.string.setup_generate_my_blueprint)
        else -> if (isAdjusting) stringResource(R.string.setup_apply_recalibrated_schedule) else stringResource(R.string.setup_begin_day_protocol, template.durationDays)
    }

    val isDark = VirtueLuxury.isDark
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
    ) {
        val isCompactWidth = maxWidth < 360.dp
        val isExpandedWidth = maxWidth >= 600.dp
        val horizontalPadding: Dp = when {
            isCompactWidth -> 14.dp
            isExpandedWidth -> 28.dp
            else -> 20.dp
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            // =========================================================================
            // 1. PINNED LUXURY TOP HEADER + INTERACTIVE 4-STAGE STEPPER
            // =========================================================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = horizontalPadding,
                        end = horizontalPadding,
                        top = if (isCompactWidth) 12.dp else 16.dp,
                        bottom = 12.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (currentStep > 1) currentStep-- else onBack()
                            },
                            shape = CircleShape,
                            color = VirtueLuxury.SmokedCard,
                            border = BorderStroke(1.dp, VirtueLuxury.GlassBorder),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.setup_back),
                                    tint = VirtueLuxury.AlabasterText,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAdjusting) stringResource(R.string.setup_recalibrate_protocol) else stringResource(R.string.setup_bespoke_calibration),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                letterSpacing = 1.2.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = template.title,
                                style = if (isCompactWidth) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = VirtueLuxury.AlabasterText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VirtueLuxury.SageContainer,
                        border = BorderStroke(1.dp, VirtueLuxury.BotanicalSage.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(VirtueLuxury.BotanicalSage, CircleShape)
                            )
                            Text(
                                text = stringResource(R.string.setup_curated),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = VirtueLuxury.BotanicalSage,
                                fontSize = 10.sp,
                                letterSpacing = 0.7.sp
                            )
                        }
                    }
                }

                // Interactive 4-Stage Pill Stepper (tap any visited step to jump back)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (isCompactWidth) 6.dp else 8.dp)
                ) {
                    StepSectionTitles.forEachIndexed { idx, label ->
                        val stepNumber = idx + 1
                        val isCurrent = currentStep == stepNumber
                        val isCompleted = currentStep > stepNumber
                        val bgColor by animateColorAsState(
                            targetValue = when {
                                isCurrent -> accentColor.copy(alpha = 0.20f)
                                isCompleted -> VirtueLuxury.SageContainer
                                else -> VirtueLuxury.SmokedCard
                            },
                            animationSpec = tween(250),
                            label = "stepperBg"
                        )
                        val borderColor by animateColorAsState(
                            targetValue = when {
                                isCurrent -> accentColor
                                isCompleted -> VirtueLuxury.BotanicalSage.copy(alpha = 0.55f)
                                else -> VirtueLuxury.GlassBorderSubtle
                            },
                            animationSpec = tween(250),
                            label = "stepperBorder"
                        )

                        Surface(
                            onClick = {
                                if (stepNumber < currentStep) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    currentStep = stepNumber
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = bgColor,
                            border = BorderStroke(if (isCurrent) 1.5.dp else 1.dp, borderColor)
                        ) {
                            Column(
                                modifier = Modifier.padding(
                                    horizontal = if (isCompactWidth) 6.dp else 8.dp,
                                    vertical = 7.dp
                                ),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isCompleted) stringResource(R.string.setup_step, stepNumber) else stringResource(R.string.setup_step_2, stepNumber),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.sp,
                                    color = when {
                                        isCurrent -> accentColor
                                        isCompleted -> VirtueLuxury.BotanicalSage
                                        else -> VirtueLuxury.PewterSubtle
                                    }
                                )
                                Text(
                                    text = stringResource(label),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = if (isCompactWidth) 10.sp else 11.sp,
                                    color = if (isCurrent || isCompleted) VirtueLuxury.AlabasterText else VirtueLuxury.StoneMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = VirtueLuxury.GlassBorderSubtle, thickness = 1.dp)

            // =========================================================================
            // 2. SCROLLABLE STEP BODY (RESPONSIVE FOR COMPACT, STANDARD, & TABLET)
            // =========================================================================
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = horizontalPadding, vertical = 18.dp)
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { width -> width / 3 } + fadeIn(tween(260)))
                                .togetherWith(slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { width -> -width / 3 } + fadeOut(tween(200)))
                        } else {
                            (slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { width -> -width / 3 } + fadeIn(tween(260)))
                                .togetherWith(slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { width -> width / 3 } + fadeOut(tween(200)))
                        }
                    },
                    label = "calibrationStepTransition"
                ) { step ->
                    when (step) {
                        1 -> if (onboarding.usesBiometricPhysicalStep1) {
                            Step1BiometricAssessment(
                                onboarding = onboarding,
                                accentColor = accentColor,
                                isCompactWidth = isCompactWidth,
                                sex = sex,
                                onSexChange = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sex = it
                                },
                                age = age,
                                onAgeChange = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    age = it
                                },
                                heightCm = heightCm,
                                onHeightChange = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    heightCm = it
                                },
                                weightKg = weightKg,
                                onWeightChange = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    weightKg = it
                                },
                                occupation = occupation,
                                onOccupationChange = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    occupation = it
                                }
                            )
                        } else {
                            StepBespokeAssessmentQuestions(
                                title = onboarding.step1Title,
                                subtitle = onboarding.step1Subtitle,
                                accentColor = accentColor,
                                isCompactWidth = isCompactWidth,
                                primaryLabel = onboarding.step1PrimaryQuestionLabel,
                                primaryBadge = null,
                                primaryOptions = onboarding.step1PrimaryOptions,
                                selectedPrimaryIndex = step1PrimaryIndex,
                                onSelectPrimary = { index, spec ->
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    step1PrimaryIndex = index
                                    applyOptionMappings(spec)
                                },
                                secondaryLabel = onboarding.step1SecondaryQuestionLabel,
                                secondaryBadge = null,
                                secondaryOptions = onboarding.step1SecondaryOptions,
                                selectedSecondaryIndex = step1SecondaryIndex,
                                onSelectSecondary = { index, spec ->
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    step1SecondaryIndex = index
                                    applyOptionMappings(spec)
                                },
                                insightNote = onboarding.step1InsightNote
                            )
                        }
                        2 -> StepBespokeAssessmentQuestions(
                            title = onboarding.step2Title,
                            subtitle = onboarding.step2Subtitle,
                            accentColor = accentColor,
                            isCompactWidth = isCompactWidth,
                            primaryLabel = onboarding.step2PrimaryQuestionLabel,
                            primaryBadge = onboarding.step2PrimaryBadge,
                            primaryOptions = onboarding.step2PrimaryOptions,
                            selectedPrimaryIndex = step2PrimaryIndex,
                            onSelectPrimary = { index, spec ->
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                step2PrimaryIndex = index
                                applyOptionMappings(spec)
                            },
                            secondaryLabel = onboarding.step2SecondaryQuestionLabel,
                            secondaryBadge = onboarding.step2SecondaryBadge,
                            secondaryOptions = onboarding.step2SecondaryOptions,
                            selectedSecondaryIndex = step2SecondaryIndex,
                            onSelectSecondary = { index, spec ->
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                step2SecondaryIndex = index
                                applyOptionMappings(spec)
                            },
                            insightNote = onboarding.step2InsightNote
                        )
                        3 -> Step3BespokeScheduleAndSetup(
                            onboarding = onboarding,
                            accentColor = accentColor,
                            isCompactWidth = isCompactWidth,
                            minutes = minutes,
                            onMinutesChange = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                minutes = it
                            },
                            days = days,
                            onDaysChange = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                days = it
                            },
                            equipment = equipment,
                            onEquipmentChange = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                equipment = it
                            },
                            startEpochDay = startEpochDay,
                            onOpenDatePicker = { showDatePicker = true }
                        )
                        4 -> Step4BespokeDiagnosticReview(
                            template = template,
                            summary = diagnosticSummary,
                            accentColor = accentColor,
                            isCompactWidth = isCompactWidth,
                            previewActivities = previewActivities,
                            startEpochDay = startEpochDay,
                            isAdjusting = isAdjusting
                        )
                    }
                }
            }

            // =========================================================================
            // 3. PINNED BOTTOM ACTION DOCK (NEVER LOST BELOW THE FOLD ON SMALL PHONES)
            // =========================================================================
            Surface(
                color = VirtueLuxury.SmokedSurface,
                border = BorderStroke(1.dp, VirtueLuxury.GlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = horizontalPadding, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val isFinalStep = currentStep == 4
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (currentStep < 4) {
                                currentStep++
                            } else {
                                onContinue(currentPreferences, startEpochDay, true)
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFinalStep) VirtueLuxury.BotanicalSage else accentColor,
                            contentColor = if (isFinalStep) VirtueLuxury.OnBotanicalSage else VirtueLuxury.OnHearth
                        )
                    ) {
                        if (isSaving) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = VirtueLuxury.OnBotanicalSage,
                                    strokeWidth = 2.dp
                                )
                                Text(stringResource(R.string.setup_building_schedule), fontWeight = FontWeight.ExtraBold)
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = ctaLabel,
                                    fontSize = if (isCompactWidth) 14.sp else 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = if (isFinalStep) Icons.Filled.Check else Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = VirtueLuxury.Hearth,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (isFinalStep) {
                                stringResource(R.string.setup_complimentary_member_access_full_day, template.durationDays)
                            } else {
                                stringResource(R.string.setup_step_4_adaptive_clinical_performance, currentStep)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = VirtueLuxury.StoneMuted,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.ofEpochDay(startEpochDay).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val selected = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            startEpochDay = maxOf(LocalDate.now().toEpochDay(), selected.toEpochDay())
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.setup_select_date), fontWeight = FontWeight.Bold, color = accentColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.setup_cancel), color = VirtueLuxury.StoneMuted) }
            }
        ) { DatePicker(state = pickerState) }
    }
}

// ==================================================
// STEP 1 (A): BIOMETRIC ASSESSMENT (HYPERTROPHY / RECOMP)
// ==================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step1BiometricAssessment(
    onboarding: ProgramOnboardingSpec,
    accentColor: Color,
    isCompactWidth: Boolean,
    sex: BiologicalSex,
    onSexChange: (BiologicalSex) -> Unit,
    age: Int,
    onAgeChange: (Int) -> Unit,
    heightCm: Double,
    onHeightChange: (Double) -> Unit,
    weightKg: Double,
    onWeightChange: (Double) -> Unit,
    occupation: DailyOccupation,
    onOccupationChange: (DailyOccupation) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = onboarding.step1Title,
                style = if (isCompactWidth) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
                color = VirtueLuxury.AlabasterText
            )
            Text(
                text = onboarding.step1Subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = VirtueLuxury.StoneMuted,
                lineHeight = 20.sp
            )
        }

        SectionHeaderPill(label = onboarding.step1PrimaryQuestionLabel, badge = stringResource(R.string.setup_mifflin_st_jeor), accentColor = accentColor)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SexOptionCard(
                title = stringResource(R.string.setup_male),
                subtitle = stringResource(R.string.setup_metabolic_baseline),
                icon = Icons.Filled.Male,
                accentColor = accentColor,
                isSelected = sex == BiologicalSex.MALE,
                onClick = { onSexChange(BiologicalSex.MALE) },
                modifier = Modifier.weight(1f)
            )

            SexOptionCard(
                title = stringResource(R.string.setup_female),
                subtitle = stringResource(R.string.setup_metabolic_baseline),
                icon = Icons.Filled.Female,
                accentColor = accentColor,
                isSelected = sex == BiologicalSex.FEMALE,
                onClick = { onSexChange(BiologicalSex.FEMALE) },
                modifier = Modifier.weight(1f)
            )
        }

        SectionHeaderPill(label = onboarding.step1SecondaryQuestionLabel, badge = stringResource(R.string.setup_tap), accentColor = accentColor)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DimensionStepperCard(
                label = "Age",
                subtitle = stringResource(R.string.setup_years_old),
                valueText = age.toString(),
                unitText = stringResource(R.string.setup_yrs),
                accentColor = accentColor,
                onDecrement = { if (age > 14) onAgeChange(age - 1) },
                onIncrement = { if (age < 100) onAgeChange(age + 1) }
            )

            DimensionStepperCard(
                label = "Height",
                subtitle = stringResource(R.string.setup_stature_centimeters),
                valueText = heightCm.toInt().toString(),
                unitText = stringResource(R.string.setup_cm),
                accentColor = accentColor,
                onDecrement = { if (heightCm > 100) onHeightChange(heightCm - 1.0) },
                onIncrement = { if (heightCm < 240) onHeightChange(heightCm + 1.0) }
            )

            DimensionStepperCard(
                label = stringResource(R.string.setup_body_weight),
                subtitle = stringResource(R.string.setup_current_morning_weight),
                valueText = "%.1f".format(Locale.US, weightKg),
                unitText = stringResource(R.string.setup_kg),
                accentColor = accentColor,
                onDecrement = { if (weightKg > 30.0) onWeightChange(weightKg - 0.5) },
                onIncrement = { if (weightKg < 250.0) onWeightChange(weightKg + 0.5) }
            )
        }

        SectionHeaderPill(label = stringResource(R.string.setup_daily_activity_neat_baseline), badge = stringResource(R.string.setup_tdee_multiplier), accentColor = VirtueLuxury.BotanicalSage)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                DailyOccupation.DESK to stringResource(R.string.setup_desk_seated),
                DailyOccupation.LIGHT to stringResource(R.string.setup_lightly_active),
                DailyOccupation.ON_FEET to stringResource(R.string.setup_feet_walking),
                DailyOccupation.PHYSICAL to stringResource(R.string.setup_physical_labor)
            ).forEach { (level, label) ->
                val isSelected = occupation == level
                Surface(
                    onClick = { onOccupationChange(level) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) accentColor else VirtueLuxury.SmokedCard,
                    border = BorderStroke(1.5.dp, if (isSelected) accentColor else VirtueLuxury.GlassBorder)
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) VirtueLuxury.OnHearth else VirtueLuxury.AlabasterText,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp)
                    )
                }
            }
        }

        ScientificInsightCard(note = onboarding.step1InsightNote, accentColor = accentColor, icon = Icons.Filled.Lock)
    }
}

// ===============================================================
// STEP 1 (B) & STEP 2: BESPOKE PROGRAM-SPECIFIC INTAKE QUESTIONS
// ===============================================================
@Composable
private fun StepBespokeAssessmentQuestions(
    title: String,
    subtitle: String,
    accentColor: Color,
    isCompactWidth: Boolean,
    primaryLabel: String,
    primaryBadge: String?,
    primaryOptions: List<AssessmentOptionSpec>,
    selectedPrimaryIndex: Int,
    onSelectPrimary: (Int, AssessmentOptionSpec) -> Unit,
    secondaryLabel: String,
    secondaryBadge: String?,
    secondaryOptions: List<AssessmentOptionSpec>,
    selectedSecondaryIndex: Int,
    onSelectSecondary: (Int, AssessmentOptionSpec) -> Unit,
    insightNote: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title,
                style = if (isCompactWidth) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
                color = VirtueLuxury.AlabasterText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = VirtueLuxury.StoneMuted,
                lineHeight = 20.sp
            )
        }

        if (primaryOptions.isNotEmpty()) {
            SectionHeaderPill(
                label = primaryLabel,
                badge = primaryBadge ?: stringResource(R.string.setup_select_1),
                accentColor = accentColor
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                primaryOptions.forEachIndexed { index, option ->
                    BespokeAssessmentOptionCard(
                        indexNumber = index + 1,
                        option = option,
                        accentColor = accentColor,
                        isSelected = selectedPrimaryIndex == index,
                        onClick = { onSelectPrimary(index, option) }
                    )
                }
            }
        }

        if (secondaryOptions.isNotEmpty()) {
            Spacer(Modifier.height(2.dp))
            SectionHeaderPill(
                label = secondaryLabel,
                badge = secondaryBadge ?: stringResource(R.string.setup_select_1),
                accentColor = VirtueLuxury.BotanicalSage
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                secondaryOptions.forEachIndexed { index, option ->
                    BespokeAssessmentOptionCard(
                        indexNumber = index + 1,
                        option = option,
                        accentColor = accentColor,
                        isSelected = selectedSecondaryIndex == index,
                        onClick = { onSelectSecondary(index, option) }
                    )
                }
            }
        }

        ScientificInsightCard(
            note = insightNote,
            accentColor = accentColor,
            icon = Icons.Filled.AutoAwesome
        )
    }
}

// ==================================================
// STEP 3: BESPOKE SCHEDULE & SETUP
// ==================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step3BespokeScheduleAndSetup(
    onboarding: ProgramOnboardingSpec,
    accentColor: Color,
    isCompactWidth: Boolean,
    minutes: Int,
    onMinutesChange: (Int) -> Unit,
    days: Int,
    onDaysChange: (Int) -> Unit,
    equipment: ProgramEquipment,
    onEquipmentChange: (ProgramEquipment) -> Unit,
    startEpochDay: Long,
    onOpenDatePicker: () -> Unit
) {
    val weeklyTotalMinutes = minutes * days
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = onboarding.step3Title,
                style = if (isCompactWidth) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
                color = VirtueLuxury.AlabasterText
            )
            Text(
                text = onboarding.step3Subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = VirtueLuxury.StoneMuted,
                lineHeight = 20.sp
            )
        }

        // Live Weekly Dosage Summary Pill Card
        val isDarkStep3 = VirtueLuxury.isDark
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isDarkStep3) Modifier else Modifier.virtueGlassCard(shape = RoundedCornerShape(20.dp))),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = if (isDarkStep3) VirtueLuxury.SmokedCard else Color.Transparent),
            border = if (isDarkStep3) BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)) else null
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.setup_weekly_protocol_dose),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        letterSpacing = 0.9.sp
                    )
                    Text(
                        text = stringResource(R.string.setup_active_days_recovery_days, days, 7 - days),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = VirtueLuxury.AlabasterText
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accentColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = stringResource(R.string.setup_min_wk, weeklyTotalMinutes),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = VirtueLuxury.AlabasterText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        SectionHeaderPill(label = onboarding.step3MinutesLabel, badge = stringResource(R.string.setup_min_day, minutes), accentColor = accentColor)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            onboarding.step3MinuteChoices.forEach { min ->
                val isSelected = minutes == min
                Surface(
                    onClick = { onMinutesChange(min) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) accentColor else VirtueLuxury.SmokedCard,
                    border = BorderStroke(1.5.dp, if (isSelected) accentColor else VirtueLuxury.GlassBorder)
                ) {
                    Text(
                        text = stringResource(R.string.setup_min, min),
                        color = if (isSelected) VirtueLuxury.OnHearth else VirtueLuxury.AlabasterText,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                    )
                }
            }
        }

        SectionHeaderPill(label = onboarding.step3DaysLabel, badge = stringResource(R.string.setup_days_wk, days), accentColor = accentColor)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            onboarding.step3DayChoices.forEach { d ->
                val isSelected = days == d
                Surface(
                    onClick = { onDaysChange(d) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) accentColor else VirtueLuxury.SmokedCard,
                    border = BorderStroke(1.5.dp, if (isSelected) accentColor else VirtueLuxury.GlassBorder)
                ) {
                    Text(
                        text = stringResource(R.string.setup_days_wk, d),
                        color = if (isSelected) VirtueLuxury.OnHearth else VirtueLuxury.AlabasterText,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                    )
                }
            }
        }

        if (onboarding.showEquipmentSelector && onboarding.step3EquipmentOptions.isNotEmpty()) {
            SectionHeaderPill(label = onboarding.step3EquipmentLabel, badge = equipment.displayName(), accentColor = accentColor)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                onboarding.step3EquipmentOptions.forEach { option ->
                    val mappedEq = option.mappedEquipment ?: ProgramEquipment.NONE
                    val icon = when (mappedEq) {
                        ProgramEquipment.NONE -> Icons.Filled.SelfImprovement
                        ProgramEquipment.HOME_BASIC -> Icons.Filled.Home
                        ProgramEquipment.GYM -> Icons.Filled.FitnessCenter
                    }
                    EquipmentOptionCard(
                        title = option.title,
                        subtitle = option.subtitle,
                        icon = icon,
                        accentColor = accentColor,
                        isSelected = equipment == mappedEq,
                        onClick = { onEquipmentChange(mappedEq) }
                    )
                }
            }
        }

        SectionHeaderPill(label = stringResource(R.string.setup_start_date), badge = stringResource(R.string.setup_flexible), accentColor = accentColor)
        Card(
            onClick = onOpenDatePicker,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isDarkStep3) Modifier else Modifier.virtueGlassCard(shape = RoundedCornerShape(20.dp))),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = if (isDarkStep3) VirtueLuxury.SmokedCard else Color.Transparent),
            border = if (isDarkStep3) BorderStroke(1.dp, VirtueLuxury.GlassBorder) else null
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 15.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(accentColor.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = LocalDate.ofEpochDay(startEpochDay).format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy")),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = VirtueLuxury.AlabasterText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (startEpochDay == LocalDate.now().toEpochDay()) stringResource(R.string.setup_day_1_begins_today) else stringResource(R.string.setup_scheduled_future_launch),
                            style = MaterialTheme.typography.bodySmall,
                            color = VirtueLuxury.BotanicalSage
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = VirtueLuxury.ElevatedSurface,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = stringResource(R.string.setup_change),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = VirtueLuxury.AlabasterText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

// =========================================================================
// STEP 4: BESPOKE DIAGNOSTIC BLUEPRINT + EMBEDDED 7-DAY SCHEDULE PREVIEW
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step4BespokeDiagnosticReview(
    template: ProgramTemplate,
    summary: ProgramDiagnosticSummary,
    accentColor: Color,
    isCompactWidth: Boolean,
    previewActivities: List<ScheduledProgramActivity>,
    startEpochDay: Long,
    isAdjusting: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                shape = RoundedCornerShape(50),
                color = accentColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
            ) {
                Text(
                    text = stringResource(R.string.setup_diagnostic_blueprint_ready),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    letterSpacing = 0.9.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = summary.step4Headline,
                style = if (isCompactWidth) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
                color = VirtueLuxury.AlabasterText
            )
            Text(
                text = summary.step4Subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = VirtueLuxury.StoneMuted,
                lineHeight = 20.sp
            )
        }

        // RESPONSIVE DIAGNOSTIC METRICS GRID (never squishes on compact phones)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            summary.metrics.forEach { metric ->
                StatCard(
                    label = metric.label,
                    value = metric.value,
                    unit = metric.unit,
                    isCompactWidth = isCompactWidth,
                    isHighlighted = metric.isHighlighted,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // MULTI-SEGMENT PROTOCOL / MACRO DISTRIBUTION CARD
        val isDarkStep4 = VirtueLuxury.isDark
        if (summary.segments.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isDarkStep4) Modifier else Modifier.virtueGlassCard(shape = RoundedCornerShape(22.dp))),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = if (isDarkStep4) VirtueLuxury.SmokedCard else Color.Transparent),
                border = if (isDarkStep4) BorderStroke(1.dp, VirtueLuxury.GlassBorder) else null
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = summary.breakdownCardTitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = VirtueLuxury.HearthGlow,
                            letterSpacing = 0.8.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VirtueLuxury.SageContainer,
                            border = BorderStroke(1.dp, VirtueLuxury.BotanicalSage.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = summary.breakdownBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = VirtueLuxury.BotanicalSage,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // Segmented Distribution Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(VirtueLuxury.InputSurface),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        summary.segments.forEach { segment ->
                            Box(
                                modifier = Modifier
                                    .weight(segment.weight.coerceAtLeast(1f))
                                    .fillMaxHeight()
                                    .background(VirtueLuxury.adaptiveAccent(segment.colorHex))
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        summary.segments.forEach { segment ->
                            MacroItem(
                                label = segment.label,
                                value = segment.valueText,
                                sublabel = segment.sublabel,
                                color = VirtueLuxury.adaptiveAccent(segment.colorHex),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // BESPOKE PRESCRIPTION & CADENCE SUMMARY CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isDarkStep4) Modifier else Modifier.virtueGlassCard(shape = RoundedCornerShape(22.dp))),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = if (isDarkStep4) BorderStroke(1.2.dp, accentColor.copy(alpha = 0.55f)) else null
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isDarkStep4) {
                            Modifier.background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        accentColor.copy(alpha = 0.16f),
                                        VirtueLuxury.SmokedCard
                                    )
                                ),
                                shape = RoundedCornerShape(22.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = summary.prescriptionTitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor,
                            letterSpacing = 0.9.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = summary.prescriptionHeadline,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = VirtueLuxury.AlabasterText
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                color = accentColor.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WorkspacePremium,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Text(
                    text = summary.prescriptionDetail,
                    style = MaterialTheme.typography.bodySmall,
                    color = VirtueLuxury.StoneMuted,
                    lineHeight = 19.sp
                )
                Text(
                    text = stringResource(R.string.setup_launch_date, LocalDate.ofEpochDay(startEpochDay).format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"))),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = VirtueLuxury.BotanicalSage
                )
            }
        }

        // 3-PHASE SYLLABUS ROADMAP
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isDarkStep4) Modifier else Modifier.virtueGlassCard(shape = RoundedCornerShape(22.dp))),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = if (isDarkStep4) VirtueLuxury.SmokedCard else Color.Transparent),
            border = if (isDarkStep4) BorderStroke(1.dp, VirtueLuxury.GlassBorder) else null
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.setup_day_periodized_syllabus, template.durationDays),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    letterSpacing = 1.sp
                )
                template.phases.forEach { phase ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = accentColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = stringResource(R.string.setup_p, phase.number),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = VirtueLuxury.AlabasterText,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.setup_days, phase.startDay, phase.endDay, phase.title),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = VirtueLuxury.AlabasterText
                            )
                            Text(
                                text = phase.activityTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = VirtueLuxury.StoneMuted
                            )
                        }
                    }
                }
            }
        }

        // EMBEDDED WEEK-1 DAILY SCHEDULE PREVIEW (Eliminates redundant 5th Review Screen!)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
            border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAdjusting) stringResource(R.string.setup_recalibrated_next_7_days) else stringResource(R.string.setup_week_1_daily_schedule_preview),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = VirtueLuxury.BotanicalSage,
                        letterSpacing = 0.9.sp
                    )
                    Text(
                        text = stringResource(R.string.setup_active_rest, previewActivities.count { it.estimatedMinutes > 0 }, previewActivities.count { it.estimatedMinutes == 0 }),
                        style = MaterialTheme.typography.labelSmall,
                        color = VirtueLuxury.StoneMuted
                    )
                }

                previewActivities.forEach { activity ->
                    val isRest = activity.estimatedMinutes == 0
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isRest) VirtueLuxury.InputSurface else VirtueLuxury.SmokedSurface,
                        border = BorderStroke(1.dp, if (isRest) VirtueLuxury.GlassBorderSubtle else VirtueLuxury.GlassBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = stringResource(
                            R.string.setup_day,
                            activity.dayIndex,
                            LocalDate.ofEpochDay(activity.epochDay).format(DateTimeFormatter.ofPattern("EEE, MMM d"))
                        ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isRest) VirtueLuxury.PewterSubtle else accentColor
                                )
                                Text(
                                    text = activity.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isRest) VirtueLuxury.StoneMuted else VirtueLuxury.AlabasterText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isRest) VirtueLuxury.ElevatedSurface else VirtueLuxury.SageContainer,
                                border = BorderStroke(
                                    1.dp,
                                    if (isRest) VirtueLuxury.GlassBorder else VirtueLuxury.BotanicalSage.copy(alpha = 0.4f)
                                )
                            ) {
                                Text(
                                    text = if (isRest) stringResource(R.string.setup_rest) else stringResource(R.string.setup_m, activity.estimatedMinutes),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isRest) VirtueLuxury.StoneMuted else VirtueLuxury.BotanicalSage,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================================================
// SLEEK LUXURY HELPER COMPONENTS & CARDS
// ==================================================
@Composable
private fun SectionHeaderPill(
    label: String,
    badge: String?,
    accentColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accentColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = VirtueLuxury.AlabasterText.copy(alpha = 0.9f),
                letterSpacing = 0.9.sp
            )
        }
        if (!badge.isNullOrBlank()) {
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = accentColor.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = VirtueLuxury.AlabasterText,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun ScientificInsightCard(
    note: String,
    accentColor: Color,
    icon: ImageVector
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = VirtueLuxury.InputSurface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(accentColor.copy(alpha = 0.16f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.setup_clinical_performance_rationale),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    color = VirtueLuxury.StoneMuted,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BespokeAssessmentOptionCard(
    indexNumber: Int,
    option: AssessmentOptionSpec,
    accentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) accentColor else VirtueLuxury.GlassBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = if (isSelected) {
                        Brush.horizontalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.18f),
                                VirtueLuxury.SmokedCard
                            )
                        )
                    } else {
                        Brush.horizontalGradient(
                            colors = listOf(VirtueLuxury.SmokedCard, VirtueLuxury.SmokedSurface)
                        )
                    }
                )
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left numbered badge
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(
                        color = if (isSelected) accentColor else VirtueLuxury.ElevatedSurface,
                        shape = RoundedCornerShape(11.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "0$indexNumber",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isSelected) VirtueLuxury.OnHearth else VirtueLuxury.StoneMuted
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = option.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = VirtueLuxury.AlabasterText
                    )

                    if (!option.badge.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) accentColor.copy(alpha = 0.22f) else VirtueLuxury.ElevatedSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) accentColor.copy(alpha = 0.6f) else VirtueLuxury.GlassBorder
                            )
                        ) {
                            Text(
                                text = option.badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) VirtueLuxury.AlabasterText else VirtueLuxury.HearthGlow,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = option.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isSelected) VirtueLuxury.AlabasterText.copy(alpha = 0.85f) else VirtueLuxury.StoneMuted,
                    lineHeight = 17.sp
                )
            }

            SelectionCheckCircle(isSelected = isSelected, accentColor = accentColor)
        }
    }
}

@Composable
private fun SexOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) VirtueLuxury.HearthContainer else VirtueLuxury.SmokedCard
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) accentColor else VirtueLuxury.GlassBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(
                            color = if (isSelected) accentColor.copy(alpha = 0.22f) else VirtueLuxury.ElevatedSurface,
                            shape = RoundedCornerShape(11.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (isSelected) accentColor else VirtueLuxury.StoneMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                SelectionCheckCircle(isSelected = isSelected, accentColor = accentColor)
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = VirtueLuxury.AlabasterText
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = VirtueLuxury.StoneMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DimensionStepperCard(
    label: String,
    subtitle: String,
    valueText: String,
    unitText: String,
    accentColor: Color,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = VirtueLuxury.AlabasterText
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = VirtueLuxury.StoneMuted
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StepperButton(symbol = "−", accentColor = accentColor, onClick = onDecrement)

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.widthIn(min = 72.dp),
                ) {
                    Text(
                        text = valueText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = VirtueLuxury.AlabasterText
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = unitText,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }

                StepperButton(symbol = "+", accentColor = accentColor, onClick = onIncrement)
            }
        }
    }
}

@Composable
private fun StepperButton(
    symbol: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(38.dp),
        shape = RoundedCornerShape(12.dp),
        color = VirtueLuxury.ElevatedSurface,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = VirtueLuxury.AlabasterText
            )
        }
    }
}

@Composable
private fun EquipmentOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) VirtueLuxury.HearthContainer else VirtueLuxury.SmokedCard
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) accentColor else VirtueLuxury.GlassBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = if (isSelected) accentColor.copy(alpha = 0.22f) else VirtueLuxury.ElevatedSurface,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (isSelected) accentColor else VirtueLuxury.StoneMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = VirtueLuxury.AlabasterText
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = VirtueLuxury.StoneMuted
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            SelectionCheckCircle(isSelected = isSelected, accentColor = accentColor)
        }
    }
}

@Composable
private fun SelectionCheckCircle(
    isSelected: Boolean,
    accentColor: Color = VirtueLuxury.Hearth
) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (isSelected) accentColor else Color.Transparent)
            .border(
                width = 1.5.dp,
                color = if (isSelected) accentColor else VirtueLuxury.GlassBorderStrong,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = stringResource(R.string.setup_selected),
                tint = VirtueLuxury.OnHearth,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    unit: String,
    isCompactWidth: Boolean,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) VirtueLuxury.SageContainer else VirtueLuxury.SmokedCard
        ),
        border = BorderStroke(
            width = if (isHighlighted) 1.4.dp else 1.dp,
            color = if (isHighlighted) VirtueLuxury.BotanicalSage.copy(alpha = 0.6f) else VirtueLuxury.GlassBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = if (isCompactWidth) 6.dp else 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (isCompactWidth) 9.sp else 10.sp,
                color = if (isHighlighted) VirtueLuxury.BotanicalSage else VirtueLuxury.StoneMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = if (isCompactWidth) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (isHighlighted) VirtueLuxury.BotanicalSage else VirtueLuxury.AlabasterText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                fontSize = if (isCompactWidth) 9.sp else 10.sp,
                color = VirtueLuxury.PewterSubtle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MacroItem(
    label: String,
    value: String,
    sublabel: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(color, CircleShape)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = VirtueLuxury.AlabasterText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = VirtueLuxury.AlabasterText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = sublabel,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = VirtueLuxury.StoneMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
