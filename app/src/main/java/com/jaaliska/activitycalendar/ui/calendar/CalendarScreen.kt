package com.jaaliska.activitycalendar.ui.calendar

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.RowScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jaaliska.activitycalendar.R
import com.jaaliska.activitycalendar.domain.usecase.SyncResult
import com.jaaliska.activitycalendar.ui.UI_DATE
import com.jaaliska.activitycalendar.ui.UI_MONTH
import com.jaaliska.activitycalendar.ui.components.FittedText
import com.jaaliska.activitycalendar.ui.components.wholeWordsStyle
import com.jaaliska.activitycalendar.ui.components.OnResume
import com.jaaliska.activitycalendar.ui.components.TextWithTrailing
import com.jaaliska.activitycalendar.ui.components.syncOutcomeMessage
import com.jaaliska.activitycalendar.ui.components.WhileResumed
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    state: CalendarUiState,
    anchor: YearMonth,
    onMonthSettled: (YearMonth) -> Unit,
    onDaySelected: (LocalDate) -> Unit,
    onTodayClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onImportClick: () -> Unit,
    onHealthConnectClick: () -> Unit,
    onDemoClick: () -> Unit,
    onDemoFailureShown: () -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onSyncResultShown: () -> Unit,
    onSyncBannerClose: () -> Unit,
    onScreenResumed: () -> Unit,
    keepTodayCurrent: suspend () -> Unit,
    modifier: Modifier = Modifier,
) {
    OnResume(onScreenResumed)
    WhileResumed(keepTodayCurrent)

    val content = state.content
    val refreshing = state.sync == CalendarSync.Running
    val syncResult = (state.sync as? CalendarSync.Finished)?.result

    val snackbarHostState = remember { SnackbarHostState() }
    val demoFailure = stringResource(R.string.demo_failed)
    LaunchedEffect(state.demoFailed) {
        if (state.demoFailed) {
            snackbarHostState.showSnackbar(demoFailure)
            onDemoFailureShown()
        }
    }
    val syncMessage = when (syncResult) {
        null -> null
        is SyncResult.Synced -> syncOutcomeMessage(syncResult.added, syncResult.removed)
        SyncResult.NotConnected -> stringResource(R.string.calendar_sync_not_connected)
        is SyncResult.Failed -> stringResource(R.string.health_connect_failed_status)
    }
    LaunchedEffect(syncResult) {
        if (syncMessage != null) {
            snackbarHostState.showSnackbar(syncMessage)
            onSyncResultShown()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { FittedText(text = stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings),
                            contentDescription = stringResource(R.string.action_settings),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val pullState = rememberPullToRefreshState()
        VibrateAtThreshold(pullState, refreshing)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pullToRefresh(
                    isRefreshing = refreshing,
                    state = pullState,
                    enabled = content !is CalendarContent.Loading && content != CalendarContent.NoData,
                    onRefresh = onRefresh,
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight),
            ) {
                if (state.syncStopped) {
                    SyncStoppedBanner(
                        onFixClick = onHealthConnectClick,
                        onClose = onSyncBannerClose,
                    )
                }

                when (content) {
                    is CalendarContent.Loading -> if (content.slow) ReadingLine()

                    // The month row is hidden, not disabled: there is no calendar to page yet.
                    CalendarContent.NoData -> NoDataState(
                        onImportClick = onImportClick,
                        onHealthConnectClick = onHealthConnectClick,
                        onDemoClick = onDemoClick,
                    )

                    is CalendarContent.Failed -> {
                        MonthRow(month = content.month)
                        LoadErrorState(onRetry = onRetry, modifier = Modifier.weight(1f))
                    }

                    is CalendarContent.Calendar -> MonthPager(
                        state = content,
                        anchor = anchor,
                        onMonthSettled = onMonthSettled,
                        onDaySelected = onDaySelected,
                        onTodayClick = onTodayClick,
                        onImportClick = onImportClick,
                    )
                }
            }
            PullToRefreshDefaults.Indicator(
                state = pullState,
                isRefreshing = refreshing,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

/** A short vibration when the pull has gone far enough that letting go will refresh. */
@Composable
private fun VibrateAtThreshold(state: PullToRefreshState, refreshing: Boolean) {
    val view = LocalView.current
    val isRefreshing by rememberUpdatedState(refreshing)
    LaunchedEffect(state) {
        snapshotFlow { state.distanceFraction >= 1f }
            .collect { reached ->
                if (reached && !isRefreshing) {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                }
            }
    }
}

/** The months, one page each, with the row that names and moves them. */
@Composable
private fun MonthPager(
    state: CalendarContent.Calendar,
    anchor: YearMonth,
    onMonthSettled: (YearMonth) -> Unit,
    onDaySelected: (LocalDate) -> Unit,
    onTodayClick: () -> Unit,
    onImportClick: () -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = ANCHOR_PAGE) { PAGE_COUNT }
    val scope = rememberCoroutineScope()
    val shownMonth by remember(anchor) {
        derivedStateOf { monthAt(pagerState.currentPage, anchor) }
    }
    var pickerShown by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(pagerState, anchor) {
        snapshotFlow { pagerState.settledPage }
            .collect { page -> onMonthSettled(monthAt(page, anchor)) }
    }

    MonthRow(
        month = shownMonth,
        reading = state.reading,
        onPrevious = { scope.launch { pagerState.animateScrollToPage(pagerState.targetPage - 1) } },
        onNext = { scope.launch { pagerState.animateScrollToPage(pagerState.targetPage + 1) } },
        onPickMonth = { pickerShown = true },
        onToday = {
            onTodayClick()
            val todayPage = pageOf(YearMonth.from(state.today), anchor)
            scope.launch { pagerState.animateScrollToPage(todayPage) }
        },
    )

    HorizontalPager(
        state = pagerState,
        verticalAlignment = Alignment.Top,
        beyondViewportPageCount = 1,
        modifier = Modifier.height(monthGridHeight()),
    ) { page ->
        MonthGrid(
            weeks = state.page(monthAt(page, anchor)).weeks,
            selectedDay = state.selectedDay,
            onDayClick = onDaySelected,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
    }

    state.page(shownMonth).historyStart?.let { HistoryStart(it, onImportClick) }

    DayPanel(
        selectedDay = state.selectedDay,
        activities = state.selectedDayActivities,
        recent = state.recent,
    )

    if (pickerShown) {
        MonthYearDialog(
            shown = shownMonth,
            onPick = { month ->
                pickerShown = false
                scope.launch { pagerState.scrollToPage(pageOf(month, anchor)) }
            },
            onDismiss = { pickerShown = false },
        )
    }
}

/** Month name with the controls that move the calendar through time. */
@Composable
private fun MonthRow(
    month: YearMonth,
    reading: Boolean = false,
    onPrevious: () -> Unit = {},
    onNext: () -> Unit = {},
    onPickMonth: () -> Unit = {},
    onToday: () -> Unit = {},
) {
    Column {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 4.dp, bottom = 4.dp),
        ) {
            val today = stringResource(R.string.calendar_today)
            val monthControls = @Composable { modifier: Modifier ->
                MonthControls(month, onPrevious, onNext, onPickMonth, modifier)
            }
            val todayButton = @Composable {
                TextButton(onClick = onToday) { Text(today) }
            }
            if (todayFitsBeside(month, today, maxWidth)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    monthControls(Modifier.weight(1f))
                    todayButton()
                }
            } else {
                Column(horizontalAlignment = Alignment.End) {
                    monthControls(Modifier.fillMaxWidth())
                    todayButton()
                }
            }
        }
        if (reading) {
            ReadingLine()
        }
    }
}

/** The thin progress line of a read that is taking long. */
@Composable
private fun ReadingLine() {
    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(2.dp))
}

/** The month between the arrows that step to the one before and after it. */
@Composable
private fun MonthControls(
    month: YearMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPickMonth: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrevious) {
            Icon(
                painter = painterResource(R.drawable.ic_chevron_left),
                contentDescription = stringResource(R.string.calendar_previous_month),
            )
        }
        TextButton(onClick = onPickMonth, modifier = Modifier.weight(1f, fill = false)) {
            MonthName(month)
        }
        IconButton(onClick = onNext) {
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = stringResource(R.string.calendar_next_month),
            )
        }
    }
}

/**
 * Whether `Today` leaves the month room for its longest word at full size. When it does not,
 * `Today` goes on a line of its own under the month.
 */
@Composable
private fun todayFitsBeside(month: YearMonth, today: String, width: Dp): Boolean {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val monthStyle = MaterialTheme.typography.titleMedium
    val todayStyle = MaterialTheme.typography.labelLarge
    return remember(month.year, today, width, measurer, density, monthStyle, todayStyle) {
        val longestWord = Month.entries
            .flatMap { YearMonth.of(month.year, it).format(UI_MONTH).split(' ') }
            .maxOf { measurer.measure(it, monthStyle).size.width }
        val todayWidth = measurer.measure(today, todayStyle).size.width
        val needed = with(density) {
            longestWord.toDp() + todayWidth.toDp() + ARROW_BUTTON * 2 + TEXT_BUTTON_PADDING * 2
        }
        needed <= width
    }
}

/**
 * The month and year, as wide as the widest month of that year so neither the arrow next to it
 * nor the grid below moves as the months go by. Wraps onto a second line when the row has no
 * room for it, and gets smaller only when a single word would not fit.
 */
@Composable
private fun MonthName(month: YearMonth) {
    val measurer = rememberTextMeasurer()
    val names = remember(month.year) {
        Month.entries.map { YearMonth.of(month.year, it).format(UI_MONTH) }
    }
    BoxWithConstraints(contentAlignment = Alignment.Center) {
        val style = wholeWordsStyle(
            words = names.flatMap { it.split(' ') },
            style = MaterialTheme.typography.titleMedium,
            maxWidth = constraints.maxWidth,
        )
        val widest = remember(names, style, measurer) {
            names.maxBy { measurer.measure(it, style).size.width }
        }
        Text(
            text = widest,
            style = style,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .alpha(0f)
                .clearAndSetSemantics {},
        )
        Text(
            text = month.format(UI_MONTH),
            style = style,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Above the month while Health Connect has stopped filling it: what happened, and where to fix it.
 * Swiping it away to either side calls [onClose].
 */
@Composable
private fun SyncStoppedBanner(onFixClick: () -> Unit, onClose: () -> Unit) {
    val closeLabel = stringResource(R.string.action_close)
    SwipeToDismissBox(
        state = rememberSwipeToDismissBoxState(positionalThreshold = { width -> width / 2 }),
        backgroundContent = {},
        onDismiss = { onClose() },
    ) {
        Banner(
            icon = R.drawable.ic_sync_disabled,
            onClick = onFixClick,
            // A screen reader cannot swipe the banner, so it gets the same as an action.
            modifier = Modifier.semantics {
                customActions = listOf(
                    CustomAccessibilityAction(closeLabel) {
                        onClose()
                        true
                    },
                )
            },
        ) {
            TextWithTrailing(
                modifier = Modifier.weight(1f),
                text = {
                    Text(
                        text = stringResource(R.string.calendar_sync_banner),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                },
                trailing = {
                    Text(
                        text = stringResource(R.string.calendar_sync_banner_action),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
            )
        }
    }
}

/** Under a month earlier than anything stored: what the history is, and how to extend it. */
@Composable
private fun HistoryStart(start: LocalDate, onImportClick: () -> Unit) {
    Banner(icon = R.drawable.ic_schedule, onClick = onImportClick) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.calendar_history_start, start.format(UI_DATE)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = stringResource(R.string.calendar_add_older_history),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/** The plaque the calendar says things with: an icon, the message and a way to act on it. */
@Composable
private fun Banner(
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(BANNER_SHAPE)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        content()
    }
}

private val BANNER_SHAPE = RoundedCornerShape(12.dp)

private val ARROW_BUTTON = 48.dp
private val TEXT_BUTTON_PADDING = 24.dp
