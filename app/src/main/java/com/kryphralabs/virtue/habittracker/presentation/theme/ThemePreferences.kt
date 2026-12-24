package com.kryphralabs.virtue.habittracker.presentation.theme

import androidx.annotation.StringRes
import com.kryphralabs.virtue.habittracker.R
import android.app.UiModeManager
import android.content.Context
import android.os.Build
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * User-selectable appearance modes for Virtue.
 * Defaults to [SYSTEM] so the sanctuary follows Android's Light/Dark theme automatically,
 * while letting members override to [LIGHT] (Champagne Alabaster) or [DARK] (Evergreen Sanctuary).
 */
enum class AppThemeMode(
    val storageKey: String,
    @param:StringRes val applyingMessage: Int
) {
    SYSTEM(
        storageKey = "system",
        applyingMessage = R.string.theme_syncing_system_appearance
    ),
    LIGHT(
        storageKey = "light",
        applyingMessage = R.string.theme_applying_champagne_alabaster
    ),
    DARK(
        storageKey = "dark",
        applyingMessage = R.string.theme_applying_evergreen_sanctuary
    );

    companion object {
        fun fromStorageKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: SYSTEM
    }
}

/**
 * Lightweight, process-wide appearance preference store backed by [android.content.SharedPreferences].
 * Exposes a reactive [StateFlow] so switching theme in Profile updates every screen and system bar
 * instantaneously with zero business-logic coupling.
 */
object ThemePreferences {
    private const val PREFS_NAME = "virtue_appearance_prefs"
    private const val KEY_THEME_MODE = "app_theme_mode_v1"

    @Volatile
    private var initialized = false
    private val themeModeFlow = MutableStateFlow(AppThemeMode.SYSTEM)

    fun observeThemeMode(context: Context): StateFlow<AppThemeMode> {
        ensureInitialized(context)
        return themeModeFlow.asStateFlow()
    }

    fun getThemeMode(context: Context): AppThemeMode {
        ensureInitialized(context)
        return themeModeFlow.value
    }

    fun setThemeMode(context: Context, mode: AppThemeMode) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(KEY_THEME_MODE, mode.storageKey) }
        initialized = true
        themeModeFlow.value = mode
        applyToSystem(context)
    }

    /**
     * Tells Android 12+ which theme the person chose, so the system launch screen matches it.
     * Older versions follow the phone's theme until the first frame.
     */
    fun applyToSystem(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val nightMode = when (getThemeMode(context)) {
            AppThemeMode.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
            AppThemeMode.LIGHT -> UiModeManager.MODE_NIGHT_NO
            AppThemeMode.DARK -> UiModeManager.MODE_NIGHT_YES
        }
        context.getSystemService(UiModeManager::class.java)?.setApplicationNightMode(nightMode)
    }

    private fun ensureInitialized(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val stored = prefs.getString(KEY_THEME_MODE, null)
            themeModeFlow.value = AppThemeMode.fromStorageKey(stored)
            initialized = true
        }
    }
}
