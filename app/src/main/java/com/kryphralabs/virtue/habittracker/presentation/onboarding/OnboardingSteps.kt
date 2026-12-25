package com.kryphralabs.virtue.habittracker.presentation.onboarding

import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramTemplate
import com.kryphralabs.virtue.habittracker.presentation.components.CoverCard
import com.kryphralabs.virtue.habittracker.presentation.components.FilterChip
import com.kryphralabs.virtue.habittracker.presentation.components.GlassIconButton
import com.kryphralabs.virtue.habittracker.presentation.components.IconTile
import com.kryphralabs.virtue.habittracker.presentation.components.PrimaryButton
import com.kryphralabs.virtue.habittracker.presentation.components.SegmentedControl
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlock
import com.kryphralabs.virtue.habittracker.presentation.programs.cover
import com.kryphralabs.virtue.habittracker.presentation.programs.label
import com.kryphralabs.virtue.habittracker.presentation.programs.programIcon
import com.kryphralabs.virtue.habittracker.presentation.theme.EditorialSerifFontFamily
import com.kryphralabs.virtue.habittracker.presentation.theme.GlassCard
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.glass
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private const val QUESTION_COUNT = 5
private const val MAX_HABIT_NAME = 60
private val MinuteChoices = listOf(2, 5, 10)
private val CardShape = RoundedCornerShape(22.dp)

// region Shared layout

/** Scrolling content with the buttons pinned below it, so a small phone or large text never hides them. */
@Composable
internal fun OnboardingPage(
    header: @Composable () -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            header()
            content()
        }
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            content = footer
        )
    }
}

@Composable
private fun QuestionHeader(number: Int, onBack: () -> Unit, onSkip: (() -> Unit)?) {
    val colors = LocalVirtueColors.current
    val progress = stringResource(R.string.onboarding_step_of, number, QUESTION_COUNT)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassIconButton(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.auth_back), onBack)
        Row(
            modifier = Modifier.weight(1f).clearAndSetSemantics { contentDescription = progress },
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(QUESTION_COUNT) { index ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(if (index < number) colors.accent else colors.track)
                )
            }
        }
        if (onSkip != null) {
            TextButton(onClick = onSkip) {
                Text(stringResource(R.string.onboarding_skip), style = MaterialTheme.typography.labelLarge, color = colors.textMuted)
            }
        } else {
            Spacer(Modifier.size(48.dp))
        }
    }
}

@Composable
internal fun PageTitle(title: String, body: String?, modifier: Modifier = Modifier) {
    val colors = LocalVirtueColors.current
    Column(modifier.padding(top = 8.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            fontFamily = EditorialSerifFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 34.sp,
            lineHeight = 38.sp,
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() }
        )
        if (body != null) Text(body, style = MaterialTheme.typography.bodyLarge, fontSize = 15.sp, color = colors.textMuted)
    }
}

@Composable
internal fun BrandRow() {
    Row(
        modifier = Modifier.semantics(mergeDescendants = true) { }.padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(painterResource(R.drawable.ic_virtue_logo), contentDescription = null, modifier = Modifier.size(34.dp))
        Text(
            text = stringResource(R.string.auth_virtue),
            fontFamily = EditorialSerifFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 19.sp,
            letterSpacing = 6.sp,
            color = LocalVirtueColors.current.textPrimary
        )
    }
}

@Composable
internal fun QuietButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    TextButton(onClick = onClick, enabled = enabled, modifier = modifier.heightIn(min = 48.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = LocalVirtueColors.current.textPrimary.copy(alpha = if (enabled) 1f else 0.6f)
        )
    }
}

/** Selected is a border, a brighter fill and a check, never color alone. The border width never changes. */
@Composable
private fun Modifier.option(isSelected: Boolean): Modifier {
    val colors = LocalVirtueColors.current
    return glass(CardShape, tint = if (isSelected) colors.selected else Color.Transparent)
        .border(2.dp, if (isSelected) colors.accent else Color.Transparent, CardShape)
}

@Composable
private fun OptionCheck(isSelected: Boolean, modifier: Modifier = Modifier) {
    val colors = LocalVirtueColors.current
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(CircleShape)
            .then(
                if (isSelected) Modifier.background(colors.primaryButton)
                else Modifier.border(1.5.dp, colors.textMuted, CircleShape)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Icon(Icons.Outlined.Check, contentDescription = null, tint = colors.onPrimaryButton, modifier = Modifier.size(16.dp))
        }
    }
}

/** "8:00 PM" or "20:00", as set on the phone. */
@Composable
internal fun LocalTime.text(): String {
    val is24Hour = DateFormat.is24HourFormat(LocalContext.current)
    return format(DateTimeFormatter.ofPattern(if (is24Hour) "HH:mm" else "h:mm\u00A0a", Locale.getDefault()))
}

@Composable
internal fun planMinutesMeta(plan: ProgramTemplate, minutes: Int): String =
    stringResource(R.string.programs_meta_minutes, plan.durationDays, OnboardingSuggestions.sessionMinutes(plan, minutes))

// endregion

// region 1 Welcome

private enum class SampleDay { DONE, REST, OPEN }

private const val WATER_WEEK = "DDDDRDO"
private const val WALK_WEEK = "DRDDDRO"
private const val READ_WEEK = "DDRDDDO"

@Composable
internal fun WelcomeStep(onStart: () -> Unit, onSignIn: () -> Unit) {
    OnboardingPage(
        header = { BrandRow() },
        footer = {
            PrimaryButton(stringResource(R.string.welcome_start), onStart, Modifier.fillMaxWidth(), minHeight = 54.dp)
            QuietButton(stringResource(R.string.welcome_have_account), onSignIn)
        }
    ) {
        PageTitle(stringResource(R.string.welcome_title), stringResource(R.string.welcome_body), Modifier.padding(top = 8.dp))
        SampleWeek()
    }
}

@Composable
private fun SampleWeek() {
    val colors = LocalVirtueColors.current
    val description = stringResource(R.string.welcome_week_description)
    GlassCard(Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description }) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                DayOfWeek.entries.forEach { day ->
                    Text(
                        text = day.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(min = 26.dp)
                    )
                }
            }
            SampleHabit(Icons.Outlined.WaterDrop, stringResource(R.string.welcome_week_water), WATER_WEEK)
            SampleHabit(Icons.AutoMirrored.Outlined.DirectionsWalk, stringResource(R.string.welcome_week_walk), WALK_WEEK)
            SampleHabit(Icons.AutoMirrored.Outlined.MenuBook, stringResource(R.string.welcome_week_read), READ_WEEK)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Bedtime, null, tint = colors.textMuted, modifier = Modifier.size(16.dp))
                Text(stringResource(R.string.welcome_week_rest), style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
            }
        }
    }
}

@Composable
private fun SampleHabit(icon: ImageVector, name: String, week: String) {
    val colors = LocalVirtueColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = colors.success, modifier = Modifier.size(18.dp))
            Text(name, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            week.forEach { mark ->
                SampleMark(
                    when (mark) {
                        'D' -> SampleDay.DONE
                        'R' -> SampleDay.REST
                        else -> SampleDay.OPEN
                    }
                )
            }
        }
    }
}

@Composable
private fun SampleMark(day: SampleDay) {
    val colors = LocalVirtueColors.current
    val outline = colors.textMuted
    val surface = when (day) {
        SampleDay.DONE -> Modifier.clip(CircleShape).background(colors.success)
        SampleDay.REST -> Modifier.border(1.dp, outline, CircleShape)
        SampleDay.OPEN -> Modifier.drawBehind {
            drawCircle(
                color = outline,
                radius = size.minDimension / 2 - 1.dp.toPx(),
                style = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx())))
            )
        }
    }
    Box(Modifier.size(26.dp).then(surface), contentAlignment = Alignment.Center) {
        when (day) {
            SampleDay.DONE -> Icon(Icons.Outlined.Check, null, tint = colors.onSuccess, modifier = Modifier.size(16.dp))
            SampleDay.REST -> Icon(Icons.Outlined.Bedtime, null, tint = outline, modifier = Modifier.size(13.dp))
            SampleDay.OPEN -> Unit
        }
    }
}

// endregion

// region 2 Need

private val OnboardingNeed.icon: ImageVector
    get() = when (this) {
        OnboardingNeed.SLEEP -> Icons.Outlined.Bedtime
        OnboardingNeed.STRENGTH -> Icons.Outlined.FitnessCenter
        OnboardingNeed.CALM -> Icons.Outlined.Waves
        OnboardingNeed.FOCUS -> Icons.Outlined.CenterFocusStrong
        OnboardingNeed.CARE -> Icons.Outlined.Spa
        OnboardingNeed.OTHER -> Icons.Outlined.Edit
    }

@Composable
internal fun NeedStep(
    selected: OnboardingNeed?,
    onSelect: (OnboardingNeed) -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    onContinue: () -> Unit
) {
    val colors = LocalVirtueColors.current
    OnboardingPage(
        header = { QuestionHeader(1, onBack, onSkip) },
        footer = { ContinueButton(enabled = selected != null, onContinue) }
    ) {
        PageTitle(stringResource(R.string.need_title), stringResource(R.string.need_body))
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OnboardingNeed.entries.chunked(2).forEach { pair ->
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { need ->
                        val isSelected = need == selected
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .option(isSelected)
                                .selectable(isSelected, role = Role.RadioButton) { onSelect(need) }
                                .heightIn(min = 112.dp)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                IconTile(need.icon, size = 40.dp, tint = colors.success)
                                OptionCheck(isSelected)
                            }
                            Text(
                                text = stringResource(need.title),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContinueButton(enabled: Boolean, onClick: () -> Unit, text: String = stringResource(R.string.onboarding_continue)) =
    PrimaryButton(text, onClick, Modifier.fillMaxWidth(), enabled = enabled, minHeight = 54.dp)

// endregion

// region 3 Time

private val OnboardingSlot.icon: ImageVector
    get() = when (this) {
        OnboardingSlot.MORNING -> Icons.Outlined.WbSunny
        OnboardingSlot.MIDDAY -> Icons.Outlined.LocalCafe
        OnboardingSlot.EVENING -> Icons.Outlined.Bedtime
    }

@Composable
internal fun TimeStep(
    slot: OnboardingSlot?,
    minutes: Int,
    onSlot: (OnboardingSlot) -> Unit,
    onMinutes: (Int) -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    onContinue: () -> Unit
) {
    val colors = LocalVirtueColors.current
    OnboardingPage(
        header = { QuestionHeader(2, onBack, onSkip) },
        footer = { ContinueButton(enabled = slot != null, onContinue) }
    ) {
        PageTitle(stringResource(R.string.slot_title), stringResource(R.string.slot_body))
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OnboardingSlot.entries.forEach { option ->
                val isSelected = option == slot
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .option(isSelected)
                        .selectable(isSelected, role = Role.RadioButton) { onSlot(option) }
                        .heightIn(min = 72.dp)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    IconTile(option.icon, size = 40.dp, tint = colors.success)
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(option.block.label), style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        Text(stringResource(option.subtitle), style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
                    }
                    OptionCheck(isSelected)
                }
            }
        }
        SectionLabel(stringResource(R.string.slot_minutes_title))
        SegmentedControl(
            items = MinuteChoices,
            selectedItem = minutes,
            onItemSelected = onMinutes,
            labelProvider = { stringResource(R.string.detail_daily_value, it) }
        )
    }
}

@Composable
private fun SectionLabel(text: String) = Text(
    text = text,
    style = MaterialTheme.typography.titleSmall,
    color = LocalVirtueColors.current.textPrimary,
    modifier = Modifier.padding(start = 4.dp, top = 8.dp).semantics { heading() }
)

// endregion

// region 4 Habits

/** Which habit the sheet is changing; [NEW_HABIT] adds one. */
private const val NEW_HABIT = -1
private const val NO_HABIT = -2

@Composable
internal fun HabitsStep(
    need: OnboardingNeed?,
    habits: List<DraftHabit>,
    onHabits: (List<DraftHabit>) -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    onContinue: () -> Unit
) {
    val colors = LocalVirtueColors.current
    val chosen = habits.count { it.isChosen }
    var showLimit by rememberSaveable { mutableStateOf(false) }
    var editing by rememberSaveable { mutableIntStateOf(NO_HABIT) }

    OnboardingPage(
        header = { QuestionHeader(3, onBack, onSkip) },
        footer = {
            ContinueButton(
                enabled = chosen > 0,
                onClick = onContinue,
                text = if (chosen == 0) stringResource(R.string.onboarding_continue)
                else pluralStringResource(R.plurals.habits_continue, chosen, chosen)
            )
        }
    ) {
        PageTitle(
            title = stringResource(R.string.habits_title),
            body = need?.chosenFor?.let { stringResource(R.string.habits_body, stringResource(it)) }
                ?: stringResource(R.string.habits_body_other)
        )
        habits.forEachIndexed { index, habit ->
            HabitOption(
                habit = habit,
                onToggle = {
                    val isFull = !habit.isChosen && chosen >= OnboardingSuggestions.MAX_HABITS
                    showLimit = isFull
                    if (!isFull) onHabits(habits.toMutableList().also { it[index] = habit.copy(isChosen = !habit.isChosen) })
                },
                onEdit = { editing = index }
            )
        }
        if (showLimit) {
            Text(
                text = stringResource(R.string.habits_limit),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.accent,
                modifier = Modifier.padding(horizontal = 4.dp).semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        WriteMyOwn { if (chosen >= OnboardingSuggestions.MAX_HABITS) showLimit = true else editing = NEW_HABIT }
    }

    if (editing != NO_HABIT) {
        val original = habits.getOrNull(editing)
        DraftHabitSheet(
            initial = original,
            takenNames = habits.filterIndexed { index, _ -> index != editing }.map { it.title },
            onDismiss = { editing = NO_HABIT },
            onSave = { title, block ->
                val saved = if (original == null) {
                    DraftHabit(title, block, isChosen = true)
                } else {
                    // Changing a habit means wanting it, as long as there is room.
                    original.copy(
                        title = title,
                        block = block,
                        minutes = original.minutes.takeIf { title == original.title },
                        isChosen = original.isChosen || chosen < OnboardingSuggestions.MAX_HABITS
                    )
                }
                onHabits(if (original == null) habits + saved else habits.toMutableList().also { it[editing] = saved })
                editing = NO_HABIT
            }
        )
    }
}

@Composable
internal fun DraftHabit.meta(): String {
    val time = stringResource(block.label)
    return minutes?.let { stringResource(R.string.habits_meta, time, it) } ?: time
}

@Composable
private fun HabitOption(habit: DraftHabit, onToggle: () -> Unit, onEdit: () -> Unit) {
    val colors = LocalVirtueColors.current
    Row(
        modifier = Modifier.fillMaxWidth().option(habit.isChosen).heightIn(min = 64.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .toggleable(habit.isChosen, role = Role.Checkbox) { onToggle() }
                .heightIn(min = 64.dp)
                .padding(start = 14.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OptionCheck(habit.isChosen)
            Column {
                Text(habit.title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                Text(habit.meta(), style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
            }
        }
        IconButton(onClick = onEdit, modifier = Modifier.size(52.dp)) {
            Icon(
                Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.habits_change, habit.title),
                tint = colors.accent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun WriteMyOwn(onClick: () -> Unit) {
    val colors = LocalVirtueColors.current
    val outline = colors.textMuted
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .drawBehind {
                drawRoundRect(
                    color = outline,
                    cornerRadius = CornerRadius(22.dp.toPx()),
                    style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())))
                )
            }
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(Icons.Outlined.Add, contentDescription = null, tint = colors.accent)
        Text(stringResource(R.string.habits_own), style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun DraftHabitSheet(
    initial: DraftHabit?,
    takenNames: List<String>,
    onDismiss: () -> Unit,
    onSave: (String, HabitTimeBlock) -> Unit
) {
    val colors = LocalVirtueColors.current
    var title by rememberSaveable { mutableStateOf(initial?.title.orEmpty()) }
    var block by rememberSaveable { mutableStateOf(initial?.block ?: HabitTimeBlock.ANYTIME) }
    val name = title.trim()
    val isTaken = takenNames.any { it.equals(name, ignoreCase = true) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .imePadding()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(if (initial == null) R.string.habits_sheet_new else R.string.habits_sheet_edit),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(MAX_HABIT_NAME) },
                label = { Text(stringResource(R.string.habits_sheet_name)) },
                supportingText = if (isTaken) {
                    { Text(stringResource(R.string.habits_sheet_taken)) }
                } else null,
                isError = isTaken,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.textMuted,
                    focusedLabelColor = colors.accent,
                    unfocusedLabelColor = colors.textMuted,
                    cursorColor = colors.accent
                ),
                modifier = Modifier.fillMaxWidth()
            )
            SectionLabel(stringResource(R.string.editor_time))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitTimeBlock.entries.forEach { option ->
                    FilterChip(stringResource(option.label), block == option, { block = option })
                }
            }
            PrimaryButton(
                text = stringResource(R.string.editor_save),
                onClick = { onSave(name, block) },
                enabled = name.isNotEmpty() && !isTaken,
                minHeight = 54.dp,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            QuietButton(stringResource(R.string.action_cancel), onDismiss, Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

// endregion

// region 5 Plan

@Composable
internal fun PlanCover(plan: ProgramTemplate, label: String, meta: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val colors = LocalVirtueColors.current
    CoverCard(
        gradient = plan.category.cover(colors),
        faintIcon = programIcon(plan.id),
        faintIconSize = 130.dp,
        shape = CardShape,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
                .semantics(mergeDescendants = true) { }
                .heightIn(min = 116.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = label.uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.4.sp,
                color = colors.onCover
            )
            Text(plan.title, style = MaterialTheme.typography.headlineSmall, color = colors.onCover)
            Text(meta, style = MaterialTheme.typography.labelMedium, color = colors.onCover)
        }
    }
}

@Composable
internal fun PlanStep(
    answers: OnboardingAnswers,
    onBack: () -> Unit,
    onSeeOthers: () -> Unit,
    onAdd: () -> Unit,
    onDecline: () -> Unit
) {
    val colors = LocalVirtueColors.current
    val plan = remember(answers.planId, answers.need) {
        OnboardingSuggestions.plansFor(answers.need).let { all -> all.firstOrNull { it.id == answers.planId } ?: all.first() }
    }
    val steps = remember(plan.id, answers.minutes) { OnboardingSuggestions.firstSteps(plan, answers.minutes) }
    val reasons = listOfNotNull(
        answers.need?.takeIf { it.category == plan.category }?.planReason?.let { stringResource(it) },
        answers.slot?.takeIf { OnboardingSuggestions.sessionMinutes(plan, answers.minutes) <= answers.minutes }
            ?.let { stringResource(it.fitsReason, answers.minutes) }
    )
    OnboardingPage(
        header = { QuestionHeader(4, onBack, onSkip = null) },
        footer = {
            PrimaryButton(stringResource(R.string.plan_match_add), onAdd, Modifier.fillMaxWidth(), minHeight = 54.dp)
            QuietButton(stringResource(R.string.plan_match_decline), onDecline)
        }
    ) {
        PageTitle(stringResource(R.string.plan_match_title), stringResource(R.string.plan_match_body))
        PlanCover(plan, stringResource(plan.category.label), planMinutesMeta(plan, answers.minutes))
        reasons.forEach { reason ->
            Row(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Outlined.Check, contentDescription = null, tint = colors.success, modifier = Modifier.size(18.dp))
                Text(reason, style = MaterialTheme.typography.bodyLarge, fontSize = 15.sp, color = colors.textPrimary)
            }
        }
        if (steps.isNotEmpty()) {
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.plan_match_first_day),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary
                    )
                    steps.forEachIndexed { index, step ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                Modifier.size(28.dp).clip(CircleShape).background(colors.selected),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${index + 1}", style = MaterialTheme.typography.labelMedium, color = colors.success)
                            }
                            Text(step, style = MaterialTheme.typography.bodyLarge, fontSize = 15.sp, color = colors.textPrimary)
                        }
                    }
                }
            }
        }
        TextButton(onClick = onSeeOthers, modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp)) {
            Text(stringResource(R.string.plan_match_others), style = MaterialTheme.typography.labelLarge, color = colors.accent)
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = colors.accent)
        }
    }
}

@Composable
internal fun PlanListStep(need: OnboardingNeed?, onBack: () -> Unit, onSelect: (ProgramTemplate) -> Unit) {
    val plans = remember(need) { OnboardingSuggestions.plansFor(need) }
    OnboardingPage(
        header = {
            GlassIconButton(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.auth_back), onBack)
        },
        footer = { }
    ) {
        PageTitle(stringResource(R.string.programs_title), null)
        plans.forEach { plan ->
            PlanCover(
                plan = plan,
                label = stringResource(plan.category.label),
                meta = stringResource(R.string.programs_meta_minutes, plan.durationDays, plan.defaultMinutesPerDay),
                onClick = { onSelect(plan) }
            )
        }
    }
}

// endregion

// region 6 Reminder

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ReminderStep(
    answers: OnboardingAnswers,
    onTime: (LocalTime) -> Unit,
    onBack: () -> Unit,
    onRemind: () -> Unit,
    onDecline: () -> Unit
) {
    val colors = LocalVirtueColors.current
    val context = LocalContext.current
    val slot = answers.slot ?: OnboardingSlot.EVENING
    val time = answers.reminder ?: slot.defaultReminder
    fun pickTime() = TimePickerDialog(
        context,
        { _, hour, minute -> onTime(LocalTime.of(hour, minute)) },
        time.hour,
        time.minute,
        DateFormat.is24HourFormat(context)
    ).show()

    OnboardingPage(
        header = { QuestionHeader(5, onBack, onSkip = null) },
        footer = {
            PrimaryButton(
                stringResource(R.string.reminder_accept, time.text()), onRemind, Modifier.fillMaxWidth(), minHeight = 54.dp
            )
            QuietButton(stringResource(R.string.reminder_decline), onDecline)
        }
    ) {
        PageTitle(stringResource(R.string.reminder_title), stringResource(R.string.reminder_body))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .glass(CardShape)
                .clickable(role = Role.Button, onClickLabel = stringResource(R.string.reminder_change), onClick = ::pickTime)
                .heightIn(min = 108.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally)
        ) {
            Text(
                text = time.text(),
                fontFamily = EditorialSerifFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 52.sp,
                style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "lnum"),
                lineHeight = 58.sp,
                color = colors.textPrimary
            )
            Icon(Icons.Outlined.Edit, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            slot.reminderHours.map { LocalTime.of(it, 0) }.forEach { option ->
                FilterChip(option.text(), option == time, { onTime(option) })
            }
        }
        SectionLabel(stringResource(R.string.reminder_example))
        val habit = answers.chosenHabits.let { chosen -> chosen.firstOrNull { it.block == slot.block } ?: chosen.firstOrNull() }
        GlassCard(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(14.dp).semantics(mergeDescendants = true) { },
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(painterResource(R.drawable.ic_virtue_logo), contentDescription = null, modifier = Modifier.size(34.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.reminder_example_source, time.text()),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textMuted
                    )
                    Text(
                        text = stringResource(notificationTitle(time)),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary
                    )
                    if (habit != null) {
                        Text(
                            text = stringResource(R.string.notification_one_left, habit.title),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textMuted
                        )
                    }
                }
            }
        }
    }
}

/** The same title the real notification has at this time of day. */
internal fun notificationTitle(time: LocalTime): Int = when (HabitTimeBlock.currentForTime(time)) {
    HabitTimeBlock.MORNING -> R.string.notification_title_morning
    HabitTimeBlock.EVENING -> R.string.notification_title_evening
    else -> R.string.notification_title_midday
}

// endregion
