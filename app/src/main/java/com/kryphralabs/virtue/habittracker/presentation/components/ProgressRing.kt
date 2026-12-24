package com.kryphralabs.virtue.habittracker.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors

@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 60.dp,
    strokeWidth: Dp = 6.dp,
    progressColor: Color = LocalVirtueColors.current.accent,
    trackColor: Color = LocalVirtueColors.current.track,
    content: (@Composable () -> Unit)? = null
) {
    val fraction by animateFloatAsState(progress.coerceIn(0f, 1f), tween(250), label = "progressRing")
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val width = strokeWidth.toPx()
            val stroke = Stroke(width = width, cap = StrokeCap.Round)
            // Inset by half the stroke so the ring is not clipped at its edges.
            val topLeft = Offset(width / 2, width / 2)
            val arcSize = Size(this.size.width - width, this.size.height - width)
            drawArc(trackColor, 0f, 360f, false, topLeft, arcSize, style = stroke)
            if (fraction > 0f) {
                drawArc(progressColor, -90f, fraction * 360f, false, topLeft, arcSize, style = stroke)
            }
        }
        content?.invoke()
    }
}

@VirtuePreviews
@Composable
private fun ProgressRingPreview() = PreviewSurface { ProgressRing(progress = 0.65f, size = 92.dp, strokeWidth = 9.dp) }
