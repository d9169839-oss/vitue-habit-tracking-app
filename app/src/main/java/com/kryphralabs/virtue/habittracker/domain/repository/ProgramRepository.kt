package com.kryphralabs.virtue.habittracker.domain.repository

import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramEnrollment
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramProgress
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramPreferences
import kotlinx.coroutines.flow.Flow

interface ProgramRepository {
    fun observePrograms(): Flow<List<ProgramProgress>>
    suspend fun startProgram(templateId: String, startEpochDay: Long, preferences: ProgramPreferences): String
    suspend fun setActivityStatus(activityId: String, status: com.kryphralabs.virtue.habittracker.domain.model.program.ProgramActivityStatus)
    suspend fun setEnrollmentStatus(enrollmentId: String, status: ProgramStatus)
    suspend fun replanProgram(enrollmentId: String, preferences: ProgramPreferences)
    suspend fun deleteEnrollment(enrollmentId: String)
}
