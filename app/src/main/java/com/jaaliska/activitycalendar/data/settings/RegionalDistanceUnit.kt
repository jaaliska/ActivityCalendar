package com.jaaliska.activitycalendar.data.settings

import android.icu.util.LocaleData
import android.icu.util.ULocale
import com.jaaliska.activitycalendar.domain.DistanceUnit
import java.util.Locale

/**
 * The distance unit people use in the user's country.
 *
 * @param simCountry ISO 3166 code of the SIM's country, empty or null without a SIM
 * @param locale the phone's locale, whose country is used when there is no SIM country
 */
fun regionalDistanceUnit(simCountry: String?, locale: Locale): DistanceUnit {
    val country = simCountry?.takeIf { it.isNotBlank() } ?: locale.country
    if (country.isBlank()) return DistanceUnit.KILOMETRES
    val system = LocaleData.getMeasurementSystem(ULocale("und_${country.uppercase(Locale.ROOT)}"))
    return when (system) {
        LocaleData.MeasurementSystem.US, LocaleData.MeasurementSystem.UK -> DistanceUnit.MILES
        else -> DistanceUnit.KILOMETRES
    }
}
