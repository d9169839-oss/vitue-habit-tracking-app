package com.virtue.habittracker.presentation.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.autofill.contentType
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalAutofillManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.virtue.habittracker.R
import com.virtue.habittracker.presentation.PrivacyAndHealthPolicyDialog
import com.virtue.habittracker.presentation.hasValidatedInternet
import com.virtue.habittracker.presentation.onboarding.OnboardingSanctuaryDraft
import com.virtue.habittracker.presentation.rememberInternetConnectivity
import com.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.virtue.habittracker.presentation.theme.VirtueLuxury
import com.virtue.habittracker.presentation.theme.virtueCanvasBackground
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val AuthBg: Color
    @Composable @ReadOnlyComposable get() = VirtueLuxury.ForestNight
private val AuthGold: Color
    @Composable @ReadOnlyComposable get() = VirtueLuxury.Hearth
private val AuthGoldBright: Color
    @Composable @ReadOnlyComposable get() = VirtueLuxury.HearthGlow
private val AuthText: Color
    @Composable @ReadOnlyComposable get() = VirtueLuxury.AlabasterText
private val AuthMuted: Color
    @Composable @ReadOnlyComposable get() = VirtueLuxury.StoneMuted

// High-contrast accessible secondary copy (exceeds WCAG AA on both Dark & Light canvases)
private val AuthFooterText: Color
    @Composable @ReadOnlyComposable get() =
        if (VirtueLuxury.isDark) Color(0xFFB8BDB4) else Color(0xFF4D5750)

// Quiet-luxury tonal surface hierarchy (Linear / Oura elevation without harsh outlines)
private val InputFillUnfocused: Color
    @Composable @ReadOnlyComposable get() =
        if (VirtueLuxury.isDark) Color(0xFF141B17) else Color(0xCCFFFFFF)
private val InputFillFocused: Color
    @Composable @ReadOnlyComposable get() =
        if (VirtueLuxury.isDark) Color(0xFF19221D) else Color(0xF5FFFFFF)
private val InputHairlineBorder: Color
    @Composable @ReadOnlyComposable get() =
        if (VirtueLuxury.isDark) Color(0x1AF2EDE4) else Color(0xD9FFFFFF)
private val SegmentedTrackSurface: Color
    @Composable @ReadOnlyComposable get() =
        if (VirtueLuxury.isDark) Color(0xFF121815) else Color(0x99FFFFFF)
private val SegmentedTrackBorder: Color
    @Composable @ReadOnlyComposable get() =
        if (VirtueLuxury.isDark) Color(0x1FF2EDE4) else Color(0xE0FFFFFF)
private val SageReadyText: Color
    @Composable @ReadOnlyComposable get() =
        if (VirtueLuxury.isDark) Color(0xFFA7D6B6) else VirtueLuxury.BotanicalSage
private val TerracottaSoftText: Color
    @Composable @ReadOnlyComposable get() =
        if (VirtueLuxury.isDark) Color(0xFFF3B3AB) else VirtueLuxury.TerracottaError

// Luminous Hearth gradient tuned for high WCAG contrast in both Dark (espresso ink) and Light (ivory ink)
private val HearthPrimaryGradient: Brush
    @Composable @ReadOnlyComposable get() = if (VirtueLuxury.isDark) {
        Brush.horizontalGradient(
            colors = listOf(
                Color(0xFFF7DEC0),
                Color(0xFFEDC096),
                Color(0xFFE4AE80)
            )
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(
                Color(0xFFC47342),
                Color(0xFFB36538),
                Color(0xFF9F542A)
            )
        )
    }
private val HearthPrimaryInk: Color
    @Composable @ReadOnlyComposable get() =
        if (VirtueLuxury.isDark) Color(0xFF1D0E05) else Color(0xFFFFFBF7)

// Official Google Sign-In Light & Dark button styling tokens
private val GoogleLightSurface = Color(0xFFF8F6F2)
private val GoogleLightInk = Color(0xFF1F1F1F)
private val GoogleDarkSurface = Color(0xFF131916)
private val GoogleDarkBorder = Color(0xFF8E918F)
private val GoogleDarkInk = Color(0xFFE3E3E3)

private const val OFFLINE_ERROR_MESSAGE = "You're offline. Connect to the internet and try again."

internal enum class AuthFormMode { SIGN_IN, SIGN_UP }

/**
 * Flagship authentication gateway:
 * - Brand wordmark & enlarged high-contrast tagline positioned FIRST at the top.
 * - Bold, zoomed looping video hero bleeding cleanly from the top edge into the action dock
 *   with zero clipped-box transition artifacts.
 * - Direct, card-free bottom action dock (no box-inside-box clutter) with a single official
 *   Google primary CTA ("Continue with Google") and an outlined secondary ("Continue with email").
 * - Complete loading, error, and live offline states + WCAG-compliant 48dp+ touch targets.
 */
@Composable
fun AuthGatewayScreen(
    state: AuthUiState,
    vm: AuthViewModel,
    onContinueWithEmail: () -> Unit,
    onGoogle: (String) -> Unit,
    pendingDraft: OnboardingSanctuaryDraft? = null,
    credentialProvider: GoogleCredentialProvider? = null
) {
    val isOnline = rememberInternetConnectivity()
    AuthGatewayContent(
        state = state,
        isOnline = isOnline,
        pendingDraft = pendingDraft,
        onContinueWithEmail = onContinueWithEmail,
        onGoogle = onGoogle,
        onError = vm::showError,
        credentialProvider = credentialProvider
    )
}

@Composable
internal fun AuthGatewayContent(
    state: AuthUiState,
    isOnline: Boolean = true,
    pendingDraft: OnboardingSanctuaryDraft? = null,
    onContinueWithEmail: () -> Unit,
    onGoogle: (String) -> Unit,
    onError: (String) -> Unit,
    credentialProvider: GoogleCredentialProvider? = null
) {
    val context = LocalContext.current
    val provider = credentialProvider ?: remember(context) { GoogleCredentialClient(context) }
    val scope = rememberCoroutineScope()
    var policyDialogSection by remember { mutableStateOf<Int?>(null) }
    var isFetchingGoogleToken by remember { mutableStateOf(false) }
    val isBusy = state.isLoading || isFetchingGoogleToken

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .virtueCanvasBackground()
    ) {
        val horizontalPadding = when {
            maxWidth >= 600.dp -> 32.dp
            maxWidth < 360.dp -> 18.dp
            else -> 24.dp
        }
        val screenHeight = maxHeight
        val isCompactHeight = screenHeight < 680.dp

        // Vertical sanctuary layout:
        // 1. Centered looping video hero at the top/center (~60–65% of screen), with 4.dp padding
        //    below the top system bar and 4.dp padding above the app logo text
        // 2. Brand logo text directly below the video and above the action buttons
        // 3. Direct bottom action dock with Google primary CTA, Email secondary CTA, and legal links
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero video stage above the app logo text: 4.dp from top system bar & 4.dp from logo text
            val isDark = VirtueLuxury.isDark
            val videoTheaterShape = RoundedCornerShape(26.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 4.dp, bottom = 4.dp)
                    .then(if (isDark) Modifier else Modifier.padding(horizontal = horizontalPadding)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = screenHeight * 0.65f)
                        .fillMaxHeight()
                        .then(
                            if (isDark) {
                                Modifier
                            } else {
                                Modifier
                                    .shadow(
                                        elevation = 10.dp,
                                        shape = videoTheaterShape,
                                        ambientColor = Color(0xFF1B2620).copy(alpha = 0.20f),
                                        spotColor = Color(0xFF1B2620).copy(alpha = 0.25f)
                                    )
                                    .clip(videoTheaterShape)
                                    .background(Color(0xFF0C110F))
                                    .border(1.dp, VirtueLuxury.GlassBorderStrong, videoTheaterShape)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    LoopingBackgroundVideo(
                        rawResId = R.raw.login_loop,
                        modifier = Modifier.fillMaxSize(),
                        scaleMode = VideoScaleMode.FIT_CENTER,
                        defaultAspectRatio = 1080f / 1350f,
                        edgeFadeColor = if (isDark) AuthBg else Color(0xFF0C110F)
                    )
                }
            }

            // Brand logo text positioned directly below the video and on top of the buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .padding(horizontal = horizontalPadding)
                    .padding(bottom = if (isCompactHeight) 10.dp else 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 3.dp else 4.dp)
            ) {
                Text(
                    text = "VIRTUE",
                    color = AuthText,
                    fontFamily = VirtueLuxury.EditorialSerif,
                    fontSize = if (isCompactHeight) 24.sp else 27.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 7.sp
                )
                Text(
                    text = "HEAL · GROW · BECOME",
                    color = AuthGoldBright,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.6.sp
                )
                Text(
                    text = if (pendingDraft?.completedPreAuthSetup == true) {
                        "Your calm space is ready. Sign in to save it."
                    } else {
                        "Calm daily rituals, built to last."
                    },
                    color = AuthText.copy(alpha = 0.86f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Center
                )
                if (pendingDraft?.completedPreAuthSetup == true) {
                    val habitCount = pendingDraft.starterHabits.size
                    val focusLabel = pendingDraft.primaryFocus?.title
                    val summaryLabel = when {
                        habitCount > 0 && focusLabel != null ->
                            "$habitCount gentle ritual${if (habitCount == 1) "" else "s"} · $focusLabel plan ready"
                        habitCount > 0 ->
                            "$habitCount gentle starter ritual${if (habitCount == 1) "" else "s"} ready"
                        focusLabel != null ->
                            "$focusLabel plan matched & waiting"
                        else ->
                            "Personal sanctuary ready to save"
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VirtueLuxury.SageContainer.copy(alpha = 0.80f),
                        border = BorderStroke(1.dp, VirtueLuxury.BotanicalSage.copy(alpha = 0.50f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = SageReadyText,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = summaryLabel,
                                color = SageReadyText,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Bottom action dock (no redundant card wrapper — clean hierarchy & generous tap targets)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .padding(horizontal = horizontalPadding)
                    .padding(bottom = if (isCompactHeight) 4.dp else 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 12.dp)
            ) {
                AuthStatusBanners(
                    state = state,
                    isOnline = isOnline
                )

                // Single Primary CTA: Google Sign-In (Official Light pill, 54dp height)
                GooglePrimaryButton(
                    loading = isBusy,
                    enabled = !isBusy,
                    onClick = {
                        if (!hasValidatedInternet(context)) {
                            onError(OFFLINE_ERROR_MESSAGE)
                            return@GooglePrimaryButton
                        }
                        scope.launch {
                            isFetchingGoogleToken = true
                            try {
                                val idToken = provider.getIdToken()
                                onGoogle(idToken)
                            } catch (error: CancellationException) {
                                throw error
                            } catch (error: Exception) {
                                onError(
                                    error.localizedMessage?.takeIf(String::isNotBlank)
                                        ?: "Google sign-in failed. Please try again."
                                )
                            } finally {
                                isFetchingGoogleToken = false
                            }
                        }
                    }
                )

                // Secondary Outlined CTA: Email (54dp height, no competing fill or third accent)
                OutlinedEmailButton(
                    enabled = !isBusy,
                    onClick = onContinueWithEmail
                )

                AuthLegalFooter(
                    onOpenPrivacy = { policyDialogSection = 0 },
                    onOpenTerms = { policyDialogSection = 1 }
                )
            }
        }
    }

    policyDialogSection?.let { initialTab ->
        PrivacyAndHealthPolicyDialog(
            onDismiss = { policyDialogSection = null },
            initialSection = initialTab
        )
    }
}

/**
 * Unified, video-free, zero-scroll tabbed Email Authentication experience starting on Sign In.
 * Switching to Sign Up morphs in place without destroying [AuthViewModel], preserving the user's
 * typed email, clearing stale alerts, and keeping the sliding tab pill pinned under the user's thumb.
 */
@Composable
fun LoginScreen(
    state: AuthUiState,
    vm: AuthViewModel,
    @Suppress("UNUSED_PARAMETER") onRegister: () -> Unit,
    onForgot: () -> Unit,
    onGoogle: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    credentialProvider: GoogleCredentialProvider? = null
) {
    val isOnline = rememberInternetConnectivity()
    EmailAuthTabContent(
        initialMode = AuthFormMode.SIGN_IN,
        state = state,
        isOnline = isOnline,
        onNameChanged = vm::onNameChanged,
        onEmailChanged = vm::onEmailChanged,
        onPasswordChanged = vm::onPasswordChanged,
        onConfirmPasswordChanged = vm::onConfirmPasswordChanged,
        onSignIn = vm::signIn,
        onRegister = vm::register,
        onClearMessages = vm::clearMessages,
        onForgot = onForgot,
        onGoogle = onGoogle,
        onError = vm::showError,
        onBack = onBack,
        credentialProvider = credentialProvider
    )
}

/**
 * Unified, video-free, zero-scroll tabbed Email Authentication experience starting on Sign Up.
 * Shares the exact single-screen luxury architecture as [LoginScreen] with in-place tab morphing.
 */
@Composable
fun RegisterScreen(
    state: AuthUiState,
    vm: AuthViewModel,
    onSignIn: () -> Unit,
    onGoogle: (String) -> Unit,
    onBack: (() -> Unit)? = onSignIn,
    onForgot: (() -> Unit)? = null,
    credentialProvider: GoogleCredentialProvider? = null
) {
    val isOnline = rememberInternetConnectivity()
    EmailAuthTabContent(
        initialMode = AuthFormMode.SIGN_UP,
        state = state,
        isOnline = isOnline,
        onNameChanged = vm::onNameChanged,
        onEmailChanged = vm::onEmailChanged,
        onPasswordChanged = vm::onPasswordChanged,
        onConfirmPasswordChanged = vm::onConfirmPasswordChanged,
        onSignIn = vm::signIn,
        onRegister = vm::register,
        onClearMessages = vm::clearMessages,
        onForgot = onForgot,
        onGoogle = onGoogle,
        onError = vm::showError,
        onBack = onBack,
        credentialProvider = credentialProvider
    )
}

@Composable
internal fun EmailAuthTabContent(
    initialMode: AuthFormMode,
    state: AuthUiState,
    isOnline: Boolean = true,
    onNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onSignIn: () -> Unit,
    onRegister: () -> Unit,
    onClearMessages: () -> Unit = {},
    onForgot: (() -> Unit)? = null,
    onGoogle: (String) -> Unit,
    onError: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    credentialProvider: GoogleCredentialProvider? = null
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val haptics = LocalHapticFeedback.current
    val autofillManager = if (LocalInspectionMode.current) null else LocalAutofillManager.current
    val provider = credentialProvider ?: remember(context) { GoogleCredentialClient(context) }
    val scope = rememberCoroutineScope()

    var activeMode by rememberSaveable(initialMode) { mutableStateOf(initialMode) }
    var isFetchingGoogleToken by remember { mutableStateOf(false) }
    val isBusy = state.isLoading || isFetchingGoogleToken
    val isSignUp = activeMode == AuthFormMode.SIGN_UP

    val submitAction: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
        if (!hasValidatedInternet(context)) {
            onError(OFFLINE_ERROR_MESSAGE)
        } else {
            autofillManager?.commit()
            if (isSignUp) onRegister() else onSignIn()
        }
    }

    val handleGoogleTap: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
        if (!hasValidatedInternet(context)) {
            onError(OFFLINE_ERROR_MESSAGE)
        } else {
            scope.launch {
                isFetchingGoogleToken = true
                try {
                    onGoogle(provider.getIdToken())
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    onError(
                        error.localizedMessage?.takeIf(String::isNotBlank)
                            ?: "Google sign-in failed. Please try again."
                    )
                } finally {
                    isFetchingGoogleToken = false
                }
            }
        }
    }

    CleanEmailAuthScaffold(
        activeMode = activeMode,
        headline = if (isSignUp) "Begin your practice" else "Welcome back",
        subtitle = if (isSignUp) {
            "Create your private Virtue account."
        } else {
            "Continue your daily sanctuary."
        },
        state = state,
        isOnline = isOnline,
        isBusy = isBusy,
        onModeSwitch = { target ->
            if (target != activeMode && !isBusy) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                focusManager.clearFocus(force = false)
                onClearMessages()
                activeMode = target
            }
        },
        onBack = onBack
    ) { isCompact ->
        val isCompactDense = isCompact && isSignUp
        val fieldGap = when {
            isCompactDense -> 3.dp
            isCompact -> 7.dp
            else -> 11.dp
        }
        val ctaHeight = if (isCompactDense) 46.dp else 52.dp

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(fieldGap)
        ) {
            // Full Name (animates cleanly in place on Sign Up without wiping email)
            AnimatedVisibility(
                visible = isSignUp,
                enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(180))
            ) {
                AuthField(
                    value = state.name,
                    onValueChange = onNameChanged,
                    label = "Full name",
                    leadingIcon = Icons.Outlined.Person,
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next,
                    autofillContentType = ContentType.PersonFullName,
                    enabled = !isBusy,
                    compact = isCompact
                )
            }

            // Email Address (preserved across tab switches)
            AuthField(
                value = state.email,
                onValueChange = onEmailChanged,
                label = "Email address",
                leadingIcon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
                autofillContentType = if (isSignUp) {
                    ContentType.EmailAddress + ContentType.NewUsername
                } else {
                    ContentType.EmailAddress + ContentType.Username
                },
                enabled = !isBusy,
                compact = isCompact
            )

            // Password
            AuthField(
                value = state.password,
                onValueChange = onPasswordChanged,
                label = "Password",
                leadingIcon = Icons.Outlined.Lock,
                keyboardType = KeyboardType.Password,
                secret = true,
                imeAction = if (isSignUp) ImeAction.Next else ImeAction.Done,
                onDone = if (isSignUp) null else submitAction,
                autofillContentType = if (isSignUp) ContentType.NewPassword else ContentType.Password,
                enabled = !isBusy,
                compact = isCompact
            )

            // Live 3-rule Password Readiness Strip + Confirm Password (Sign Up)
            AnimatedVisibility(
                visible = isSignUp,
                enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(180))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(fieldGap)
                ) {
                    PasswordReadinessStrip(
                        password = state.password,
                        compact = isCompact
                    )

                    AuthField(
                        value = state.confirmPassword,
                        onValueChange = onConfirmPasswordChanged,
                        label = "Confirm password",
                        leadingIcon = Icons.Outlined.Lock,
                        keyboardType = KeyboardType.Password,
                        secret = true,
                        imeAction = ImeAction.Done,
                        onDone = submitAction,
                        autofillContentType = ContentType.NewPassword,
                        isMatched = state.confirmPassword.isNotEmpty() &&
                            state.confirmPassword == state.password,
                        enabled = !isBusy,
                        compact = isCompact
                    )
                }
            }

            // Forgot Password link (Sign In only, guaranteed accessible touch height)
            AnimatedVisibility(
                visible = !isSignUp && onForgot != null,
                enter = fadeIn(tween(160)) + expandVertically(tween(180)),
                exit = fadeOut(tween(110)) + shrinkVertically(tween(150))
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    TextButton(
                        onClick = { onForgot?.invoke() },
                        enabled = !isBusy,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.heightIn(min = if (isCompact) 40.dp else 44.dp)
                    ) {
                        Text(
                            text = "Forgot password?",
                            color = AuthGoldBright,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(if (isCompactDense) 6.dp else 10.dp))

        // Primary Hearth-Gold CTA with tactile press-scale & haptics
        HearthGradientPrimaryButton(
            label = if (isSignUp) "Create account" else "Sign in",
            loadingLabel = if (isSignUp) "Creating account…" else "Signing in…",
            loading = state.isLoading,
            enabled = !isBusy,
            height = ctaHeight,
            onClick = submitAction
        )

        Spacer(modifier = Modifier.height(if (isCompactDense) 4.dp else 8.dp))

        AuthDivider()

        Spacer(modifier = Modifier.height(if (isCompactDense) 4.dp else 8.dp))

        // Official Google Dark-theme outlined secondary pill
        GoogleDarkOutlinedButton(
            loading = isFetchingGoogleToken,
            enabled = !isBusy,
            height = ctaHeight,
            onClick = handleGoogleTap
        )
    }
}

@Composable
fun ForgotPasswordScreen(state: AuthUiState, vm: AuthViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isOnline = rememberInternetConnectivity()
    val submitReset: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
        if (!hasValidatedInternet(context)) {
            vm.showError(OFFLINE_ERROR_MESSAGE)
        } else {
            vm.sendPasswordReset()
        }
    }

    CleanEmailAuthScaffold(
        activeMode = null,
        headline = "Reset your password",
        subtitle = "Enter your email and we will send recovery instructions.",
        state = state,
        isOnline = isOnline,
        isBusy = state.isLoading,
        onModeSwitch = {},
        onBack = onBack
    ) { isCompact ->
        AuthField(
            value = state.email,
            onValueChange = vm::onEmailChanged,
            label = "Email address",
            leadingIcon = Icons.Outlined.Email,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Done,
            onDone = submitReset,
            autofillContentType = ContentType.EmailAddress + ContentType.Username,
            enabled = !state.isLoading,
            compact = isCompact
        )

        Spacer(modifier = Modifier.height(14.dp))

        HearthGradientPrimaryButton(
            label = "Send reset email",
            loadingLabel = "Sending reset link…",
            loading = state.isLoading,
            enabled = !state.isLoading,
            height = 52.dp,
            onClick = submitReset
        )

        Spacer(modifier = Modifier.height(6.dp))

        TextButton(
            onClick = onBack,
            enabled = !state.isLoading,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .heightIn(min = 48.dp)
        ) {
            Text(
                text = "Back to sign in",
                color = AuthGoldBright,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Video-free, top-anchored single-screen luxury scaffold for Sign In, Sign Up, and Password Recovery.
 * - Top bar + sliding tab control stay rock-steady at a fixed vertical anchor (never jumping when
 *   switching between Sign In and Sign Up or when banners appear).
 * - Tapping outside inputs smoothly clears focus and dismisses the keyboard.
 * - Fits cleanly within the viewport without scrolling from compact 360×640dp phones up to tablets.
 */
@Composable
private fun CleanEmailAuthScaffold(
    activeMode: AuthFormMode?,
    headline: String,
    subtitle: String,
    state: AuthUiState,
    isOnline: Boolean,
    isBusy: Boolean,
    onModeSwitch: (AuthFormMode) -> Unit,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.(isCompact: Boolean) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var policyDialogSection by remember { mutableStateOf<Int?>(null) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .virtueCanvasBackground()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        val isCompactHeight = maxHeight < 700.dp
        val isCompactDense = isCompactHeight && activeMode == AuthFormMode.SIGN_UP
        val isNarrowWidth = maxWidth < 360.dp
        val horizontalPadding = when {
            maxWidth >= 600.dp -> 32.dp
            isNarrowWidth -> 16.dp
            else -> 24.dp
        }

        // Subtle asymmetric ambient Hearth glow illuminating the left-aligned brand & editorial hero
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-70).dp, y = (-50).dp)
                .size(340.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuthGold.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isCompactHeight) {
                // Compact height (< 700dp): clean left-aligned Back + Logo + Bold VIRTUE row
                // so the 4-field Sign-Up form fits comfortably above the 48dp legal footer with zero scroll
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .padding(top = 6.dp)
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onBack != null) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(
                                    enabled = !isBusy,
                                    role = Role.Button,
                                    onClick = onBack
                                ),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = InputFillUnfocused,
                                border = BorderStroke(1.dp, SegmentedTrackBorder),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = AuthText,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }

                    Image(
                        painter = painterResource(R.drawable.ic_virtue_logo),
                        contentDescription = "Virtue logo",
                        modifier = Modifier.size(34.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "VIRTUE",
                            color = AuthText,
                            fontFamily = VirtueLuxury.EditorialSerif,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 3.6.sp
                        )
                        Text(
                            text = "HEAL · GROW · BECOME",
                            color = AuthGoldBright,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.8.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            } else {
                // Standard & Tall screens (>= 700dp): quiet top utility bar so the left-aligned
                // Brand Lockup sits comfortably below with generous breathing room (never stuck at top)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .padding(top = 8.dp)
                        .heightIn(min = if (onBack != null) 48.dp else 12.dp)
                ) {
                    if (onBack != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(
                                    enabled = !isBusy,
                                    role = Role.Button,
                                    onClick = onBack
                                ),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = InputFillUnfocused,
                                border = BorderStroke(1.dp, SegmentedTrackBorder),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = AuthText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                horizontalAlignment = Alignment.Start
            ) {
                if (!isCompactHeight) {
                    // Left-aligned Brand Lockup: Virtue crest logo + bold VIRTUE main text
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_virtue_logo),
                            contentDescription = "Virtue logo",
                            modifier = Modifier.size(44.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "VIRTUE",
                                color = AuthText,
                                fontFamily = VirtueLuxury.EditorialSerif,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 3.8.sp
                            )
                            Text(
                                text = "HEAL · GROW · BECOME",
                                color = AuthGoldBright,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 2.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Editorial Serif Headline + Subtitle (crossfades cleanly; constant height anchors tabs)
                AnimatedContent(
                    targetState = Pair(headline, subtitle),
                    transitionSpec = {
                        fadeIn(tween(220)) togetherWith fadeOut(tween(130))
                    },
                    label = "authHeadlineCrossfade"
                ) { (titleText, subText) ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 1.dp else 4.dp)
                    ) {
                        Text(
                            text = titleText,
                            color = AuthText,
                            fontFamily = VirtueLuxury.EditorialSerif,
                            fontSize = if (isCompactHeight) 21.sp else 27.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.2).sp
                        )
                        Text(
                            text = subText,
                            color = AuthFooterText,
                            fontSize = if (isCompactHeight) 12.sp else 14.sp,
                            lineHeight = if (isCompactHeight) 15.sp else 19.sp
                        )
                    }
                }

                // Sign In / Sign Up sliding segmented tabs positioned directly UNDER the headline
                if (activeMode != null) {
                    Spacer(modifier = Modifier.height(if (isCompactHeight) 8.dp else 18.dp))
                    AuthModeSegmentedControl(
                        activeMode = activeMode,
                        enabled = !isBusy,
                        compact = isCompactHeight,
                        onSelect = onModeSwitch
                    )
                    Spacer(modifier = Modifier.height(if (isCompactDense) 6.dp else if (isCompactHeight) 10.dp else 16.dp))
                } else {
                    Spacer(modifier = Modifier.height(if (isCompactHeight) 10.dp else 18.dp))
                }

                AuthStatusBanners(
                    state = state,
                    isOnline = isOnline
                )

                if (!isOnline || state.errorMessage != null || state.infoMessage != null) {
                    Spacer(modifier = Modifier.height(if (isCompactHeight) 6.dp else 10.dp))
                }

                content(isCompactHeight)
            }

            Spacer(modifier = Modifier.weight(1f))

            // Accessible Legal Footer anchored cleanly at the bottom (48dp min touch targets)
            AuthLegalFooter(
                onOpenPrivacy = { policyDialogSection = 0 },
                onOpenTerms = { policyDialogSection = 1 },
                modifier = Modifier.padding(bottom = if (isCompactHeight) 2.dp else 6.dp)
            )
        }
    }

    policyDialogSection?.let { initialTab ->
        PrivacyAndHealthPolicyDialog(
            onDismiss = { policyDialogSection = null },
            initialSection = initialTab
        )
    }
}

/**
 * Spring-animated sliding-capsule segmented switcher (Linear / Oura standard).
 * Uses a single moving Hearth-Gold indicator rather than flashing backgrounds.
 */
@Composable
private fun AuthModeSegmentedControl(
    activeMode: AuthFormMode,
    enabled: Boolean,
    compact: Boolean,
    onSelect: (AuthFormMode) -> Unit
) {
    val containerShape = RoundedCornerShape(24.dp)
    val innerPadding = 3.dp
    val barHeight = if (compact) 44.dp else 46.dp

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(barHeight)
            .clip(containerShape)
            .background(SegmentedTrackSurface)
            .border(1.dp, SegmentedTrackBorder, containerShape)
            .padding(innerPadding)
    ) {
        val density = LocalDensity.current
        val halfPx = constraints.maxWidth / 2
        val segmentWidth = with(density) { halfPx.toDp() }
        val indicatorProgress by animateFloatAsState(
            targetValue = if (activeMode == AuthFormMode.SIGN_IN) 0f else 1f,
            animationSpec = spring(
                dampingRatio = 0.82f,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "authSegmentIndicator"
        )

        // Sliding luminous Hearth capsule (integer-pixel bounded so it never overflows at any DPI)
        Box(
            modifier = Modifier
                .offset { IntOffset(x = (halfPx * indicatorProgress).roundToInt(), y = 0) }
                .width(segmentWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(21.dp))
                .background(brush = HearthPrimaryGradient)
                .border(
                    width = 0.75.dp,
                    color = Color.White.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(21.dp)
                )
        )

        Row(modifier = Modifier.fillMaxSize()) {
            AuthSegmentTabLabel(
                label = "Sign In",
                selected = activeMode == AuthFormMode.SIGN_IN,
                enabled = enabled,
                onClick = { onSelect(AuthFormMode.SIGN_IN) },
                modifier = Modifier.weight(1f)
            )
            AuthSegmentTabLabel(
                label = "Sign Up",
                selected = activeMode == AuthFormMode.SIGN_UP,
                enabled = enabled,
                onClick = { onSelect(AuthFormMode.SIGN_UP) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AuthSegmentTabLabel(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor by animateColorAsState(
        targetValue = if (selected) HearthPrimaryInk else AuthFooterText,
        animationSpec = tween(durationMillis = 180),
        label = "segmentTabColor"
    )
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(21.dp))
            .semantics { this.selected = selected }
            .clickable(
                enabled = enabled && !selected,
                role = Role.Tab,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 13.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            letterSpacing = 0.2.sp
        )
    }
}

/**
 * Calm, non-punitive live 3-rule password readiness indicator matching RegisterUseCase validation:
 * - Neutral muted before the user begins typing.
 * - Gently illuminates each rule in BotanicalSage as it passes.
 * - Softly flags whitespace only if the user types a space.
 */
@Composable
private fun PasswordReadinessStrip(
    password: String,
    compact: Boolean
) {
    val hasStarted = password.isNotEmpty()
    val hasMinLength = password.length >= 8
    val hasDigit = password.any { it.isDigit() }
    val hasWhitespace = password.any { it.isWhitespace() }
    val noSpacesPassed = hasStarted && !hasWhitespace

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = if (compact) 0.dp else 1.dp),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PasswordRuleChip(
            label = "8+ chars",
            passed = hasMinLength,
            violated = false
        )
        PasswordRuleChip(
            label = "1 number",
            passed = hasDigit,
            violated = false
        )
        PasswordRuleChip(
            label = "No spaces",
            passed = noSpacesPassed,
            violated = hasStarted && hasWhitespace
        )
    }
}

@Composable
private fun PasswordRuleChip(
    label: String,
    passed: Boolean,
    violated: Boolean
) {
    val contentColor by animateColorAsState(
        targetValue = when {
            passed -> SageReadyText
            violated -> TerracottaSoftText
            else -> AuthFooterText.copy(alpha = 0.78f)
        },
        animationSpec = tween(200),
        label = "passwordRuleColor"
    )
    val dotColor by animateColorAsState(
        targetValue = when {
            passed -> VirtueLuxury.BotanicalSage
            violated -> VirtueLuxury.TerracottaError
            else -> AuthFooterText.copy(alpha = 0.45f)
        },
        animationSpec = tween(200),
        label = "passwordRuleDotColor"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (passed) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = VirtueLuxury.BotanicalSage,
                modifier = Modifier.size(12.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
        Text(
            text = label,
            color = contentColor,
            fontSize = 11.5.sp,
            fontWeight = if (passed) FontWeight.SemiBold else FontWeight.Normal,
            lineHeight = 14.sp
        )
    }
}

/**
 * Accessible legal footer meeting WCAG AA/AAA contrast (~9.8:1), >= 12.5sp typography,
 * and guaranteed 48dp minimum touch target height on every link.
 */
@Composable
private fun AuthLegalFooter(
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(role = Role.Button, onClick = onOpenPrivacy)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Privacy Policy",
                color = AuthFooterText,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Text(
            text = "·",
            color = AuthFooterText.copy(alpha = 0.7f),
            fontSize = 13.sp
        )

        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(role = Role.Button, onClick = onOpenTerms)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Terms & Health Policy",
                color = AuthFooterText,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Unified interactive status banners covering live offline state, failed sign-in errors,
 * and positive confirmation messages.
 */
@Composable
private fun AuthStatusBanners(
    state: AuthUiState,
    isOnline: Boolean
) {
    // Live offline indicator when network is unavailable and no explicit error is already displayed
    AnimatedVisibility(visible = !isOnline && state.errorMessage == null) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = VirtueLuxury.HearthContainer,
            border = BorderStroke(1.dp, AuthGold.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.WifiOff,
                    contentDescription = "Offline",
                    tint = AuthGoldBright,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = OFFLINE_ERROR_MESSAGE,
                    color = AuthText,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    AnimatedVisibility(visible = state.errorMessage != null) {
        state.errorMessage?.let { msg ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = VirtueLuxury.TerracottaContainer,
                border = BorderStroke(1.dp, VirtueLuxury.TerracottaError.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = "Error",
                        tint = TerracottaSoftText,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = msg,
                        color = VirtueLuxury.OnTerracottaContainer,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    AnimatedVisibility(visible = state.infoMessage != null) {
        state.infoMessage?.let { msg ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = VirtueLuxury.SageContainer,
                border = BorderStroke(1.dp, VirtueLuxury.BotanicalSage.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Success",
                        tint = VirtueLuxury.BotanicalSage,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = msg,
                        color = VirtueLuxury.OnSageContainer,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

/**
 * Official Google Sign-In Light-theme primary pill (54dp height, >15:1 text contrast,
 * compliant with Google Identity Branding Guidelines).
 */
@Composable
private fun GooglePrimaryButton(
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val pillShape = RoundedCornerShape(27.dp)

    val isDark = VirtueLuxury.isDark
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .alpha(if (enabled || loading) 1f else 0.55f),
        shape = pillShape,
        color = if (isDark) GoogleLightSurface else Color.White,
        contentColor = GoogleLightInk,
        shadowElevation = if (isDark) 4.dp else 2.dp,
        border = BorderStroke(
            1.dp,
            if (isDark) Color.White.copy(alpha = 0.25f) else VirtueLuxury.GlassBorderStrong
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (loading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = GoogleLightInk,
                        strokeWidth = 2.2.dp
                    )
                    Text(
                        text = "Continuing with Google…",
                        color = GoogleLightInk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_google_logo),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = Color.Unspecified
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Continue with Google",
                        color = GoogleLightInk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.5.sp,
                        letterSpacing = 0.15.sp
                    )
                }
            }
        }
    }
}

/**
 * Outlined secondary CTA on the gateway so Google remains the single unmistakable primary action
 * and the palette stays disciplined without introducing a competing third fill accent.
 */
@Composable
private fun OutlinedEmailButton(
    enabled: Boolean,
    onClick: () -> Unit
) {
    val pillShape = RoundedCornerShape(27.dp)
    val isDark = VirtueLuxury.isDark

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .alpha(if (enabled) 1f else 0.45f),
        shape = pillShape,
        color = if (isDark) Color(0x52161E1A) else VirtueLuxury.SmokedCard.copy(alpha = 0.88f),
        contentColor = AuthText,
        border = BorderStroke(1.2.dp, VirtueLuxury.GlassBorderStrong)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Email,
                contentDescription = null,
                tint = AuthText,
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Continue with email",
                color = AuthText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.5.sp,
                letterSpacing = 0.15.sp
            )
        }
    }
}

/**
 * Primary Hearth-Gold gradient button for Email Auth submit actions, tuned so even the right stop
 * achieves > 9:1 WCAG AAA contrast with deep espresso ink, plus subtle press-scale & haptics.
 */
@Composable
private fun HearthGradientPrimaryButton(
    label: String,
    loadingLabel: String,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    height: Dp = 52.dp
) {
    val shape = RoundedCornerShape(26.dp)
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ctaPressScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .scale(scale)
            .alpha(if (enabled || loading) 1f else 0.50f)
            .clip(shape)
            .background(brush = HearthPrimaryGradient)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.28f),
                shape = shape
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(19.dp),
                    color = HearthPrimaryInk,
                    strokeWidth = 2.2.dp
                )
                Text(
                    text = loadingLabel,
                    color = HearthPrimaryInk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        } else {
            Text(
                text = label,
                color = HearthPrimaryInk,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = 0.25.sp
            )
        }
    }
}

/**
 * Official Google Sign-In Dark-theme outlined secondary pill for the Email Login / Sign-Up pages
 * so the Hearth email submit stays primary while Google sign-in remains brand-compliant.
 */
@Composable
private fun GoogleDarkOutlinedButton(
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    height: Dp = 52.dp
) {
    val shape = RoundedCornerShape(26.dp)
    val isDark = VirtueLuxury.isDark
    val containerColor = if (isDark) GoogleDarkSurface else Color.White
    val inkColor = if (isDark) GoogleDarkInk else GoogleLightInk
    val borderColor = if (isDark) GoogleDarkBorder.copy(alpha = 0.65f) else Color(0xFF747775).copy(alpha = 0.45f)

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .alpha(if (enabled || loading) 1f else 0.45f),
        shape = shape,
        color = containerColor,
        contentColor = inkColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (loading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(19.dp),
                        color = inkColor,
                        strokeWidth = 2.2.dp
                    )
                    Text(
                        text = "Continuing with Google…",
                        color = inkColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp
                    )
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_google_logo),
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                        tint = Color.Unspecified
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Continue with Google",
                        color = inkColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType,
    secret: Boolean = false,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    imeAction: ImeAction = ImeAction.Next,
    onDone: (() -> Unit)? = null,
    autofillContentType: ContentType? = null,
    isMatched: Boolean = false,
    enabled: Boolean = true,
    compact: Boolean = false
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var passwordVisible by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }

    val leadingTint by animateColorAsState(
        targetValue = if (isFocused) AuthGoldBright else AuthFooterText.copy(alpha = 0.85f),
        animationSpec = tween(180),
        label = "fieldLeadingTint"
    )

    val fieldModifier = Modifier
        .fillMaxWidth()
        .onFocusChanged { isFocused = it.isFocused }
        .let { base ->
            if (autofillContentType != null) base.contentType(autofillContentType) else base
        }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        label = { Text(label, fontSize = if (compact) 12.5.sp else 13.sp) },
        textStyle = TextStyle(fontSize = if (compact) 14.sp else 15.sp),
        leadingIcon = {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = leadingTint,
                modifier = Modifier.size(18.dp)
            )
        },
        modifier = fieldModifier,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(
            capitalization = capitalization,
            autoCorrectEnabled = false,
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onNext = { focusManager.moveFocus(FocusDirection.Down) },
            onDone = {
                focusManager.clearFocus()
                keyboardController?.hide()
                onDone?.invoke()
            }
        ),
        visualTransformation = if (secret && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        trailingIcon = if (secret) {
            {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    if (isMatched) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Passwords match",
                            tint = VirtueLuxury.BotanicalSage,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(onClick = { passwordVisible = !passwordVisible }, enabled = enabled) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = AuthFooterText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        } else null,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = AuthText,
            unfocusedTextColor = AuthText,
            disabledTextColor = AuthMuted,
            focusedBorderColor = AuthGoldBright,
            unfocusedBorderColor = InputHairlineBorder,
            disabledBorderColor = VirtueLuxury.GlassBorderSubtle,
            focusedLabelColor = AuthGoldBright,
            unfocusedLabelColor = AuthFooterText,
            cursorColor = AuthGoldBright,
            focusedContainerColor = InputFillFocused,
            unfocusedContainerColor = InputFillUnfocused,
            disabledContainerColor = InputFillUnfocused
        )
    )
}

@Composable
private fun AuthDivider() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(Modifier.weight(1f).height(1.dp).background(InputHairlineBorder))
        Text(
            text = "OR",
            color = AuthFooterText.copy(alpha = 0.85f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.6.sp
        )
        Spacer(Modifier.weight(1f).height(1.dp).background(InputHairlineBorder))
    }
}

@Preview(name = "Gateway - Dark", showBackground = true, widthDp = 412, heightDp = 892, backgroundColor = 0xFF0C110F)
@Preview(name = "Gateway - Compact", showBackground = true, widthDp = 360, heightDp = 640, backgroundColor = 0xFF0C110F)
@Composable
private fun AuthGatewayPreview() {
    VirtueHabitTheme(darkTheme = true) {
        AuthGatewayContent(
            state = AuthUiState(),
            isOnline = true,
            onContinueWithEmail = {},
            onGoogle = {},
            onError = {}
        )
    }
}

@Preview(name = "Gateway - Light", showBackground = true, widthDp = 412, heightDp = 892, backgroundColor = 0xFFF5F1E9)
@Composable
private fun AuthGatewayLightPreview() {
    VirtueHabitTheme(darkTheme = false) {
        AuthGatewayContent(
            state = AuthUiState(),
            isOnline = true,
            onContinueWithEmail = {},
            onGoogle = {},
            onError = {}
        )
    }
}

@Preview(name = "Gateway - Offline & Loading", showBackground = true, widthDp = 412, heightDp = 892, backgroundColor = 0xFF0C110F)
@Composable
private fun AuthGatewayOfflinePreview() {
    VirtueHabitTheme(darkTheme = true) {
        AuthGatewayContent(
            state = AuthUiState(isLoading = true),
            isOnline = false,
            onContinueWithEmail = {},
            onGoogle = {},
            onError = {}
        )
    }
}

@Preview(name = "Login - Dark", showBackground = true, widthDp = 412, heightDp = 892, backgroundColor = 0xFF0C110F)
@Preview(name = "Login - Compact", showBackground = true, widthDp = 360, heightDp = 640, backgroundColor = 0xFF0C110F)
@Composable
private fun LoginScreenPreview() {
    VirtueHabitTheme(darkTheme = true) {
        EmailAuthTabContent(
            initialMode = AuthFormMode.SIGN_IN,
            state = AuthUiState(),
            isOnline = true,
            onNameChanged = {},
            onEmailChanged = {},
            onPasswordChanged = {},
            onConfirmPasswordChanged = {},
            onSignIn = {},
            onRegister = {},
            onForgot = {},
            onGoogle = {},
            onError = {},
            onBack = {}
        )
    }
}

@Preview(name = "Login - Light", showBackground = true, widthDp = 412, heightDp = 892, backgroundColor = 0xFFF5F1E9)
@Composable
private fun LoginScreenLightPreview() {
    VirtueHabitTheme(darkTheme = false) {
        EmailAuthTabContent(
            initialMode = AuthFormMode.SIGN_IN,
            state = AuthUiState(),
            isOnline = true,
            onNameChanged = {},
            onEmailChanged = {},
            onPasswordChanged = {},
            onConfirmPasswordChanged = {},
            onSignIn = {},
            onRegister = {},
            onForgot = {},
            onGoogle = {},
            onError = {},
            onBack = {}
        )
    }
}

@Preview(name = "Register - Dark", showBackground = true, widthDp = 412, heightDp = 892, backgroundColor = 0xFF0C110F)
@Preview(name = "Register - Compact", showBackground = true, widthDp = 360, heightDp = 640, backgroundColor = 0xFF0C110F)
@Composable
private fun RegisterScreenPreview() {
    VirtueHabitTheme(darkTheme = true) {
        EmailAuthTabContent(
            initialMode = AuthFormMode.SIGN_UP,
            state = AuthUiState(
                name = "Yasir",
                email = "yasir@virtue.app",
                password = "Sanctuary2026",
                confirmPassword = "Sanctuary2026"
            ),
            isOnline = true,
            onNameChanged = {},
            onEmailChanged = {},
            onPasswordChanged = {},
            onConfirmPasswordChanged = {},
            onSignIn = {},
            onRegister = {},
            onForgot = {},
            onGoogle = {},
            onError = {},
            onBack = {}
        )
    }
}

@Preview(name = "Register - Light", showBackground = true, widthDp = 412, heightDp = 892, backgroundColor = 0xFFF5F1E9)
@Composable
private fun RegisterScreenLightPreview() {
    VirtueHabitTheme(darkTheme = false) {
        EmailAuthTabContent(
            initialMode = AuthFormMode.SIGN_UP,
            state = AuthUiState(
                name = "Yasir",
                email = "yasir@virtue.app",
                password = "Sanctuary2026",
                confirmPassword = "Sanctuary2026"
            ),
            isOnline = true,
            onNameChanged = {},
            onEmailChanged = {},
            onPasswordChanged = {},
            onConfirmPasswordChanged = {},
            onSignIn = {},
            onRegister = {},
            onForgot = {},
            onGoogle = {},
            onError = {},
            onBack = {}
        )
    }
}
