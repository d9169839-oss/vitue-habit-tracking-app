package com.kryphralabs.virtue.habittracker.presentation.onboarding

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.core.content.ContextCompat
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueCanvasBackground

private const val STEP_MILLIS = 200

/**
 * Welcome, then five short questions. Every answer goes through [onAnswers] at once, so going back,
 * rotating or losing the app keeps it. [onFinish] opens sign-up.
 */
@Composable
internal fun OnboardingFlow(
    answers: OnboardingAnswers,
    onAnswers: (OnboardingAnswers) -> Unit,
    onFinish: (OnboardingAnswers) -> Unit,
    onSignIn: () -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    var isChoosingPlan by rememberSaveable { mutableStateOf(false) }

    fun go(step: OnboardingStep, from: OnboardingAnswers = answers) = onAnswers(from.copy(step = step))
    fun finish(from: OnboardingAnswers) = onFinish(from.copy(step = OnboardingStep.READY))
    fun back() = go(OnboardingStep.entries[answers.step.ordinal - 1])
    val skip = { onFinish(answers.copy(step = OnboardingStep.SKIPPED)) }

    val askForNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        // The time is kept either way, so switching reminders on later starts from it.
        finish(answers.copy(wantsReminder = granted))
    }

    BackHandler(enabled = answers.step != OnboardingStep.WELCOME) {
        if (isChoosingPlan) isChoosingPlan = false else back()
    }

    Box(Modifier.fillMaxSize().virtueCanvasBackground()) {
        AnimatedContent(
            targetState = answers.step to isChoosingPlan,
            transitionSpec = {
                val isForward = targetState.first > initialState.first || targetState.second
                val direction = if (isForward) 1 else -1
                (slideInHorizontally(tween(STEP_MILLIS)) { direction * it / 6 } + fadeIn(tween(STEP_MILLIS))) togetherWith
                    (slideOutHorizontally(tween(STEP_MILLIS)) { -direction * it / 6 } + fadeOut(tween(STEP_MILLIS)))
            },
            label = "onboardingStep"
        ) { (step, choosingPlan) ->
            when (step) {
                OnboardingStep.WELCOME -> WelcomeStep(onStart = { go(OnboardingStep.NEED) }, onSignIn = onSignIn)
                OnboardingStep.NEED -> NeedStep(
                    selected = answers.need,
                    onSelect = { onAnswers(answers.copy(need = it)) },
                    onBack = ::back,
                    onSkip = skip,
                    onContinue = { go(OnboardingStep.TIME) }
                )
                OnboardingStep.TIME -> TimeStep(
                    slot = answers.slot,
                    minutes = answers.minutes,
                    onSlot = { onAnswers(answers.copy(slot = it)) },
                    onMinutes = { onAnswers(answers.copy(minutes = it)) },
                    onBack = ::back,
                    onSkip = skip,
                    onContinue = { go(OnboardingStep.HABITS, answers.withSuggestions(resources::getString)) }
                )
                OnboardingStep.HABITS -> HabitsStep(
                    need = answers.need,
                    habits = answers.habits,
                    onHabits = { onAnswers(answers.copy(habits = it)) },
                    onBack = ::back,
                    onSkip = skip,
                    onContinue = { go(OnboardingStep.PLAN) }
                )
                OnboardingStep.PLAN -> if (choosingPlan) {
                    PlanListStep(
                        need = answers.need,
                        onBack = { isChoosingPlan = false },
                        onSelect = {
                            onAnswers(answers.copy(planId = it.id))
                            isChoosingPlan = false
                        }
                    )
                } else {
                    PlanStep(
                        answers = answers,
                        onBack = ::back,
                        onSeeOthers = { isChoosingPlan = true },
                        onAdd = { go(OnboardingStep.REMINDER, answers.copy(wantsPlan = true)) },
                        onDecline = { go(OnboardingStep.REMINDER, answers.copy(wantsPlan = false)) }
                    )
                }
                // Sign-up covers the last two; they only show here for the moment it takes to open.
                OnboardingStep.REMINDER, OnboardingStep.READY, OnboardingStep.SKIPPED -> ReminderStep(
                    answers = answers,
                    onTime = { onAnswers(answers.copy(reminder = it)) },
                    onBack = ::back,
                    onRemind = {
                        val mustAsk = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                            PackageManager.PERMISSION_GRANTED
                        if (mustAsk) {
                            askForNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            finish(answers.copy(wantsReminder = true))
                        }
                    },
                    onDecline = { finish(answers.copy(wantsReminder = false)) }
                )
            }
        }
    }
}

/** Suggestions, plan and reminder for the answers so far. Kept as they are when those did not change. */
internal fun OnboardingAnswers.withSuggestions(text: (Int) -> String): OnboardingAnswers {
    val need = need ?: return this
    val slot = slot ?: return this
    if (habitsBasis == basis) return this
    return copy(
        habits = OnboardingSuggestions.drafts(need, slot, minutes, text),
        habitsBasis = basis,
        planId = OnboardingSuggestions.planFor(need, minutes).id,
        reminder = slot.defaultReminder
    )
}
