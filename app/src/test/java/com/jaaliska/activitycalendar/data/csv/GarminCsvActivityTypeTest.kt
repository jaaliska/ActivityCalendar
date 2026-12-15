package com.jaaliska.activitycalendar.data.csv

import com.jaaliska.activitycalendar.domain.ActivityType
import org.junit.Assert.assertEquals
import org.junit.Test

class GarminCsvActivityTypeTest {

    @Test
    fun `every type written to a Garmin CSV reads back as itself`() {
        val changed = ActivityType.entries.filter { garminCsvActivityTypeOf(garminCsvNameOf(it)) != it }

        assertEquals(emptyList<ActivityType>(), changed)
    }

    @Test
    fun `variants Garmin names on their own are told apart from their sport`() {
        assertEquals(ActivityType.RUNNING_TREADMILL, garminCsvActivityTypeOf("Treadmill Running"))
        assertEquals(ActivityType.CYCLING_STATIONARY, garminCsvActivityTypeOf("indoor cycling"))
        assertEquals(ActivityType.PILATES, garminCsvActivityTypeOf("Pilates"))
        assertEquals(ActivityType.HIIT, garminCsvActivityTypeOf("HIIT"))
    }

    @Test
    fun `a name Garmin has but the app does not is a generic workout`() {
        assertEquals(ActivityType.UNKNOWN, garminCsvActivityTypeOf("Cardio"))
    }
}
