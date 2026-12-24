package com.kryphralabs.virtue.habittracker.presentation.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Botanical Silk Liquid Glass design tokens & composable primitives for Light Mode,
 * seamlessly falling back to Evergreen Sanctuary smoked-obsidian surfaces in Dark Mode.
 *
 * Works across Android API 26–36 without expensive runtime RenderEffect blurs by pairing
 * a soft multi-orb watercolor ambient canvas with translucent frosted porcelain glass panes,
 * crisp pure-white specular optical rims, and warm diffused ambient shadows.
 */
object VirtueGlassTokens {
    // Burnished cognac-copper gradient used for active pills, primary CTAs, and selected bars in Light Mode
    val CognacPillBrush: Brush = Brush.verticalGradient(
        colors = listOf(Color(0xFFBC6D42), Color(0xFF8B441E))
    )

    // Botanical emerald-sage gradient for completed chart bars & mastery rings
    val SageBarBrush: Brush = Brush.verticalGradient(
        colors = listOf(Color(0xFF72A688), Color(0xFF1F6A47))
    )

    // Warm champagne-to-cognac gradient for Perfect Day progress bar & hero ring
    val ChampagneGoldBarBrush: Brush = Brush.horizontalGradient(
        colors = listOf(Color(0xFFDFAC52), Color(0xFFAA5B2D))
    )

    // Soft warm amber-taupe ambient shadow tint for Light Mode frosted panes
    val LightGlassShadowAmbient = Color(0xFF7A5C42).copy(alpha = 0.14f)
    val LightGlassShadowSpot = Color(0xFF6B4D35).copy(alpha = 0.19f)
    val LightCopperShadowAmbient = Color(0xFF8B441E).copy(alpha = 0.24f)
    val LightCopperShadowSpot = Color(0xFF8B441E).copy(alpha = 0.34f)

    // Frosted porcelain milky-glass fills (translucent so ambient peach/sage/champagne mesh softly glows through)
    val LightGlassCardBrush: Brush = Brush.linearGradient(
        colors = listOf(
            Color(0xC2FFFFFF), // 76% bright frosted white top-left highlight
            Color(0xA6FDFBF7), // 65% warm alabaster frost center
            Color(0xB8F8F5EE)  // 72% soft porcelain bottom-right
        )
    )

    // Warm champagne-gold frosted glass fill for the Home Hero Card in Light Mode
    val LightHeroChampagneGlassBrush: Brush = Brush.linearGradient(
        colors = listOf(
            Color(0xB8F9EBD0), // 72% sunlit champagne cream
            Color(0xA6F5E3C0), // 65% warm gilded parchment
            Color(0xB5FAF0DB)  // 71% soft alabaster-gold glow
        )
    )

    // Crisp luminous white specular glass rim border
    val LightGlassBorderBrush: Brush = Brush.verticalGradient(
        colors = listOf(
            Color(0xF0FFFFFF), // 94% top catch-light
            Color(0x88FFFFFF), // 53% translucent sides
            Color(0xD6FFFFFF)  // 84% bottom bounce-light
        )
    )

    val LightPillGlassColor: Color = Color(0xCCFFFFFF) // 80% frosted white pill
    val LightPillBorderColor: Color = Color(0xEEFFFFFF) // 93% optical rim
    val LightMutedIconWell: Color = Color(0x18216D4A)   // soft misty botanical icon well
    val LightEmptyBarColor: Color = Color(0xFFD5D2CA)
    val LightNavActivePill: Color = Color(0xF5FFFFFF)
    val LightNavOuterGlass: Color = Color(0x9EFFFFFF)   // 62% frosted crystal dock
    val LightAccentText: Color = Color(0xFF8C441E)

    // Floating dock & transition veil tokens (both Dark & Light modes)
    val DarkNavOuterGlass: Color = Color(0xFF141B17).copy(alpha = 0.72f)
    val DarkNavSheenTop: Color = Color(0xFFF2EDE4).copy(alpha = 0.12f)
    val DarkNavSheenMid: Color = Color(0xFFF2EDE4).copy(alpha = 0.03f)
    val DarkNavRimTop: Color = Color(0xFFF2EDE4).copy(alpha = 0.30f)
    val LightNavSheenMid: Color = Color(0xFFFAF6EE).copy(alpha = 0.14f)
    val LightNavRimTop: Color = Color(0xF5FFFFFF)
    val LightNavRimMid: Color = Color(0x96FFFFFF)
    val LightNavRimBottom: Color = Color(0xD8FFFFFF)
    val DarkVeilScrim: Color = Color(0xB8090D0B)
    val LightVeilScrim: Color = Color(0xA8F2ECE1)
    val LightVeilCard: Color = Color(0xF5FFFFFF)
}

/**
 * Full-screen ambient watercolor silk canvas in Light Mode (warm peach top-right,
 * misty eucalyptus-sage mid-left, sunlit champagne-sand bottom-right) and deep
 * Evergreen ForestNight in Dark Mode. Zero extra layout nodes.
 */
@Composable
fun Modifier.virtueCanvasBackground(): Modifier {
    val isDark = VirtueLuxury.isDark
    val darkBg = VirtueLuxury.ForestNight
    return if (isDark) {
        this.background(darkBg)
    } else {
        this.drawWithCache {
            // Pre-build all 5 ambient watercolor shaders once per viewport size (zero per-frame GC allocations).
            val baseWash = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFF3E7DC), // sunlit apricot-linen top
                    Color(0xFFEBE4D7), // warm cashmere mist middle
                    Color(0xFFE5D7BE)  // travertine champagne bottom
                )
            )
            val peachOrb = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFDEB293).copy(alpha = 0.62f),
                    Color(0xFFE7C5AA).copy(alpha = 0.28f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.88f, size.height * 0.14f),
                radius = (size.maxDimension * 0.56f).coerceAtLeast(1f)
            )
            val sageOrb = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFB5C8B3).copy(alpha = 0.60f),
                    Color(0xFFC5D5C1).copy(alpha = 0.26f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.10f, size.height * 0.52f),
                radius = (size.maxDimension * 0.50f).coerceAtLeast(1f)
            )
            val champagneOrb = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFD6B993).copy(alpha = 0.50f),
                    Color(0xFFE4CFAF).copy(alpha = 0.22f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.84f, size.height * 0.88f),
                radius = (size.maxDimension * 0.52f).coerceAtLeast(1f)
            )
            val ivoryOrb = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF8F0).copy(alpha = 0.65f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.14f, size.height * 0.08f),
                radius = (size.maxDimension * 0.42f).coerceAtLeast(1f)
            )
            onDrawBehind {
                drawRect(brush = baseWash)
                drawRect(brush = peachOrb)
                drawRect(brush = sageOrb)
                drawRect(brush = champagneOrb)
                drawRect(brush = ivoryOrb)
            }
        }
    }
}

/**
 * Reusable frosted glass container modifier for Light Mode cards, falling back cleanly
 * to the dark smoked surface & border when Dark Mode is active.
 */
@Composable
fun Modifier.virtueGlassCard(
    shape: Shape = RoundedCornerShape(24.dp),
    warmChampagneTint: Boolean = false,
    darkBackground: Brush? = null,
    darkBorderColor: Color? = null,
    lightElevation: Dp = 14.dp
): Modifier {
    val isDark = VirtueLuxury.isDark
    return if (isDark) {
        val borderCol = darkBorderColor ?: VirtueLuxury.GlassBorder
        val base = this.clip(shape)
        val withBg = if (darkBackground != null) {
            base.background(darkBackground, shape)
        } else {
            base.background(VirtueLuxury.SmokedCard, shape)
        }
        withBg.border(1.dp, borderCol, shape)
    } else {
        val fillBrush = if (warmChampagneTint) {
            VirtueGlassTokens.LightHeroChampagneGlassBrush
        } else {
            VirtueGlassTokens.LightGlassCardBrush
        }
        this
            .shadow(
                elevation = lightElevation,
                shape = shape,
                ambientColor = VirtueGlassTokens.LightGlassShadowAmbient,
                spotColor = VirtueGlassTokens.LightGlassShadowSpot
            )
            .clip(shape)
            .background(fillBrush, shape)
            .border(
                BorderStroke(1.2.dp, VirtueGlassTokens.LightGlassBorderBrush),
                shape
            )
    }
}

/**
 * Frosted glass pill surface in Light Mode (or crisp smoked pill in Dark Mode).
 * When [selected] is true, renders the signature burnished cognac-copper gradient pill
 * with warm copper drop shadow in Light Mode.
 */
@Composable
fun VirtueGlassPill(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = VirtueLuxury.isDark
    val surfaceModifier = if (isDark) {
        val bg = if (selected) VirtueLuxury.Hearth else VirtueLuxury.SmokedCard
        val border = if (selected) VirtueLuxury.Hearth else VirtueLuxury.GlassBorderStrong
        modifier
            .clip(shape)
            .background(bg, shape)
            .border(1.dp, border, shape)
    } else if (selected) {
        modifier
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = VirtueGlassTokens.LightCopperShadowAmbient,
                spotColor = VirtueGlassTokens.LightCopperShadowSpot
            )
            .clip(shape)
            .background(VirtueGlassTokens.CognacPillBrush, shape)
            .border(
                BorderStroke(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.34f),
                            Color.Transparent
                        )
                    )
                ),
                shape = shape
            )
    } else {
        modifier
            .shadow(
                elevation = 7.dp,
                shape = shape,
                ambientColor = VirtueGlassTokens.LightGlassShadowAmbient,
                spotColor = VirtueGlassTokens.LightGlassShadowSpot
            )
            .clip(shape)
            .background(VirtueGlassTokens.LightPillGlassColor, shape)
            .border(1.dp, VirtueGlassTokens.LightPillBorderColor, shape)
    }

    Box(
        modifier = if (onClick != null) {
            surfaceModifier.clickable(enabled = enabled, onClick = onClick)
        } else {
            surfaceModifier
        },
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** Returns the proper transparent-in-light / ForestNight-in-dark tab backdrop color. */
val VirtueTabBackdropColor: Color
    @Composable
    @ReadOnlyComposable
    get() = if (VirtueLuxury.isDark) VirtueLuxury.ForestNight else Color.Transparent
