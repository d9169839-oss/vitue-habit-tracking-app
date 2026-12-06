package com.virtue.habittracker.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View
import android.widget.RemoteViews
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import com.virtue.habittracker.MainActivity
import com.virtue.habittracker.R
import com.virtue.habittracker.data.local.HabitCheckInEntity
import com.virtue.habittracker.data.local.HabitDao
import com.virtue.habittracker.data.sync.HabitSyncScheduler
import com.virtue.habittracker.presentation.theme.AppThemeMode
import com.virtue.habittracker.presentation.theme.ThemePreferences
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Interactive 1-tap Home Screen Widget for Virtue.
 * Displays today's circular mastery ring and up to 3 quick-toggle daily rituals,
 * styled automatically in Champagne Alabaster (Light) or Evergreen Sanctuary (Dark).
 */
class VirtueSanctuaryWidgetProvider : AppWidgetProvider() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WidgetEntryPoint {
        fun habitDao(): HabitDao
        fun syncScheduler(): HabitSyncScheduler
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        widgetScope.launch {
            try {
                updateWidgetsInternal(context.applicationContext, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val appContext = context.applicationContext
        when (intent.action) {
            ACTION_TOGGLE_HABIT -> {
                val habitId = intent.getStringExtra(EXTRA_HABIT_ID)?.takeIf { it.isNotBlank() } ?: return
                val pendingResult = goAsync()
                widgetScope.launch {
                    try {
                        val entryPoint = EntryPointAccessors.fromApplication(
                            appContext,
                            WidgetEntryPoint::class.java
                        )
                        val dao = entryPoint.habitDao()
                        val today = LocalDate.now().toEpochDay()
                        val existing = dao.getCheckIn(habitId, today)
                        val shouldComplete = existing == null || !existing.completed
                        if (shouldComplete) {
                            dao.saveCheckInAndQueue(
                                HabitCheckInEntity(
                                    habitId = habitId,
                                    epochDay = today,
                                    completed = true,
                                    updatedAtMillis = System.currentTimeMillis()
                                )
                            )
                        } else {
                            dao.clearCheckInAndQueue(habitId, today)
                        }
                        entryPoint.syncScheduler().enqueueSync()
                        refreshAllNow(appContext)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            ACTION_REFRESH_WIDGET -> {
                val pendingResult = goAsync()
                widgetScope.launch {
                    try {
                        refreshAllNow(appContext)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    private suspend fun refreshAllNow(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(
            ComponentName(context, VirtueSanctuaryWidgetProvider::class.java)
        )
        if (ids.isNotEmpty()) {
            updateWidgetsInternal(context, manager, ids)
        }
    }

    private suspend fun updateWidgetsInternal(
        context: Context,
        manager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context,
            WidgetEntryPoint::class.java
        )
        val dao = entryPoint.habitDao()
        val today = LocalDate.now().toEpochDay()
        val habits = dao.getActiveHabitsForDay(today)
        val checkInsByHabit = dao.getCheckInsForDay(today).associateBy { it.habitId }

        val completedCount = habits.count { checkInsByHabit[it.id]?.completed == true }
        val totalCount = habits.size
        val percent = if (totalCount == 0) 0 else (completedCount * 100) / totalCount
        val allCompleted = totalCount > 0 && completedCount == totalCount

        val isDark = resolveWidgetDarkTheme(context)
        val ringBitmap = drawMasteryRingBitmap(
            context = context,
            percent = percent,
            isDark = isDark,
            allCompleted = allCompleted
        )

        val primaryText = (if (isDark) "#F2EDE4" else "#131B16").toColorInt()
        val mutedText = (if (isDark) "#A3A89F" else "#4B554E").toColorInt()
        val hearthText = (if (isDark) "#E0A97E" else "#A65B2D").toColorInt()
        val sageText = (if (isDark) "#86BC97" else "#1D6947").toColorInt()
        val goldText = (if (isDark) "#EBD08F" else "#7A520B").toColorInt()

        val rowContainerIds = intArrayOf(R.id.widget_habit_row_1, R.id.widget_habit_row_2, R.id.widget_habit_row_3)
        val rowCheckIds = intArrayOf(R.id.widget_habit_check_1, R.id.widget_habit_check_2, R.id.widget_habit_check_3)
        val rowTitleIds = intArrayOf(R.id.widget_habit_title_1, R.id.widget_habit_title_2, R.id.widget_habit_title_3)

        val openAppIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prioritizedHabits = habits.sortedBy { checkInsByHabit[it.id]?.completed == true }.take(3)

        appWidgetIds.forEach { appWidgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_virtue_sanctuary)
            views.setInt(
                R.id.widget_root,
                "setBackgroundResource",
                if (isDark) R.drawable.bg_widget_sanctuary_dark else R.drawable.bg_widget_sanctuary_light
            )
            views.setOnClickPendingIntent(R.id.widget_header, openAppIntent)
            views.setImageViewBitmap(R.id.widget_ring_image, ringBitmap)

            views.setTextColor(R.id.widget_brand_label, if (allCompleted) goldText else hearthText)
            views.setTextColor(R.id.widget_summary_title, primaryText)
            views.setTextColor(R.id.widget_summary_subtitle, mutedText)

            views.setTextViewText(
                R.id.widget_summary_title,
                if (totalCount == 0) "Daily Sanctuary" else "$completedCount of $totalCount Honored"
            )
            views.setTextViewText(
                R.id.widget_summary_subtitle,
                when {
                    totalCount == 0 -> "Tap to plant your first ritual"
                    allCompleted -> "Every ritual honored today"
                    else -> "${totalCount - completedCount} waiting gently · Tap to honor"
                }
            )

            if (prioritizedHabits.isEmpty()) {
                views.setViewVisibility(R.id.widget_empty_hint, View.VISIBLE)
                views.setTextColor(R.id.widget_empty_hint, mutedText)
                views.setOnClickPendingIntent(R.id.widget_empty_hint, openAppIntent)
                rowContainerIds.forEach { views.setViewVisibility(it, View.GONE) }
            } else {
                views.setViewVisibility(R.id.widget_empty_hint, View.GONE)
                for (index in 0 until 3) {
                    val habit = prioritizedHabits.getOrNull(index)
                    if (habit == null) {
                        views.setViewVisibility(rowContainerIds[index], View.GONE)
                    } else {
                        val isDone = checkInsByHabit[habit.id]?.completed == true
                        views.setViewVisibility(rowContainerIds[index], View.VISIBLE)
                        views.setInt(
                            rowContainerIds[index],
                            "setBackgroundResource",
                            if (isDark) R.drawable.bg_widget_row_dark else R.drawable.bg_widget_row_light
                        )
                        views.setTextViewText(rowCheckIds[index], if (isDone) "✓" else "○")
                        views.setTextColor(rowCheckIds[index], if (isDone) sageText else hearthText)
                        views.setTextViewText(rowTitleIds[index], habit.title)
                        views.setTextColor(rowTitleIds[index], if (isDone) mutedText else primaryText)

                        val toggleIntent = Intent(context, VirtueSanctuaryWidgetProvider::class.java).apply {
                            action = ACTION_TOGGLE_HABIT
                            putExtra(EXTRA_HABIT_ID, habit.id)
                        }
                        val togglePendingIntent = PendingIntent.getBroadcast(
                            context,
                            (appWidgetId * 10) + index + 1,
                            toggleIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        views.setOnClickPendingIntent(rowContainerIds[index], togglePendingIntent)
                    }
                }
            }

            manager.updateAppWidget(appWidgetId, views)
        }
    }

    private fun resolveWidgetDarkTheme(context: Context): Boolean = when (ThemePreferences.getThemeMode(context)) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> {
            val nightModeFlags = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            nightModeFlags == Configuration.UI_MODE_NIGHT_YES
        }
    }

    private fun drawMasteryRingBitmap(
        context: Context,
        percent: Int,
        isDark: Boolean,
        allCompleted: Boolean
    ): Bitmap {
        val density = context.resources.displayMetrics.density
        val sizePx = (54f * density).toInt().coerceAtLeast(108)
        val bitmap = createBitmap(sizePx, sizePx)
        val canvas = Canvas(bitmap)
        val strokePx = 4.5f * density
        val pad = strokePx + 2f
        val rect = RectF(pad, pad, sizePx - pad, sizePx - pad)

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokePx
            color = (if (isDark) "#24302A" else "#E3DACB").toColorInt()
        }
        canvas.drawOval(rect, trackPaint)

        val arcColor = when {
            allCompleted && isDark -> "#D9B66C"
            allCompleted -> "#9C6D18"
            isDark -> "#E0A97E"
            else -> "#A65B2D"
        }.toColorInt()
        val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokePx
            strokeCap = Paint.Cap.ROUND
            color = arcColor
        }
        val sweep = (percent.coerceIn(0, 100) / 100f) * 360f
        if (sweep > 0f) {
            canvas.drawArc(rect, -90f, sweep, false, progressPaint)
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (if (isDark) "#F2EDE4" else "#131B16").toColorInt()
            textSize = 13f * density
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val textY = (sizePx / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
        canvas.drawText("$percent%", sizePx / 2f, textY, textPaint)
        return bitmap
    }

    companion object {
        private const val ACTION_TOGGLE_HABIT = "com.virtue.habittracker.widget.ACTION_TOGGLE_HABIT"
        private const val ACTION_REFRESH_WIDGET = "com.virtue.habittracker.widget.ACTION_REFRESH_WIDGET"
        private const val EXTRA_HABIT_ID = "extra_habit_id"

        private val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        /** Triggers an immediate asynchronous refresh of all placed Virtue Sanctuary widgets. */
        fun requestRefresh(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(
                ComponentName(appContext, VirtueSanctuaryWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            val intent = Intent(appContext, VirtueSanctuaryWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_WIDGET
            }
            appContext.sendBroadcast(intent)
        }
    }
}
