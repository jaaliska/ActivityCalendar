package com.jaaliska.activitycalendar.domain

import kotlinx.coroutines.flow.Flow

/** How the user wants the app to look and write its numbers. */
interface AppearanceSettings {

    /** The chosen colour scheme, [ColorSchemeChoice.BLUE] until another one is picked. */
    val colorScheme: Flow<ColorSchemeChoice>

    /** Remembers the scheme the user picked. */
    suspend fun setColorScheme(choice: ColorSchemeChoice)

    /** The chosen distance unit; until one is picked, the unit of the phone's region. */
    val distanceUnit: Flow<DistanceUnit>

    /** Remembers the unit the user picked. */
    suspend fun setDistanceUnit(unit: DistanceUnit)
}
