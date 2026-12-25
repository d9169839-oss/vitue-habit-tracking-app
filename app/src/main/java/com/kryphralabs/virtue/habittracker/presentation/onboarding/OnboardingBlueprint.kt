package com.kryphralabs.virtue.habittracker.presentation.onboarding

import androidx.annotation.StringRes
import com.kryphralabs.virtue.habittracker.R

/** A ready-made habit in the quick guide. */
data class StarterHabitTemplate(
    @param:StringRes val title: Int,
    @param:StringRes val description: Int,
    @param:StringRes val durationLabel: Int
)

object OnboardingRecommendations {
    val universalStarterHabits: List<StarterHabitTemplate> = listOf(
        StarterHabitTemplate(
            title = R.string.onboarding_morning_glass_water,
            description = R.string.onboarding_start_day_one_effortless_win,
            durationLabel = R.string.onboarding_1_min
        ),
        StarterHabitTemplate(
            title = R.string.onboarding_5_min_morning_daylight,
            description = R.string.onboarding_step_by_window_or_outside_2,
            durationLabel = R.string.onboarding_5_min
        ),
        StarterHabitTemplate(
            title = R.string.onboarding_3_slow_reset_breaths,
            description = R.string.onboarding_double_inhale_long_gentle_exhale,
            durationLabel = R.string.onboarding_1_min
        ),
        StarterHabitTemplate(
            title = R.string.onboarding_10_min_movement_or_walk,
            description = R.string.onboarding_gentle_steps_or_stretching_showing,
            durationLabel = R.string.onboarding_10_min
        ),
        StarterHabitTemplate(
            title = R.string.onboarding_evening_screen_wind_down,
            description = R.string.onboarding_step_away_from_bright_feeds,
            durationLabel = R.string.onboarding_2_min
        )
    )
}
