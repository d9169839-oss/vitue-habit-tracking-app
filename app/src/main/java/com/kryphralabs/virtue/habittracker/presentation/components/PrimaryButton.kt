package com.kryphralabs.virtue.habittracker.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = LocalVirtueColors.current
    val pillShape = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(pillShape)
            .background(if (enabled) colors.primaryButton else colors.primaryButton.copy(alpha = 0.5f), pillShape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = CleanSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = colors.onPrimaryButton
        )
    }
}

@Preview(name = "PrimaryButton Light", showBackground = true)
@Preview(name = "PrimaryButton Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun PrimaryButtonPreview() {
    PrimaryButton(
        text = "Start Session",
        onClick = {},
        modifier = Modifier.fillMaxWidth()
    )
}
