package com.virtue.habittracker.presentation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.virtue.habittracker.presentation.theme.AppThemeMode
import com.virtue.habittracker.presentation.theme.LocalIsThemeSwitching
import com.virtue.habittracker.presentation.theme.LocalOnThemeModeChange
import com.virtue.habittracker.presentation.theme.LocalThemeMode
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.virtue.habittracker.BuildConfig
import com.virtue.habittracker.domain.repository.AccountReauthMethod
import com.virtue.habittracker.domain.repository.DeleteReauthCredential
import com.virtue.habittracker.presentation.auth.AuthStateViewModel
import com.virtue.habittracker.presentation.auth.AuthViewModel
import com.virtue.habittracker.presentation.auth.GoogleCredentialClient
import com.virtue.habittracker.presentation.auth.SessionState
import com.virtue.habittracker.presentation.theme.VirtueGlassPill
import com.virtue.habittracker.presentation.theme.VirtueGlassTokens
import com.virtue.habittracker.presentation.theme.VirtueLuxury
import com.virtue.habittracker.presentation.theme.VirtueTabBackdropColor
import com.virtue.habittracker.presentation.theme.virtueGlassCard
import com.virtue.habittracker.reminders.HabitReminderScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun ProfileTab(
    modifier: Modifier,
    @Suppress("UNUSED_PARAMETER") visible: Boolean,
    onSignOut: () -> Unit,
    onAccountDeleted: () -> Unit = onSignOut,
    onOpenHistory: () -> Unit = {},
    onOpenPrograms: () -> Unit = {},
    onOpenOnboardingTour: () -> Unit = {},
    isOnline: Boolean = rememberInternetConnectivity(),
    authViewModel: AuthViewModel = hiltViewModel(),
    sessionViewModel: AuthStateViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val ioScope = rememberCoroutineScope()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val sessionState by sessionViewModel.state.collectAsStateWithLifecycle()
    val user = (sessionState as? SessionState.SignedIn)?.user
    val displayName = user?.displayName?.takeIf { it.isNotBlank() } ?: "Virtue Member"
    val email = user?.email?.takeIf { it.isNotBlank() } ?: "Synced with Virtue Cloud"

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
            testNotificationFeedback = "✓ Motivation & habit reminders sent to your notification bar!"
        }
    }

    var showSignOutDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showReminderSettingsDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    val initials = remember(displayName) {
        displayName
            .split(" ")
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .take(2)
            .joinToString("")
    }

    val isDark = VirtueLuxury.isDark
    val layout = VirtueLuxury.layout
    Column(
        modifier = modifier
            .background(VirtueTabBackdropColor)
            .verticalScroll(rememberScrollState())
            .padding(
                start = layout.screenHorizontalPadding,
                end = layout.screenHorizontalPadding,
                top = 6.dp,
                bottom = layout.bottomContentClearance
            ),
        verticalArrangement = Arrangement.spacedBy(layout.screenVerticalSpacing)
    ) {
        // Editorial Header
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "YOUR SANCTUARY",
                style = MaterialTheme.typography.labelSmall,
                color = VirtueLuxury.Hearth,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.8.sp
            )
            Text(
                text = "Your Profile",
                style = MaterialTheme.typography.headlineMedium,
                color = VirtueLuxury.AlabasterText
            )
            Text(
                text = "Your calm space, safely synced across your devices.",
                style = MaterialTheme.typography.bodyMedium,
                color = VirtueLuxury.StoneMuted
            )
        }

        // Brushed Champagne Gold Monogram Identity Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .virtueGlassCard(
                    shape = RoundedCornerShape(if (isDark) 24.dp else 26.dp),
                    warmChampagneTint = true,
                    darkBackground = VirtueLuxury.HeroCardGradient,
                    darkBorderColor = VirtueLuxury.HearthGlow.copy(alpha = 0.40f),
                    lightElevation = 16.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        VirtueLuxury.RewardGold.copy(alpha = 0.30f),
                                        VirtueLuxury.RewardContainer
                                    )
                                ),
                                shape = CircleShape
                            )
                            .border(1.dp, VirtueLuxury.RewardGold.copy(alpha = 0.52f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (initials.isNotBlank() && displayName != "Virtue Member") {
                            Text(
                                text = initials,
                                fontFamily = VirtueLuxury.EditorialSerif,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VirtueLuxury.RewardGoldBright,
                                letterSpacing = 1.2.sp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "User profile avatar",
                                tint = VirtueLuxury.RewardGoldBright,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = VirtueLuxury.AlabasterText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodyMedium,
                            color = VirtueLuxury.HearthGlow,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Cloud Sync Status Pill
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) VirtueLuxury.SageContainer else Color(0xD9FFFFFF),
                    border = BorderStroke(
                        1.dp,
                        if (isDark) VirtueLuxury.BotanicalSage.copy(alpha = 0.42f) else Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudDone,
                            contentDescription = "Cloud sync active",
                            tint = VirtueLuxury.BotanicalSage,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Works offline · Privately synced to your account",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isDark) VirtueLuxury.OnSageContainer else VirtueLuxury.BotanicalSage,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.2.sp
                        )
                    }
                }
            }
        }

        // Quick Workspace Shortcuts
        Text(
            text = "PREFERENCES & TOOLS",
            style = MaterialTheme.typography.labelSmall,
            color = VirtueLuxury.Hearth,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.5.sp
        )

        AppearancePreferenceCard(
            selectedMode = LocalThemeMode.current,
            isSwitching = LocalIsThemeSwitching.current,
            onSelectMode = LocalOnThemeModeChange.current
        )

        ProfileFeatureRow(
            icon = Icons.Filled.AutoAwesome,
            iconTint = VirtueLuxury.Hearth,
            title = "Quick Guide & Starter Habits",
            subtitle = "Add tiny starter habits or revisit how Virtue works",
            onClick = onOpenOnboardingTour
        )

        ProfileFeatureRow(
            icon = Icons.Filled.Insights,
            iconTint = VirtueLuxury.BotanicalSage,
            title = "Progress History & Archived Habits",
            subtitle = "View your weekly rhythm or restore archived habits",
            onClick = onOpenHistory
        )

        ProfileFeatureRow(
            icon = Icons.Filled.FitnessCenter,
            iconTint = VirtueLuxury.HearthGlow,
            title = "12 Guided Wellness Plans",
            subtitle = "Sleep, Calm, Focus, Strength & Self-Care",
            onClick = onOpenPrograms
        )

        val reminderLabel = if (!remindersEnabled) {
            "Off • Tap to enable gentle daily check-ins"
        } else {
            val minuteStr = reminderMinute.toString().padStart(2, '0')
            val formattedTime = when (reminderHour) {
                0 -> "12:$minuteStr AM"
                in 1..11 -> "$reminderHour:$minuteStr AM"
                12 -> "12:$minuteStr PM"
                else -> "${reminderHour - 12}:$minuteStr PM"
            }
            val boostText = if (dailyMotivationEnabled) " + 9 AM & 2 PM check-ins" else ""
            "Active at $formattedTime$boostText • Tap to customize or test"
        }

        ProfileFeatureRow(
            icon = Icons.Filled.NotificationsActive,
            iconTint = VirtueLuxury.AmberAccent,
            title = "Gentle Daily Reminders",
            subtitle = reminderLabel,
            onClick = {
                testNotificationFeedback = null
                showReminderSettingsDialog = true
            }
        )

        ProfileFeatureRow(
            icon = Icons.Filled.Policy,
            iconTint = VirtueLuxury.SlateAccent,
            title = "Privacy Policy & Health Disclaimer",
            subtitle = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) • Data safety & clinical notice",
            onClick = { showPrivacyDialog = true }
        )

        authState.errorMessage?.let { errorMsg ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = VirtueLuxury.TerracottaContainer),
                border = BorderStroke(1.dp, VirtueLuxury.TerracottaError.copy(alpha = 0.5f))
            ) {
                Text(
                    text = errorMsg,
                    modifier = Modifier.padding(14.dp),
                    color = VirtueLuxury.OnTerracottaContainer,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        // Sign Out Button (frosted glass pill in Light Mode)
        if (isDark) {
            Button(
                onClick = {
                    authViewModel.clearMessages()
                    showSignOutDialog = true
                },
                enabled = !authState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VirtueLuxury.SmokedCard,
                    contentColor = VirtueLuxury.HearthGlow
                ),
                border = BorderStroke(1.dp, VirtueLuxury.GlassBorderStrong)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Sign out",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Sign out of Virtue", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        } else {
            VirtueGlassPill(
                selected = false,
                enabled = !authState.isLoading,
                shape = RoundedCornerShape(18.dp),
                onClick = {
                    authViewModel.clearMessages()
                    showSignOutDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign out",
                        tint = VirtueGlassTokens.LightAccentText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Sign out of Virtue",
                        color = VirtueGlassTokens.LightAccentText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Delete Account Button (Google Play Account Deletion Policy compliance)
        OutlinedButton(
            onClick = {
                authViewModel.clearMessages()
                showDeleteAccountDialog = true
            },
            enabled = !authState.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = VirtueLuxury.TerracottaContainer.copy(alpha = 0.65f),
                contentColor = VirtueLuxury.TerracottaError
            ),
            border = BorderStroke(1.dp, VirtueLuxury.TerracottaError.copy(alpha = 0.42f))
        ) {
            Icon(
                imageVector = Icons.Filled.DeleteForever,
                contentDescription = "Delete account",
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                if (isDeletingAccountInProgress && authState.isLoading) "Deleting account..." else "Delete Account Permanently",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }

        Spacer(Modifier.height(12.dp))
    }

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
                    if (hasUnsyncedWhileOffline || showForceDiscardOption) "Unsynced Local Changes" else "Sign out?",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        when {
                            hasUnsyncedWhileOffline ->
                                "You have $pendingSyncCount unsynced change(s) and are currently offline. Signing out now will permanently discard those changes on this device. Reconnect first to back them up safely."
                            pendingSyncCount > 0 ->
                                "You have $pendingSyncCount pending change(s). Virtue will sync them to your private cloud before signing out."
                            else ->
                                "All your rituals and blueprints are backed up in your private vault."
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
                                text = "$errorMsg Reconnect to retry, or choose Discard & Sign Out.",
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
                                Text("Retry Sync", color = VirtueLuxury.HearthGlow, fontWeight = FontWeight.Bold)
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
                                if (authState.isLoading) "Signing out..." else "Discard & Sign Out",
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
                            if (authState.isLoading) "Syncing..." else "Sign out",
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
                    Text("Cancel", color = VirtueLuxury.StoneMuted)
                }
            }
        )
    }

    if (showDeleteAccountDialog) {
        val coroutineScope = rememberCoroutineScope()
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
            title = { Text("Delete Account Permanently?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "This permanently deletes your account, all rituals, check-in history, and active blueprints from this device and the cloud. This action cannot be undone."
                    )

                    if (!isOnline) {
                        Text(
                            text = "You appear to be offline. An internet connection is required to verify your identity and erase cloud data.",
                            color = VirtueLuxury.HearthGlow,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    when (reauthMethod) {
                        AccountReauthMethod.PASSWORD -> {
                            Text(
                                text = "For your security, enter your current password to verify before deleting.",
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
                                label = { Text("Current password") },
                                singleLine = true,
                                enabled = !isBusy,
                                visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                        Icon(
                                            imageVector = if (showConfirmPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = if (showConfirmPassword) "Hide password" else "Show password",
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
                                text = "For your security, you will be asked to verify with your Google account before any cloud data is erased.",
                                style = MaterialTheme.typography.bodySmall,
                                color = VirtueLuxury.AlabasterText
                            )
                        }
                        AccountReauthMethod.UNSUPPORTED -> {
                            Text(
                                text = "Unable to determine your sign-in provider. Please sign out, sign back in, and try again.",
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
                                            ?: "Google verification was cancelled. Your account was not deleted."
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
                            isVerifyingGoogle -> "Verifying..."
                            authState.isLoading -> "Deleting..."
                            reauthMethod == AccountReauthMethod.GOOGLE -> "Verify & Delete"
                            else -> "Delete Permanently"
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
                    Text("Cancel", color = VirtueLuxury.StoneMuted)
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
            title = { Text("Daily Motivation & Reminders", style = MaterialTheme.typography.headlineSmall) },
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
                            Text("Enable daily ritual reminders", color = VirtueLuxury.AlabasterText, fontWeight = FontWeight.SemiBold)
                            Text("Reminds you about all active habits daily", style = MaterialTheme.typography.bodySmall)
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
                                Text("Morning & Midday Motivation", color = VirtueLuxury.AlabasterText, fontWeight = FontWeight.SemiBold)
                                Text("9:00 AM daily reflection + 2:00 PM momentum check", style = MaterialTheme.typography.bodySmall)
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
                            text = "PRIMARY CHECK-IN WINDOW",
                            style = MaterialTheme.typography.labelSmall,
                            color = VirtueLuxury.Hearth,
                            letterSpacing = 1.2.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(8 to "8 AM", 14 to "2 PM", 20 to "8 PM", 22 to "10 PM").forEach { (hour, label) ->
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
                            val minStr = reminderMinute.toString().padStart(2, '0')
                            val timeLabel = when (reminderHour) {
                                0 -> "12:$minStr AM"
                                in 1..11 -> "$reminderHour:$minStr AM"
                                12 -> "12:$minStr PM"
                                else -> "${reminderHour - 12}:$minStr PM"
                            }
                            Text("Custom Time (Current: $timeLabel)", color = VirtueLuxury.HearthGlow, fontWeight = FontWeight.SemiBold)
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
                                    testNotificationFeedback = "✓ Motivation & habit reminders sent to your notification bar!"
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
                            Text("Send Test Motivation & Reminder Now", fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
                        Text("Open Android Notification Settings", color = VirtueLuxury.HearthGlow)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReminderSettingsDialog = false }) {
                    Text("Done", color = VirtueLuxury.HearthGlow, fontWeight = FontWeight.Bold)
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

@Composable
private fun AppearancePreferenceCard(
    selectedMode: AppThemeMode,
    isSwitching: Boolean,
    onSelectMode: (AppThemeMode) -> Unit
) {
    val isDark = VirtueLuxury.isDark
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .virtueGlassCard(
                shape = RoundedCornerShape(if (isDark) 18.dp else 22.dp),
                lightElevation = 13.dp
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            if (isDark) VirtueLuxury.Hearth.copy(alpha = 0.14f) else VirtueGlassTokens.LightMutedIconWell,
                            CircleShape
                        )
                        .border(1.dp, VirtueLuxury.GlassBorderSubtle, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSwitching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = VirtueLuxury.Hearth,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = "Appearance theme",
                            tint = if (isDark) VirtueLuxury.Hearth else VirtueLuxury.BotanicalSage,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Sanctuary Appearance",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = VirtueLuxury.AlabasterText
                    )
                    Text(
                        text = if (isSwitching) "Applying theme across sanctuary…" else selectedMode.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSwitching) VirtueLuxury.HearthGlow else VirtueLuxury.StoneMuted
                    )
                }
            }

            val segmentTrackShape = if (isDark) RoundedCornerShape(14.dp) else CircleShape
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(segmentTrackShape)
                    .background(if (isDark) VirtueLuxury.InputSurface else Color(0x88FFFFFF))
                    .border(
                        1.dp,
                        if (isDark) VirtueLuxury.GlassBorderSubtle else Color(0xCCFFFFFF),
                        segmentTrackShape
                    )
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AppThemeMode.entries.forEach { mode ->
                    val isSelected = selectedMode == mode
                    val modeIcon = when (mode) {
                        AppThemeMode.SYSTEM -> Icons.Filled.SettingsBrightness
                        AppThemeMode.LIGHT -> Icons.Filled.LightMode
                        AppThemeMode.DARK -> Icons.Filled.DarkMode
                    }
                    if (isDark) {
                        Surface(
                            onClick = {
                                if (!isSelected && !isSwitching) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectMode(mode)
                                }
                            },
                            enabled = !isSwitching,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) VirtueLuxury.HearthContainer else Color.Transparent,
                            border = if (isSelected) {
                                BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.48f))
                            } else {
                                null
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = modeIcon,
                                    contentDescription = mode.label,
                                    tint = if (isSelected) VirtueLuxury.HearthGlow else VirtueLuxury.StoneMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) VirtueLuxury.HearthGlow else VirtueLuxury.StoneMuted,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else if (isSelected) {
                        VirtueGlassPill(
                            selected = true,
                            enabled = !isSwitching,
                            onClick = {},
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = modeIcon,
                                    contentDescription = mode.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable(enabled = !isSwitching) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectMode(mode)
                                }
                                .padding(horizontal = 4.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = modeIcon,
                                    contentDescription = mode.label,
                                    tint = VirtueLuxury.StoneMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = VirtueLuxury.AlabasterText,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileFeatureRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)?
) {
    val isDark = VirtueLuxury.isDark
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .virtueGlassCard(
                shape = RoundedCornerShape(if (isDark) 18.dp else 22.dp),
                lightElevation = 12.dp
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        if (isDark) iconTint.copy(alpha = 0.14f) else VirtueGlassTokens.LightMutedIconWell,
                        CircleShape
                    )
                    .border(1.dp, VirtueLuxury.GlassBorderSubtle, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isDark) iconTint else VirtueLuxury.BotanicalSage,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = VirtueLuxury.AlabasterText
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = VirtueLuxury.StoneMuted
                )
            }
            if (onClick != null) {
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = if (isDark) VirtueLuxury.Hearth else VirtueGlassTokens.LightAccentText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
