package com.kryphralabs.virtue.habittracker.presentation.onboarding

import androidx.annotation.StringRes
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCategory
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramExperience
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramPreferences
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramTemplate
import com.kryphralabs.virtue.habittracker.domain.model.program.WorkActivityLevel
import com.kryphralabs.virtue.habittracker.domain.model.program.catalog.ProgramSessions
import com.kryphralabs.virtue.habittracker.domain.service.ProgramPersonalizationEngine
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlock
import java.time.LocalTime

/** Where someone is in the flow. [READY] and [SKIPPED] both show sign-up. */
enum class OnboardingStep { WELCOME, NEED, TIME, HABITS, PLAN, REMINDER, READY, SKIPPED }

/** What someone wants help with. [plans] is in order of preference; the first that fits their time wins. */
enum class OnboardingNeed(
    @param:StringRes val title: Int,
    @param:StringRes val chosenFor: Int?,
    @param:StringRes val planReason: Int?,
    val category: ProgramCategory?,
    val plans: List<String>
) {
    SLEEP(
        R.string.need_sleep, R.string.need_sleep_for, R.string.need_sleep_reason,
        ProgramCategory.MINDFULNESS, listOf("cbt-sleep-30")
    ),
    STRENGTH(
        R.string.need_strength, R.string.need_strength_for, R.string.need_strength_reason,
        ProgramCategory.FITNESS, listOf("movement-30", "fitness-wellness-60", "stamina-60", "home-strength-60")
    ),
    CALM(
        R.string.need_calm, R.string.need_calm_for, R.string.need_calm_reason,
        ProgramCategory.MINDFULNESS, listOf("mindful-30", "gratitude-30")
    ),
    FOCUS(
        R.string.need_focus, R.string.need_focus_for, R.string.need_focus_reason,
        ProgramCategory.PERSONAL_DEVELOPMENT, listOf("dopamine-detox-30", "personal-development-30")
    ),
    CARE(
        R.string.need_care, R.string.need_care_for, R.string.need_care_reason,
        ProgramCategory.SELF_GROOMING, listOf("skincare-30", "grooming-30")
    ),
    OTHER(R.string.need_other, null, null, null, listOf("personal-development-30"))
}

/** The part of the day most habits go in. The middle time is suggested for the reminder. */
enum class OnboardingSlot(
    val block: HabitTimeBlock,
    @param:StringRes val subtitle: Int,
    @param:StringRes val fitsReason: Int,
    val reminderHours: List<Int>
) {
    MORNING(HabitTimeBlock.MORNING, R.string.slot_morning_body, R.string.plan_match_fits_morning, listOf(7, 8, 9)),
    MIDDAY(HabitTimeBlock.MIDDAY, R.string.slot_midday_body, R.string.plan_match_fits_midday, listOf(12, 13, 14)),
    EVENING(HabitTimeBlock.EVENING, R.string.slot_evening_body, R.string.plan_match_fits_evening, listOf(19, 20, 21));

    val defaultReminder: LocalTime get() = LocalTime.of(reminderHours[1], 0)
}

/** A habit on the "Start with two" screen. [minutes] is null for one the person wrote. */
data class DraftHabit(
    val title: String,
    val block: HabitTimeBlock,
    val minutes: Int? = null,
    val isChosen: Boolean = false
)

/** Everything chosen before signing up. Kept on the phone until it is in the account. */
data class OnboardingAnswers(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val need: OnboardingNeed? = null,
    val slot: OnboardingSlot? = null,
    val minutes: Int = 5,
    val habits: List<DraftHabit> = emptyList(),
    /** The need, slot and minutes [habits] were suggested for. */
    val habitsBasis: String? = null,
    /** The plan on screen; only started when [wantsPlan]. */
    val planId: String? = null,
    val wantsPlan: Boolean = false,
    val reminder: LocalTime? = null,
    val wantsReminder: Boolean = false,
    /** True once these answers belong to an account that was just created. */
    val isNewAccount: Boolean = false
) {
    val chosenHabits: List<DraftHabit> get() = habits.filter { it.isChosen }
    val basis: String get() = "$need/$slot/$minutes"
    val plan: ProgramTemplate? get() = planId?.takeIf { wantsPlan }?.let(ProgramCatalog::find)
    val reminderTime: LocalTime? get() = reminder?.takeIf { wantsReminder }

    /** True when there is something worth adding to an account. */
    val hasContent: Boolean
        get() = step == OnboardingStep.READY && (chosenHabits.isNotEmpty() || plan != null)
}

data class SuggestedHabit(@param:StringRes val title: Int, val block: HabitTimeBlock, val minutes: Int)

object OnboardingSuggestions {
    const val MAX_HABITS = 3
    private const val PRESELECTED = 2

    private val habits: Map<OnboardingNeed, List<SuggestedHabit>> = mapOf(
        OnboardingNeed.SLEEP to listOf(
            SuggestedHabit(R.string.suggest_daylight, HabitTimeBlock.MORNING, 5),
            SuggestedHabit(R.string.suggest_dim_lights, HabitTimeBlock.EVENING, 2),
            SuggestedHabit(R.string.suggest_charge_phone, HabitTimeBlock.EVENING, 1),
            SuggestedHabit(R.string.suggest_first_task, HabitTimeBlock.EVENING, 3)
        ),
        OnboardingNeed.STRENGTH to listOf(
            SuggestedHabit(R.string.suggest_squats, HabitTimeBlock.ANYTIME, 2),
            SuggestedHabit(R.string.suggest_walk, HabitTimeBlock.ANYTIME, 10),
            SuggestedHabit(R.string.suggest_push_ups, HabitTimeBlock.MORNING, 2),
            SuggestedHabit(R.string.suggest_stretch, HabitTimeBlock.EVENING, 5)
        ),
        OnboardingNeed.CALM to listOf(
            SuggestedHabit(R.string.suggest_breaths, HabitTimeBlock.ANYTIME, 1),
            SuggestedHabit(R.string.suggest_one_line, HabitTimeBlock.EVENING, 2),
            SuggestedHabit(R.string.suggest_no_phone, HabitTimeBlock.MORNING, 5),
            SuggestedHabit(R.string.suggest_good_thing, HabitTimeBlock.EVENING, 1)
        ),
        OnboardingNeed.FOCUS to listOf(
            SuggestedHabit(R.string.suggest_one_task, HabitTimeBlock.MORNING, 2),
            SuggestedHabit(R.string.suggest_no_notifications, HabitTimeBlock.ANYTIME, 10),
            SuggestedHabit(R.string.suggest_clear_desk, HabitTimeBlock.EVENING, 3),
            SuggestedHabit(R.string.suggest_look_outside, HabitTimeBlock.MIDDAY, 2)
        ),
        OnboardingNeed.CARE to listOf(
            SuggestedHabit(R.string.suggest_water, HabitTimeBlock.MORNING, 1),
            SuggestedHabit(R.string.suggest_wash, HabitTimeBlock.EVENING, 5),
            SuggestedHabit(R.string.suggest_clothes, HabitTimeBlock.EVENING, 3),
            SuggestedHabit(R.string.suggest_call, HabitTimeBlock.ANYTIME, 10)
        ),
        OnboardingNeed.OTHER to listOf(
            SuggestedHabit(R.string.suggest_water, HabitTimeBlock.MORNING, 1),
            SuggestedHabit(R.string.suggest_walk, HabitTimeBlock.ANYTIME, 10),
            SuggestedHabit(R.string.suggest_tidy, HabitTimeBlock.ANYTIME, 2),
            SuggestedHabit(R.string.suggest_read, HabitTimeBlock.EVENING, 5)
        )
    )

    /** Habits short enough for a busy day, the chosen part of the day first. Never fewer than two. */
    fun habitsFor(need: OnboardingNeed, slot: OnboardingSlot, minutes: Int): List<SuggestedHabit> {
        val all = habits.getValue(need)
        val short = all.filter { it.minutes <= minutes }
        val kept = if (short.size >= PRESELECTED) short else all.sortedBy { it.minutes }.take(PRESELECTED)
        return if (slot == OnboardingSlot.EVENING) kept else kept.sortedByDescending { it.block == slot.block }
    }

    fun drafts(need: OnboardingNeed, slot: OnboardingSlot, minutes: Int, text: (Int) -> String): List<DraftHabit> =
        habitsFor(need, slot, minutes).mapIndexed { index, habit ->
            DraftHabit(text(habit.title), habit.block, habit.minutes, isChosen = index < PRESELECTED)
        }

    /** The preferred plan that fits [minutes] a day, or else the one with the shortest sessions. */
    fun planFor(need: OnboardingNeed, minutes: Int): ProgramTemplate {
        val candidates = need.plans.mapNotNull(ProgramCatalog::find)
        return candidates.firstOrNull { sessionMinutes(it, minutes) <= minutes }
            ?: candidates.minBy { sessionMinutes(it, minutes) }
    }

    /** The longest session the plan offers within [minutes], or its shortest one. */
    fun sessionMinutes(plan: ProgramTemplate, minutes: Int): Int {
        val choices = ProgramCatalog.findDefinition(plan.id)?.onboarding?.step3MinuteChoices
            ?: listOf(plan.defaultMinutesPerDay)
        return choices.filter { it <= minutes }.maxOrNull() ?: choices.min()
    }

    fun preferencesFor(plan: ProgramTemplate, minutes: Int) = ProgramPreferences(
        availableMinutesPerDay = sessionMinutes(plan, minutes),
        availableDaysPerWeek = 5,
        experience = ProgramExperience.BEGINNER,
        workActivityLevel = WorkActivityLevel.MIXED,
        equipment = plan.equipment
    )

    /** The first three things the plan asks for on its first day. */
    fun firstSteps(plan: ProgramTemplate, minutes: Int): List<String> =
        ProgramPersonalizationEngine()
            .buildSchedule(plan, "preview", 0L, preferencesFor(plan, minutes))
            .firstOrNull { it.estimatedMinutes > 0 }
            ?.let { ProgramSessions.find(plan.id, it.title) }
            ?.steps.orEmpty().take(3)

    /** Every plan, with the ones for this need first. */
    fun plansFor(need: OnboardingNeed?): List<ProgramTemplate> = ProgramCatalog.all.sortedBy { plan ->
        when {
            need == null -> 0
            plan.id in need.plans -> need.plans.indexOf(plan.id)
            plan.category == need.category -> need.plans.size
            else -> need.plans.size + 1
        }
    }
}
