package com.jaaliska.activitycalendar.ui.calendar

import com.jaaliska.activitycalendar.domain.Activity
import com.jaaliska.activitycalendar.domain.ActivityRepository
import com.jaaliska.activitycalendar.domain.ActivitySourceType
import com.jaaliska.activitycalendar.domain.ParsedActivities
import com.jaaliska.activitycalendar.domain.ActivityType
import com.jaaliska.activitycalendar.domain.healthconnect.FakeHealthConnectSource
import com.jaaliska.activitycalendar.domain.healthconnect.FakeHealthConnectSyncState
import com.jaaliska.activitycalendar.domain.usecase.GetHealthConnectStatus
import com.jaaliska.activitycalendar.domain.usecase.LoadDemoData
import com.jaaliska.activitycalendar.domain.usecase.ObserveCalendarMonths
import com.jaaliska.activitycalendar.domain.usecase.ObserveRecentSummary
import com.jaaliska.activitycalendar.domain.usecase.SyncHealthConnect
import com.jaaliska.activitycalendar.domain.usecase.SyncResult
import com.jaaliska.activitycalendar.domain.healthconnect.healthConnectActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.io.InputStream
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.util.TimeZone

class CalendarViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    // Sunday 23 August 2026, the day the mockups are drawn on.
    private val clock: Clock =
        Clock.fixed(LocalDate.of(2026, 8, 23).atStartOfDay(ZONE).toInstant(), ZONE)

    private val august = YearMonth.of(2026, 8)

    private val neverConnected = GetHealthConnectStatus(
        source = FakeHealthConnectSource(requiredPermissionsGranted = false),
        syncState = FakeHealthConnectSyncState(),
    )

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `an empty database asks for data instead of showing a calendar`() = runTest(dispatcher) {
        assertEquals(CalendarContent.NoData, stateOf(FakeRepository()))
    }

    @Test
    fun `until the database answers, neither a calendar nor the first run is shown`() =
        runTest(dispatcher) {
            val viewModel = viewModelOn(ChangingRepository(historyStart = emptyFlow()))
            assertEquals(CalendarContent.Loading(), viewModel.state.value.content)

            backgroundScope.launch { viewModel.state.collect {} }
            runCurrent()
            advanceUntilIdle()

            assertEquals(CalendarContent.Loading(slow = true), viewModel.state.value.content)
        }

    @Test
    fun `data removed while the screen is away is gone by the time it is back`() =
        runTest(dispatcher) {
            val historyStart = MutableStateFlow<LocalDate?>(HISTORY_START)
            val viewModel = viewModelOn(ChangingRepository(historyStart))
            val screen = launch { viewModel.state.collect {} }
            advanceUntilIdle()

            screen.cancel()
            advanceTimeBy(Duration.ofMinutes(1).toMillis())
            historyStart.value = null
            advanceUntilIdle()

            assertEquals(CalendarContent.NoData, viewModel.state.value.content)
        }

    @Test
    fun `a month lays its activities out over six weeks of days`() = runTest(dispatcher) {
        val repository = FakeRepository(
            activities = listOf(
                activity("2026-08-16T07:20:00", ActivityType.RUNNING),
                activity("2026-08-16T12:05:00", ActivityType.STRENGTH_TRAINING),
                activity("2026-07-30T18:00:00", ActivityType.BADMINTON),
            ),
            historyStart = HISTORY_START,
        )

        val page = calendar(repository).page(august)

        assertEquals(august, page.month)
        assertEquals(6, page.weeks.size)
        assertEquals(
            listOf(ActivityType.RUNNING, ActivityType.STRENGTH_TRAINING),
            page.dayAt(LocalDate.of(2026, 8, 16)).types,
        )
        assertTrue(page.dayAt(LocalDate.of(2026, 8, 17)).types.isEmpty())
    }

    @Test
    fun `a day of a neighbouring month keeps its own activities`() = runTest(dispatcher) {
        val repository = FakeRepository(
            activities = listOf(activity("2026-07-30T18:00:00", ActivityType.BADMINTON)),
            historyStart = HISTORY_START,
        )

        val july30 = calendar(repository).page(august).dayAt(LocalDate.of(2026, 7, 30))

        assertEquals(listOf(ActivityType.BADMINTON), july30.types)
        assertEquals(false, july30.inMonth)
    }

    @Test
    fun `today is marked, other days are not`() = runTest(dispatcher) {
        val page = calendar(FakeRepository(historyStart = HISTORY_START)).page(august)

        assertTrue(page.dayAt(LocalDate.of(2026, 8, 23)).isToday)
        assertEquals(1, page.weeks.flatten().count { it.isToday })
    }

    @Test
    fun `the months around the shown one are read too`() = runTest(dispatcher) {
        val state = calendar(FakeRepository(historyStart = HISTORY_START))

        assertEquals(
            setOf(YearMonth.of(2026, 7), august, YearMonth.of(2026, 9)),
            state.pages.keys,
        )
    }

    @Test
    fun `a month too far to have been read is drawn empty, not with a neighbour's data`() =
        runTest(dispatcher) {
            val repository = FakeRepository(
                activities = listOf(activity("2026-08-16T07:20:00", ActivityType.RUNNING)),
                historyStart = HISTORY_START,
            )

            val far = calendar(repository).page(YearMonth.of(2021, 3))

            assertEquals(YearMonth.of(2021, 3), far.month)
            assertEquals(6, far.weeks.size)
            assertTrue(far.weeks.flatten().all { it.types.isEmpty() })
        }

    @Test
    fun `paging to another month reads that month`() = runTest(dispatcher) {
        val repository = FakeRepository(
            activities = listOf(activity("2021-03-04T07:20:00", ActivityType.YOGA)),
            historyStart = LocalDate.of(2019, 1, 1),
        )
        val viewModel = viewModelOn(repository)
        backgroundScope.launch { viewModel.state.collect {} }
        runCurrent()
        advanceUntilIdle()

        viewModel.showMonth(YearMonth.of(2021, 3))
        advanceUntilIdle()

        val page = (viewModel.state.value.content as CalendarContent.Calendar).page(YearMonth.of(2021, 3))
        assertEquals(listOf(ActivityType.YOGA), page.dayAt(LocalDate.of(2021, 3, 4)).types)
    }

    @Test
    fun `a flurry of paging ends on the last month asked for`() = runTest(dispatcher) {
        val repository = FakeRepository(
            activities = listOf(activity("2021-03-04T07:20:00", ActivityType.YOGA)),
            historyStart = LocalDate.of(2019, 1, 1),
        )
        val viewModel = viewModelOn(repository)
        backgroundScope.launch { viewModel.state.collect {} }
        runCurrent()

        (1..12).forEach { viewModel.showMonth(august.minusMonths(it.toLong())) }
        viewModel.showMonth(YearMonth.of(2021, 3))
        advanceUntilIdle()

        val state = viewModel.state.value.content as CalendarContent.Calendar
        assertEquals(
            setOf(YearMonth.of(2021, 2), YearMonth.of(2021, 3), YearMonth.of(2021, 4)),
            state.pages.keys,
        )
    }

    @Test
    fun `a month inside the history says nothing about where it starts`() = runTest(dispatcher) {
        val state = calendar(FakeRepository(historyStart = HISTORY_START))

        assertNull(state.page(august).historyStart)
    }

    @Test
    fun `a month earlier than the history names the day it starts on`() = runTest(dispatcher) {
        val state = calendar(FakeRepository(historyStart = LocalDate.of(2026, 9, 1)))

        assertEquals(LocalDate.of(2026, 9, 1), state.page(august).historyStart)
    }

    @Test
    fun `a failed read reports itself and keeps naming the month`() = runTest(dispatcher) {
        assertEquals(CalendarContent.Failed(august), stateOf(FailingRepository()))
    }

    @Test
    fun `retry after a failure shows the calendar`() = runTest(dispatcher) {
        val viewModel = viewModelOn(
            FailingRepository(thenReturns = FakeRepository(historyStart = HISTORY_START)),
        )
        backgroundScope.launch { viewModel.state.collect {} }
        runCurrent()
        advanceUntilIdle()
        assertTrue(viewModel.state.value.content is CalendarContent.Failed)

        viewModel.retry()
        advanceUntilIdle()

        assertTrue(viewModel.state.value.content is CalendarContent.Calendar)
    }

    @Test
    fun `picking a day shows it, picking it again shows the period back`() = runTest(dispatcher) {
        val viewModel = running(FakeRepository(historyStart = HISTORY_START))
        val august16 = LocalDate.of(2026, 8, 16)

        viewModel.selectDay(august16)
        advanceUntilIdle()
        assertEquals(august16, calendarOf(viewModel).selectedDay)

        viewModel.selectDay(august16)
        advanceUntilIdle()
        assertNull(calendarOf(viewModel).selectedDay)
    }

    @Test
    fun `the picked day stays picked however far the calendar is paged away`() =
        runTest(dispatcher) {
            val repository = FakeRepository(
                activities = listOf(activity("2026-08-16T07:20:00", ActivityType.RUNNING)),
                historyStart = HISTORY_START,
            )
            val viewModel = running(repository)

            viewModel.selectDay(LocalDate.of(2026, 8, 16))
            viewModel.showMonth(YearMonth.of(2027, 3))
            advanceUntilIdle()

            val state = calendarOf(viewModel)
            assertEquals(LocalDate.of(2026, 8, 16), state.selectedDay)
            assertEquals(
                listOf(ActivityType.RUNNING),
                state.selectedDayActivities.map { it.type },
            )
        }

    @Test
    fun `the picked day carries its activities, earliest first`() = runTest(dispatcher) {
        val repository = FakeRepository(
            activities = listOf(
                activity("2026-08-16T12:05:00", ActivityType.STRENGTH_TRAINING),
                activity("2026-08-16T07:20:00", ActivityType.RUNNING),
            ),
            historyStart = HISTORY_START,
        )
        val viewModel = running(repository)

        viewModel.selectDay(LocalDate.of(2026, 8, 16))
        advanceUntilIdle()

        assertEquals(
            listOf(ActivityType.RUNNING, ActivityType.STRENGTH_TRAINING),
            calendarOf(viewModel).selectedDayActivities.map { it.type },
        )
    }

    @Test
    fun `a picked day of a neighbouring month carries its activities too`() = runTest(dispatcher) {
        val repository = FakeRepository(
            activities = listOf(activity("2026-09-05T18:00:00", ActivityType.BADMINTON)),
            historyStart = HISTORY_START,
        )
        val viewModel = running(repository)

        viewModel.selectDay(LocalDate.of(2026, 9, 5))
        advanceUntilIdle()

        assertEquals(
            listOf(ActivityType.BADMINTON),
            calendarOf(viewModel).selectedDayActivities.map { it.type },
        )
    }

    @Test
    fun `the panel adds up the seven days ending today`() = runTest(dispatcher) {
        val repository = FakeRepository(
            activities = listOf(
                activity("2026-08-23T07:20:00", ActivityType.RUNNING),
                activity("2026-08-17T07:20:00", ActivityType.RUNNING),
                // One day before the period starts.
                activity("2026-08-16T07:20:00", ActivityType.YOGA),
            ),
            historyStart = HISTORY_START,
        )

        val recent = calendarOf(running(repository)).recent!!

        assertEquals(LocalDate.of(2026, 8, 17), recent.from)
        assertEquals(LocalDate.of(2026, 8, 23), recent.to)
        assertEquals(listOf(ActivityType.RUNNING), recent.byType.map { it.type })
        assertEquals(2, recent.byType.single().count)
    }

    @Test
    fun `at midnight the outline and the last seven days move to the new day`() =
        runTest(dispatcher) {
            val repository = FakeRepository(
                activities = listOf(
                    activity("2026-08-17T07:20:00", ActivityType.YOGA),
                    activity("2026-08-24T00:00:30", ActivityType.RUNNING),
                ),
                historyStart = HISTORY_START,
            )
            val viewModel = running(repository, clock = clockFrom("2026-08-23T23:59:00"))
            backgroundScope.launch { viewModel.keepTodayCurrent() }
            runCurrent()

            advanceTimeBy(MINUTE_AND_A_BIT)

            val state = calendarOf(viewModel)
            val august24 = LocalDate.of(2026, 8, 24)
            assertEquals(august24, state.today)
            assertEquals(listOf(august24), state.page(august).todays())
            assertEquals(LocalDate.of(2026, 8, 18), state.recent!!.from)
            assertEquals(august24, state.recent!!.to)
            assertEquals(listOf(ActivityType.RUNNING), state.recent!!.byType.map { it.type })
        }

    @Test
    fun `back from the background after midnight, today is the new day`() = runTest(dispatcher) {
        val viewModel = running(
            FakeRepository(historyStart = HISTORY_START),
            clock = clockFrom("2026-08-23T23:59:00"),
        )
        // The screen is away: nothing keeps today current while the clock passes midnight.
        advanceTimeBy(Duration.ofHours(8).toMillis())
        assertEquals(LocalDate.of(2026, 8, 23), calendarOf(viewModel).today)

        backgroundScope.launch { viewModel.keepTodayCurrent() }
        advanceTimeBy(1)

        val state = calendarOf(viewModel)
        assertEquals(LocalDate.of(2026, 8, 24), state.today)
        assertEquals(listOf(LocalDate.of(2026, 8, 24)), state.page(august).todays())
    }

    @Test
    fun `past the last midnight of a month, today is in the next month`() = runTest(dispatcher) {
        val viewModel = running(
            FakeRepository(historyStart = HISTORY_START),
            clock = clockFrom("2026-08-31T23:59:00"),
        )
        backgroundScope.launch { viewModel.keepTodayCurrent() }
        runCurrent()

        advanceTimeBy(MINUTE_AND_A_BIT)

        val state = calendarOf(viewModel)
        assertEquals(YearMonth.of(2026, 9), YearMonth.from(state.today))
        assertEquals(
            listOf(LocalDate.of(2026, 9, 1)),
            state.page(YearMonth.of(2026, 9)).todays(),
        )
    }

    @Test
    fun `the device clock follows a change of time zone`() {
        val before = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Europe/Warsaw"))
            assertEquals(ZoneId.of("Europe/Warsaw"), DeviceClock.zone)

            TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"))
            assertEquals(ZoneId.of("America/New_York"), DeviceClock.zone)
        } finally {
            TimeZone.setDefault(before)
        }
    }

    /** A clock that starts at [localTime] and moves on with the test's virtual time. */
    private fun TestScope.clockFrom(localTime: String): Clock =
        VirtualClock(testScheduler, LocalDateTime.parse(localTime).atZone(ZONE).toInstant())

    private fun MonthPage.todays(): List<LocalDate> =
        weeks.flatten().filter { it.isToday }.map { it.date }

    /** The state the screen ends up with once the repository has answered. */
    private fun TestScope.stateOf(repository: ActivityRepository): CalendarContent {
        val viewModel = viewModelOn(repository)
        backgroundScope.launch { viewModel.state.collect {} }
        runCurrent()
        advanceUntilIdle()
        return viewModel.state.value.content
    }

    private fun TestScope.calendar(repository: ActivityRepository): CalendarContent.Calendar =
        stateOf(repository) as CalendarContent.Calendar

    private fun MonthPage.dayAt(date: LocalDate): CalendarDay =
        weeks.flatten().single { it.date == date }

    /** A view model whose state is already being collected, the way the screen collects it. */
    private fun TestScope.running(
        repository: ActivityRepository,
        clock: Clock = this@CalendarViewModelTest.clock,
        demoData: LoadDemoData = demoDataOn(repository),
        source: FakeHealthConnectSource = FakeHealthConnectSource(requiredPermissionsGranted = false),
        status: GetHealthConnectStatus = neverConnected,
        syncState: FakeHealthConnectSyncState = FakeHealthConnectSyncState(),
    ): CalendarViewModel {
        val viewModel = viewModelOn(repository, demoData, clock, source, status, syncState)
        backgroundScope.launch { viewModel.state.collect {} }
        runCurrent()
        advanceUntilIdle()
        return viewModel
    }

    private fun calendarOf(viewModel: CalendarViewModel) =
        viewModel.state.value.content as CalendarContent.Calendar

    private fun resultOf(viewModel: CalendarViewModel) =
        (viewModel.state.value.sync as CalendarSync.Finished).result

    @Test
    fun `demo data that cannot be loaded is reported to the screen`() = runTest(dispatcher) {
        val viewModel = running(
            FakeRepository(),
            demoData = LoadDemoData(
                repository = FakeRepository(),
                parser = { ParsedActivities(emptyList(), emptyList()) },
                file = { throw IOException("no such asset") },
            ),
        )

        viewModel.loadDemo()
        advanceUntilIdle()

        assertTrue(viewModel.state.value.demoFailed)

        viewModel.demoFailureShown()
        runCurrent()
        assertFalse(viewModel.state.value.demoFailed)
    }

    @Test
    fun `a synchronisation that stopped working is part of the state`() = runTest(dispatcher) {
        val viewModel = running(
            FakeRepository(),
            status = GetHealthConnectStatus(
                source = FakeHealthConnectSource(requiredPermissionsGranted = false),
                syncState = FakeHealthConnectSyncState(lastSync = Instant.EPOCH),
            ),
        )

        assertTrue(viewModel.state.value.syncStopped)
    }

    @Test
    fun `a closed banner stays closed while synchronisation is stopped`() = runTest(dispatcher) {
        val syncState = FakeHealthConnectSyncState(lastSync = Instant.EPOCH)
        val status = GetHealthConnectStatus(
            source = FakeHealthConnectSource(requiredPermissionsGranted = false),
            syncState = syncState,
        )
        val viewModel = running(FakeRepository(), status = status, syncState = syncState)

        viewModel.closeSyncBanner()
        runCurrent()
        assertFalse(viewModel.state.value.syncStopped)

        viewModel.refreshSyncStatus()
        runCurrent()
        assertFalse(viewModel.state.value.syncStopped)

        // The next app start.
        val restarted = running(FakeRepository(), status = status, syncState = syncState)
        assertFalse(restarted.state.value.syncStopped)
    }

    @Test
    fun `the banner is back when synchronisation stops again after working`() =
        runTest(dispatcher) {
            val syncState = FakeHealthConnectSyncState(lastSync = Instant.EPOCH)
            val source = FakeHealthConnectSource(requiredPermissionsGranted = false)
            val viewModel = running(
                FakeRepository(),
                status = GetHealthConnectStatus(source, syncState),
                syncState = syncState,
            )
            viewModel.closeSyncBanner()
            runCurrent()

            // Reconnected and read, then cut off again.
            syncState.record("token", Instant.EPOCH, sawSessions = false)
            viewModel.refreshSyncStatus()
            runCurrent()

            assertTrue(viewModel.state.value.syncStopped)
        }

    @Test
    fun `pulling down reads Health Connect and reports the outcome`() = runTest(dispatcher) {
        val source = FakeHealthConnectSource(
            sessions = listOf(healthConnectActivity("2026-08-20T07:00:00")),
        )
        val viewModel = running(FakeRepository(), source = source)

        viewModel.sync()
        runCurrent()
        assertEquals(CalendarSync.Running, viewModel.state.value.sync)
        viewModel.sync()
        advanceUntilIdle()

        assertEquals(1, source.fullReads)
        assertTrue(resultOf(viewModel) is SyncResult.Synced)

        viewModel.syncResultShown()
        runCurrent()
        assertEquals(CalendarSync.Idle, viewModel.state.value.sync)
    }

    @Test
    fun `a quick read keeps the indicator for a second`() = runTest(dispatcher) {
        val viewModel = running(FakeRepository())

        viewModel.sync()
        advanceTimeBy(999)
        runCurrent()
        assertEquals(CalendarSync.Running, viewModel.state.value.sync)

        advanceTimeBy(1)
        runCurrent()
        assertTrue(viewModel.state.value.sync is CalendarSync.Finished)
    }

    @Test
    fun `pulling down without a connection says so`() = runTest(dispatcher) {
        val viewModel = running(FakeRepository())

        viewModel.sync()
        advanceUntilIdle()

        assertEquals(SyncResult.NotConnected, resultOf(viewModel))
    }

    @Test
    fun `pulling down reports a failed read`() = runTest(dispatcher) {
        val source = FakeHealthConnectSource().apply { failure = IOException("unreadable") }
        val viewModel = running(FakeRepository(), source = source)

        viewModel.sync()
        advanceUntilIdle()

        assertTrue(resultOf(viewModel) is SyncResult.Failed)
    }

    private fun viewModelOn(
        repository: ActivityRepository,
        demoData: LoadDemoData = demoDataOn(repository),
        clock: Clock = this.clock,
        source: FakeHealthConnectSource = FakeHealthConnectSource(requiredPermissionsGranted = false),
        status: GetHealthConnectStatus = neverConnected,
        syncState: FakeHealthConnectSyncState = FakeHealthConnectSyncState(),
    ) = CalendarViewModel(
        observeCalendarMonths = ObserveCalendarMonths(repository),
        observeRecentSummary = ObserveRecentSummary(repository),
        repository = repository,
        getHealthConnectStatus = status,
        loadDemoData = demoData,
        syncHealthConnect = SyncHealthConnect(source, repository, syncState, clock),
        syncState = syncState,
        clock = clock,
    )

    private fun demoDataOn(repository: ActivityRepository) = LoadDemoData(
        repository = repository,
        parser = { ParsedActivities(emptyList(), emptyList()) },
        file = { InputStream.nullInputStream() },
    )

    /** Answers straight away, the way a local database does. */
    private class FakeRepository(
        private val activities: List<Activity> = emptyList(),
        private val historyStart: LocalDate? = null,
    ) : ActivityRepository {

        override fun observeRange(from: LocalDate, toExclusive: LocalDate): Flow<List<Activity>> =
            flow {
                emit(
                    activities
                        .filter { it.startTimeLocal.toLocalDate() in from..<toExclusive }
                        .sortedBy { it.startTimeLocal },
                )
            }

        override fun observeHistoryStart(): Flow<LocalDate?> = flow { emit(historyStart) }

        override suspend fun getAll(): List<Activity> = emptyList()

        override fun observeCountFrom(source: ActivitySourceType): Flow<Int> = flow { emit(0) }

        override suspend fun getMonth(month: YearMonth): List<Activity> = activities

        override suspend fun save(activities: List<Activity>): Int = 0

        override suspend fun deleteMissing(
            source: ActivitySourceType,
            from: LocalDateTime,
            toExclusive: LocalDateTime,
            kept: List<Activity>,
        ): Int = 0

        override suspend fun deleteAllFrom(source: ActivitySourceType) = Unit
    }

    /** An empty database whose history start is whatever [historyStart] last said. */
    private class ChangingRepository(
        private val historyStart: Flow<LocalDate?>,
    ) : ActivityRepository by FakeRepository() {

        override fun observeHistoryStart(): Flow<LocalDate?> = historyStart
    }

    /**
     * Fails the first read of every range it is asked for, then hands over to [thenReturns]
     * if there is one.
     */
    private class FailingRepository(
        private val thenReturns: ActivityRepository? = null,
    ) : ActivityRepository {

        private val failed = mutableSetOf<Pair<LocalDate, LocalDate>>()

        override fun observeRange(from: LocalDate, toExclusive: LocalDate): Flow<List<Activity>> =
            flow {
                if (failed.add(from to toExclusive)) {
                    throw IllegalStateException("database is not readable")
                }
                thenReturns?.observeRange(from, toExclusive)?.collect { emit(it) }
            }

        override fun observeHistoryStart(): Flow<LocalDate?> =
            thenReturns?.observeHistoryStart() ?: flow { emit(null) }

        override suspend fun getAll(): List<Activity> = emptyList()

        override fun observeCountFrom(source: ActivitySourceType): Flow<Int> = flow { emit(0) }

        override suspend fun getMonth(month: YearMonth): List<Activity> = emptyList()

        override suspend fun save(activities: List<Activity>): Int = 0

        override suspend fun deleteMissing(
            source: ActivitySourceType,
            from: LocalDateTime,
            toExclusive: LocalDateTime,
            kept: List<Activity>,
        ): Int = 0

        override suspend fun deleteAllFrom(source: ActivitySourceType) = Unit
    }

    private class VirtualClock(
        private val scheduler: TestCoroutineScheduler,
        private val start: Instant,
        private val zone: ZoneId = ZONE,
    ) : Clock() {
        override fun getZone(): ZoneId = zone

        override fun withZone(zone: ZoneId): Clock = VirtualClock(scheduler, start, zone)

        override fun instant(): Instant = start.plusMillis(scheduler.currentTime)
    }

    private companion object {

        const val MINUTE_AND_A_BIT = 61_000L
        val ZONE: ZoneId = ZoneId.of("Europe/Warsaw")
        val HISTORY_START: LocalDate = LocalDate.of(2026, 3, 11)

        fun activity(startTime: String, type: ActivityType) = Activity(
            startTimeLocal = LocalDateTime.parse(startTime),
            type = type,
            duration = Duration.ofMinutes(40),
            distanceMeters = null,
            title = null,
            sourceId = null,
            source = ActivitySourceType.GARMIN_CSV,
        )
    }
}
