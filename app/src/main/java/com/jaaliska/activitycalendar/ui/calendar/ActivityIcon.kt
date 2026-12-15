package com.jaaliska.activitycalendar.ui.calendar

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.jaaliska.activitycalendar.R
import com.jaaliska.activitycalendar.domain.ActivityType
import com.jaaliska.activitycalendar.ui.theme.activityColor

/** The mark that tells an activity's type apart: its own glyph in its own colour. */
@Composable
fun ActivityIcon(
    type: ActivityType,
    size: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = stringResource(type.labelRes()),
) {
    Image(
        painter = painterResource(type.iconRes()),
        contentDescription = contentDescription,
        colorFilter = ColorFilter.tint(activityColor(type)),
        modifier = modifier
            .size(size)
            .scale(type.opticalScale()),
    )
}

@DrawableRes
private fun ActivityType.iconRes(): Int = when (this) {
    ActivityType.AMERICAN_FOOTBALL -> R.drawable.ic_activity_american_football
    ActivityType.AUSTRALIAN_FOOTBALL -> R.drawable.ic_activity_australian_football
    ActivityType.BADMINTON -> R.drawable.ic_activity_badminton
    ActivityType.BASEBALL -> R.drawable.ic_activity_baseball
    ActivityType.BASKETBALL -> R.drawable.ic_activity_basketball
    ActivityType.BOOT_CAMP -> R.drawable.ic_activity_boot_camp
    ActivityType.BOXING -> R.drawable.ic_activity_boxing
    ActivityType.CALISTHENICS -> R.drawable.ic_activity_calisthenics
    ActivityType.CLIMBING -> R.drawable.ic_activity_climbing
    ActivityType.CRICKET -> R.drawable.ic_activity_cricket
    ActivityType.CYCLING -> R.drawable.ic_activity_cycling
    ActivityType.CYCLING_STATIONARY -> R.drawable.ic_activity_cycling_stationary
    ActivityType.DANCING -> R.drawable.ic_activity_dancing
    ActivityType.DIVING -> R.drawable.ic_activity_diving
    ActivityType.ELLIPTICAL -> R.drawable.ic_activity_elliptical
    ActivityType.EXERCISE_CLASS -> R.drawable.ic_activity_exercise_class
    ActivityType.FENCING -> R.drawable.ic_activity_fencing
    ActivityType.FRISBEE -> R.drawable.ic_activity_frisbee
    ActivityType.GOLF -> R.drawable.ic_activity_golf
    ActivityType.GUIDED_BREATHING -> R.drawable.ic_activity_guided_breathing
    ActivityType.GYMNASTICS -> R.drawable.ic_activity_gymnastics
    ActivityType.HANDBALL -> R.drawable.ic_activity_handball
    ActivityType.HIIT -> R.drawable.ic_activity_hiit
    ActivityType.HIKING -> R.drawable.ic_activity_hiking
    ActivityType.ICE_HOCKEY -> R.drawable.ic_activity_ice_hockey
    ActivityType.ICE_SKATING -> R.drawable.ic_activity_skating
    ActivityType.MARTIAL_ARTS -> R.drawable.ic_activity_martial_arts
    ActivityType.PADDLING -> R.drawable.ic_activity_paddling
    ActivityType.PARAGLIDING -> R.drawable.ic_activity_paragliding
    ActivityType.PILATES -> R.drawable.ic_activity_pilates
    ActivityType.RACQUETBALL -> R.drawable.ic_activity_racquetball
    ActivityType.ROLLER_HOCKEY -> R.drawable.ic_activity_ice_hockey
    ActivityType.ROWING -> R.drawable.ic_activity_rowing
    ActivityType.ROWING_MACHINE -> R.drawable.ic_activity_rowing_machine
    ActivityType.RUGBY -> R.drawable.ic_activity_rugby
    ActivityType.RUNNING -> R.drawable.ic_activity_running
    ActivityType.RUNNING_TREADMILL -> R.drawable.ic_activity_running_treadmill
    ActivityType.SAILING -> R.drawable.ic_activity_sailing
    ActivityType.SKATING -> R.drawable.ic_activity_skating
    ActivityType.SKIING -> R.drawable.ic_activity_skiing
    ActivityType.SNOWBOARDING -> R.drawable.ic_activity_snowboarding
    ActivityType.SNOWSHOEING -> R.drawable.ic_activity_snowshoeing
    ActivityType.SOCCER -> R.drawable.ic_activity_soccer
    ActivityType.SOFTBALL -> R.drawable.ic_activity_softball
    ActivityType.SQUASH -> R.drawable.ic_activity_squash
    ActivityType.STAIR_CLIMBING -> R.drawable.ic_activity_stair_climbing
    ActivityType.STAIR_CLIMBING_MACHINE -> R.drawable.ic_activity_stair_climbing
    ActivityType.STRENGTH_TRAINING -> R.drawable.ic_activity_strength_training
    ActivityType.STRETCHING -> R.drawable.ic_activity_stretching
    ActivityType.SURFING -> R.drawable.ic_activity_surfing
    ActivityType.SWIMMING -> R.drawable.ic_activity_swimming
    ActivityType.SWIMMING_OPEN_WATER -> R.drawable.ic_activity_swimming
    ActivityType.TABLE_TENNIS -> R.drawable.ic_activity_table_tennis
    ActivityType.TENNIS -> R.drawable.ic_activity_tennis
    ActivityType.VOLLEYBALL -> R.drawable.ic_activity_volleyball
    ActivityType.WALKING -> R.drawable.ic_activity_walking
    ActivityType.WATER_POLO -> R.drawable.ic_activity_water_polo
    ActivityType.WEIGHTLIFTING -> R.drawable.ic_activity_weightlifting
    ActivityType.WHEELCHAIR -> R.drawable.ic_activity_wheelchair
    ActivityType.YOGA -> R.drawable.ic_activity_yoga
    ActivityType.UNKNOWN -> R.drawable.ic_activity_unknown
}

// The name the interface gives the type; UNKNOWN is called Workout there.
@StringRes
internal fun ActivityType.labelRes(): Int = when (this) {
    ActivityType.AMERICAN_FOOTBALL -> R.string.activity_american_football
    ActivityType.AUSTRALIAN_FOOTBALL -> R.string.activity_australian_football
    ActivityType.BADMINTON -> R.string.activity_badminton
    ActivityType.BASEBALL -> R.string.activity_baseball
    ActivityType.BASKETBALL -> R.string.activity_basketball
    ActivityType.BOOT_CAMP -> R.string.activity_boot_camp
    ActivityType.BOXING -> R.string.activity_boxing
    ActivityType.CALISTHENICS -> R.string.activity_calisthenics
    ActivityType.CLIMBING -> R.string.activity_climbing
    ActivityType.CRICKET -> R.string.activity_cricket
    ActivityType.CYCLING -> R.string.activity_cycling
    ActivityType.CYCLING_STATIONARY -> R.string.activity_cycling_stationary
    ActivityType.DANCING -> R.string.activity_dancing
    ActivityType.DIVING -> R.string.activity_diving
    ActivityType.ELLIPTICAL -> R.string.activity_elliptical
    ActivityType.EXERCISE_CLASS -> R.string.activity_exercise_class
    ActivityType.FENCING -> R.string.activity_fencing
    ActivityType.FRISBEE -> R.string.activity_frisbee
    ActivityType.GOLF -> R.string.activity_golf
    ActivityType.GUIDED_BREATHING -> R.string.activity_guided_breathing
    ActivityType.GYMNASTICS -> R.string.activity_gymnastics
    ActivityType.HANDBALL -> R.string.activity_handball
    ActivityType.HIIT -> R.string.activity_hiit
    ActivityType.HIKING -> R.string.activity_hiking
    ActivityType.ICE_HOCKEY -> R.string.activity_ice_hockey
    ActivityType.ICE_SKATING -> R.string.activity_ice_skating
    ActivityType.MARTIAL_ARTS -> R.string.activity_martial_arts
    ActivityType.PADDLING -> R.string.activity_paddling
    ActivityType.PARAGLIDING -> R.string.activity_paragliding
    ActivityType.PILATES -> R.string.activity_pilates
    ActivityType.RACQUETBALL -> R.string.activity_racquetball
    ActivityType.ROLLER_HOCKEY -> R.string.activity_roller_hockey
    ActivityType.ROWING -> R.string.activity_rowing
    ActivityType.ROWING_MACHINE -> R.string.activity_rowing_machine
    ActivityType.RUGBY -> R.string.activity_rugby
    ActivityType.RUNNING -> R.string.activity_running
    ActivityType.RUNNING_TREADMILL -> R.string.activity_running_treadmill
    ActivityType.SAILING -> R.string.activity_sailing
    ActivityType.SKATING -> R.string.activity_skating
    ActivityType.SKIING -> R.string.activity_skiing
    ActivityType.SNOWBOARDING -> R.string.activity_snowboarding
    ActivityType.SNOWSHOEING -> R.string.activity_snowshoeing
    ActivityType.SOCCER -> R.string.activity_soccer
    ActivityType.SOFTBALL -> R.string.activity_softball
    ActivityType.SQUASH -> R.string.activity_squash
    ActivityType.STAIR_CLIMBING -> R.string.activity_stair_climbing
    ActivityType.STAIR_CLIMBING_MACHINE -> R.string.activity_stair_climbing_machine
    ActivityType.STRENGTH_TRAINING -> R.string.activity_strength_training
    ActivityType.STRETCHING -> R.string.activity_stretching
    ActivityType.SURFING -> R.string.activity_surfing
    ActivityType.SWIMMING -> R.string.activity_swimming
    ActivityType.SWIMMING_OPEN_WATER -> R.string.activity_swimming_open_water
    ActivityType.TABLE_TENNIS -> R.string.activity_table_tennis
    ActivityType.TENNIS -> R.string.activity_tennis
    ActivityType.VOLLEYBALL -> R.string.activity_volleyball
    ActivityType.WALKING -> R.string.activity_walking
    ActivityType.WATER_POLO -> R.string.activity_water_polo
    ActivityType.WEIGHTLIFTING -> R.string.activity_weightlifting
    ActivityType.WHEELCHAIR -> R.string.activity_wheelchair
    ActivityType.YOGA -> R.string.activity_yoga
    ActivityType.UNKNOWN -> R.string.activity_workout
}

private fun ActivityType.opticalScale(): Float = when (this) {
    ActivityType.BADMINTON -> 1.30f
    ActivityType.CALISTHENICS -> 1.20f
    ActivityType.ROWING_MACHINE -> 1.15f
    ActivityType.PILATES -> 1.10f
    ActivityType.CRICKET,
    ActivityType.PARAGLIDING,
    ActivityType.RACQUETBALL,
    ActivityType.UNKNOWN,
    -> 0.85f
    ActivityType.GUIDED_BREATHING -> 0.84f
    else -> 1f
}
