package com.kryphralabs.virtue.habittracker.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kryphralabs.virtue.habittracker.presentation.theme.EditorialSerifFontFamily
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors

@Composable
fun AppBar(
    title: String,
    modifier: Modifier = Modifier,
    overline: String? = null,
    trailingAction: (@Composable () -> Unit)? = null
) {
    val colors = LocalVirtueColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (!overline.isNullOrEmpty()) {
                Text(
                    text = overline.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                    color = colors.accent
                )
            }
            Text(
                text = title,
                fontFamily = EditorialSerifFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 26.sp,
                color = colors.textPrimary
            )
        }

        if (trailingAction != null) {
            Box(
                modifier = Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp),
                contentAlignment = Alignment.Center
            ) {
                trailingAction()
            }
        }
    }
}

@Preview(name = "AppBar Light", showBackground = true)
@Preview(name = "AppBar Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun AppBarPreview() {
    AppBar(
        overline = "RHYTHM & INSIGHTS",
        title = "Your History"
    )
}
