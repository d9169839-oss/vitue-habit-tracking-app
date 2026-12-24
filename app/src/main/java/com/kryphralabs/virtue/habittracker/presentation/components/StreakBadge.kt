package com.kryphralabs.virtue.habittracker.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kryphralabs.virtue.habittracker.presentation.theme.CleanSansFontFamily
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors

const val STREAK_BADGE_MIN = 3

@Composable
fun StreakBadge(
    streakDays: Int,
    modifier: Modifier = Modifier,
    minStreak: Int = STREAK_BADGE_MIN
) {
    if (streakDays < minStreak) return

    val colors = LocalVirtueColors.current
    val pillShape = RoundedCornerShape(50)

    Row(
        modifier = modifier
            .clip(pillShape)
            .background(colors.accent.copy(alpha = 0.18f), pillShape)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${streakDays}d streak",
            fontFamily = CleanSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = colors.accent
        )
    }
}

@Preview(name = "StreakBadge Light", showBackground = true)
@Preview(name = "StreakBadge Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun StreakBadgePreview() {
    StreakBadge(streakDays = 5)
}
