package com.jaaliska.activitycalendar.domain

/** Unit the app writes distances in, in the order the settings show them. */
enum class DistanceUnit(private val metres: Double) {
    KILOMETRES(1_000.0),
    MILES(1_609.344),
    ;

    /** How many of this unit [metres] make. */
    fun fromMetres(metres: Double): Double = metres / this.metres

    companion object {
        private val MILE_REGIONS = setOf("US", "GB", "LR", "MM")

        /**
         * The unit people use in a region.
         *
         * @param region ISO 3166 country code, as `Locale.getCountry` gives it; may be empty
         */
        fun forRegion(region: String): DistanceUnit =
            if (region.uppercase() in MILE_REGIONS) MILES else KILOMETRES
    }
}
