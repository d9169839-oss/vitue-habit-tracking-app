package com.virtue.habittracker.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.virtue.habittracker.presentation.splash.SplashScreen
import com.virtue.habittracker.presentation.theme.VirtueLuxury

/** Branded startup surface shown until session & initial local snapshot are ready. */
@Composable
fun VitueSplashScreen(
    modifier: Modifier = Modifier,
    showSpinnerAfterDelay: Boolean = true
) {
    SplashScreen(
        modifier = modifier,
        showSpinnerAfterDelay = showSpinnerAfterDelay
    )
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
