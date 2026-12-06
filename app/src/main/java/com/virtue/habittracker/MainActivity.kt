package com.virtue.habittracker

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.animation.PathInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.virtue.habittracker.presentation.navigation.AppNavigation
import com.virtue.habittracker.presentation.theme.AppThemeMode
import com.virtue.habittracker.presentation.theme.ThemePreferences
import com.virtue.habittracker.presentation.theme.ThemeTransitionOverlay
import com.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.virtue.habittracker.widget.VirtueSanctuaryWidgetProvider
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        // Instant, crisp handoff from the native launch screen to Compose with zero animation lag.
        splashScreen.setOnExitAnimationListener { splashViewProvider ->
            ObjectAnimator.ofFloat(splashViewProvider.view, View.ALPHA, 1f, 0f).apply {
                interpolator = PathInterpolator(0.22f, 1f, 0.36f, 1f)
                duration = 120L
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        splashViewProvider.remove()
                    }
                })
                start()
            }
        }
        super.onCreate(savedInstanceState)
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

            VirtueHabitTheme(
                themeMode = themeMode,
                isThemeSwitching = isSwitchingTheme,
                onThemeModeChange = { selectedMode ->
                    if (selectedMode == themeMode || isSwitchingTheme) return@VirtueHabitTheme
                    scope.launch {
                        pendingThemeMode = selectedMode
                        isSwitchingTheme = true
                        // Brief beat so the user clearly sees the sanctuary implementing the new theme
                        delay(180L)
                        ThemePreferences.setThemeMode(applicationContext, selectedMode)
                        VirtueSanctuaryWidgetProvider.requestRefresh(applicationContext)
                        // Allow the 360ms animated palette crossfade to glide cleanly beneath the frosted card
                        delay(420L)
                        isSwitchingTheme = false
                    }
                }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AppNavigation()
                    ThemeTransitionOverlay(
                        visible = isSwitchingTheme,
                        targetMode = pendingThemeMode
                    )
                }
            }
        }
    }
}
