package com.kryphralabs.virtue.habittracker.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.BuildConfig
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.presentation.components.AppBar
import com.kryphralabs.virtue.habittracker.presentation.components.IconTile
import com.kryphralabs.virtue.habittracker.presentation.components.SecondaryGlassButton
import com.kryphralabs.virtue.habittracker.presentation.components.SegmentedControl
import com.kryphralabs.virtue.habittracker.presentation.components.floatingNavBarClearance
import com.kryphralabs.virtue.habittracker.presentation.theme.AppThemeMode
import com.kryphralabs.virtue.habittracker.presentation.theme.GlassCard
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalOnThemeModeChange
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalThemeMode
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.softShadow
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Fixed hours of the motivation messages, see HabitReminderScheduler. */
private val MotivationTimes = LocalTime.of(9, 0) to LocalTime.of(14, 0)

/** The times shown under "Daily reminders", in the phone's own time format. */
@Composable
internal fun reminderTimes(hour: Int, minute: Int, withMotivation: Boolean): String {
    val format = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
    val main = LocalTime.of(hour, minute).format(format)
    if (!withMotivation) return main
    return stringResource(
        R.string.profile_reminders_motivation,
        main,
        MotivationTimes.first.format(format),
        MotivationTimes.second.format(format)
    )
}

@Composable
internal fun ProfileContent(
    displayName: String,
    initials: String,
    email: String,
    isOnline: Boolean,
    remindersEnabled: Boolean,
    reminderTimes: String,
    onRemindersChange: (Boolean) -> Unit,
    onOpenReminders: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalVirtueColors.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = floatingNavBarClearance() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            AppBar(
                overline = stringResource(R.string.profile_overline),
                title = stringResource(R.string.profile_title)
            )
        }
        item(key = "identity") { IdentityCard(displayName, initials, email, isOnline) }
        if (PREMIUM_UI_ENABLED) item(key = "premium") { PremiumCard(onUpgrade = {}) }
        item(key = "settings") {
            GlassCard(Modifier.fillMaxWidth()) {
                Column {
                    AppearanceRow()
                    HorizontalDivider(color = colors.track)
                    val switchLabel = stringResource(R.string.profile_reminders)
                    SettingsRow(
                        icon = Icons.Outlined.NotificationsNone,
                        title = switchLabel,
                        subtitle = if (remindersEnabled) reminderTimes else stringResource(R.string.profile_reminders_off),
                        onClick = onOpenReminders
                    ) {
                        Switch(
                            checked = remindersEnabled,
                            onCheckedChange = onRemindersChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onSuccess,
                                checkedTrackColor = colors.success,
                                uncheckedThumbColor = colors.textMuted,
                                uncheckedTrackColor = colors.track,
                                uncheckedBorderColor = colors.textMuted
                            ),
                            modifier = Modifier.semantics { contentDescription = switchLabel }
                        )
                    }
                    HorizontalDivider(color = colors.track)
                    SettingsRow(
                        icon = Icons.Outlined.AutoAwesome,
                        title = stringResource(R.string.profile_guide),
                        subtitle = stringResource(R.string.profile_guide_body),
                        onClick = onOpenGuide
                    )
                    HorizontalDivider(color = colors.track)
                    SettingsRow(
                        icon = Icons.Outlined.Shield,
                        title = stringResource(R.string.profile_privacy),
                        subtitle = stringResource(R.string.profile_version, BuildConfig.VERSION_NAME),
                        onClick = onOpenPrivacy
                    )
                }
            }
        }
        item(key = "sign_out") {
            SecondaryGlassButton(
                text = stringResource(R.string.profile_sign_out),
                icon = Icons.AutoMirrored.Outlined.Logout,
                onClick = onSignOut,
                minHeight = 52.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item(key = "delete") {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onDeleteAccount)
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.profile_delete),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.danger
                    )
                }
            }
        }
    }
}

@Composable
private fun IdentityCard(name: String, initials: String, email: String, isOnline: Boolean) {
    val colors = LocalVirtueColors.current
    GlassCard(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp).semantics(mergeDescendants = true) { },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.size(56.dp).border(2.dp, colors.accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.accent,
                    modifier = Modifier.clearAndSetSemantics { }
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(if (isOnline) R.string.profile_synced else R.string.profile_offline),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isOnline) colors.success else colors.textMuted,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun PremiumCard(onUpgrade: () -> Unit) {
    val colors = LocalVirtueColors.current
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .softShadow(shape)
            .clip(shape)
            .background(colors.premiumGradient)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(Icons.Outlined.WorkspacePremium, contentDescription = null, tint = colors.onCover, modifier = Modifier.size(28.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.go_premium), style = MaterialTheme.typography.titleMedium, color = colors.onCover)
            Text(stringResource(R.string.profile_premium_body), style = MaterialTheme.typography.bodyMedium, color = colors.onCover)
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(colors.onCover)
                .clickable(role = Role.Button, onClick = onUpgrade)
                .heightIn(min = 48.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.profile_upgrade),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onPremiumButton
            )
        }
    }
}

@Composable
private fun AppearanceRow() {
    val mode = LocalThemeMode.current
    val onModeChange = LocalOnThemeModeChange.current
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.profile_appearance),
            style = MaterialTheme.typography.titleSmall,
            color = LocalVirtueColors.current.textPrimary
        )
        SegmentedControl(
            items = AppThemeMode.entries,
            selectedItem = mode,
            onItemSelected = onModeChange,
            labelProvider = {
                stringResource(
                    when (it) {
                        AppThemeMode.SYSTEM -> R.string.profile_theme_system
                        AppThemeMode.LIGHT -> R.string.profile_theme_light
                        AppThemeMode.DARK -> R.string.profile_theme_dark
                    }
                )
            },
            nested = true
        )
    }
}

/** Opens [onClick] on tap. Shows a chevron unless [trailing] is given. */
@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = LocalVirtueColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 60.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconTile(icon)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) {
            trailing()
        } else {
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = colors.textMuted)
        }
    }
}
