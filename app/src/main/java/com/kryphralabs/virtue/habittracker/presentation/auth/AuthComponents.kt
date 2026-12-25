package com.kryphralabs.virtue.habittracker.presentation.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.presentation.PrivacyAndHealthPolicyDialog
import com.kryphralabs.virtue.habittracker.presentation.hasValidatedInternet
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Google's sign-in button is white with dark text in both themes.
private val GoogleSurface = Color.White
private val GoogleInk = Color(0xFF1F1F1F)
private val GoogleBorder = Color(0xFF747775)

internal class GoogleSignIn(val isWaiting: Boolean, val start: () -> Unit)

/** Opens Google's account picker. Closing the picker says nothing and leaves the screen as it was. */
@Composable
internal fun rememberGoogleSignIn(
    onToken: (String) -> Unit,
    onError: (String) -> Unit,
    credentialProvider: GoogleCredentialProvider? = null
): GoogleSignIn {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val offline = stringResource(R.string.auth_error_offline)
    val failed = stringResource(R.string.auth_error_google)
    var isWaiting by remember { mutableStateOf(false) }
    return GoogleSignIn(isWaiting) {
        if (!hasValidatedInternet(context)) {
            onError(offline)
        } else if (!isWaiting) {
            isWaiting = true
            scope.launch {
                try {
                    onToken((credentialProvider ?: GoogleCredentialClient(context)).getIdToken())
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    onError(error.localizedMessage?.takeIf(String::isNotBlank) ?: failed)
                } finally {
                    isWaiting = false
                }
            }
        }
    }
}

@Composable
internal fun GoogleButton(text: String, isLoading: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().alpha(if (enabled || isLoading) 1f else 0.55f),
        shape = CircleShape,
        color = GoogleSurface,
        contentColor = GoogleInk,
        border = BorderStroke(1.dp, GoogleBorder.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.heightIn(min = 54.dp).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
        ) {
            if (isLoading) {
                CircularProgressIndicator(Modifier.size(20.dp), color = GoogleInk, strokeWidth = 2.dp)
            } else {
                Icon(
                    painterResource(R.drawable.ic_google_logo),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(text, style = MaterialTheme.typography.titleSmall, color = GoogleInk)
        }
    }
}

/** The main button of a form. Shows its own spinner while working. */
@Composable
internal fun SubmitButton(text: String, workingText: String, isLoading: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val colors = LocalVirtueColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled || isLoading) 1f else 0.5f)
            .clip(CircleShape)
            .background(colors.primaryButton)
            .clickable(enabled = enabled && !isLoading, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { if (isLoading) contentDescription = workingText }
            .heightIn(min = 54.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(Modifier.size(22.dp), color = colors.onPrimaryButton, strokeWidth = 2.dp)
        } else {
            Text(text, style = MaterialTheme.typography.titleSmall, color = colors.onPrimaryButton)
        }
    }
}

@Composable
internal fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType,
    autofill: ContentType,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    error: String? = null,
    /** Red without a message of its own: the message is under the next field. */
    isMarkedWrong: Boolean = false,
    hint: String? = null,
    isSecret: Boolean = false,
    /** Set on the last field: the keyboard then shows Done and sends the form. */
    onDone: (() -> Unit)? = null
) {
    val colors = LocalVirtueColors.current
    val focus = LocalFocusManager.current
    var isVisible by rememberSaveable { mutableStateOf(false) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            isError = error != null || isMarkedWrong,
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp)) },
            trailingIcon = if (isSecret) {
                {
                    IconButton(onClick = { isVisible = !isVisible }) {
                        Icon(
                            imageVector = if (isVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = stringResource(
                                if (isVisible) R.string.auth_hide_password else R.string.auth_show_password
                            ),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else null,
            visualTransformation = if (isSecret && !isVisible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                capitalization = if (keyboardType == KeyboardType.Text) KeyboardCapitalization.Words else KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = keyboardType,
                imeAction = if (onDone == null) ImeAction.Next else ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onNext = { focus.moveFocus(FocusDirection.Down) },
                onDone = { focus.clearFocus(); onDone?.invoke() }
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                disabledTextColor = colors.textMuted,
                errorTextColor = colors.textPrimary,
                focusedContainerColor = colors.card,
                unfocusedContainerColor = colors.card,
                disabledContainerColor = colors.card,
                errorContainerColor = colors.card,
                cursorColor = colors.accent,
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.textMuted.copy(alpha = 0.7f),
                disabledBorderColor = colors.track,
                errorBorderColor = colors.danger,
                focusedLeadingIconColor = colors.accent,
                unfocusedLeadingIconColor = colors.textMuted,
                errorLeadingIconColor = colors.textMuted,
                focusedTrailingIconColor = colors.textMuted,
                unfocusedTrailingIconColor = colors.textMuted,
                errorTrailingIconColor = colors.textMuted
            ),
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label; contentType = autofill }
        )
        if (error != null) {
            ErrorLine(error)
        } else if (hint != null) {
            Text(hint, style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
        }
    }
}

/** Read out by TalkBack as soon as it appears. */
@Composable
internal fun ErrorLine(text: String, modifier: Modifier = Modifier) {
    val danger = LocalVirtueColors.current.danger
    Row(
        modifier = modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Assertive },
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = danger, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = danger)
    }
}

@Composable
internal fun OrDivider(text: String) {
    val colors = LocalVirtueColors.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Spacer(Modifier.weight(1f).height(1.dp).background(colors.track))
        Text(text, style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
        Spacer(Modifier.weight(1f).height(1.dp).background(colors.track))
    }
}

/** "Already have an account? Sign in": the whole line can be tapped, the action stands out. */
@Composable
internal fun PromptLink(question: String, action: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalVirtueColors.current
    TextButton(onClick = onClick, modifier = modifier.heightIn(min = 48.dp)) {
        Text(
            text = buildAnnotatedString {
                append(question)
                append("  ")
                withStyle(MaterialTheme.typography.labelLarge.toSpanStyle().copy(fontWeight = FontWeight.Bold, color = colors.accent)) {
                    append(action)
                }
            },
            style = MaterialTheme.typography.labelLarge,
            color = colors.textMuted
        )
    }
}

@Composable
internal fun LegalLinks(modifier: Modifier = Modifier) {
    var section by remember { mutableStateOf<Int?>(null) }
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf(R.string.auth_privacy_policy, R.string.auth_terms_health_policy).forEachIndexed { index, label ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button) { section = index }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(label),
                    style = MaterialTheme.typography.labelMedium,
                    color = LocalVirtueColors.current.textMuted
                )
            }
        }
    }
    section?.let { PrivacyAndHealthPolicyDialog(onDismiss = { section = null }, initialSection = it) }
}
