package com.kryphralabs.virtue.habittracker.domain.usecase.program

import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramPreferences
import com.kryphralabs.virtue.habittracker.domain.repository.ProgramRepository
import javax.inject.Inject

class StartProgramUseCase @Inject constructor(
    private val repository: ProgramRepository
) {
    suspend operator fun invoke(templateId: String, startEpochDay: Long, preferences: ProgramPreferences): String {
        val template = ProgramCatalog.find(templateId) ?: error("This program is not available.")
        return repository.startProgram(templateId, startEpochDay, preferences)
    }
}
