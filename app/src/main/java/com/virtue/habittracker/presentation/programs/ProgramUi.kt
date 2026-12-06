package com.virtue.habittracker.presentation.programs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.virtue.habittracker.domain.model.program.ProgramArtwork
import com.virtue.habittracker.domain.model.program.ProgramCategory
import com.virtue.habittracker.domain.model.program.ProgramEquipment
import com.virtue.habittracker.domain.model.program.ProgramExperience
import com.virtue.habittracker.domain.model.program.ProgramTemplate
import com.virtue.habittracker.domain.model.program.WorkActivityLevel
import com.virtue.habittracker.presentation.theme.VirtueLuxury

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
    ProgramArtwork.FITNESS_WELLNESS -> com.virtue.habittracker.R.drawable.program_fitness_wellness
    ProgramArtwork.PERSONAL_DEVELOPMENT -> com.virtue.habittracker.R.drawable.program_personal_development
    ProgramArtwork.DEFAULT -> when (category) {
        ProgramCategory.FITNESS -> com.virtue.habittracker.R.drawable.program_fitness_wellness
        ProgramCategory.SELF_GROOMING -> com.virtue.habittracker.R.drawable.program_personal_development
        ProgramCategory.MINDFULNESS -> com.virtue.habittracker.R.drawable.program_personal_development
        ProgramCategory.PERSONAL_DEVELOPMENT -> com.virtue.habittracker.R.drawable.program_personal_development
    }
}
