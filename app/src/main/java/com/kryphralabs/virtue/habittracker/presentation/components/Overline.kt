package com.kryphralabs.virtue.habittracker.presentation.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kryphralabs.virtue.habittracker.presentation.theme.CleanSansFontFamily
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors

/** Small letter-spaced caption used above titles and list groups. Text is shown as given. */
@Composable
fun Overline(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalVirtueColors.current.accent
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontFamily = CleanSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 1.6.sp
    )
}
