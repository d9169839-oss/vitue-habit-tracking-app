package com.virtue.habittracker.presentation.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.virtue.habittracker.R
import com.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.virtue.habittracker.presentation.theme.VirtueLuxury
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val LuxuryEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Quiet-luxury editorial launch screen designed for zero-seam continuity with Android 12+'s
 * native SplashScreen API ([R.drawable.avd_splash_logo]).
 *
 * The floating crest starts at dead-center with the exact optical diameter of the system splash
 * mark (~100dp ring inside a 118dp frame), then glides gently upward as the brushed-gold
 * architectural compass rings, serif wordmark, and hairline rule reveal beneath it.
 */
@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    showSpinnerAfterDelay: Boolean = true
) {
    val isPreview = LocalInspectionMode.current
    // Begins at 0f (exact native splash center) and glides upward cleanly as typography enters.
    val crestLiftDp = remember { Animatable(if (isPreview) -68f else 0f) }
    val orbitAlpha = remember { Animatable(if (isPreview) 1f else 0f) }
    val wordmarkAlpha = remember { Animatable(if (isPreview) 1f else 0f) }
    val wordmarkOffsetDp = remember { Animatable(if (isPreview) 0f else 12f) }
    val dividerScaleX = remember { Animatable(if (isPreview) 1f else 0f) }
    val taglineAlpha = remember { Animatable(if (isPreview) 1f else 0f) }
    var showLoadingBar by remember { mutableStateOf(isPreview) }

    val ambientTransition = rememberInfiniteTransition(label = "sanctuaryAmbient")
    val haloBreath by ambientTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LuxuryEaseOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloBreath"
    )
    val slowOrbitDegrees by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 48_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "slowOrbitDegrees"
    )
    val shimmerOffset by ambientTransition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LuxuryEaseOut),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )

    LaunchedEffect(Unit) {
        launch {
            orbitAlpha.animateTo(1f, tween(durationMillis = 620, easing = LuxuryEaseOut))
        }
        launch {
            crestLiftDp.animateTo(-68f, tween(durationMillis = 540, easing = LuxuryEaseOut))
        }
        delay(90)
        launch {
            wordmarkAlpha.animateTo(1f, tween(durationMillis = 460, easing = LuxuryEaseOut))
        }
        launch {
            wordmarkOffsetDp.animateTo(0f, tween(durationMillis = 480, easing = LuxuryEaseOut))
        }
        delay(120)
        launch {
            dividerScaleX.animateTo(1f, tween(durationMillis = 420, easing = LuxuryEaseOut))
        }
        delay(80)
        taglineAlpha.animateTo(1f, tween(durationMillis = 420, easing = LuxuryEaseOut))

        if (showSpinnerAfterDelay) {
            // Only reveal the subtle shimmer bar if remote/local startup takes longer than the brand beat.
            delay(750)
            showLoadingBar = true
        }
    }

    val loadingBarAlpha by animateFloatAsState(
        targetValue = if (showLoadingBar) 1f else 0f,
        animationSpec = tween(durationMillis = 360, easing = LuxuryEaseOut),
        label = "loadingBarAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VirtueLuxury.ForestNight)
            .navigationBarsPadding()
    ) {
        // 1. Atmospheric Sanctuary Backdrop + Precision Architectural Compass Dial
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f + crestLiftDp.value.dp.toPx())
            val minDim = size.minDimension

            // Soft layered ambient glow: warm Hearth core + whisper Botanical Sage outer bloom
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        VirtueLuxury.Hearth.copy(alpha = 0.14f * orbitAlpha.value),
                        VirtueLuxury.BotanicalSage.copy(alpha = 0.06f * orbitAlpha.value),
                        Color.Transparent
                    ),
                    center = center,
                    radius = minDim * 0.52f * haloBreath
                ),
                radius = minDim * 0.52f * haloBreath,
                center = center
            )

            // Fine horology-inspired concentric sanctuary rings framing the crest cleanly
            val innerOrbitRadius = 74.dp.toPx()
            val outerOrbitRadius = 112.dp.toPx()

            drawCircle(
                color = VirtueLuxury.AlabasterText.copy(alpha = 0.075f * orbitAlpha.value),
                radius = innerOrbitRadius,
                center = center,
                style = Stroke(width = 0.8.dp.toPx())
            )
            drawCircle(
                color = VirtueLuxury.Hearth.copy(alpha = 0.055f * orbitAlpha.value),
                radius = outerOrbitRadius,
                center = center,
                style = Stroke(width = 0.75.dp.toPx())
            )

            // Ultra-slow rotating compass accents (four cardinal hairlines + delicate gold glint)
            rotate(degrees = slowOrbitDegrees, pivot = center) {
                val tickLength = 5.5.dp.toPx()
                for (angleDeg in listOf(0.0, 90.0, 180.0, 270.0)) {
                    val rad = Math.toRadians(angleDeg)
                    val start = Offset(
                        x = center.x + (outerOrbitRadius - tickLength) * cos(rad).toFloat(),
                        y = center.y + (outerOrbitRadius - tickLength) * sin(rad).toFloat()
                    )
                    val end = Offset(
                        x = center.x + (outerOrbitRadius + tickLength * 0.4f) * cos(rad).toFloat(),
                        y = center.y + (outerOrbitRadius + tickLength * 0.4f) * sin(rad).toFloat()
                    )
                    drawLine(
                        color = VirtueLuxury.HearthGlow.copy(alpha = 0.18f * orbitAlpha.value),
                        start = start,
                        end = end,
                        strokeWidth = 0.9.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Luminous orbiting micro-spark on the inner ring
                drawCircle(
                    color = VirtueLuxury.RewardGoldBright.copy(alpha = 0.50f * orbitAlpha.value),
                    radius = 1.7.dp.toPx(),
                    center = Offset(center.x, center.y - innerOrbitRadius)
                )
            }
        }

        // 2. Floating Signature Crest (starts at exact native splash coordinates & scale)
        Image(
            painter = painterResource(R.drawable.ic_virtue_crest_floating),
            contentDescription = "Virtue Crest",
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer { translationY = crestLiftDp.value.dp.toPx() }
                .size(116.dp)
        )

        // 3. Editorial Serif Wordmark, Brushed-Gold Hairline Divider & Subtle Shimmer Bar
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 126.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "VIRTUE",
                color = VirtueLuxury.AlabasterText,
                fontFamily = VirtueLuxury.EditorialSerif,
                fontSize = 29.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 9.5.sp,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = wordmarkAlpha.value
                        translationY = wordmarkOffsetDp.value.dp.toPx()
                    }
            )

            Spacer(Modifier.height(14.dp))

            // Symmetrical brushed-gold hairline rule
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(1.dp)
                    .graphicsLayer {
                        scaleX = dividerScaleX.value
                        alpha = dividerScaleX.value
                    }
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                VirtueLuxury.HearthGlow.copy(alpha = 0.85f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "HEAL · GROW · BECOME",
                color = VirtueLuxury.Hearth,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 3.6.sp,
                modifier = Modifier.alpha(taglineAlpha.value)
            )

            Spacer(Modifier.height(32.dp))

            // Whisper-thin luxury shimmer progress bar (visible only on slow cold boots)
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(2.5.dp)
                    .alpha(loadingBarAlpha)
                    .clip(RoundedCornerShape(50))
                    .background(VirtueLuxury.ElevatedSurface)
            ) {
                if (loadingBarAlpha > 0.01f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val barWidth = size.width * 0.48f
                        val startX = size.width * shimmerOffset - barWidth * 0.5f
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    VirtueLuxury.HearthGlow,
                                    VirtueLuxury.BotanicalSage,
                                    Color.Transparent
                                ),
                                startX = startX,
                                endX = startX + barWidth
                            ),
                            start = Offset(startX, size.height / 2f),
                            end = Offset(startX + barWidth, size.height / 2f),
                            strokeWidth = size.height,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        // 4. Quiet Editorial Footer
        Text(
            text = "A sanctuary for who you are becoming.",
            color = VirtueLuxury.StoneMuted.copy(alpha = 0.84f),
            fontFamily = VirtueLuxury.EditorialSerif,
            fontStyle = FontStyle.Italic,
            fontSize = 12.5.sp,
            letterSpacing = 0.3.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 34.dp)
                .alpha(taglineAlpha.value)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0C110F)
@Composable
fun SplashScreenPreview() {
    VirtueHabitTheme {
        SplashScreen()
    }
}
