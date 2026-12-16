package com.jaaliska.activitycalendar.data.settings

import com.jaaliska.activitycalendar.domain.DistanceUnit
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RegionalDistanceUnitTest {

    private val englishUk = Locale.forLanguageTag("en-GB")
    private val polish = Locale.forLanguageTag("pl-PL")

    @Test
    fun `sim country wins over the language`() {
        assertEquals(DistanceUnit.KILOMETRES, regionalDistanceUnit("pl", englishUk))
        assertEquals(DistanceUnit.MILES, regionalDistanceUnit("us", polish))
    }

    @Test
    fun `mile countries get miles`() {
        assertEquals(DistanceUnit.MILES, regionalDistanceUnit("us", polish))
        assertEquals(DistanceUnit.MILES, regionalDistanceUnit("gb", polish))
    }

    @Test
    fun `metric countries get kilometres`() {
        listOf("pl", "de", "ca", "au", "ie").forEach {
            assertEquals(it, DistanceUnit.KILOMETRES, regionalDistanceUnit(it, englishUk))
        }
    }

    @Test
    fun `without a sim the country of the language is used`() {
        assertEquals(DistanceUnit.MILES, regionalDistanceUnit("", englishUk))
        assertEquals(DistanceUnit.KILOMETRES, regionalDistanceUnit(null, polish))
    }

    @Test
    fun `no country at all gives kilometres`() {
        assertEquals(DistanceUnit.KILOMETRES, regionalDistanceUnit(null, Locale.ENGLISH))
    }
}
