package com.virtue.habittracker.reminders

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
import com.virtue.habittracker.MainActivity
import java.time.LocalDate
import kotlin.math.abs

/**
 * Builds and posts daily motivational notifications and individual / summary habit reminders.
 */
object HabitNotificationHelper {
    const val CHANNEL_ID = "daily_habit_reminders_v2"
    private const val LEGACY_CHANNEL_ID = "daily_habit_reminders"
    private const val MOTIVATION_NOTIFICATION_ID = 8000
    private const val SUMMARY_NOTIFICATION_ID = 8001
    private const val HABIT_NOTIFICATION_BASE_ID = 8100

    private val dailyMotivationalQuotes = listOf(
        "Discipline is choosing between what you want now and what you want most. Keep building your streak!",
        "Small daily improvements over time lead to stunning results. Show up for your habits today.",
        "Your future self is watching you right now through memories. Make today a day to be proud of.",
        "Success isn't always about greatness. It's about consistency. Consistent hard work leads to greatness.",
        "We are what we repeatedly do. Excellence, then, is not an act, but a habit.",
        "Every completed habit is a vote for the person you wish to become. Cast your votes today!",
        "Motivation gets you started. Habit is what keeps you going. Stay locked in on your daily rhythm.",
        "Don't break the chain! Even 5 minutes of effort keeps your momentum alive.",
        "Master your morning, elevate your evening, and own your day with Virtue.",
        "The secret of your future is hidden in your daily routine. Take one step forward right now."
    )

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        // Remove old lower-importance channel if present
        runCatching { manager.deleteNotificationChannel(LEGACY_CHANNEL_ID) }
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Daily Motivation & Habit Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Daily motivational boosts and reminders for all your active habits."
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun getTodayMotivationalQuote(epochDay: Long = LocalDate.now().toEpochDay()): String {
        val index = abs(epochDay.toInt()) % dailyMotivationalQuotes.size
        return dailyMotivationalQuotes[index]
    }

    /**
     * Posts a single consolidated notification per reminder slot combining today's motivational
     * prompt with an expandable summary of active/pending habits, avoiding notification spam.
     */
    @SuppressLint("MissingPermission")
    fun showDailyMotivationAndHabitReminders(
        context: Context,
        activeHabitTitles: List<String>,
        pendingHabitTitles: List<String>,
        completedCount: Int,
        slot: String = HabitReminderScheduler.SLOT_EVENING
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val openAppIntent = createOpenAppPendingIntent(context)
        val quote = getTodayMotivationalQuote()
        val totalCount = activeHabitTitles.size
        val remainingCount = pendingHabitTitles.size
        val notificationManager = NotificationManagerCompat.from(context)

        // Clean up any legacy multi-notification IDs from earlier app versions.
        runCatching {
            notificationManager.cancel(MOTIVATION_NOTIFICATION_ID)
            for (i in 0..4) notificationManager.cancel(HABIT_NOTIFICATION_BASE_ID + i)
        }

        val slotPrefix = when (slot) {
            HabitReminderScheduler.SLOT_MORNING -> "✨ Morning Check-In"
            HabitReminderScheduler.SLOT_AFTERNOON -> "⚡ Midday Check-In"
            else -> "🌙 Evening Check-In"
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(com.virtue.habittracker.R.drawable.ic_notification_logo)
            .setColor(0xFFE0A97E.toInt())
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)

        if (totalCount == 0) {
            val body = "$quote\n\nTap to add a daily habit or start a guided program in Virtue."
            builder
                .setContentTitle("$slotPrefix • Today is Yours")
                .setContentText(quote)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        } else {
            val title = when {
                remainingCount == 0 -> "✅ $slotPrefix • All $totalCount Habits Complete"
                remainingCount == 1 -> "$slotPrefix • 1 Habit Left: ${pendingHabitTitles.first()}"
                else -> "$slotPrefix • $remainingCount of $totalCount Habits Left"
            }
            val collapsedText = if (remainingCount > 0) {
                "Pending: ${pendingHabitTitles.take(3).joinToString(", ")}" +
                    if (remainingCount > 3) " +${remainingCount - 3} more" else ""
            } else {
                quote
            }
            val inboxStyle = NotificationCompat.InboxStyle()
                .setBigContentTitle(title)
                .setSummaryText("$completedCount/$totalCount completed • Tap to check in")
                .addLine(quote)

            val pendingSet = pendingHabitTitles.toSet()
            val orderedHabits = pendingHabitTitles + activeHabitTitles.filterNot { it in pendingSet }
            val maxHabitLines = 5
            orderedHabits.take(maxHabitLines).forEach { habitTitle ->
                val line = if (habitTitle in pendingSet) "⏳ $habitTitle" else "✓ $habitTitle"
                inboxStyle.addLine(line)
            }
            if (orderedHabits.size > maxHabitLines) {
                inboxStyle.addLine("+${orderedHabits.size - maxHabitLines} more habits in Virtue")
            }

            builder
                .setContentTitle(title)
                .setContentText(collapsedText)
                .setStyle(inboxStyle)
        }

        runCatching {
            notificationManager.notify(SUMMARY_NOTIFICATION_ID, builder.build())
        }
        return true
    }

    private fun createOpenAppPendingIntent(context: Context): PendingIntent {
        return PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
