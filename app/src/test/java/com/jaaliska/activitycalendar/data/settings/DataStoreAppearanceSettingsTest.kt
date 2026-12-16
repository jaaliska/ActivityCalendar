package com.jaaliska.activitycalendar.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.jaaliska.activitycalendar.domain.DistanceUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreAppearanceSettingsTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val dataStoreScope = CoroutineScope(Job() + Dispatchers.IO)

    private val dataStore: DataStore<Preferences> by lazy {
        PreferenceDataStoreFactory.create(
            scope = dataStoreScope,
            produceFile = { temporaryFolder.newFile("settings.preferences_pb") },
        )
    }

    private var region = DistanceUnit.MILES
    private var detections = 0

    private fun settings() = DataStoreAppearanceSettings(dataStore) {
        detections++
        region
    }

    @After
    fun tearDown() {
        dataStoreScope.cancel()
    }

    @Test
    fun `unit is detected once and kept when the region changes`() = runTest {
        val settings = settings()
        assertEquals(DistanceUnit.MILES, settings.distanceUnit.first())

        region = DistanceUnit.KILOMETRES
        assertEquals(DistanceUnit.MILES, settings.distanceUnit.first())
        assertEquals(DistanceUnit.MILES, settings().distanceUnit.first())
        assertEquals(1, detections)
    }

    @Test
    fun `picked unit outlives the region and a new instance`() = runTest {
        settings().setDistanceUnit(DistanceUnit.KILOMETRES)

        assertEquals(DistanceUnit.KILOMETRES, settings().distanceUnit.first())
        assertEquals(0, detections)
    }

    @Test
    fun `switching back restores the first unit`() = runTest {
        val settings = settings()
        settings.setDistanceUnit(DistanceUnit.KILOMETRES)
        settings.setDistanceUnit(DistanceUnit.MILES)

        assertEquals(DistanceUnit.MILES, settings.distanceUnit.first())
    }
}
