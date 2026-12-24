package com.kryphralabs.virtue.habittracker.presentation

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

    val colors = LocalVirtueColors.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = 100.dp),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. AppBar
        item(key = "profile_appbar") {
            com.kryphralabs.virtue.habittracker.presentation.components.AppBar(
                overline = "YOUR SANCTUARY",
                title = "Profile"
            )
        }

        // 2. Identity Card
        item(key = "profile_identity_card") {
            com.kryphralabs.virtue.habittracker.presentation.theme.GlassCard(
                modifier = Modifier.fillMaxWidth()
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
                        // 56dp Avatar Circle
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(colors.accent.copy(alpha = 0.15f), CircleShape)
                                .border(BorderStroke(1.5.dp, colors.accent), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (initials.isNotBlank() && displayName != "Virtue Member") {
                                Text(
                                    text = initials,
                                    fontFamily = com.kryphralabs.virtue.habittracker.presentation.theme.EditorialSerifFontFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.accent
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = "User profile avatar",
                                    tint = colors.accent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = displayName,
                                fontFamily = com.kryphralabs.virtue.habittracker.presentation.theme.EditorialSerifFontFamily,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = email,
                                fontSize = 13.sp,
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Sync Status Line
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudDone,
                            contentDescription = "Sync status",
                            tint = colors.success,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Synced · works offline",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.success
                        )
                    }
                }
            }
        }

        // 3. Premium Card (clay gradient fill)
        item(key = "profile_premium_card") {
            val clayGradient = Brush.linearGradient(listOf(Color(0xFFC2693C), Color(0xFF6E2F15)))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(clayGradient, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Go Premium",
                                fontFamily = com.kryphralabs.virtue.habittracker.presentation.theme.EditorialSerifFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "Unlock all guided plans & custom themes",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(CircleShape)
                            .background(Color.White, CircleShape)
                            .clickable { onOpenPrograms() }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Upgrade",
                            fontFamily = com.kryphralabs.virtue.habittracker.presentation.theme.CleanSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF6E2F15)
                        )
                    }
                }
            }
        }

        // 4. One Grouped Glass List with Dividers
        item(key = "profile_grouped_list") {
            com.kryphralabs.virtue.habittracker.presentation.theme.GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Row 1: Appearance (Segmented Control)
                    val themeMode = LocalThemeMode.current
                    val onThemeModeChange = LocalOnThemeModeChange.current
                    val modes = listOf(AppThemeMode.SYSTEM, AppThemeMode.LIGHT, AppThemeMode.DARK)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Appearance",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        com.kryphralabs.virtue.habittracker.presentation.components.SegmentedControl(
                            items = modes,
                            selectedItem = themeMode,
                            onItemSelected = { onThemeModeChange(it) },
                            labelProvider = { m ->
                                when (m) {
                                    AppThemeMode.SYSTEM -> "System"
                                    AppThemeMode.LIGHT -> "Light"
                                    AppThemeMode.DARK -> "Dark"
                                }
                            }
                        )
                    }

                    HorizontalDivider(color = colors.cardBorder)

                    // Row 2: Daily Reminders
                    val reminderTimeStr = when (reminderHour) {
                        0 -> "12:${reminderMinute.toString().padStart(2, '0')} AM"
                        in 1..11 -> "$reminderHour:${reminderMinute.toString().padStart(2, '0')} AM"
                        12 -> "12:${reminderMinute.toString().padStart(2, '0')} PM"
                        else -> "${reminderHour - 12}:${reminderMinute.toString().padStart(2, '0')} PM"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .clickable { showReminderSettingsDialog = true }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent.copy(alpha = 0.12f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationsActive,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Daily Reminders",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (remindersEnabled) "Active at $reminderTimeStr" else "Off · Tap to enable",
                                    fontSize = 12.sp,
                                    color = colors.textMuted
                                )
                            }
                        }
                        Switch(
                            checked = remindersEnabled,
                            onCheckedChange = { checked ->
                                if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    remindersEnabled = checked
                                    ioScope.launch(Dispatchers.IO) { reminderScheduler.setRemindersEnabled(checked) }
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onPrimaryButton,
                                checkedTrackColor = colors.primaryButton,
                                uncheckedThumbColor = colors.textMuted,
                                uncheckedTrackColor = colors.card
                            )
                        )
                    }

                    HorizontalDivider(color = colors.cardBorder)

                    // Row 3: Quick Guide
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .clickable { onOpenOnboardingTour() }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent.copy(alpha = 0.12f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Quick Guide & Starter Habits",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Revisit how Virtue works & add starter rituals",
                                    fontSize = 12.sp,
                                    color = colors.textMuted
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    HorizontalDivider(color = colors.cardBorder)

                    // Row 4: Privacy & Health Notice
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .clickable { showPrivacyDialog = true }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent.copy(alpha = 0.12f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Policy,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Privacy & Health Notice",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) · Clinical safety",
                                    fontSize = 12.sp,
                                    color = colors.textMuted
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // 5. Sign Out Button (52dp full width)
        item(key = "profile_signout_button") {
            com.kryphralabs.virtue.habittracker.presentation.components.SecondaryGlassButton(
                text = "Sign Out",
                onClick = { showSignOutDialog = true },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 6. Delete Account Danger Text Button
        item(key = "profile_delete_account_button") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Delete Account",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.danger,
                    modifier = Modifier.clickable { showDeleteAccountDialog = true }
                )
            }
        }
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
