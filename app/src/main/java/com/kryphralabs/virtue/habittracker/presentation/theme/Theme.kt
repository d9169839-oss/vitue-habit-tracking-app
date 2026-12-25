package com.kryphralabs.virtue.habittracker.presentation.theme

import androidx.compose.ui.res.stringResource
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
    forestNight = Color(0xFF0D1512),
    smokedSurface = Color(0xFF151D19),
    smokedCard = Color(0xFF1B2320),
    elevatedSurface = Color(0xFF262E2A),
    inputSurface = Color(0xFF121A16),
    glassBorder = Color(0x21FFFFFF),
    glassBorderSubtle = Color(0x14FFFFFF),
    glassBorderStrong = Color(0x4DFFFFFF),
    hearth = Color(0xFFEBA77A),
    hearthGlow = Color(0xFFEBA77A),
    hearthMuted = Color(0xFFB08667),
    onHearth = Color(0xFF2A1409),
    hearthContainer = Color(0xFF392F26),
    botanicalSage = Color(0xFF8CCFA8),
    onBotanicalSage = Color(0xFF08190F),
    sageContainer = Color(0xFF21332A),
    onSageContainer = Color(0xFFC8EAD7),
    rewardGold = Color(0xFFD9B66C),
    rewardGoldBright = Color(0xFFEBD08F),
    onRewardGold = Color(0xFF221A08),
    rewardContainer = Color(0xFF2F2A1C),
    restNeutral = Color(0xFFB6AD9D),
    restContainer = Color(0xFF262C28),
    terracottaError = Color(0xFFF09A92),
    onTerracotta = Color(0xFF2B0B08),
    terracottaContainer = Color(0xFF38211E),
    onTerracottaContainer = Color(0xFFF6C9C4),
    alabasterText = Color(0xFFF1EBE0),
    stoneMuted = Color(0xFFB6AD9D),
    pewterSubtle = Color(0xFF9A9284),
    amberAccent = Color(0xFFE0AE6A),
    slateAccent = Color(0xFF9DB8C8),
    sandAccent = Color(0xFFD8BE94),
    sageRunAccent = Color(0xFF8CCFA8),
    selectedEmptyBar = Color(0xFF3A342B),
    bannerTintStart = Color(0xFF1F2824),
    modalScrim = Color(0xB3050807),
    heroStart = Color(0xFF1B2320),
    heroMid = Color(0xFF1B2320),
    heroEnd = Color(0xFF1B2320),
    rewardStart = Color(0xFF2F2A1C),
    rewardMid = Color(0xFF2F2A1C),
    rewardEnd = Color(0xFF2F2A1C),
    programStart = Color(0xFF1B2320),
    programMid = Color(0xFF1B2320),
    programEnd = Color(0xFF1B2320),
    onboardingTop = Color(0xFF1D1A15),
    heroCardGradient = Brush.linearGradient(listOf(Color(0xFF1B2320), Color(0xFF1B2320))),
    rewardCardGradient = Brush.linearGradient(listOf(Color(0xFF2F2A1C), Color(0xFF2F2A1C))),
    smokedGlassGradient = Brush.verticalGradient(listOf(Color(0xFF1B2320), Color(0xFF1B2320))),
    programCardGradient = Brush.linearGradient(listOf(Color(0xFF1B2320), Color(0xFF1B2320))),
    onboardingBackdropGradient = Brush.verticalGradient(listOf(Color(0xFF1D1A15), Color(0xFF0D1512), Color(0xFF10201A)))
)

/**
 * Light counterpart. Card and dialog fills are the opaque result of the AGENTS.md glass tokens over
 * the warm background, so sheets and dialogs stay readable without backdrop blur.
 */
val LightVirtuePalette = VirtuePalette(
    isDark = false,
    forestNight = Color(0xFFF6EDE1),
    smokedSurface = Color(0xFFF9F2E9),
    smokedCard = Color(0xFFFBF6EF),
    elevatedSurface = Color(0xFFFEFCF9),
    inputSurface = Color(0xFFFDF9F4),
    glassBorder = Color(0xCCFFFFFF),
    glassBorderSubtle = Color(0x2E9A4A26),
    glassBorderStrong = Color(0x735C4637),
    hearth = Color(0xFF8A3F1F),
    hearthGlow = Color(0xFF8A3F1F),
    hearthMuted = Color(0xFF8B634B),
    onHearth = Color(0xFFFFFFFF),
    hearthContainer = Color(0xFFF1DFCF),
    botanicalSage = Color(0xFF2F6B4A),
    onBotanicalSage = Color(0xFFFFFFFF),
    sageContainer = Color(0xFFDDE4D5),
    onSageContainer = Color(0xFF1E4A32),
    rewardGold = Color(0xFFA8702A),
    rewardGoldBright = Color(0xFF7A4E12),
    onRewardGold = Color(0xFFFFFFFF),
    rewardContainer = Color(0xFFF5E4C2),
    restNeutral = Color(0xFF5C4637),
    restContainer = Color(0xFFEBE1D4),
    terracottaError = Color(0xFFA3322A),
    onTerracotta = Color(0xFFFFFFFF),
    terracottaContainer = Color(0xFFF8E0DB),
    onTerracottaContainer = Color(0xFF762018),
    alabasterText = Color(0xFF3B2A20),
    stoneMuted = Color(0xFF5C4637),
    pewterSubtle = Color(0xFF6E5746),
    amberAccent = Color(0xFF8A5714),
    slateAccent = Color(0xFF355E73),
    sandAccent = Color(0xFF7A5A2B),
    sageRunAccent = Color(0xFF2F6B4A),
    selectedEmptyBar = Color(0xFFD9C6B4),
    bannerTintStart = Color(0xFFFBF6EF),
    modalScrim = Color(0x66261A12),
    heroStart = Color(0xFFFBF6EF),
    heroMid = Color(0xFFFBF6EF),
    heroEnd = Color(0xFFFBF6EF),
    rewardStart = Color(0xFFF5E4C2),
    rewardMid = Color(0xFFF5E4C2),
    rewardEnd = Color(0xFFF5E4C2),
    programStart = Color(0xFFFBF6EF),
    programMid = Color(0xFFFBF6EF),
    programEnd = Color(0xFFFBF6EF),
    onboardingTop = Color(0xFFEFDCC9),
    heroCardGradient = Brush.linearGradient(listOf(Color(0xFFFBF6EF), Color(0xFFFBF6EF))),
    rewardCardGradient = Brush.linearGradient(listOf(Color(0xFFF5E4C2), Color(0xFFF5E4C2))),
    smokedGlassGradient = Brush.verticalGradient(listOf(Color(0xFFFBF6EF), Color(0xFFFBF6EF))),
    programCardGradient = Brush.linearGradient(listOf(Color(0xFFFBF6EF), Color(0xFFFBF6EF))),
    onboardingBackdropGradient = Brush.verticalGradient(listOf(Color(0xFFEFDCC9), Color(0xFFF6EDE1), Color(0xFFE4E1CF)))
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
        onTertiaryContainer = rewardGoldBright,
        background = forestNight,
        surface = smokedSurface,
        surfaceVariant = elevatedSurface,
        // Sheets, menus and pickers. Without these Material falls back to its own purple-tinted greys.
        surfaceContainerLowest = inputSurface,
        surfaceContainerLow = smokedSurface,
        surfaceContainer = smokedCard,
        surfaceContainerHigh = smokedCard,
        surfaceContainerHighest = elevatedSurface,
        surfaceTint = smokedSurface,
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
        // Sheets, menus and pickers. Without these Material falls back to its own purple-tinted greys.
        surfaceContainerLowest = inputSurface,
        surfaceContainerLow = smokedSurface,
        surfaceContainer = smokedCard,
        surfaceContainerHigh = smokedCard,
        surfaceContainerHighest = elevatedSurface,
        surfaceTint = smokedSurface,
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
                        text = targetMode?.let { stringResource(it.applyingMessage) } ?: stringResource(R.string.theme_changing_theme),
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
                            text = stringResource(R.string.theme_changing_theme_background),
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
