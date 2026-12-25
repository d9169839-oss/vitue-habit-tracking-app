package com.kryphralabs.virtue.habittracker.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.softShadow

/** Gradient cover with an oversized faint icon and a dark scrim, so white text on it stays readable. */
@Composable
fun CoverCard(
    gradient: Brush,
    modifier: Modifier = Modifier,
    faintIcon: ImageVector? = null,
    faintIconSize: Dp = 150.dp,
    shape: Shape = RoundedCornerShape(24.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalVirtueColors.current
    // The layer keeps the drawn cover, so scrolling moves it instead of drawing it again.
    Box(modifier = modifier.graphicsLayer().softShadow(shape).clip(shape).background(gradient)) {
        if (faintIcon != null) {
            Icon(
                imageVector = faintIcon,
                contentDescription = null,
                tint = colors.onCover.copy(alpha = 0.22f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 24.dp, y = (-18).dp)
                    .size(faintIconSize)
            )
        }
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0.2f to colors.coverScrim.copy(alpha = 0f),
                        1f to colors.coverScrim.copy(alpha = 0.6f)
                    )
                )
        )
        content()
    }
}

@VirtuePreviews
@Composable
private fun CoverCardPreview() = PreviewSurface {
    CoverCard(
        gradient = LocalVirtueColors.current.fitnessGradient,
        faintIcon = Icons.Outlined.FitnessCenter,
        modifier = Modifier.fillMaxWidth().height(176.dp)
    ) {}
}
