package com.kryphralabs.virtue.habittracker.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueLuxury

/**
 * Luxury continuous launch screen aligned pixel-for-pixel with Android's native Theme.App.Starting
 * window (theme background + centered 288dp ic_splash_logo) so cold-start handoff has zero jump,
 * enhanced with a serene breathing Hearth aura, a GPU-drawn liquid-gold launch sweep, and the
 * editorial VIRTUE wordmark anchored cleanly at the bottom.
 */
@Composable
fun SplashScreen(
    modifier: Modifier = Modifier
) {
    val colors = LocalVirtueColors.current
    // The bright core of the light beam: near-white on dark, the clay accent on light.
    val beamCore = if (colors.isDark) colors.textPrimary else colors.accent
    val infiniteTransition = rememberInfiniteTransition(label = "virtueLaunchMotion")

    // Serene breathing candlelight glow behind the Sculpted Ribbon V
    val breathProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "launchBreath"
    )

    // Smooth liquid-gold light beam sweeping across the minimalist launch rail
    val sweepProgress by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_350, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "launchBeamSweep"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.Center
    ) {
        // 1. Serene breathing radial aura behind the exact-centered emblem
        Canvas(
            modifier = Modifier
                .size(340.dp)
                .graphicsLayer {
                    val scale = 0.94f + (0.10f * breathProgress)
                    scaleX = scale
                    scaleY = scale
                }
        ) {
            val hearthAlpha = 0.13f + (0.11f * breathProgress)
            val sageAlpha = 0.04f + (0.04f * breathProgress)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.accent.copy(alpha = hearthAlpha),
                        colors.success.copy(alpha = sageAlpha),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.5f
                )
            )
        }

        // 2. Centered 288dp splash emblem matching Android 12+ system splash geometry pixel-for-pixel
        Image(
            painter = painterResource(
                if (colors.isDark) R.drawable.ic_splash_logo_dark else R.drawable.ic_splash_logo_light
            ),
            contentDescription = "Virtue",
            modifier = Modifier
                .size(288.dp)
                .graphicsLayer {
                    val subtleBreathScale = 1f + (0.018f * breathProgress)
                    scaleX = subtleBreathScale
                    scaleY = subtleBreathScale
                }
        )

        // 3. Modern fluid launch indicator + anchored editorial wordmark at the bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 42.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Bespoke liquid-gold traveling light beam (replaces utilitarian Material progress bar)
            Canvas(
                modifier = Modifier
                    .width(96.dp)
                    .height(3.dp)
                    .clip(CircleShape)
            ) {
                val corner = CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(
                    color = colors.track,
                    cornerRadius = corner
                )
                val beamWidth = size.width * 0.44f
                val beamStartX = (sweepProgress * size.width) - (beamWidth * 0.5f)
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            colors.accent.copy(alpha = 0.85f),
                            beamCore,
                            colors.accent.copy(alpha = 0.85f),
                            Color.Transparent
                        ),
                        startX = beamStartX,
                        endX = beamStartX + beamWidth
                    ),
                    topLeft = Offset(beamStartX.coerceAtLeast(0f), 0f),
                    size = Size(
                        width = (beamStartX + beamWidth).coerceAtMost(size.width) - beamStartX.coerceAtLeast(0f),
                        height = size.height
                    ),
                    cornerRadius = corner
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = stringResource(R.string.splash_wordmark),
                    color = colors.textPrimary,
                    fontFamily = VirtueLuxury.EditorialSerif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 7.sp
                )
                Text(
                    text = stringResource(R.string.splash_tagline),
                    color = colors.textMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.4.sp
                )
            }
        }
    }
}

@Preview(name = "Launch dark")
@Composable
private fun SplashDarkPreview() {
    VirtueHabitTheme(darkTheme = true) { SplashScreen() }
}

@Preview(name = "Launch light")
@Composable
private fun SplashLightPreview() {
    VirtueHabitTheme(darkTheme = false) { SplashScreen() }
}
