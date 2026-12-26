package com.kryphralabs.virtue.habittracker

import kotlinx.coroutines.flow.first
import java.time.LocalDate
import com.kryphralabs.virtue.habittracker.domain.repository.ProgramRepository
import com.kryphralabs.virtue.habittracker.domain.repository.HabitRepository
import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.kryphralabs.virtue.habittracker.data.repository.HabitCloudDataSource
import com.kryphralabs.virtue.habittracker.data.sync.HabitSyncScheduler
import com.kryphralabs.virtue.habittracker.domain.model.program.ProgramCatalog
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlockPreferences
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingPreferences
import com.kryphralabs.virtue.habittracker.presentation.theme.ThemePreferences
import com.kryphralabs.virtue.habittracker.reminders.HabitReminderScheduler
import dagger.Lazy
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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

    @Inject
    lateinit var habitRepository: Lazy<HabitRepository>

    @Inject
    lateinit var programRepository: Lazy<ProgramRepository>

    @Volatile
    private var isScreenOpening = false

    /**
     * Opens the database and reads what Home shows, on another thread, while Android is still
     * setting up the window. Home then finds everything warm instead of waiting for it.
     */
    fun prepareHome() {
        if (isScreenOpening) return
        isScreenOpening = true
        startupScope.launch {
            val today = LocalDate.now().toEpochDay()
            launch { runCatching { habitRepository.get().observeHabitsForDay(today).first() } }
            launch { runCatching { programRepository.get().observePrograms().first() } }
        }
    }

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

    /**
     * Live cloud updates run only while the app is open. A reminder that wakes the app in the
     * background no longer connects to the cloud, and leaving the app frees its connection.
     */
    fun onAppVisible(isVisible: Boolean) {
        liveUpdatesJob?.cancel()
        liveUpdatesJob = startupScope.launch {
            if (isVisible) {
                firstUiFrameGate.await()
                // Home is on screen and complete. Give the first taps the processor for a moment.
                delay(LIVE_UPDATES_DELAY_MILLIS)
                runCatching { habitCloudDataSource.get().startRealtimeSync() }
            } else {
                // Long enough to answer a message and come back without reconnecting.
                delay(STOP_LIVE_UPDATES_AFTER_MILLIS)
                runCatching { habitCloudDataSource.get().stopRealtimeSync() }
            }
        }
    }

    private var liveUpdatesJob: Job? = null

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
            // A slow phone needs longer than that for its first screen, and this must not get in its way.
            if (isScreenOpening) {
                withTimeoutOrNull(SCREEN_OPENING_LIMIT_MILLIS) { firstUiFrameGate.await() }
                delay(LIVE_UPDATES_DELAY_MILLIS)
            }

            // Reminders and durable periodic sync, off the critical path.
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
            }
        }
    }

    private companion object {
        const val DEFERRED_INIT_FALLBACK_MILLIS = 650L
        const val SCREEN_OPENING_LIMIT_MILLIS = 10_000L
        const val LIVE_UPDATES_DELAY_MILLIS = 1_500L
        const val STOP_LIVE_UPDATES_AFTER_MILLIS = 60_000L
    }
}
