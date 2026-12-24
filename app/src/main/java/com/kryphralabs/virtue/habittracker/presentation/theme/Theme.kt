package com.kryphralabs.virtue.habittracker.presentation.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.kryphralabs.virtue.habittracker.R

/**
 * Bundled offline-first editorial font families for unmistakable quiet-luxury typography
 * across every Android OEM:
 *  - [VirtueEditorialSerif]: Cormorant Garamond (editorial headlines, wordmark, numerals)
 *  - [VirtueCleanSans]: Plus Jakarta Sans (high-legibility geometric luxury sans-serif)
 */
val VirtueEditorialSerif: FontFamily = FontFamily(
    Font(R.font.cormorant_garamond_medium, FontWeight.Normal),
    Font(R.font.cormorant_garamond_medium, FontWeight.Medium),
    Font(R.font.cormorant_garamond_semibold, FontWeight.SemiBold),
    Font(R.font.cormorant_garamond_bold, FontWeight.Bold),
    Font(R.font.cormorant_garamond_italic, FontWeight.Normal, FontStyle.Italic)
)

val VirtueCleanSans: FontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold)
)

/**
 * Immutable semantic color palette powering both:
 *  - **Evergreen Sanctuary (Dark)** — deep forest surfaces, warm clay Hearth, botanical Sage, brushed Reward Gold.
 *  - **Champagne Alabaster (Light)** — warm travertine-linen canvas, luminous porcelain ivory cards,
 *    warm espresso-bronze hairlines, deep obsidian-evergreen ink, burnished cognac Hearth,
 *    heritage emerald-sage, and antique Florentine gold.
 */
@Immutable
data class VirtuePalette(
    val isDark: Boolean,

    // Canvas & layered surfaces
    val forestNight: Color,
    val smokedSurface: Color,
    val smokedCard: Color,
    val elevatedSurface: Color,
    val inputSurface: Color,

    // Hairline borders
    val glassBorder: Color,
    val glassBorderSubtle: Color,
    val glassBorderStrong: Color,

    // Hearth — primary brand & action accent
    val hearth: Color,
    val hearthGlow: Color,
    val hearthMuted: Color,
    val onHearth: Color,
    val hearthContainer: Color,

    // Botanical Sage — growth, healing, completion
    val botanicalSage: Color,
    val onBotanicalSage: Color,
    val sageContainer: Color,
    val onSageContainer: Color,

    // Reward Gold — earned achievements & milestones
    val rewardGold: Color,
    val rewardGoldBright: Color,
    val onRewardGold: Color,
    val rewardContainer: Color,

    // Rest Neutral — gentle non-judgemental skipped / pending state
    val restNeutral: Color,
    val restContainer: Color,

    // Terracotta — genuine errors & destructive actions
    val terracottaError: Color,
    val onTerracotta: Color,
    val terracottaContainer: Color,
    val onTerracottaContainer: Color,

    // Typography hierarchy
    val alabasterText: Color,
    val stoneMuted: Color,
    val pewterSubtle: Color,

    // Mineral secondary accents & surface tints
    val amberAccent: Color,
    val slateAccent: Color,
    val sandAccent: Color,
    val sageRunAccent: Color,
    val selectedEmptyBar: Color,
    val bannerTintStart: Color,
    val modalScrim: Color,

    // Gradient stop colors (animated smoothly during theme crossfade)
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val rewardStart: Color,
    val rewardMid: Color,
    val rewardEnd: Color,
    val programStart: Color,
    val programMid: Color,
    val programEnd: Color,
    val onboardingTop: Color,

    // Signature editorial gradients
    val heroCardGradient: Brush,
    val rewardCardGradient: Brush,
    val smokedGlassGradient: Brush,
    val programCardGradient: Brush,
    val onboardingBackdropGradient: Brush
)

val DarkVirtuePalette = VirtuePalette(
    isDark = true,

    forestNight = Color(0xFF0C110F),
    smokedSurface = Color(0xFF121815),
    smokedCard = Color(0xFF161E1A),
    elevatedSurface = Color(0xFF1E2722),
    inputSurface = Color(0xFF101613),

    glassBorder = Color(0x1FF2EDE4),       // 12% linen specular hairline
    glassBorderSubtle = Color(0x12F2EDE4), // 7% linen subtle divider
    glassBorderStrong = Color(0x33F2EDE4), // 20% linen top-lit highlight

    hearth = Color(0xFFE0A97E),
    hearthGlow = Color(0xFFF0C6A2),
    hearthMuted = Color(0xFFA57D5E),
    onHearth = Color(0xFF2A160A),
    hearthContainer = Color(0xFF2A1E16),

    botanicalSage = Color(0xFF86BC97),
    onBotanicalSage = Color(0xFF08190F),
    sageContainer = Color(0xFF15261C),
    onSageContainer = Color(0xFFC8EAD7),

    rewardGold = Color(0xFFD9B66C),
    rewardGoldBright = Color(0xFFEBD08F),
    onRewardGold = Color(0xFF221A08),
    rewardContainer = Color(0xFF2A2414),

    restNeutral = Color(0xFFA39C91),
    restContainer = Color(0xFF1D221F),

    terracottaError = Color(0xFFD0796B),
    onTerracotta = Color(0xFF240B09),
    terracottaContainer = Color(0xFF2A1714),
    onTerracottaContainer = Color(0xFFF3C3BE),

    alabasterText = Color(0xFFF2EDE4), // warm linen
    stoneMuted = Color(0xFFA3A89F),    // sage-stone grey
    pewterSubtle = Color(0xFF6E756E),

    amberAccent = Color(0xFFD19A52),
    slateAccent = Color(0xFF8CA8B8),
    sandAccent = Color(0xFFD8BE94),
    sageRunAccent = Color(0xFF7AB392),
    selectedEmptyBar = Color(0xFF332D24),
    bannerTintStart = Color(0xFF1D2821),
    modalScrim = Color(0xD9000000),

    heroStart = Color(0xFF22291F),
    heroMid = Color(0xFF17201B),
    heroEnd = Color(0xFF111714),
    rewardStart = Color(0xFF2E2816),
    rewardMid = Color(0xFF1B1F17),
    rewardEnd = Color(0xFF111714),
    programStart = Color(0xFF1F2B23),
    programMid = Color(0xFF19221C),
    programEnd = Color(0xFF121815),
    onboardingTop = Color(0xFF141D18),

    heroCardGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF22291F), Color(0xFF17201B), Color(0xFF111714)),
        start = Offset(0f, 0f),
        end = Offset(950f, 950f)
    ),
    rewardCardGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF2E2816), Color(0xFF1B1F17), Color(0xFF111714)),
        start = Offset(0f, 0f),
        end = Offset(950f, 950f)
    ),
    smokedGlassGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF18201C), Color(0xFF121815))
    ),
    programCardGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF1F2B23), Color(0xFF19221C), Color(0xFF121815)),
        start = Offset(0f, 0f),
        end = Offset(900f, 900f)
    ),
    onboardingBackdropGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF141D18), Color(0xFF0C110F), Color(0xFF0C110F))
    )
)

/**
 * "Botanical Silk & Frosted Glass" Quiet-Luxury Light Palette — luminous editorial twin to
 * Evergreen Sanctuary. Paired with [virtueCanvasBackground], translucent frosted porcelain
 * cards let the warm peach, eucalyptus-sage, and champagne ambient mesh softly glow through,
 * framed by crisp pure-white specular rims, burnished cognac-copper CTAs, and heritage emerald-sage.
 */
val LightVirtuePalette = VirtuePalette(
    isDark = false,

    forestNight = Color(0xFFEEE4D7),      // sunlit travertine-sand fallback matching ambient mesh
    smokedSurface = Color(0xF2F7F1E9),    // warm frosted alabaster sheet & modal base
    smokedCard = Color(0xBAFFFFFF),       // 73% translucent frosted porcelain glass card
    elevatedSurface = Color(0xD4FFFFFF),  // 83% luminous frosted white pill & inner surface
    inputSurface = Color(0x9EFFFFFF),     // 62% recessed frosted milk glass track & input

    glassBorder = Color(0xCCFFFFFF),       // 80% pure-white optical specular glass rim
    glassBorderSubtle = Color(0x7AFFFFFF), // 48% whisper frost glass divider
    glassBorderStrong = Color(0xEEFFFFFF), // 93% crisp top-lit white glass catch-light

    hearth = Color(0xFFA05228),           // burnished cognac-copper primary
    hearthGlow = Color(0xFF8A421C),       // deep espresso-cognac accent text (~7.5:1 on glass)
    hearthMuted = Color(0xFF8B634B),
    onHearth = Color(0xFFFFFDF9),         // crisp warm ivory ink on cognac-copper CTAs
    hearthContainer = Color(0xCCF7E8D8),  // translucent warm champagne-apricot silk pill

    botanicalSage = Color(0xFF216D4A),    // lush Diptyque emerald-sage (~6.0:1 on glass)
    onBotanicalSage = Color(0xFFF9FDFA),
    sageContainer = Color(0xCCE3EFE7),    // translucent botanical mist pill
    onSageContainer = Color(0xFF144831),  // deep forest ink on botanical container

    rewardGold = Color(0xFFC58C3B),       // sunlit Florentine champagne-gold
    rewardGoldBright = Color(0xFF855615), // deep burnished bronze-gold (~6.5:1)
    onRewardGold = Color(0xFFFFFDF8),
    rewardContainer = Color(0xD9F4E2B8),  // luminous spun-champagne pill container

    restNeutral = Color(0xFF635E56),      // sculpted warm stone taupe
    restContainer = Color(0xCCEBE5DA),

    terracottaError = Color(0xFFB33E32),  // deep Venetian terracotta (~5.9:1)
    onTerracotta = Color(0xFFFFFAF9),
    terracottaContainer = Color(0xE6FAE4E1),
    onTerracottaContainer = Color(0xFF762018),

    alabasterText = Color(0xFF161F1A),    // obsidian-evergreen editorial ink (~15.8:1)
    stoneMuted = Color(0xFF4F5952),       // refined eucalyptus-slate (~6.8:1)
    pewterSubtle = Color(0xFF727B74),     // quiet stone tertiary ink

    amberAccent = Color(0xFF9C661A),
    slateAccent = Color(0xFF355E73),
    sandAccent = Color(0xFF8A6836),
    sageRunAccent = Color(0xFF216D4A),
    selectedEmptyBar = Color(0xFFD5D2CA),
    bannerTintStart = Color(0xC2FFFFFF),
    modalScrim = Color(0x59161F1A),

    heroStart = Color(0xC2FFFFFF),
    heroMid = Color(0xA8FCF9F4),
    heroEnd = Color(0xB8F5F3EC),
    rewardStart = Color(0xB8F7E8C9),
    rewardMid = Color(0xA8F4E2BE),
    rewardEnd = Color(0xBAFAF0DB),
    programStart = Color(0xC0FFFFFF),
    programMid = Color(0xA8FAF7F1),
    programEnd = Color(0xB8F4F2EC),
    onboardingTop = Color(0xFFF3E7DC),

    heroCardGradient = Brush.linearGradient(
        colors = listOf(Color(0xC2FFFFFF), Color(0xA8FCF9F4), Color(0xB8F5F3EC)),
        start = Offset(0f, 0f),
        end = Offset(950f, 950f)
    ),
    rewardCardGradient = Brush.linearGradient(
        colors = listOf(Color(0xB8F7E8C9), Color(0xA8F4E2BE), Color(0xBAFAF0DB)),
        start = Offset(0f, 0f),
        end = Offset(950f, 950f)
    ),
    smokedGlassGradient = Brush.verticalGradient(
        colors = listOf(Color(0xC7FFFFFF), Color(0xB3F7F3EC))
    ),
    programCardGradient = Brush.linearGradient(
        colors = listOf(Color(0xC0FFFFFF), Color(0xA8FAF7F1), Color(0xB8F4F2EC)),
        start = Offset(0f, 0f),
        end = Offset(900f, 900f)
    ),
    onboardingBackdropGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFFF3E7DC), Color(0xFFEBE4D7), Color(0xFFE5D7BE))
    )
)

val LocalVirtuePalette = staticCompositionLocalOf { DarkVirtuePalette }
val LocalThemeMode = staticCompositionLocalOf { AppThemeMode.SYSTEM }
val LocalOnThemeModeChange = staticCompositionLocalOf<(AppThemeMode) -> Unit> { {} }
val LocalIsThemeSwitching = staticCompositionLocalOf { false }

/**
 * Quiet-luxury design token facade backed by [LocalVirtuePalette].
 * Automatically crossfades between Evergreen Sanctuary (Dark) and Champagne Alabaster (Light)
 * based on the active [VirtueHabitTheme].
 */
object VirtueLuxury {
    val isDark: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.isDark

    val layout: VirtueLayoutMetrics
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtueLayout.current

    // Canvas & surfaces
    val ForestNight: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.forestNight
    val SmokedSurface: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.smokedSurface
    val SmokedCard: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.smokedCard
    val ElevatedSurface: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.elevatedSurface
    val InputSurface: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.inputSurface

    // Hairline borders
    val GlassBorder: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.glassBorder
    val GlassBorderSubtle: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.glassBorderSubtle
    val GlassBorderStrong: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.glassBorderStrong

    // Hearth — warm clay / burnished cognac-copper primary brand & action colour
    val Hearth: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.hearth
    val HearthGlow: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.hearthGlow
    val HearthMuted: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.hearthMuted
    val OnHearth: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.onHearth
    val HearthContainer: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.hearthContainer

    // Botanical Sage — growth, healing, completion
    val BotanicalSage: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.botanicalSage
    val OnBotanicalSage: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.onBotanicalSage
    val SageContainer: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.sageContainer
    val OnSageContainer: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.onSageContainer

    // Reward Gold — reserved for earned achievements only
    val RewardGold: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.rewardGold
    val RewardGoldBright: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.rewardGoldBright
    val OnRewardGold: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.onRewardGold
    val RewardContainer: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.rewardContainer

    // Rest Neutral — gentle, non-judgemental "skipped / not yet" state
    val RestNeutral: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.restNeutral
    val RestContainer: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.restContainer

    // Terracotta — real errors & destructive actions
    val TerracottaError: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.terracottaError
    val OnTerracotta: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.onTerracotta
    val TerracottaContainer: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.terracottaContainer
    val OnTerracottaContainer: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.onTerracottaContainer

    // Typography colours
    val AlabasterText: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.alabasterText
    val StoneMuted: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.stoneMuted
    val PewterSubtle: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.pewterSubtle

    // Mineral accents & surface helpers
    val AmberAccent: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.amberAccent
    val SlateAccent: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.slateAccent
    val SandAccent: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.sandAccent
    val SageRunAccent: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.sageRunAccent
    val SelectedEmptyBar: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.selectedEmptyBar
    val BannerTintStart: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.bannerTintStart
    val ModalScrim: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.modalScrim

    val EditorialSerif: FontFamily = VirtueEditorialSerif
    val CleanSans: FontFamily = VirtueCleanSans

    val HeroCardGradient: Brush
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.heroCardGradient
    val RewardCardGradient: Brush
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.rewardCardGradient
    val SmokedGlassGradient: Brush
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.smokedGlassGradient
    val ProgramCardGradient: Brush
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.programCardGradient
    val OnboardingBackdropGradient: Brush
        @Composable
        @ReadOnlyComposable
        get() = LocalVirtuePalette.current.onboardingBackdropGradient

    /**
     * Adapts pastel catalog accent hex colors (authored for Evergreen dark surfaces) so they
     * retain their exact hue personality while achieving crisp WCAG AA+ contrast on Light porcelain cards.
     */
    @Composable
    @ReadOnlyComposable
    fun adaptiveAccent(color: Color): Color {
        if (LocalVirtuePalette.current.isDark) return color
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(color.toArgb(), hsv)
        hsv[1] = (hsv[1] * 1.32f).coerceIn(0.32f, 0.80f)
        hsv[2] = (hsv[2] * 0.58f).coerceIn(0.36f, 0.50f)
        return Color(android.graphics.Color.HSVToColor(hsv)).copy(alpha = color.alpha)
    }

    @Composable
    @ReadOnlyComposable
    fun adaptiveAccent(colorHex: Long): Color = adaptiveAccent(Color(colorHex))
}

private fun VirtuePalette.toMaterialColorScheme() = if (isDark) {
    darkColorScheme(
        primary = hearth,
        onPrimary = onHearth,
        primaryContainer = hearthContainer,
        onPrimaryContainer = hearthGlow,
        secondary = botanicalSage,
        onSecondary = onBotanicalSage,
        secondaryContainer = sageContainer,
        onSecondaryContainer = onSageContainer,
        tertiary = rewardGold,
        onTertiary = onRewardGold,
        tertiaryContainer = rewardContainer,
        onTertiaryContainer = Color(0xFFF3E2B8),
        background = forestNight,
        surface = smokedSurface,
        surfaceVariant = elevatedSurface,
        onBackground = alabasterText,
        onSurface = alabasterText,
        onSurfaceVariant = stoneMuted,
        outline = glassBorderStrong,
        outlineVariant = glassBorder,
        error = terracottaError,
        onError = onTerracotta,
        errorContainer = terracottaContainer,
        onErrorContainer = onTerracottaContainer
    )
} else {
    lightColorScheme(
        primary = hearth,
        onPrimary = onHearth,
        primaryContainer = hearthContainer,
        onPrimaryContainer = hearthGlow,
        secondary = botanicalSage,
        onSecondary = onBotanicalSage,
        secondaryContainer = sageContainer,
        onSecondaryContainer = onSageContainer,
        tertiary = rewardGold,
        onTertiary = onRewardGold,
        tertiaryContainer = rewardContainer,
        onTertiaryContainer = rewardGoldBright,
        background = forestNight,
        surface = smokedSurface,
        surfaceVariant = elevatedSurface,
        onBackground = alabasterText,
        onSurface = alabasterText,
        onSurfaceVariant = stoneMuted,
        outline = glassBorderStrong,
        outlineVariant = glassBorder,
        error = terracottaError,
        onError = onTerracotta,
        errorContainer = terracottaContainer,
        onErrorContainer = onTerracottaContainer
    )
}

private val BaseVirtueTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = VirtueEditorialSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 37.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = VirtueEditorialSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 33.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = VirtueEditorialSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 29.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = VirtueEditorialSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 25.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = VirtueCleanSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.5.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.1).sp
    ),
    titleMedium = TextStyle(
        fontFamily = VirtueCleanSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.5.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    titleSmall = TextStyle(
        fontFamily = VirtueCleanSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.05.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = VirtueCleanSans,
        fontWeight = FontWeight.Normal,
        fontSize = 15.5.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.1.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = VirtueCleanSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodySmall = TextStyle(
        fontFamily = VirtueCleanSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.15.sp
    ),
    labelLarge = TextStyle(
        fontFamily = VirtueCleanSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.3.sp
    ),
    labelMedium = TextStyle(
        fontFamily = VirtueCleanSans,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.6.sp
    ),
    labelSmall = TextStyle(
        fontFamily = VirtueCleanSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.0.sp
    )
)

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun VirtueHabitTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    darkTheme: Boolean = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    },
    isThemeSwitching: Boolean = false,
    onThemeModeChange: (AppThemeMode) -> Unit = {},
    content: @Composable () -> Unit
) {
    val targetPalette = if (darkTheme) DarkVirtuePalette else LightVirtuePalette
    val colorScheme = remember(targetPalette) { targetPalette.toMaterialColorScheme() }
    val layoutMetrics = rememberVirtueLayoutMetrics()
    val responsiveTypography = remember(layoutMetrics.typographyScale) {
        scaledVirtueTypography(VirtueTypography, layoutMetrics.typographyScale)
    }

    val view = LocalView.current
    if (!LocalInspectionMode.current && !view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    val virtueColors = if (darkTheme) DarkVirtueColors else LightVirtueColors
    val virtueSpacing = VirtueSpacing()

    CompositionLocalProvider(
        LocalVirtuePalette provides targetPalette,
        LocalVirtueColors provides virtueColors,
        LocalVirtueSpacing provides virtueSpacing,
        LocalVirtueLayout provides layoutMetrics,
        LocalThemeMode provides themeMode,
        LocalOnThemeModeChange provides onThemeModeChange,
        LocalIsThemeSwitching provides isThemeSwitching
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = responsiveTypography,
            content = content
        )
    }
}

/**
 * Immediate, stable transition veil shown BEFORE the theme palette changes in the background.
 * Uses a fixed obsidian sanctuary card palette so the dialog itself never flashes or re-themes
 * mid-transition while the underlying Profile screen finishes switching themes.
 */
@Composable
fun ThemeTransitionOverlay(
    visible: Boolean,
    targetMode: AppThemeMode?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(80, easing = FastOutSlowInEasing)),
        exit = fadeOut(tween(180, easing = FastOutSlowInEasing)),
        modifier = modifier
    ) {
        val cardPalette = DarkVirtuePalette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xEE0B100E))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .padding(horizontal = 32.dp)
                    .widthIn(min = 250.dp, max = 310.dp)
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = Color(0xB3000000),
                        spotColor = Color(0xCC000000)
                    ),
                shape = RoundedCornerShape(24.dp),
                color = cardPalette.smokedCard,
                border = BorderStroke(
                    1.dp,
                    Brush.verticalGradient(
                        colors = listOf(
                            cardPalette.hearthGlow.copy(alpha = 0.48f),
                            cardPalette.glassBorder
                        )
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .background(cardPalette.heroCardGradient)
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(cardPalette.elevatedSurface)
                            .border(1.dp, cardPalette.hearth.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(52.dp),
                            color = cardPalette.hearth,
                            trackColor = Color.Transparent,
                            strokeWidth = 2.dp
                        )
                        Image(
                            painter = painterResource(R.drawable.ic_virtue_crest_floating),
                            contentDescription = null,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Text(
                        text = targetMode?.applyingMessage ?: "Changing theme…",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = cardPalette.alabasterText
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(cardPalette.botanicalSage, CircleShape)
                        )
                        Text(
                            text = "Changing theme in background…",
                            style = MaterialTheme.typography.bodySmall,
                            color = cardPalette.stoneMuted
                        )
                    }
                    Spacer(Modifier.height(1.dp))
                }
            }
        }
    }
}
