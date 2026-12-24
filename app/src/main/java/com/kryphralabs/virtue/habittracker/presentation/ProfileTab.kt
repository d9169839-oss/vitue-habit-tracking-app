package com.kryphralabs.virtue.habittracker.presentation

import androidx.compose.ui.res.stringResource
import com.kryphralabs.virtue.habittracker.R
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import com.kryphralabs.virtue.habittracker.presentation.theme.AppThemeMode
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalIsThemeSwitching
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalOnThemeModeChange
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalThemeMode
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kryphralabs.virtue.habittracker.BuildConfig
import com.kryphralabs.virtue.habittracker.domain.repository.AccountReauthMethod
import com.kryphralabs.virtue.habittracker.domain.repository.DeleteReauthCredential
import com.kryphralabs.virtue.habittracker.presentation.auth.AuthStateViewModel
import com.kryphralabs.virtue.habittracker.presentation.auth.AuthViewModel
import com.kryphralabs.virtue.habittracker.presentation.auth.GoogleCredentialClient
import com.kryphralabs.virtue.habittracker.presentation.auth.SessionState
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueGlassPill
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueGlassTokens
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLuxury
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueTabBackdropColor
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueGlassCard
import com.kryphralabs.virtue.habittracker.reminders.HabitReminderScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun ProfileTab(
    modifier: Modifier,
    onSignOut: () -> Unit,
    onAccountDeleted: () -> Unit = onSignOut,
    onOpenOnboardingTour: () -> Unit = {},
    isOnline: Boolean = rememberInternetConnectivity(),
    authViewModel: AuthViewModel = hiltViewModel(),
    sessionViewModel: AuthStateViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val reminderSentMessage = stringResource(R.string.profile_dialog_reminder_sent)
    val ioScope = rememberCoroutineScope()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val sessionState by sessionViewModel.state.collectAsStateWithLifecycle()
    val user = (sessionState as? SessionState.SignedIn)?.user
    val displayName = user?.displayName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.profile_dialog_virtue_member)
    val email = user?.email?.takeIf { it.isNotBlank() } ?: stringResource(R.string.profile_dialog_synced_virtue_cloud)

    val reminderScheduler = remember(context) { HabitReminderScheduler(context.applicationContext) }
    var remindersEnabled by remember { mutableStateOf(reminderScheduler.isRemindersEnabled()) }
    var dailyMotivationEnabled by remember { mutableStateOf(reminderScheduler.isDailyMotivationEnabled()) }
    var reminderHour by remember { mutableIntStateOf(reminderScheduler.getReminderTime().hour) }
    var reminderMinute by remember { mutableIntStateOf(reminderScheduler.getReminderTime().minute) }
    var testNotificationFeedback by remember { mutableStateOf<String?>(null) }
    var isDeletingAccountInProgress by remember { mutableStateOf(false) }
    LaunchedEffect(authState.isLoading) {
        if (!authState.isLoading) isDeletingAccountInProgress = false
    }
    var activeTimePickerDialog by remember { mutableStateOf<android.app.TimePickerDialog?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            activeTimePickerDialog?.dismiss()
            activeTimePickerDialog = null
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        remindersEnabled = granted
        ioScope.launch(Dispatchers.IO) {
            reminderScheduler.setRemindersEnabled(granted)
            if (granted) {
                reminderScheduler.triggerImmediateReminderNow()
            }
        }
        if (granted) {
            testNotificationFeedback = reminderSentMessage
        }
    }

    var showSignOutDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showReminderSettingsDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = showSignOutDialog || showDeleteAccountDialog || showReminderSettingsDialog || showPrivacyDialog) {
        showSignOutDialog = false
        showDeleteAccountDialog = false
        showReminderSettingsDialog = false
        showPrivacyDialog = false
    }

    val initials = remember(displayName) {
        displayName
            .split(" ")
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .take(2)
            .joinToString("")
    }

    ProfileContent(
        modifier = modifier,
        displayName = displayName,
        initials = initials,
        email = email,
        isOnline = isOnline,
        remindersEnabled = remindersEnabled,
        reminderTimes = reminderTimes(reminderHour, reminderMinute, dailyMotivationEnabled),
        onRemindersChange = { enabled ->
            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                remindersEnabled = enabled
                ioScope.launch(Dispatchers.IO) { reminderScheduler.setRemindersEnabled(enabled) }
            }
        },
        onOpenReminders = { showReminderSettingsDialog = true },
        onOpenGuide = onOpenOnboardingTour,
        onOpenPrivacy = { showPrivacyDialog = true },
        onSignOut = { showSignOutDialog = true },
        onDeleteAccount = { showDeleteAccountDialog = true }
    )

    if (showSignOutDialog) {
        var pendingSyncCount by remember(showSignOutDialog) { mutableIntStateOf(0) }
        var signOutError by remember(showSignOutDialog) { mutableStateOf<String?>(null) }
        var showForceDiscardOption by remember(showSignOutDialog) { mutableStateOf(false) }

        LaunchedEffect(showSignOutDialog) {
            pendingSyncCount = authViewModel.pendingSyncCount()
            if (!isOnline && pendingSyncCount > 0) {
                showForceDiscardOption = true
            }
        }

        val hasUnsyncedWhileOffline = !isOnline && pendingSyncCount > 0

        AlertDialog(
            onDismissRequest = {
                if (!authState.isLoading) {
                    authViewModel.clearMessages()
                    showSignOutDialog = false
                }
            },
            containerColor = VirtueLuxury.SmokedCard,
            titleContentColor = VirtueLuxury.AlabasterText,
            textContentColor = VirtueLuxury.StoneMuted,
            title = {
                Text(
                    if (hasUnsyncedWhileOffline || showForceDiscardOption) stringResource(R.string.profile_dialog_unsynced_local_changes) else stringResource(R.string.profile_dialog_sign_out),
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        when {
                            hasUnsyncedWhileOffline ->
                                stringResource(R.string.profile_dialog_have_unsynced_change_s_are, pendingSyncCount)
                            pendingSyncCount > 0 ->
                                stringResource(R.string.profile_dialog_have_pending_change_s_virtue, pendingSyncCount)
                            else ->
                                stringResource(R.string.profile_dialog_all_rituals_blueprints_are_backed)
                        }
                    )

                    signOutError?.let { errorMsg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = VirtueLuxury.TerracottaContainer,
                            border = BorderStroke(1.dp, VirtueLuxury.TerracottaError.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.profile_dialog_reconnect_retry_or_choose_discard, errorMsg),
                                modifier = Modifier.padding(12.dp),
                                color = VirtueLuxury.OnTerracottaContainer,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (hasUnsyncedWhileOffline || showForceDiscardOption) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isOnline && signOutError != null) {
                            TextButton(
                                enabled = !authState.isLoading,
                                onClick = {
                                    signOutError = null
                                    authViewModel.signOut(
                                        forceDiscardUnsynced = false,
                                        onComplete = {
                                            showSignOutDialog = false
                                            onSignOut()
                                        },
                                        onUnsyncedFailure = { count, _, msg ->
                                            pendingSyncCount = count
                                            signOutError = msg
                                            showForceDiscardOption = true
                                        }
                                    )
                                }
                            ) {
                                Text(stringResource(R.string.profile_dialog_retry_sync), color = VirtueLuxury.HearthGlow, fontWeight = FontWeight.Bold)
                            }
                        }
                        Button(
                            enabled = !authState.isLoading,
                            onClick = {
                                authViewModel.signOut(
                                    forceDiscardUnsynced = true,
                                    onComplete = {
                                        showSignOutDialog = false
                                        onSignOut()
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VirtueLuxury.TerracottaError,
                                contentColor = VirtueLuxury.OnTerracotta
                            )
                        ) {
                            Text(
                                if (authState.isLoading) stringResource(R.string.profile_dialog_signing_out) else stringResource(R.string.profile_dialog_discard_sign_out),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Button(
                        enabled = !authState.isLoading,
                        onClick = {
                            signOutError = null
                            authViewModel.signOut(
                                forceDiscardUnsynced = false,
                                onComplete = {
                                    showSignOutDialog = false
                                    onSignOut()
                                },
                                onUnsyncedFailure = { count, _, msg ->
                                    pendingSyncCount = count
                                    signOutError = msg
                                    showForceDiscardOption = true
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VirtueLuxury.Hearth,
                            contentColor = VirtueLuxury.OnHearth
                        )
                    ) {
                        Text(
                            if (authState.isLoading) stringResource(R.string.profile_dialog_syncing) else stringResource(R.string.profile_dialog_sign_out_2),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !authState.isLoading,
                    onClick = {
                        authViewModel.clearMessages()
                        showSignOutDialog = false
                    }
                ) {
                    Text(stringResource(R.string.profile_dialog_cancel), color = VirtueLuxury.StoneMuted)
                }
            }
        )
    }

    if (showDeleteAccountDialog) {
        val coroutineScope = rememberCoroutineScope()
        val googleCancelledMessage = stringResource(R.string.profile_dialog_google_cancelled)
        val googleCredentialClient = remember(context) { GoogleCredentialClient(context) }
        val reauthMethod = remember(showDeleteAccountDialog) { authViewModel.requiredDeleteReauthMethod() }
        var confirmPassword by remember(showDeleteAccountDialog) { mutableStateOf("") }
        var showConfirmPassword by remember(showDeleteAccountDialog) { mutableStateOf(false) }
        var isVerifyingGoogle by remember(showDeleteAccountDialog) { mutableStateOf(false) }
        var localDialogError by remember(showDeleteAccountDialog) { mutableStateOf<String?>(null) }

        val isBusy = authState.isLoading || isVerifyingGoogle
        val displayedError = localDialogError ?: authState.errorMessage

        AlertDialog(
            onDismissRequest = {
                if (!isBusy) {
                    authViewModel.clearMessages()
                    showDeleteAccountDialog = false
                }
            },
            containerColor = VirtueLuxury.SmokedCard,
            titleContentColor = VirtueLuxury.AlabasterText,
            textContentColor = VirtueLuxury.StoneMuted,
            title = { Text(stringResource(R.string.profile_dialog_delete_account_permanently), style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(R.string.profile_dialog_permanently_deletes_account_all_rituals)
                    )

                    if (!isOnline) {
                        Text(
                            text = stringResource(R.string.profile_dialog_appear_be_offline_internet_connection),
                            color = VirtueLuxury.HearthGlow,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    when (reauthMethod) {
                        AccountReauthMethod.PASSWORD -> {
                            Text(
                                text = stringResource(R.string.profile_dialog_security_enter_current_password_verify),
                                style = MaterialTheme.typography.bodySmall,
                                color = VirtueLuxury.AlabasterText
                            )
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = {
                                    confirmPassword = it
                                    localDialogError = null
                                    if (authState.errorMessage != null) authViewModel.clearMessages()
                                },
                                label = { Text(stringResource(R.string.profile_dialog_current_password)) },
                                singleLine = true,
                                enabled = !isBusy,
                                visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                        Icon(
                                            imageVector = if (showConfirmPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = if (showConfirmPassword) stringResource(R.string.profile_dialog_hide_password) else stringResource(R.string.profile_dialog_show_password),
                                            tint = VirtueLuxury.StoneMuted
                                        )
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = VirtueLuxury.AlabasterText,
                                    unfocusedTextColor = VirtueLuxury.AlabasterText,
                                    focusedBorderColor = VirtueLuxury.TerracottaError,
                                    unfocusedBorderColor = VirtueLuxury.GlassBorderStrong,
                                    focusedLabelColor = VirtueLuxury.TerracottaError,
                                    unfocusedLabelColor = VirtueLuxury.StoneMuted,
                                    cursorColor = VirtueLuxury.TerracottaError,
                                    focusedContainerColor = VirtueLuxury.InputSurface,
                                    unfocusedContainerColor = VirtueLuxury.InputSurface
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        AccountReauthMethod.GOOGLE -> {
                            Text(
                                text = stringResource(R.string.profile_dialog_security_will_be_asked_verify),
                                style = MaterialTheme.typography.bodySmall,
                                color = VirtueLuxury.AlabasterText
                            )
                        }
                        AccountReauthMethod.UNSUPPORTED -> {
                            Text(
                                text = stringResource(R.string.profile_dialog_unable_determine_sign_provider_please),
                                style = MaterialTheme.typography.bodySmall,
                                color = VirtueLuxury.TerracottaError
                            )
                        }
                    }

                    displayedError?.let { errorMsg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = VirtueLuxury.TerracottaContainer,
                            border = BorderStroke(1.dp, VirtueLuxury.TerracottaError.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMsg,
                                modifier = Modifier.padding(12.dp),
                                color = VirtueLuxury.OnTerracottaContainer,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            },
            confirmButton = {
                val canSubmit = !isBusy && isOnline && when (reauthMethod) {
                    AccountReauthMethod.PASSWORD -> confirmPassword.isNotBlank()
                    AccountReauthMethod.GOOGLE -> true
                    AccountReauthMethod.UNSUPPORTED -> false
                }
                Button(
                    onClick = {
                        localDialogError = null
                        authViewModel.clearMessages()
                        when (reauthMethod) {
                            AccountReauthMethod.PASSWORD -> {
                                isDeletingAccountInProgress = true
                                authViewModel.deleteAccount(
                                    credential = DeleteReauthCredential.Password(confirmPassword),
                                    onDeleted = {
                                        isDeletingAccountInProgress = false
                                        showDeleteAccountDialog = false
                                        onAccountDeleted()
                                    }
                                )
                            }
                            AccountReauthMethod.GOOGLE -> {
                                coroutineScope.launch {
                                    isVerifyingGoogle = true
                                    try {
                                        val idToken = googleCredentialClient.getIdToken()
                                        isVerifyingGoogle = false
                                        isDeletingAccountInProgress = true
                                        authViewModel.deleteAccount(
                                            credential = DeleteReauthCredential.GoogleIdToken(idToken),
                                            onDeleted = {
                                                isDeletingAccountInProgress = false
                                                showDeleteAccountDialog = false
                                                onAccountDeleted()
                                            }
                                        )
                                    } catch (error: CancellationException) {
                                        isVerifyingGoogle = false
                                        isDeletingAccountInProgress = false
                                        throw error
                                    } catch (error: Exception) {
                                        isVerifyingGoogle = false
                                        isDeletingAccountInProgress = false
                                        localDialogError = error.localizedMessage?.takeIf(String::isNotBlank)
                                            ?: googleCancelledMessage
                                    }
                                }
                            }
                            AccountReauthMethod.UNSUPPORTED -> Unit
                        }
                    },
                    enabled = canSubmit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VirtueLuxury.TerracottaError,
                        contentColor = VirtueLuxury.OnTerracotta
                    )
                ) {
                    Text(
                        text = when {
                            isVerifyingGoogle -> stringResource(R.string.profile_dialog_verifying)
                            authState.isLoading -> stringResource(R.string.profile_dialog_deleting)
                            reauthMethod == AccountReauthMethod.GOOGLE -> stringResource(R.string.profile_dialog_verify_delete)
                            else -> stringResource(R.string.profile_dialog_delete_permanently)
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        authViewModel.clearMessages()
                        showDeleteAccountDialog = false
                    },
                    enabled = !isBusy
                ) {
                    Text(stringResource(R.string.profile_dialog_cancel), color = VirtueLuxury.StoneMuted)
                }
            }
        )
    }

    if (showReminderSettingsDialog) {
        val luxurySwitchColors = SwitchDefaults.colors(
            checkedThumbColor = VirtueLuxury.OnHearth,
            checkedTrackColor = VirtueLuxury.Hearth,
            uncheckedThumbColor = VirtueLuxury.StoneMuted,
            uncheckedTrackColor = VirtueLuxury.ElevatedSurface,
            uncheckedBorderColor = VirtueLuxury.GlassBorderStrong
        )

        AlertDialog(
            onDismissRequest = { showReminderSettingsDialog = false },
            containerColor = VirtueLuxury.SmokedCard,
            titleContentColor = VirtueLuxury.AlabasterText,
            textContentColor = VirtueLuxury.StoneMuted,
            title = { Text(stringResource(R.string.profile_dialog_daily_motivation_reminders), style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.profile_dialog_enable_daily_ritual_reminders), color = VirtueLuxury.AlabasterText, fontWeight = FontWeight.SemiBold)
                            Text(stringResource(R.string.profile_dialog_reminds_about_all_active_habits), style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = remindersEnabled,
                            colors = luxurySwitchColors,
                            onCheckedChange = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val hasPermission = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (!hasPermission) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        remindersEnabled = true
                                        ioScope.launch(Dispatchers.IO) { reminderScheduler.setRemindersEnabled(true) }
                                    }
                                } else {
                                    remindersEnabled = enabled
                                    ioScope.launch(Dispatchers.IO) { reminderScheduler.setRemindersEnabled(enabled) }
                                }
                            }
                        )
                    }
                    if (remindersEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.profile_dialog_morning_midday_motivation), color = VirtueLuxury.AlabasterText, fontWeight = FontWeight.SemiBold)
                                Text(stringResource(R.string.profile_dialog_9_00_am_daily_reflection), style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = dailyMotivationEnabled,
                                colors = luxurySwitchColors,
                                onCheckedChange = { enabled ->
                                    dailyMotivationEnabled = enabled
                                    ioScope.launch(Dispatchers.IO) { reminderScheduler.setDailyMotivationEnabled(enabled) }
                                }
                            )
                        }

                        Text(
                            text = stringResource(R.string.profile_dialog_primary_check_window),
                            style = MaterialTheme.typography.labelSmall,
                            color = VirtueLuxury.Hearth,
                            letterSpacing = 1.2.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(8, 14, 20, 22).forEach { hour ->
                                val label = reminderTimes(hour, 0, withMotivation = false)
                                FilterChip(
                                    selected = reminderHour == hour && reminderMinute == 0,
                                    onClick = {
                                        reminderHour = hour
                                        reminderMinute = 0
                                        ioScope.launch(Dispatchers.IO) { reminderScheduler.setReminderTime(hour, 0) }
                                    },
                                    label = { Text(label, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = VirtueLuxury.HearthContainer,
                                        selectedLabelColor = VirtueLuxury.HearthGlow,
                                        containerColor = VirtueLuxury.InputSurface,
                                        labelColor = VirtueLuxury.StoneMuted
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = reminderHour == hour && reminderMinute == 0,
                                        borderColor = VirtueLuxury.GlassBorder,
                                        selectedBorderColor = VirtueLuxury.Hearth.copy(alpha = 0.5f)
                                    )
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                activeTimePickerDialog?.dismiss()
                                val picker = android.app.TimePickerDialog(
                                    context,
                                    { _, selectedHour, selectedMinute ->
                                        reminderHour = selectedHour
                                        reminderMinute = selectedMinute
                                        ioScope.launch(Dispatchers.IO) {
                                            reminderScheduler.setReminderTime(selectedHour, selectedMinute)
                                        }
                                    },
                                    reminderHour,
                                    reminderMinute,
                                    false
                                )
                                picker.setOnDismissListener { activeTimePickerDialog = null }
                                activeTimePickerDialog = picker
                                picker.show()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.42f))
                        ) {
                            val timeLabel = reminderTimes(reminderHour, reminderMinute, withMotivation = false)
                            Text(stringResource(R.string.profile_dialog_custom_time_current, timeLabel), color = VirtueLuxury.HearthGlow, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                                    PackageManager.PERMISSION_GRANTED
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    ioScope.launch(Dispatchers.IO) {
                                        reminderScheduler.triggerImmediateReminderNow()
                                    }
                                    testNotificationFeedback = reminderSentMessage
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VirtueLuxury.SageContainer,
                                contentColor = VirtueLuxury.BotanicalSage
                            ),
                            border = BorderStroke(1.dp, VirtueLuxury.BotanicalSage.copy(alpha = 0.5f))
                        ) {
                            Text(stringResource(R.string.profile_dialog_send_test_motivation_reminder_now), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        testNotificationFeedback?.let { feedback ->
                            Text(
                                text = feedback,
                                color = VirtueLuxury.BotanicalSage,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    TextButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            }
                            runCatching { context.startActivity(intent) }
                        }
                    ) {
                        Text(stringResource(R.string.profile_dialog_open_android_notification_settings), color = VirtueLuxury.HearthGlow)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReminderSettingsDialog = false }) {
                    Text(stringResource(R.string.profile_dialog_done), color = VirtueLuxury.HearthGlow, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showPrivacyDialog) {
        PrivacyAndHealthPolicyDialog(
            onDismiss = { showPrivacyDialog = false }
        )
    }
}
