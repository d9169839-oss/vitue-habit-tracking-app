package com.kryphralabs.virtue.habittracker.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.presentation.theme.CleanSansFontFamily
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors

/** Shortest streak worth showing. */
const val STREAK_BADGE_MIN = 3

/** @param compact shows "3d" instead of "3d streak", for rows with little room. */
@Composable
fun StreakBadge(streakDays: Int, modifier: Modifier = Modifier, compact: Boolean = false) {
    if (streakDays < STREAK_BADGE_MIN) return
    val colors = LocalVirtueColors.current
    Text(
        text = stringResource(if (compact) R.string.streak_short else R.string.streak_full, streakDays),
        modifier = modifier
            .clip(CircleShape)
            .background(colors.selected)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        fontFamily = CleanSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        maxLines = 1,
        color = colors.accent
    )
}

@VirtuePreviews
@Composable
private fun StreakBadgePreview() = PreviewSurface { StreakBadge(streakDays = 5) }
