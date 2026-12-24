package com.kryphralabs.virtue.habittracker.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kryphralabs.virtue.habittracker.presentation.theme.CleanSansFontFamily
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.glass

@Composable
fun FilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalVirtueColors.current
    val surface = if (selected) {
        Modifier.clip(CircleShape).background(colors.primaryButton)
    } else {
        Modifier.glass(CircleShape, shadow = false)
    }
    Box(
        modifier = modifier
            .then(surface)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 18.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = CleanSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            maxLines = 1,
            color = if (selected) colors.onPrimaryButton else colors.textPrimary
        )
    }
}

@VirtuePreviews
@Composable
private fun FilterChipPreview() = PreviewSurface {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(text = "All", selected = true, onClick = {})
        FilterChip(text = "Fitness", selected = false, onClick = {})
    }
}
