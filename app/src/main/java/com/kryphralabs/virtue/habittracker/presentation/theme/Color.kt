package com.kryphralabs.virtue.habittracker.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Color tokens strictly complying with AGENTS.md specification for both Light and Dark themes.
 */
@Immutable
data class VirtueColors(
    val isDark: Boolean,
    val background: Color,
    val backgroundGlow1: Color,
    val backgroundGlow2: Color,
    val card: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val accent: Color,
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val primaryButton: Color,
    val onPrimaryButton: Color,
    val track: Color,
    val selected: Color,
    val navBar: Color,
    val danger: Color,
    val shadow: Color,
    val fitnessGradient: Brush = Brush.linearGradient(listOf(Color(0xFFC2693C), Color(0xFF6E2F15))),
    val focusGradient: Brush = Brush.linearGradient(listOf(Color(0xFF5B6FB0), Color(0xFF2C3668))),
    val careGradient: Brush = Brush.linearGradient(listOf(Color(0xFFC97A8C), Color(0xFF7A3347))),
    /** Text and icons on cover gradients, which look the same in both themes. */
    val onCover: Color = Color.White,
    val coverScrim: Color = Color.Black,
    val coverActionDone: Color = Color(0xFF2F6B4A),
    val premiumGradient: Brush = Brush.linearGradient(listOf(Color(0xFFA9552F), Color(0xFF7E3818))),
    val onPremiumButton: Color = Color(0xFF7E3818),
    val snackbar: Color = Color(0xF23B2A20),
    val onSnackbar: Color = Color(0xFFFBF6EE),
    val snackbarAction: Color = Color(0xFFF5C99A)
)

val LightVirtueColors = VirtueColors(
    isDark = false,
    background = Color(0xFFF6EDE1),
    backgroundGlow1 = Color(0xFFE8C7AD),
    backgroundGlow2 = Color(0xFFC9D3B9),
    card = Color(0x73FFFFFF),         // White 45%
    cardBorder = Color(0xCCFFFFFF),   // White 80%
    textPrimary = Color(0xFF3B2A20),
    textMuted = Color(0xFF5C4637),
    accent = Color(0xFF8A3F1F),
    success = Color(0xFF2F6B4A),
    onSuccess = Color(0xFFFFFFFF),
    successContainer = Color(0x242F6B4A), // 14%
    primaryButton = Color(0xFF8A3F1F),
    onPrimaryButton = Color(0xFFFFFFFF),
    track = Color(0x2E9A4A26),         // 18%
    selected = Color(0xBFFFFFFF),      // White 75%
    navBar = Color(0x8CFFFFFF),        // White 55%
    danger = Color(0xFFA3322A),
    shadow = Color(0x1F785032)          // warm brown 12%
)

val DarkVirtueColors = VirtueColors(
    isDark = true,
    background = Color(0xFF0D1512),
    backgroundGlow1 = Color(0xFF3A2418),
    backgroundGlow2 = Color(0xFF1C3A2D),
    card = Color(0x0FFFFFFF),         // White 6%
    cardBorder = Color(0x21FFFFFF),   // White 13%
    textPrimary = Color(0xFFF1EBE0),
    textMuted = Color(0xFFB6AD9D),
    accent = Color(0xFFEBA77A),
    success = Color(0xFF8CCFA8),
    onSuccess = Color(0xFF08190F),
    successContainer = Color(0x298CCFA8), // 16%
    primaryButton = Color(0xFFEBA77A),
    onPrimaryButton = Color(0xFF2A1409),
    track = Color(0x1AFFFFFF),         // White 10%
    selected = Color(0x33EBA77A),      // accent 20%
    navBar = Color(0xA6141E1A),        // 65%
    danger = Color(0xFFF09A92),
    shadow = Color(0x59000000)          // black 35%
)

val LocalVirtueColors = staticCompositionLocalOf { LightVirtueColors }
