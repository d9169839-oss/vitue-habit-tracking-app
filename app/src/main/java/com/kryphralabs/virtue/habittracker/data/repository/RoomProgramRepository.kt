package com.kryphralabs.virtue.habittracker.data.repository

import com.kryphralabs.virtue.habittracker.data.local.ProgramActivityEntity
import com.kryphralabs.virtue.habittracker.data.local.ProgramDao
import com.kryphralabs.virtue.habittracker.data.local.ProgramEnrollmentEntity
import com.kryphralabs.virtue.habittracker.data.sync.HabitSyncScheduler
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramActivityStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCategory
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramEnrollment
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramExperience
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramEquipment
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramPreferences
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramProgress
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.WorkActivityLevel
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.domain.model.program.ScheduledProgramActivity
import com.kryphralabs.virtue.habittracker.domain.repository.ProgramRepository
import com.kryphralabs.virtue.habittracker.domain.service.ProgramPersonalizationEngine
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale

@Singleton
class RoomProgramRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val dao: ProgramDao,
    private val cloud: HabitCloudDataSource,
    private val syncScheduler: HabitSyncScheduler,
    private val personalizationEngine: ProgramPersonalizationEngine
) : ProgramRepository {

    private val onboardingPrefs by lazy {
        context.getSharedPreferences("virtue_program_onboarding_prefs", Context.MODE_PRIVATE)
    }

    override fun observePrograms(): Flow<List<ProgramProgress>> = channelFlow {
        // Clear another account's local cache before exposing program data.
        runCatching { cloud.prepareLocalCacheForCurrentUser() }
        // Only block on initial cloud hydration once on a fresh device when local cache is empty;
        // returning users (even with 0 active programs) never stall waiting for network.
        if (!cloud.isInitialProgramsHydratedForCurrentUser()) {
            val hasLocalEnrollments = runCatching { dao.observeEnrollments().first().isNotEmpty() }
                .getOrDefault(false)
            if (!hasLocalEnrollments) {
                runCatching { cloud.awaitInitialProgramSnapshot() }
            }
        }
        launch {
            combine(dao.observeEnrollments(), dao.observeActivities()) { enrollments, activities ->
                val activitiesByEnrollment = activities.groupBy { it.enrollmentId }
                enrollments.map { entity ->
                    ProgramProgress(entity.toDomain(), activitiesByEnrollment[entity.id].orEmpty().map { it.toDomain() })
                }
            }.collect { send(it) }
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun startProgram(templateId: String, startEpochDay: Long, preferences: ProgramPreferences): String {
        val template = ProgramCatalog.find(templateId) ?: error("Program template not found.")
        val enrollmentId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val enrollment = ProgramEnrollmentEntity(
            id = enrollmentId,
            templateId = template.id,
            templateVersion = template.version,
            titleSnapshot = template.title,
            category = template.category.name,
            durationDays = template.durationDays,
            startEpochDay = startEpochDay,
            status = ProgramStatus.ACTIVE.name,
            availableMinutesPerDay = preferences.availableMinutesPerDay.coerceIn(5, 90),
            availableDaysPerWeek = preferences.availableDaysPerWeek.coerceIn(1, 7),
            experience = preferences.experience.name,
            workActivityLevel = preferences.workActivityLevel.name,
            equipment = preferences.equipment.name,
            isPremium = false,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        saveOnboardingCalibration(enrollmentId, preferences)
        val schedule = personalizationEngine.buildSchedule(template, enrollmentId, startEpochDay, preferences, createdAtMillis = now)
        dao.saveEnrollmentAndSchedule(enrollment, schedule.map { it.toEntity() })
        syncScheduler.enqueueSync()
        return enrollmentId
    }

    override suspend fun setActivityStatus(activityId: String, status: ProgramActivityStatus) {
        val current = dao.getActivity(activityId) ?: return
        dao.updateActivityAndQueue(current.copy(status = status.name, updatedAtMillis = System.currentTimeMillis()))
        syncScheduler.enqueueSync()
    }

    override suspend fun setEnrollmentStatus(enrollmentId: String, status: ProgramStatus) {
        val current = dao.getEnrollment(enrollmentId) ?: return
        dao.updateEnrollmentAndQueue(current.copy(status = status.name, updatedAtMillis = System.currentTimeMillis()))
        syncScheduler.enqueueSync()
    }

    override suspend fun replanProgram(enrollmentId: String, preferences: ProgramPreferences) {
        val current = dao.getEnrollment(enrollmentId) ?: error("Program not found.")
        val template = ProgramCatalog.find(current.templateId) ?: error("This program is no longer available.")
        val currentActivities = dao.getActivitiesForEnrollment(enrollmentId)
        val now = System.currentTimeMillis()
        val updatedEnrollment = current.copy(
            availableMinutesPerDay = preferences.availableMinutesPerDay.coerceIn(5, 90),
            availableDaysPerWeek = preferences.availableDaysPerWeek.coerceIn(1, 7),
            experience = preferences.experience.name,
            workActivityLevel = preferences.workActivityLevel.name,
            equipment = preferences.equipment.name,
            updatedAtMillis = now
        )
        saveOnboardingCalibration(enrollmentId, preferences)
        val regenerated = personalizationEngine.buildSchedule(
            template = template,
            enrollmentId = enrollmentId,
            startEpochDay = current.startEpochDay,
            preferences = preferences,
            createdAtMillis = now
        )
        val existingById = currentActivities.associateBy { it.id }
        val today = java.time.LocalDate.now().toEpochDay()
        val revised = regenerated.map { generated ->
            val existing = existingById[generated.id]
            if (existing != null && existing.epochDay <= today && existing.status != ProgramActivityStatus.PENDING.name) {
                existing
            } else {
                generated.toEntity()
            }
        }
        dao.replanEnrollmentAndQueue(updatedEnrollment, revised)
        syncScheduler.enqueueSync()
    }

    override suspend fun deleteEnrollment(enrollmentId: String) {
        onboardingPrefs.edit().remove("calib_$enrollmentId").apply()
        dao.deleteEnrollmentAndQueue(enrollmentId)
        syncScheduler.enqueueSync()
    }

    private fun saveOnboardingCalibration(enrollmentId: String, preferences: ProgramPreferences) {
        val serialized = listOf(
            preferences.biometrics.sex.name,
            preferences.biometrics.age.toString(),
            "%.1f".format(Locale.US, preferences.biometrics.heightCm),
            "%.1f".format(Locale.US, preferences.biometrics.weightKg),
            preferences.step1PrimaryIndex.toString(),
            preferences.step1SecondaryIndex.toString(),
            preferences.step2PrimaryIndex.toString(),
            preferences.step2SecondaryIndex.toString(),
            preferences.biometrics.occupation.name
        ).joinToString("|")
        onboardingPrefs.edit().putString("calib_$enrollmentId", serialized).apply()
    }

    private fun ProgramEnrollmentEntity.toDomain(): ProgramEnrollment {
        val calibRaw = onboardingPrefs.getString("calib_$id", null)?.split("|")
        val sex = calibRaw?.getOrNull(0)?.let {
            runCatching { com.kryphralabs.virtue.habittracker.domain.model.program.BiologicalSex.valueOf(it) }.getOrNull()
        } ?: com.kryphralabs.virtue.habittracker.domain.model.program.BiologicalSex.MALE
        val age = calibRaw?.getOrNull(1)?.toIntOrNull() ?: 25
        val heightCm = calibRaw?.getOrNull(2)?.toDoubleOrNull() ?: 178.0
        val weightKg = calibRaw?.getOrNull(3)?.toDoubleOrNull() ?: 72.0
        val step1Primary = calibRaw?.getOrNull(4)?.toIntOrNull() ?: 0
        val step1Secondary = calibRaw?.getOrNull(5)?.toIntOrNull() ?: 0
        val step2Primary = calibRaw?.getOrNull(6)?.toIntOrNull() ?: 0
        val step2Secondary = calibRaw?.getOrNull(7)?.toIntOrNull() ?: 0
        val occupation = calibRaw?.getOrNull(8)?.let {
            runCatching { com.kryphralabs.virtue.habittracker.domain.model.program.DailyOccupation.valueOf(it) }.getOrNull()
        } ?: com.kryphralabs.virtue.habittracker.domain.model.program.DailyOccupation.LIGHT

        val resolvedWork = runCatching { WorkActivityLevel.valueOf(workActivityLevel) }.getOrDefault(WorkActivityLevel.MIXED)

        return ProgramEnrollment(
            id = id,
            templateId = templateId,
            templateVersion = templateVersion,
            titleSnapshot = titleSnapshot,
            category = runCatching { ProgramCategory.valueOf(category) }.getOrDefault(ProgramCategory.FITNESS),
            durationDays = durationDays,
            startEpochDay = startEpochDay,
            status = runCatching { ProgramStatus.valueOf(status) }.getOrDefault(ProgramStatus.ACTIVE),
            preferences = ProgramPreferences(
                biometrics = com.kryphralabs.virtue.habittracker.domain.model.program.Biometrics(
                    sex = sex,
                    age = age,
                    heightCm = heightCm,
                    weightKg = weightKg,
                    occupation = occupation
                ),
                availableMinutesPerDay = availableMinutesPerDay,
                availableDaysPerWeek = availableDaysPerWeek,
                experience = runCatching { ProgramExperience.valueOf(experience) }.getOrDefault(ProgramExperience.BEGINNER),
                workActivityLevel = resolvedWork,
                equipment = runCatching { ProgramEquipment.valueOf(equipment) }.getOrDefault(ProgramEquipment.NONE),
                step1PrimaryIndex = step1Primary,
                step1SecondaryIndex = step1Secondary,
                step2PrimaryIndex = step2Primary,
                step2SecondaryIndex = step2Secondary
            ),
            isPremium = false,
            createdAtMillis = createdAtMillis,
            updatedAtMillis = updatedAtMillis
        )
    }

    private fun ProgramActivityEntity.toDomain() = ScheduledProgramActivity(
        id, enrollmentId, dayIndex, epochDay, phaseTitle, title, instructions, estimatedMinutes,
        runCatching { ProgramActivityStatus.valueOf(status) }.getOrDefault(ProgramActivityStatus.PENDING),
        updatedAtMillis
    )

    private fun ScheduledProgramActivity.toEntity() = ProgramActivityEntity(
        id, enrollmentId, dayIndex, epochDay, phaseTitle, title, instructions,
        estimatedMinutes, status.name, updatedAtMillis
    )
}
