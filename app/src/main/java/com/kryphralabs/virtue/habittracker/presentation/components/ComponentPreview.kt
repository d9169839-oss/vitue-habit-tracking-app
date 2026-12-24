package com.kryphralabs.virtue.habittracker.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.presentation.theme.VirtueHabitTheme
import com.kryphralabs.virtue.habittracker.presentation.theme.virtueCanvasBackground

/** Light, dark and 130% font previews. */
@Preview(name = "Light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Large font", fontScale = 1.3f, uiMode = Configuration.UI_MODE_NIGHT_NO)
annotation class VirtuePreviews

/** Theme and canvas around a component preview. */
@Composable
internal fun PreviewSurface(content: @Composable () -> Unit) {
    VirtueHabitTheme {
        Box(Modifier.virtueCanvasBackground().padding(16.dp)) { content() }
    }
}
