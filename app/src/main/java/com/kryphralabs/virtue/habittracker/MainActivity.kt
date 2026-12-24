package com.kryphralabs.virtue.habittracker

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kryphralabs.virtue.habittracker.presentation.navigation.AppNavigation
import com.kryphralabs.virtue.habittracker.presentation.theme.AppThemeMode
import com.kryphralabs.virtue.habittracker.presentation.theme.ThemePreferences
import com.kryphralabs.virtue.habittracker.presentation.theme.ThemeTransitionOverlay
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.kryphralabs.virtue.habittracker.widget.VirtueSanctuaryWidgetProvider
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var homeFocusSignal by mutableLongStateOf(0L)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        // Instant zero-fade handoff so native launch window dismisses the moment frame 1 is ready
        // (critical on Android 12+ notification launches where the OS shows a solid-color window).
        splashScreen.setOnExitAnimationListener { splashViewProvider ->
            splashViewProvider.remove()
        }
        super.onCreate(savedInstanceState)
        handleIncomingLaunchIntent(intent)
        // Covers a theme chosen before this was stored with the system.
        ThemePreferences.applyToSystem(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        // Mitigate tapjacking / malicious overlay attacks on authentication and account actions.
        window.decorView.filterTouchesWhenObscured = true
        setContent {
            val themeMode by ThemePreferences.observeThemeMode(applicationContext)
                .collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()
            var isSwitchingTheme by remember { mutableStateOf(false) }
            var pendingThemeMode by remember { mutableStateOf<AppThemeMode?>(null) }

            // Release deferred Application background sync/reminder setup only AFTER frame 1 renders,
            // preventing Hilt/Room/WorkManager contention from stalling cold or notification launches.
            LaunchedEffect(Unit) {
                withFrameNanos { }
                (application as? HabitTrackerApplication)?.notifyFirstFrameDrawn()
                runCatching { reportFullyDrawn() }
            }

            VirtueHabitTheme(
                themeMode = themeMode,
                isThemeSwitching = isSwitchingTheme,
                onThemeModeChange = { selectedMode ->
                    if (selectedMode == themeMode || isSwitchingTheme) return@VirtueHabitTheme
                    scope.launch {
                        // 1. Show the opaque loading dialog FIRST before changing any theme state.
                        pendingThemeMode = selectedMode
                        isSwitchingTheme = true
                        // Guarantee the dialog is composed and painted on screen before applying the theme.
                        withFrameNanos { }
                        withFrameNanos { }
                        delay(90L)

                        // 2. Apply the new theme completely behind the dialog in a single clean pass.
                        ThemePreferences.setThemeMode(applicationContext, selectedMode)
                        launch(Dispatchers.IO) {
                            runCatching { VirtueSanctuaryWidgetProvider.requestRefresh(applicationContext) }
                        }

                        // 3. Let the newly themed UI finish laying out & painting beneath the veil.
                        withFrameNanos { }
                        withFrameNanos { }
                        delay(110L)

                        // 4. Dismiss the dialog cleanly to reveal the fully switched Profile screen.
                        isSwitchingTheme = false
                    }
                }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(homeFocusSignal = homeFocusSignal)
                    ThemeTransitionOverlay(
                        visible = isSwitchingTheme,
                        targetMode = pendingThemeMode
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingLaunchIntent(intent)
    }

    private fun handleIncomingLaunchIntent(launchIntent: Intent?) {
        if (launchIntent == null) return
        val source = launchIntent.getStringExtra(EXTRA_LAUNCH_SOURCE)
        val isExternalShortcut = source == LAUNCH_SOURCE_NOTIFICATION ||
            source == LAUNCH_SOURCE_WIDGET ||
            launchIntent.action == ACTION_OPEN_FROM_NOTIFICATION ||
            launchIntent.action == ACTION_OPEN_FROM_WIDGET
        if (isExternalShortcut) {
            homeFocusSignal += 1L
        }
    }

    companion object {
        const val ACTION_OPEN_FROM_NOTIFICATION = "com.kryphralabs.virtue.habittracker.ACTION_OPEN_FROM_NOTIFICATION"
        const val ACTION_OPEN_FROM_WIDGET = "com.kryphralabs.virtue.habittracker.ACTION_OPEN_FROM_WIDGET"
        const val EXTRA_LAUNCH_SOURCE = "extra_launch_source"
        const val LAUNCH_SOURCE_NOTIFICATION = "notification"
        const val LAUNCH_SOURCE_WIDGET = "widget"
    }
}
