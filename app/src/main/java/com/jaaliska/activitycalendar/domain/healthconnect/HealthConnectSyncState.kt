package com.jaaliska.activitycalendar.domain.healthconnect

import kotlinx.coroutines.flow.Flow
import java.time.Instant

/** What the app remembers between Health Connect synchronisations. */
interface HealthConnectSyncState {

    /** Change-log token to ask with next time, null while nothing has been read yet. */
    val changesToken: Flow<String?>

    /** When a synchronisation last succeeded, null if none ever did. */
    val lastSync: Flow<Instant?>

    /** Whether Health Connect has ever had a session to read. */
    val seenAnySession: Flow<Boolean>

    /** Version of the type mapping the stored history was last read in full with. */
    val typeMappingVersion: Flow<Int>

    /** Whether the last full read of the history could not reach past 30 days. */
    val historyReadWasLimited: Flow<Boolean>

    /** Whether the system permission dialog has already been shown for this install. */
    val permissionsAsked: Flow<Boolean>

    /** Whether the user has closed the "sync stopped" banner since the last successful run. */
    val stoppedNoticeClosed: Flow<Boolean>

    /**
     * Remembers a successful synchronisation, and forgets that the banner was closed.
     *
     * @param sawSessions whether this synchronisation read at least one session; once true,
     * it stays true
     */
    suspend fun record(changesToken: String, syncedAt: Instant, sawSessions: Boolean)

    /** Remembers the type mapping version a full read of the history has just used. */
    suspend fun recordTypeMappingVersion(version: Int)

    /** Remembers whether a full read of the history could not reach past 30 days. */
    suspend fun recordHistoryReadLimited(limited: Boolean)

    /** Whether the permission dialog that has been shown included history. */
    val historyAsked: Flow<Boolean>

    /** Remembers that the permission dialog has asked for history. */
    suspend fun recordHistoryAsked()

    /** Remembers that the user has closed the "sync stopped" banner. */
    suspend fun recordStoppedNoticeClosed()

    /** Remembers that the system has shown its permission dialog. */
    suspend fun recordPermissionsAsked()
}
