package com.kryphralabs.virtue.habittracker.presentation.onboarding

/**
 * Human-centered focus areas presented during first-install onboarding so Virtue shapes
 * starter rituals and plan recommendations around what actually feels heavy for the user.
 */
enum class OnboardingFocusArea(
    val id: String,
    val title: String,
    val subtitle: String,
    val tagLabel: String,
    val recommendedProgramId: String,
    val recommendedProgramTitle: String,
    val recommendedProgramMeta: String,
    val reassuranceCopy: String
) {
    BETTER_SLEEP(
        id = "better_sleep",
        title = "Better Sleep",
        subtitle = "Quiet a racing mind & wake up feeling rested",
        tagLabel = "SLEEP",
        recommendedProgramId = "cbt-sleep-30",
        recommendedProgramTitle = "Deep Sleep & Circadian Reset",
        recommendedProgramMeta = "30-day calm wind-down · 10 min/evening",
        reassuranceCopy = "Racing thoughts at night are exhausting. Gentle evening cues work far better than trying to force sleep."
    ),
    CALM_MIND(
        id = "calm_mind",
        title = "Calm Overthinking",
        subtitle = "Ease daily stress & nervous system tension",
        tagLabel = "CALM",
        recommendedProgramId = "mindful-30",
        recommendedProgramTitle = "Calm & Nervous System Reset",
        recommendedProgramMeta = "30-day breathing & grounding · 8 min/day",
        reassuranceCopy = "When stress runs high, rigid checklists only add pressure. We'll keep your daily steps light and forgiving."
    ),
    LESS_SCROLLING(
        id = "less_scrolling",
        title = "Less Phone Scrolling",
        subtitle = "Break mindless feeds & reclaim quiet focus",
        tagLabel = "FOCUS",
        recommendedProgramId = "dopamine-detox-30",
        recommendedProgramTitle = "Dopamine Reset & Focus",
        recommendedProgramMeta = "30-day mindful focus · 10–15 min/day",
        reassuranceCopy = "Social feeds are engineered to keep you scrolling. Gentle friction beats harsh restriction every time."
    ),
    STRENGTH_ENERGY(
        id = "strength_energy",
        title = "Strength & Energy",
        subtitle = "Move your body consistently without burnout",
        tagLabel = "ENERGY",
        recommendedProgramId = "home-strength-60",
        recommendedProgramTitle = "Build Lean Muscle",
        recommendedProgramMeta = "60-day home or gym plan · 25–30 min",
        reassuranceCopy = "Consistency always beats intensity. Even 10 minutes on a low-energy day keeps your momentum alive."
    ),
    DAILY_SELF_CARE(
        id = "daily_self_care",
        title = "Daily Self-Care",
        subtitle = "Simple skincare & grooming on autopilot",
        tagLabel = "SELF-CARE",
        recommendedProgramId = "skincare-30",
        recommendedProgramTitle = "Simple Skincare Consistency",
        recommendedProgramMeta = "30-day gentle AM/PM ritual · 5 min/day",
        reassuranceCopy = "Caring for yourself shouldn't take an hour. Three calm minutes morning and night is more than enough."
    ),
    GENTLE_STRUCTURE(
        id = "gentle_structure",
        title = "Gentle Structure",
        subtitle = "Keep small promises & rebuild self-trust",
        tagLabel = "RHYTHM",
        recommendedProgramId = "personal-development-30",
        recommendedProgramTitle = "Personal Development",
        recommendedProgramMeta = "30-day tiny wins & clarity · 10 min/day",
        reassuranceCopy = "You don't need a 5 AM overhaul. Keeping two small promises a day quietly rebuilds trust in yourself."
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
    val title: String,
    val subtitle: String,
    val remindersEnabled: Boolean,
    val dailyMotivationEnabled: Boolean,
    val primaryHour: Int,
    val primaryMinute: Int
) {
    MORNING_AND_EVENING(
        id = "morning_evening",
        title = "Morning & Evening",
        subtitle = "Gentle kickoff at 9:00 AM + evening check-in at 8:00 PM",
        remindersEnabled = true,
        dailyMotivationEnabled = true,
        primaryHour = 20,
        primaryMinute = 0
    ),
    MORNING_ONLY(
        id = "morning_only",
        title = "Morning Only",
        subtitle = "One calm reminder at 8:30 AM to set your intention",
        remindersEnabled = true,
        dailyMotivationEnabled = false,
        primaryHour = 8,
        primaryMinute = 30
    ),
    EVENING_ONLY(
        id = "evening_only",
        title = "Evening Only",
        subtitle = "One gentle check-in at 8:00 PM before winding down",
        remindersEnabled = true,
        dailyMotivationEnabled = false,
        primaryHour = 20,
        primaryMinute = 0
    ),
    QUIET_MODE(
        id = "quiet_mode",
        title = "No Reminders for Now",
        subtitle = "Keep notifications quiet — I'll open Virtue at my own pace",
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
    val title: String,
    val description: String,
    val tag: String,
    val durationLabel: String = "5 min",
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
                title = "Dim Lights 30 Min Before Bed",
                description = "Switch to warm lamps so your mind knows it's safe to unwind",
                tag = "EVENING",
                durationLabel = "2 min",
                focusArea = OnboardingFocusArea.BETTER_SLEEP
            ),
            StarterHabitTemplate(
                title = "5-Min Morning Daylight",
                description = "Step by a window or outside shortly after waking to steady your sleep clock",
                tag = "MORNING",
                durationLabel = "5 min",
                focusArea = OnboardingFocusArea.BETTER_SLEEP
            ),
            StarterHabitTemplate(
                title = "2-Min Bedtime Brain Dump",
                description = "Jot down tomorrow's top task so you stop rehearsing it on the pillow",
                tag = "SLEEP",
                durationLabel = "2 min",
                focusArea = OnboardingFocusArea.BETTER_SLEEP
            ),
            StarterHabitTemplate(
                title = "Charge Phone Away From Bed",
                description = "Keep late-night scrolling out of arm's reach while you rest",
                tag = "EVENING",
                durationLabel = "1 min",
                focusArea = OnboardingFocusArea.BETTER_SLEEP
            )
        ),
        OnboardingFocusArea.CALM_MIND to listOf(
            StarterHabitTemplate(
                title = "3 Slow Reset Breaths",
                description = "Double inhale through the nose, long gentle exhale to release tension",
                tag = "CALM",
                durationLabel = "1 min",
                focusArea = OnboardingFocusArea.CALM_MIND
            ),
            StarterHabitTemplate(
                title = "5-Min Screen-Free Pause",
                description = "Step away from notifications and let your nervous system exhale",
                tag = "MIDDAY",
                durationLabel = "5 min",
                focusArea = OnboardingFocusArea.CALM_MIND
            ),
            StarterHabitTemplate(
                title = "Note One Good Moment",
                description = "Pause each evening to notice one specific thing that went well today",
                tag = "EVENING",
                durationLabel = "2 min",
                focusArea = OnboardingFocusArea.CALM_MIND
            ),
            StarterHabitTemplate(
                title = "10-Min Quiet Walk",
                description = "Walk slowly without rushing to clear racing thoughts",
                tag = "GROUNDING",
                durationLabel = "10 min",
                focusArea = OnboardingFocusArea.CALM_MIND
            )
        ),
        OnboardingFocusArea.LESS_SCROLLING to listOf(
            StarterHabitTemplate(
                title = "No Feeds First 30 Min",
                description = "Start your morning in your own headspace before checking social apps",
                tag = "MORNING",
                durationLabel = "30 min",
                focusArea = OnboardingFocusArea.LESS_SCROLLING
            ),
            StarterHabitTemplate(
                title = "Pause One Breath Before Scrolling",
                description = "Take a single slow breath and ask what you actually need right now",
                tag = "MINDFUL",
                durationLabel = "1 min",
                focusArea = OnboardingFocusArea.LESS_SCROLLING
            ),
            StarterHabitTemplate(
                title = "10-Min Phone-Free Walk",
                description = "Give your mind a short pocket of calm without podcasts or feeds",
                tag = "RESET",
                durationLabel = "10 min",
                focusArea = OnboardingFocusArea.LESS_SCROLLING
            ),
            StarterHabitTemplate(
                title = "Evening Screen Wind-Down",
                description = "Put away endless feeds 30 minutes before bed",
                tag = "EVENING",
                durationLabel = "2 min",
                focusArea = OnboardingFocusArea.LESS_SCROLLING
            )
        ),
        OnboardingFocusArea.STRENGTH_ENERGY to listOf(
            StarterHabitTemplate(
                title = "Morning Glass of Water",
                description = "Drink a full glass right after waking before coffee or screens",
                tag = "MORNING",
                durationLabel = "1 min",
                focusArea = OnboardingFocusArea.STRENGTH_ENERGY
            ),
            StarterHabitTemplate(
                title = "10-Min Daily Movement",
                description = "Stretch, bodyweight exercises, or a quick warm-up — small counts",
                tag = "MOVEMENT",
                durationLabel = "10 min",
                focusArea = OnboardingFocusArea.STRENGTH_ENERGY
            ),
            StarterHabitTemplate(
                title = "15-Min Outdoor Walk",
                description = "Fresh air and steady steps for afternoon energy and clarity",
                tag = "ENERGY",
                durationLabel = "15 min",
                focusArea = OnboardingFocusArea.STRENGTH_ENERGY
            ),
            StarterHabitTemplate(
                title = "Protein-Rich First Meal",
                description = "Fuel steady energy without the mid-morning crash",
                tag = "NUTRITION",
                durationLabel = "5 min",
                focusArea = OnboardingFocusArea.STRENGTH_ENERGY
            )
        ),
        OnboardingFocusArea.DAILY_SELF_CARE to listOf(
            StarterHabitTemplate(
                title = "Morning Cleanse & Daily SPF",
                description = "Gentle rinse, moisturizer, and sunscreen in under 3 minutes",
                tag = "MORNING",
                durationLabel = "3 min",
                focusArea = OnboardingFocusArea.DAILY_SELF_CARE
            ),
            StarterHabitTemplate(
                title = "Evening 60-Second Face Wash",
                description = "Wash off the day gently and lock in hydration before sleep",
                tag = "EVENING",
                durationLabel = "2 min",
                focusArea = OnboardingFocusArea.DAILY_SELF_CARE
            ),
            StarterHabitTemplate(
                title = "Lay Out Tomorrow's Outfit",
                description = "Take 2 minutes tonight for a calmer, smoother morning",
                tag = "PREP",
                durationLabel = "2 min",
                focusArea = OnboardingFocusArea.DAILY_SELF_CARE
            ),
            StarterHabitTemplate(
                title = "2-Min Tidy Counter Reset",
                description = "Clear your sink or desk so tomorrow starts calm",
                tag = "SPACE",
                durationLabel = "2 min",
                focusArea = OnboardingFocusArea.DAILY_SELF_CARE
            )
        ),
        OnboardingFocusArea.GENTLE_STRUCTURE to listOf(
            StarterHabitTemplate(
                title = "Morning Glass of Water",
                description = "One effortless win in the first 5 minutes after waking",
                tag = "MORNING",
                durationLabel = "1 min",
                focusArea = OnboardingFocusArea.GENTLE_STRUCTURE
            ),
            StarterHabitTemplate(
                title = "Pick Today's #1 Priority",
                description = "Choose one meaningful thing that would make today feel complete",
                tag = "CLARITY",
                durationLabel = "2 min",
                focusArea = OnboardingFocusArea.GENTLE_STRUCTURE
            ),
            StarterHabitTemplate(
                title = "10-Min Focus Sprint",
                description = "Start just 10 minutes on one task with zero pressure to be perfect",
                tag = "FOCUS",
                durationLabel = "10 min",
                focusArea = OnboardingFocusArea.GENTLE_STRUCTURE
            ),
            StarterHabitTemplate(
                title = "Evening Check-In & Reset",
                description = "Celebrate one small win and set aside unfinished worries for tomorrow",
                tag = "EVENING",
                durationLabel = "3 min",
                focusArea = OnboardingFocusArea.GENTLE_STRUCTURE
            )
        )
    )

    val universalStarterHabits: List<StarterHabitTemplate> = listOf(
        StarterHabitTemplate(
            title = "Morning Glass of Water",
            description = "Start your day with one effortless win right after waking",
            tag = "MORNING",
            durationLabel = "1 min",
            focusArea = OnboardingFocusArea.GENTLE_STRUCTURE
        ),
        StarterHabitTemplate(
            title = "5-Min Morning Daylight",
            description = "Step by a window or outside for natural light and steadier energy",
            tag = "ENERGY",
            durationLabel = "5 min",
            focusArea = OnboardingFocusArea.BETTER_SLEEP
        ),
        StarterHabitTemplate(
            title = "3 Slow Reset Breaths",
            description = "Double inhale, long gentle exhale whenever tension creeps in",
            tag = "CALM",
            durationLabel = "1 min",
            focusArea = OnboardingFocusArea.CALM_MIND
        ),
        StarterHabitTemplate(
            title = "10-Min Movement or Walk",
            description = "Gentle steps or stretching — showing up always counts",
            tag = "BODY",
            durationLabel = "10 min",
            focusArea = OnboardingFocusArea.STRENGTH_ENERGY
        ),
        StarterHabitTemplate(
            title = "Evening Screen Wind-Down",
            description = "Step away from bright feeds 30 minutes before bed",
            tag = "SLEEP",
            durationLabel = "2 min",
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

        val picked = LinkedHashMap<String, StarterHabitTemplate>()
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
    fun defaultSelectedHabitTitles(templates: List<StarterHabitTemplate>): List<String> =
        templates.take(2).map { it.title }
}
