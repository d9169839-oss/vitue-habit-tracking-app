package com.kryphralabs.virtue.habittracker.presentation.theme

import android.graphics.BlurMaskFilter
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Opacity of the background layer under floating glass, so it stays readable without backdrop blur. */
private const val FLOATING_BASE_ALPHA = 0.97f

/**
 * Soft drop shadow drawn only outside [shape]. The platform elevation shadow would show through
 * translucent glass fills as a grey smudge.
 */
@Composable
fun Modifier.softShadow(shape: Shape, blur: Dp = 24.dp, offsetY: Dp = 8.dp): Modifier {
    // Mask filters are not supported by the hardware canvas before API 28.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return this
    val shadowColor = LocalVirtueColors.current.shadow
    return drawWithCache {
        val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
        val paint = Paint().apply {
            color = shadowColor
            asFrameworkPaint().maskFilter = BlurMaskFilter(blur.toPx() / 2f, BlurMaskFilter.Blur.NORMAL)
        }
        onDrawBehind {
            clipPath(path, ClipOp.Difference) {
                translate(top = offsetY.toPx()) {
                    drawIntoCanvas { it.drawPath(path, paint) }
                }
            }
        }
    }
}

/** Glass surface: translucent fill, 1dp light edge and a soft shadow. Never blurs its own content. */
@Composable
fun Modifier.glass(
    shape: Shape = RoundedCornerShape(24.dp),
    shadow: Boolean = true,
    tint: Color = Color.Transparent
): Modifier {
    val colors = LocalVirtueColors.current
    return this
        .then(if (shadow) Modifier.softShadow(shape) else Modifier)
        .clip(shape)
        .background(colors.card, shape)
        .background(tint, shape)
        .border(1.dp, colors.cardBorder, shape)
}

/** Glass for surfaces that content scrolls beneath: nearly opaque, so text below never shows through. */
@Composable
fun Modifier.floatingGlass(shape: Shape, fill: Color = LocalVirtueColors.current.navBar): Modifier {
    val colors = LocalVirtueColors.current
    return this
        .softShadow(shape)
        .clip(shape)
        .background(colors.background.copy(alpha = FLOATING_BASE_ALPHA), shape)
        .background(fill, shape)
        .border(1.dp, colors.cardBorder, shape)
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.glass(shape), content = content)
}
