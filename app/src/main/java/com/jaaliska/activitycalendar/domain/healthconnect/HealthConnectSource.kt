package com.jaaliska.activitycalendar.domain.healthconnect

import com.jaaliska.activitycalendar.domain.Activity
import com.jaaliska.activitycalendar.domain.ActivitySource
import kotlinx.coroutines.flow.first

/** Whether Health Connect can be read on this phone. */
enum class HealthConnectAvailability {
    AVAILABLE,

    /** Not installed or too old to talk to; the user can get it from the store. */
    NOT_INSTALLED,

    /** This phone cannot run Health Connect at all. */
    UNSUPPORTED,
}

/**
 * What Health Connect changed since a token was taken.
 *
 * @property activities the sessions added or updated since then
 * @property nextToken the token to ask with next time
 * @property expired the token was too old to answer with, everything has to be read again
 */
data class HealthConnectChanges(
    val activities: List<Activity>,
    val nextToken: String,
    val expired: Boolean,
)

/**
 * Whether the app counts as connected. History is required where Health Connect supports it,
 * except for a connection made before it did.
 */
suspend fun HealthConnectSource.isConnected(syncState: HealthConnectSyncState): Boolean =
    hasRequiredPermissions() &&
        (!supportsHistory() || hasHistoryPermission() || syncState.historyReadWasLimited.first())

/** Health Connect as this app reads it: a source of activities that also reports what changed. */
interface HealthConnectSource : ActivitySource {

    /** Every permission the app asks for, in one dialog, out of those this Health Connect knows. */
    val permissions: Set<String>

    /**
     * Version of the way Health Connect types map onto domain types. A history stored with an
     * older version is read again in full.
     */
    val typeMappingVersion: Int

    /** Whether Health Connect can be read on this phone. */
    fun availability(): HealthConnectAvailability

    /**
     * Whether this Health Connect can share workouts older than 30 days before access was
     * granted. False when Health Connect is not available.
     */
    fun supportsHistory(): Boolean

    /** Whether this Health Connect can be read off screen. False when it is not available. */
    fun supportsBackgroundReading(): Boolean

    /** Whether sessions and distance, without which nothing can be read, are granted. */
    suspend fun hasRequiredPermissions(): Boolean

    /** Whether workouts older than 30 days may be read. Never true without [supportsHistory]. */
    suspend fun hasHistoryPermission(): Boolean

    /**
     * Whether Health Connect may be read while the app is not on screen. Without it the app still
     * works, it just reads only while it is open.
     */
    suspend fun canReadInBackground(): Boolean

    /** Returns a token standing for the current end of the change log. */
    suspend fun changesToken(): String

    /** Returns everything that changed since [token]. */
    suspend fun changesSince(token: String): HealthConnectChanges
}
