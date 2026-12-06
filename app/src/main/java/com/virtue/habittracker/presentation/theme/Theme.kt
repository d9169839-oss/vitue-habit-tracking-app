package com.virtue.habittracker.presentation.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import com.virtue.habittracker.R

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

private fun buildGradients(
    heroStart: Color,
    heroMid: Color,
    heroEnd: Color,
    rewardStart: Color,
    rewardMid: Color,
    rewardEnd: Color,
    smokedCard: Color,
    smokedSurface: Color,
    programStart: Color,
    programMid: Color,
    programEnd: Color,
    onboardingTop: Color,
    forestNight: Color
): Array<Brush> = arrayOf(
    Brush.linearGradient(
        colors = listOf(heroStart, heroMid, heroEnd),
        start = Offset(0f, 0f),
        end = Offset(950f, 950f)
    ),
    Brush.linearGradient(
        colors = listOf(rewardStart, rewardMid, rewardEnd),
        start = Offset(0f, 0f),
        end = Offset(950f, 950f)
    ),
    Brush.verticalGradient(
        colors = listOf(smokedCard, smokedSurface)
    ),
    Brush.linearGradient(
        colors = listOf(programStart, programMid, programEnd),
        start = Offset(0f, 0f),
        end = Offset(900f, 900f)
    ),
    Brush.verticalGradient(
        colors = listOf(onboardingTop, forestNight, forestNight)
    )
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
 * "Champagne Alabaster" Quiet-Luxury Light Palette — refined editorial twin to Evergreen Sanctuary.
 * Benchmarked against Aman, Aesop, Oura Ceramic & Things 3: warm travertine-linen canvas,
 * luminous porcelain ivory cards, bronze-espresso architectural hairlines, obsidian-evergreen
 * editorial ink, burnished cognac-copper Hearth, heritage emerald-sage, and antique Florentine gold.
 */
val LightVirtuePalette = VirtuePalette(
    isDark = false,

    forestNight = Color(0xFFF2EDE3),      // warm travertine linen canvas (rich tonal depth)
    smokedSurface = Color(0xFFEAE3D5),    // cashmere limestone sheet & modal base
    smokedCard = Color(0xFFFFFEFB),       // luminous warm porcelain card (crisp architectural lift)
    elevatedSurface = Color(0xFFE5DDD0),  // sculpted oatmeal travertine pills & toggles
    inputSurface = Color(0xFFF6F2E9),     // silky vellum recessed input & track

    glassBorder = Color(0x22292118),       // 13% warm espresso-bronze architectural hairline
    glassBorderSubtle = Color(0x13292118), // 7.5% whisper warm divider
    glassBorderStrong = Color(0x3B292118), // 23% crisp gilded-bronze emphasized rim

    hearth = Color(0xFFA65B2D),           // burnished cognac-copper primary
    hearthGlow = Color(0xFF803F18),       // deep espresso-sienna accent text (~7.4:1 on porcelain)
    hearthMuted = Color(0xFF86614A),
    onHearth = Color(0xFFFFFCF8),         // pure ivory ink on cognac-copper CTAs
    hearthContainer = Color(0xFFF7E7D6),  // warm champagne-apricot silk pill

    botanicalSage = Color(0xFF1D6947),    // heritage Diptyque emerald-sage (~6.2:1 on porcelain)
    onBotanicalSage = Color(0xFFF8FCF9),
    sageContainer = Color(0xFFE0EFE6),    // botanical mist container
    onSageContainer = Color(0xFF12432D),  // deep forest ink on botanical container

    rewardGold = Color(0xFF9C6D18),       // antique Florentine gold
    rewardGoldBright = Color(0xFF7A520B), // deep burnished bronze-gold (~6.8:1)
    onRewardGold = Color(0xFFFFFDF8),
    rewardContainer = Color(0xFFF7EACA),  // spun-champagne parchment container

    restNeutral = Color(0xFF665F54),      // sculpted stone taupe
    restContainer = Color(0xFFE9E2D6),

    terracottaError = Color(0xFFB33E32),  // deep Venetian terracotta (~5.9:1 on porcelain)
    onTerracotta = Color(0xFFFFFAF9),
    terracottaContainer = Color(0xFFFAE4E1),
    onTerracottaContainer = Color(0xFF762018),

    alabasterText = Color(0xFF131B16),    // obsidian-evergreen editorial ink (~16.5:1)
    stoneMuted = Color(0xFF4B554E),       // refined eucalyptus-slate (~7.1:1)
    pewterSubtle = Color(0xFF6E7770),     // quiet stone tertiary ink

    amberAccent = Color(0xFF946117),
    slateAccent = Color(0xFF355E73),
    sandAccent = Color(0xFF856638),
    sageRunAccent = Color(0xFF1F6644),
    selectedEmptyBar = Color(0xFFD9C9B0),
    bannerTintStart = Color(0xFFF8F2E7),
    modalScrim = Color(0x66131B16),

    heroStart = Color(0xFFFFFEFA),
    heroMid = Color(0xFFF8F2E7),
    heroEnd = Color(0xFFEEF0E8),
    rewardStart = Color(0xFFFCF2D7),
    rewardMid = Color(0xFFF6E9C7),
    rewardEnd = Color(0xFFFDF9EE),
    programStart = Color(0xFFFFFEFB),
    programMid = Color(0xFFF8F3EA),
    programEnd = Color(0xFFF1EBE0),
    onboardingTop = Color(0xFFEAE3D5),

    heroCardGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFFFFEFA), Color(0xFFF8F2E7), Color(0xFFEEF0E8)),
        start = Offset(0f, 0f),
        end = Offset(950f, 950f)
    ),
    rewardCardGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFFCF2D7), Color(0xFFF6E9C7), Color(0xFFFDF9EE)),
        start = Offset(0f, 0f),
        end = Offset(950f, 950f)
    ),
    smokedGlassGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFFFFFEFB), Color(0xFFF3ECE0))
    ),
    programCardGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFFFFEFB), Color(0xFFF8F3EA), Color(0xFFF1EBE0)),
        start = Offset(0f, 0f),
        end = Offset(900f, 900f)
    ),
    onboardingBackdropGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFFEAE3D5), Color(0xFFF2EDE3), Color(0xFFF2EDE3))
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

@Composable
private fun rememberAnimatedVirtuePalette(target: VirtuePalette): VirtuePalette {
    if (LocalInspectionMode.current) return target

    val spec = tween<Color>(durationMillis = 360, easing = FastOutSlowInEasing)

    val forestNight by animateColorAsState(target.forestNight, spec, label = "forestNight")
    val smokedSurface by animateColorAsState(target.smokedSurface, spec, label = "smokedSurface")
    val smokedCard by animateColorAsState(target.smokedCard, spec, label = "smokedCard")
    val elevatedSurface by animateColorAsState(target.elevatedSurface, spec, label = "elevatedSurface")
    val inputSurface by animateColorAsState(target.inputSurface, spec, label = "inputSurface")

    val glassBorder by animateColorAsState(target.glassBorder, spec, label = "glassBorder")
    val glassBorderSubtle by animateColorAsState(target.glassBorderSubtle, spec, label = "glassBorderSubtle")
    val glassBorderStrong by animateColorAsState(target.glassBorderStrong, spec, label = "glassBorderStrong")

    val hearth by animateColorAsState(target.hearth, spec, label = "hearth")
    val hearthGlow by animateColorAsState(target.hearthGlow, spec, label = "hearthGlow")
    val hearthMuted by animateColorAsState(target.hearthMuted, spec, label = "hearthMuted")
    val onHearth by animateColorAsState(target.onHearth, spec, label = "onHearth")
    val hearthContainer by animateColorAsState(target.hearthContainer, spec, label = "hearthContainer")

    val botanicalSage by animateColorAsState(target.botanicalSage, spec, label = "botanicalSage")
    val onBotanicalSage by animateColorAsState(target.onBotanicalSage, spec, label = "onBotanicalSage")
    val sageContainer by animateColorAsState(target.sageContainer, spec, label = "sageContainer")
    val onSageContainer by animateColorAsState(target.onSageContainer, spec, label = "onSageContainer")

    val rewardGold by animateColorAsState(target.rewardGold, spec, label = "rewardGold")
    val rewardGoldBright by animateColorAsState(target.rewardGoldBright, spec, label = "rewardGoldBright")
    val onRewardGold by animateColorAsState(target.onRewardGold, spec, label = "onRewardGold")
    val rewardContainer by animateColorAsState(target.rewardContainer, spec, label = "rewardContainer")

    val restNeutral by animateColorAsState(target.restNeutral, spec, label = "restNeutral")
    val restContainer by animateColorAsState(target.restContainer, spec, label = "restContainer")

    val terracottaError by animateColorAsState(target.terracottaError, spec, label = "terracottaError")
    val onTerracotta by animateColorAsState(target.onTerracotta, spec, label = "onTerracotta")
    val terracottaContainer by animateColorAsState(target.terracottaContainer, spec, label = "terracottaContainer")
    val onTerracottaContainer by animateColorAsState(target.onTerracottaContainer, spec, label = "onTerracottaContainer")

    val alabasterText by animateColorAsState(target.alabasterText, spec, label = "alabasterText")
    val stoneMuted by animateColorAsState(target.stoneMuted, spec, label = "stoneMuted")
    val pewterSubtle by animateColorAsState(target.pewterSubtle, spec, label = "pewterSubtle")

    val amberAccent by animateColorAsState(target.amberAccent, spec, label = "amberAccent")
    val slateAccent by animateColorAsState(target.slateAccent, spec, label = "slateAccent")
    val sandAccent by animateColorAsState(target.sandAccent, spec, label = "sandAccent")
    val sageRunAccent by animateColorAsState(target.sageRunAccent, spec, label = "sageRunAccent")
    val selectedEmptyBar by animateColorAsState(target.selectedEmptyBar, spec, label = "selectedEmptyBar")
    val bannerTintStart by animateColorAsState(target.bannerTintStart, spec, label = "bannerTintStart")
    val modalScrim by animateColorAsState(target.modalScrim, spec, label = "modalScrim")

    val heroStart by animateColorAsState(target.heroStart, spec, label = "heroStart")
    val heroMid by animateColorAsState(target.heroMid, spec, label = "heroMid")
    val heroEnd by animateColorAsState(target.heroEnd, spec, label = "heroEnd")
    val rewardStart by animateColorAsState(target.rewardStart, spec, label = "rewardStart")
    val rewardMid by animateColorAsState(target.rewardMid, spec, label = "rewardMid")
    val rewardEnd by animateColorAsState(target.rewardEnd, spec, label = "rewardEnd")
    val programStart by animateColorAsState(target.programStart, spec, label = "programStart")
    val programMid by animateColorAsState(target.programMid, spec, label = "programMid")
    val programEnd by animateColorAsState(target.programEnd, spec, label = "programEnd")
    val onboardingTop by animateColorAsState(target.onboardingTop, spec, label = "onboardingTop")

    val gradients = buildGradients(
        heroStart = heroStart,
        heroMid = heroMid,
        heroEnd = heroEnd,
        rewardStart = rewardStart,
        rewardMid = rewardMid,
        rewardEnd = rewardEnd,
        smokedCard = smokedCard,
        smokedSurface = smokedSurface,
        programStart = programStart,
        programMid = programMid,
        programEnd = programEnd,
        onboardingTop = onboardingTop,
        forestNight = forestNight
    )

    return VirtuePalette(
        isDark = target.isDark,
        forestNight = forestNight,
        smokedSurface = smokedSurface,
        smokedCard = smokedCard,
        elevatedSurface = elevatedSurface,
        inputSurface = inputSurface,
        glassBorder = glassBorder,
        glassBorderSubtle = glassBorderSubtle,
        glassBorderStrong = glassBorderStrong,
        hearth = hearth,
        hearthGlow = hearthGlow,
        hearthMuted = hearthMuted,
        onHearth = onHearth,
        hearthContainer = hearthContainer,
        botanicalSage = botanicalSage,
        onBotanicalSage = onBotanicalSage,
        sageContainer = sageContainer,
        onSageContainer = onSageContainer,
        rewardGold = rewardGold,
        rewardGoldBright = rewardGoldBright,
        onRewardGold = onRewardGold,
        rewardContainer = rewardContainer,
        restNeutral = restNeutral,
        restContainer = restContainer,
        terracottaError = terracottaError,
        onTerracotta = onTerracotta,
        terracottaContainer = terracottaContainer,
        onTerracottaContainer = onTerracottaContainer,
        alabasterText = alabasterText,
        stoneMuted = stoneMuted,
        pewterSubtle = pewterSubtle,
        amberAccent = amberAccent,
        slateAccent = slateAccent,
        sandAccent = sandAccent,
        sageRunAccent = sageRunAccent,
        selectedEmptyBar = selectedEmptyBar,
        bannerTintStart = bannerTintStart,
        modalScrim = modalScrim,
        heroStart = heroStart,
        heroMid = heroMid,
        heroEnd = heroEnd,
        rewardStart = rewardStart,
        rewardMid = rewardMid,
        rewardEnd = rewardEnd,
        programStart = programStart,
        programMid = programMid,
        programEnd = programEnd,
        onboardingTop = onboardingTop,
        heroCardGradient = gradients[0],
        rewardCardGradient = gradients[1],
        smokedGlassGradient = gradients[2],
        programCardGradient = gradients[3],
        onboardingBackdropGradient = gradients[4]
    )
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

private val VirtueTypography = Typography(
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
    val animatedPalette = rememberAnimatedVirtuePalette(targetPalette)
    val colorScheme = animatedPalette.toMaterialColorScheme()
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

    CompositionLocalProvider(
        LocalVirtuePalette provides animatedPalette,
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
 * Quiet-luxury frosted transition veil shown while switching between System, Champagne Alabaster (Light),
 * and Evergreen Sanctuary (Dark), assuring the user that the new atmosphere is being applied smoothly.
 */
@Composable
fun ThemeTransitionOverlay(
    visible: Boolean,
    targetMode: AppThemeMode?,
    modifier: Modifier = Modifier
) {
    val isDark = VirtueLuxury.isDark
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150, easing = FastOutSlowInEasing)) +
            scaleIn(initialScale = 0.96f, animationSpec = tween(220, easing = FastOutSlowInEasing)),
        exit = fadeOut(tween(220, easing = FastOutSlowInEasing)) +
            scaleOut(targetScale = 0.98f, animationSpec = tween(220, easing = FastOutSlowInEasing)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isDark) Color(0x99080C0A) else Color(0x88EDE6D8)
                )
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
                    .widthIn(min = 240.dp, max = 310.dp)
                    .shadow(
                        elevation = if (isDark) 24.dp else 18.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = Color(0xFF1A140C).copy(alpha = if (isDark) 0.7f else 0.16f),
                        spotColor = Color(0xFF1A140C).copy(alpha = if (isDark) 0.8f else 0.20f)
                    ),
                shape = RoundedCornerShape(24.dp),
                color = VirtueLuxury.SmokedCard,
                border = BorderStroke(
                    1.dp,
                    Brush.verticalGradient(
                        colors = listOf(
                            VirtueLuxury.HearthGlow.copy(alpha = 0.45f),
                            VirtueLuxury.GlassBorder
                        )
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .background(VirtueLuxury.HeroCardGradient)
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDark) VirtueLuxury.ElevatedSurface else Color(0xFF131B16)
                            )
                            .border(1.dp, VirtueLuxury.Hearth.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(52.dp),
                            color = VirtueLuxury.Hearth,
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
                        text = targetMode?.applyingMessage ?: "Updating Sanctuary Appearance…",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = VirtueLuxury.AlabasterText
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(VirtueLuxury.BotanicalSage, CircleShape)
                        )
                        Text(
                            text = "Implementing theme across sanctuary",
                            style = MaterialTheme.typography.bodySmall,
                            color = VirtueLuxury.StoneMuted
                        )
                    }
                    Spacer(Modifier.height(1.dp))
                }
            }
        }
    }
}

@Composable
fun VitueHabitTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    darkTheme: Boolean = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    },
    isThemeSwitching: Boolean = false,
    onThemeModeChange: (AppThemeMode) -> Unit = {},
    content: @Composable () -> Unit
) = VirtueHabitTheme(
    themeMode = themeMode,
    darkTheme = darkTheme,
    isThemeSwitching = isThemeSwitching,
    onThemeModeChange = onThemeModeChange,
    content = content
)
