package com.kryphralabs.virtue.habittracker.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors

@Composable
fun ProgressRing(
    progress: Float, // 0.0f to 1.0f
    modifier: Modifier = Modifier,
    size: Dp = 60.dp,
    strokeWidth: Dp = 6.dp,
    progressColor: Color? = null,
    trackColor: Color? = null,
    content: (@Composable () -> Unit)? = null
) {
    val colors = LocalVirtueColors.current
    val activeColor = progressColor ?: if (progress >= 1.0f) colors.success else colors.accent
    val inactiveTrack = trackColor ?: colors.track

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            // Draw background track
            drawArc(
                color = inactiveTrack,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            // Draw active arc
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = (progress.coerceIn(0f, 1f)) * 360f,
                useCenter = false,
                style = stroke
            )
        }
        content?.invoke()
    }
}

@Preview(name = "ProgressRing Light", showBackground = true)
@Preview(name = "ProgressRing Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ProgressRingPreview() {
    ProgressRing(
        progress = 0.65f,
        size = 80.dp,
        strokeWidth = 8.dp
    )
}
