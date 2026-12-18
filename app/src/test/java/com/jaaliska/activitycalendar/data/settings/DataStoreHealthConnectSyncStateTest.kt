package com.jaaliska.activitycalendar.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.time.Instant

class DataStoreHealthConnectSyncStateTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val dataStoreScope = CoroutineScope(Job() + Dispatchers.IO)

    private val dataStore: DataStore<Preferences> by lazy {
        PreferenceDataStoreFactory.create(
            scope = dataStoreScope,
            produceFile = { temporaryFolder.newFile("settings.preferences_pb") },
        )
    }

    private fun state() = DataStoreHealthConnectSyncState(dataStore)

    @After
    fun tearDown() {
        dataStoreScope.cancel()
    }

    @Test
    fun `a closed banner is remembered by a new instance`() = runTest {
        assertFalse(state().stoppedNoticeClosed.first())

        state().recordStoppedNoticeClosed()

        assertTrue(state().stoppedNoticeClosed.first())
    }

    @Test
    fun `a successful synchronisation forgets that the banner was closed`() = runTest {
        state().recordStoppedNoticeClosed()

        state().record("token", Instant.EPOCH, sawSessions = false)

        assertFalse(state().stoppedNoticeClosed.first())
    }
}
