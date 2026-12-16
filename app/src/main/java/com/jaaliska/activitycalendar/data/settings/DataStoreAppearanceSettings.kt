package com.jaaliska.activitycalendar.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.jaaliska.activitycalendar.domain.AppearanceSettings
import com.jaaliska.activitycalendar.domain.ColorSchemeChoice
import com.jaaliska.activitycalendar.domain.DistanceUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * @param regionalUnit the unit of the phone's region, asked each time nothing is stored
 */
class DataStoreAppearanceSettings(
    private val dataStore: DataStore<Preferences>,
    private val regionalUnit: () -> DistanceUnit,
) : AppearanceSettings {

    override val colorScheme: Flow<ColorSchemeChoice> = dataStore.data.map { preferences ->
        val stored = preferences[COLOR_SCHEME]
        ColorSchemeChoice.entries.firstOrNull { it.name == stored } ?: DEFAULT_SCHEME
    }

    override suspend fun setColorScheme(choice: ColorSchemeChoice) {
        dataStore.edit { preferences -> preferences[COLOR_SCHEME] = choice.name }
    }

    override val distanceUnit: Flow<DistanceUnit> = dataStore.data.map { preferences ->
        val stored = preferences[DISTANCE_UNIT]
        DistanceUnit.entries.firstOrNull { it.name == stored } ?: regionalUnit()
    }

    override suspend fun setDistanceUnit(unit: DistanceUnit) {
        dataStore.edit { preferences -> preferences[DISTANCE_UNIT] = unit.name }
    }

    private companion object {
        val COLOR_SCHEME = stringPreferencesKey("color_scheme")
        val DISTANCE_UNIT = stringPreferencesKey("distance_unit")
        val DEFAULT_SCHEME = ColorSchemeChoice.BLUE
    }
}
