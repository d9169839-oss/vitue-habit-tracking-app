package com.virtue.habittracker.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

/**
 * Responsive screen-class tiers calibrated from BOTH physical dp dimensions AND active
 * Android accessibility fontScale.
 *
 * Using effectiveWidthDp = screenWidthDp / fontScale ensures that:
 * - Compact / older Android devices (e.g., 720x1280 @ 320dpi = 360x640dp, or 320dp widths)
 *   receive crisp, proportionate density and zero text collisions.
 * - Standard phones (390-430dp) with large accessibility font scaling (1.2x - 1.5x)
 *   automatically step into the overflow-safe COMPACT tier rather than clipping or wrapping pills.
 */
enum class VirtueScreenTier {
    COMPACT,
    STANDARD,
    EXPANDED
}

@Immutable
data class VirtueLayoutMetrics(
    val tier: VirtueScreenTier,
    val isCompact: Boolean,
    val isShortScreen: Boolean,
    val isLargeFont: Boolean,
    val screenHorizontalPadding: Dp,
    val screenVerticalSpacing: Dp,
    val sectionSpacing: Dp,
    val cardPaddingHorizontal: Dp,
    val cardPaddingVertical: Dp,
    val heroRingSize: Dp,
    val heroRingStroke: Dp,
    val historyRingSize: Dp,
    val bottomNavHeight: Dp,
    val bottomNavHorizontalPadding: Dp,
    val bottomNavVerticalPadding: Dp,
    val bottomContentClearance: Dp,
    val typographyScale: Float
)

internal fun computeVirtueLayoutMetrics(
    screenWidthDp: Int,
    screenHeightDp: Int,
    fontScale: Float
): VirtueLayoutMetrics {
    val clampedFontScale = fontScale.coerceIn(1.0f, 1.45f)
    val effectiveWidthDp = screenWidthDp / clampedFontScale
    val isShortScreen = screenHeightDp <= 680
    val isLargeFont = fontScale >= 1.15f

    val tier = when {
        effectiveWidthDp < 380f || screenWidthDp <= 360 || isShortScreen -> VirtueScreenTier.COMPACT
        screenWidthDp >= 600 -> VirtueScreenTier.EXPANDED
        else -> VirtueScreenTier.STANDARD
    }

    return when (tier) {
        VirtueScreenTier.COMPACT -> VirtueLayoutMetrics(
            tier = tier,
            isCompact = true,
            isShortScreen = isShortScreen,
            isLargeFont = isLargeFont,
            screenHorizontalPadding = if (screenWidthDp <= 340) 12.dp else 14.dp,
            screenVerticalSpacing = if (isShortScreen) 12.dp else 14.dp,
            sectionSpacing = if (isShortScreen) 8.dp else 10.dp,
            cardPaddingHorizontal = 14.dp,
            cardPaddingVertical = if (isShortScreen) 12.dp else 14.dp,
            heroRingSize = if (isShortScreen) 60.dp else 64.dp,
            heroRingStroke = 5.5.dp,
            historyRingSize = 70.dp,
            bottomNavHeight = if (isShortScreen) 54.dp else 58.dp,
            bottomNavHorizontalPadding = 16.dp,
            bottomNavVerticalPadding = if (isShortScreen) 8.dp else 10.dp,
            bottomContentClearance = if (isShortScreen) 84.dp else 94.dp,
            // Slightly refine editorial display scale on compact screens while preserving accessibility sp scaling
            typographyScale = if (isShortScreen) 0.87f else 0.90f
        )

        VirtueScreenTier.STANDARD -> VirtueLayoutMetrics(
            tier = tier,
            isCompact = false,
            isShortScreen = false,
            isLargeFont = isLargeFont,
            screenHorizontalPadding = 20.dp,
            screenVerticalSpacing = 18.dp,
            sectionSpacing = 10.dp,
            cardPaddingHorizontal = 18.dp,
            cardPaddingVertical = 18.dp,
            heroRingSize = 78.dp,
            heroRingStroke = 6.5.dp,
            historyRingSize = 86.dp,
            bottomNavHeight = 64.dp,
            bottomNavHorizontalPadding = 22.dp,
            bottomNavVerticalPadding = 12.dp,
            bottomContentClearance = 108.dp,
            typographyScale = 1.0f
        )

        VirtueScreenTier.EXPANDED -> VirtueLayoutMetrics(
            tier = tier,
            isCompact = false,
            isShortScreen = false,
            isLargeFont = isLargeFont,
            screenHorizontalPadding = 28.dp,
            screenVerticalSpacing = 20.dp,
            sectionSpacing = 14.dp,
            cardPaddingHorizontal = 22.dp,
            cardPaddingVertical = 20.dp,
            heroRingSize = 84.dp,
            heroRingStroke = 7.dp,
            historyRingSize = 92.dp,
            bottomNavHeight = 64.dp,
            bottomNavHorizontalPadding = 24.dp,
            bottomNavVerticalPadding = 14.dp,
            bottomContentClearance = 112.dp,
            typographyScale = 1.03f
        )
    }
}

@Suppress("ConfigurationScreenWidthHeight")
@Composable
fun rememberVirtueLayoutMetrics(): VirtueLayoutMetrics {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val containerSize = LocalWindowInfo.current.containerSize
    val configWidthDp = configuration.screenWidthDp
    val configHeightDp = configuration.screenHeightDp
    val windowWidthDp = if (containerSize.width > 0) {
        with(density) { containerSize.width.toDp().value.toInt() }
    } else {
        configWidthDp
    }
    val windowHeightDp = if (containerSize.height > 0) {
        with(density) { containerSize.height.toDp().value.toInt() }
    } else {
        configHeightDp
    }
    // Use the tighter bound so split-screen/windowed real devices AND @Preview(widthDp/heightDp) overrides
    // both resolve to the exact available viewport without ever overestimating space.
    val widthDp = minOf(windowWidthDp, configWidthDp)
    val heightDp = minOf(windowHeightDp, configHeightDp)
    val fontScale = configuration.fontScale
    return remember(widthDp, heightDp, fontScale) {
        computeVirtueLayoutMetrics(
            screenWidthDp = widthDp,
            screenHeightDp = heightDp,
            fontScale = fontScale
        )
    }
}

private fun TextStyle.scaleBy(factor: Float): TextStyle {
    if (factor == 1f) return this
    return copy(
        fontSize = if (fontSize != TextUnit.Unspecified) fontSize * factor else fontSize,
        lineHeight = if (lineHeight != TextUnit.Unspecified) lineHeight * factor else lineHeight
    )
}

/**
 * Harmonizes display/headline/title typography for compact viewports while keeping body
 * and label readability high (gentle damper on smaller styles so captions never become illegible).
 */
internal fun scaledVirtueTypography(base: Typography, scale: Float): Typography {
    if (scale == 1f) return base
    val bodyScale = 1f + (scale - 1f) * 0.55f
    val labelScale = 1f + (scale - 1f) * 0.35f
    return Typography(
        displayLarge = base.displayLarge.scaleBy(scale),
        displayMedium = base.displayMedium.scaleBy(scale),
        displaySmall = base.displaySmall.scaleBy(scale),
        headlineLarge = base.headlineLarge.scaleBy(scale),
        headlineMedium = base.headlineMedium.scaleBy(scale),
        headlineSmall = base.headlineSmall.scaleBy(scale),
        titleLarge = base.titleLarge.scaleBy(scale),
        titleMedium = base.titleMedium.scaleBy(bodyScale),
        titleSmall = base.titleSmall.scaleBy(bodyScale),
        bodyLarge = base.bodyLarge.scaleBy(bodyScale),
        bodyMedium = base.bodyMedium.scaleBy(bodyScale),
        bodySmall = base.bodySmall.scaleBy(labelScale),
        labelLarge = base.labelLarge.scaleBy(bodyScale),
        labelMedium = base.labelMedium.scaleBy(labelScale),
        labelSmall = base.labelSmall.scaleBy(labelScale)
    )
}

val LocalVirtueLayout = staticCompositionLocalOf {
    computeVirtueLayoutMetrics(
        screenWidthDp = 412,
        screenHeightDp = 915,
        fontScale = 1.0f
    )
}
