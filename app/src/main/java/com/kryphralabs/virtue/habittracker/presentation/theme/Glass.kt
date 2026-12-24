package com.kryphralabs.virtue.habittracker.presentation.theme

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Applies glassmorphism modifier according to AGENTS.md specs:
 * Fill = card fill, 1dp border = cardBorder, soft shadow, optional API 31+ blur.
 */
@Composable
fun Modifier.glass(
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 8.dp
): Modifier {
    val colors = LocalVirtueColors.current
    val shadowColor = if (colors.isDark) Color.Black.copy(alpha = 0.35f) else Color(0x1F3B2A20)

    val baseModifier = this
        .shadow(elevation = elevation, shape = shape, spotColor = shadowColor, ambientColor = shadowColor)
        .clip(shape)

    val blurredModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        baseModifier.blur(16.dp)
    } else {
        baseModifier
    }

    return blurredModifier
        .background(colors.card, shape)
        .border(BorderStroke(1.dp, colors.cardBorder), shape)
}

/**
 * Standard GlassCard container composable.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 8.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalVirtueColors.current
    val shadowColor = if (colors.isDark) Color.Black.copy(alpha = 0.35f) else Color(0x1F3B2A20)

    Box(
        modifier = modifier
            .shadow(elevation = elevation, shape = shape, spotColor = shadowColor, ambientColor = shadowColor)
            .clip(shape)
            .background(colors.card, shape)
            .border(BorderStroke(1.dp, colors.cardBorder), shape),
        content = content
    )
}
