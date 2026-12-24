package com.kryphralabs.virtue.habittracker.data.local

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented Room migration & outbox atomicity tests.
 *
 * Validates that real user databases created on schema v1/v2/v3 migrate cleanly to v4
 * without data loss and that Room DAO outbox transactions preserve durability invariants.
 */
@RunWith(AndroidJUnit4::class)
class HabitDatabaseMigrationTest {

    private lateinit var context: Context
    private val testDbName = "virtue_migration_test.db"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase(testDbName)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(testDbName)
    }

    @Test
    fun migrate1To4PreservesHabitsCheckInsAndAddsOutboxAndProgramsTables() = runTest {
        // 1. Create a realistic v1 SQLite database with pre-existing user data.
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(testDbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS habits (
                                id TEXT NOT NULL PRIMARY KEY,
                                title TEXT NOT NULL,
                                description TEXT NOT NULL,
                                createdEpochDay INTEGER NOT NULL,
                                inactiveFromEpochDay INTEGER
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS habit_check_ins (
                                habitId TEXT NOT NULL,
                                epochDay INTEGER NOT NULL,
                                completed INTEGER NOT NULL,
                                updatedAtMillis INTEGER NOT NULL,
                                PRIMARY KEY(habitId, epochDay)
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE INDEX IF NOT EXISTS index_habits_createdEpochDay ON habits(createdEpochDay)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS index_habits_inactiveFromEpochDay ON habits(inactiveFromEpochDay)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS index_habit_check_ins_epochDay ON habit_check_ins(epochDay)")
                        db.execSQL(
                            "INSERT INTO habits (id, title, description, createdEpochDay, inactiveFromEpochDay) " +
                                "VALUES ('h-legacy', 'Morning Sunlight', '10 min outside', 20000, NULL)"
                        )
                        db.execSQL(
                            "INSERT INTO habit_check_ins (habitId, epochDay, completed, updatedAtMillis) " +
                                "VALUES ('h-legacy', 20000, 1, 1700000000000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        helper.writableDatabase.close()
        helper.close()

        // 2. Re-open with Room at version 4 applying all production migrations (1->2->3->4).
        val migratedDb = Room.databaseBuilder(context, HabitDatabase::class.java, testDbName)
            .addMigrations(
                HabitDatabase.MIGRATION_1_2,
                HabitDatabase.MIGRATION_2_3,
                HabitDatabase.MIGRATION_3_4
            )
            .build()

        try {
            val habit = migratedDb.habitDao().getHabitById("h-legacy")
            assertNotNull("Legacy habit must survive v1->v4 migration", habit)
            assertEquals("Morning Sunlight", habit!!.title)

            val checkIn = migratedDb.habitDao().getCheckIn("h-legacy", 20000L)
            assertNotNull("Legacy check-in must survive v1->v4 migration", checkIn)
            assertTrue(checkIn!!.completed)

            // Verify v4 tables work immediately after migration.
            migratedDb.programDao().upsertEnrollment(
                ProgramEnrollmentEntity(
                    id = "enr-1",
                    templateId = "build_lean_muscle",
                    templateVersion = 1,
                    titleSnapshot = "Build Lean Muscle",
                    category = "FITNESS",
                    durationDays = 30,
                    startEpochDay = 20000L,
                    status = "ACTIVE",
                    availableMinutesPerDay = 45,
                    availableDaysPerWeek = 5,
                    experience = "BEGINNER",
                    workActivityLevel = "MIXED",
                    equipment = "GYM",
                    isPremium = false,
                    createdAtMillis = 100L,
                    updatedAtMillis = 100L
                )
            )
            val savedEnrollment = migratedDb.programDao().getEnrollment("enr-1")
            assertNotNull(savedEnrollment)
            assertEquals("MIXED", savedEnrollment!!.workActivityLevel)
        } finally {
            migratedDb.close()
        }
    }

    @Test
    fun migrate3To4BackfillsDefaultWorkActivityLevel() = runTest {
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(testDbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(3) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS habits (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, description TEXT NOT NULL, createdEpochDay INTEGER NOT NULL, inactiveFromEpochDay INTEGER)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS habit_check_ins (habitId TEXT NOT NULL, epochDay INTEGER NOT NULL, completed INTEGER NOT NULL, updatedAtMillis INTEGER NOT NULL, PRIMARY KEY(habitId, epochDay))")
                        db.execSQL("CREATE INDEX IF NOT EXISTS index_habits_createdEpochDay ON habits(createdEpochDay)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS index_habits_inactiveFromEpochDay ON habits(inactiveFromEpochDay)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS index_habit_check_ins_epochDay ON habit_check_ins(epochDay)")
                        HabitDatabase.MIGRATION_1_2.migrate(db)
                        HabitDatabase.MIGRATION_2_3.migrate(db)
                        db.execSQL(
                            "INSERT INTO program_enrollments (id, templateId, templateVersion, titleSnapshot, category, durationDays, startEpochDay, status, availableMinutesPerDay, availableDaysPerWeek, experience, equipment, isPremium, createdAtMillis, updatedAtMillis) " +
                                "VALUES ('enr-v3', 'sleep_reset', 1, 'Sleep Reset', 'MINDFULNESS', 14, 20000, 'ACTIVE', 20, 7, 'BEGINNER', 'NONE', 0, 10, 10)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        helper.writableDatabase.close()
        helper.close()

        val db = Room.databaseBuilder(context, HabitDatabase::class.java, testDbName)
            .addMigrations(HabitDatabase.MIGRATION_3_4)
            .build()
        try {
            val enrollment = db.programDao().getEnrollment("enr-v3")
            assertNotNull(enrollment)
            assertEquals("MIXED", enrollment!!.workActivityLevel)
        } finally {
            db.close()
        }
    }

    @Test
    fun outboxRevisionCheckPreventsStaleUploadAckFromErasingNewerLocalEdit() = runTest {
        val db = Room.inMemoryDatabaseBuilder(context, HabitDatabase::class.java).build()
        try {
            val dao = db.habitDao()
            val habit = HabitEntity("h-1", "Hydration", "500ml", 20000L, null)
            dao.saveHabitAndQueue(habit)

            val firstCheckIn = HabitCheckInEntity("h-1", 20000L, completed = true, updatedAtMillis = 100L)
            dao.saveCheckInAndQueue(firstCheckIn)
            val opKey = "checkin:h-1_20000"
            val firstRevision = dao.getPendingSyncTimestamp(opKey)!!

            // Simulate a newer local edit happening while the first upload is still in flight.
            dao.clearCheckInAndQueue("h-1", 20000L)
            val secondRevision = dao.getPendingSyncTimestamp(opKey)!!
            assertTrue("Revision must strictly increase", secondRevision > firstRevision)

            // Completing the first upload MUST NOT erase the second queued DELETE operation.
            dao.deleteSyncOperationIfUnchanged(opKey, firstRevision)
            assertTrue(dao.hasPendingSyncOperation(opKey))
            assertNull(dao.getCheckIn("h-1", 20000L))

            // Completing the second upload removes the outbox row cleanly.
            dao.deleteSyncOperationIfUnchanged(opKey, secondRevision)
            assertFalse(dao.hasPendingSyncOperation(opKey))
        } finally {
            db.close()
        }
    }
}
