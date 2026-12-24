package com.kryphralabs.virtue.habittracker.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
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
fun <T> SegmentedControl(
    items: List<T>,
    selectedItem: T,
    onItemSelected: (T) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier
) {
    val colors = LocalVirtueColors.current
    val containerShape = RoundedCornerShape(50)
    val itemShape = RoundedCornerShape(50)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(colors.card, containerShape)
            .border(BorderStroke(1.dp, colors.cardBorder), containerShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { item ->
            val isSelected = item == selectedItem
            val bgColor = if (isSelected) colors.primaryButton else colors.card.copy(alpha = 0f)
            val textColor = if (isSelected) colors.onPrimaryButton else colors.textMuted

            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(itemShape)
                    .background(bgColor, itemShape)
                    .clickable { onItemSelected(item) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelProvider(item),
                    fontFamily = CleanSansFontFamily,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                    color = textColor
                )
            }
        }
    }
}

@Preview(name = "SegmentedControl Light", showBackground = true)
@Preview(name = "SegmentedControl Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun SegmentedControlPreview() {
    val options = listOf("7D", "30D", "90D", "All")
    SegmentedControl(
        items = options,
        selectedItem = "7D",
        onItemSelected = {},
        labelProvider = { it }
    )
}
