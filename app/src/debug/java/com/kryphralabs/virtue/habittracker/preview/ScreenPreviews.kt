package com.kryphralabs.virtue.habittracker.preview

import com.kryphralabs.virtue.habittracker.presentation.PrivacyAndHealthPolicyDialog
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlock
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingStep
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingSlot
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingNeed
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingFlow
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingAnswers
import com.kryphralabs.virtue.habittracker.presentation.onboarding.DraftHabit
import com.kryphralabs.virtue.habittracker.presentation.auth.SignUpScreen
import com.kryphralabs.virtue.habittracker.presentation.auth.SignInScreen
import com.kryphralabs.virtue.habittracker.presentation.auth.ResetPasswordScreen
import com.kryphralabs.virtue.habittracker.presentation.auth.CreateAccountScreen
import com.kryphralabs.virtue.habittracker.domain.model.AuthFailure
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.kryphralabs.virtue.habittracker.presentation.auth.AuthUiState
import com.kryphralabs.virtue.habittracker.domain.model.Habit
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayEntry
import com.kryphralabs.virtue.habittracker.domain.model.HabitDayStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramActivityStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramEnrollment
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramPreferences
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramProgress
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ScheduledProgramActivity
import com.kryphralabs.virtue.habittracker.presentation.HistoryContent
import com.kryphralabs.virtue.habittracker.presentation.HomeContent
import com.kryphralabs.virtue.habittracker.presentation.ProfileContent
import com.kryphralabs.virtue.habittracker.presentation.components.FloatingNavBar
import com.kryphralabs.virtue.habittracker.presentation.components.NavTab
import com.kryphralabs.virtue.habittracker.presentation.history.DailyProgressPoint
import com.kryphralabs.virtue.habittracker.presentation.history.HabitPerformanceItem
import com.kryphralabs.virtue.habittracker.presentation.history.HeatmapDayCell
import com.kryphralabs.virtue.habittracker.presentation.history.HistoryRange
import com.kryphralabs.virtue.habittracker.presentation.history.RangeSummaryData
import com.kryphralabs.virtue.habittracker.presentation.home.HabitRowActions
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlockSnapshot
import com.kryphralabs.virtue.habittracker.presentation.home.HomeHabitsState
import com.kryphralabs.virtue.habittracker.presentation.onboarding.VirtueOnboardingScreen
import com.kryphralabs.virtue.habittracker.presentation.programs.ActiveProgramScreen
import com.kryphralabs.virtue.habittracker.presentation.programs.ProgramCatalogScreen
import com.kryphralabs.virtue.habittracker.presentation.programs.ProgramDetailContent
import com.kryphralabs.virtue.habittracker.presentation.programs.PlanSetupScreen
import com.kryphralabs.virtue.habittracker.presentation.programs.ProgramsUiState
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueCanvasBackground
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

/** Full screens with sample data. Debug builds only: none of this content ships. */
@Preview(widthDp = 412, heightDp = 892)
private annotation class ScreenPreview

private val today: LocalDate get() = LocalDate.now()

private fun entry(id: String, title: String, status: HabitDayStatus, streak: Int, archived: Boolean = false) =
    HabitDayEntry(
        habit = Habit(id, title, "", today.toEpochDay() - 40, if (archived) today.toEpochDay() - 2 else null),
        status = status,
        currentStreak = streak,
        isActiveOnDate = !archived
    )

private val fewHabits = listOf(
    entry("1", "Morning glass of water", HabitDayStatus.COMPLETED, 5),
    entry("2", "Tidy desk", HabitDayStatus.UNRECORDED, 3),
    entry("3", "Call someone I care about before the week ends", HabitDayStatus.NOT_COMPLETED, 0),
    entry("4", "Evening screen wind-down", HabitDayStatus.UNRECORDED, 12)
)

private val manyHabits = fewHabits + (5..11).map {
    entry("$it", "Habit number $it", HabitDayStatus.UNRECORDED, it)
}

private fun plan(templateId: String, dayOffset: Long, doneToday: Boolean): ProgramProgress {
    val template = ProgramCatalog.all.first { it.id == templateId }
    val start = today.toEpochDay() - dayOffset
    val enrollment = ProgramEnrollment(
        id = "enrollment-$templateId", templateId = templateId, templateVersion = 1,
        titleSnapshot = template.title, category = template.category, durationDays = template.durationDays,
        startEpochDay = start, status = ProgramStatus.ACTIVE, preferences = ProgramPreferences(),
        isPremium = false, createdAtMillis = 0, updatedAtMillis = 0
    )
    val modules = ProgramCatalog.findDefinition(templateId)!!.dailyModules
    val activities = (0 until template.durationDays).map { day ->
        val isDone = day < dayOffset || (day.toLong() == dayOffset && doneToday)
        ScheduledProgramActivity(
            id = "$templateId-$day", enrollmentId = enrollment.id, dayIndex = day + 1, epochDay = start + day,
            phaseTitle = template.phases.first().title, title = modules[day % modules.size].titleSuffix,
            instructions = modules[day % modules.size].focusNote, estimatedMinutes = 20,
            status = if (isDone) ProgramActivityStatus.COMPLETED else ProgramActivityStatus.PENDING, updatedAtMillis = 0
        )
    }
    return ProgramProgress(enrollment, activities)
}

private fun plans(count: Int) = listOf(
    plan("home-strength-60", 4, false),
    plan("personal-development-30", 9, false),
    plan("skincare-30", 3, true)
).take(count)

@Composable
private fun Screen(tab: NavTab?, dark: Boolean, content: @Composable () -> Unit) {
    VirtueHabitTheme(darkTheme = dark) {
        Box(Modifier.fillMaxSize().virtueCanvasBackground()) {
            Column(Modifier.statusBarsPadding()) { content() }
            if (tab != null) FloatingNavBar(tab, {}, Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun Home(dark: Boolean, habits: List<HabitDayEntry>, planCount: Int, undo: String? = null, expandedId: String? = null) =
    Screen(NavTab.HOME, dark) {
        HomeContent(
            state = HomeHabitsState(habits, isLoading = false, hasLoadedInitialData = true),
            selectedDate = today, today = today, now = LocalTime.of(9, 0), userDisplayName = "Sam",
            timeBlocks = HabitTimeBlockSnapshot(), plans = plans(planCount), undoMessage = undo,
            onUndo = {}, onSelectDate = {}, habitActions = { HabitRowActions({}, {}, {}, {}, {}) },
            onAddHabit = {}, onOpenPlan = {}, initiallyExpandedHabitId = expandedId
        )
    }

@ScreenPreview @Composable fun HomeLight() = Home(false, fewHabits, 2)
@ScreenPreview @Composable fun HomeDark() = Home(true, fewHabits, 1, undo = "Marked done")
@ScreenPreview @Composable fun HomeOptionsLight() = Home(false, fewHabits, 1, expandedId = "1")
@ScreenPreview @Composable fun HomeOptionsDark() = Home(true, fewHabits, 1, expandedId = "2")
@ScreenPreview @Composable fun HomeManyLight() = Home(false, manyHabits, 3)
@ScreenPreview @Composable fun HomeEmptyDark() = Home(true, emptyList(), 0)

@Composable
private fun Programs(dark: Boolean, planCount: Int) = Screen(NavTab.PROGRAMS, dark) {
    ProgramCatalogScreen(
        state = ProgramsUiState(programs = plans(planCount), isInitialLoading = false),
        recommendedProgramId = null, onSelectCategory = {}, onPreviewTemplate = {}, onOpenProgram = { _, _ -> }
    )
}

@ScreenPreview @Composable fun ProgramsLight() = Programs(false, 3)
@ScreenPreview @Composable fun ProgramsDark() = Programs(true, 1)

@Composable
private fun Detail(dark: Boolean) = Screen(null, dark) {
    ProgramDetailContent(ProgramCatalog.all.first(), isEnrolled = false, onPersonalize = {})
}

@ScreenPreview @Composable fun DetailLight() = Detail(false)
@ScreenPreview @Composable fun DetailDark() = Detail(true)

@Composable
private fun Active(dark: Boolean) = Screen(null, dark) {
    ActiveProgramScreen(plans(1).first(), {}, {}, { _, _ -> }, {}, {})
}

@ScreenPreview @Composable fun ActiveLight() = Active(false)
@ScreenPreview @Composable fun ActiveDark() = Active(true)

@Composable
private fun Personalize(dark: Boolean) = Screen(null, dark) {
    PlanSetupScreen(
        template = ProgramCatalog.all.first(), initialPreferences = ProgramPreferences(),
        initialStartEpochDay = today.toEpochDay(), isAdjusting = false, isSaving = false,
        onBack = {}, onContinue = { _, _ -> }
    )
}

@ScreenPreview @Composable fun PersonalizeLight() = Personalize(false)
@ScreenPreview @Composable fun PersonalizeDark() = Personalize(true)

@Composable
private fun History(dark: Boolean) = Screen(NavTab.HISTORY, dark) {
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val heatStart = monday.minusWeeks(11)
    HistoryContent(
        selectedRange = HistoryRange.SEVEN_DAYS, customDate = null,
        summary = RangeSummaryData(
            completedCount = 18, missedCount = 3, unrecordedCount = 4, overallPercentage = 81, previousPercentage = 69, totalRecordedDays = 21,
            habitPerformanceList = fewHabits.mapIndexed { i, e -> HabitPerformanceItem(e, 7 - i, 7, (7 - i) * 100 / 7, restDays = i % 2) } +
                HabitPerformanceItem(entry("a", "Old habit", HabitDayStatus.UNRECORDED, 0, archived = true), 2, 5, 40)
        ),
        week = (0L..6L).map {
            val done = if (monday.plusDays(it).isAfter(today)) 0 else (4 - it.toInt() % 3)
            DailyProgressPoint(monday.plusDays(it), done, 0, 4 - done, done * 25, 4)
        },
        heatmap = (0L until 84L).map {
            val date = heatStart.plusDays(it)
            val level = if (date.isAfter(today)) 0 else ((it * 7) % 5).toInt()
            HeatmapDayCell(date, level, 4, level * 25, level, date.isAfter(today))
        },
        selectedDay = today, dayEntries = fewHabits, isLoading = false,
        onSelectRange = {}, onPickDate = {}, onSelectDay = {}, onRestore = {}, onRestart = {}, onNavigateToHome = {}
    )
}

@ScreenPreview @Composable fun HistoryLight() = History(false)
@ScreenPreview @Composable fun HistoryDark() = History(true)

@Composable
private fun Profile(dark: Boolean) = Screen(NavTab.PROFILE, dark) {
    ProfileContent(
        displayName = "Sam Rivera", initials = "SR", email = "sam@example.com", isOnline = true,
        remindersEnabled = true, reminderTimes = "8:00 PM · 9:00 AM · 2:00 PM", onRemindersChange = {},
        onOpenReminders = {}, onOpenGuide = {}, onOpenPrivacy = {}, onSignOut = {}, onDeleteAccount = {}
    )
}

@ScreenPreview @Composable fun ProfileLight() = Profile(false)
@ScreenPreview @Composable fun ProfileDark() = Profile(true)

@Composable
private fun Guide(dark: Boolean) = VirtueHabitTheme(darkTheme = dark) {
    VirtueOnboardingScreen(
        userDisplayName = "Sam", existingHabitCount = 0,
        onCreateStarterHabit = { _, _ -> }, onFinishOnboarding = {}
    )
}

@ScreenPreview @Composable fun GuideLight() = Guide(false)
@ScreenPreview @Composable fun GuideDark() = Guide(true)

@Composable
private fun Onboarding(dark: Boolean, step: OnboardingStep, edit: OnboardingAnswers.() -> OnboardingAnswers = { this }) =
    VirtueHabitTheme(darkTheme = dark) {
        OnboardingFlow(answers.copy(step = step).edit(), onAnswers = {}, onFinish = {}, onSignIn = {})
    }

private val answers = OnboardingAnswers(
    step = OnboardingStep.READY,
    need = OnboardingNeed.SLEEP,
    slot = OnboardingSlot.EVENING,
    minutes = 10,
    habits = listOf(
        DraftHabit("5-Min Morning Daylight", HabitTimeBlock.MORNING, 5, isChosen = true),
        DraftHabit("Dim Lights 30 Min Before Bed", HabitTimeBlock.EVENING, 2, isChosen = true),
        DraftHabit("Charge Phone Away From Bed", HabitTimeBlock.EVENING, 1),
        DraftHabit("Write Tomorrow's First Task", HabitTimeBlock.EVENING, 3)
    ),
    planId = "cbt-sleep-30",
    wantsPlan = true,
    reminder = LocalTime.of(20, 0),
    wantsReminder = true
)

@ScreenPreview @Composable fun WelcomeLight() = Onboarding(false, OnboardingStep.WELCOME)
@ScreenPreview @Composable fun WelcomeDark() = Onboarding(true, OnboardingStep.WELCOME)
@ScreenPreview @Composable fun NeedLight() = Onboarding(false, OnboardingStep.NEED)
@ScreenPreview @Composable fun NeedDark() = Onboarding(true, OnboardingStep.NEED)
@ScreenPreview @Composable fun TimeLight() = Onboarding(false, OnboardingStep.TIME)
@ScreenPreview @Composable fun TimeDark() = Onboarding(true, OnboardingStep.TIME)
@ScreenPreview @Composable fun PickHabitsLight() = Onboarding(false, OnboardingStep.HABITS)
@ScreenPreview @Composable fun PickHabitsDark() = Onboarding(true, OnboardingStep.HABITS)
@ScreenPreview @Composable fun PlanMatchLight() = Onboarding(false, OnboardingStep.PLAN)
@ScreenPreview @Composable fun PlanMatchDark() = Onboarding(true, OnboardingStep.PLAN)
@ScreenPreview @Composable fun ReminderLight() = Onboarding(false, OnboardingStep.REMINDER)
@ScreenPreview @Composable fun ReminderDark() = Onboarding(true, OnboardingStep.REMINDER)

@Composable
private fun SignUp(dark: Boolean, answers: OnboardingAnswers?) = VirtueHabitTheme(darkTheme = dark) {
    SignUpScreen(AuthUiState(), answers, onGoogleToken = {}, onError = {}, onEmail = {}, onSignIn = {})
}

@ScreenPreview @Composable fun SignUpLight() = SignUp(false, answers)
@ScreenPreview @Composable fun SignUpDark() = SignUp(true, answers)
@ScreenPreview @Composable fun SignUpSkippedLight() = SignUp(false, null)
@ScreenPreview @Composable fun SignUpSkippedDark() = SignUp(true, null)

private val filledIn = AuthUiState(name = "Sam", email = "sam@example.com", password = "longenough1")

@Composable
private fun CreateAccount(dark: Boolean, state: AuthUiState) = VirtueHabitTheme(darkTheme = dark) {
    CreateAccountScreen(state, answers, onName = {}, onEmail = {}, onPassword = {}, onCreate = {}, onSignIn = {}, onBack = {})
}

@ScreenPreview @Composable fun CreateAccountLight() = CreateAccount(false, filledIn)
@ScreenPreview @Composable fun CreateAccountDark() = CreateAccount(true, filledIn.copy(failure = AuthFailure.EMAIL_TAKEN))

@Composable
private fun SignIn(dark: Boolean, state: AuthUiState) = VirtueHabitTheme(darkTheme = dark) {
    SignInScreen(
        state, onEmail = {}, onPassword = {}, onSignIn = {}, onForgot = {}, onGoogleToken = {}, onError = {},
        onBuildFirstDay = {}, onBack = null
    )
}

@ScreenPreview @Composable fun SignInLight() = SignIn(false, filledIn)
@ScreenPreview @Composable fun SignInDark() = SignIn(true, filledIn)
@ScreenPreview @Composable fun SignInWrongLight() = SignIn(false, filledIn.copy(failure = AuthFailure.WRONG_CREDENTIALS))
@ScreenPreview @Composable fun SignInWrongDark() = SignIn(true, filledIn.copy(failure = AuthFailure.WRONG_CREDENTIALS))

@Composable
private fun Reset(dark: Boolean, state: AuthUiState) = VirtueHabitTheme(darkTheme = dark) {
    ResetPasswordScreen(state, onEmail = {}, onSend = {}, onBack = {})
}

@ScreenPreview @Composable fun ResetLight() = Reset(false, filledIn)
@ScreenPreview @Composable fun ResetSentDark() = Reset(true, filledIn.copy(infoMessage = "sent"))

@Composable
private fun Notice(dark: Boolean, section: Int) = VirtueHabitTheme(darkTheme = dark) {
    PrivacyAndHealthPolicyDialog(onDismiss = {}, initialSection = section)
}

@ScreenPreview @Composable fun NoticePrivacyLight() = Notice(false, 0)
@ScreenPreview @Composable fun NoticeHealthDark() = Notice(true, 1)
@ScreenPreview @Composable fun NoticeDeletionLight() = Notice(false, 2)
@ScreenPreview @Composable fun NoticeDeletionDark() = Notice(true, 2)
