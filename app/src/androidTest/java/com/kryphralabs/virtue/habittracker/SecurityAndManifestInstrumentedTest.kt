package com.kryphralabs.virtue.habittracker

import android.content.ComponentName
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlock
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlockPreferences
import com.kryphralabs.virtue.habittracker.presentation.theme.AppThemeMode
import com.kryphralabs.virtue.habittracker.presentation.theme.ThemePreferences
import com.kryphralabs.virtue.habittracker.reminders.HabitReminderAlarmReceiver
import com.kryphralabs.virtue.habittracker.widget.VirtueSanctuaryWidgetActionReceiver
import com.kryphralabs.virtue.habittracker.widget.VirtueSanctuaryWidgetProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Play Store security & manifest configuration guardrails verified at runtime.
 */
@RunWith(AndroidJUnit4::class)
class SecurityAndManifestInstrumentedTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun manifestEnforcesNoBackupAndNoCleartextTraffic() {
        val appInfo = context.applicationInfo
        assertEquals(
            "android:allowBackup must be false",
            0,
            appInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP
        )
        assertEquals(
            "android:usesCleartextTraffic must be false",
            0,
            appInfo.flags and ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC
        )
    }

    @Test
    fun internalReceiversAreNotExportedWhileWidgetProviderIsExported() {
        val pm = context.packageManager

        val widgetActionReceiver = pm.getReceiverInfo(
            ComponentName(context, VirtueSanctuaryWidgetActionReceiver::class.java),
            PackageManager.GET_META_DATA
        )
        assertFalse(
            "VirtueSanctuaryWidgetActionReceiver must not be exported to third-party apps",
            widgetActionReceiver.exported
        )

        val alarmReceiver = pm.getReceiverInfo(
            ComponentName(context, HabitReminderAlarmReceiver::class.java),
            PackageManager.GET_META_DATA
        )
        assertFalse(
            "HabitReminderAlarmReceiver must not be exported",
            alarmReceiver.exported
        )

        val widgetProvider = pm.getReceiverInfo(
            ComponentName(context, VirtueSanctuaryWidgetProvider::class.java),
            PackageManager.GET_META_DATA
        )
        assertTrue(
            "VirtueSanctuaryWidgetProvider must remain exported for APPWIDGET_UPDATE",
            widgetProvider.exported
        )
    }

    @Test
    fun habitTimeBlockPreferencesPersistsAndClearsCleanly() {
        HabitTimeBlockPreferences.clear(context)
        HabitTimeBlockPreferences.setForHabitId(context, "h-42", HabitTimeBlock.EVENING)
        assertEquals(
            HabitTimeBlock.EVENING,
            HabitTimeBlockPreferences.snapshot.value.resolve("h-42", "Morning Run")
        )

        HabitTimeBlockPreferences.clear(context)
        assertEquals(
            HabitTimeBlock.MORNING,
            HabitTimeBlockPreferences.snapshot.value.resolve("h-42", "Morning Run")
        )
    }

    @Test
    fun themePreferencesPersistsSelectedMode() {
        val original = ThemePreferences.getThemeMode(context)
        try {
            ThemePreferences.setThemeMode(context, AppThemeMode.LIGHT)
            assertEquals(AppThemeMode.LIGHT, ThemePreferences.getThemeMode(context))
            ThemePreferences.setThemeMode(context, AppThemeMode.DARK)
            assertEquals(AppThemeMode.DARK, ThemePreferences.getThemeMode(context))
        } finally {
            ThemePreferences.setThemeMode(context, original)
        }
    }
}
