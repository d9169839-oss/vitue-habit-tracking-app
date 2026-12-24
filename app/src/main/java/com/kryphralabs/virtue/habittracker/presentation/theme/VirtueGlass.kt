package com.kryphralabs.virtue.habittracker.presentation.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import kotlin.math.hypot

/** Fixed light-mode values used by screens that predate [LocalVirtueColors]. Same hues as the tokens. */
object VirtueGlassTokens {
    val CognacPillBrush: Brush = SolidColor(LightVirtueColors.primaryButton)
    val LightMutedIconWell: Color = LightVirtueColors.successContainer
    val LightEmptyBarColor: Color = LightVirtueColors.track
    val LightAccentText: Color = LightVirtueColors.accent
    val DarkVeilScrim: Color = DarkVirtueColors.background.copy(alpha = 0.72f)
    val LightVeilScrim: Color = LightVirtueColors.background.copy(alpha = 0.66f)
    val LightVeilCard: Color = Color(0xFFFBF6EF)
}

/** App canvas: the background color with a warm glow top-right and a sage glow on the left. */
@Composable
fun Modifier.virtueCanvasBackground(): Modifier {
    val colors = LocalVirtueColors.current
    return drawWithCache {
        fun glow(color: Color, x: Float, y: Float, fraction: Float): Brush {
            val center = Offset(size.width * x, size.height * y)
            val farthest = hypot(
                maxOf(center.x, size.width - center.x),
                maxOf(center.y, size.height - center.y)
            )
            return Brush.radialGradient(
                colors = listOf(color, color.copy(alpha = 0f)),
                center = center,
                radius = (farthest * fraction).coerceAtLeast(1f)
            )
        }
        val warm = if (colors.isDark) glow(colors.backgroundGlow1, 1.05f, 0.10f, 0.46f)
        else glow(colors.backgroundGlow1, 1.05f, 0.14f, 0.48f)
        val sage = if (colors.isDark) glow(colors.backgroundGlow2, -0.10f, 0.55f, 0.55f)
        else glow(colors.backgroundGlow2, -0.10f, 0.62f, 0.52f)
        onDrawBehind {
            drawRect(colors.background)
            drawRect(sage)
            drawRect(warm)
        }
    }
}

/** Glass card for both themes. [highlightBorder] marks a selected or enrolled card. */
@Composable
fun Modifier.virtueGlassCard(
    shape: Shape = RoundedCornerShape(24.dp),
    highlightBorder: Color? = null
): Modifier {
    val base = glass(shape)
    return if (highlightBorder == null) base else base.border(1.dp, highlightBorder, shape)
}

/** Pill button surface: solid primary when [selected], glass otherwise. */
@Composable
fun VirtueGlassPill(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalVirtueColors.current
    val surface = if (selected) {
        modifier.clip(shape).background(colors.primaryButton, shape)
    } else {
        modifier.glass(shape, shadow = false)
    }
    Box(
        modifier = if (onClick != null) surface.clickable(enabled = enabled, onClick = onClick) else surface,
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** Tabs are transparent so the app canvas shows through. */
val VirtueTabBackdropColor: Color = Color.Transparent
