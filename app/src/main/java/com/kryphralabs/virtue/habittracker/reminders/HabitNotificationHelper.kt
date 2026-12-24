package com.kryphralabs.virtue.habittracker.reminders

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
        "One small promise kept today is more than enough. Show up gently.",
        "Progress isn't all-or-nothing. Even two calm minutes keep your rhythm alive.",
        "Need a slower pace today? Take a gentle rest day — your momentum is safe.",
        "Breathe first, drop your shoulders, then pick the easiest ritual on your list.",
        "Small, steady habits quietly reshape how your days feel. Start light today.",
        "Be kind to yourself today — consistency grows from care, never guilt.",
        "You don't need a perfect day. One tiny step forward still counts.",
        "Pause for a quiet moment with yourself. Your calm space is ready whenever you are.",
        "Honor your energy today — whether that means a full ritual or gentle rest.",
        "Every calm check-in is a quiet vote for the life you want to feel at home in."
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
        // Remove old lower-importance channel once if present (avoid repeated delete IPC).
        if (manager.getNotificationChannel(LEGACY_CHANNEL_ID) != null) {
            runCatching { manager.deleteNotificationChannel(LEGACY_CHANNEL_ID) }
        }
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Gentle Daily Check-Ins & Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Calm daily reflections and gentle reminders for your active rituals."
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
            HabitReminderScheduler.SLOT_AFTERNOON -> "🌿 Midday Pause"
            else -> "🌙 Evening Check-In"
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(com.kryphralabs.virtue.habittracker.R.drawable.ic_notification_logo)
            .setColor(0xFFE0A97E.toInt())
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)

        if (totalCount == 0) {
            val body = "$quote\n\nTap to add a tiny daily ritual or explore a guided plan in Virtue."
            builder
                .setContentTitle("$slotPrefix • A quiet moment for you")
                .setContentText(quote)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        } else {
            val title = when {
                remainingCount == 0 -> "✅ $slotPrefix • All $totalCount Rituals Honored"
                remainingCount == 1 -> "$slotPrefix • 1 Gentle Ritual: ${pendingHabitTitles.first()}"
                else -> "$slotPrefix • $remainingCount Gentle Rituals Waiting"
            }
            val collapsedText = if (remainingCount > 0) {
                "Waiting: ${pendingHabitTitles.take(3).joinToString(", ")}" +
                    if (remainingCount > 3) " +${remainingCount - 3} more" else ""
            } else {
                quote
            }
            val inboxStyle = NotificationCompat.InboxStyle()
                .setBigContentTitle(title)
                .setSummaryText("$completedCount/$totalCount honored • Tap to check in or rest")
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
