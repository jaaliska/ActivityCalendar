package com.jaaliska.activitycalendar.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jaaliska.activitycalendar.AppContainer
import com.jaaliska.activitycalendar.ui.LocalDistanceUnit
import com.jaaliska.activitycalendar.ui.calendar.CalendarScreen
import com.jaaliska.activitycalendar.ui.calendar.CalendarViewModel
import com.jaaliska.activitycalendar.ui.csvimport.ImportScreen
import com.jaaliska.activitycalendar.ui.csvimport.ImportViewModel
import com.jaaliska.activitycalendar.ui.healthconnect.HealthConnectScreen
import com.jaaliska.activitycalendar.ui.healthconnect.HealthConnectViewModel
import com.jaaliska.activitycalendar.ui.settings.SettingsScreen
import com.jaaliska.activitycalendar.ui.settings.SettingsViewModel
import com.jaaliska.activitycalendar.ui.viewModelFactoryOf

@Composable
fun AppNavHost(
    container: AppContainer,
    startDestination: Destination,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination.route,
        modifier = modifier,
    ) {
        composable(Destination.CALENDAR.route) {
            val calendarViewModel: CalendarViewModel = viewModel(
                factory = viewModelFactoryOf {
                    CalendarViewModel(
                        observeCalendarMonths = container.observeCalendarMonths,
                        observeRecentSummary = container.observeRecentSummary,
                        repository = container.activityRepository,
                        getHealthConnectStatus = container.getHealthConnectStatus,
                        loadDemoData = container.loadDemoData,
                        syncHealthConnect = container.syncHealthConnect,
                    )
                },
            )
            val calendarState by calendarViewModel.state.collectAsState()
            val syncStopped by calendarViewModel.syncStopped.collectAsState()
            val demoFailed by calendarViewModel.demoFailed.collectAsState()
            val refreshing by calendarViewModel.refreshing.collectAsState()
            val syncResult by calendarViewModel.syncResult.collectAsState()

            CalendarScreen(
                state = calendarState,
                anchor = calendarViewModel.anchor,
                syncStopped = syncStopped,
                demoFailed = demoFailed,
                refreshing = refreshing,
                syncResult = syncResult,
                onMonthSettled = calendarViewModel::showMonth,
                onDaySelected = calendarViewModel::selectDay,
                onTodayClick = calendarViewModel::clearDaySelection,
                onSettingsClick = { navController.navigate(Destination.SETTINGS.route) },
                onImportClick = { navController.navigate(Destination.IMPORT.route) },
                onHealthConnectClick = { navController.navigate(Destination.HEALTH_CONNECT.route) },
                onDemoClick = calendarViewModel::loadDemo,
                onDemoFailureShown = calendarViewModel::demoFailureShown,
                onRetry = calendarViewModel::retry,
                onRefresh = calendarViewModel::sync,
                onSyncResultShown = calendarViewModel::syncResultShown,
                onScreenResumed = calendarViewModel::refreshSyncStatus,
                keepTodayCurrent = calendarViewModel::keepTodayCurrent,
            )
        }
        composable(Destination.SETTINGS.route) {
            val distanceUnit = LocalDistanceUnit.current
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = viewModelFactoryOf {
                    SettingsViewModel(
                        importHistory = container.importHistory,
                        repository = container.activityRepository,
                        appearanceSettings = container.appearanceSettings,
                        getHealthConnectStatus = container.getHealthConnectStatus,
                        loadDemoData = container.loadDemoData,
                        exportActivities = container.exportActivities,
                        fileSource = container.fileSource,
                        initialDistanceUnit = distanceUnit,
                    )
                },
            )
            val state by settingsViewModel.state.collectAsState()

            SettingsScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onImportClick = { navController.navigate(Destination.IMPORT.route) },
                onHealthConnectClick = { navController.navigate(Destination.HEALTH_CONNECT.route) },
                onColorSchemeClick = settingsViewModel::selectColorScheme,
                onDistanceUnitClick = settingsViewModel::selectDistanceUnit,
                onDemoLoadClick = settingsViewModel::loadDemo,
                onDemoRemoveClick = settingsViewModel::removeDemo,
                onExport = settingsViewModel::export,
                onMessageShown = settingsViewModel::messageShown,
                onScreenResumed = settingsViewModel::refresh,
            )
        }
        composable(Destination.IMPORT.route) {
            val importViewModel: ImportViewModel = viewModel(
                factory = viewModelFactoryOf {
                    ImportViewModel(
                        importActivities = container.importActivities,
                        fileSource = container.fileSource,
                    )
                },
            )
            val importState by importViewModel.state.collectAsState()

            ImportScreen(
                state = importState,
                onFilePicked = importViewModel::import,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Destination.HEALTH_CONNECT.route) {
            val healthConnectViewModel: HealthConnectViewModel = viewModel(
                factory = viewModelFactoryOf {
                    HealthConnectViewModel(
                        source = container.healthConnectSource,
                        syncHealthConnect = container.syncHealthConnect,
                        syncState = container.healthConnectSyncState,
                    )
                },
            )
            val healthConnectState by healthConnectViewModel.state.collectAsState()
            val refreshing by healthConnectViewModel.refreshing.collectAsState()
            val syncOutcome by healthConnectViewModel.syncOutcome.collectAsState()

            HealthConnectScreen(
                state = healthConnectState,
                refreshing = refreshing,
                syncOutcome = syncOutcome,
                permissions = healthConnectViewModel.permissions,
                onPermissionsResult = healthConnectViewModel::onPermissionsRequested,
                onSyncNow = healthConnectViewModel::sync,
                onRebuild = healthConnectViewModel::rebuild,
                onSyncOutcomeShown = healthConnectViewModel::syncOutcomeShown,
                onScreenResumed = healthConnectViewModel::refresh,
                onImportClick = { navController.navigate(Destination.IMPORT.route) },
                onBack = { navController.popBackStack() },
            )
        }
    }
}
