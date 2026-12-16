package com.jaaliska.activitycalendar.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class DistanceUnitTest {

    @Test
    fun `metres turn into kilometres and miles`() {
        assertEquals(10.0, DistanceUnit.KILOMETRES.fromMetres(10_000.0), 1e-9)
        assertEquals(6.2137, DistanceUnit.MILES.fromMetres(10_000.0), 1e-4)
        assertEquals(26.2188, DistanceUnit.MILES.fromMetres(42_195.0), 1e-4)
    }

    @Test
    fun `regions that use miles get miles`() {
        listOf("US", "GB", "LR", "MM", "us").forEach {
            assertEquals(it, DistanceUnit.MILES, DistanceUnit.forRegion(it))
        }
    }

    @Test
    fun `other regions and an unknown one get kilometres`() {
        listOf("PL", "DE", "CA", "AU", "IE", "").forEach {
            assertEquals(it, DistanceUnit.KILOMETRES, DistanceUnit.forRegion(it))
        }
    }
}
