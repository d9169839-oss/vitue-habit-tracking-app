package com.kryphralabs.virtue.habittracker.presentation.components

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.R
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.floatingGlass

enum class NavTab(@param:StringRes val label: Int, val icon: ImageVector) {
    HOME(R.string.tab_home, Icons.Outlined.Home),
    PROGRAMS(R.string.tab_programs, Icons.AutoMirrored.Outlined.Notes),
    HISTORY(R.string.tab_history, Icons.Outlined.Schedule),
    PROFILE(R.string.tab_profile, Icons.Outlined.Person)
}

private val NavBarHeight = 64.dp
private val NavBarMargin = 16.dp
private const val TAB_CHANGE_MILLIS = 180

/** Space from the bottom of the window to just above the floating bar, system navigation included. */
@Composable
fun floatingNavBarClearance(): Dp =
    NavBarHeight + NavBarMargin +
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

@Composable
fun FloatingNavBar(
    selectedTab: NavTab,
    onTabSelected: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalVirtueColors.current
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(start = NavBarMargin, end = NavBarMargin, bottom = NavBarMargin)
            .widthIn(max = 568.dp)
            .fillMaxWidth()
            .height(NavBarHeight)
            .floatingGlass(RoundedCornerShape(32.dp))
            .padding(horizontal = 8.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavTab.entries.forEach { tab ->
            val isSelected = tab == selectedTab
            val label = stringResource(tab.label)
            val pillColor by animateColorAsState(
                if (isSelected) colors.selected else colors.selected.copy(alpha = 0f),
                tween(TAB_CHANGE_MILLIS),
                label = "tabPill"
            )
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(pillColor)
                    .selectable(selected = isSelected, role = Role.Tab) { onTabSelected(tab) }
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .animateContentSize(tween(TAB_CHANGE_MILLIS))
                    .padding(horizontal = if (isSelected) 16.dp else 0.dp)
                    .then(if (isSelected) Modifier else Modifier.semantics { contentDescription = label }),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = null,
                    tint = if (isSelected) colors.accent else colors.textMuted,
                    modifier = Modifier.size(24.dp)
                )
                if (isSelected) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        color = colors.accent
                    )
                }
            }
        }
    }
}

@VirtuePreviews
@Composable
private fun FloatingNavBarPreview() = PreviewSurface { FloatingNavBar(selectedTab = NavTab.HOME, onTabSelected = {}) }
