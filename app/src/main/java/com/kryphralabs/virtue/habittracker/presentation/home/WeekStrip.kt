package com.kryphralabs.virtue.habittracker.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kryphralabs.virtue.habittracker.presentation.theme.LocalVirtueColors
import com.kryphralabs.virtue.habittracker.presentation.theme.glass
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.time.temporal.WeekFields
import java.util.Locale

private const val WEEKS_BACK = 52

/** Seven days at a time. Swipe back for earlier weeks; days after [today] cannot be chosen. */
@Composable
fun WeekStrip(
    selectedDate: LocalDate,
    today: LocalDate,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = Locale.getDefault()
    val firstDay = remember(locale) { TemporalAdjusters.previousOrSame(WeekFields.of(locale).firstDayOfWeek) }
    val thisWeek = today.with(firstDay)
    val weeksAgo = ChronoUnit.WEEKS.between(selectedDate.with(firstDay), thisWeek).toInt().coerceIn(0, WEEKS_BACK)
    val pagerState = rememberPagerState(initialPage = WEEKS_BACK - weeksAgo) { WEEKS_BACK + 1 }

    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxWidth().glass(RoundedCornerShape(20.dp))
    ) { page ->
        val start = thisWeek.minusWeeks((WEEKS_BACK - page).toLong())
        Row(Modifier.fillMaxWidth().padding(6.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            repeat(7) { offset ->
                val date = start.plusDays(offset.toLong())
                DayCell(
                    date = date,
                    selected = date == selectedDate,
                    enabled = !date.isAfter(today),
                    locale = locale,
                    onClick = { onSelect(date) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    selected: Boolean,
    enabled: Boolean,
    locale: Locale,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalVirtueColors.current
    val shape = RoundedCornerShape(14.dp)
    val content = if (selected) colors.onPrimaryButton else colors.textPrimary
    val fullDate = remember(date, locale) { date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", locale)) }
    Column(
        modifier = modifier
            .clip(shape)
            .then(if (selected) Modifier.background(colors.primaryButton) else Modifier)
            .selectable(selected = selected, enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = fullDate }
            .defaultMinSize(minHeight = 48.dp)
            .alpha(if (enabled) 1f else 0.4f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            color = content,
            modifier = Modifier.clearAndSetSemantics { }
        )
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = content,
            modifier = Modifier.clearAndSetSemantics { }
        )
    }
}
