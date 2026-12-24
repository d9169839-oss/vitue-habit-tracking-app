package com.kryphralabs.virtue.habittracker.domain.service

import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramActivityStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCategory
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramEquipment
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramPreferences
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramTemplate
import com.kryphralabs.virtue.habittracker.domain.model.program.ScheduledProgramActivity
import com.kryphralabs.virtue.habittracker.domain.model.program.WorkActivityLevel
import java.util.UUID

/** Pure deterministic schedule builder: no Android, Room, Firebase, or network dependency. */
class ProgramPersonalizationEngine {
    fun buildSchedule(
        template: ProgramTemplate,
        enrollmentId: String,
        startEpochDay: Long,
        preferences: ProgramPreferences,
        createdAtMillis: Long = 0L
    ): List<ScheduledProgramActivity> {
        val availableMinutes = preferences.availableMinutesPerDay.coerceIn(5, 90)
        // Physically demanding load caps recovery ONLY for physical fitness protocols, never for
        // daily cognitive, sleep, mindfulness, grooming, or skincare curricula.
        val requestedDays = preferences.availableDaysPerWeek.coerceIn(1, 7)
        val shouldCapPhysicalRecovery = template.category == ProgramCategory.FITNESS &&
            preferences.workActivityLevel == WorkActivityLevel.PHYSICALLY_ACTIVE
        val daysPerWeek = if (shouldCapPhysicalRecovery) {
            minOf(requestedDays, 4)
        } else {
            requestedDays
        }

        var activeSessionCounter = 0

        return (1..template.durationDays).map { day ->
            val phase = template.phases.lastOrNull { day in it.startDay..it.endDay }
                ?: template.phases.last()
            val dayOfWeek = (day - 1) % 7
            val isRestDay = dayOfWeek >= daysPerWeek
            val baseMinutes = minOf(phase.minutes, availableMinutes)
            val equipmentMismatch = template.equipment == ProgramEquipment.GYM &&
                preferences.equipment != ProgramEquipment.GYM

            val variation = if (!isRestDay && !equipmentMismatch) {
                ProgramCatalog.dailyModuleFor(template.id, activeSessionCounter++)
            } else {
                null
            }

            val title = when {
                isRestDay -> "Rest and reset"
                equipmentMismatch -> "Choose a no-equipment alternative"
                variation != null -> "${phase.activityTitle} • ${variation.titleSuffix}"
                else -> phase.activityTitle
            }
            val instructions = when {
                isRestDay -> "A planned easier day. Rest, stretch gently if comfortable, or simply resume tomorrow."
                equipmentMismatch -> "This template expects gym equipment. For now, choose comfortable walking or mobility instead; do not attempt unfamiliar weighted movements."
                variation != null -> "${variation.focusNote} ${phase.instructions}"
                else -> phase.instructions
            }
            ScheduledProgramActivity(
                id = UUID.nameUUIDFromBytes("$enrollmentId:$day".toByteArray()).toString(),
                enrollmentId = enrollmentId,
                dayIndex = day,
                epochDay = startEpochDay + day - 1L,
                phaseTitle = phase.title,
                title = title,
                instructions = instructions,
                estimatedMinutes = if (isRestDay) 0 else baseMinutes,
                status = ProgramActivityStatus.PENDING,
                updatedAtMillis = createdAtMillis
            )
        }
    }
}
