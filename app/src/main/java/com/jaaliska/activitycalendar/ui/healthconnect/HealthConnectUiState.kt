package com.jaaliska.activitycalendar.ui.healthconnect

import java.time.Instant

/**
 * What the Health Connect screen shows.
 *
 * @property content the status of the connection and what goes with it
 * @property refreshing a synchronisation the user started is running over [content]
 * @property syncOutcome how such a synchronisation ended, until the screen has told the user
 * @property historyLimited this Health Connect cannot share workouts older than 30 days
 * @property historyNotAllowed connected without the history permission this Health Connect offers
 * @property canAskHistory the system dialog has not asked for history yet
 * @property backgroundSupported this Health Connect can be read while the app is closed
 */
data class HealthConnectUiState(
    val content: HealthConnectContent,
    val refreshing: Boolean = false,
    val syncOutcome: SyncOutcome? = null,
    val historyLimited: Boolean = false,
    val historyNotAllowed: Boolean = false,
    val canAskHistory: Boolean = false,
    val backgroundSupported: Boolean = true,
)

/**
 * The status of the connection.
 *
 * Missing a permission the app cannot work without is the same state as never having connected,
 * whether it was refused or revoked later. Background reading is the one permission the app
 * survives without: it then reads only while it is open.
 */
sealed interface HealthConnectContent {

    /**
     * Health Connect can be read, but the app may not: what is read and why, before the dialog.
     *
     * @property canAsk whether the system will still show its permission dialog. It shows it
     * once; after that the permissions are changed in Health Connect settings and nowhere else
     */
    data class NotConnected(val canAsk: Boolean) : HealthConnectContent

    /** @property canInstall Health Connect is missing rather than impossible on this phone */
    data class NotAvailable(val canInstall: Boolean) : HealthConnectContent

    data object Syncing : HealthConnectContent

    /**
     * @property lastSync when a synchronisation last succeeded
     * @property backgroundSync whether workouts also arrive while the app is closed
     */
    data class Connected(
        val lastSync: Instant?,
        val backgroundSync: Boolean,
    ) : HealthConnectContent

    /** Connected, but Health Connect has never had a session to read. */
    data object NoWorkouts : HealthConnectContent

    /**
     * @property failedAt when the failed synchronisation was attempted
     * @property lastSync when a synchronisation last succeeded; a failure does not move it
     */
    data class SyncFailed(val failedAt: Instant, val lastSync: Instant?) : HealthConnectContent
}

/**
 * What a synchronisation the user started did, so the screen can say it out loud.
 *
 * @property added how many workouts were not stored before
 * @property removed how many stored workouts Health Connect no longer has
 */
data class SyncOutcome(val added: Int, val removed: Int)
