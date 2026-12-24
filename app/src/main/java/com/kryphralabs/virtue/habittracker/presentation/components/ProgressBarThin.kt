package com.kryphralabs.virtue.habittracker.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors

@Composable
fun ProgressBarThin(
    progress: Float, // 0.0f to 1.0f
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
    fillColor: Color? = null,
    trackColor: Color? = null
) {
    val colors = LocalVirtueColors.current
    val shape = RoundedCornerShape(50)
    val activeColor = fillColor ?: if (progress >= 1.0f) colors.success else colors.accent
    val inactiveTrack = trackColor ?: colors.track

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(inactiveTrack, shape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction = progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(shape)
                .background(activeColor, shape)
        )
    }
}

@Preview(name = "ProgressBarThin Light", showBackground = true)
@Preview(name = "ProgressBarThin Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ProgressBarThinPreview() {
    ProgressBarThin(
        progress = 0.45f,
        height = 6.dp
    )
}
