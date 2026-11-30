package com.virtue.habittracker.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * "Evergreen Sanctuary" design tokens — a warm, healing, premium palette for a
 * self-renewal platform.
 *
 * Colour roles (keep them consistent so every colour carries meaning):
 *  - Forest surfaces  → calm, safety, nature. The quiet room the user returns to.
 *  - Hearth (warm clay/apricot) → warmth, belonging, "home". Primary actions & selection.
 *  - Botanical Sage   → growth & healing. Completed habits and positive progress only.
 *  - Reward Gold      → earned moments only (perfect days, streaks, milestones, finished programs).
 *  - Rest Neutral     → skipped / not-yet states. Never punishing red for a missed habit.
 *  - Terracotta       → genuine errors and destructive actions only.
 */
object VirtueLuxury {
    // Forest surfaces
    val ForestNight = Color(0xFF0C110F)
    val SmokedSurface = Color(0xFF121815)
    val SmokedCard = Color(0xFF161E1A)
    val ElevatedSurface = Color(0xFF1E2722)
    val InputSurface = Color(0xFF101613)

    // Hairline "glass" borders with a warm linen tint
    val GlassBorder = Color(0x1FF2EDE4)       // 12% linen specular hairline
    val GlassBorderSubtle = Color(0x12F2EDE4) // 7% linen subtle divider
    val GlassBorderStrong = Color(0x33F2EDE4) // 20% linen top-lit highlight

    // Hearth — warm clay / apricot: primary brand & action colour
    val Hearth = Color(0xFFE0A97E)
    val HearthGlow = Color(0xFFF0C6A2)
    val HearthMuted = Color(0xFFA57D5E)
    val OnHearth = Color(0xFF2A160A)
    val HearthContainer = Color(0xFF2A1E16)

    // Botanical Sage — growth, healing, completion
    val BotanicalSage = Color(0xFF86BC97)
    val OnBotanicalSage = Color(0xFF08190F)
    val SageContainer = Color(0xFF15261C)

    // Reward Gold — reserved for earned achievements only
    val RewardGold = Color(0xFFD9B66C)
    val RewardGoldBright = Color(0xFFEBD08F)
    val OnRewardGold = Color(0xFF221A08)
    val RewardContainer = Color(0xFF2A2414)

    // Rest Neutral — gentle, non-judgemental "skipped / not yet" state
    val RestNeutral = Color(0xFFA39C91)
    val RestContainer = Color(0xFF1D221F)

    // Terracotta — real errors & destructive actions
    val TerracottaError = Color(0xFFD0796B)
    val OnTerracotta = Color(0xFF240B09)
    val TerracottaContainer = Color(0xFF2A1714)

    // Typography colours
    val AlabasterText = Color(0xFFF2EDE4) // warm linen
    val StoneMuted = Color(0xFFA3A89F)    // sage-stone grey
    val PewterSubtle = Color(0xFF6E756E)

    val EditorialSerif: FontFamily = FontFamily.Serif
    val CleanSans: FontFamily = FontFamily.SansSerif

    /** Forest-glade hero gradient with a faint warm hearth glow in the corner. */
    val HeroCardGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF22291F),
            Color(0xFF17201B),
            Color(0xFF111714)
        ),
        start = Offset(0f, 0f),
        end = Offset(950f, 950f)
    )

    /** Gilded gradient used only when the user has earned a reward moment. */
    val RewardCardGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF2E2816),
            Color(0xFF1B1F17),
            Color(0xFF111714)
        ),
        start = Offset(0f, 0f),
        end = Offset(950f, 950f)
    )

    val SmokedGlassGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF18201C),
            Color(0xFF121815)
        )
    )
}

private val VirtueColors = darkColorScheme(
    primary = VirtueLuxury.Hearth,
    onPrimary = VirtueLuxury.OnHearth,
    primaryContainer = VirtueLuxury.HearthContainer,
    onPrimaryContainer = VirtueLuxury.HearthGlow,
    secondary = VirtueLuxury.BotanicalSage,
    onSecondary = VirtueLuxury.OnBotanicalSage,
    secondaryContainer = VirtueLuxury.SageContainer,
    onSecondaryContainer = Color(0xFFCBE7D3),
    tertiary = VirtueLuxury.RewardGold,
    onTertiary = VirtueLuxury.OnRewardGold,
    tertiaryContainer = VirtueLuxury.RewardContainer,
    onTertiaryContainer = Color(0xFFF3E2B8),
    background = VirtueLuxury.ForestNight,
    surface = VirtueLuxury.SmokedSurface,
    surfaceVariant = VirtueLuxury.ElevatedSurface,
    onBackground = VirtueLuxury.AlabasterText,
    onSurface = VirtueLuxury.AlabasterText,
    onSurfaceVariant = VirtueLuxury.StoneMuted,
    outline = VirtueLuxury.GlassBorderStrong,
    outlineVariant = VirtueLuxury.GlassBorder,
    error = VirtueLuxury.TerracottaError,
    onError = VirtueLuxury.OnTerracotta,
    errorContainer = VirtueLuxury.TerracottaContainer,
    onErrorContainer = Color(0xFFF5C7BF)
)

private val VirtueTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.2.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.2.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.25.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.4.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.8.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.1.sp
    )
)

@Composable
fun VirtueHabitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VirtueColors,
        typography = VirtueTypography,
        content = content
    )
}

@Composable
fun VitueHabitTheme(content: @Composable () -> Unit) = VirtueHabitTheme(content)
