package com.kryphralabs.virtue.habittracker.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors

/** Screen header. Place it inside a list that already has the 16dp screen padding. */
@Composable
fun AppBar(
    title: String,
    modifier: Modifier = Modifier,
    overline: String? = null,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (!overline.isNullOrEmpty()) Overline(overline)
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = LocalVirtueColors.current.textPrimary,
                modifier = Modifier.semantics { heading() }
            )
        }
        trailingAction?.invoke()
    }
}

@VirtuePreviews
@Composable
private fun AppBarPreview() = PreviewSurface { AppBar(overline = "RHYTHM & INSIGHTS", title = "Your History") }
