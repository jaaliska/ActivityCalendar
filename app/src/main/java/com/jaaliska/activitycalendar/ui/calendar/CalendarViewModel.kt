package com.jaaliska.activitycalendar.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaaliska.activitycalendar.domain.Activity
import com.jaaliska.activitycalendar.domain.ActivityRepository
import com.jaaliska.activitycalendar.domain.healthconnect.ConnectionStatus
import com.jaaliska.activitycalendar.domain.healthconnect.HealthConnectSyncState
import com.jaaliska.activitycalendar.domain.usecase.CalendarWindow
import com.jaaliska.activitycalendar.domain.usecase.DayActivities
import com.jaaliska.activitycalendar.domain.usecase.GetHealthConnectStatus
import com.jaaliska.activitycalendar.domain.usecase.LoadDemoData
import com.jaaliska.activitycalendar.domain.usecase.MonthActivities
import com.jaaliska.activitycalendar.domain.usecase.ObserveCalendarMonths
import com.jaaliska.activitycalendar.domain.usecase.ObserveRecentSummary
import com.jaaliska.activitycalendar.domain.usecase.PeriodSummary
import com.jaaliska.activitycalendar.domain.usecase.SyncHealthConnect
import com.jaaliska.activitycalendar.domain.usecase.SyncResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZonedDateTime

/**
 * Reads the months the calendar pages through. Which month is on screen belongs to the pager;
 * this only answers what is in the three months around it.
 */
class CalendarViewModel(
    private val observeCalendarMonths: ObserveCalendarMonths,
    private val observeRecentSummary: ObserveRecentSummary,
    private val repository: ActivityRepository,
    private val getHealthConnectStatus: GetHealthConnectStatus,
    private val loadDemoData: LoadDemoData,
    private val syncHealthConnect: SyncHealthConnect,
    private val syncState: HealthConnectSyncState,
    private val clock: Clock = DeviceClock,
) : ViewModel() {

    /** The month the calendar opens on; the pager counts its pages from it. */
    val anchor: YearMonth = YearMonth.now(clock)

    private val today = MutableStateFlow(LocalDate.now(clock))

    private val requests = MutableStateFlow(Request(anchor, attempt = 0))

    private val selectedDay = MutableStateFlow<LocalDate?>(null)

    private val notices = MutableStateFlow(Notices())

    val state: StateFlow<CalendarUiState> = combine(content(), notices, ::uiState)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = uiState(CalendarContent.Calendar(today.value), Notices()),
        )

    init {
        refreshSyncStatus()
    }

    /** Reads Health Connect now; does nothing while the previous call is still running. */
    fun sync() {
        if (notices.value.sync == CalendarSync.Running) return
        notices.update { it.copy(sync = CalendarSync.Running) }
        viewModelScope.launch {
            val result = coroutineScope {
                launch { delay(MIN_REFRESH_MILLIS) }
                syncHealthConnect()
            }
            notices.update { it.copy(sync = CalendarSync.Finished(result)) }
            if (result !is SyncResult.Failed) refreshSyncStatus()
        }
    }

    /** The screen has told the user how the synchronisation went. */
    fun syncResultShown() {
        notices.update {
            if (it.sync is CalendarSync.Finished) it.copy(sync = CalendarSync.Idle) else it
        }
    }

    /** Asks again whether synchronisation still works: permissions change outside the app. */
    fun refreshSyncStatus() {
        viewModelScope.launch {
            val stopped = getHealthConnectStatus() == ConnectionStatus.Stopped &&
                !syncState.stoppedNoticeClosed.first()
            notices.update { it.copy(syncStopped = stopped) }
        }
    }

    /** Hides the "sync stopped" banner until synchronisation has worked and stopped again. */
    fun closeSyncBanner() {
        viewModelScope.launch {
            syncState.recordStoppedNoticeClosed()
            notices.update { it.copy(syncStopped = false) }
        }
    }

    /**
     * Keeps today current for as long as the caller runs it: reads the date at once and again
     * at every midnight. Never returns; the caller cancels it.
     */
    suspend fun keepTodayCurrent(): Nothing {
        while (true) {
            today.value = LocalDate.now(clock)
            delay(untilTomorrow())
        }
    }

    private fun untilTomorrow(): Long {
        val now = ZonedDateTime.now(clock)
        val tomorrow = now.toLocalDate().plusDays(1).atStartOfDay(now.zone)
        return Duration.between(now, tomorrow).toMillis()
    }

    /** Says which month the pager has settled on, so its neighbours are read as well. */
    fun showMonth(month: YearMonth) {
        requests.value = requests.value.copy(month = month)
    }

    /** Picks the day the panel describes; picking the day already picked shows the period again. */
    fun selectDay(date: LocalDate) {
        selectedDay.value = date.takeIf { it != selectedDay.value }
    }

    /** Drops the picked day, so the panel goes back to the last seven days. */
    fun clearDaySelection() {
        selectedDay.value = null
    }

    fun loadDemo() {
        viewModelScope.launch {
            runCatching { loadDemoData() }.onFailure {
                notices.update { it.copy(demoFailed = true) }
            }
        }
    }

    /** The screen has told the user that the sample activities did not load. */
    fun demoFailureShown() {
        notices.update { it.copy(demoFailed = false) }
    }

    /** Reads the months again after a failure, without restarting the app. */
    fun retry() {
        requests.value = requests.value.copy(attempt = requests.value.attempt + 1)
    }

    private fun content(): Flow<CalendarContent> = combine(
        reads().scan(CalendarContent.Calendar(today.value) as CalendarContent, ::merge),
        selections(),
        recentSummaries(),
        ::withPanel,
    )

    private fun uiState(content: CalendarContent, notices: Notices) = CalendarUiState(
        content = content,
        syncStopped = notices.syncStopped,
        sync = notices.sync,
        demoFailed = notices.demoFailed,
    )

    /**
     * Keeps the months already on screen while the next ones are being read: a paged-to month
     * would otherwise blink through an empty grid on every swipe.
     */
    private fun merge(previous: CalendarContent, read: Read): CalendarContent = when {
        read.answer != null -> read.answer
        previous is CalendarContent.Calendar -> previous.copy(reading = read.slow)
        else -> previous
    }

    private fun withPanel(
        content: CalendarContent,
        selection: Selection,
        recent: PeriodSummary?,
    ): CalendarContent =
        if (content is CalendarContent.Calendar) {
            content.copy(
                selectedDay = selection.day,
                selectedDayActivities = selection.activities,
                recent = recent,
            )
        } else {
            content
        }

    // The picked day is read on its own, not taken from the months on screen: it stays picked
    // however far the calendar is paged away from it.
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun selections(): Flow<Selection> = selectedDay.flatMapLatest { day ->
        if (day == null) {
            flowOf(Selection())
        } else {
            repository.observeRange(day, day.plusDays(1))
                .map { activities -> Selection(day, activities) }
                .catch { emit(Selection(day)) }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun recentSummaries(): Flow<PeriodSummary?> = combine(
        requests.map { it.attempt }.distinctUntilChanged(),
        today,
    ) { _, day -> day }
        .flatMapLatest { day ->
            observeRecentSummary(day)
                .map<PeriodSummary, PeriodSummary?> { summary -> summary }
                .onStart { emit(null) }
                .catch { emit(null) }
        }

    // A StateFlow already drops repeats, so paging back to a month that is already read
    // does not start the read again.
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun reads(): Flow<Read> = combine(requests, today, ::Pair)
        .flatMapLatest { (request, day) ->
            combine(
                stored(request.month, day)
                    .catch { emit(CalendarContent.Failed(request.month)) }
                    .onStart { emit(null) },
                slowReadTicker(),
            ) { answer, slow -> Read(answer, slow) }
        }

    private fun stored(month: YearMonth, today: LocalDate): Flow<CalendarContent?> =
        observeCalendarMonths(month).map { window ->
            if (window.historyStart == null) CalendarContent.NoData else window.calendar(today)
        }

    private fun CalendarWindow.calendar(today: LocalDate) = CalendarContent.Calendar(
        today = today,
        pages = months.associate { it.month to it.page(today) },
    )

    private fun MonthActivities.page(today: LocalDate) = MonthPage(
        month = month,
        weeks = weeks.map { week -> week.map { it.day(today) } },
        historyStart = historyStart,
    )

    private fun DayActivities.day(today: LocalDate) = CalendarDay(
        date = date,
        inMonth = inMonth,
        isToday = date == today,
        activities = activities,
    )

    // A local read takes milliseconds. The progress line exists for the read that does not.
    private fun slowReadTicker(): Flow<Boolean> = flow {
        emit(false)
        delay(SLOW_READ_MILLIS)
        emit(true)
    }

    /** What the state is being read for: a month to show, and which attempt at it this is. */
    private data class Request(val month: YearMonth, val attempt: Int)

    /** The picked day together with what it holds, so the panel never shows one without the other. */
    private data class Selection(
        val day: LocalDate? = null,
        val activities: List<Activity> = emptyList(),
    )

    /** One step of a read: the answer if it has arrived, and whether it is taking long. */
    private data class Read(val answer: CalendarContent?, val slow: Boolean)

    /** What the screen says besides the calendar itself. */
    private data class Notices(
        val syncStopped: Boolean = false,
        val sync: CalendarSync = CalendarSync.Idle,
        val demoFailed: Boolean = false,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val SLOW_READ_MILLIS = 200L
        const val MIN_REFRESH_MILLIS = 1_000L
    }
}
