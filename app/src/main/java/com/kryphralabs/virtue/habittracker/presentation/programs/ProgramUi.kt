package com.kryphralabs.virtue.habittracker.presentation.programs

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.FaceRetouchingNatural
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.ui.graphics.vector.ImageVector
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramActivityStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramProgress
import com.kryphralabs.virtue.habittracker.domain.model.program.ScheduledProgramActivity
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueColors
import java.time.LocalDate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramArtwork
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCategory
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramEquipment
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramExperience
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramTemplate
import com.kryphralabs.virtue.habittracker.domain.model.program.WorkActivityLevel
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLuxury

internal val ProgramLavender: Color
    @Composable
    @ReadOnlyComposable
    get() = VirtueLuxury.Hearth

internal val ProgramMuted: Color
    @Composable
    @ReadOnlyComposable
    get() = VirtueLuxury.StoneMuted

/**
 * Cohesive sanctuary gradient matching the hero card on Home in both Dark and Light themes.
 */
internal val ProgramCardGradient: Brush
    @Composable
    @ReadOnlyComposable
    get() = VirtueLuxury.ProgramCardGradient

internal fun ProgramCategory.displayName(): String = when (this) {
    ProgramCategory.FITNESS -> "FITNESS"
    ProgramCategory.SELF_GROOMING -> "SELF-GROOMING"
    ProgramCategory.MINDFULNESS -> "MINDFULNESS"
    ProgramCategory.PERSONAL_DEVELOPMENT -> "PERSONAL DEVELOPMENT"
}

internal fun ProgramExperience.displayName(): String = when (this) {
    ProgramExperience.BEGINNER -> "Beginner"
    ProgramExperience.SOME_EXPERIENCE -> "Some experience"
    ProgramExperience.EXPERIENCED -> "Experienced"
}

internal fun ProgramEquipment.displayName(): String = when (this) {
    ProgramEquipment.NONE -> "No equipment"
    ProgramEquipment.HOME_BASIC -> "Home equipment"
    ProgramEquipment.GYM -> "Gym"
}

internal fun WorkActivityLevel.displayName(): String = when (this) {
    WorkActivityLevel.MOSTLY_SEATED -> "Mostly seated"
    WorkActivityLevel.MIXED -> "Mixed"
    WorkActivityLevel.PHYSICALLY_ACTIVE -> "Physically active"
}


/** Maps a domain artwork identifier to a bundled Android drawable at the UI boundary. */
internal fun ProgramTemplate.artworkResource(): Int = when (artwork) {
    ProgramArtwork.FITNESS_WELLNESS -> com.kryphralabs.virtue.habittracker.R.drawable.program_fitness_wellness
    ProgramArtwork.PERSONAL_DEVELOPMENT -> com.kryphralabs.virtue.habittracker.R.drawable.program_personal_development
    ProgramArtwork.DEFAULT -> when (category) {
        ProgramCategory.FITNESS -> com.kryphralabs.virtue.habittracker.R.drawable.program_fitness_wellness
        ProgramCategory.SELF_GROOMING -> com.kryphralabs.virtue.habittracker.R.drawable.program_personal_development
        ProgramCategory.MINDFULNESS -> com.kryphralabs.virtue.habittracker.R.drawable.program_personal_development
        ProgramCategory.PERSONAL_DEVELOPMENT -> com.kryphralabs.virtue.habittracker.R.drawable.program_personal_development
    }
}

/** Calendar day of the plan, from 1 up to its length. */
internal fun ProgramProgress.currentDay(): Int =
    (LocalDate.now().toEpochDay() - enrollment.startEpochDay + 1)
        .coerceIn(1L, enrollment.durationDays.toLong())
        .toInt()

/** Today's tasks, without rest days, which carry no minutes. */
internal val ProgramProgress.todaySessions: List<ScheduledProgramActivity>
    get() = todayActivities.filter { it.estimatedMinutes > 0 }

internal val ProgramProgress.isDoneToday: Boolean
    get() = todaySessions.let { it.isNotEmpty() && it.all { s -> s.status == ProgramActivityStatus.COMPLETED } }

@get:StringRes
internal val ProgramCategory.label: Int
    get() = when (this) {
        ProgramCategory.FITNESS -> R.string.programs_category_fitness
        ProgramCategory.MINDFULNESS -> R.string.programs_category_mind
        ProgramCategory.PERSONAL_DEVELOPMENT -> R.string.programs_category_focus
        ProgramCategory.SELF_GROOMING -> R.string.programs_category_care
    }

internal fun ProgramCategory.cover(colors: VirtueColors): Brush = when (this) {
    ProgramCategory.FITNESS -> colors.fitnessGradient
    ProgramCategory.MINDFULNESS, ProgramCategory.PERSONAL_DEVELOPMENT -> colors.focusGradient
    ProgramCategory.SELF_GROOMING -> colors.careGradient
}

internal fun programIcon(templateId: String): ImageVector = when (templateId) {
    "home-strength-60" -> Icons.Outlined.FitnessCenter
    "weight-habits-90" -> Icons.Outlined.MonitorWeight
    "stamina-60" -> Icons.Outlined.Bolt
    "mindful-30" -> Icons.Outlined.Psychology
    "cbt-sleep-30" -> Icons.Outlined.Bedtime
    "gratitude-30" -> Icons.Outlined.FavoriteBorder
    "dopamine-detox-30", "personal-development-30" -> Icons.Outlined.CenterFocusStrong
    "grooming-30" -> Icons.Outlined.Spa
    "skincare-30" -> Icons.Outlined.FaceRetouchingNatural
    else -> Icons.Outlined.SelfImprovement
}
