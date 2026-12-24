package com.kryphralabs.virtue.habittracker.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kryphralabs.virtue.habittracker.presentation.theme.CleanSansFontFamily
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.glass

/** @param nested use inside a card: a flat track fill replaces the glass container. */
@Composable
fun <T> SegmentedControl(
    items: List<T>,
    selectedItem: T,
    onItemSelected: (T) -> Unit,
    labelProvider: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    nested: Boolean = false
) {
    val colors = LocalVirtueColors.current
    val container = RoundedCornerShape(26.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (nested) Modifier.clip(container).background(colors.track) else Modifier.glass(container)
            )
            .padding(horizontal = 4.dp)
            .selectableGroup()
    ) {
        items.forEach { item ->
            val isSelected = item == selectedItem
            // The touch target is 48dp tall; the visible pill is inset inside it.
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .selectable(selected = isSelected, role = Role.RadioButton) { onItemSelected(item) }
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .then(if (isSelected) Modifier.background(colors.primaryButton) else Modifier)
                        .defaultMinSize(minHeight = 40.dp)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelProvider(item),
                        fontFamily = CleanSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (isSelected) colors.onPrimaryButton else colors.textPrimary
                    )
                }
            }
        }
    }
}

@VirtuePreviews
@Composable
private fun SegmentedControlPreview() = PreviewSurface {
    SegmentedControl(
        items = listOf("7D", "30D", "90D", "All"),
        selectedItem = "7D",
        onItemSelected = {},
        labelProvider = { it }
    )
}
