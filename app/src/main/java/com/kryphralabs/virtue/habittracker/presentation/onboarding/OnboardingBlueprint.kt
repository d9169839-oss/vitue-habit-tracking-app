package com.kryphralabs.virtue.habittracker.presentation.onboarding

import androidx.annotation.StringRes
import com.kryphralabs.virtue.habittracker.R

/**
 * Human-centered focus areas presented during first-install onboarding so Virtue shapes
 * starter rituals and plan recommendations around what actually feels heavy for the user.
 */
enum class OnboardingFocusArea(
    val id: String,
    @param:StringRes val title: Int,
    @param:StringRes val subtitle: Int,
    @param:StringRes val tagLabel: Int,
    val recommendedProgramId: String,
    @param:StringRes val recommendedProgramTitle: Int,
    @param:StringRes val recommendedProgramMeta: Int,
    @param:StringRes val reassuranceCopy: Int
) {
    BETTER_SLEEP(
        id = "better_sleep",
        title = R.string.onboarding_better_sleep,
        subtitle = R.string.onboarding_quiet_racing_mind_wake_up,
        tagLabel = R.string.onboarding_sleep,
        recommendedProgramId = "cbt-sleep-30",
        recommendedProgramTitle = R.string.onboarding_deep_sleep_circadian_reset,
        recommendedProgramMeta = R.string.onboarding_30_day_calm_wind_down,
        reassuranceCopy = R.string.onboarding_racing_thoughts_at_night_are
    ),
    CALM_MIND(
        id = "calm_mind",
        title = R.string.onboarding_calm_overthinking,
        subtitle = R.string.onboarding_ease_daily_stress_nervous_system,
        tagLabel = R.string.onboarding_calm,
        recommendedProgramId = "mindful-30",
        recommendedProgramTitle = R.string.onboarding_calm_nervous_system_reset,
        recommendedProgramMeta = R.string.onboarding_30_day_breathing_grounding_8,
        reassuranceCopy = R.string.onboarding_when_stress_runs_high_rigid
    ),
    LESS_SCROLLING(
        id = "less_scrolling",
        title = R.string.onboarding_less_phone_scrolling,
        subtitle = R.string.onboarding_break_mindless_feeds_reclaim_quiet,
        tagLabel = R.string.onboarding_focus,
        recommendedProgramId = "dopamine-detox-30",
        recommendedProgramTitle = R.string.onboarding_dopamine_reset_focus,
        recommendedProgramMeta = R.string.onboarding_30_day_mindful_focus_10,
        reassuranceCopy = R.string.onboarding_social_feeds_are_engineered_keep
    ),
    STRENGTH_ENERGY(
        id = "strength_energy",
        title = R.string.onboarding_strength_energy,
        subtitle = R.string.onboarding_move_body_consistently_without_burnout,
        tagLabel = R.string.onboarding_energy,
        recommendedProgramId = "home-strength-60",
        recommendedProgramTitle = R.string.onboarding_build_lean_muscle,
        recommendedProgramMeta = R.string.onboarding_60_day_home_or_gym,
        reassuranceCopy = R.string.onboarding_consistency_always_beats_intensity_even
    ),
    DAILY_SELF_CARE(
        id = "daily_self_care",
        title = R.string.onboarding_daily_self_care,
        subtitle = R.string.onboarding_simple_skincare_grooming_autopilot,
        tagLabel = R.string.onboarding_self_care,
        recommendedProgramId = "skincare-30",
        recommendedProgramTitle = R.string.onboarding_simple_skincare_consistency,
        recommendedProgramMeta = R.string.onboarding_30_day_gentle_am_pm,
        reassuranceCopy = R.string.onboarding_caring_yourself_shouldnt_take_hour
    ),
    GENTLE_STRUCTURE(
        id = "gentle_structure",
        title = R.string.onboarding_gentle_structure,
        subtitle = R.string.onboarding_keep_small_promises_rebuild_self,
        tagLabel = R.string.onboarding_rhythm,
        recommendedProgramId = "personal-development-30",
        recommendedProgramTitle = R.string.onboarding_personal_development,
        recommendedProgramMeta = R.string.onboarding_30_day_tiny_wins_clarity,
        reassuranceCopy = R.string.onboarding_dont_need_5_am_overhaul
    );

    companion object {
        fun fromId(id: String?): OnboardingFocusArea? =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) }
    }
}

/**
 * Reminder cadence chosen calmly during onboarding before any Android system permission prompt.
 */
enum class OnboardingReminderCadence(
    val id: String,
    @param:StringRes val title: Int,
    @param:StringRes val subtitle: Int,
    val remindersEnabled: Boolean,
    val dailyMotivationEnabled: Boolean,
    val primaryHour: Int,
    val primaryMinute: Int
) {
    MORNING_AND_EVENING(
        id = "morning_evening",
        title = R.string.onboarding_morning_evening,
        subtitle = R.string.onboarding_gentle_kickoff_at_9_00,
        remindersEnabled = true,
        dailyMotivationEnabled = true,
        primaryHour = 20,
        primaryMinute = 0
    ),
    MORNING_ONLY(
        id = "morning_only",
        title = R.string.onboarding_morning_only,
        subtitle = R.string.onboarding_one_calm_reminder_at_8,
        remindersEnabled = true,
        dailyMotivationEnabled = false,
        primaryHour = 8,
        primaryMinute = 30
    ),
    EVENING_ONLY(
        id = "evening_only",
        title = R.string.onboarding_evening_only,
        subtitle = R.string.onboarding_one_gentle_check_at_8,
        remindersEnabled = true,
        dailyMotivationEnabled = false,
        primaryHour = 20,
        primaryMinute = 0
    ),
    QUIET_MODE(
        id = "quiet_mode",
        title = R.string.onboarding_no_reminders_now,
        subtitle = R.string.onboarding_keep_notifications_quiet_ill_open,
        remindersEnabled = false,
        dailyMotivationEnabled = false,
        primaryHour = 20,
        primaryMinute = 0
    );

    companion object {
        fun fromId(id: String?): OnboardingReminderCadence =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: EVENING_ONLY
    }
}

data class StarterHabitTemplate(
    @param:StringRes val title: Int,
    @param:StringRes val description: Int,
    @param:StringRes val durationLabel: Int,
    val focusArea: OnboardingFocusArea = OnboardingFocusArea.GENTLE_STRUCTURE
)

/**
 * Captures the user's pre-auth onboarding choices so AuthGateway can show earned progress
 * and Home can immediately open pre-populated without forcing a second onboarding tour.
 */
data class OnboardingSanctuaryDraft(
    val focusAreaIds: List<String>,
    val starterHabits: List<Pair<String, String>>,
    val recommendedProgramId: String?,
    val reminderCadence: OnboardingReminderCadence,
    val completedPreAuthSetup: Boolean = true
) {
    val primaryFocus: OnboardingFocusArea?
        get() = focusAreaIds.firstOrNull()?.let(OnboardingFocusArea::fromId)
}

object OnboardingRecommendations {
    private val templatesByFocus: Map<OnboardingFocusArea, List<StarterHabitTemplate>> = mapOf(
        OnboardingFocusArea.BETTER_SLEEP to listOf(
            StarterHabitTemplate(
                title = R.string.onboarding_dim_lights_30_min_before,
                description = R.string.onboarding_switch_warm_lamps_so_mind,
                durationLabel = R.string.onboarding_2_min,
                focusArea = OnboardingFocusArea.BETTER_SLEEP
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_5_min_morning_daylight,
                description = R.string.onboarding_step_by_window_or_outside,
                durationLabel = R.string.onboarding_5_min,
                focusArea = OnboardingFocusArea.BETTER_SLEEP
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_2_min_bedtime_brain_dump,
                description = R.string.onboarding_jot_down_tomorrows_top_task,
                durationLabel = R.string.onboarding_2_min,
                focusArea = OnboardingFocusArea.BETTER_SLEEP
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_charge_phone_away_from_bed,
                description = R.string.onboarding_keep_late_night_scrolling_out,
                durationLabel = R.string.onboarding_1_min,
                focusArea = OnboardingFocusArea.BETTER_SLEEP
            )
        ),
        OnboardingFocusArea.CALM_MIND to listOf(
            StarterHabitTemplate(
                title = R.string.onboarding_3_slow_reset_breaths,
                description = R.string.onboarding_double_inhale_through_nose_long,
                durationLabel = R.string.onboarding_1_min,
                focusArea = OnboardingFocusArea.CALM_MIND
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_5_min_screen_free_pause,
                description = R.string.onboarding_step_away_from_notifications_let,
                durationLabel = R.string.onboarding_5_min,
                focusArea = OnboardingFocusArea.CALM_MIND
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_note_one_good_moment,
                description = R.string.onboarding_pause_each_evening_notice_one,
                durationLabel = R.string.onboarding_2_min,
                focusArea = OnboardingFocusArea.CALM_MIND
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_10_min_quiet_walk,
                description = R.string.onboarding_walk_slowly_without_rushing_clear,
                durationLabel = R.string.onboarding_10_min,
                focusArea = OnboardingFocusArea.CALM_MIND
            )
        ),
        OnboardingFocusArea.LESS_SCROLLING to listOf(
            StarterHabitTemplate(
                title = R.string.onboarding_no_feeds_first_30_min,
                description = R.string.onboarding_start_morning_own_headspace_before,
                durationLabel = R.string.onboarding_30_min,
                focusArea = OnboardingFocusArea.LESS_SCROLLING
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_pause_one_breath_before_scrolling,
                description = R.string.onboarding_take_single_slow_breath_ask,
                durationLabel = R.string.onboarding_1_min,
                focusArea = OnboardingFocusArea.LESS_SCROLLING
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_10_min_phone_free_walk,
                description = R.string.onboarding_give_mind_short_pocket_calm,
                durationLabel = R.string.onboarding_10_min,
                focusArea = OnboardingFocusArea.LESS_SCROLLING
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_evening_screen_wind_down,
                description = R.string.onboarding_put_away_endless_feeds_30,
                durationLabel = R.string.onboarding_2_min,
                focusArea = OnboardingFocusArea.LESS_SCROLLING
            )
        ),
        OnboardingFocusArea.STRENGTH_ENERGY to listOf(
            StarterHabitTemplate(
                title = R.string.onboarding_morning_glass_water,
                description = R.string.onboarding_drink_full_glass_right_after,
                durationLabel = R.string.onboarding_1_min,
                focusArea = OnboardingFocusArea.STRENGTH_ENERGY
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_10_min_daily_movement,
                description = R.string.onboarding_stretch_bodyweight_exercises_or_quick,
                durationLabel = R.string.onboarding_10_min,
                focusArea = OnboardingFocusArea.STRENGTH_ENERGY
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_15_min_outdoor_walk,
                description = R.string.onboarding_fresh_air_steady_steps_afternoon,
                durationLabel = R.string.onboarding_15_min,
                focusArea = OnboardingFocusArea.STRENGTH_ENERGY
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_protein_rich_first_meal,
                description = R.string.onboarding_fuel_steady_energy_without_mid,
                durationLabel = R.string.onboarding_5_min,
                focusArea = OnboardingFocusArea.STRENGTH_ENERGY
            )
        ),
        OnboardingFocusArea.DAILY_SELF_CARE to listOf(
            StarterHabitTemplate(
                title = R.string.onboarding_morning_cleanse_daily_spf,
                description = R.string.onboarding_gentle_rinse_moisturizer_sunscreen_under,
                durationLabel = R.string.onboarding_3_min,
                focusArea = OnboardingFocusArea.DAILY_SELF_CARE
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_evening_60_second_face_wash,
                description = R.string.onboarding_wash_off_day_gently_lock,
                durationLabel = R.string.onboarding_2_min,
                focusArea = OnboardingFocusArea.DAILY_SELF_CARE
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_lay_out_tomorrows_outfit,
                description = R.string.onboarding_take_2_minutes_tonight_calmer,
                durationLabel = R.string.onboarding_2_min,
                focusArea = OnboardingFocusArea.DAILY_SELF_CARE
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_2_min_tidy_counter_reset,
                description = R.string.onboarding_clear_sink_or_desk_so,
                durationLabel = R.string.onboarding_2_min,
                focusArea = OnboardingFocusArea.DAILY_SELF_CARE
            )
        ),
        OnboardingFocusArea.GENTLE_STRUCTURE to listOf(
            StarterHabitTemplate(
                title = R.string.onboarding_morning_glass_water,
                description = R.string.onboarding_one_effortless_win_first_5,
                durationLabel = R.string.onboarding_1_min,
                focusArea = OnboardingFocusArea.GENTLE_STRUCTURE
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_pick_todays_1_priority,
                description = R.string.onboarding_choose_one_meaningful_thing_would,
                durationLabel = R.string.onboarding_2_min,
                focusArea = OnboardingFocusArea.GENTLE_STRUCTURE
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_10_min_focus_sprint,
                description = R.string.onboarding_start_just_10_minutes_one,
                durationLabel = R.string.onboarding_10_min,
                focusArea = OnboardingFocusArea.GENTLE_STRUCTURE
            ),
            StarterHabitTemplate(
                title = R.string.onboarding_evening_check_reset,
                description = R.string.onboarding_celebrate_one_small_win_set,
                durationLabel = R.string.onboarding_3_min,
                focusArea = OnboardingFocusArea.GENTLE_STRUCTURE
            )
        )
    )

    val universalStarterHabits: List<StarterHabitTemplate> = listOf(
        StarterHabitTemplate(
            title = R.string.onboarding_morning_glass_water,
            description = R.string.onboarding_start_day_one_effortless_win,
            durationLabel = R.string.onboarding_1_min,
            focusArea = OnboardingFocusArea.GENTLE_STRUCTURE
        ),
        StarterHabitTemplate(
            title = R.string.onboarding_5_min_morning_daylight,
            description = R.string.onboarding_step_by_window_or_outside_2,
            durationLabel = R.string.onboarding_5_min,
            focusArea = OnboardingFocusArea.BETTER_SLEEP
        ),
        StarterHabitTemplate(
            title = R.string.onboarding_3_slow_reset_breaths,
            description = R.string.onboarding_double_inhale_long_gentle_exhale,
            durationLabel = R.string.onboarding_1_min,
            focusArea = OnboardingFocusArea.CALM_MIND
        ),
        StarterHabitTemplate(
            title = R.string.onboarding_10_min_movement_or_walk,
            description = R.string.onboarding_gentle_steps_or_stretching_showing,
            durationLabel = R.string.onboarding_10_min,
            focusArea = OnboardingFocusArea.STRENGTH_ENERGY
        ),
        StarterHabitTemplate(
            title = R.string.onboarding_evening_screen_wind_down,
            description = R.string.onboarding_step_away_from_bright_feeds,
            durationLabel = R.string.onboarding_2_min,
            focusArea = OnboardingFocusArea.BETTER_SLEEP
        )
    )

    fun primaryRecommendedFocus(selectedFocusAreas: List<OnboardingFocusArea>): OnboardingFocusArea =
        selectedFocusAreas.firstOrNull() ?: OnboardingFocusArea.GENTLE_STRUCTURE

    /**
     * Returns 4 tailored, low-friction starter rituals matching the user's chosen focus areas
     * (de-duplicated cleanly if two focus areas overlap).
     */
    fun recommendedStarterHabitsFor(selectedFocusAreas: List<OnboardingFocusArea>): List<StarterHabitTemplate> {
        if (selectedFocusAreas.isEmpty()) return universalStarterHabits.take(4)

        val picked = LinkedHashMap<Int, StarterHabitTemplate>()
        if (selectedFocusAreas.size == 1) {
            templatesByFocus[selectedFocusAreas.first()].orEmpty().forEach {
                picked.putIfAbsent(it.title, it)
            }
        } else {
            // Interleave top 2 tiny rituals from each selected focus so both goals are represented.
            val primary = templatesByFocus[selectedFocusAreas[0]].orEmpty()
            val secondary = templatesByFocus[selectedFocusAreas[1]].orEmpty()
            primary.take(2).forEach { picked.putIfAbsent(it.title, it) }
            secondary.take(2).forEach { picked.putIfAbsent(it.title, it) }
            (primary.drop(2) + secondary.drop(2)).forEach {
                if (picked.size < 4) picked.putIfAbsent(it.title, it)
            }
        }
        universalStarterHabits.forEach {
            if (picked.size < 4) picked.putIfAbsent(it.title, it)
        }
        return picked.values.take(4).toList()
    }

    /** Pre-selects just 2 realistic micro-habits by default to prevent Day-1 overwhelm. */
    fun defaultSelectedHabitTitles(templates: List<StarterHabitTemplate>): List<Int> =
        templates.take(2).map { it.title }
}
