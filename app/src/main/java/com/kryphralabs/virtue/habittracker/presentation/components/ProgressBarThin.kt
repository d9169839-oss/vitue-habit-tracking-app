package com.kryphralabs.virtue.habittracker.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors

/** Decorative bar: always pair it with a visible percentage. */
@Composable
fun ProgressBarThin(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
    fillColor: Color = LocalVirtueColors.current.accent,
    trackColor: Color = LocalVirtueColors.current.track
) {
    val fraction by animateFloatAsState(progress.coerceIn(0f, 1f), tween(250), label = "progressBar")
    Box(modifier.fillMaxWidth().height(height).clip(CircleShape).background(trackColor)) {
        Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().clip(CircleShape).background(fillColor))
    }
}

@VirtuePreviews
@Composable
private fun ProgressBarThinPreview() = PreviewSurface { ProgressBarThin(progress = 0.45f, height = 6.dp) }
