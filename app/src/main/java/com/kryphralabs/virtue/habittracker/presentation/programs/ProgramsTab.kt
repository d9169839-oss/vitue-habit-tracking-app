package com.kryphralabs.virtue.habittracker.presentation.programs

import androidx.compose.ui.res.stringResource
import com.kryphralabs.virtue.habittracker.R
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCategory
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramExperience
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramPreferences
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramProgress
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramTemplate
import com.kryphralabs.virtue.habittracker.domain.model.program.WorkActivityLevel
import com.kryphralabs.virtue.habittracker.domain.model.program.catalog.ProgramDefinition
import com.kryphralabs.virtue.habittracker.presentation.SectionLoading
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueGlassPill
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueGlassTokens
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLuxury
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueTabBackdropColor
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueCanvasBackground
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueGlassCard
import java.time.LocalDate

private enum class ProgramRoute { CATALOG, DETAIL, PERSONALIZE, ACTIVE, ADJUST_PERSONALIZE }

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
    var startTodaySession by remember { mutableStateOf(false) }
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
    LaunchedEffect(visible, effectiveRoute) {
        if (visible) {
            onFullScreenChange(effectiveRoute != ProgramRoute.CATALOG && effectiveRoute != ProgramRoute.DETAIL)
        }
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

    BackHandler(enabled = visible && effectiveRoute == ProgramRoute.CATALOG && state.selectedCategory != null) {
        vm.selectCategory(null)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VirtueTabBackdropColor)
    ) {
        when (effectiveRoute) {
            ProgramRoute.CATALOG, ProgramRoute.DETAIL -> {
                ProgramCatalogScreen(
                    state = state,
                    recommendedProgramId = recommendedProgramId,
                    onSelectCategory = vm::selectCategory,
                    onPreviewTemplate = { templateId ->
                        openedDirectlyFromHome = false
                        selectedTemplateId = templateId
                        route = ProgramRoute.DETAIL
                    },
                    onOpenProgram = { progress, startSession ->
                        openedDirectlyFromHome = false
                        startTodaySession = startSession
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
                    SectionLoading(Modifier.fillMaxSize(), stringResource(R.string.programs_loading_program))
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
                            Text(stringResource(R.string.programs_program_no_longer_available), Modifier.padding(20.dp))
                        } else {
                            ActiveProgramScreen(
                                progress = progress,
                                startTodaySession = startTodaySession,
                                onSessionStarted = { startTodaySession = false },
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
                        Text(stringResource(R.string.programs_program_no_longer_available), Modifier.padding(20.dp))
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
            title = { Text(stringResource(R.string.programs_programs), style = MaterialTheme.typography.headlineSmall) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = vm::clearMessage) {
                    Text(stringResource(R.string.programs_ok), color = VirtueLuxury.Hearth, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

