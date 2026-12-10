package com.virtue.habittracker.presentation.programs

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.virtue.habittracker.domain.model.program.ProgramCatalog
import com.virtue.habittracker.domain.model.program.ProgramCategory
import com.virtue.habittracker.domain.model.program.ProgramExperience
import com.virtue.habittracker.domain.model.program.ProgramPreferences
import com.virtue.habittracker.domain.model.program.ProgramProgress
import com.virtue.habittracker.domain.model.program.ProgramStatus
import com.virtue.habittracker.domain.model.program.WorkActivityLevel
import com.virtue.habittracker.domain.model.program.catalog.ProgramDefinition
import com.virtue.habittracker.presentation.SectionLoading
import com.virtue.habittracker.presentation.theme.VirtueGlassPill
import com.virtue.habittracker.presentation.theme.VirtueGlassTokens
import com.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.virtue.habittracker.presentation.theme.VirtueLuxury
import com.virtue.habittracker.presentation.theme.VirtueTabBackdropColor
import com.virtue.habittracker.presentation.theme.virtueCanvasBackground
import com.virtue.habittracker.presentation.theme.virtueGlassCard
import java.time.LocalDate

private enum class ProgramRoute { CATALOG, DETAIL, PERSONALIZE, ACTIVE, ADJUST_PERSONALIZE }

data class ProgramFeatureTag(
    val label: String,
    val icon: ImageVector
)

data class PrimaryFocusProgram(
    val id: String,
    val title: String,
    val description: String,
    val category: ProgramCategory,
    val iconVector: ImageVector,
    val accentColor: Color,
    val isRecommended: Boolean = false,
    val tags: List<ProgramFeatureTag>,
    val templateId: String
)

private fun ProgramDefinition.toPrimaryFocusProgram(): PrimaryFocusProgram {
    val icon = when (template.id) {
        "home-strength-60" -> Icons.Filled.FitnessCenter
        "weight-habits-90" -> Icons.Filled.MonitorWeight
        "stamina-60" -> Icons.Filled.Bolt
        "movement-30", "fitness-wellness-60" -> Icons.Filled.SelfImprovement
        "mindful-30" -> Icons.Filled.Psychology
        "cbt-sleep-30" -> Icons.Filled.Bedtime
        "gratitude-30" -> Icons.Filled.Favorite
        "dopamine-detox-30", "personal-development-30" -> Icons.Filled.AutoAwesome
        "grooming-30" -> Icons.Filled.Spa
        "skincare-30" -> Icons.Filled.FaceRetouchingNatural
        else -> Icons.Filled.SelfImprovement
    }
    val tagIcons = listOf(
        Icons.Filled.CalendarMonth,
        Icons.Filled.AutoAwesome,
        Icons.Filled.Schedule
    )
    return PrimaryFocusProgram(
        id = template.id,
        title = template.title,
        description = template.description,
        category = template.category,
        iconVector = icon,
        accentColor = Color(accentHex),
        isRecommended = isRecommended,
        tags = highlightTags.mapIndexed { index, label ->
            ProgramFeatureTag(label, tagIcons.getOrElse(index) { Icons.Filled.Schedule })
        },
        templateId = template.id
    )
}

val focusPrograms: List<PrimaryFocusProgram> by lazy {
    ProgramCatalog.definitions.map { it.toPrimaryFocusProgram() }
}

private val ProgramCategoriesFilterList: List<Pair<ProgramCategory?, String>> by lazy {
    listOf(
        null to "All (${focusPrograms.size})",
        ProgramCategory.FITNESS to "Fitness",
        ProgramCategory.MINDFULNESS to "Mind & Sleep (CBT)",
        ProgramCategory.PERSONAL_DEVELOPMENT to "Focus & Dopamine",
        ProgramCategory.SELF_GROOMING to "Grooming & Skin"
    )
}

@Composable
fun ProgramsTab(
    modifier: Modifier,
    visible: Boolean,
    recommendedProgramId: String? = null,
    onFullScreenChange: (Boolean) -> Unit,
    openActiveEnrollmentId: String? = null,
    onConsumedOpenActiveEnrollment: () -> Unit = {},
    onNavigationLoadingChange: (String?) -> Unit = {},
    onBackToHome: () -> Unit = {},
    vm: ProgramsViewModel = hiltViewModel()
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val initialPendingId = openActiveEnrollmentId?.takeIf { it.isNotBlank() }
    var route by remember {
        mutableStateOf(if (initialPendingId != null) ProgramRoute.ACTIVE else ProgramRoute.CATALOG)
    }
    var selectedTemplateId by remember {
        mutableStateOf(
            initialPendingId?.let { id ->
                state.programs.firstOrNull { it.enrollment.id == id }?.enrollment?.templateId
            }
        )
    }
    var selectedEnrollmentId by remember { mutableStateOf(initialPendingId) }
    var openedDirectlyFromHome by remember { mutableStateOf(initialPendingId != null) }
    var draftPreferences by remember { mutableStateOf(ProgramPreferences()) }
    var draftStartEpochDay by remember { mutableStateOf(LocalDate.now().toEpochDay()) }

    val pendingOpenId = openActiveEnrollmentId
    LaunchedEffect(openActiveEnrollmentId, state.programs) {
        val targetId = openActiveEnrollmentId
        if (!targetId.isNullOrBlank()) {
            val targetProgress = state.programs.firstOrNull { it.enrollment.id == targetId }
                ?: state.programs.firstOrNull { it.enrollment.status == ProgramStatus.ACTIVE }
            selectedEnrollmentId = targetProgress?.enrollment?.id ?: targetId
            selectedTemplateId = targetProgress?.enrollment?.templateId
            route = ProgramRoute.ACTIVE
            openedDirectlyFromHome = true
            onFullScreenChange(true)
            onConsumedOpenActiveEnrollment()
        }
    }

    val selectedTemplate = vm.catalog.firstOrNull { it.id == selectedTemplateId }
    val selectedProgress = state.programs.firstOrNull { it.enrollment.id == selectedEnrollmentId }

    val exitActiveProgram: () -> Unit = {
        onNavigationLoadingChange(null)
        if (openedDirectlyFromHome) {
            openedDirectlyFromHome = false
            onFullScreenChange(false)
            route = ProgramRoute.CATALOG
            onBackToHome()
        } else {
            route = ProgramRoute.CATALOG
        }
    }

    val openPersonalizeOrActiveForTemplate: (String) -> Unit = { templateId ->
        openedDirectlyFromHome = false
        // If user already has an ACTIVE or PAUSED enrollment for this template, open it directly!
        val existingEnrollment = state.programs.firstOrNull {
            it.enrollment.templateId == templateId &&
                (it.enrollment.status == ProgramStatus.ACTIVE || it.enrollment.status == ProgramStatus.PAUSED)
        }
        if (existingEnrollment != null) {
            selectedEnrollmentId = existingEnrollment.enrollment.id
            selectedTemplateId = templateId
            route = ProgramRoute.ACTIVE
        } else {
            selectedTemplateId = templateId
            val template = vm.catalog.firstOrNull { it.id == templateId }
            if (template != null) {
                draftPreferences = ProgramPreferences(
                    availableMinutesPerDay = template.defaultMinutesPerDay.coerceIn(5, 90),
                    availableDaysPerWeek = 5,
                    experience = ProgramExperience.BEGINNER,
                    workActivityLevel = WorkActivityLevel.MIXED,
                    equipment = template.equipment
                )
            }
            draftStartEpochDay = LocalDate.now().toEpochDay()
            route = ProgramRoute.PERSONALIZE
        }
    }

    // Keep app navigation visible while the preview is shown over the catalogue.
    val effectiveRoute = if (!pendingOpenId.isNullOrBlank()) ProgramRoute.ACTIVE else route
    LaunchedEffect(effectiveRoute) {
        onFullScreenChange(effectiveRoute != ProgramRoute.CATALOG && effectiveRoute != ProgramRoute.DETAIL)
    }

    BackHandler(enabled = visible && effectiveRoute != ProgramRoute.CATALOG) {
        when (effectiveRoute) {
            ProgramRoute.DETAIL -> route = ProgramRoute.CATALOG
            ProgramRoute.PERSONALIZE -> route = ProgramRoute.CATALOG
            ProgramRoute.ACTIVE -> exitActiveProgram()
            ProgramRoute.ADJUST_PERSONALIZE -> route = ProgramRoute.ACTIVE
            ProgramRoute.CATALOG -> route = ProgramRoute.CATALOG
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VirtueTabBackdropColor)
    ) {
        when (effectiveRoute) {
            ProgramRoute.CATALOG, ProgramRoute.DETAIL -> {
                PrimaryFocusProgramScreen(
                    state = state,
                    recommendedProgramId = recommendedProgramId,
                    onSelectCategory = vm::selectCategory,
                    onOpenTemplate = openPersonalizeOrActiveForTemplate,
                    onPreviewTemplate = { templateId ->
                        openedDirectlyFromHome = false
                        selectedTemplateId = templateId
                        route = ProgramRoute.DETAIL
                    },
                    onOpenProgram = { progress ->
                        openedDirectlyFromHome = false
                        selectedEnrollmentId = progress.enrollment.id
                        selectedTemplateId = progress.enrollment.templateId
                        route = ProgramRoute.ACTIVE
                    }
                )
                if (effectiveRoute == ProgramRoute.DETAIL && selectedTemplate != null) {
                    val isAlreadyEnrolled = state.programs.any {
                        it.enrollment.templateId == selectedTemplate.id &&
                            (it.enrollment.status == ProgramStatus.ACTIVE || it.enrollment.status == ProgramStatus.PAUSED)
                    }
                    ProgramDetailScreen(
                        template = selectedTemplate,
                        isEnrolled = isAlreadyEnrolled,
                        onBack = { route = ProgramRoute.CATALOG },
                        onPersonalize = { openPersonalizeOrActiveForTemplate(selectedTemplate.id) }
                    )
                }
            }
            ProgramRoute.PERSONALIZE, ProgramRoute.ADJUST_PERSONALIZE -> selectedTemplate?.let { template ->
                ProgramPersonalizationScreen(
                    template = template,
                    initialPreferences = draftPreferences,
                    initialStartEpochDay = draftStartEpochDay,
                    isAdjusting = effectiveRoute == ProgramRoute.ADJUST_PERSONALIZE,
                    isSaving = state.isStarting,
                    onBack = {
                        route = if (effectiveRoute == ProgramRoute.ADJUST_PERSONALIZE) ProgramRoute.ACTIVE else ProgramRoute.CATALOG
                    },
                    onContinue = { preferences, startEpochDay, _ ->
                        draftPreferences = preferences
                        draftStartEpochDay = startEpochDay
                        if (effectiveRoute == ProgramRoute.ADJUST_PERSONALIZE && selectedEnrollmentId != null) {
                            vm.replanProgram(selectedEnrollmentId!!, preferences)
                            route = ProgramRoute.ACTIVE
                        } else {
                            vm.startProgram(template.id, startEpochDay, preferences)
                            selectedTemplateId = template.id
                            selectedEnrollmentId = null
                            route = ProgramRoute.ACTIVE
                        }
                    }
                )
            }
            ProgramRoute.ACTIVE -> {
                if (state.isInitialLoading || state.isStarting) {
                    SectionLoading(Modifier.fillMaxSize(), "Loading your program…")
                } else {
                    val targetEnrollmentId = pendingOpenId ?: selectedEnrollmentId
                    val progress = selectedProgress
                        ?: state.programs.firstOrNull {
                            if (targetEnrollmentId != null) it.enrollment.id == targetEnrollmentId
                            else it.enrollment.templateId == selectedTemplateId
                        }
                        ?: state.programs.firstOrNull()
                    if (progress != null) {
                        val template = vm.catalog.firstOrNull { it.id == progress.enrollment.templateId }
                        if (template == null) {
                            Text("This program is no longer available.", Modifier.padding(20.dp))
                        } else {
                            ActiveProgramScreen(
                                progress = progress,
                                onBack = exitActiveProgram,
                                onAdjust = {
                                    selectedEnrollmentId = progress.enrollment.id
                                    selectedTemplateId = template.id
                                    draftPreferences = progress.enrollment.preferences
                                    draftStartEpochDay = progress.enrollment.startEpochDay
                                    route = ProgramRoute.ADJUST_PERSONALIZE
                                },
                                onActivityStatus = vm::setActivityStatus,
                                onProgramStatus = { status -> vm.setEnrollmentStatus(progress.enrollment.id, status) },
                                onDelete = {
                                    vm.deleteEnrollment(progress.enrollment.id)
                                    selectedEnrollmentId = null
                                    exitActiveProgram()
                                }
                            )
                        }
                    } else {
                        Text("This program is no longer available.", Modifier.padding(20.dp))
                    }
                }
            }
        }
    }

    state.message?.let { message ->
        AlertDialog(
            onDismissRequest = vm::clearMessage,
            containerColor = VirtueLuxury.SmokedCard,
            titleContentColor = VirtueLuxury.AlabasterText,
            textContentColor = VirtueLuxury.StoneMuted,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Programs", style = MaterialTheme.typography.headlineSmall) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = vm::clearMessage) {
                    Text("OK", color = VirtueLuxury.Hearth, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun PrimaryFocusProgramScreen(
    state: ProgramsUiState,
    recommendedProgramId: String? = null,
    onSelectCategory: (ProgramCategory?) -> Unit,
    onOpenTemplate: (String) -> Unit,
    onPreviewTemplate: (String) -> Unit,
    onOpenProgram: (ProgramProgress) -> Unit
) {
    val activeEnrollments = remember(state.programs) {
        state.programs.filter {
            it.enrollment.status == ProgramStatus.ACTIVE || it.enrollment.status == ProgramStatus.PAUSED
        }.ifEmpty { state.programs }
    }
    var selectedActiveIndex by remember(activeEnrollments.size) { mutableIntStateOf(0) }
    val activeEnrollment = activeEnrollments.getOrNull(
        selectedActiveIndex.coerceIn(0, (activeEnrollments.size - 1).coerceAtLeast(0))
    )

    val enrolledByTemplateId = remember(state.programs) {
        state.programs
            .filter { it.enrollment.status == ProgramStatus.ACTIVE || it.enrollment.status == ProgramStatus.PAUSED }
            .associateBy { it.enrollment.templateId }
    }

    val visiblePrograms = remember(state.selectedCategory, recommendedProgramId) {
        val category = state.selectedCategory
        val base = if (category == null) focusPrograms else focusPrograms.filter { it.category == category }
        if (recommendedProgramId.isNullOrBlank()) {
            base
        } else {
            val matched = base.filter { it.templateId == recommendedProgramId }
            val others = base.filterNot { it.templateId == recommendedProgramId }
            matched + others
        }
    }

    val isDark = VirtueLuxury.isDark
    val layout = VirtueLuxury.layout
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(
            start = layout.screenHorizontalPadding,
            end = layout.screenHorizontalPadding,
            top = 6.dp,
            bottom = layout.bottomContentClearance
        ),
        verticalArrangement = Arrangement.spacedBy(layout.screenVerticalSpacing)
    ) {
            // Top Header Row with Eyebrow on left and interactive "Active" pill on top right
            item(key = "programs_header", contentType = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GUIDED WELLNESS PLANS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = VirtueLuxury.Hearth,
                    letterSpacing = 1.6.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                VirtueGlassPill(
                    selected = false,
                    enabled = activeEnrollment != null,
                    onClick = { activeEnrollment?.let(onOpenProgram) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(
                                    when {
                                        !isDark -> VirtueLuxury.AlabasterText
                                        activeEnrollment != null -> VirtueLuxury.BotanicalSage
                                        else -> VirtueLuxury.Hearth
                                    },
                                    CircleShape
                                )
                        )
                        Text(
                            text = if (activeEnrollments.isNotEmpty()) "Active (${activeEnrollments.size})" else "Plans",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                !isDark -> VirtueLuxury.AlabasterText
                                activeEnrollment != null -> VirtueLuxury.BotanicalSage
                                else -> VirtueLuxury.HearthGlow
                            },
                            fontSize = 11.sp,
                            letterSpacing = 0.4.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            }

            // Multi-Enrollment Switcher Pills (when user has >1 active program, e.g., Fitness + Sleep)
            if (activeEnrollments.size > 1) {
                item(key = "programs_active_switcher", contentType = "switcher") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeEnrollments.forEachIndexed { idx, enrollmentProgress ->
                        val isSelected = idx == selectedActiveIndex
                        if (isDark) {
                            Surface(
                                onClick = { selectedActiveIndex = idx },
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) VirtueLuxury.SageContainer else VirtueLuxury.SmokedCard,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) VirtueLuxury.BotanicalSage else VirtueLuxury.GlassBorder
                                )
                            ) {
                                Text(
                                    text = "${enrollmentProgress.enrollment.titleSnapshot} • ${enrollmentProgress.progressPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) VirtueLuxury.BotanicalSage else VirtueLuxury.StoneMuted,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        } else {
                            VirtueGlassPill(
                                selected = isSelected,
                                onClick = { selectedActiveIndex = idx }
                            ) {
                                Text(
                                    text = "${enrollmentProgress.enrollment.titleSnapshot} · ${enrollmentProgress.progressPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else VirtueLuxury.AlabasterText,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
                }
            }

            // Ongoing Program Summary Hero Card
            if (activeEnrollment != null) {
                item(key = "programs_active_hero", contentType = "active_hero") {
                val animatedPercent by animateFloatAsState(
                    targetValue = (activeEnrollment.progressPercent / 100f).coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
                    label = "ongoingProgramProgress"
                )
                val todaySession = activeEnrollment.todayActivities.firstOrNull()
                val enrollmentShape = RoundedCornerShape(if (isDark) 24.dp else 26.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .virtueGlassCard(
                            shape = enrollmentShape,
                            darkBackground = VirtueLuxury.HeroCardGradient,
                            darkBorderColor = VirtueLuxury.Hearth.copy(alpha = 0.55f),
                            lightElevation = 16.dp
                        )
                        .clickable { onOpenProgram(activeEnrollment) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isDark) VirtueLuxury.SageContainer else Color(0xEBFFFFFF),
                                border = BorderStroke(
                                    1.dp,
                                    if (isDark) VirtueLuxury.BotanicalSage.copy(alpha = 0.45f) else Color.White
                                )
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
                                        text = "ACTIVE ENROLLMENT",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = VirtueLuxury.BotanicalSage,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.8.sp
                                    )
                                }
                            }

                            Text(
                                text = "${activeEnrollment.progressPercent}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isDark) VirtueLuxury.HearthGlow else VirtueGlassTokens.LightAccentText,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Text(
                            text = activeEnrollment.enrollment.titleSnapshot,
                            style = MaterialTheme.typography.headlineSmall,
                            color = VirtueLuxury.AlabasterText
                        )

                        if (todaySession != null) {
                            Text(
                                text = "Today: ${todaySession.title}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = VirtueLuxury.StoneMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        LinearProgressIndicator(
                            progress = { animatedPercent.coerceAtLeast(0.03f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = if (isDark) VirtueLuxury.Hearth else Color(0xFFBC6D42),
                            trackColor = if (isDark) VirtueLuxury.InputSurface else Color(0x22000000)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${activeEnrollment.completedCount}/${activeEnrollment.totalCount} sessions completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = VirtueLuxury.StoneMuted
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Open plan",
                                    color = if (isDark) VirtueLuxury.HearthGlow else VirtueGlassTokens.LightAccentText,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = if (isDark) VirtueLuxury.HearthGlow else VirtueGlassTokens.LightAccentText,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
                }
            }

            // Main Headline & Subtitle
            item(key = "programs_headline", contentType = "headline") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "What would you like support with?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = VirtueLuxury.AlabasterText
                )
                Text(
                    text = "Choose a step-by-step plan for sleep, calm, focus, strength, or daily care. Every plan adapts to your schedule and is 100% free.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VirtueLuxury.StoneMuted,
                    lineHeight = 21.sp
                )
            }
            }

            // Category Filter Pills
            item(key = "programs_category_filters", contentType = "filters") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProgramCategoriesFilterList.forEach { (category, label) ->
                    val isSelected = state.selectedCategory == category
                    VirtueGlassPill(
                        selected = isSelected,
                        onClick = { onSelectCategory(category) }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isSelected && isDark -> VirtueLuxury.OnHearth
                                isSelected -> Color.White
                                else -> VirtueLuxury.AlabasterText
                            },
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp)
                        )
                    }
                }
            }
            }

            // Virtualized Focus Program Cards List (composes only visible cards for instant back transitions)
            items(
                items = visiblePrograms,
                key = { it.id },
                contentType = { "program_card" }
            ) { program ->
                val enrolledProgress = enrolledByTemplateId[program.templateId]
                FocusProgramCard(
                    program = program,
                    enrolledProgress = enrolledProgress,
                    isPersonalMatch = program.templateId == recommendedProgramId,
                    onClick = { onOpenTemplate(program.templateId) },
                    onPreviewClick = { onPreviewTemplate(program.templateId) }
                )
            }

            // Subtle trust badge footer
            item(key = "programs_footer", contentType = "footer") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = VirtueLuxury.Hearth,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "100% free · Tailored to your pace & schedule",
                    style = MaterialTheme.typography.bodySmall,
                    color = VirtueLuxury.PewterSubtle,
                    textAlign = TextAlign.Center
                )
            }
            }
        }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FocusProgramCard(
    program: PrimaryFocusProgram,
    enrolledProgress: ProgramProgress?,
    isPersonalMatch: Boolean = false,
    onClick: () -> Unit,
    onPreviewClick: () -> Unit
) {
    val isDark = VirtueLuxury.isDark
    val isEnrolled = enrolledProgress != null
    val cardAccent = VirtueLuxury.adaptiveAccent(program.accentColor)
    val cardShape = RoundedCornerShape(if (isDark) 24.dp else 26.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .virtueGlassCard(
                shape = cardShape,
                darkBackground = ProgramCardGradient,
                darkBorderColor = when {
                    isEnrolled -> VirtueLuxury.BotanicalSage.copy(alpha = 0.7f)
                    program.isRecommended -> cardAccent.copy(alpha = 0.65f)
                    else -> VirtueLuxury.GlassBorder
                },
                lightElevation = 15.dp
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            // Top Row: Radial-Glow Vector Icon + Status/Recommended Badge + Preview / Action Affordances
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .then(
                                if (isDark) {
                                    Modifier.background(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                cardAccent.copy(alpha = 0.24f),
                                                VirtueLuxury.ElevatedSurface
                                            )
                                        ),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                } else {
                                    Modifier.background(
                                        VirtueGlassTokens.LightMutedIconWell,
                                        RoundedCornerShape(14.dp)
                                    )
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = program.iconVector,
                            contentDescription = null,
                            tint = if (isDark) cardAccent else VirtueLuxury.BotanicalSage,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    if (enrolledProgress != null) {
                        VirtueGlassPill(selected = false) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = VirtueLuxury.BotanicalSage,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "ACTIVE · ${enrolledProgress.progressPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = VirtueLuxury.BotanicalSage,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    } else if (isPersonalMatch) {
                        VirtueGlassPill(selected = false) {
                            Text(
                                text = "MATCHED FOR YOU",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = VirtueLuxury.BotanicalSage,
                                letterSpacing = 0.8.sp,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    } else if (program.isRecommended) {
                        VirtueGlassPill(selected = false) {
                            Text(
                                text = "POPULAR",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) VirtueLuxury.HearthGlow else VirtueGlassTokens.LightAccentText,
                                letterSpacing = 0.9.sp,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    } else {
                        VirtueGlassPill(selected = false) {
                            Text(
                                text = "GUIDED",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = VirtueLuxury.StoneMuted,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VirtueGlassPill(
                        selected = false,
                        onClick = onPreviewClick
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isDark) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = "Preview syllabus",
                                    tint = VirtueLuxury.StoneMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = "Syllabus",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = VirtueLuxury.AlabasterText
                            )
                        }
                    }

                    // Action Arrow Affordance (dark mode keeps round badge; light mode card is tappable cleanly)
                    if (isDark) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(
                                    if (isEnrolled) VirtueLuxury.SageContainer else VirtueLuxury.HearthContainer,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = if (isEnrolled) "Open active program" else "Personalize program",
                                tint = if (isEnrolled) VirtueLuxury.BotanicalSage else VirtueLuxury.HearthGlow,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Title
            Text(
                text = program.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = VirtueLuxury.AlabasterText
            )

            // Description
            Text(
                text = program.description,
                style = MaterialTheme.typography.bodyMedium,
                color = VirtueLuxury.StoneMuted,
                lineHeight = 20.sp
            )

            // Feature Highlight Tag Pills (frosted white pills in Light Mode matching mockup)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                program.tags.forEach { tag ->
                    if (isDark) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = VirtueLuxury.InputSurface,
                            border = BorderStroke(1.dp, VirtueLuxury.GlassBorderSubtle)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = tag.icon,
                                    contentDescription = null,
                                    tint = cardAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = tag.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = VirtueLuxury.AlabasterText.copy(alpha = 0.9f)
                                )
                            }
                        }
                    } else {
                        VirtueGlassPill(selected = false) {
                            Text(
                                text = tag.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = VirtueLuxury.AlabasterText,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(
    name = "Programs Light Glass (412x915dp)",
    device = "spec:width=412dp,height=915dp,dpi=420",
    showBackground = true,
    backgroundColor = 0xFFF2EDE3
)
@Composable
private fun ProgramsLightGlassPreview() {
    VirtueHabitTheme(darkTheme = false) {
        val sampleProgram = focusPrograms.first()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .virtueCanvasBackground()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CURATED PROTOCOLS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = VirtueLuxury.Hearth,
                    letterSpacing = 1.6.sp
                )
                VirtueGlassPill(selected = false) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(Modifier.size(6.dp).background(VirtueLuxury.AlabasterText, CircleShape))
                        Text("Active (2)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = VirtueLuxury.AlabasterText)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VirtueGlassPill(selected = true) {
                    Text("Build Lean Muscle · 2%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                }
                VirtueGlassPill(selected = false) {
                    Text("Aerobic Engine · 2%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = VirtueLuxury.AlabasterText, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .virtueGlassCard(shape = RoundedCornerShape(26.dp), lightElevation = 16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = Color(0xEBFFFFFF)) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(Modifier.size(6.dp).background(VirtueLuxury.BotanicalSage, CircleShape))
                                Text("ACTIVE ENROLLMENT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = VirtueLuxury.BotanicalSage, fontSize = 10.sp)
                            }
                        }
                        Text("2%", style = MaterialTheme.typography.titleMedium, color = VirtueGlassTokens.LightAccentText, fontWeight = FontWeight.ExtraBold)
                    }
                    Text("Build Lean Muscle", style = MaterialTheme.typography.headlineSmall, color = VirtueLuxury.AlabasterText)
                    Text("Today: Foundational Compound Mechanics • Upper Body", style = MaterialTheme.typography.bodySmall, color = VirtueLuxury.StoneMuted)
                    LinearProgressIndicator(
                        progress = { 0.04f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = Color(0xFFBC6D42),
                        trackColor = Color(0x22000000)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("1/36 sessions completed", style = MaterialTheme.typography.bodySmall, color = VirtueLuxury.StoneMuted)
                        Text("Open protocol →", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = VirtueGlassTokens.LightAccentText)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("What's your primary focus?", style = MaterialTheme.typography.headlineMedium, color = VirtueLuxury.AlabasterText)
                Text(
                    "Select a periodized physical, CBT sleep, focus, or aesthetic grooming protocol.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VirtueLuxury.StoneMuted
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VirtueGlassPill(selected = true) { Text("All (12)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp)) }
                VirtueGlassPill(selected = false) { Text("Fitness", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = VirtueLuxury.AlabasterText, modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp)) }
                VirtueGlassPill(selected = false) { Text("Mind & Sleep", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = VirtueLuxury.AlabasterText, modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp)) }
            }

            FocusProgramCard(
                program = sampleProgram,
                enrolledProgress = null,
                onClick = {},
                onPreviewClick = {}
            )
        }
    }
}
