package com.kryphralabs.virtue.habittracker.presentation.theme

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VirtueResponsiveTest {

    @Test
    fun olderCompactDevice720x1280At320Dpi_selectsCompactShortTier() {
        // 720px / (320/160) = 360dp width; 1280px / 2 = 640dp height
        val metrics = computeVirtueLayoutMetrics(
            screenWidthDp = 360,
            screenHeightDp = 640,
            fontScale = 1.0f
        )

        assertEquals(VirtueScreenTier.COMPACT, metrics.tier)
        assertTrue(metrics.isCompact)
        assertTrue(metrics.isShortScreen)
        assertEquals(14.dp, metrics.screenHorizontalPadding)
        assertEquals(60.dp, metrics.heroRingSize)
        assertEquals(54.dp, metrics.bottomNavHeight)
        assertTrue(metrics.typographyScale < 1.0f)
    }

    @Test
    fun standardPhoneWithLargeAccessibilityFont_stepsDownToCompactTier() {
        // Modern 412dp phone with 1.3x system font scale -> effectiveWidth = 316.9dp
        val metrics = computeVirtueLayoutMetrics(
            screenWidthDp = 412,
            screenHeightDp = 915,
            fontScale = 1.3f
        )

        assertEquals(VirtueScreenTier.COMPACT, metrics.tier)
        assertTrue(metrics.isCompact)
        assertTrue(metrics.isLargeFont)
        assertFalse(metrics.isShortScreen)
        assertEquals(64.dp, metrics.heroRingSize)
    }

    @Test
    fun standardPhoneNormalFont_selectsStandardTier() {
        val metrics = computeVirtueLayoutMetrics(
            screenWidthDp = 412,
            screenHeightDp = 915,
            fontScale = 1.0f
        )

        assertEquals(VirtueScreenTier.STANDARD, metrics.tier)
        assertFalse(metrics.isCompact)
        assertFalse(metrics.isShortScreen)
        assertEquals(20.dp, metrics.screenHorizontalPadding)
        assertEquals(78.dp, metrics.heroRingSize)
        assertEquals(64.dp, metrics.bottomNavHeight)
        assertEquals(1.0f, metrics.typographyScale)
    }

    @Test
    fun tabletOrFoldableUnfolded_selectsExpandedTier() {
        val metrics = computeVirtueLayoutMetrics(
            screenWidthDp = 800,
            screenHeightDp = 1280,
            fontScale = 1.0f
        )

        assertEquals(VirtueScreenTier.EXPANDED, metrics.tier)
        assertFalse(metrics.isCompact)
        assertEquals(28.dp, metrics.screenHorizontalPadding)
        assertEquals(84.dp, metrics.heroRingSize)
    }
}
