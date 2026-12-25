package com.kryphralabs.virtue.habittracker.presentation.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.LocalAutofillManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.domain.model.AuthFailure
import com.kryphralabs.virtue.habittracker.presentation.components.GlassIconButton
import com.kryphralabs.virtue.habittracker.presentation.components.IconTile
import com.kryphralabs.virtue.habittracker.presentation.components.PrimaryButton
import com.kryphralabs.virtue.habittracker.presentation.components.SecondaryGlassButton
import com.kryphralabs.virtue.habittracker.presentation.onboarding.BrandRow
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingAnswers
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingPage
import com.kryphralabs.virtue.habittracker.presentation.onboarding.OnboardingStep
import com.kryphralabs.virtue.habittracker.presentation.onboarding.PageTitle
import com.kryphralabs.virtue.habittracker.presentation.onboarding.QuietButton
import com.kryphralabs.virtue.habittracker.presentation.onboarding.text
import com.kryphralabs.virtue.habittracker.presentation.theme.GlassCard
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueCanvasBackground
import kotlinx.coroutines.delay

private const val RESEND_WAIT_SECONDS = 30

/** Sign-up, after the answers: the first day that is waiting, or a sample day for people who skipped. */
@Composable
internal fun SignUpScreen(
    state: AuthUiState,
    answers: OnboardingAnswers?,
    onGoogleToken: (String) -> Unit,
    onError: (String) -> Unit,
    onEmail: () -> Unit,
    onSignIn: () -> Unit
) {
    val google = rememberGoogleSignIn(onGoogleToken, onError)
    val isBusy = state.isLoading || google.isWaiting
    AuthPage(
        header = { BrandRow() },
        footer = {
            state.formError(hasDraft = answers.isReady)?.let { ErrorLine(it, Modifier.fillMaxWidth().padding(bottom = 4.dp)) }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GoogleButton(stringResource(R.string.auth_continue_google), isBusy, !isBusy, google.start)
                SecondaryGlassButton(
                    text = stringResource(R.string.auth_continue_email),
                    onClick = onEmail,
                    enabled = !isBusy,
                    minHeight = 54.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            PromptLink(stringResource(R.string.auth_have_account), stringResource(R.string.auth_sign), onSignIn)
            LegalLinks()
        }
    ) {
        FirstDayPreview(answers?.takeIf { it.step == OnboardingStep.READY })
    }
}

@Composable
internal fun CreateAccountScreen(
    state: AuthUiState,
    answers: OnboardingAnswers?,
    onName: (String) -> Unit,
    onEmail: (String) -> Unit,
    onPassword: (String) -> Unit,
    onCreate: () -> Unit,
    onSignIn: () -> Unit,
    onBack: () -> Unit
) {
    val submit = submitAction(onCreate)
    AuthPage(header = { BackButton(onBack) }, footer = { LegalLinks() }) {
        PageTitle(stringResource(R.string.auth_create_title), null)
        answers?.takeIf { it.hasContent }?.let { ReadyToSave(it) }
        AuthField(
            value = state.name,
            onValueChange = onName,
            label = stringResource(R.string.auth_first_name),
            icon = Icons.Outlined.PersonOutline,
            keyboardType = KeyboardType.Text,
            autofill = ContentType.PersonFirstName,
            enabled = !state.isLoading,
            error = stringResource(R.string.auth_error_name).takeIf { state.failure == AuthFailure.NAME }
        )
        EmailField(state, onEmail, ContentType.EmailAddress + ContentType.NewUsername)
        if (state.failure == AuthFailure.EMAIL_TAKEN) {
            TextButton(onClick = onSignIn, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.auth_sign_instead), color = LocalVirtueColors.current.accent, fontWeight = FontWeight.Bold)
            }
        }
        AuthField(
            value = state.password,
            onValueChange = onPassword,
            label = stringResource(R.string.auth_password),
            icon = Icons.Outlined.Lock,
            keyboardType = KeyboardType.Password,
            autofill = ContentType.NewPassword,
            enabled = !state.isLoading,
            isSecret = true,
            hint = stringResource(R.string.auth_password_rule),
            error = stringResource(R.string.auth_error_password_rule).takeIf { state.failure == AuthFailure.PASSWORD_RULE },
            onDone = submit
        )
        state.formError(hasDraft = answers.isReady)?.let { ErrorLine(it) }
        SubmitButton(
            text = stringResource(R.string.auth_create_account),
            workingText = stringResource(R.string.auth_creating_account),
            isLoading = state.isLoading,
            enabled = state.name.isNotBlank() && state.email.isNotBlank() && state.password.isNotEmpty(),
            onClick = submit
        )
        PromptLink(
            stringResource(R.string.auth_have_account),
            stringResource(R.string.auth_sign),
            onSignIn,
            Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

/** For people who already have an account. This is also what opens after signing out. */
@Composable
internal fun SignInScreen(
    state: AuthUiState,
    onEmail: (String) -> Unit,
    onPassword: (String) -> Unit,
    onSignIn: () -> Unit,
    onForgot: () -> Unit,
    onGoogleToken: (String) -> Unit,
    onError: (String) -> Unit,
    onBuildFirstDay: () -> Unit,
    onBack: (() -> Unit)?
) {
    var isUsingGoogle by rememberSaveable { mutableStateOf(false) }
    val google = rememberGoogleSignIn({ isUsingGoogle = true; onGoogleToken(it) }, onError)
    val isBusy = state.isLoading || google.isWaiting
    val submit = submitAction { isUsingGoogle = false; onSignIn() }
    val wrong = state.failure == AuthFailure.WRONG_CREDENTIALS
    // Only the button that was pressed shows a spinner.
    val isGoogleBusy = google.isWaiting || state.isLoading && isUsingGoogle
    AuthPage(header = { if (onBack != null) BackButton(onBack) else BrandRow() }, footer = { LegalLinks() }) {
        PageTitle(stringResource(R.string.auth_welcome_back), stringResource(R.string.auth_welcome_back_body))
        EmailField(state, onEmail, ContentType.EmailAddress + ContentType.Username, isWrong = wrong)
        AuthField(
            value = state.password,
            onValueChange = onPassword,
            label = stringResource(R.string.auth_password),
            icon = Icons.Outlined.Lock,
            keyboardType = KeyboardType.Password,
            autofill = ContentType.Password,
            enabled = !isBusy,
            isSecret = true,
            error = stringResource(R.string.auth_error_wrong).takeIf { wrong },
            onDone = submit
        )
        TextButton(onClick = onForgot, enabled = !isBusy, modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)) {
            Text(
                stringResource(R.string.auth_forgot_password),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = LocalVirtueColors.current.accent
            )
        }
        state.formError(hasDraft = false)?.let { ErrorLine(it) }
        SubmitButton(
            text = stringResource(R.string.auth_sign),
            workingText = stringResource(R.string.auth_signing),
            isLoading = state.isLoading && !isGoogleBusy,
            enabled = !isBusy && state.email.isNotBlank() && state.password.isNotEmpty(),
            onClick = submit
        )
        OrDivider(stringResource(R.string.auth_or))
        GoogleButton(stringResource(R.string.auth_sign_in_google), isGoogleBusy, !isBusy, google.start)
        PromptLink(
            stringResource(R.string.auth_new_here),
            stringResource(R.string.welcome_start),
            onBuildFirstDay,
            Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
internal fun ResetPasswordScreen(state: AuthUiState, onEmail: (String) -> Unit, onSend: () -> Unit, onBack: () -> Unit) {
    var wait by rememberSaveable { mutableIntStateOf(0) }
    // Once a link is out, stay on "Check your email" even while another one is being sent.
    var sentCount by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(state.infoMessage) {
        if (state.infoMessage != null) {
            sentCount++
            wait = RESEND_WAIT_SECONDS
        }
    }
    LaunchedEffect(sentCount, wait > 0) {
        while (wait > 0) {
            delay(1_000)
            wait--
        }
    }

    if (sentCount == 0) {
        AuthPage(header = { BackButton(onBack) }) {
            PageTitle(stringResource(R.string.auth_reset_password), stringResource(R.string.auth_reset_body))
            EmailField(state, onEmail, ContentType.EmailAddress, onDone = onSend)
            state.formError(hasDraft = false)?.let { ErrorLine(it) }
            SubmitButton(
                text = stringResource(R.string.auth_send_link),
                workingText = stringResource(R.string.auth_sending_reset_link),
                isLoading = state.isLoading,
                enabled = state.email.isNotBlank(),
                onClick = onSend
            )
        }
    } else {
        AuthPage(header = { BackButton(onBack) }) {
            IconTile(Icons.Outlined.MailOutline, size = 64.dp, tint = LocalVirtueColors.current.success)
            PageTitle(stringResource(R.string.auth_check_email), stringResource(R.string.auth_check_email_body, state.email.trim()))
            state.errorMessage?.let { ErrorLine(it) }
            PrimaryButton(stringResource(R.string.auth_back_sign), onBack, Modifier.fillMaxWidth(), minHeight = 54.dp)
            QuietButton(
                text = if (wait > 0) stringResource(R.string.auth_resend_wait, wait) else stringResource(R.string.auth_resend),
                onClick = onSend,
                enabled = wait == 0 && !state.isLoading,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun AuthPage(
    header: @Composable () -> Unit,
    footer: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) = Box(Modifier.fillMaxSize().virtueCanvasBackground()) { OnboardingPage(header, footer, content) }

@Composable
private fun BackButton(onBack: () -> Unit) =
    GlassIconButton(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.auth_back), onBack)

@Composable
private fun EmailField(
    state: AuthUiState,
    onEmail: (String) -> Unit,
    autofill: ContentType,
    isWrong: Boolean = false,
    onDone: (() -> Unit)? = null
) = AuthField(
    value = state.email,
    onValueChange = onEmail,
    label = stringResource(R.string.auth_email_address),
    icon = Icons.Outlined.MailOutline,
    keyboardType = KeyboardType.Email,
    autofill = autofill,
    enabled = !state.isLoading,
    isMarkedWrong = isWrong,
    error = when (state.failure) {
        AuthFailure.EMAIL_INVALID -> stringResource(R.string.auth_error_email)
        AuthFailure.EMAIL_TAKEN -> stringResource(R.string.auth_error_email_taken)
        else -> null
    },
    onDone = onDone
)

@Composable
private fun ReadyToSave(answers: OnboardingAnswers) {
    val parts = listOfNotNull(
        answers.chosenHabits.size.takeIf { it > 0 }?.let { pluralStringResource(R.plurals.auth_ready_habits, it, it) },
        answers.plan?.let { stringResource(R.string.auth_ready_plan) },
        answers.reminderTime?.let { stringResource(R.string.auth_ready_reminder, it.text()) }
    )
    val list = when (parts.size) {
        1 -> parts[0]
        2 -> stringResource(R.string.auth_ready_two, parts[0], parts[1])
        else -> stringResource(R.string.auth_ready_three, parts[0], parts[1], parts[2])
    }
    GlassCard(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconTile(Icons.Outlined.Check, tint = LocalVirtueColors.current.success)
            Text(
                text = stringResource(R.string.auth_ready, list),
                style = MaterialTheme.typography.bodyMedium,
                color = LocalVirtueColors.current.textPrimary
            )
        }
    }
}

private val OnboardingAnswers?.isReady: Boolean get() = this?.hasContent == true

/** An error that is not about one field, shown above the button. */
@Composable
private fun AuthUiState.formError(hasDraft: Boolean): String? = when (failure) {
    AuthFailure.OFFLINE -> stringResource(if (hasDraft) R.string.auth_error_offline_saved else R.string.auth_error_offline)
    AuthFailure.OTHER, null -> errorMessage
    else -> null
}

/** Tells the password manager the form was sent, so it can offer to save. */
@Composable
private fun submitAction(onSubmit: () -> Unit): () -> Unit {
    val autofill = if (LocalInspectionMode.current) null else LocalAutofillManager.current
    return {
        autofill?.commit()
        onSubmit()
    }
}
