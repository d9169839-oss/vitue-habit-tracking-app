package com.kryphralabs.virtue.habittracker.reminders

import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.presentation.onboarding.notificationTitle
import java.time.LocalTime
import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.kryphralabs.virtue.habittracker.MainActivity

/**
 * Posts the daily check-in.
 */
object HabitNotificationHelper {
    const val CHANNEL_ID = "daily_habit_reminders_v2"
    private const val LEGACY_CHANNEL_ID = "daily_habit_reminders"
    private const val MOTIVATION_NOTIFICATION_ID = 8000
    private const val SUMMARY_NOTIFICATION_ID = 8001
    private const val HABIT_NOTIFICATION_BASE_ID = 8100

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        // Remove old lower-importance channel once if present (avoid repeated delete IPC).
        if (manager.getNotificationChannel(LEGACY_CHANNEL_ID) != null) {
            runCatching { manager.deleteNotificationChannel(LEGACY_CHANNEL_ID) }
        }
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_body)
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    /** One message per reminder time: what is left today, in one line. */
    @SuppressLint("MissingPermission")
    fun showDailyMotivationAndHabitReminders(
        context: Context,
        activeHabitTitles: List<String>,
        pendingHabitTitles: List<String>
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val notificationManager = NotificationManagerCompat.from(context)
        // Earlier versions posted one notification per habit.
        runCatching {
            notificationManager.cancel(MOTIVATION_NOTIFICATION_ID)
            for (i in 0..4) notificationManager.cancel(HABIT_NOTIFICATION_BASE_ID + i)
        }

        val others = pendingHabitTitles.size - 1
        val text = when {
            activeHabitTitles.isEmpty() -> context.getString(R.string.notification_no_habits)
            pendingHabitTitles.isEmpty() -> context.getString(R.string.notification_all_done)
            others == 0 -> context.getString(R.string.notification_one_left, pendingHabitTitles.first())
            else -> context.resources.getQuantityString(
                R.plurals.notification_more_left, others, pendingHabitTitles.first(), others
            )
        }
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_logo)
            .setColor(0xFFE0A97E.toInt())
            .setContentTitle(context.getString(notificationTitle(LocalTime.now())))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(createOpenAppPendingIntent(context))
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)

        runCatching {
            notificationManager.notify(SUMMARY_NOTIFICATION_ID, builder.build())
        }
        return true
    }

    private fun createOpenAppPendingIntent(context: Context): PendingIntent {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_OPEN_FROM_NOTIFICATION
            putExtra(MainActivity.EXTRA_LAUNCH_SOURCE, MainActivity.LAUNCH_SOURCE_NOTIFICATION)
            // SINGLE_TOP + CLEAR_TOP resumes an existing MainActivity in <50ms via onNewIntent()
            // instead of destroying and cold-recreating the Activity (which causes a blank window).
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
