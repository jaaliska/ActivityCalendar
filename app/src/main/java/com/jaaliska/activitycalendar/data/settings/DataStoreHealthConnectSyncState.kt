package com.jaaliska.activitycalendar.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.jaaliska.activitycalendar.domain.healthconnect.HealthConnectSyncState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant

class DataStoreHealthConnectSyncState(
    private val dataStore: DataStore<Preferences>,
) : HealthConnectSyncState {

    override val changesToken: Flow<String?> = dataStore.data.map { it[CHANGES_TOKEN] }

    override val lastSync: Flow<Instant?> = dataStore.data.map { preferences ->
        preferences[LAST_SYNC]?.let(Instant::ofEpochMilli)
    }

    override val seenAnySession: Flow<Boolean> = dataStore.data.map { it[SEEN_ANY_SESSION] == true }

    override val permissionsAsked: Flow<Boolean> = dataStore.data.map { it[PERMISSIONS_ASKED] == true }

    override val typeMappingVersion: Flow<Int> = dataStore.data.map { preferences ->
        preferences[TYPE_MAPPING_VERSION] ?: FIRST_TYPE_MAPPING_VERSION
    }

    override val historyReadWasLimited: Flow<Boolean> =
        dataStore.data.map { it[HISTORY_READ_LIMITED] == true }

    override val historyAsked: Flow<Boolean> = dataStore.data.map { it[HISTORY_ASKED] == true }

    override val stoppedNoticeClosed: Flow<Boolean> =
        dataStore.data.map { it[STOPPED_NOTICE_CLOSED] == true }

    override suspend fun record(changesToken: String, syncedAt: Instant, sawSessions: Boolean) {
        dataStore.edit { preferences ->
            preferences[CHANGES_TOKEN] = changesToken
            preferences[LAST_SYNC] = syncedAt.toEpochMilli()
            preferences[SEEN_ANY_SESSION] = sawSessions || preferences[SEEN_ANY_SESSION] == true
            preferences.remove(STOPPED_NOTICE_CLOSED)
        }
    }

    override suspend fun recordTypeMappingVersion(version: Int) {
        dataStore.edit { preferences -> preferences[TYPE_MAPPING_VERSION] = version }
    }

    override suspend fun recordHistoryReadLimited(limited: Boolean) {
        dataStore.edit { preferences -> preferences[HISTORY_READ_LIMITED] = limited }
    }

    override suspend fun recordHistoryAsked() {
        dataStore.edit { preferences -> preferences[HISTORY_ASKED] = true }
    }

    override suspend fun recordStoppedNoticeClosed() {
        dataStore.edit { preferences -> preferences[STOPPED_NOTICE_CLOSED] = true }
    }

    override suspend fun recordPermissionsAsked() {
        dataStore.edit { preferences -> preferences[PERMISSIONS_ASKED] = true }
    }

    private companion object {
        val CHANGES_TOKEN = stringPreferencesKey("health_connect_changes_token")
        val LAST_SYNC = longPreferencesKey("health_connect_last_sync")
        val SEEN_ANY_SESSION = booleanPreferencesKey("health_connect_seen_any_session")
        val PERMISSIONS_ASKED = booleanPreferencesKey("health_connect_permissions_asked")
        val STOPPED_NOTICE_CLOSED = booleanPreferencesKey("health_connect_stopped_notice_closed")
        val HISTORY_ASKED = booleanPreferencesKey("health_connect_history_asked")
        val HISTORY_READ_LIMITED = booleanPreferencesKey("health_connect_history_read_limited")
        val TYPE_MAPPING_VERSION = intPreferencesKey("health_connect_type_mapping_version")

        /** The mapping every install had before the version was stored. */
        const val FIRST_TYPE_MAPPING_VERSION = 1
    }
}
