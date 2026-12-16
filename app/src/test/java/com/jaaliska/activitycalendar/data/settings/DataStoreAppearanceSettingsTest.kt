package com.jaaliska.activitycalendar.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.jaaliska.activitycalendar.domain.DistanceUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreAppearanceSettingsTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val dataStore: DataStore<Preferences> by lazy {
        PreferenceDataStoreFactory.create(
            scope = CoroutineScope(Job() + Dispatchers.IO),
            produceFile = { temporaryFolder.newFile("settings.preferences_pb") },
        )
    }

    private var region = DistanceUnit.MILES

    private fun settings() = DataStoreAppearanceSettings(dataStore) { region }

    @Test
    fun `nothing picked follows the region`() = runTest {
        val settings = settings()
        assertEquals(DistanceUnit.MILES, settings.distanceUnit.first())

        region = DistanceUnit.KILOMETRES
        assertEquals(DistanceUnit.KILOMETRES, settings.distanceUnit.first())
    }

    @Test
    fun `picked unit outlives the region and a new instance`() = runTest {
        settings().setDistanceUnit(DistanceUnit.KILOMETRES)

        assertEquals(DistanceUnit.KILOMETRES, settings().distanceUnit.first())
    }

    @Test
    fun `switching back restores the first unit`() = runTest {
        val settings = settings()
        settings.setDistanceUnit(DistanceUnit.KILOMETRES)
        settings.setDistanceUnit(DistanceUnit.MILES)

        assertEquals(DistanceUnit.MILES, settings.distanceUnit.first())
    }
}
