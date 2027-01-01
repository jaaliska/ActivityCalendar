package com.jaaliska.activitycalendar.ui.healthconnect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaaliska.activitycalendar.domain.healthconnect.HealthConnectAvailability
import com.jaaliska.activitycalendar.domain.healthconnect.HealthConnectSource
import com.jaaliska.activitycalendar.domain.healthconnect.HealthConnectSyncState
import com.jaaliska.activitycalendar.domain.healthconnect.isConnected
import com.jaaliska.activitycalendar.domain.usecase.SyncHealthConnect
import com.jaaliska.activitycalendar.domain.usecase.SyncScope
import com.jaaliska.activitycalendar.domain.usecase.SyncResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Instant

class HealthConnectViewModel(
    private val source: HealthConnectSource,
    private val syncHealthConnect: SyncHealthConnect,
    private val syncState: HealthConnectSyncState,
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {

    private val _state =
        MutableStateFlow(HealthConnectUiState(availabilityContent()).withFeatures())
    val state: StateFlow<HealthConnectUiState> = _state.asStateFlow()

    /** The permissions the connect button asks the system for. */
    val permissions: Set<String> get() = source.permissions

    init {
        refresh()
    }

    /**
     * Re-reads availability and permissions: both can change while the screen is away.
     * A synchronisation started meanwhile has the last word, its answer is the newer one.
     */
    fun refresh() {
        viewModelScope.launch {
            if (busy()) return@launch
            val refreshed = currentContent()
            val historyNotAllowed = historyNotAllowed()
            val canAskHistory = !syncState.historyAsked.first()
            if (busy()) return@launch
            _state.update {
                it.copy(
                    content = refreshed,
                    historyNotAllowed = historyNotAllowed,
                    canAskHistory = canAskHistory,
                ).withFeatures()
            }
            // History granted in Health Connect settings is read as soon as the screen is back.
            val historyOpened =
                source.hasHistoryPermission() && syncState.historyReadWasLimited.first()
            if (historyOpened && source.isConnected(syncState)) sync()
        }
    }

    /** Reads Health Connect now. */
    fun sync() = startSync(afterPermissionDialog = false)

    /** Reads the whole history again, dropping the workouts Health Connect no longer has. */
    fun rebuild() = startSync(afterPermissionDialog = false, scope = SyncScope.WHOLE_HISTORY)

    /**
     * The way back from the system permission dialog: reads Health Connect if everything was
     * granted, and remembers that the dialog has been shown either way.
     */
    fun onPermissionsRequested() = startSync(afterPermissionDialog = true)

    /**
     * Reads Health Connect. The first read after the permission dialog takes over the screen;
     * a read the user asked for on the connected screen leaves it as it is and answers
     * with [HealthConnectUiState.syncOutcome] instead.
     */
    private fun startSync(
        afterPermissionDialog: Boolean,
        scope: SyncScope = SyncScope.CHANGES,
    ) {
        if (busy()) return
        _state.update {
            if (afterPermissionDialog) {
                it.copy(content = HealthConnectContent.Syncing)
            } else {
                it.copy(refreshing = true)
            }
        }
        viewModelScope.launch {
            if (afterPermissionDialog) {
                syncState.recordPermissionsAsked()
                if (source.supportsHistory()) syncState.recordHistoryAsked()
            }
            val result = syncHealthConnect(scope)
            val content = when (result) {
                is SyncResult.Synced -> connectedContent()
                SyncResult.NotConnected -> currentContent()
                is SyncResult.Failed -> HealthConnectContent.SyncFailed(
                    failedAt = Instant.now(clock),
                    lastSync = syncState.lastSync.first(),
                )
            }
            val historyNotAllowed = historyNotAllowed()
            val canAskHistory = !syncState.historyAsked.first()
            _state.update {
                it.copy(
                    content = content,
                    historyNotAllowed = historyNotAllowed,
                    canAskHistory = canAskHistory,
                    refreshing = false,
                    syncOutcome = if (!afterPermissionDialog && result is SyncResult.Synced) {
                        SyncOutcome(result.added, result.removed)
                    } else {
                        it.syncOutcome
                    },
                ).withFeatures()
            }
        }
    }

    /** The screen has told the user how the synchronisation went. */
    fun syncOutcomeShown() {
        _state.update { it.copy(syncOutcome = null) }
    }

    private fun busy(): Boolean =
        _state.value.content == HealthConnectContent.Syncing || _state.value.refreshing

    private suspend fun historyNotAllowed(): Boolean =
        source.supportsHistory() && !source.hasHistoryPermission() && source.isConnected(syncState)

    private fun HealthConnectUiState.withFeatures(): HealthConnectUiState {
        if (source.availability() != HealthConnectAvailability.AVAILABLE) return this
        return copy(
            historyLimited = !source.supportsHistory(),
            backgroundSupported = source.supportsBackgroundReading(),
        )
    }

    private suspend fun currentContent(): HealthConnectContent = when {
        source.availability() != HealthConnectAvailability.AVAILABLE -> availabilityContent()
        !source.isConnected(syncState) -> notConnectedContent()
        else -> connectedContent()
    }

    private suspend fun notConnectedContent(): HealthConnectContent =
        HealthConnectContent.NotConnected(canAsk = !syncState.permissionsAsked.first())

    private suspend fun connectedContent(): HealthConnectContent =
        if (syncState.seenAnySession.first()) {
            HealthConnectContent.Connected(
                lastSync = syncState.lastSync.first(),
                backgroundSync = source.canReadInBackground(),
            )
        } else {
            HealthConnectContent.NoWorkouts
        }

    private fun availabilityContent(): HealthConnectContent =
        when (val availability = source.availability()) {
            HealthConnectAvailability.AVAILABLE -> HealthConnectContent.NotConnected(canAsk = true)
            else -> HealthConnectContent.NotAvailable(
                canInstall = availability == HealthConnectAvailability.NOT_INSTALLED,
            )
        }
}
