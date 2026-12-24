package com.kryphralabs.virtue.habittracker.presentation.programs

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCategory
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramProgress
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramTemplate
import com.kryphralabs.virtue.habittracker.presentation.components.AppBar
import com.kryphralabs.virtue.habittracker.presentation.components.CoverCard
import com.kryphralabs.virtue.habittracker.presentation.components.FilterChip
import com.kryphralabs.virtue.habittracker.presentation.components.GlassIconButton
import com.kryphralabs.virtue.habittracker.presentation.components.ProgressBarThin
import com.kryphralabs.virtue.habittracker.presentation.components.bleedHorizontally
import com.kryphralabs.virtue.habittracker.presentation.components.floatingNavBarClearance
import com.kryphralabs.virtue.habittracker.presentation.theme.EditorialSerifFontFamily
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.glass
import java.util.Locale

private const val VIEW_PREFS = "virtue_programs_view"
private const val KEY_GRID = "grid"
private const val MAX_CAROUSEL_PLANS = 3

@Composable
internal fun ProgramCatalogScreen(
    state: ProgramsUiState,
    recommendedProgramId: String?,
    onSelectCategory: (ProgramCategory?) -> Unit,
    onPreviewTemplate: (String) -> Unit,
    onOpenProgram: (progress: ProgramProgress, startSession: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val viewPrefs = remember(context) { context.getSharedPreferences(VIEW_PREFS, Context.MODE_PRIVATE) }
    var isGrid by remember { mutableStateOf(viewPrefs.getBoolean(KEY_GRID, true)) }
    var isSearching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }

    val mine = remember(state.programs) {
        state.programs.filter {
            it.enrollment.status == ProgramStatus.ACTIVE || it.enrollment.status == ProgramStatus.PAUSED
        }
    }
    val available = remember(mine, recommendedProgramId) {
        val started = mine.mapTo(mutableSetOf()) { it.enrollment.templateId }
        // The plan suggested during onboarding leads the list.
        ProgramCatalog.all.filter { it.id !in started }.sortedByDescending { it.id == recommendedProgramId }
    }
    val shown = remember(available, state.selectedCategory, query) {
        available.filter {
            (state.selectedCategory == null || it.category == state.selectedCategory) &&
                it.title.contains(query.trim(), ignoreCase = true)
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(if (isGrid) 2 else 1),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = floatingNavBarClearance() + 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppBar(
                    overline = stringResource(R.string.programs_overline),
                    title = stringResource(R.string.programs_title),
                    trailingAction = {
                        GlassIconButton(
                            icon = if (isSearching) Icons.Outlined.Close else Icons.Outlined.Search,
                            contentDescription = stringResource(
                                if (isSearching) R.string.programs_search_close else R.string.programs_search
                            ),
                            onClick = {
                                isSearching = !isSearching
                                query = ""
                            }
                        )
                    }
                )
                if (isSearching) SearchField(query) { query = it }
            }
        }
        if (mine.isNotEmpty() && !isSearching) {
            item(key = "mine", span = { GridItemSpan(maxLineSpan) }) { YourPlans(mine, onOpenProgram) }
        }
        item(key = "explore", span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SectionTitle(stringResource(R.string.programs_explore))
                ViewSwitch(isGrid) {
                    isGrid = it
                    viewPrefs.edit { putBoolean(KEY_GRID, it) }
                }
            }
        }
        item(key = "categories", span = { GridItemSpan(maxLineSpan) }) {
            val categories = remember(available) { available.map { it.category }.distinct().sorted() }
            Row(
                modifier = Modifier
                    .bleedHorizontally(16.dp)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    text = stringResource(R.string.programs_category_all),
                    selected = state.selectedCategory == null,
                    onClick = { onSelectCategory(null) }
                )
                categories.forEach { category ->
                    FilterChip(
                        text = stringResource(category.label),
                        selected = state.selectedCategory == category,
                        onClick = { onSelectCategory(category) }
                    )
                }
            }
        }
        if (shown.isEmpty()) {
            item(key = "none", span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(
                        if (query.isBlank()) R.string.programs_all_started else R.string.programs_no_match
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalVirtueColors.current.textMuted,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 24.dp)
                )
            }
        }
        items(shown, key = { it.id }) { template ->
            PlanTile(template, isGrid, onClick = { onPreviewTemplate(template.id) })
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = LocalVirtueColors.current.textPrimary,
        modifier = Modifier.semantics { heading() }
    )
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val colors = LocalVirtueColors.current
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(R.string.programs_search)) },
        singleLine = true,
        shape = CircleShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
            focusedContainerColor = colors.card,
            unfocusedContainerColor = colors.card,
            focusedBorderColor = colors.accent,
            unfocusedBorderColor = colors.textMuted,
            focusedPlaceholderColor = colors.textMuted,
            unfocusedPlaceholderColor = colors.textMuted,
            cursorColor = colors.accent
        ),
        modifier = Modifier.fillMaxWidth().focusRequester(focus)
    )
}

@Composable
private fun ViewSwitch(isGrid: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.glass(CircleShape, shadow = false).padding(horizontal = 2.dp)) {
        ViewOption(Icons.Outlined.GridView, stringResource(R.string.programs_view_grid), isGrid) { onChange(true) }
        ViewOption(Icons.AutoMirrored.Outlined.List, stringResource(R.string.programs_view_list), !isGrid) { onChange(false) }
    }
}

@Composable
private fun ViewOption(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalVirtueColors.current
    Box(
        modifier = Modifier
            .size(48.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 5.dp, horizontal = 2.dp)
            .clip(CircleShape)
            .then(if (selected) Modifier.background(colors.selected) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) colors.accent else colors.textMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun YourPlans(plans: List<ProgramProgress>, onOpenProgram: (ProgramProgress, Boolean) -> Unit) {
    val colors = LocalVirtueColors.current
    var showAll by rememberSaveable { mutableStateOf(false) }
    val visiblePlans = if (showAll) plans else plans.take(MAX_CAROUSEL_PLANS)
    val listState = rememberLazyListState()
    val current by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            // The last card cannot reach the start edge, so the end of the list counts as the last page.
            if (!listState.canScrollForward && listState.canScrollBackward) info.totalItemsCount - 1
            else listState.firstVisibleItemIndex
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SectionTitle(stringResource(R.string.programs_yours))
            Text(
                text = stringResource(
                    R.string.programs_sessions_today,
                    plans.count { it.isDoneToday },
                    plans.count { it.todaySessions.isNotEmpty() }
                ),
                style = MaterialTheme.typography.labelMedium,
                color = colors.success,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
        }
        if (plans.size == 1) {
            HeroCard(plans.first(), onOpenProgram, Modifier.fillMaxWidth())
        } else {
            LazyRow(
                state = listState,
                modifier = Modifier.bleedHorizontally(16.dp).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                flingBehavior = rememberSnapFlingBehavior(listState),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(visiblePlans, key = { it.enrollment.id }) { plan ->
                    HeroCard(plan, onOpenProgram, Modifier.fillParentMaxWidth(0.84f))
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                visiblePlans.indices.forEach { index ->
                    Box(
                        Modifier
                            .size(width = if (index == current) 18.dp else 6.dp, height = 6.dp)
                            .clip(CircleShape)
                            .background(if (index == current) colors.accent else colors.track)
                    )
                }
            }
        }
        if (plans.size > MAX_CAROUSEL_PLANS) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { showAll = !showAll }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(if (showAll) R.string.programs_see_less else R.string.programs_see_all),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.accent
                )
            }
        }
    }
}

@Composable
private fun HeroCard(
    plan: ProgramProgress,
    onOpenProgram: (ProgramProgress, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalVirtueColors.current
    val name = plan.enrollment.titleSnapshot
    val isPaused = plan.enrollment.status == ProgramStatus.PAUSED
    val session = plan.todaySessions.firstOrNull()
    CoverCard(
        gradient = plan.enrollment.category.cover(colors),
        faintIcon = programIcon(plan.enrollment.templateId),
        faintIconSize = 170.dp,
        shape = RoundedCornerShape(26.dp),
        modifier = modifier.heightIn(min = 176.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) { onOpenProgram(plan, false) }
                .heightIn(min = 176.dp)
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 80.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isPaused) stringResource(R.string.programs_paused)
                else stringResource(R.string.programs_day_of, plan.currentDay(), plan.enrollment.durationDays),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onCover,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.coverScrim.copy(alpha = 0.38f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
            Column(Modifier.padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = name,
                    fontFamily = EditorialSerifFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp,
                    lineHeight = 27.sp,
                    color = colors.onCover,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = session?.let { stringResource(R.string.programs_today, it.title) }
                        ?: stringResource(R.string.programs_rest_today),
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 13.sp,
                    color = colors.onCover,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.padding(top = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProgressBarThin(
                        progress = plan.progressPercent / 100f,
                        fillColor = colors.onCover,
                        trackColor = colors.onCover.copy(alpha = 0.3f),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = stringResource(R.string.percent, plan.progressPercent),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onCover
                    )
                }
            }
        }
        if (session != null && !isPaused) {
            val isDone = plan.isDoneToday
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp)
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(if (isDone) colors.onCover else colors.primaryButton)
                    .clickable(role = Role.Button) { onOpenProgram(plan, !isDone) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isDone) Icons.Outlined.Check else Icons.Filled.PlayArrow,
                    contentDescription = stringResource(
                        if (isDone) R.string.programs_done_today else R.string.programs_start_session,
                        name
                    ),
                    tint = if (isDone) colors.coverActionDone else colors.onPrimaryButton,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
private fun PlanTile(template: ProgramTemplate, isGrid: Boolean, onClick: () -> Unit) {
    val colors = LocalVirtueColors.current
    val height = if (isGrid) 176.dp else 112.dp
    CoverCard(
        gradient = template.category.cover(colors),
        faintIcon = programIcon(template.id),
        faintIconSize = 120.dp,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = height)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = height)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.Bottom)
        ) {
            Text(
                text = stringResource(template.category.label).uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.2.sp,
                color = colors.onCover
            )
            Text(
                text = template.title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onCover,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = planMeta(template),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onCover
            )
        }
    }
}

/** Length plus how often, or minutes a day for plans that do not list a weekly rhythm. */
@Composable
private fun planMeta(template: ProgramTemplate): String {
    val rhythm = remember(template.id) {
        ProgramCatalog.findDefinition(template.id)?.highlightTags?.firstOrNull { it.endsWith("/wk") }
    }
    return if (rhythm != null) {
        stringResource(R.string.programs_meta_days, template.durationDays, rhythm)
    } else {
        stringResource(R.string.programs_meta_minutes, template.durationDays, template.defaultMinutesPerDay)
    }
}
