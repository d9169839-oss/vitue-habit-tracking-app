package com.kryphralabs.virtue.habittracker.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class VirtueSpacing(
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 12.dp,
    val large: Dp = 16.dp,
    val extraLarge: Dp = 20.dp,
    val xxlarge: Dp = 24.dp,
    val screenHorizontalPadding: Dp = 16.dp,
    val headerHorizontalPadding: Dp = 20.dp,

    // Radii
    val cardRadius: Dp = 24.dp,
    val cardShape: RoundedCornerShape = RoundedCornerShape(24.dp),
    val navBarRadius: Dp = 32.dp,
    val navBarShape: RoundedCornerShape = RoundedCornerShape(32.dp),
    val pillShape: RoundedCornerShape = RoundedCornerShape(50)
)

val LocalVirtueSpacing = staticCompositionLocalOf { VirtueSpacing() }
