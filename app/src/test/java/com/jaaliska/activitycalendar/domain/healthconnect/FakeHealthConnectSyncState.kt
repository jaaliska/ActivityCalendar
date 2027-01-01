package com.jaaliska.activitycalendar.domain.healthconnect

import kotlinx.coroutines.flow.MutableStateFlow
import java.time.Instant

/** What a test says the app remembers between synchronisations. */
class FakeHealthConnectSyncState(
    changesToken: String? = null,
    lastSync: Instant? = null,
    seenAnySession: Boolean = false,
    permissionsAsked: Boolean = false,
    typeMappingVersion: Int = FakeHealthConnectSource.TYPE_MAPPING_VERSION,
) : HealthConnectSyncState {

    override val changesToken: MutableStateFlow<String?> = MutableStateFlow(changesToken)
    override val lastSync: MutableStateFlow<Instant?> = MutableStateFlow(lastSync)
    override val seenAnySession: MutableStateFlow<Boolean> = MutableStateFlow(seenAnySession)
    override val permissionsAsked: MutableStateFlow<Boolean> = MutableStateFlow(permissionsAsked)
    override val typeMappingVersion: MutableStateFlow<Int> = MutableStateFlow(typeMappingVersion)

    override val historyReadWasLimited = MutableStateFlow(false)

    override val historyAsked = MutableStateFlow(false)

    override suspend fun recordHistoryAsked() {
        historyAsked.value = true
    }

    override val stoppedNoticeClosed = MutableStateFlow(false)

    override suspend fun record(changesToken: String, syncedAt: Instant, sawSessions: Boolean) {
        this.changesToken.value = changesToken
        lastSync.value = syncedAt
        seenAnySession.value = sawSessions || seenAnySession.value
        stoppedNoticeClosed.value = false
    }

    override suspend fun recordTypeMappingVersion(version: Int) {
        typeMappingVersion.value = version
    }

    override suspend fun recordHistoryReadLimited(limited: Boolean) {
        historyReadWasLimited.value = limited
    }

    override suspend fun recordStoppedNoticeClosed() {
        stoppedNoticeClosed.value = true
    }

    override suspend fun recordPermissionsAsked() {
        permissionsAsked.value = true
    }
}
