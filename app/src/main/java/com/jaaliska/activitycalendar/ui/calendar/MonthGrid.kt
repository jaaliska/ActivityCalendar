package com.jaaliska.activitycalendar.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jaaliska.activitycalendar.R
import com.jaaliska.activitycalendar.domain.calendar.WEEKS_IN_GRID
import com.jaaliska.activitycalendar.ui.components.FittedText
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/** The six-week grid of a month: weekday row on top, a cell per day below. */
@Composable
fun MonthGrid(
    weeks: List<List<CalendarDay>>,
    selectedDay: LocalDate?,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cellHeight = cellHeight()
    val weekdayRowHeight = weekdayRowHeight()
    val moreWidth = smallestMoreActivitiesWidth()
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val cellWidth = (maxWidth - CELL_GAP * (DAYS_IN_WEEK - 1)) / DAYS_IN_WEEK
        val marksWidth = cellWidth - CELL_PADDING_HORIZONTAL * 2
        val twoIcons = STACKED_ICON * 2 + MARK_GAP
        val iconRoom = IconRoom(
            alone = if (twoIcons <= marksWidth) 2 else 1,
            besideMore = if (twoIcons + MARK_GAP + moreWidth <= marksWidth) 2 else 1,
        )
        Column(verticalArrangement = Arrangement.spacedBy(CELL_GAP)) {
            WeekdayRow(height = weekdayRowHeight)
            weeks.forEach { week ->
                Row(horizontalArrangement = Arrangement.spacedBy(CELL_GAP)) {
                    week.forEach { day ->
                        DayCell(
                            day = day,
                            selected = day.date == selectedDay,
                            iconRoom = iconRoom,
                            onClick = { onDayClick(day.date) },
                            modifier = Modifier
                                .weight(1f)
                                .height(cellHeight),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekdayRow(height: Dp) {
    Row(
        modifier = Modifier
            .height(height)
            .padding(bottom = WEEKDAY_ROW_GAP),
        horizontalArrangement = Arrangement.spacedBy(CELL_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DayOfWeek.entries.forEach { day ->
            FittedText(
                text = day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DayCell(
    day: CalendarDay,
    selected: Boolean,
    iconRoom: IconRoom,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val outline = MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier
            .alpha(if (day.inMonth) 1f else ADJACENT_MONTH_ALPHA)
            .clip(CELL_SHAPE)
            .background(cellColor(day, selected))
            .then(if (day.isToday) Modifier.border(2.dp, outline, CELL_SHAPE) else Modifier)
            .clickable(onClick = onClick)
            .padding(
                top = CELL_PADDING_TOP,
                start = CELL_PADDING_HORIZONTAL,
                end = CELL_PADDING_HORIZONTAL,
                bottom = CELL_PADDING_BOTTOM,
            ),
    ) {
        Text(
            text = day.date.dayOfMonth.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ActivityMarks(
            day = day,
            iconRoom = iconRoom,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = MARKS_BOTTOM),
        )
    }
}

@Composable
private fun cellColor(day: CalendarDay, selected: Boolean): Color = when {
    selected -> MaterialTheme.colorScheme.secondaryContainer
    day.hasActivity -> MaterialTheme.colorScheme.surfaceContainerHighest
    else -> MaterialTheme.colorScheme.surfaceContainerLow
}

/**
 * How many icons a day cell has room for.
 *
 * @property alone icons that fit when nothing else is beside them
 * @property besideMore icons that fit next to a `+N` at its smallest size
 */
private data class IconRoom(val alone: Int, val besideMore: Int)

/** The day's activities as icons side by side, those that do not fit counted as `+N`. */
@Composable
private fun ActivityMarks(day: CalendarDay, iconRoom: IconRoom, modifier: Modifier = Modifier) {
    val types = day.types
    if (types.isEmpty()) return

    val shown = if (types.size <= iconRoom.alone) types else types.take(iconRoom.besideMore)
    val hidden = types.size - shown.size
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MARK_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        shown.forEach { type ->
            ActivityIcon(type = type, size = if (types.size == 1) SINGLE_ICON else STACKED_ICON)
        }
        if (hidden > 0) {
            FittedText(
                text = stringResource(R.string.calendar_more_activities, hidden),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minFontSize = MIN_MORE_FONT_SIZE,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

/** A day cell: its usual height, or taller when the day number has grown with the font. */
@Composable
private fun cellHeight(): Dp {
    val number = with(LocalDensity.current) {
        MaterialTheme.typography.labelSmall.lineHeight.toDp()
    }
    val content = CELL_PADDING_TOP + number + SINGLE_ICON + MARKS_BOTTOM + CELL_PADDING_BOTTOM
    return maxOf(CELL_HEIGHT, content)
}

@Composable
private fun weekdayRowHeight(): Dp {
    val label = with(LocalDensity.current) {
        MaterialTheme.typography.labelSmall.lineHeight.toDp()
    }
    return maxOf(WEEKDAY_ROW_HEIGHT, label + WEEKDAY_ROW_GAP)
}

/** How wide `+N` is at the smallest size it shrinks to, with the widest single-digit N. */
@Composable
private fun smallestMoreActivitiesWidth(): Dp {
    val measurer = rememberTextMeasurer()
    val text = stringResource(R.string.calendar_more_activities, WIDEST_DIGIT)
    val style = MaterialTheme.typography.labelSmall.copy(fontSize = MIN_MORE_FONT_SIZE)
    val width = remember(text, style, measurer) { measurer.measure(text, style).size.width }
    return with(LocalDensity.current) { width.toDp() }
}

/** What the grid takes on screen, six rows whatever the month, so nothing under it moves. */
@Composable
fun monthGridHeight(): Dp = weekdayRowHeight() + cellHeight() * WEEKS_IN_GRID +
    CELL_GAP * WEEKS_IN_GRID

private val CELL_HEIGHT = 56.dp
private val CELL_GAP = 1.dp
private val CELL_PADDING_TOP = 3.dp
private val CELL_PADDING_BOTTOM = 2.dp
private val CELL_PADDING_HORIZONTAL = 4.dp
private val MARKS_BOTTOM = 2.dp
private val MARK_GAP = 1.dp
private val WEEKDAY_ROW_HEIGHT = 18.dp
private val WEEKDAY_ROW_GAP = 2.dp
private val CELL_SHAPE = RoundedCornerShape(8.dp)
private val SINGLE_ICON = 18.dp
private val STACKED_ICON = 16.dp
private val MIN_MORE_FONT_SIZE = 6.sp
private const val DAYS_IN_WEEK = 7
private const val WIDEST_DIGIT = 8
private const val ADJACENT_MONTH_ALPHA = 0.45f
