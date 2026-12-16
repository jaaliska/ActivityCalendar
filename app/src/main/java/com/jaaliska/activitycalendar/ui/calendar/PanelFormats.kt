package com.jaaliska.activitycalendar.ui.calendar

import androidx.annotation.PluralsRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.jaaliska.activitycalendar.R
import com.jaaliska.activitycalendar.domain.ActivityType
import com.jaaliska.activitycalendar.domain.DistanceUnit
import com.jaaliska.activitycalendar.ui.LocalDistanceUnit
import com.jaaliska.activitycalendar.ui.UI_PERIOD_DAY
import com.jaaliska.activitycalendar.ui.UI_PERIOD_DAY_OF_MONTH
import java.time.Duration
import java.time.LocalDate
import java.util.Locale

/** How many activities of a type happened: `2 Runs`, `1 Ride`, `2 Badminton`. */
@Composable
fun typeCountText(type: ActivityType, count: Int): String =
    pluralStringResource(type.countRes(), count, count)

/** A length of time the way the panel writes it: `41 min`, `1 h 04 min`. */
@Composable
fun durationText(duration: Duration): String {
    val minutes = duration.toMinutes()
    return if (minutes < MINUTES_IN_HOUR) {
        stringResource(R.string.panel_duration_minutes, minutes)
    } else {
        stringResource(
            R.string.panel_duration_hours,
            minutes / MINUTES_IN_HOUR,
            minutes % MINUTES_IN_HOUR,
        )
    }
}

/** A distance the way the panel writes it, in the chosen unit: `10.6 km`, `6.6 mi`. */
@Composable
fun distanceText(metres: Double): String {
    val unit = LocalDistanceUnit.current
    val format = when (unit) {
        DistanceUnit.KILOMETRES -> R.string.panel_distance_km
        DistanceUnit.MILES -> R.string.panel_distance_mi
    }
    return stringResource(format, String.format(Locale.ENGLISH, "%.1f", unit.fromMetres(metres)))
}

/** The days a period covers: `Sep 1 – 7`, or `Sep 30 – Oct 6` when it crosses a month. */
@Composable
fun periodText(from: LocalDate, to: LocalDate): String {
    val end = if (from.month == to.month) UI_PERIOD_DAY_OF_MONTH else UI_PERIOD_DAY
    return stringResource(
        R.string.panel_recent_period,
        from.format(UI_PERIOD_DAY),
        to.format(end),
    )
}

@PluralsRes
private fun ActivityType.countRes(): Int = when (this) {
    ActivityType.AMERICAN_FOOTBALL -> R.plurals.panel_count_american_football
    ActivityType.AUSTRALIAN_FOOTBALL -> R.plurals.panel_count_australian_football
    ActivityType.BADMINTON -> R.plurals.panel_count_badminton
    ActivityType.BASEBALL -> R.plurals.panel_count_baseball
    ActivityType.BASKETBALL -> R.plurals.panel_count_basketball
    ActivityType.BOOT_CAMP -> R.plurals.panel_count_boot_camp
    ActivityType.BOXING -> R.plurals.panel_count_boxing
    ActivityType.CALISTHENICS -> R.plurals.panel_count_calisthenics
    ActivityType.CLIMBING -> R.plurals.panel_count_climbing
    ActivityType.CRICKET -> R.plurals.panel_count_cricket
    ActivityType.CYCLING -> R.plurals.panel_count_cycling
    ActivityType.CYCLING_STATIONARY -> R.plurals.panel_count_cycling_stationary
    ActivityType.DANCING -> R.plurals.panel_count_dancing
    ActivityType.DIVING -> R.plurals.panel_count_diving
    ActivityType.ELLIPTICAL -> R.plurals.panel_count_elliptical
    ActivityType.EXERCISE_CLASS -> R.plurals.panel_count_exercise_class
    ActivityType.FENCING -> R.plurals.panel_count_fencing
    ActivityType.FRISBEE -> R.plurals.panel_count_frisbee
    ActivityType.GOLF -> R.plurals.panel_count_golf
    ActivityType.GUIDED_BREATHING -> R.plurals.panel_count_guided_breathing
    ActivityType.GYMNASTICS -> R.plurals.panel_count_gymnastics
    ActivityType.HANDBALL -> R.plurals.panel_count_handball
    ActivityType.HIIT -> R.plurals.panel_count_hiit
    ActivityType.HIKING -> R.plurals.panel_count_hiking
    ActivityType.ICE_HOCKEY -> R.plurals.panel_count_ice_hockey
    ActivityType.ICE_SKATING -> R.plurals.panel_count_ice_skating
    ActivityType.MARTIAL_ARTS -> R.plurals.panel_count_martial_arts
    ActivityType.PADDLING -> R.plurals.panel_count_paddling
    ActivityType.PARAGLIDING -> R.plurals.panel_count_paragliding
    ActivityType.PILATES -> R.plurals.panel_count_pilates
    ActivityType.RACQUETBALL -> R.plurals.panel_count_racquetball
    ActivityType.ROLLER_HOCKEY -> R.plurals.panel_count_roller_hockey
    ActivityType.ROWING -> R.plurals.panel_count_rowing
    ActivityType.ROWING_MACHINE -> R.plurals.panel_count_rowing_machine
    ActivityType.RUGBY -> R.plurals.panel_count_rugby
    ActivityType.RUNNING -> R.plurals.panel_count_running
    ActivityType.RUNNING_TREADMILL -> R.plurals.panel_count_running_treadmill
    ActivityType.SAILING -> R.plurals.panel_count_sailing
    ActivityType.SKATING -> R.plurals.panel_count_skating
    ActivityType.SKIING -> R.plurals.panel_count_skiing
    ActivityType.SNOWBOARDING -> R.plurals.panel_count_snowboarding
    ActivityType.SNOWSHOEING -> R.plurals.panel_count_snowshoeing
    ActivityType.SOCCER -> R.plurals.panel_count_soccer
    ActivityType.SOFTBALL -> R.plurals.panel_count_softball
    ActivityType.SQUASH -> R.plurals.panel_count_squash
    ActivityType.STAIR_CLIMBING -> R.plurals.panel_count_stair_climbing
    ActivityType.STAIR_CLIMBING_MACHINE -> R.plurals.panel_count_stair_climbing_machine
    ActivityType.STRENGTH_TRAINING -> R.plurals.panel_count_strength_training
    ActivityType.STRETCHING -> R.plurals.panel_count_stretching
    ActivityType.SURFING -> R.plurals.panel_count_surfing
    ActivityType.SWIMMING -> R.plurals.panel_count_swimming
    ActivityType.SWIMMING_OPEN_WATER -> R.plurals.panel_count_swimming_open_water
    ActivityType.TABLE_TENNIS -> R.plurals.panel_count_table_tennis
    ActivityType.TENNIS -> R.plurals.panel_count_tennis
    ActivityType.VOLLEYBALL -> R.plurals.panel_count_volleyball
    ActivityType.WALKING -> R.plurals.panel_count_walking
    ActivityType.WATER_POLO -> R.plurals.panel_count_water_polo
    ActivityType.WEIGHTLIFTING -> R.plurals.panel_count_weightlifting
    ActivityType.WHEELCHAIR -> R.plurals.panel_count_wheelchair
    ActivityType.YOGA -> R.plurals.panel_count_yoga
    ActivityType.UNKNOWN -> R.plurals.panel_count_workout
}

private const val MINUTES_IN_HOUR = 60
