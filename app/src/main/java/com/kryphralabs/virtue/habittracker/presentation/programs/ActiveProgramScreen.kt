package com.kryphralabs.virtue.habittracker.presentation.programs

import androidx.compose.ui.res.stringResource
import com.kryphralabs.virtue.habittracker.R
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramActivityStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramProgress
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ScheduledProgramActivity
import com.kryphralabs.virtue.habittracker.domain.model.program.catalog.BuildLeanMuscleProgram
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueGlassPill
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLuxury
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueTabBackdropColor
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueGlassCard
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

private val ActiveProgramDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun ActiveProgramScreen(
    progress: ProgramProgress,
    onBack: () -> Unit,
    onAdjust: () -> Unit,
    onActivityStatus: (String, ProgramActivityStatus) -> Unit,
    onProgramStatus: (ProgramStatus) -> Unit,
    onDelete: () -> Unit,
    startTodaySession: Boolean = false,
    onSessionStarted: () -> Unit = {}
) {
    val haptics = LocalHapticFeedback.current
    var showDelete by remember { mutableStateOf(false) }
    var showBlueprintExpanded by remember { mutableStateOf(false) }
    var selectedPhaseFilter by remember { mutableIntStateOf(0) } // 0 = Active Window, 1..3 = Phase 1..3
    var expandedActivityId by remember { mutableStateOf<String?>(null) }
    var activeGuidedActivity by remember { mutableStateOf<ScheduledProgramActivity?>(null) }

    LaunchedEffect(startTodaySession) {
        if (startTodaySession) {
            activeGuidedActivity = progress.todaySessions.firstOrNull { it.status != ProgramActivityStatus.COMPLETED }
            onSessionStarted()
        }
    }

    val definition = remember(progress.enrollment.templateId) {
        ProgramCatalog.findDefinition(progress.enrollment.templateId) ?: BuildLeanMuscleProgram
    }
    val template = definition.template
    val accentColor = VirtueLuxury.Hearth

    val diagnosticSummary = remember(definition, progress.enrollment.preferences) {
        val prefs = progress.enrollment.preferences
        definition.buildDiagnosticSummary(
            preferences = prefs,
            step1PrimaryIndex = prefs.step1PrimaryIndex,
            step1SecondaryIndex = prefs.step1SecondaryIndex,
            step2PrimaryIndex = prefs.step2PrimaryIndex,
            step2SecondaryIndex = prefs.step2SecondaryIndex
        )
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (progress.progressPercent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "activeProgramProgress"
    )

    val todayEpochDay = LocalDate.now().toEpochDay()
    val currentDayIndex = ((todayEpochDay - progress.enrollment.startEpochDay).toInt() + 1)
        .coerceIn(1, progress.enrollment.durationDays)
    val currentPhase = template.phases.firstOrNull { currentDayIndex in it.startDay..it.endDay }
        ?: template.phases.first()

    val statusAccent = when (progress.enrollment.status) {
        ProgramStatus.ACTIVE -> VirtueLuxury.BotanicalSage
        ProgramStatus.PAUSED -> VirtueLuxury.Hearth
        ProgramStatus.COMPLETED -> VirtueLuxury.RewardGoldBright
        else -> ProgramMuted
    }

    val isDark = VirtueLuxury.isDark
    Scaffold(
        containerColor = VirtueTabBackdropColor,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.active_active_protocol),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = progress.enrollment.titleSnapshot,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = VirtueLuxury.AlabasterText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.active_back),
                            tint = VirtueLuxury.AlabasterText
                        )
                    }
                },
                actions = {
                    if (isDark) {
                        Surface(
                            onClick = onAdjust,
                            shape = RoundedCornerShape(50),
                            color = VirtueLuxury.SmokedCard,
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = stringResource(R.string.active_recalibrate),
                                    tint = accentColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = stringResource(R.string.active_recalibrate),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = VirtueLuxury.AlabasterText
                                )
                            }
                        }
                    } else {
                        Box(modifier = Modifier.padding(end = 12.dp)) {
                            VirtueGlassPill(
                                selected = false,
                                onClick = onAdjust
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Tune,
                                        contentDescription = stringResource(R.string.active_recalibrate),
                                        tint = accentColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.active_recalibrate),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = VirtueLuxury.AlabasterText
                                    )
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VirtueTabBackdropColor,
                    titleContentColor = VirtueLuxury.AlabasterText
                )
            )
        }
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val isCompactWidth = maxWidth < 360.dp
            val horizontalPad = if (isCompactWidth) 14.dp else 18.dp
            val filteredActivities = remember(progress.activities, selectedPhaseFilter, todayEpochDay, template.phases) {
                if (selectedPhaseFilter == 0) {
                    progress.activities.filter { it.epochDay >= todayEpochDay - 3L }.take(14)
                } else {
                    val phase = template.phases.firstOrNull { it.number == selectedPhaseFilter }
                    if (phase != null) {
                        progress.activities.filter { it.dayIndex in phase.startDay..phase.endDay }
                    } else {
                        progress.activities.take(14)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = horizontalPad, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // =========================================================================
                // 1. HERO MASTERY & PHASE ROADMAP CARD
                // =========================================================================
                item(key = "active_hero", contentType = "hero") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isDark) Modifier else Modifier.virtueGlassCard(shape = RoundedCornerShape(24.dp))),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = if (isDark) BorderStroke(1.2.dp, accentColor.copy(alpha = 0.5f)) else null
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isDark) {
                                    Modifier.background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                accentColor.copy(alpha = 0.14f),
                                                VirtueLuxury.SmokedCard,
                                                VirtueLuxury.InputSurface
                                            )
                                        ),
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = statusAccent.copy(alpha = 0.15f),
                                    border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(statusAccent, CircleShape)
                                        )
                                        Text(
                                            text = progress.enrollment.status.name,
                                            color = statusAccent,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = VirtueLuxury.ElevatedSurface,
                                    border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
                                ) {
                                    Text(
                                        text = stringResource(R.string.active_day, currentDayIndex, progress.enrollment.durationDays),
                                        color = VirtueLuxury.AlabasterText,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = stringResource(R.string.percent, progress.progressPercent),
                                style = MaterialTheme.typography.headlineSmall,
                                color = VirtueLuxury.HearthGlow
                            )
                        }

                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = VirtueLuxury.Hearth,
                            trackColor = VirtueLuxury.InputSurface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.active_sessions_completed, progress.completedCount, progress.totalCount),
                                style = MaterialTheme.typography.bodySmall,
                                color = VirtueLuxury.StoneMuted
                            )
                            Text(
                                text = stringResource(R.string.active_m_d_wk, progress.enrollment.preferences.availableMinutesPerDay, progress.enrollment.preferences.availableDaysPerWeek),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                        }

                        HorizontalDivider(color = VirtueLuxury.GlassBorderSubtle)

                        // 3-Phase Roadmap Pills
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.active_current_phase, currentPhase.title.uppercase()),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = accentColor,
                                letterSpacing = 0.8.sp
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                template.phases.forEach { phase ->
                                    val isCurrentPhase = phase.number == currentPhase.number
                                    val isCompletedPhase = currentDayIndex > phase.endDay
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        color = when {
                                            isCurrentPhase -> accentColor.copy(alpha = 0.20f)
                                            isCompletedPhase -> VirtueLuxury.SageContainer
                                            else -> VirtueLuxury.SmokedSurface
                                        },
                                        border = BorderStroke(
                                            width = if (isCurrentPhase) 1.5.dp else 1.dp,
                                            color = when {
                                                isCurrentPhase -> accentColor
                                                isCompletedPhase -> VirtueLuxury.BotanicalSage.copy(alpha = 0.5f)
                                                else -> VirtueLuxury.GlassBorderSubtle
                                            }
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = if (isCompletedPhase) stringResource(R.string.active_phase, phase.number) else stringResource(R.string.active_phase_2, phase.number),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = when {
                                                    isCurrentPhase -> accentColor
                                                    isCompletedPhase -> VirtueLuxury.BotanicalSage
                                                    else -> VirtueLuxury.PewterSubtle
                                                }
                                            )
                                            Text(
                                                text = stringResource(R.string.active_days, phase.startDay, phase.endDay),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = VirtueLuxury.AlabasterText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                }

                // =========================================================================
                // 2. COLLAPSIBLE PERSONALIZED DIAGNOSTIC BLUEPRINT CARD
                // =========================================================================
                item(key = "active_blueprint", contentType = "blueprint") {
                Card(
                    onClick = { showBlueprintExpanded = !showBlueprintExpanded },
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isDark) Modifier else Modifier.virtueGlassCard(shape = RoundedCornerShape(22.dp))),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isDark) VirtueLuxury.SmokedCard else Color.Transparent),
                    border = if (isDark) BorderStroke(1.dp, VirtueLuxury.GlassBorder) else null
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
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
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(accentColor.copy(alpha = 0.16f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = stringResource(R.string.active_my_personalized_blueprint),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accentColor,
                                        letterSpacing = 0.8.sp
                                    )
                                    Text(
                                        text = diagnosticSummary.prescriptionHeadline,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = VirtueLuxury.AlabasterText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (showBlueprintExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = stringResource(R.string.active_toggle_blueprint),
                                tint = VirtueLuxury.StoneMuted
                            )
                        }

                        // Always show 3 key diagnostic metric pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            diagnosticSummary.metrics.forEach { metric ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (metric.isHighlighted) VirtueLuxury.SageContainer else VirtueLuxury.InputSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (metric.isHighlighted) VirtueLuxury.BotanicalSage.copy(alpha = 0.45f) else VirtueLuxury.GlassBorderSubtle
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                    ) {
                                        Text(
                                            text = metric.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (metric.isHighlighted) VirtueLuxury.BotanicalSage else VirtueLuxury.StoneMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = metric.value,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (metric.isHighlighted) VirtueLuxury.BotanicalSage else VirtueLuxury.AlabasterText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = metric.unit,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.sp,
                                            color = VirtueLuxury.PewterSubtle,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = showBlueprintExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                HorizontalDivider(color = VirtueLuxury.GlassBorderSubtle)
                                Text(
                                    text = diagnosticSummary.prescriptionDetail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VirtueLuxury.AlabasterText.copy(alpha = 0.88f),
                                    lineHeight = 18.sp
                                )
                                if (diagnosticSummary.segments.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(VirtueLuxury.InputSurface),
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        diagnosticSummary.segments.forEach { segment ->
                                            val segmentColor = VirtueLuxury.adaptiveAccent(segment.colorHex)
                                            Box(
                                                modifier = Modifier
                                                    .weight(segment.weight.coerceAtLeast(1f))
                                                    .fillMaxHeight()
                                                    .background(segmentColor)
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        diagnosticSummary.segments.forEach { segment ->
                                            Text(
                                                text = "${segment.label}: ${segment.valueText}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = VirtueLuxury.adaptiveAccent(segment.colorHex)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                }

                // =========================================================================
                // 3. TODAY'S GUIDED SESSION HERO CARD (WITH INTERACTIVE TIMER PLAYER)
                // =========================================================================
                item(key = "active_today_session", contentType = "today_session") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isDark) Modifier else Modifier.virtueGlassCard(shape = RoundedCornerShape(24.dp))),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = if (isDark) BorderStroke(1.5.dp, accentColor) else null
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (isDark) Modifier.background(ProgramCardGradient, RoundedCornerShape(24.dp)) else Modifier)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(VirtueLuxury.BotanicalSage, CircleShape)
                                )
                                Text(
                                    text = stringResource(R.string.active_todays_session),
                                    color = VirtueLuxury.BotanicalSage,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                            }
                            Text(
                                text = LocalDate.now().format(ActiveProgramDateFormatter),
                                color = VirtueLuxury.StoneMuted,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        val today = progress.todayActivities
                        if (today.isEmpty()) {
                            Text(
                                stringResource(R.string.active_program_starts_tap_any_session, LocalDate.ofEpochDay(progress.enrollment.startEpochDay).format(ActiveProgramDateFormatter)),
                                color = ProgramMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        } else {
                            today.forEach { activity ->
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(
                                            Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.active_day_2, activity.dayIndex, activity.phaseTitle),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = accentColor
                                            )
                                            Text(
                                                text = activity.title,
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = VirtueLuxury.AlabasterText
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = VirtueLuxury.ElevatedSurface,
                                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                                        ) {
                                            Text(
                                                text = if (activity.estimatedMinutes == 0) stringResource(R.string.active_rest) else stringResource(R.string.active_min, activity.estimatedMinutes),
                                                color = VirtueLuxury.AlabasterText,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = activity.instructions,
                                        color = VirtueLuxury.StoneMuted,
                                        style = MaterialTheme.typography.bodyMedium,
                                        lineHeight = 20.sp
                                    )

                                    if (activity.estimatedMinutes == 0) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = VirtueLuxury.InputSurface,
                                            border = BorderStroke(1.dp, VirtueLuxury.GlassBorderSubtle)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.active_active_recovery_day_neural_physiological),
                                                color = VirtueLuxury.StoneMuted,
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    } else {
                                        // Primary Interactive Guided Session Launch Button
                                        if (activity.status != ProgramActivityStatus.COMPLETED) {
                                            Button(
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    activeGuidedActivity = activity
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp),
                                                shape = RoundedCornerShape(50),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = accentColor,
                                                    contentColor = VirtueLuxury.OnHearth
                                                )
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.PlayArrow,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Text(
                                                        text = stringResource(R.string.active_start_min_guided_session, activity.estimatedMinutes),
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 14.sp
                                                    )
                                                }
                                            }
                                        }

                                        // Quick Status Filter Chips
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            FilterChip(
                                                selected = activity.status == ProgramActivityStatus.COMPLETED,
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onActivityStatus(activity.id, ProgramActivityStatus.COMPLETED)
                                                },
                                                label = { Text(stringResource(R.string.active_mark_done), fontWeight = FontWeight.Bold) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = VirtueLuxury.SageContainer,
                                                    selectedLabelColor = VirtueLuxury.BotanicalSage
                                                )
                                            )
                                            FilterChip(
                                                selected = activity.status == ProgramActivityStatus.SKIPPED,
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onActivityStatus(activity.id, ProgramActivityStatus.SKIPPED)
                                                },
                                                label = { Text(stringResource(R.string.active_rest_skip), fontWeight = FontWeight.Bold) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = VirtueLuxury.RestContainer,
                                                    selectedLabelColor = VirtueLuxury.RestNeutral
                                                )
                                            )
                                            if (activity.status != ProgramActivityStatus.PENDING) {
                                                TextButton(
                                                    onClick = { onActivityStatus(activity.id, ProgramActivityStatus.PENDING) }
                                                ) {
                                                    Text(stringResource(R.string.active_reset), color = ProgramLavender, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                }

                // =========================================================================
                // 4. INTERACTIVE PHASE-FILTERED TIMELINE (EXPANDABLE & ACTIONABLE)
                // =========================================================================
                item(key = "active_schedule_header", contentType = "schedule_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.active_curriculum_schedule),
                            color = accentColor,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = stringResource(R.string.active_tap_any_day_inspect_or),
                            color = VirtueLuxury.PewterSubtle,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }

                    // Phase Filter Pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val filters = buildList {
                            add(0 to stringResource(R.string.active_upcoming_window))
                            template.phases.forEach { phase ->
                                add(phase.number to stringResource(R.string.active_phase_d, phase.number, phase.startDay, phase.endDay))
                            }
                        }
                        filters.forEach { (phaseNum, label) ->
                            val isSelected = selectedPhaseFilter == phaseNum
                            if (isDark) {
                                Surface(
                                    onClick = { selectedPhaseFilter = phaseNum },
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) accentColor else VirtueLuxury.SmokedCard,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) accentColor else VirtueLuxury.GlassBorder
                                    )
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) VirtueLuxury.OnHearth else VirtueLuxury.AlabasterText,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                    )
                                }
                            } else {
                                VirtueGlassPill(
                                    selected = isSelected,
                                    onClick = { selectedPhaseFilter = phaseNum }
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else VirtueLuxury.AlabasterText,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                }

                items(
                    items = filteredActivities,
                    key = { it.id },
                    contentType = { "program_activity_card" }
                ) { activity ->
                    val isToday = activity.epochDay == todayEpochDay
                    val isExpanded = expandedActivityId == activity.id
                    val formattedDate = remember(activity.epochDay) {
                        LocalDate.ofEpochDay(activity.epochDay).format(ActiveProgramDateFormatter)
                    }
                    val (badgeLabel, badgeTextColor, badgeBgColor, badgeBorderColor) = when {
                        activity.status == ProgramActivityStatus.COMPLETED -> Quad(
                            stringResource(R.string.active_completed),
                            VirtueLuxury.BotanicalSage,
                            VirtueLuxury.SageContainer,
                            VirtueLuxury.BotanicalSage.copy(alpha = 0.45f)
                        )
                        activity.status == ProgramActivityStatus.SKIPPED -> Quad(
                            stringResource(R.string.active_rested),
                            VirtueLuxury.RestNeutral,
                            VirtueLuxury.RestContainer,
                            VirtueLuxury.RestNeutral.copy(alpha = 0.45f)
                        )
                        isToday -> Quad(
                            stringResource(R.string.active_today),
                            VirtueLuxury.AlabasterText,
                            accentColor.copy(alpha = 0.22f),
                            accentColor
                        )
                        activity.estimatedMinutes == 0 -> Quad(
                            stringResource(R.string.active_rest),
                            VirtueLuxury.StoneMuted,
                            VirtueLuxury.InputSurface,
                            VirtueLuxury.GlassBorderSubtle
                        )
                        else -> Quad(
                            stringResource(R.string.active_min, activity.estimatedMinutes),
                            VirtueLuxury.AlabasterText,
                            VirtueLuxury.ElevatedSurface,
                            VirtueLuxury.GlassBorder
                        )
                    }

                    Card(
                        onClick = {
                            expandedActivityId = if (isExpanded) null else activity.id
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (isDark) Modifier else Modifier.virtueGlassCard(shape = RoundedCornerShape(20.dp))),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        border = if (isDark) {
                            BorderStroke(
                                width = if (isToday || isExpanded) 1.5.dp else 1.dp,
                                color = when {
                                    isToday -> accentColor
                                    isExpanded -> accentColor.copy(alpha = 0.7f)
                                    activity.status == ProgramActivityStatus.COMPLETED -> VirtueLuxury.BotanicalSage.copy(alpha = 0.45f)
                                    else -> VirtueLuxury.GlassBorder
                                }
                            )
                        } else {
                            null
                        }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (isDark) Modifier.background(ProgramCardGradient, RoundedCornerShape(20.dp)) else Modifier)
                                .padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.active_day_3, activity.dayIndex, formattedDate, activity.phaseTitle),
                                        color = if (isToday) accentColor else ProgramLavender,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = activity.title,
                                        fontWeight = FontWeight.SemiBold,
                                        color = VirtueLuxury.AlabasterText,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = badgeBgColor,
                                    border = BorderStroke(1.dp, badgeBorderColor)
                                ) {
                                    Text(
                                        text = badgeLabel,
                                        color = badgeTextColor,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    HorizontalDivider(color = VirtueLuxury.GlassBorderSubtle)
                                    Text(
                                        text = activity.instructions,
                                        color = VirtueLuxury.StoneMuted,
                                        style = MaterialTheme.typography.bodySmall,
                                        lineHeight = 18.sp
                                    )
                                    if (activity.estimatedMinutes > 0) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                onClick = { activeGuidedActivity = activity },
                                                shape = RoundedCornerShape(10.dp),
                                                color = accentColor,
                                                border = BorderStroke(1.dp, accentColor)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.PlayArrow,
                                                        contentDescription = null,
                                                        tint = VirtueLuxury.OnHearth,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Text(
                                                        text = stringResource(R.string.active_guided_timer),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = VirtueLuxury.OnHearth
                                                    )
                                                }
                                            }

                                            Surface(
                                                onClick = { onActivityStatus(activity.id, ProgramActivityStatus.COMPLETED) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = VirtueLuxury.SageContainer,
                                                border = BorderStroke(1.dp, VirtueLuxury.BotanicalSage.copy(alpha = 0.45f))
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.active_complete),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = VirtueLuxury.BotanicalSage,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                )
                                            }

                                            Surface(
                                                onClick = { onActivityStatus(activity.id, ProgramActivityStatus.SKIPPED) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = VirtueLuxury.RestContainer,
                                                border = BorderStroke(1.dp, VirtueLuxury.RestNeutral.copy(alpha = 0.45f))
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.active_rest_skip),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = VirtueLuxury.RestNeutral,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // =========================================================================
                // 5. PROGRAM CONTROLS FOOTER
                // =========================================================================
                item(key = "active_controls_footer", contentType = "footer") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onAdjust,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = VirtueLuxury.OnHearth
                    ),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(stringResource(R.string.active_recalibrate_schedule_blueprint), fontWeight = FontWeight.ExtraBold)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onProgramStatus(
                                if (progress.enrollment.status == ProgramStatus.PAUSED) ProgramStatus.ACTIVE
                                else ProgramStatus.PAUSED
                            )
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = VirtueLuxury.SmokedCard,
                            contentColor = VirtueLuxury.AlabasterText
                        ),
                        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
                    ) {
                        Text(
                            if (progress.enrollment.status == ProgramStatus.PAUSED) stringResource(R.string.active_resume_protocol) else stringResource(R.string.active_pause_protocol),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    OutlinedButton(
                        onClick = { onProgramStatus(ProgramStatus.COMPLETED) },
                        modifier = Modifier.weight(1f).height(46.dp),
                        enabled = progress.enrollment.status != ProgramStatus.COMPLETED,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = VirtueLuxury.SmokedCard,
                            contentColor = VirtueLuxury.BotanicalSage,
                            disabledContainerColor = VirtueLuxury.InputSurface,
                            disabledContentColor = VirtueLuxury.PewterSubtle
                        ),
                        border = BorderStroke(1.dp, VirtueLuxury.BotanicalSage.copy(alpha = 0.45f))
                    ) {
                        Text(stringResource(R.string.active_mark_finished), fontWeight = FontWeight.SemiBold)
                    }
                }
                TextButton(onClick = { showDelete = true }, Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.active_end_remove_protocol), color = VirtueLuxury.TerracottaError, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.navigationBarsPadding().padding(bottom = 16.dp))
                }
                }
            }
        }
    }

    // =========================================================================
    // INTERACTIVE GUIDED SESSION PLAYER BOTTOM SHEET
    // =========================================================================
    activeGuidedActivity?.let { guidedActivity ->
        GuidedSessionBottomSheet(
            activity = guidedActivity,
            programTitle = progress.enrollment.titleSnapshot,
            accentColor = accentColor,
            onDismiss = { activeGuidedActivity = null },
            onCompleteSession = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onActivityStatus(guidedActivity.id, ProgramActivityStatus.COMPLETED)
                activeGuidedActivity = null
            }
        )
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            containerColor = VirtueLuxury.SmokedCard,
            titleContentColor = VirtueLuxury.AlabasterText,
            textContentColor = ProgramMuted,
            shape = RoundedCornerShape(24.dp),
            title = { Text(stringResource(R.string.active_remove_protocol), style = MaterialTheme.typography.headlineSmall) },
            text = { Text(stringResource(R.string.active_local_program_history_pending_sync)) },
            confirmButton = {
                TextButton(onClick = { showDelete = false; onDelete() }) {
                    Text(stringResource(R.string.active_remove), color = VirtueLuxury.TerracottaError, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) {
                    Text(stringResource(R.string.active_cancel), color = ProgramLavender)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GuidedSessionBottomSheet(
    activity: ScheduledProgramActivity,
    programTitle: String,
    accentColor: Color,
    onDismiss: () -> Unit,
    onCompleteSession: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val totalSecondsInitial = (activity.estimatedMinutes.coerceAtLeast(1) * 60)
    var totalSeconds by remember(activity.id) { mutableIntStateOf(totalSecondsInitial) }
    var remainingSeconds by remember(activity.id) { mutableIntStateOf(totalSecondsInitial) }
    var isRunning by remember(activity.id) { mutableStateOf(true) }

    LaunchedEffect(activity.id, isRunning) {
        while (isRunning && remainingSeconds > 0) {
            delay(1_000L)
            remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
        }
    }

    val progressFraction by animateFloatAsState(
        targetValue = if (totalSeconds > 0) {
            ((totalSeconds - remainingSeconds).toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
        } else 1f,
        animationSpec = tween(300),
        label = "guidedTimerFraction"
    )

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formattedClock = String.format(Locale.US, "%02d:%02d", mins, secs)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VirtueLuxury.SmokedSurface,
        contentColor = VirtueLuxury.AlabasterText,
        scrimColor = VirtueLuxury.ModalScrim,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = accentColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
            ) {
                Text(
                    text = stringResource(R.string.active_day_4, activity.dayIndex, activity.phaseTitle.uppercase(), programTitle),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            Text(
                text = activity.title,
                style = MaterialTheme.typography.headlineSmall,
                color = VirtueLuxury.AlabasterText,
                textAlign = TextAlign.Center
            )

            // Circular Guided Timer Ring
            Box(
                modifier = Modifier.size(196.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.fillMaxSize(),
                    color = VirtueLuxury.ElevatedSurface,
                    strokeWidth = 10.dp,
                    strokeCap = StrokeCap.Round
                )
                CircularProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier.fillMaxSize(),
                    color = if (remainingSeconds == 0) VirtueLuxury.BotanicalSage else accentColor,
                    strokeWidth = 10.dp,
                    strokeCap = StrokeCap.Round
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (remainingSeconds == 0) stringResource(R.string.active_complete_2) else if (isRunning) stringResource(R.string.active_session) else stringResource(R.string.active_paused),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (remainingSeconds == 0) VirtueLuxury.BotanicalSage else accentColor,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = formattedClock,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.SansSerif,
                        color = VirtueLuxury.AlabasterText
                    )
                    Text(
                        text = stringResource(R.string.active_elapsed, (progressFraction * 100).toInt()),
                        style = MaterialTheme.typography.labelSmall,
                        color = VirtueLuxury.StoneMuted
                    )
                }
            }

            // Timer Playback Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        remainingSeconds = totalSecondsInitial
                        totalSeconds = totalSecondsInitial
                        isRunning = false
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = VirtueLuxury.SmokedCard,
                    border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.active_reset_timer),
                            tint = VirtueLuxury.AlabasterText,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.active_reset),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = VirtueLuxury.AlabasterText
                        )
                    }
                }

                Surface(
                    onClick = { isRunning = !isRunning },
                    shape = RoundedCornerShape(16.dp),
                    color = accentColor
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isRunning) stringResource(R.string.active_pause) else stringResource(R.string.active_resume),
                            tint = VirtueLuxury.OnHearth,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isRunning) stringResource(R.string.active_pause) else stringResource(R.string.active_resume),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = VirtueLuxury.OnHearth
                        )
                    }
                }

                Surface(
                    onClick = {
                        remainingSeconds += 60
                        totalSeconds += 60
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = VirtueLuxury.SmokedCard,
                    border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
                ) {
                    Text(
                        text = stringResource(R.string.active_1_min),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = VirtueLuxury.AlabasterText,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            // Protocol Breakdown Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
                border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.active_session_execution_protocol),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor,
                        letterSpacing = 0.9.sp
                    )
                    Text(
                        text = activity.instructions,
                        style = MaterialTheme.typography.bodyMedium,
                        color = VirtueLuxury.AlabasterText.copy(alpha = 0.9f),
                        lineHeight = 21.sp
                    )
                }
            }

            Button(
                onClick = onCompleteSession,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VirtueLuxury.BotanicalSage,
                    contentColor = VirtueLuxury.OnBotanicalSage
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.active_complete_log_todays_session),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = VirtueLuxury.Hearth,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = stringResource(R.string.active_complimentary_guided_player_progress_syncs),
                    style = MaterialTheme.typography.labelSmall,
                    color = VirtueLuxury.PewterSubtle
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
