package com.kryphralabs.virtue.habittracker.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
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

@Composable
fun FilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalVirtueColors.current
    val pillShape = RoundedCornerShape(50)

    val bgColor = if (selected) colors.primaryButton else colors.card
    val textColor = if (selected) colors.onPrimaryButton else colors.textPrimary
    val borderModifier = if (selected) Modifier else Modifier.border(BorderStroke(1.dp, colors.cardBorder), pillShape)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(pillShape)
            .background(bgColor, pillShape)
            .then(borderModifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = CleanSansFontFamily,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.sp,
            color = textColor
        )
    }
}

@Preview(name = "FilterChip Light", showBackground = true)
@Preview(name = "FilterChip Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun FilterChipPreview() {
    FilterChip(
        text = "Fitness",
        selected = true,
        onClick = {}
    )
}
