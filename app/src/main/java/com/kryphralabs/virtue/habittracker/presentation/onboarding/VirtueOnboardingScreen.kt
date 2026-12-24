package com.kryphralabs.virtue.habittracker.presentation.onboarding

import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalResources
import com.kryphralabs.virtue.habittracker.R
import androidx.compose.ui.res.pluralStringResource
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLuxury
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueCanvasBackground
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueGlassCard
import org.json.JSONArray
import org.json.JSONObject

/**
 * Manages onboarding state across installs and signed-in accounts:
 * 1. Device-level pre-auth Welcome Onboarding flag + personalized sanctuary draft.
 * 2. Per-user completion flag & recommended guided program match.
 */
object OnboardingPreferences {
    private const val PREFS_NAME = "virtue_user_onboarding_prefs"
    private const val KEY_WELCOME_SEEN = "completed_welcome_onboarding_v1"
    private const val KEY_PREFIX = "completed_onboarding_"
    private const val KEY_RECOMMENDED_PROGRAM_PREFIX = "recommended_program_"
    private const val KEY_PENDING_DRAFT_JSON = "pending_sanctuary_draft_v1"

    @Volatile
    private var cachedWelcomeSeen: Boolean? = null

    @Volatile
    private var cachedPendingDraftLoaded: Boolean = false

    @Volatile
    private var cachedPendingDraft: OnboardingSanctuaryDraft? = null

    private val cachedUserCompletion = java.util.concurrent.ConcurrentHashMap<String, Boolean>()
    private val cachedUserRecommendedProgram = java.util.concurrent.ConcurrentHashMap<String, String>()

    /** Pre-warms SharedPreferences on an IO thread so first-frame UI routing never blocks on disk I/O. */
    fun warmCache(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        cachedWelcomeSeen = prefs.getBoolean(KEY_WELCOME_SEEN, false)
        prefs.all.forEach { (key, value) ->
            when {
                key.startsWith(KEY_PREFIX) && value is Boolean -> cachedUserCompletion[key] = value
                key.startsWith(KEY_RECOMMENDED_PROGRAM_PREFIX) && value is String -> {
                    cachedUserRecommendedProgram[key] = value
                }
            }
        }
        cachedPendingDraft = decodeDraft(prefs.getString(KEY_PENDING_DRAFT_JSON, null))
        cachedPendingDraftLoaded = true
    }

    fun hasSeenWelcomeOnboarding(context: Context): Boolean {
        cachedWelcomeSeen?.let { return it }
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_WELCOME_SEEN, false).also { cachedWelcomeSeen = it }
    }

    fun markWelcomeOnboardingSeen(context: Context) {
        if (cachedWelcomeSeen == true) return
        cachedWelcomeSeen = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_WELCOME_SEEN, true).apply()
    }

    fun hasCompletedOnboarding(context: Context, userId: String?): Boolean {
        val key = KEY_PREFIX + (userId?.takeIf { it.isNotBlank() } ?: "guest")
        cachedUserCompletion[key]?.let { return it }
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(key, false).also { cachedUserCompletion[key] = it }
    }

    fun markOnboardingCompleted(context: Context, userId: String?) {
        val key = KEY_PREFIX + (userId?.takeIf { it.isNotBlank() } ?: "guest")
        if (cachedUserCompletion[key] == true) return
        cachedUserCompletion[key] = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(key, true).apply()
    }

    fun savePendingDraft(context: Context, draft: OnboardingSanctuaryDraft) {
        cachedPendingDraft = draft
        cachedPendingDraftLoaded = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_PENDING_DRAFT_JSON, encodeDraft(draft)).apply()
    }

    fun getPendingDraft(context: Context): OnboardingSanctuaryDraft? {
        if (cachedPendingDraftLoaded) return cachedPendingDraft
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val decoded = decodeDraft(prefs.getString(KEY_PENDING_DRAFT_JSON, null))
        cachedPendingDraft = decoded
        cachedPendingDraftLoaded = true
        return decoded
    }

    fun clearPendingDraft(context: Context) {
        cachedPendingDraft = null
        cachedPendingDraftLoaded = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_PENDING_DRAFT_JSON).apply()
    }

    fun saveRecommendedProgramForUser(context: Context, userId: String?, templateId: String?) {
        val cleanId = templateId?.takeIf { it.isNotBlank() } ?: return
        val key = KEY_RECOMMENDED_PROGRAM_PREFIX + (userId?.takeIf { it.isNotBlank() } ?: "guest")
        cachedUserRecommendedProgram[key] = cleanId
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(key, cleanId).apply()
    }

    fun getRecommendedProgramForUser(context: Context, userId: String?): String? {
        val key = KEY_RECOMMENDED_PROGRAM_PREFIX + (userId?.takeIf { it.isNotBlank() } ?: "guest")
        cachedUserRecommendedProgram[key]?.let { return it }
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(key, null)?.takeIf { it.isNotBlank() }
        if (saved != null) cachedUserRecommendedProgram[key] = saved
        return saved
    }

    fun clearMemoryCache() {
        cachedWelcomeSeen = null
        cachedPendingDraft = null
        cachedPendingDraftLoaded = false
        cachedUserCompletion.clear()
        cachedUserRecommendedProgram.clear()
    }

    private fun encodeDraft(draft: OnboardingSanctuaryDraft): String {
        val obj = JSONObject()
        obj.put("focusAreaIds", JSONArray(draft.focusAreaIds))
        val habitsArray = JSONArray()
        draft.starterHabits.forEach { (title, description) ->
            habitsArray.put(JSONObject().apply {
                put("title", title)
                put("description", description)
            })
        }
        obj.put("starterHabits", habitsArray)
        obj.put("recommendedProgramId", draft.recommendedProgramId ?: "")
        obj.put("reminderCadence", draft.reminderCadence.id)
        obj.put("completedPreAuthSetup", draft.completedPreAuthSetup)
        return obj.toString()
    }

    private fun decodeDraft(raw: String?): OnboardingSanctuaryDraft? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val obj = JSONObject(raw)
            val focusArray = obj.optJSONArray("focusAreaIds") ?: JSONArray()
            val focusIds = buildList {
                for (i in 0 until focusArray.length()) {
                    val value = focusArray.optString(i)
                    if (value.isNotBlank()) add(value)
                }
            }
            val habitsArray = obj.optJSONArray("starterHabits") ?: JSONArray()
            val habits = buildList {
                for (i in 0 until habitsArray.length()) {
                    val item = habitsArray.optJSONObject(i) ?: continue
                    val title = item.optString("title")
                    val description = item.optString("description")
                    if (title.isNotBlank()) add(title to description)
                }
            }
            OnboardingSanctuaryDraft(
                focusAreaIds = focusIds,
                starterHabits = habits,
                recommendedProgramId = obj.optString("recommendedProgramId").takeIf { it.isNotBlank() },
                reminderCadence = OnboardingReminderCadence.fromId(obj.optString("reminderCadence")),
                completedPreAuthSetup = obj.optBoolean("completedPreAuthSetup", true)
            )
        }.getOrNull()
    }
}

/**
 * Concise, warm 2-step Quick Guide & Starter Ritual Picker accessible anytime from Profile.
 * Closing or skipping never silently adds unselected rituals.
 */
@Composable
fun VirtueOnboardingScreen(
    userDisplayName: String,
    existingHabitCount: Int,
    onCreateStarterHabit: (title: String, description: String) -> Unit,
    onFinishOnboarding: (openProgramsTab: Boolean) -> Unit
) {
    var currentStep by remember { mutableIntStateOf(0) }
    val totalSteps = 2

    BackHandler(enabled = currentStep > 0) {
        currentStep--
    }

    val resources = LocalResources.current
    val starterCatalog = OnboardingRecommendations.universalStarterHabits
    // Never auto-commit habits if the user closes/skips; only pre-select on step 1 if they explicitly save.
    val selectedStarters = remember {
        mutableStateListOf<Int>().apply {
            if (existingHabitCount == 0) {
                add(starterCatalog[0].title)
                add(starterCatalog[1].title)
            }
        }
    }

    fun saveAndFinish(openPrograms: Boolean) {
        selectedStarters.forEach { selectedTitle ->
            val template = starterCatalog.firstOrNull { it.title == selectedTitle }
            if (template != null) {
                onCreateStarterHabit(resources.getString(template.title), resources.getString(template.description))
            }
        }
        onFinishOnboarding(openPrograms)
    }

    val isDark = VirtueLuxury.isDark
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .virtueCanvasBackground()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        val isCompactHeight = maxHeight < 700.dp
        val horizontalPad = if (maxWidth < 360.dp) 16.dp else 22.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar: Stepper + Close (Closing never silently creates habits)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPad, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(totalSteps) { index ->
                        val isSelected = index == currentStep
                        val isCompleted = index < currentStep
                        val pillWidth by animateDpAsState(
                            targetValue = if (isSelected) 32.dp else 10.dp,
                            animationSpec = tween(250),
                            label = "guideDotWidth"
                        )
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(pillWidth)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    when {
                                        isSelected -> VirtueLuxury.Hearth
                                        isCompleted -> VirtueLuxury.BotanicalSage
                                        else -> VirtueLuxury.ElevatedSurface
                                    }
                                )
                                .clickable { currentStep = index }
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "0${currentStep + 1} / 0$totalSteps",
                        color = VirtueLuxury.HearthGlow,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp
                    )
                }

                TextButton(
                    onClick = { onFinishOnboarding(false) }
                ) {
                    Text(
                        text = stringResource(R.string.guide_close),
                        color = VirtueLuxury.StoneMuted,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "quickGuideStepContent"
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = horizontalPad, vertical = if (isCompactHeight) 6.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (step) {
                        0 -> QuickGuideOverviewStep(userDisplayName = userDisplayName)
                        else -> QuickStarterRitualsStep(
                            templates = starterCatalog,
                            selectedTitles = selectedStarters,
                            onToggleStarter = { title ->
                                if (selectedStarters.contains(title)) {
                                    selectedStarters.remove(title)
                                } else {
                                    selectedStarters.add(title)
                                }
                            }
                        )
                    }
                }
            }

            // Bottom Dock
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = VirtueLuxury.SmokedSurface,
                border = BorderStroke(1.dp, VirtueLuxury.GlassBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPad, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (currentStep > 0) {
                            IconButton(
                                onClick = { currentStep-- },
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(VirtueLuxury.ElevatedSurface, RoundedCornerShape(16.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.guide_previous_step),
                                    tint = VirtueLuxury.AlabasterText
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (currentStep < totalSteps - 1) {
                                    currentStep++
                                } else {
                                    saveAndFinish(openPrograms = false)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VirtueLuxury.Hearth,
                                contentColor = VirtueLuxury.OnHearth
                            )
                        ) {
                            Text(
                                text = when {
                                    currentStep == 0 -> stringResource(R.string.guide_browse_quick_starter_habits)
                                    selectedStarters.isNotEmpty() -> pluralStringResource(R.plurals.guide_add_habits, selectedStarters.size, selectedStarters.size)
                                    else -> stringResource(R.string.guide_return_home)
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = 0.2.sp
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (currentStep == totalSteps - 1) {
                        TextButton(
                            onClick = { saveAndFinish(openPrograms = true) },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = stringResource(R.string.guide_or_explore_12_guided_wellness),
                                color = VirtueLuxury.HearthGlow,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickGuideOverviewStep(userDisplayName: String) {
    val firstName = userDisplayName.trim().substringBefore(" ")
        .takeIf { it.isNotBlank() && !it.equals("Virtue", ignoreCase = true) }

    OnboardingEyebrowBadge(
        text = stringResource(R.string.guide_how_virtue_works),
        accentColor = VirtueLuxury.Hearth
    )

    Text(
        text = if (firstName != null) {
            stringResource(R.string.guide_welcome_calmer_way_stay_consistent, firstName)
        } else {
            stringResource(R.string.guide_calmer_way_stay_consistent)
        },
        style = MaterialTheme.typography.headlineMedium,
        color = VirtueLuxury.AlabasterText,
        lineHeight = 36.sp
    )

    Text(
        text = stringResource(R.string.guide_virtue_brings_together_gentle_daily),
        style = MaterialTheme.typography.bodyMedium,
        color = VirtueLuxury.StoneMuted,
        lineHeight = 22.sp
    )

    val isDark = VirtueLuxury.isDark
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isDark) Modifier else Modifier.virtueGlassCard(shape = RoundedCornerShape(24.dp))),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = if (isDark) BorderStroke(1.dp, VirtueLuxury.GlassBorder) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isDark) Modifier.background(VirtueLuxury.HeroCardGradient) else Modifier)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.guide_three_simple_ways_use_virtue),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = VirtueLuxury.Hearth,
                letterSpacing = 1.5.sp
            )

            OnboardingFeatureRow(
                icon = Icons.Filled.CheckCircle,
                tint = VirtueLuxury.BotanicalSage,
                title = stringResource(R.string.guide_swipe_right_honor_swipe_left),
                subtitle = stringResource(R.string.guide_check_off_ritual_one_tap)
            )

            OnboardingFeatureRow(
                icon = Icons.Filled.FitnessCenter,
                tint = VirtueLuxury.Hearth,
                title = stringResource(R.string.guide_12_guided_wellness_plans),
                subtitle = stringResource(R.string.guide_follow_30_90_day_plans)
            )

            OnboardingFeatureRow(
                icon = Icons.Filled.Insights,
                tint = VirtueLuxury.HearthGlow,
                title = stringResource(R.string.guide_kind_progress_private_sync),
                subtitle = stringResource(R.string.guide_watch_weekly_rhythm_grow_history)
            )

            OnboardingFeatureRow(
                icon = Icons.Filled.Favorite,
                tint = VirtueLuxury.BotanicalSage,
                title = stringResource(R.string.guide_no_guilt_ever),
                subtitle = stringResource(R.string.guide_progress_never_all_or_nothing)
            )
        }
    }
}

@Composable
private fun QuickStarterRitualsStep(
    templates: List<StarterHabitTemplate>,
    selectedTitles: List<Int>,
    onToggleStarter: (Int) -> Unit
) {
    OnboardingEyebrowBadge(
        text = stringResource(R.string.guide_quick_starter_habits),
        accentColor = VirtueLuxury.BotanicalSage
    )

    Text(
        text = stringResource(R.string.guide_add_tiny_habit_one_tap),
        style = MaterialTheme.typography.headlineMedium,
        color = VirtueLuxury.AlabasterText,
        lineHeight = 34.sp
    )

    Text(
        text = stringResource(R.string.guide_tap_any_1_10_minute),
        style = MaterialTheme.typography.bodyMedium,
        color = VirtueLuxury.StoneMuted,
        lineHeight = 21.sp
    )

    val isDark = VirtueLuxury.isDark
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isDark) Modifier else Modifier.virtueGlassCard(shape = RoundedCornerShape(22.dp))),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) VirtueLuxury.SmokedCard else Color.Transparent),
        border = if (isDark) BorderStroke(1.dp, VirtueLuxury.GlassBorder) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.guide_low_friction_rituals),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VirtueLuxury.Hearth,
                    letterSpacing = 1.4.sp
                )
                Text(
                    text = stringResource(R.string.guide_selected, selectedTitles.size),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VirtueLuxury.BotanicalSage
                )
            }

            templates.forEach { template ->
                val isSelected = selectedTitles.contains(template.title)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onToggleStarter(template.title) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) VirtueLuxury.SageContainer else VirtueLuxury.ElevatedSurface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) VirtueLuxury.BotanicalSage.copy(alpha = 0.65f) else VirtueLuxury.GlassBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (isSelected) {
                                Icons.Filled.CheckCircle
                            } else {
                                Icons.Filled.AddCircleOutline
                            },
                            contentDescription = null,
                            tint = if (isSelected) VirtueLuxury.BotanicalSage else VirtueLuxury.StoneMuted,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(template.title),
                                color = VirtueLuxury.AlabasterText,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = stringResource(template.description),
                                color = VirtueLuxury.StoneMuted,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VirtueLuxury.HearthContainer,
                            border = BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = stringResource(template.durationLabel),
                                color = VirtueLuxury.HearthGlow,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingEyebrowBadge(
    text: String,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = accentColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.38f))
    ) {
        Text(
            text = text,
            color = accentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun OnboardingFeatureRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(tint.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                color = VirtueLuxury.AlabasterText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Text(
                text = subtitle,
                color = VirtueLuxury.StoneMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}
