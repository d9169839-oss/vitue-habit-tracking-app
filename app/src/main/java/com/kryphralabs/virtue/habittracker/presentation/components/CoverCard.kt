package com.kryphralabs.virtue.habittracker.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun CoverCard(
    gradient: Brush,
    modifier: Modifier = Modifier,
    faintIcon: ImageVector? = null,
    shape: Shape = RoundedCornerShape(24.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val scrimGradient = Brush.verticalGradient(
        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.60f))
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(gradient, shape)
    ) {
        // Faint oversized icon background element
        if (faintIcon != null) {
            Icon(
                imageVector = faintIcon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.22f),
                modifier = Modifier
                    .size(140.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 30.dp, y = (-20).dp)
            )
        }

        // Bottom dark gradient scrim to guarantee text legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimGradient)
        )

        // Card foreground content
        content()
    }
}

@Preview(name = "CoverCard Light", showBackground = true)
@Preview(name = "CoverCard Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun CoverCardPreview() {
    val sampleGradient = Brush.linearGradient(listOf(Color(0xFFC2693C), Color(0xFF6E2F15)))
    CoverCard(
        gradient = sampleGradient,
        faintIcon = Icons.Filled.FitnessCenter,
        modifier = Modifier.size(width = 300.dp, height = 176.dp)
    ) {}
}
