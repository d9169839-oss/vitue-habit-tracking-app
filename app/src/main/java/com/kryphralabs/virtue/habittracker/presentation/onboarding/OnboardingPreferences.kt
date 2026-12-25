package com.kryphralabs.virtue.habittracker.presentation.onboarding

import android.content.Context
import androidx.core.content.edit
import com.kryphralabs.virtue.habittracker.presentation.home.HabitTimeBlock
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/** Onboarding answers and first-visit flags, stored on this phone. */
object OnboardingPreferences {
    private const val PREFS_NAME = "virtue_user_onboarding_prefs"
    private const val KEY_WELCOME_SEEN = "completed_welcome_onboarding_v1"
    private const val KEY_RECOMMENDED_PROGRAM_PREFIX = "recommended_program_"
    private const val KEY_ANSWERS = "onboarding_answers_v2"
    private const val KEY_FIRST_VISIT_PREFIX = "first_visit_"

    private val _answers = MutableStateFlow<OnboardingAnswers?>(null)

    @Volatile
    private var answersLoaded = false

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Reads everything off the main thread so the first frame never waits for the disk. */
    fun warmCache(context: Context) {
        answers(context)
    }

    /** True once somebody has signed in on this phone. They get "Welcome back" instead of the welcome. */
    fun hasSeenWelcomeOnboarding(context: Context): Boolean = prefs(context).getBoolean(KEY_WELCOME_SEEN, false)

    fun markWelcomeOnboardingSeen(context: Context) {
        if (!hasSeenWelcomeOnboarding(context)) prefs(context).edit { putBoolean(KEY_WELCOME_SEEN, true) }
    }

    fun answers(context: Context): StateFlow<OnboardingAnswers?> {
        if (!answersLoaded) {
            synchronized(this) {
                if (!answersLoaded) {
                    _answers.value = decode(prefs(context).getString(KEY_ANSWERS, null))
                    answersLoaded = true
                }
            }
        }
        return _answers.asStateFlow()
    }

    fun saveAnswers(context: Context, answers: OnboardingAnswers) {
        answers(context)
        _answers.value = answers
        prefs(context).edit { putString(KEY_ANSWERS, encode(answers)) }
    }

    fun clearAnswers(context: Context) {
        answers(context)
        _answers.value = null
        prefs(context).edit { remove(KEY_ANSWERS) }
    }

    /** The one tip on Home, shown until it is closed or the first habit is done. */
    fun isFirstVisit(context: Context, userId: String): Boolean =
        prefs(context).getBoolean(KEY_FIRST_VISIT_PREFIX + userId, false)

    fun setFirstVisit(context: Context, userId: String, isFirst: Boolean) = prefs(context).edit {
        if (isFirst) putBoolean(KEY_FIRST_VISIT_PREFIX + userId, true) else remove(KEY_FIRST_VISIT_PREFIX + userId)
    }

    fun saveRecommendedProgramForUser(context: Context, userId: String, templateId: String) =
        prefs(context).edit { putString(KEY_RECOMMENDED_PROGRAM_PREFIX + userId, templateId) }

    fun getRecommendedProgramForUser(context: Context, userId: String?): String? =
        prefs(context).getString(KEY_RECOMMENDED_PROGRAM_PREFIX + (userId ?: "guest"), null)?.takeIf { it.isNotBlank() }

    fun clearMemoryCache() {
        _answers.value = null
        answersLoaded = false
    }

    private fun encode(answers: OnboardingAnswers): String = JSONObject().apply {
        put("step", answers.step.name)
        put("need", answers.need?.name)
        put("slot", answers.slot?.name)
        put("minutes", answers.minutes)
        put("habitsBasis", answers.habitsBasis)
        put("planId", answers.planId)
        put("wantsPlan", answers.wantsPlan)
        put("reminder", answers.reminder?.toString())
        put("wantsReminder", answers.wantsReminder)
        put("isNewAccount", answers.isNewAccount)
        put("habits", JSONArray().apply {
            answers.habits.forEach { habit ->
                put(JSONObject().apply {
                    put("title", habit.title)
                    put("block", habit.block.storageKey)
                    put("minutes", habit.minutes)
                    put("isChosen", habit.isChosen)
                })
            }
        })
    }.toString()

    private fun decode(raw: String?): OnboardingAnswers? = raw?.let {
        runCatching {
            val json = JSONObject(it)
            fun text(key: String) = json.optString(key).takeIf(String::isNotBlank)
            val habits = json.getJSONArray("habits")
            OnboardingAnswers(
                step = OnboardingStep.valueOf(json.getString("step")),
                need = text("need")?.let(OnboardingNeed::valueOf),
                slot = text("slot")?.let(OnboardingSlot::valueOf),
                minutes = json.getInt("minutes"),
                habits = List(habits.length()) { index ->
                    val habit = habits.getJSONObject(index)
                    DraftHabit(
                        title = habit.getString("title"),
                        block = HabitTimeBlock.fromKey(habit.getString("block")) ?: HabitTimeBlock.ANYTIME,
                        minutes = habit.optInt("minutes").takeIf { value -> value > 0 },
                        isChosen = habit.getBoolean("isChosen")
                    )
                },
                habitsBasis = text("habitsBasis"),
                planId = text("planId"),
                wantsPlan = json.getBoolean("wantsPlan"),
                reminder = text("reminder")?.let(LocalTime::parse),
                wantsReminder = json.getBoolean("wantsReminder"),
                isNewAccount = json.getBoolean("isNewAccount")
            )
        }.getOrNull()
    }
}
