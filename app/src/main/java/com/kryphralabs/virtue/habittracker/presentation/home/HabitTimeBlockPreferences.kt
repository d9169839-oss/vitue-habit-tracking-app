package com.kryphralabs.virtue.habittracker.presentation.home

import androidx.annotation.StringRes
import com.kryphralabs.virtue.habittracker.R
import android.content.Context
import androidx.core.content.edit
import java.time.LocalTime
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Time-of-day rhythm buckets for organizing daily rituals on the Home Sanctuary.
 * Stored locally in SharedPreferences so existing Room schemas & sync contracts stay untouched.
 */
enum class HabitTimeBlock(
    val storageKey: String,
    @param:StringRes val label: Int,
    @param:StringRes val cadenceSubtitle: Int
) {
    MORNING("MORNING", R.string.time_block_morning, R.string.time_block_until_12_pm),
    MIDDAY("MIDDAY", R.string.time_block_midday, R.string.time_block_12_5_pm),
    EVENING("EVENING", R.string.time_block_evening, R.string.time_block_after_5_pm),
    ANYTIME("ANYTIME", R.string.time_block_anytime, R.string.time_block_flexible_rhythm);

    companion object {
        fun fromKey(key: String?): HabitTimeBlock? =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) }

        /** Returns the active time-of-day bucket based on the device's local clock. */
        fun currentForTime(now: LocalTime = LocalTime.now()): HabitTimeBlock = when {
            now.hour < 12 -> MORNING
            now.hour < 17 -> MIDDAY
            else -> EVENING
        }

        /**
         * Orders sections so the user's current time of day floats to the top,
         * followed naturally by the remaining windows and Anytime last.
         */
        fun orderedForTime(now: LocalTime = LocalTime.now()): List<HabitTimeBlock> = when (currentForTime(now)) {
            MORNING -> listOf(MORNING, MIDDAY, EVENING, ANYTIME)
            MIDDAY -> listOf(MIDDAY, EVENING, MORNING, ANYTIME)
            EVENING -> listOf(EVENING, MORNING, MIDDAY, ANYTIME)
            ANYTIME -> listOf(MORNING, MIDDAY, EVENING, ANYTIME)
        }

        /** Smart default inferred from a ritual's title/description when not explicitly assigned. */
        fun inferFromText(title: String, description: String = ""): HabitTimeBlock {
            val haystack = "$title $description".lowercase(Locale.US)
            return when {
                listOf(
                    "morning", "am ", "wake", "waking", "sunlight", "breakfast",
                    "sunrise", "dawn", "hydration", "cold shower", "spf", "make bed"
                ).any { it in haystack } -> MORNING

                listOf(
                    "evening", "pm ", "night", "sleep", "sunset", "bedtime", "before bed", "dim lights",
                    "wind down", "wind-down", "dinner", "reflect", "journal", "no screens"
                ).any { it in haystack } -> EVENING

                listOf(
                    "midday", "afternoon", "lunch", "walk", "steps", "workout",
                    "gym", "run", "focus", "deep work", "study", "stretch", "read"
                ).any { it in haystack } -> MIDDAY

                else -> ANYTIME
            }
        }
    }
}

data class HabitTimeBlockSnapshot(
    val byId: Map<String, HabitTimeBlock> = emptyMap(),
    val byTitle: Map<String, HabitTimeBlock> = emptyMap()
) {
    fun resolve(habitId: String, title: String, description: String = ""): HabitTimeBlock {
        byId[habitId]?.let { return it }
        val normalizedTitle = title.trim().lowercase(Locale.US)
        byTitle[normalizedTitle]?.let { return it }
        return HabitTimeBlock.inferFromText(title, description)
    }
}

/**
 * Lightweight local store mapping habits to Morning / Midday / Evening / Anytime blocks.
 */
object HabitTimeBlockPreferences {
    private const val PREFS_NAME = "virtue_habit_time_blocks"
    private const val PREFIX_ID = "id:"
    private const val PREFIX_TITLE = "title:"

    private val _snapshot = MutableStateFlow(HabitTimeBlockSnapshot())
    val snapshot: StateFlow<HabitTimeBlockSnapshot> = _snapshot.asStateFlow()

    @Volatile
    private var loaded = false

    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val byId = mutableMapOf<String, HabitTimeBlock>()
            val byTitle = mutableMapOf<String, HabitTimeBlock>()
            prefs.all.forEach { (rawKey, rawValue) ->
                val block = HabitTimeBlock.fromKey(rawValue as? String) ?: return@forEach
                when {
                    rawKey.startsWith(PREFIX_ID) -> byId[rawKey.removePrefix(PREFIX_ID)] = block
                    rawKey.startsWith(PREFIX_TITLE) -> byTitle[rawKey.removePrefix(PREFIX_TITLE)] = block
                }
            }
            _snapshot.value = HabitTimeBlockSnapshot(byId = byId, byTitle = byTitle)
            loaded = true
        }
    }

    fun setForHabitId(context: Context, habitId: String, block: HabitTimeBlock) {
        ensureLoaded(context)
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit { putString(PREFIX_ID + habitId, block.storageKey) }
        val current = _snapshot.value
        _snapshot.value = current.copy(byId = current.byId + (habitId to block))
    }

    fun setForTitle(context: Context, title: String, block: HabitTimeBlock) {
        ensureLoaded(context)
        val normalized = title.trim().lowercase(Locale.US)
        if (normalized.isBlank()) return
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit { putString(PREFIX_TITLE + normalized, block.storageKey) }
        val current = _snapshot.value
        _snapshot.value = current.copy(byTitle = current.byTitle + (normalized to block))
    }

    /** Clears all persisted and in-memory time-block mappings on sign-out, account switch, or deletion. */
    fun clear(context: Context) {
        synchronized(this) {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit { clear() }
            _snapshot.value = HabitTimeBlockSnapshot()
            loaded = false
        }
    }
}
