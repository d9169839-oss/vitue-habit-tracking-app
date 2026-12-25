package com.kryphralabs.virtue.habittracker.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.kryphralabs.virtue.habittracker.BuildConfig
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import com.kryphralabs.virtue.habittracker.data.local.HabitDao
import com.kryphralabs.virtue.habittracker.data.local.HabitCheckInEntity
import com.kryphralabs.virtue.habittracker.data.local.HabitEntity
import com.kryphralabs.virtue.habittracker.data.local.SyncOperationEntity
import com.kryphralabs.virtue.habittracker.data.local.ProgramDao
import com.kryphralabs.virtue.habittracker.data.local.ProgramEnrollmentEntity
import com.kryphralabs.virtue.habittracker.data.local.ProgramActivityEntity
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramActivityStatus
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramEquipment
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramExperience
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramPreferences
import com.kryphralabs.virtue.habittracker.domain.model.program.WorkActivityLevel
import com.kryphralabs.virtue.habittracker.domain.service.ProgramPersonalizationEngine
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlockPreferences
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingPreferences
import com.kryphralabs.virtue.habittracker.widget.VirtueSanctuaryWidgetProvider
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Cloud boundary for Virtue's local-first sync.
 *
 * Normal habit actions never call Firestore. Room mutations and outbox entries commit first;
 * WorkManager later uploads only queued entities. Initial snapshots hydrate Room before the first
 * signed-in Home/History emission; listeners then merge live changes, with incremental WorkManager
 * pulls retained as the offline/process-death recovery path.
 */
@Singleton
class HabitCloudDataSource @Inject constructor(
    @param:dagger.hilt.android.qualifiers.ApplicationContext private val context: Context,
    private val auth: FirebaseAuth,
    private val firestoreLazy: dagger.Lazy<FirebaseFirestore>,
    private val dao: HabitDao,
    private val programDao: ProgramDao
) {
    private val firestore: FirebaseFirestore
        get() = firestoreLazy.get()
    private val personalizationEngine = ProgramPersonalizationEngine()
    private fun userIdOrNull(): String? = auth.currentUser?.uid

    private val _initialRealtimeSnapshotReady = MutableStateFlow(false)
    private var initialHabitsSnapshotReady = false
    private var initialCheckInsSnapshotReady = false
    private val _initialProgramSnapshotReady = MutableStateFlow(false)
    private var initialProgramEnrollmentsSnapshotReady = false
    private var initialProgramActivitiesSnapshotReady = false

    fun isInitialHabitsHydratedForCurrentUser(): Boolean {
        val uid = auth.currentUser?.uid ?: return true
        return syncPreferences(uid).getBoolean(KEY_INITIAL_HABITS_HYDRATED, false) ||
            syncPreferences(uid).getLong("lastSuccessfulPullMillis", 0L) > 0L
    }

    fun isInitialProgramsHydratedForCurrentUser(): Boolean {
        val uid = auth.currentUser?.uid ?: return true
        return syncPreferences(uid).getBoolean(KEY_INITIAL_PROGRAMS_HYDRATED, false) ||
            syncPreferences(uid).getLong("lastSuccessfulPullMillis", 0L) > 0L
    }

    /**
     * Wait until the first authoritative Firestore snapshot for both habit collections has been
     * merged into Room on a fresh device. Once hydrated once for this UID, subsequent launches
     * never stall waiting for network even if the user has 0 habits.
     */
    suspend fun awaitInitialRealtimeSnapshot() {
        val expectedUid = auth.currentUser?.uid ?: return
        if (isInitialHabitsHydratedForCurrentUser()) return
        if (!hasValidatedInternet()) return
        // Ensure realtime listeners are attached even if background startup hasn't reached them yet.
        startRealtimeSync()
        // A bounded fallback prevents a stalled network/listener from holding skeletons indefinitely.
        withTimeoutOrNull(INITIAL_REALTIME_SYNC_TIMEOUT_MILLIS) {
            _initialRealtimeSnapshotReady.first {
                auth.currentUser?.uid != expectedUid || it
            }
        }
    }

    /** Programs are also hydrated once on a fresh device before exposing an empty catalogue state. */
    suspend fun awaitInitialProgramSnapshot() {
        val expectedUid = auth.currentUser?.uid ?: return
        if (isInitialProgramsHydratedForCurrentUser()) return
        if (!hasValidatedInternet()) return
        startRealtimeSync()
        withTimeoutOrNull(INITIAL_REALTIME_SYNC_TIMEOUT_MILLIS) {
            _initialProgramSnapshotReady.first {
                auth.currentUser?.uid != expectedUid || it
            }
        }
    }

    private fun hasValidatedInternet(): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    @Synchronized
    private fun resetInitialSnapshotState(uid: String?) {
        initialHabitsSnapshotReady = false
        initialCheckInsSnapshotReady = false
        initialProgramEnrollmentsSnapshotReady = false
        initialProgramActivitiesSnapshotReady = false
        _initialRealtimeSnapshotReady.value = uid == null
        _initialProgramSnapshotReady.value = uid == null
    }

    @Synchronized
    private fun markInitialSnapshotReady(uid: String, collection: String) {
        if (auth.currentUser?.uid != uid) return
        if (collection == HABITS_COLLECTION) initialHabitsSnapshotReady = true
        if (collection == CHECK_INS_COLLECTION) initialCheckInsSnapshotReady = true
        if (initialHabitsSnapshotReady && initialCheckInsSnapshotReady) {
            syncPreferences(uid).edit().putBoolean(KEY_INITIAL_HABITS_HYDRATED, true).apply()
            _initialRealtimeSnapshotReady.value = true
        }
    }

    @Synchronized
    private fun markInitialProgramSnapshotReady(uid: String, collection: String) {
        if (auth.currentUser?.uid != uid) return
        if (collection == PROGRAM_ENROLLMENTS_COLLECTION) initialProgramEnrollmentsSnapshotReady = true
        if (collection == PROGRAM_ACTIVITIES_COLLECTION) initialProgramActivitiesSnapshotReady = true
        if (initialProgramEnrollmentsSnapshotReady && initialProgramActivitiesSnapshotReady) {
            syncPreferences(uid).edit().putBoolean(KEY_INITIAL_PROGRAMS_HYDRATED, true).apply()
            _initialProgramSnapshotReady.value = true
        }
    }
    private fun userDocument(uid: String) = firestore.collection("users").document(uid)
    private fun syncPreferences(uid: String) =
        context.getSharedPreferences("habit_sync_state_$uid", Context.MODE_PRIVATE)

    private suspend fun clearLocalTables() {
        dao.deleteAllSyncOperations()
        dao.deleteAllCheckIns()
        dao.deleteAllHabits()
        programDao.deleteAllActivities()
        programDao.deleteAllEnrollments()
    }

    private suspend fun ensureLocalOwner(uid: String) {
        if (lastVerifiedOwnerUid == uid) return
        val preferences = context.getSharedPreferences(CACHE_OWNER_PREFS, Context.MODE_PRIVATE)
        val previousUid = preferences.getString("uid", null)
        if (previousUid != null && previousUid != uid) {
            // Never expose one account's cache, biometrics, time blocks, or queued operations to another account.
            clearLocalTables()
            clearOnDeviceBiometricPrefs()
            HabitTimeBlockPreferences.clear(context)
            syncPreferences(previousUid).edit().clear().apply()
        }
        preferences.edit().putString("uid", uid).apply()
        lastVerifiedOwnerUid = uid
    }

    suspend fun pendingSyncCount(): Int = dao.getPendingSyncCount()

    /**
     * Flush any pending offline changes while the user is still authenticated, then clear
     * the local cache, sync cursor, and on-device biometric calibration so shared devices
     * never retain the previous account's data or skip initial pulls on re-login.
     *
     * Unless [forceDiscardUnsynced] is true, aborts with [UnsyncedChangesException] if pending
     * local edits exist while offline or if cloud upload fails, preserving all local data.
     */
    suspend fun flushAndClearLocalCacheForSignOut(forceDiscardUnsynced: Boolean = false) {
        val uid = userIdOrNull()
        val pendingBeforeFlush = dao.getPendingSyncCount()
        if (uid != null && pendingBeforeFlush > 0) {
            if (!hasValidatedInternet()) {
                if (!forceDiscardUnsynced) {
                    throw com.kryphralabs.virtue.habittracker.domain.repository.UnsyncedChangesException(
                        pendingCount = pendingBeforeFlush,
                        isOffline = true
                    )
                }
            } else {
                val flushError = runCatching {
                    syncPendingChanges()
                    syncProfileIfPending()
                }.exceptionOrNull()
                if (flushError != null && !forceDiscardUnsynced) {
                    val remaining = dao.getPendingSyncCount().coerceAtLeast(1)
                    throw com.kryphralabs.virtue.habittracker.domain.repository.UnsyncedChangesException(
                        pendingCount = remaining,
                        isOffline = false,
                        cause = flushError
                    )
                }
            }
        } else if (uid != null && hasValidatedInternet()) {
            runCatching { syncProfileIfPending() }
        }
        removeRealtimeRegistrations()
        lastVerifiedOwnerUid = null
        clearLocalTables()
        clearOnDeviceBiometricPrefs()
        HabitTimeBlockPreferences.clear(context)
        context.getSharedPreferences(CACHE_OWNER_PREFS, Context.MODE_PRIVATE)
            .edit().remove("uid").apply()
        if (uid != null) {
            syncPreferences(uid).edit().clear().apply()
        }
        runCatching { VirtueSanctuaryWidgetProvider.requestRefresh(context) }
    }

    /**
     * Permanently deletes all cloud documents under `users/{uid}` in Firestore before
     * the Firebase Auth user is deleted.
     */
    suspend fun deleteRemoteUserData() {
        val uid = userIdOrNull() ?: return
        removeRealtimeRegistrations()
        val userRef = userDocument(uid)
        val subcollections = listOf(
            HABITS_COLLECTION,
            CHECK_INS_COLLECTION,
            PROGRAM_ENROLLMENTS_COLLECTION,
            PROGRAM_ACTIVITIES_COLLECTION,
            "dailySummaries"
        )
        for (collection in subcollections) {
            val snapshot = userRef.collection(collection).get().await()
            snapshot.documents.chunked(350).forEach { chunk ->
                val batch = firestore.batch()
                chunk.forEach { doc -> batch.delete(doc.reference) }
                batch.commit().await()
            }
        }
        userRef.delete().await()
    }

    /**
     * Clears all local Room tables and every local preference store (biometrics, sync cursors,
     * time-block mappings, onboarding flags, reminder settings, and notification permission flags)
     * after account deletion.
     */
    suspend fun clearAllLocalUserData(uid: String?) {
        removeRealtimeRegistrations()
        lastVerifiedOwnerUid = null
        clearLocalTables()
        HabitTimeBlockPreferences.clear(context)
        OnboardingPreferences.clearMemoryCache()
        val prefsToWipe = buildList {
            add(CACHE_OWNER_PREFS)
            add(PROGRAM_ONBOARDING_PREFS)
            add(USER_ONBOARDING_PREFS)
            add(HABIT_REMINDER_PREFS)
            add(NOTIFICATION_PERMISSION_PREFS)
            if (uid != null) add("habit_sync_state_$uid")
        }
        prefsToWipe.forEach { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().apply()
        }
        runCatching { VirtueSanctuaryWidgetProvider.requestRefresh(context) }
    }

    private fun clearOnDeviceBiometricPrefs() {
        context.getSharedPreferences(PROGRAM_ONBOARDING_PREFS, Context.MODE_PRIVATE)
            .edit().clear().apply()
    }

    /** Clear a previous account's local cache before exposing data; this method is local-only. */
    suspend fun prepareLocalCacheForCurrentUser() {
        val uid = userIdOrNull() ?: return
        ensureLocalOwner(uid)
    }

    /**
     * Authentication must not wait for Firestore. Prepare the local owner and mark the profile
     * for background refresh; WorkManager will perform the network work when connectivity exists.
     */
    suspend fun prepareForCurrentUser() {
        val uid = userIdOrNull() ?: return
        ensureLocalOwner(uid)
        syncPreferences(uid).edit().putBoolean("profileSyncPending", true).apply()
    }

    suspend fun syncProfileIfPending() {
        val uid = userIdOrNull() ?: return
        val preferences = syncPreferences(uid)
        if (!preferences.getBoolean("profileSyncPending", false)) return
        syncProfile()
        preferences.edit().putBoolean("profileSyncPending", false).apply()
    }

    /** Profile metadata is intentionally independent from habit writes. */
    suspend fun syncProfile() {
        val user = auth.currentUser ?: return
        val ref = userDocument(user.uid)
        val existing = ref.get().await()
        val now = System.currentTimeMillis()
        val safePhotoUrl = user.photoUrl?.toString()
            ?.takeIf { it.startsWith("https://") && it.length <= 1024 }
        val profile = mapOf(
            "uid" to user.uid,
            "name" to (user.displayName?.takeIf(String::isNotBlank)
                ?: user.email?.substringBefore("@").orEmpty()).take(120),
            "email" to (user.email ?: "").take(254),
            "photoUrl" to safePhotoUrl,
            "createdAtMillis" to (existing.getLong("createdAtMillis") ?: now),
            "updatedAtMillis" to now
        )
        ref.set(profile, SetOptions.merge()).await()
    }

    private data class PendingCloudWrite(
        val ref: DocumentReference,
        val payload: Map<String, Any?>
    )

    private fun isPermanentFirestoreRejection(error: Throwable): Boolean {
        val firestoreError = error as? FirebaseFirestoreException ?: return false
        return when (firestoreError.code) {
            FirebaseFirestoreException.Code.INVALID_ARGUMENT,
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            FirebaseFirestoreException.Code.FAILED_PRECONDITION,
            FirebaseFirestoreException.Code.OUT_OF_RANGE,
            FirebaseFirestoreException.Code.DATA_LOSS -> true
            else -> false
        }
    }

    private suspend fun buildCloudWrite(
        userRef: DocumentReference,
        operation: SyncOperationEntity
    ): PendingCloudWrite? = when (operation.entityType) {
        "HABIT" -> {
            val habit = dao.getHabitById(operation.entityId)
            if (habit == null) null else PendingCloudWrite(
                ref = userRef.collection("habits").document(habit.id),
                payload = mapOf(
                    "id" to habit.id,
                    "title" to habit.title,
                    "description" to habit.description,
                    "createdEpochDay" to habit.createdEpochDay,
                    "inactiveFromEpochDay" to habit.inactiveFromEpochDay,
                    "updatedAtMillis" to System.currentTimeMillis()
                )
            )
        }
        "PROGRAM_ENROLLMENT" -> {
            val ref = userRef.collection("programEnrollments").document(operation.entityId)
            val enrollment = programDao.getEnrollment(operation.entityId)
            val payload = if (operation.operationType == "DELETE" || enrollment == null) {
                mapOf(
                    "id" to operation.entityId,
                    "deleted" to true,
                    "updatedAtMillis" to System.currentTimeMillis()
                )
            } else {
                mapOf(
                    "id" to enrollment.id,
                    "templateId" to enrollment.templateId,
                    "templateVersion" to enrollment.templateVersion,
                    "titleSnapshot" to enrollment.titleSnapshot,
                    "category" to enrollment.category,
                    "durationDays" to enrollment.durationDays,
                    "startEpochDay" to enrollment.startEpochDay,
                    "status" to enrollment.status,
                    "availableMinutesPerDay" to enrollment.availableMinutesPerDay,
                    "availableDaysPerWeek" to enrollment.availableDaysPerWeek,
                    "experience" to enrollment.experience,
                    "workActivityLevel" to enrollment.workActivityLevel,
                    "equipment" to enrollment.equipment,
                    "isPremium" to enrollment.isPremium,
                    "createdAtMillis" to enrollment.createdAtMillis,
                    "updatedAtMillis" to maxOf(enrollment.updatedAtMillis, System.currentTimeMillis()),
                    "deleted" to false
                )
            }
            PendingCloudWrite(ref = ref, payload = payload)
        }
        "PROGRAM_ACTIVITY" -> {
            val ref = userRef.collection("programActivities").document(operation.entityId)
            val activity = programDao.getActivity(operation.entityId)
            if (operation.operationType == "DELETE" || activity == null) {
                PendingCloudWrite(
                    ref = ref,
                    payload = mapOf(
                        "id" to operation.entityId,
                        "deleted" to true,
                        "updatedAtMillis" to System.currentTimeMillis()
                    )
                )
            } else if (activity.status != ProgramActivityStatus.PENDING.name) {
                // Never upload generated PENDING days to Firestore; only sync
                // user progress (COMPLETED or SKIPPED).
                PendingCloudWrite(
                    ref = ref,
                    payload = mapOf(
                        "id" to activity.id,
                        "enrollmentId" to activity.enrollmentId,
                        "dayIndex" to activity.dayIndex,
                        "epochDay" to activity.epochDay,
                        "phaseTitle" to activity.phaseTitle,
                        "title" to activity.title,
                        "instructions" to activity.instructions,
                        "estimatedMinutes" to activity.estimatedMinutes,
                        "status" to activity.status,
                        "updatedAtMillis" to maxOf(activity.updatedAtMillis, System.currentTimeMillis()),
                        "deleted" to false
                    )
                )
            } else {
                null
            }
        }
        "CHECK_IN" -> {
            val parts = operation.entityId.split("_")
            val epochDay = parts.lastOrNull()?.toLongOrNull()
            val habitId = if (epochDay == null) null
            else operation.entityId.removeSuffix("_$epochDay")
            if (habitId == null || epochDay == null) {
                null
            } else {
                val ref = userRef.collection("habitCheckIns").document(operation.entityId)
                val local = dao.getCheckIn(habitId, epochDay)
                val payload = if (operation.operationType == "DELETE" || local == null) {
                    // Keep a tombstone so other devices learn about the deletion.
                    mapOf(
                        "habitId" to habitId,
                        "epochDay" to epochDay,
                        "deleted" to true,
                        "updatedAtMillis" to System.currentTimeMillis()
                    )
                } else {
                    mapOf(
                        "habitId" to habitId,
                        "epochDay" to epochDay,
                        "completed" to local.completed,
                        "deleted" to false,
                        "updatedAtMillis" to maxOf(local.updatedAtMillis, System.currentTimeMillis())
                    )
                }
                PendingCloudWrite(ref = ref, payload = payload)
            }
        }
        else -> null
    }

    /**
     * Upload only dirty entities. A queued row is deleted only if its revision is unchanged
     * after Firestore confirms the corresponding write, so edits made during upload stay queued.
     *
     * If a batch fails with a permanent Firestore rejection (e.g. INVALID_ARGUMENT or
     * PERMISSION_DENIED), falls back to per-operation commits so a single poison-pill record
     * is isolated and discarded instead of blocking all valid queued edits indefinitely.
     */
    suspend fun syncPendingChanges() {
        val uid = userIdOrNull() ?: return
        ensureLocalOwner(uid)
        val userRef = userDocument(uid)
        while (true) {
            val pending = dao.getPendingSyncOperations()
            if (pending.isEmpty()) return

            // Stay comfortably below Firestore's 500-write batch limit.
            pending.chunked(350).forEach { chunk ->
                val resolvedOps = chunk.map { operation ->
                    operation to buildCloudWrite(userRef, operation)
                }
                val batch = firestore.batch()
                var hasWrites = false
                for ((_, write) in resolvedOps) {
                    if (write != null) {
                        batch.set(write.ref, write.payload, SetOptions.merge())
                        hasWrites = true
                    }
                }

                if (!hasWrites) {
                    resolvedOps.forEach { (op, _) ->
                        dao.deleteSyncOperationIfUnchanged(op.operationKey, op.queuedAtMillis)
                    }
                    return@forEach
                }

                try {
                    batch.commit().await()
                    resolvedOps.forEach { (op, _) ->
                        dao.deleteSyncOperationIfUnchanged(op.operationKey, op.queuedAtMillis)
                    }
                } catch (batchError: Exception) {
                    if (!isPermanentFirestoreRejection(batchError)) {
                        // Transient network/server error: keep the outbox intact for WorkManager retry.
                        throw batchError
                    }
                    // Isolate poison-pill operations individually so valid writes still succeed.
                    for ((op, write) in resolvedOps) {
                        if (write == null) {
                            dao.deleteSyncOperationIfUnchanged(op.operationKey, op.queuedAtMillis)
                            continue
                        }
                        try {
                            write.ref.set(write.payload, SetOptions.merge()).await()
                            dao.deleteSyncOperationIfUnchanged(op.operationKey, op.queuedAtMillis)
                        } catch (opError: Exception) {
                            if (isPermanentFirestoreRejection(opError)) {
                                if (BuildConfig.DEBUG) {
                                    Log.w(
                                        TAG,
                                        "Discarding permanently rejected sync operation (${op.entityType})",
                                        opError
                                    )
                                }
                                dao.deleteSyncOperationIfUnchanged(op.operationKey, op.queuedAtMillis)
                            } else {
                                throw opError
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Initial sync downloads the account once. Later syncs query only changed documents.
     * The cursor advances only after both collections have been read and merged successfully.
     */
    suspend fun pullChangesSinceLastSync() {
        val uid = userIdOrNull() ?: return
        ensureLocalOwner(uid)
        val preferences = syncPreferences(uid)
        val lastSyncMillis = preferences.getLong("lastSuccessfulPullMillis", 0L)
        // Local edits can enqueue frequent uploads. Avoid paying for two cloud queries on every tap.
        // Cross-device changes are refreshed at most every 15 minutes, plus the initial full pull.
        if (lastSyncMillis != 0L &&
            System.currentTimeMillis() - lastSyncMillis < MIN_PULL_INTERVAL_MILLIS
        ) return
        val userRef = userDocument(uid)

        val habitsQuery = userRef.collection("habits")
        val checkInsQuery = userRef.collection("habitCheckIns")
        val habitsSnapshot = if (lastSyncMillis == 0L) habitsQuery.get().await()
            else habitsQuery.whereGreaterThan("updatedAtMillis", lastSyncMillis).get().await()
        val checkInsSnapshot = if (lastSyncMillis == 0L) checkInsQuery.get().await()
            else checkInsQuery.whereGreaterThan("updatedAtMillis", lastSyncMillis).get().await()

        val pendingKeys = dao.getPendingSyncKeys().toHashSet()
        val habitsToUpsert = buildList {
            for (document in habitsSnapshot.documents) {
                val id = document.getString("id") ?: document.id
                if ("habit:$id" in pendingKeys) continue
                val title = document.getString("title") ?: continue
                val created = document.getLong("createdEpochDay") ?: continue
                add(
                    HabitEntity(
                        id = id,
                        title = title,
                        description = document.getString("description").orEmpty(),
                        createdEpochDay = created,
                        inactiveFromEpochDay = document.getLong("inactiveFromEpochDay")
                    )
                )
            }
        }
        if (habitsToUpsert.isNotEmpty()) dao.mergeHabitsFromCloud(habitsToUpsert)

        val checkInsToUpsert = mutableListOf<HabitCheckInEntity>()
        val checkInsToDelete = mutableListOf<Pair<String, Long>>()
        for (document in checkInsSnapshot.documents) {
            val habitId = document.getString("habitId") ?: continue
            val epochDay = document.getLong("epochDay") ?: continue
            val key = "checkin:${habitId}_${epochDay}"
            if (key in pendingKeys) continue

            if (document.getBoolean("deleted") == true) {
                checkInsToDelete += habitId to epochDay
            } else {
                val completed = document.getBoolean("completed") ?: continue
                checkInsToUpsert += HabitCheckInEntity(
                    habitId = habitId,
                    epochDay = epochDay,
                    completed = completed,
                    updatedAtMillis = document.getLong("updatedAtMillis") ?: 0L
                )
            }
        }
        if (checkInsToUpsert.isNotEmpty() || checkInsToDelete.isNotEmpty()) {
            dao.mergeCheckInsFromCloud(checkInsToUpsert, checkInsToDelete)
        }

        val enrollmentsQuery = userRef.collection("programEnrollments")
        val activitiesQuery = userRef.collection("programActivities")
        val enrollmentsSnapshot = if (lastSyncMillis == 0L) enrollmentsQuery.get().await()
            else enrollmentsQuery.whereGreaterThan("updatedAtMillis", lastSyncMillis).get().await()
        val activitiesSnapshot = if (lastSyncMillis == 0L) activitiesQuery.get().await()
            else activitiesQuery.whereGreaterThan("updatedAtMillis", lastSyncMillis).get().await()

        for (document in enrollmentsSnapshot.documents) {
            val id = document.getString("id") ?: document.id
            if (dao.hasPendingSyncOperation("program-enrollment:$id")) continue
            if (document.getBoolean("deleted") == true) {
                programDao.deleteActivitiesForEnrollment(id)
                programDao.deleteEnrollmentRow(id)
                continue
            }
            val title = document.getString("titleSnapshot") ?: continue
            val templateId = document.getString("templateId") ?: continue
            val entity = ProgramEnrollmentEntity(
                id = id, templateId = templateId,
                templateVersion = (document.getLong("templateVersion") ?: 1L).toInt(),
                titleSnapshot = title, category = document.getString("category") ?: "FITNESS",
                durationDays = (document.getLong("durationDays") ?: 30L).toInt(),
                startEpochDay = document.getLong("startEpochDay") ?: continue,
                status = document.getString("status") ?: "ACTIVE",
                availableMinutesPerDay = (document.getLong("availableMinutesPerDay") ?: 15L).toInt(),
                availableDaysPerWeek = (document.getLong("availableDaysPerWeek") ?: 5L).toInt(),
                experience = document.getString("experience") ?: "BEGINNER",
                workActivityLevel = document.getString("workActivityLevel") ?: "MIXED",
                equipment = document.getString("equipment") ?: "NONE",
                isPremium = document.getBoolean("isPremium") ?: false,
                createdAtMillis = document.getLong("createdAtMillis") ?: 0L,
                updatedAtMillis = document.getLong("updatedAtMillis") ?: 0L
            )
            programDao.mergeEnrollmentFromCloud(entity)
            ensureLocalProgramScheduleAndProgress(
                enrollment = entity,
                completedDayIndices = extractDayIndexSet(document.get("completedDayIndices")),
                skippedDayIndices = extractDayIndexSet(document.get("skippedDayIndices")),
                lastCompletedDayIndex = (document.getLong("lastCompletedDayIndex") ?: 0L).toInt()
            )
        }

        val activities = mutableListOf<ProgramActivityEntity>()
        for (document in activitiesSnapshot.documents) {
            val id = document.getString("id") ?: document.id
            if (dao.hasPendingSyncOperation("program-activity:$id")) continue
            if (document.getBoolean("deleted") == true) {
                resetOrDeleteActivityFromCloud(id)
                continue
            }
            val enrollmentId = document.getString("enrollmentId") ?: continue
            // Ignore orphan activity documents after an enrollment tombstone was applied.
            if (programDao.getEnrollment(enrollmentId) == null) continue
            val dayIndex = (document.getLong("dayIndex") ?: continue).toInt()
            val entity = ProgramActivityEntity(
                id = id, enrollmentId = enrollmentId, dayIndex = dayIndex,
                epochDay = document.getLong("epochDay") ?: continue,
                phaseTitle = document.getString("phaseTitle") ?: "",
                title = document.getString("title") ?: continue,
                instructions = document.getString("instructions") ?: "",
                estimatedMinutes = (document.getLong("estimatedMinutes") ?: 0L).toInt(),
                status = document.getString("status") ?: "PENDING",
                updatedAtMillis = document.getLong("updatedAtMillis") ?: 0L
            )
            activities += entity
        }
        programDao.mergeActivitiesFromCloud(activities)

        // Persist only after both reads and all Room merges have succeeded.
        preferences.edit().putLong("lastSuccessfulPullMillis", System.currentTimeMillis()).apply()
        if (lastSyncMillis == 0L) {
            // WorkManager's initial full pull is also a valid hydration barrier if listeners lag.
            markInitialSnapshotReady(uid, HABITS_COLLECTION)
            markInitialSnapshotReady(uid, CHECK_INS_COLLECTION)
            markInitialProgramSnapshotReady(uid, PROGRAM_ENROLLMENTS_COLLECTION)
            markInitialProgramSnapshotReady(uid, PROGRAM_ACTIVITIES_COLLECTION)
        }
    }

    /**
     * Deterministically reconstructs the local 30/60/90-day schedule in Room from the synced
     * enrollment preferences, and preserves or auto-applies user progress so we never need to
     * store all PENDING program days in Firestore.
     */
    private suspend fun ensureLocalProgramScheduleAndProgress(
        enrollment: ProgramEnrollmentEntity,
        completedDayIndices: Set<Int> = emptySet(),
        skippedDayIndices: Set<Int> = emptySet(),
        lastCompletedDayIndex: Int = 0
    ) {
        val template = ProgramCatalog.find(enrollment.templateId) ?: return
        val preferences = ProgramPreferences(
            availableMinutesPerDay = enrollment.availableMinutesPerDay,
            availableDaysPerWeek = enrollment.availableDaysPerWeek,
            experience = runCatching { ProgramExperience.valueOf(enrollment.experience) }
                .getOrDefault(ProgramExperience.BEGINNER),
            workActivityLevel = runCatching { WorkActivityLevel.valueOf(enrollment.workActivityLevel) }
                .getOrDefault(WorkActivityLevel.MIXED),
            equipment = runCatching { ProgramEquipment.valueOf(enrollment.equipment) }
                .getOrDefault(ProgramEquipment.NONE)
        )
        val generated = personalizationEngine.buildSchedule(
            template = template,
            enrollmentId = enrollment.id,
            startEpochDay = enrollment.startEpochDay,
            preferences = preferences,
            createdAtMillis = enrollment.updatedAtMillis
        )
        val existingById = programDao.getActivitiesForEnrollment(enrollment.id).associateBy { it.id }
        val merged = generated.map { item ->
            val existing = existingById[item.id]
            val resolvedStatus = when {
                item.dayIndex in completedDayIndices -> ProgramActivityStatus.COMPLETED.name
                item.dayIndex in skippedDayIndices -> ProgramActivityStatus.SKIPPED.name
                completedDayIndices.isEmpty() &&
                    skippedDayIndices.isEmpty() &&
                    lastCompletedDayIndex > 0 &&
                    item.dayIndex <= lastCompletedDayIndex &&
                    item.estimatedMinutes > 0 -> ProgramActivityStatus.COMPLETED.name
                existing != null && existing.status != ProgramActivityStatus.PENDING.name -> existing.status
                else -> ProgramActivityStatus.PENDING.name
            }
            ProgramActivityEntity(
                id = item.id,
                enrollmentId = item.enrollmentId,
                dayIndex = item.dayIndex,
                epochDay = item.epochDay,
                phaseTitle = item.phaseTitle,
                title = item.title,
                instructions = item.instructions,
                estimatedMinutes = item.estimatedMinutes,
                status = resolvedStatus,
                updatedAtMillis = existing?.updatedAtMillis ?: item.updatedAtMillis
            )
        }
        programDao.mergeActivitiesFromCloud(merged)
    }

    /**
     * When a progress record is deleted/tombstoned in Firestore (because the user reset that day
     * back to PENDING), keep the local schedule row in Room with PENDING status instead of deleting
     * the day from the timeline.
     */
    private suspend fun resetOrDeleteActivityFromCloud(activityId: String) {
        val existing = programDao.getActivity(activityId)
        if (existing != null && programDao.getEnrollment(existing.enrollmentId) != null) {
            programDao.upsertActivity(
                existing.copy(
                    status = ProgramActivityStatus.PENDING.name,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        } else {
            programDao.deleteActivityRow(activityId)
        }
    }

    private fun extractDayIndexSet(raw: Any?): Set<Int> {
        val list = raw as? List<*> ?: return emptySet()
        return list.asSequence()
            .take(90)
            .mapNotNull { (it as? Number)?.toInt() }
            .filter { it in 1..90 }
            .toSet()
    }

    /**
     * Starts account-scoped Firestore listeners for habit definitions and daily check-ins.
     *
     * Room remains the UI source of truth: listener events are merged into Room, never rendered
     * directly. The existing WorkManager outbox remains responsible for reliable uploads and
     * periodic catch-up when a device is offline or a listener is unavailable.
     */
    @Synchronized
    fun startRealtimeSync() {
        if (realtimeAuthListener != null) return

        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val uid = firebaseAuth.currentUser?.uid
            if (uid == realtimeUid) return@AuthStateListener

            removeRealtimeRegistrations()
            realtimeUid = uid
            resetInitialSnapshotState(uid)

            if (uid != null) {
                realtimeScope.launch {
                    runCatching { ensureLocalOwner(uid) }
                        .onSuccess {
                            // Do not attach a stale account listener if auth changed during setup.
                            if (auth.currentUser?.uid == uid) attachRealtimeListeners(uid)
                        }
                }
            }
        }
        realtimeAuthListener = listener
        auth.addAuthStateListener(listener)
    }

    /** Ends live updates while nobody is looking. Queued edits still upload through WorkManager. */
    @Synchronized
    fun stopRealtimeSync() {
        realtimeAuthListener?.let(auth::removeAuthStateListener)
        realtimeAuthListener = null
        removeRealtimeRegistrations()
        realtimeUid = null
    }

    @Synchronized
    private fun attachRealtimeListeners(uid: String) {
        removeRealtimeRegistrations()
        // Live updates may have been stopped while the local data was being checked.
        if (auth.currentUser?.uid != uid || realtimeAuthListener == null) return

        val userRef = userDocument(uid)
        realtimeRegistrations += userRef.collection("habits")
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE) { snapshot, error ->
                if (auth.currentUser?.uid != uid) return@addSnapshotListener
                if (error != null || snapshot == null) {
                    // A denied/failed listener must not hold the app on its splash indefinitely.
                    markInitialSnapshotReady(uid, HABITS_COLLECTION)
                    return@addSnapshotListener
                }

                realtimeScope.launch {
                    habitsSnapshotMutex.withLock {
                        if (auth.currentUser?.uid != uid) return@withLock
                        runCatching {
                            val pendingKeys = dao.getPendingSyncKeys().toHashSet()
                            val batch = buildList {
                                snapshot.documentChanges.forEach { change ->
                                    if (change.type == com.google.firebase.firestore.DocumentChange.Type.REMOVED) return@forEach
                                    val document = change.document
                                    val habitId = document.getString("id") ?: document.id
                                    if ("habit:$habitId" in pendingKeys) return@forEach
                                    val title = document.getString("title") ?: return@forEach
                                    val createdEpochDay = document.getLong("createdEpochDay") ?: return@forEach
                                    add(
                                        HabitEntity(
                                            id = habitId,
                                            title = title,
                                            description = document.getString("description").orEmpty(),
                                            createdEpochDay = createdEpochDay,
                                            inactiveFromEpochDay = document.getLong("inactiveFromEpochDay")
                                        )
                                    )
                                }
                            }
                            if (batch.isNotEmpty() && auth.currentUser?.uid == uid) {
                                dao.mergeHabitsFromCloud(batch)
                            }
                        }
                        // Online startup waits for the server snapshot, not an empty cache snapshot.
                        if (!snapshot.metadata.isFromCache || !hasValidatedInternet()) {
                            markInitialSnapshotReady(uid, HABITS_COLLECTION)
                        }
                    }
                }
            }

        realtimeRegistrations += userRef.collection("habitCheckIns")
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE) { snapshot, error ->
                if (auth.currentUser?.uid != uid) return@addSnapshotListener
                if (error != null || snapshot == null) {
                    markInitialSnapshotReady(uid, CHECK_INS_COLLECTION)
                    return@addSnapshotListener
                }

                realtimeScope.launch {
                    checkInsSnapshotMutex.withLock {
                        if (auth.currentUser?.uid != uid) return@withLock
                        runCatching {
                            val pendingKeys = dao.getPendingSyncKeys().toHashSet()
                            val toUpsert = mutableListOf<HabitCheckInEntity>()
                            val toDelete = mutableListOf<Pair<String, Long>>()
                            snapshot.documentChanges.forEach { change ->
                                val document = change.document
                                val habitId = document.getString("habitId") ?: return@forEach
                                val epochDay = document.getLong("epochDay") ?: return@forEach
                                val operationKey = "checkin:${habitId}_${epochDay}"
                                if (operationKey in pendingKeys) return@forEach

                                if (change.type == com.google.firebase.firestore.DocumentChange.Type.REMOVED ||
                                    document.getBoolean("deleted") == true
                                ) {
                                    toDelete += habitId to epochDay
                                } else {
                                    val completed = document.getBoolean("completed") ?: return@forEach
                                    toUpsert += HabitCheckInEntity(
                                        habitId = habitId,
                                        epochDay = epochDay,
                                        completed = completed,
                                        updatedAtMillis = document.getLong("updatedAtMillis") ?: 0L
                                    )
                                }
                            }
                            if ((toUpsert.isNotEmpty() || toDelete.isNotEmpty()) && auth.currentUser?.uid == uid) {
                                dao.mergeCheckInsFromCloud(toUpsert, toDelete)
                            }
                        }
                        if (!snapshot.metadata.isFromCache || !hasValidatedInternet()) {
                            markInitialSnapshotReady(uid, CHECK_INS_COLLECTION)
                        }
                    }
                }
            }

        // Program state is live-synced too, so a completion made on another device is reflected
        // in Room immediately rather than waiting for the periodic WorkManager pull.
        realtimeRegistrations += userRef.collection(PROGRAM_ENROLLMENTS_COLLECTION)
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE) { snapshot, error ->
                if (auth.currentUser?.uid != uid) return@addSnapshotListener
                if (error != null || snapshot == null) {
                    markInitialProgramSnapshotReady(uid, PROGRAM_ENROLLMENTS_COLLECTION)
                    return@addSnapshotListener
                }

                realtimeScope.launch {
                    programEnrollmentsSnapshotMutex.withLock {
                        if (auth.currentUser?.uid != uid) return@withLock
                        snapshot.documentChanges.forEach { change ->
                            val document = change.document
                            val enrollmentId = document.getString("id") ?: document.id
                            runCatching {
                                if (auth.currentUser?.uid != uid) return@runCatching
                                if (dao.hasPendingSyncOperation("program-enrollment:$enrollmentId")) return@runCatching

                                if (change.type == com.google.firebase.firestore.DocumentChange.Type.REMOVED ||
                                    document.getBoolean("deleted") == true
                                ) {
                                    programDao.deleteActivitiesForEnrollment(enrollmentId)
                                    programDao.deleteEnrollmentRow(enrollmentId)
                                } else {
                                    val title = document.getString("titleSnapshot") ?: return@runCatching
                                    val templateId = document.getString("templateId") ?: return@runCatching
                                    val entity = ProgramEnrollmentEntity(
                                        id = enrollmentId,
                                        templateId = templateId,
                                        templateVersion = (document.getLong("templateVersion") ?: 1L).toInt(),
                                        titleSnapshot = title,
                                        category = document.getString("category") ?: "FITNESS",
                                        durationDays = (document.getLong("durationDays") ?: 30L).toInt(),
                                        startEpochDay = document.getLong("startEpochDay") ?: return@runCatching,
                                        status = document.getString("status") ?: "ACTIVE",
                                        availableMinutesPerDay = (document.getLong("availableMinutesPerDay") ?: 15L).toInt(),
                                        availableDaysPerWeek = (document.getLong("availableDaysPerWeek") ?: 5L).toInt(),
                                        experience = document.getString("experience") ?: "BEGINNER",
                                        workActivityLevel = document.getString("workActivityLevel") ?: "MIXED",
                                        equipment = document.getString("equipment") ?: "NONE",
                                        isPremium = document.getBoolean("isPremium") ?: false,
                                        createdAtMillis = document.getLong("createdAtMillis") ?: 0L,
                                        updatedAtMillis = document.getLong("updatedAtMillis") ?: 0L
                                    )
                                    programDao.mergeEnrollmentFromCloud(entity)
                                    ensureLocalProgramScheduleAndProgress(
                                        enrollment = entity,
                                        completedDayIndices = extractDayIndexSet(document.get("completedDayIndices")),
                                        skippedDayIndices = extractDayIndexSet(document.get("skippedDayIndices")),
                                        lastCompletedDayIndex = (document.getLong("lastCompletedDayIndex") ?: 0L).toInt()
                                    )
                                }
                            }
                        }
                        if (!snapshot.metadata.isFromCache || !hasValidatedInternet()) {
                            markInitialProgramSnapshotReady(uid, PROGRAM_ENROLLMENTS_COLLECTION)
                        }
                    }
                }
            }

        realtimeRegistrations += userRef.collection(PROGRAM_ACTIVITIES_COLLECTION)
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE) { snapshot, error ->
                if (auth.currentUser?.uid != uid) return@addSnapshotListener
                if (error != null || snapshot == null) {
                    markInitialProgramSnapshotReady(uid, PROGRAM_ACTIVITIES_COLLECTION)
                    return@addSnapshotListener
                }

                realtimeScope.launch {
                    programActivitiesSnapshotMutex.withLock {
                        if (auth.currentUser?.uid != uid) return@withLock
                        val received = mutableListOf<ProgramActivityEntity>()
                        snapshot.documentChanges.forEach { change ->
                            val document = change.document
                            val activityId = document.getString("id") ?: document.id
                            runCatching {
                                if (auth.currentUser?.uid != uid) return@runCatching
                                if (dao.hasPendingSyncOperation("program-activity:$activityId")) return@runCatching

                                if (change.type == com.google.firebase.firestore.DocumentChange.Type.REMOVED ||
                                    document.getBoolean("deleted") == true
                                ) {
                                    resetOrDeleteActivityFromCloud(activityId)
                                } else {
                                    val enrollmentId = document.getString("enrollmentId") ?: return@runCatching
                                    val dayIndex = (document.getLong("dayIndex") ?: return@runCatching).toInt()
                                    received += ProgramActivityEntity(
                                        id = activityId,
                                        enrollmentId = enrollmentId,
                                        dayIndex = dayIndex,
                                        epochDay = document.getLong("epochDay") ?: return@runCatching,
                                        phaseTitle = document.getString("phaseTitle") ?: "",
                                        title = document.getString("title") ?: return@runCatching,
                                        instructions = document.getString("instructions") ?: "",
                                        estimatedMinutes = (document.getLong("estimatedMinutes") ?: 0L).toInt(),
                                        status = document.getString("status") ?: "PENDING",
                                        updatedAtMillis = document.getLong("updatedAtMillis") ?: 0L
                                    )
                                }
                            }
                        }
                        if (auth.currentUser?.uid == uid) runCatching { programDao.mergeActivitiesFromCloud(received) }
                        if (!snapshot.metadata.isFromCache || !hasValidatedInternet()) {
                            markInitialProgramSnapshotReady(uid, PROGRAM_ACTIVITIES_COLLECTION)
                        }
                    }
                }
            }
    }

    @Synchronized
    private fun removeRealtimeRegistrations() {
        realtimeRegistrations.forEach { it.remove() }
        realtimeRegistrations.clear()
    }

    private companion object {
        const val TAG = "HabitCloudDataSource"
        const val MIN_PULL_INTERVAL_MILLIS = 15 * 60 * 1000L
        const val HABITS_COLLECTION = "habits"
        const val CHECK_INS_COLLECTION = "habitCheckIns"
        const val PROGRAM_ENROLLMENTS_COLLECTION = "programEnrollments"
        const val PROGRAM_ACTIVITIES_COLLECTION = "programActivities"
        const val INITIAL_REALTIME_SYNC_TIMEOUT_MILLIS = 2_500L
        const val KEY_INITIAL_HABITS_HYDRATED = "initial_habits_hydrated"
        const val KEY_INITIAL_PROGRAMS_HYDRATED = "initial_programs_hydrated"

        const val CACHE_OWNER_PREFS = "habit_cache_owner"
        const val PROGRAM_ONBOARDING_PREFS = "virtue_program_onboarding_prefs"
        const val USER_ONBOARDING_PREFS = "virtue_user_onboarding_prefs"
        const val HABIT_REMINDER_PREFS = "habit_reminder_prefs"
        const val NOTIFICATION_PERMISSION_PREFS = "notification_permission"
    }

    private val realtimeScope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO
    )
    private val habitsSnapshotMutex = Mutex()
    private val checkInsSnapshotMutex = Mutex()
    private val programEnrollmentsSnapshotMutex = Mutex()
    private val programActivitiesSnapshotMutex = Mutex()
    private val realtimeRegistrations = mutableListOf<com.google.firebase.firestore.ListenerRegistration>()
    @Volatile private var realtimeUid: String? = null
    @Volatile private var lastVerifiedOwnerUid: String? = null
    @Volatile private var realtimeAuthListener: FirebaseAuth.AuthStateListener? = null
}
