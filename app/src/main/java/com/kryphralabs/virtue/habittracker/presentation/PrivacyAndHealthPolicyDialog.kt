package com.kryphralabs.virtue.habittracker.presentation

import androidx.compose.ui.res.stringResource
import com.kryphralabs.virtue.habittracker.R
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kryphralabs.virtue.habittracker.BuildConfig
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLuxury

object VirtuePolicyLinks {
    const val PRIVACY_POLICY_HTTPS_URL =
        "https://d9169839-oss.github.io/vitue-habit-tracking-app/privacy-policy.html"
    const val ACCOUNT_DELETION_HTTPS_URL =
        "https://d9169839-oss.github.io/vitue-habit-tracking-app/account-deletion.html"
    const val GITHUB_POLICY_MD_HTTPS_URL =
        "https://github.com/d9169839-oss/vitue-habit-tracking-app/blob/main/docs/PRIVACY_POLICY.md"
    const val SUPPORT_EMAIL = "ysajjad810@gmail.com"
}

@Composable
fun PrivacyAndHealthPolicyDialog(
    onDismiss: () -> Unit,
    initialSection: Int = 0
) {
    val uriHandler = LocalUriHandler.current
    var selectedTab by remember { mutableIntStateOf(initialSection) }
    var isOpeningPolicyBrowser by remember { mutableStateOf(false) }
    var isOpeningDeletionBrowser by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    BackHandler(onBack = onDismiss)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedSurface),
            border = BorderStroke(1.dp, VirtueLuxury.GlassBorderStrong)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = VirtueLuxury.HearthContainer,
                        border = BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.40f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Policy,
                            contentDescription = stringResource(R.string.policy_privacy_health_policy),
                            tint = VirtueLuxury.HearthGlow,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.policy_privacy_health_policy),
                            style = MaterialTheme.typography.headlineSmall,
                            color = VirtueLuxury.AlabasterText
                        )
                        Text(
                            text = stringResource(R.string.policy_google_play_compliant_v, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                            style = MaterialTheme.typography.labelSmall,
                            color = VirtueLuxury.StoneMuted
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        0 to stringResource(R.string.policy_privacy_data),
                        1 to stringResource(R.string.policy_health_terms),
                        2 to stringResource(R.string.policy_deletion_rights)
                    ).forEach { (index, title) ->
                        FilterChip(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            label = {
                                Text(
                                    text = title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VirtueLuxury.HearthContainer,
                                selectedLabelColor = VirtueLuxury.HearthGlow,
                                containerColor = VirtueLuxury.ElevatedSurface,
                                labelColor = VirtueLuxury.StoneMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedTab == index,
                                borderColor = VirtueLuxury.GlassBorder,
                                selectedBorderColor = VirtueLuxury.Hearth.copy(alpha = 0.5f)
                            )
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        0 -> PrivacyAndDataSafetySection()
                        1 -> HealthAndMedicalPolicySection()
                        else -> AccountDeletionAndRightsSection()
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (!isOpeningPolicyBrowser) {
                                isOpeningPolicyBrowser = true
                                scope.launch {
                                    runCatching {
                                        uriHandler.openUri(VirtuePolicyLinks.PRIVACY_POLICY_HTTPS_URL)
                                    }.onFailure {
                                        runCatching {
                                            uriHandler.openUri(VirtuePolicyLinks.GITHUB_POLICY_MD_HTTPS_URL)
                                        }
                                    }
                                    delay(1400)
                                    isOpeningPolicyBrowser = false
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        enabled = !isOpeningPolicyBrowser,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VirtueLuxury.HearthContainer,
                            contentColor = VirtueLuxury.HearthGlow
                        ),
                        border = BorderStroke(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.42f))
                    ) {
                        if (isOpeningPolicyBrowser) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = VirtueLuxury.HearthGlow
                            )
                            Spacer(Modifier.size(8.dp))
                            Text(
                                text = stringResource(R.string.policy_opening_browser),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.size(8.dp))
                            Text(
                                text = stringResource(R.string.policy_open_official_https_policy_github),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (!isOpeningDeletionBrowser) {
                                    isOpeningDeletionBrowser = true
                                    scope.launch {
                                        runCatching {
                                            uriHandler.openUri(VirtuePolicyLinks.ACCOUNT_DELETION_HTTPS_URL)
                                        }
                                        delay(1400)
                                        isOpeningDeletionBrowser = false
                                    }
                                }
                            },
                            enabled = !isOpeningDeletionBrowser,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, VirtueLuxury.TerracottaError.copy(alpha = 0.42f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = VirtueLuxury.TerracottaError
                            )
                        ) {
                            if (isOpeningDeletionBrowser) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = VirtueLuxury.TerracottaError
                                )
                                Spacer(Modifier.size(6.dp))
                                Text(
                                    text = stringResource(R.string.policy_opening),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.policy_https_deletion_portal),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        TextButton(onClick = onDismiss) {
                            Text(
                                text = stringResource(R.string.policy_done),
                                color = VirtueLuxury.HearthGlow,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyAndDataSafetySection() {
    PolicyBannerCard(
        icon = Icons.Filled.VerifiedUser,
        accentColor = VirtueLuxury.BotanicalSage,
        title = stringResource(R.string.policy_100_ad_free_zero_data),
        body = stringResource(R.string.policy_virtue_habit_tracker_embeds_zero)
    )

    PolicySectionCard(
        title = stringResource(R.string.policy_1_what_data_we_collect),
        bullets = listOf(
            stringResource(R.string.policy_account_identity_email_address_display),
            stringResource(R.string.policy_habits_program_progress_custom_habit),
            stringResource(R.string.policy_device_biometric_calibration_biological_sex)
        )
    )

    PolicySectionCard(
        title = stringResource(R.string.policy_2_encryption_cloud_security),
        bullets = listOf(
            stringResource(R.string.policy_transit_at_rest_encryption_all),
            stringResource(R.string.policy_strict_uid_isolation_firestore_security),
            stringResource(R.string.policy_permissions_used_internet_access_network)
        )
    )
}

@Composable
private fun HealthAndMedicalPolicySection() {
    PolicyBannerCard(
        icon = Icons.Filled.HealthAndSafety,
        accentColor = VirtueLuxury.Hearth,
        title = stringResource(R.string.policy_google_play_health_apps_disclosure),
        body = stringResource(R.string.policy_virtue_habit_tracker_general_self)
    )

    PolicySectionCard(
        title = stringResource(R.string.policy_1_fitness_metabolic_calculations_bmr),
        bullets = listOf(
            stringResource(R.string.policy_caloric_estimates_basal_metabolic_rate),
            stringResource(R.string.policy_all_physical_training_routines_metabolic),
            stringResource(R.string.policy_always_consult_qualified_physician_or)
        )
    )

    PolicySectionCard(
        title = stringResource(R.string.policy_2_cbt_inspired_mindfulness_sleep),
        bullets = listOf(
            stringResource(R.string.policy_our_stress_regulation_sleep_hygiene),
            stringResource(R.string.policy_these_programs_do_not_diagnose),
            stringResource(R.string.policy_emergency_notice_if_are_experiencing)
        )
    )

    PolicySectionCard(
        title = stringResource(R.string.policy_3_terms_use_summary),
        bullets = listOf(
            stringResource(R.string.policy_personal_non_commercial_use_virtue),
            stringResource(R.string.policy_account_responsibility_are_responsible_maintaining),
            stringResource(R.string.policy_availability_as_service_offline_first)
        )
    )
}

@Composable
private fun AccountDeletionAndRightsSection() {
    PolicyBannerCard(
        icon = Icons.Filled.Lock,
        accentColor = VirtueLuxury.HearthGlow,
        title = stringResource(R.string.policy_instant_self_service_account_deletion),
        body = stringResource(R.string.policy_own_100_data_deleting_account)
    )

    PolicySectionCard(
        title = stringResource(R.string.policy_1_two_ways_delete_account),
        bullets = listOf(
            stringResource(R.string.policy_app_instant_deletion_go_profile),
            stringResource(R.string.policy_web_email_deletion_no_app, VirtuePolicyLinks.SUPPORT_EMAIL)
        )
    )

    PolicySectionCard(
        title = stringResource(R.string.policy_2_gdpr_ccpa_childrens_privacy),
        bullets = listOf(
            stringResource(R.string.policy_statutory_rights_under_gdpr_uk),
            stringResource(R.string.policy_childrens_privacy_virtue_habit_tracker),
            stringResource(R.string.policy_data_controller_contact_package_id, VirtuePolicyLinks.SUPPORT_EMAIL)
        )
    )
}

@Composable
private fun PolicyBannerCard(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    body: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = accentColor.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.38f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = VirtueLuxury.AlabasterText
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = VirtueLuxury.StoneMuted,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun PolicySectionCard(
    title: String,
    bullets: List<String>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(VirtueLuxury.ElevatedSurface, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = VirtueLuxury.HearthGlow
        )
        bullets.forEach { item ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "•",
                    color = VirtueLuxury.Hearth,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = item,
                    style = MaterialTheme.typography.bodySmall,
                    color = VirtueLuxury.AlabasterText.copy(alpha = 0.85f),
                    lineHeight = 18.sp
                )
            }
        }
    }
}
