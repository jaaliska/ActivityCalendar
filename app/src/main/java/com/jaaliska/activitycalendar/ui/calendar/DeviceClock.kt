package com.jaaliska.activitycalendar.ui.calendar

import java.time.Clock
import java.time.Instant
import java.time.ZoneId

/** The system clock, read in the time zone the device is set to at the moment of reading. */
object DeviceClock : Clock() {

    override fun getZone(): ZoneId = ZoneId.systemDefault()

    override fun withZone(zone: ZoneId): Clock = system(zone)

    override fun instant(): Instant = Instant.now()
}
