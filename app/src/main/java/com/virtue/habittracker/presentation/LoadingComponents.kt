package com.virtue.habittracker.presentation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.virtue.habittracker.presentation.splash.SplashScreen
import com.virtue.habittracker.presentation.theme.VirtueLuxury

/** Clean static brand splash shown briefly while initial session state resolves. */
@Composable
fun VitueSplashScreen(
    modifier: Modifier = Modifier
) {
    SplashScreen(modifier = modifier)
}

/** Quiet-luxury shimmer brush shared across skeleton loading cards in Dark and Light modes. */
@Composable
fun rememberSkeletonShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "virtueSkeletonShimmer")
    val progress by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "skeletonShimmerOffset"
    )
    val base = VirtueLuxury.ElevatedSurface
    val highlight = if (VirtueLuxury.isDark) {
        VirtueLuxury.AlabasterText.copy(alpha = 0.09f)
    } else {
        VirtueLuxury.Hearth.copy(alpha = 0.10f)
    }
    val startX = 680f * progress
    return Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(startX - 240f, 0f),
        end = Offset(startX + 240f, 180f)
    )
}

/** Skeleton placeholder matching the exact geometry of the Home Hero Daily Sanctuary Card. */
@Composable
fun HomeHeroSkeletonCard(
    shimmerBrush: Brush,
    modifier: Modifier = Modifier
) {
    val layout = VirtueLuxury.layout
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (VirtueLuxury.isDark) 0.dp else 2.dp
        ),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = layout.cardPaddingHorizontal,
                    vertical = layout.cardPaddingVertical
                ),
            verticalArrangement = Arrangement.spacedBy(if (layout.isCompact) 11.dp else 15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (layout.isCompact) 12.dp else 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(layout.heroRingSize)
                        .clip(CircleShape)
                        .background(shimmerBrush)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(if (layout.isCompact) 7.dp else 9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(66.dp)
                            .height(18.dp)
                            .clip(RoundedCornerShape(50))
                            .background(shimmerBrush)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(17.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(shimmerBrush)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.90f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(shimmerBrush)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (layout.isCompact) 8.dp else 10.dp)
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (layout.isCompact) 44.dp else 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(shimmerBrush)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(shimmerBrush)
            )
        }
    }
}

/** Skeleton placeholder matching the time-of-day filter pills row on Home. */
@Composable
fun HabitFilterRowSkeleton(
    shimmerBrush: Brush,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(64.dp, 92.dp, 86.dp, 88.dp).forEach { chipWidth ->
            Box(
                modifier = Modifier
                    .width(chipWidth)
                    .height(30.dp)
                    .clip(RoundedCornerShape(50))
                    .background(shimmerBrush)
            )
        }
    }
}

/** Skeleton placeholder matching a Time-of-Day section header row. */
@Composable
fun HabitSectionHeaderSkeleton(
    shimmerBrush: Brush,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(108.dp)
                .height(13.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(shimmerBrush)
        )
        Box(
            modifier = Modifier
                .width(92.dp)
                .height(11.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(shimmerBrush)
        )
    }
}

/** Skeleton placeholder matching the exact silhouette of a HabitCard row. */
@Composable
fun HabitCardSkeleton(
    shimmerBrush: Brush,
    modifier: Modifier = Modifier,
    titleWidthFraction: Float = 0.62f,
    subtitleWidthFraction: Float = 0.80f
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (VirtueLuxury.isDark) 0.dp else 2.dp
        ),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(shimmerBrush)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(titleWidthFraction)
                        .height(15.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shimmerBrush)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(subtitleWidthFraction)
                        .height(11.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shimmerBrush)
                )
            }

            Spacer(Modifier.width(4.dp))

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(shimmerBrush)
            )
        }
    }
}

/** Small, section-scoped loading state; it never replaces the surrounding screen. */
@Composable
fun SectionLoading(
    modifier: Modifier = Modifier,
    message: String = "Loading…"
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = VirtueLuxury.SmokedCard),
        border = BorderStroke(1.dp, VirtueLuxury.GlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = VirtueLuxury.Hearth,
                trackColor = VirtueLuxury.ElevatedSurface,
                strokeWidth = 2.dp
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = VirtueLuxury.StoneMuted
            )
        }
    }
}
