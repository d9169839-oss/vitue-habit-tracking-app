package com.virtue.habittracker.presentation.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.virtue.habittracker.R
import com.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.virtue.habittracker.presentation.theme.VirtueLuxury

/**
 * Clean, zero-lag brand splash screen displaying only the Virtue crest and typography.
 * Intentionally avoids cold-start motion or infinite canvas animations so navigation
 * into Home or Auth happens instantaneously once session state resolves.
 */
@Composable
fun SplashScreen(
    modifier: Modifier = Modifier
) {
    val isDark = VirtueLuxury.isDark

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VirtueLuxury.ForestNight)
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Signature Virtue Crest (evergreen medallion in Light Mode for crisp contrast)
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .then(
                        if (isDark) {
                            Modifier
                        } else {
                            Modifier
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF1A251F),
                                            Color(0xFF0E1512)
                                        )
                                    )
                                )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_virtue_crest_floating),
                    contentDescription = "Virtue Logo",
                    modifier = Modifier.size(if (isDark) 116.dp else 94.dp)
                )
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = "VIRTUE",
                color = VirtueLuxury.AlabasterText,
                fontFamily = VirtueLuxury.EditorialSerif,
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 9.5.sp
            )

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(1.dp)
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
                letterSpacing = 3.6.sp
            )
        }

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
        )
    }
}

@Preview(name = "Splash - Dark", showBackground = true, backgroundColor = 0xFF0C110F)
@Composable
fun SplashScreenPreview() {
    VirtueHabitTheme(darkTheme = true) {
        SplashScreen()
    }
}

@Preview(name = "Splash - Light", showBackground = true, backgroundColor = 0xFFF2EDE3)
@Composable
fun SplashScreenLightPreview() {
    VirtueHabitTheme(darkTheme = false) {
        SplashScreen()
    }
}
