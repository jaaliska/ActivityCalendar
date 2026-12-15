package com.jaaliska.activitycalendar.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.jaaliska.activitycalendar.domain.ActivityType

/**
 * A group of activity types drawn in one colour: the colour tells the family, the icon tells the type.
 *
 * @property light the colour in the light theme
 * @property dark the colour in the dark theme
 */
enum class ActivityFamily(val light: Color, val dark: Color) {
    CARDIO(light = Color(0xFFEF6C00), dark = Color(0xFFF6AA6B)),
    OUTDOOR(light = Color(0xFF43A047), dark = Color(0xFF92C894)),
    RACKET(light = Color(0xFFC2185B), dark = Color(0xFFDC79A0)),
    TEAM(light = Color(0xFF006DCC), dark = Color(0xFF6BAAE1)),
    COMBAT(light = Color(0xFF546E7A), dark = Color(0xFF9CABB2)),
    WATER(light = Color(0xFF0097A7), dark = Color(0xFF6BC3CC)),
    STRENGTH(light = Color(0xFF5F433A), dark = Color(0xFFA2928D)),
    MIND(light = Color(0xFF2D3DA4), dark = Color(0xFF858ECA)),
    WORKOUT(light = Color(0xFFBF9F69), dark = Color(0xFFDAC7A8)),
}

/** The family whose colour this type is drawn in. */
val ActivityType.family: ActivityFamily
    get() = when (this) {
        ActivityType.RUNNING,
        ActivityType.RUNNING_TREADMILL,
        ActivityType.ELLIPTICAL,
        ActivityType.STAIR_CLIMBING,
        ActivityType.STAIR_CLIMBING_MACHINE,
        ActivityType.DANCING,
        ActivityType.CYCLING,
        ActivityType.CYCLING_STATIONARY,
        -> ActivityFamily.CARDIO
        ActivityType.WALKING,
        ActivityType.HIKING,
        ActivityType.CLIMBING,
        ActivityType.GOLF,
        ActivityType.PARAGLIDING,
        ActivityType.WHEELCHAIR,
        -> ActivityFamily.OUTDOOR
        ActivityType.BADMINTON,
        ActivityType.TENNIS,
        ActivityType.TABLE_TENNIS,
        ActivityType.SQUASH,
        ActivityType.RACQUETBALL,
        -> ActivityFamily.RACKET
        ActivityType.SOCCER,
        ActivityType.BASKETBALL,
        ActivityType.VOLLEYBALL,
        ActivityType.HANDBALL,
        ActivityType.ICE_HOCKEY,
        ActivityType.ROLLER_HOCKEY,
        ActivityType.RUGBY,
        ActivityType.AMERICAN_FOOTBALL,
        ActivityType.AUSTRALIAN_FOOTBALL,
        ActivityType.BASEBALL,
        ActivityType.SOFTBALL,
        ActivityType.CRICKET,
        ActivityType.FRISBEE,
        -> ActivityFamily.TEAM
        ActivityType.BOXING,
        ActivityType.MARTIAL_ARTS,
        ActivityType.FENCING,
        -> ActivityFamily.COMBAT
        ActivityType.SWIMMING,
        ActivityType.SWIMMING_OPEN_WATER,
        ActivityType.DIVING,
        ActivityType.WATER_POLO,
        ActivityType.ROWING,
        ActivityType.ROWING_MACHINE,
        ActivityType.PADDLING,
        ActivityType.SAILING,
        ActivityType.SURFING,
        ActivityType.SKIING,
        ActivityType.SNOWBOARDING,
        ActivityType.SNOWSHOEING,
        ActivityType.SKATING,
        ActivityType.ICE_SKATING,
        -> ActivityFamily.WATER
        ActivityType.STRENGTH_TRAINING,
        ActivityType.WEIGHTLIFTING,
        ActivityType.CALISTHENICS,
        ActivityType.HIIT,
        ActivityType.BOOT_CAMP,
        ActivityType.EXERCISE_CLASS,
        ActivityType.GYMNASTICS,
        -> ActivityFamily.STRENGTH
        ActivityType.YOGA,
        ActivityType.PILATES,
        ActivityType.STRETCHING,
        ActivityType.GUIDED_BREATHING,
        -> ActivityFamily.MIND
        ActivityType.UNKNOWN -> ActivityFamily.WORKOUT
    }

internal val LightActivityColors = ActivityFamily.entries.associateWith { it.light }

internal val DarkActivityColors = ActivityFamily.entries.associateWith { it.dark }

internal val LocalActivityColors =
    staticCompositionLocalOf<Map<ActivityFamily, Color>> { LightActivityColors }

/** The colour that tells [type] apart in the calendar, in the theme currently in use. */
@Composable
@ReadOnlyComposable
fun activityColor(type: ActivityType): Color = LocalActivityColors.current.getValue(type.family)
