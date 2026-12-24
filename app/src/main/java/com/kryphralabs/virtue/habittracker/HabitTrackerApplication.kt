package com.kryphralabs.virtue.habittracker

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.kryphralabs.virtue.habittracker.data.repository.HabitCloudDataSource
import com.kryphralabs.virtue.habittracker.data.sync.HabitSyncScheduler
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlockPreferences
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingPreferences
import com.kryphralabs.virtue.habittracker.presentation.programs.focusPrograms
import com.kryphralabs.virtue.habittracker.presentation.theme.ThemePreferences
import com.kryphralabs.virtue.habittracker.reminders.HabitReminderScheduler
import dagger.Lazy
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@HiltAndroidApp
class HabitTrackerApplication : Application(), Configuration.Provider {

    private val startupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val firstUiFrameGate = CompletableDeferred<Unit>()

    // Lazily injected so WorkManager, Room, and Firestore never initialize synchronously
    // on the main thread during cold launch or notification-triggered Activity startup.
    @Inject
    lateinit var workerFactory: Lazy<HiltWorkerFactory>

    @Inject
    lateinit var reminderScheduler: Lazy<HabitReminderScheduler>

    @Inject
    lateinit var habitSyncScheduler: Lazy<HabitSyncScheduler>

    @Inject
    lateinit var habitCloudDataSource: Lazy<HabitCloudDataSource>

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory.get())
            .build()

    /**
     * Signals that MainActivity has rendered its first interactive UI frame, releasing
     * deferred background sync/reminder initializers so they never contend with startup
     * Hilt/Room/SharedPreferences locks or delay notification launches.
     */
    fun notifyFirstFrameDrawn() {
        firstUiFrameGate.complete(Unit)
    }

    override fun onCreate() {
        super.onCreate()
        startupScope.launch {
            // Pre-warm ultra-lightweight preference caches off the main thread.
            runCatching { ThemePreferences.getThemeMode(applicationContext) }
            runCatching { OnboardingPreferences.warmCache(applicationContext) }
            runCatching { HabitTimeBlockPreferences.ensureLoaded(applicationContext) }

            // Yield startup CPU/disk/Hilt locks to MainActivity until frame 1 is drawn
            // (bounded fallback ensures headless worker/boot launches still proceed cleanly).
            withTimeoutOrNull(DEFERRED_INIT_FALLBACK_MILLIS) {
                firstUiFrameGate.await()
            }

            // Start realtime Firestore sync, reminders, and durable periodic sync off the critical path.
            runCatching { habitCloudDataSource.get().startRealtimeSync() }
            runCatching {
                val scheduler = reminderScheduler.get()
                scheduler.warmCache()
                scheduler.scheduleNextReminder(forceReschedule = false)
            }
            runCatching {
                val scheduler = habitSyncScheduler.get()
                scheduler.schedulePeriodicSync()
                if (habitCloudDataSource.get().pendingSyncCount() > 0) {
                    scheduler.enqueueSync()
                }
            }
            // Pre-warm the 12-program catalog off the main thread so the very first tap on
            // the Programs tab opens instantaneously instead of class-loading on the UI thread.
            runCatching {
                ProgramCatalog.definitions
                focusPrograms
            }
        }
    }

    private companion object {
        const val DEFERRED_INIT_FALLBACK_MILLIS = 650L
    }
}
