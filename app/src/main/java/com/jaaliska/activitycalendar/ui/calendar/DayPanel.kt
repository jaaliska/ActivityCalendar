package com.jaaliska.activitycalendar.ui.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jaaliska.activitycalendar.R
import com.jaaliska.activitycalendar.domain.Activity
import com.jaaliska.activitycalendar.domain.ActivityType
import com.jaaliska.activitycalendar.domain.usecase.PeriodSummary
import com.jaaliska.activitycalendar.domain.usecase.TypeTotals
import com.jaaliska.activitycalendar.ui.UI_DAY
import com.jaaliska.activitycalendar.ui.UI_TIME
import java.time.LocalDate

/**
 * The area under the grid: the day that was picked, or the last seven days while none is.
 *
 * @param recent the last seven days, null while they have not been read
 * @param activities what the picked day holds, empty when it holds nothing
 * @param scrollable false when the screen around the panel scrolls; two scrolling areas one
 * inside the other are not allowed
 */
@Composable
fun DayPanel(
    selectedDay: LocalDate?,
    activities: List<Activity>,
    recent: PeriodSummary?,
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
) {
    if (selectedDay == null && recent == null) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(top = 10.dp),
    ) {
        PanelHeading(selectedDay = selectedDay, activities = activities, recent = recent)

        AnimatedContent(
            targetState = selectedDay != null,
            transitionSpec = {
                (fadeIn(tween(TRANSITION_MILLIS)) + slideInVertically { it / SLIDE_FRACTION })
                    .togetherWith(
                        fadeOut(tween(TRANSITION_MILLIS)) +
                            slideOutVertically { -it / SLIDE_FRACTION },
                    )
            },
            label = "panel",
        ) { dayPicked ->
            val bodyScroll = rememberScrollState()
            Column(
                modifier = if (scrollable) Modifier.verticalScroll(bodyScroll) else Modifier,
            ) {
                if (dayPicked) DayBody(activities) else recent?.let { RecentBody(it) }
            }
        }
    }
}

@Composable
private fun PanelHeading(
    selectedDay: LocalDate?,
    activities: List<Activity>,
    recent: PeriodSummary?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = HEADING_HEIGHT)
            .padding(bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = selectedDay?.format(UI_DAY) ?: stringResource(R.string.panel_recent_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        val caption = if (selectedDay == null) {
            recent?.let { periodText(it.from, it.to) }
        } else {
            pluralStringResource(
                R.plurals.panel_day_activities,
                activities.size,
                activities.size,
            )
        }
        caption?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RecentBody(recent: PeriodSummary) {
    if (recent.isEmpty) {
        EmptyBody(stringResource(R.string.panel_nothing_recent))
        return
    }
    val rows = recent.byType.map { totals ->
        TotalsTexts(
            type = totals.type,
            name = typeCountText(totals.type, totals.count),
            distance = totals.distance()?.let { distanceText(it) },
            time = durationText(totals.duration),
        )
    }
    val titles = ColumnTitles(
        activity = stringResource(R.string.panel_column_activity).uppercase(),
        distance = stringResource(R.string.panel_column_distance).uppercase(),
        time = stringResource(R.string.panel_column_time).uppercase(),
    )
    BoxWithConstraints {
        val widths = tableWidths(rows, titles, maxWidth)
        if (widths != null) {
            TotalsTable(rows, titles, widths)
        } else {
            Column {
                rows.forEach { row ->
                    TwoLineRow(
                        type = row.type,
                        title = row.name,
                        meta = listOfNotNull(row.distance, row.time)
                            .joinToString(META_SEPARATOR),
                    )
                }
            }
        }
    }
}

/** One line of the last seven days, as the panel writes it. */
private data class TotalsTexts(
    val type: ActivityType,
    val name: String,
    val distance: String?,
    val time: String,
)

private data class ColumnTitles(val activity: String, val distance: String, val time: String)

/**
 * How wide the number columns are. A header wider than its numbers reaches left over the empty
 * space above the activity names, so [distanceHeader] can be wider than [distance].
 */
private data class TableWidths(val distance: Dp, val distanceHeader: Dp, val time: Dp)

/**
 * Sizes the number columns to what they hold, or returns null when the table cannot fit [width]
 * without breaking a word: then each type gets its numbers on a line of their own.
 */
@Composable
private fun tableWidths(rows: List<TotalsTexts>, titles: ColumnTitles, width: Dp): TableWidths? {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val headerStyle = headerStyle()
    val nameStyle = nameStyle()
    val numberStyle = numberStyle()
    return remember(rows, titles, width, measurer, density, headerStyle, nameStyle, numberStyle) {
        fun widthOf(text: String, style: TextStyle): Dp =
            with(density) { measurer.measure(text, style).size.width.toDp() } + MEASURE_SLACK

        val distance = rows.mapNotNull { it.distance }.maxOfOrNull { widthOf(it, numberStyle) }
            ?: 0.dp
        val distanceHeader = maxOf(distance, widthOf(titles.distance, headerStyle))
        val time = maxOf(
            widthOf(titles.time, headerStyle),
            rows.maxOf { widthOf(it.time, numberStyle) },
        )
        val longestWord = rows
            .flatMap { it.name.split(' ') }
            .maxOf { widthOf(it, nameStyle) }
        val numbers = COLUMN_GAP + distance + COLUMN_GAP + time
        val rowsFit = ICON_BOX + ICON_GAP + longestWord + numbers <= width
        val headerFits = widthOf(titles.activity, headerStyle) + COLUMN_GAP + distanceHeader +
            COLUMN_GAP + time <= width
        if (rowsFit && headerFits) TableWidths(distance, distanceHeader, time) else null
    }
}

@Composable
private fun TotalsTable(rows: List<TotalsTexts>, titles: ColumnTitles, widths: TableWidths) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HeaderCell(text = titles.activity, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(COLUMN_GAP))
            HeaderCell(
                text = titles.distance,
                modifier = Modifier.width(widths.distanceHeader),
                align = TextAlign.End,
            )
            Spacer(Modifier.width(COLUMN_GAP))
            HeaderCell(
                text = titles.time,
                modifier = Modifier.width(widths.time),
                align = TextAlign.End,
            )
        }
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
        )
        rows.forEach { TotalsRow(it, widths) }
    }
}

@Composable
private fun HeaderCell(text: String, modifier: Modifier = Modifier, align: TextAlign? = null) {
    Text(
        text = text,
        style = headerStyle(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = align,
        modifier = modifier,
    )
}

@Composable
private fun TotalsRow(row: TotalsTexts, widths: TableWidths) {
    Row(
        modifier = Modifier.heightIn(min = TOTALS_ROW_HEIGHT),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowIcon(row.type)
        Spacer(Modifier.width(ICON_GAP))
        Text(
            text = row.name,
            style = nameStyle(),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(COLUMN_GAP))
        NumberCell(text = row.distance, modifier = Modifier.width(widths.distance))
        Spacer(Modifier.width(COLUMN_GAP))
        NumberCell(text = row.time, modifier = Modifier.width(widths.time))
    }
}

@Composable
private fun NumberCell(text: String?, modifier: Modifier = Modifier) {
    Text(
        text = text.orEmpty(),
        style = numberStyle(),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.End,
        modifier = modifier,
    )
}

@Composable
private fun RowIcon(type: ActivityType) {
    Box(modifier = Modifier.width(ICON_BOX), contentAlignment = Alignment.Center) {
        ActivityIcon(type = type, size = ROW_ICON)
    }
}

@Composable
private fun DayBody(activities: List<Activity>) {
    activities.forEach { activity ->
        TwoLineRow(
            type = activity.type,
            title = activity.title?.takeIf { it.isNotBlank() }
                ?: stringResource(activity.type.labelRes()),
            meta = activity.meta(),
        )
    }
}

/** An activity or a type: its icon, a name, and its numbers on the line below. */
@Composable
private fun TwoLineRow(type: ActivityType, title: String, meta: String) {
    Row(
        modifier = Modifier.padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowIcon(type)
        Spacer(Modifier.width(ACTIVITY_ICON_GAP))
        Column {
            Text(
                text = title,
                style = nameStyle(),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = meta,
                style = numberStyle(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun headerStyle(): TextStyle =
    MaterialTheme.typography.labelSmall.copy(letterSpacing = HEADER_TRACKING)

@Composable
private fun nameStyle(): TextStyle = MaterialTheme.typography.titleSmall

@Composable
private fun numberStyle(): TextStyle =
    MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TABULAR_FIGURES)

@Composable
private fun Activity.meta(): String = listOfNotNull(
    startTimeLocal.format(UI_TIME),
    durationText(duration),
    distance()?.let { distanceText(it) },
).joinToString(META_SEPARATOR)

private fun Activity.distance(): Double? = distanceMeters?.takeIf { type.showsDistance }

private fun TypeTotals.distance(): Double? = distanceMeters?.takeIf { type.showsDistance }

@Composable
private fun EmptyBody(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 14.dp),
    )
}

private const val META_SEPARATOR = " · "
private const val TABULAR_FIGURES = "tnum"
private const val TRANSITION_MILLIS = 200
private const val SLIDE_FRACTION = 8
private val HEADER_TRACKING = 1.sp
private val HEADING_HEIGHT = 22.dp
private val TOTALS_ROW_HEIGHT = 44.dp
private val MEASURE_SLACK = 1.dp
private val COLUMN_GAP = 16.dp
private val ICON_BOX = 20.dp
private val ICON_GAP = 10.dp
private val ACTIVITY_ICON_GAP = 12.dp
private val ROW_ICON = 18.dp
