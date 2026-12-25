package com.kryphralabs.virtue.habittracker.presentation.theme

import android.graphics.BlurMaskFilter
import android.os.Build
import android.util.LruCache
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** Opacity of the background layer under floating glass, so it stays readable without backdrop blur. */
private const val FLOATING_BASE_ALPHA = 0.97f

/**
 * Soft drop shadow drawn only outside [shape]. The platform elevation shadow would show through
 * translucent glass fills as a grey smudge.
 *
 * The blur is drawn once into a small image and then stretched around each card, because blurring
 * every card again on every frame makes long screens stutter.
 */
@Composable
fun Modifier.softShadow(shape: Shape, blur: Dp = 24.dp, offsetY: Dp = 8.dp): Modifier {
    // Mask filters need API 28 on hardware canvases; the image itself is drawn in software, but
    // older phones are also the ones that gain most from skipping the shadow.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return this
    val shadowColor = LocalVirtueColors.current.shadow
    return drawWithCache {
        val radius = when (val outline = shape.createOutline(size, layoutDirection, this)) {
            is Outline.Rounded -> outline.roundRect.topLeftCornerRadius.x
            else -> 0f
        }.coerceAtMost(size.minDimension / 2f)
        val shadow = ShadowImage.get(radius.roundToInt(), blur.roundToPx(), offsetY.roundToPx(), shadowColor)
        onDrawBehind { shadow.draw(this) }
    }
}

/** A blurred rounded rectangle with its inside cut out, split in nine so only the edges stretch. */
private class ShadowImage(private val image: ImageBitmap, private val margin: Int, private val corner: Int) {

    fun draw(scope: DrawScope) = with(scope) {
        val width = size.width.roundToInt()
        val height = size.height.roundToInt()
        // Small cards share the corner space between both sides.
        val cornerX = minOf(corner, width / 2)
        val cornerY = minOf(corner, height / 2)
        val sourceSize = image.width
        val sourceX = intArrayOf(0, margin + cornerX, sourceSize - margin - cornerX, sourceSize)
        val sourceY = intArrayOf(0, margin + cornerY, sourceSize - margin - cornerY, sourceSize)
        val targetX = intArrayOf(-margin, cornerX, width - cornerX, width + margin)
        val targetY = intArrayOf(-margin, cornerY, height - cornerY, height + margin)
        for (row in 0..2) for (column in 0..2) {
            if (row == 1 && column == 1) continue
            val target = IntSize(targetX[column + 1] - targetX[column], targetY[row + 1] - targetY[row])
            if (target.width <= 0 || target.height <= 0) continue
            drawImage(
                image = image,
                srcOffset = IntOffset(sourceX[column], sourceY[row]),
                srcSize = IntSize(sourceX[column + 1] - sourceX[column], sourceY[row + 1] - sourceY[row]),
                dstOffset = IntOffset(targetX[column], targetY[row]),
                dstSize = target
            )
        }
    }

    companion object {
        private data class Key(val radius: Int, val blur: Int, val offsetY: Int, val color: Color)

        // A handful of corner sizes in two themes.
        private val cache = LruCache<Key, ShadowImage>(24)

        fun get(radius: Int, blur: Int, offsetY: Int, color: Color): ShadowImage {
            val key = Key(radius, blur, offsetY, color)
            return cache.get(key) ?: create(key).also { cache.put(key, it) }
        }

        private fun create(key: Key): ShadowImage {
            val margin = key.blur + key.offsetY
            // Past this distance from a corner the edge looks the same everywhere, so it can stretch.
            val corner = key.radius + key.blur
            val body = 2 * corner + 2
            val bitmap = ImageBitmap(body + 2 * margin, body + 2 * margin)
            val canvas = Canvas(bitmap)
            val start = margin.toFloat()
            val end = (margin + body).toFloat()
            val radius = key.radius.toFloat()
            val blurred = Paint().apply {
                color = key.color
                asFrameworkPaint().maskFilter = BlurMaskFilter(key.blur / 2f, BlurMaskFilter.Blur.NORMAL)
            }
            canvas.drawRoundRect(start, start + key.offsetY, end, end + key.offsetY, radius, radius, blurred)
            canvas.drawRoundRect(start, start, end, end, radius, radius, Paint().apply { blendMode = BlendMode.Clear })
            bitmap.prepareToDraw()
            return ShadowImage(bitmap, margin, corner)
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
