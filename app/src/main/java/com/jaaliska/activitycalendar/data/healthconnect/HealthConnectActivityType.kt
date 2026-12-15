package com.jaaliska.activitycalendar.data.healthconnect

import androidx.health.connect.client.records.ExerciseSessionRecord
import com.jaaliska.activitycalendar.domain.ActivityType

/**
 * Version of [healthConnectActivityTypeOf]: raised whenever a Health Connect type starts mapping
 * onto a different domain type, so the stored history is read again.
 */
internal const val HEALTH_CONNECT_TYPE_MAPPING_VERSION = 2

/**
 * Maps the `exerciseType` of a Health Connect session onto a domain type.
 *
 * @param exerciseType one of the `EXERCISE_TYPE_*` values
 * @return the domain type, [ActivityType.UNKNOWN] for `EXERCISE_TYPE_OTHER_WORKOUT` and for
 * values this version of Health Connect does not know
 */
internal fun healthConnectActivityTypeOf(exerciseType: Int): ActivityType = when (exerciseType) {
    ExerciseSessionRecord.EXERCISE_TYPE_BADMINTON -> ActivityType.BADMINTON
    ExerciseSessionRecord.EXERCISE_TYPE_BASEBALL -> ActivityType.BASEBALL
    ExerciseSessionRecord.EXERCISE_TYPE_BASKETBALL -> ActivityType.BASKETBALL
    ExerciseSessionRecord.EXERCISE_TYPE_BIKING -> ActivityType.CYCLING
    ExerciseSessionRecord.EXERCISE_TYPE_BIKING_STATIONARY -> ActivityType.CYCLING_STATIONARY
    ExerciseSessionRecord.EXERCISE_TYPE_BOOT_CAMP -> ActivityType.BOOT_CAMP
    ExerciseSessionRecord.EXERCISE_TYPE_BOXING -> ActivityType.BOXING
    ExerciseSessionRecord.EXERCISE_TYPE_CALISTHENICS -> ActivityType.CALISTHENICS
    ExerciseSessionRecord.EXERCISE_TYPE_CRICKET -> ActivityType.CRICKET
    ExerciseSessionRecord.EXERCISE_TYPE_DANCING -> ActivityType.DANCING
    ExerciseSessionRecord.EXERCISE_TYPE_ELLIPTICAL -> ActivityType.ELLIPTICAL
    ExerciseSessionRecord.EXERCISE_TYPE_EXERCISE_CLASS -> ActivityType.EXERCISE_CLASS
    ExerciseSessionRecord.EXERCISE_TYPE_FENCING -> ActivityType.FENCING
    ExerciseSessionRecord.EXERCISE_TYPE_FOOTBALL_AMERICAN -> ActivityType.AMERICAN_FOOTBALL
    ExerciseSessionRecord.EXERCISE_TYPE_FOOTBALL_AUSTRALIAN -> ActivityType.AUSTRALIAN_FOOTBALL
    ExerciseSessionRecord.EXERCISE_TYPE_FRISBEE_DISC -> ActivityType.FRISBEE
    ExerciseSessionRecord.EXERCISE_TYPE_GOLF -> ActivityType.GOLF
    ExerciseSessionRecord.EXERCISE_TYPE_GUIDED_BREATHING -> ActivityType.GUIDED_BREATHING
    ExerciseSessionRecord.EXERCISE_TYPE_GYMNASTICS -> ActivityType.GYMNASTICS
    ExerciseSessionRecord.EXERCISE_TYPE_HANDBALL -> ActivityType.HANDBALL
    ExerciseSessionRecord.EXERCISE_TYPE_HIGH_INTENSITY_INTERVAL_TRAINING -> ActivityType.HIIT
    ExerciseSessionRecord.EXERCISE_TYPE_HIKING -> ActivityType.HIKING
    ExerciseSessionRecord.EXERCISE_TYPE_ICE_HOCKEY -> ActivityType.ICE_HOCKEY
    ExerciseSessionRecord.EXERCISE_TYPE_ICE_SKATING -> ActivityType.ICE_SKATING
    ExerciseSessionRecord.EXERCISE_TYPE_MARTIAL_ARTS -> ActivityType.MARTIAL_ARTS
    ExerciseSessionRecord.EXERCISE_TYPE_PADDLING -> ActivityType.PADDLING
    ExerciseSessionRecord.EXERCISE_TYPE_PARAGLIDING -> ActivityType.PARAGLIDING
    ExerciseSessionRecord.EXERCISE_TYPE_PILATES -> ActivityType.PILATES
    ExerciseSessionRecord.EXERCISE_TYPE_RACQUETBALL -> ActivityType.RACQUETBALL
    ExerciseSessionRecord.EXERCISE_TYPE_ROCK_CLIMBING -> ActivityType.CLIMBING
    ExerciseSessionRecord.EXERCISE_TYPE_ROLLER_HOCKEY -> ActivityType.ROLLER_HOCKEY
    ExerciseSessionRecord.EXERCISE_TYPE_ROWING -> ActivityType.ROWING
    ExerciseSessionRecord.EXERCISE_TYPE_ROWING_MACHINE -> ActivityType.ROWING_MACHINE
    ExerciseSessionRecord.EXERCISE_TYPE_RUGBY -> ActivityType.RUGBY
    ExerciseSessionRecord.EXERCISE_TYPE_RUNNING -> ActivityType.RUNNING
    ExerciseSessionRecord.EXERCISE_TYPE_RUNNING_TREADMILL -> ActivityType.RUNNING_TREADMILL
    ExerciseSessionRecord.EXERCISE_TYPE_SAILING -> ActivityType.SAILING
    ExerciseSessionRecord.EXERCISE_TYPE_SCUBA_DIVING -> ActivityType.DIVING
    ExerciseSessionRecord.EXERCISE_TYPE_SKATING -> ActivityType.SKATING
    ExerciseSessionRecord.EXERCISE_TYPE_SKIING -> ActivityType.SKIING
    ExerciseSessionRecord.EXERCISE_TYPE_SNOWBOARDING -> ActivityType.SNOWBOARDING
    ExerciseSessionRecord.EXERCISE_TYPE_SNOWSHOEING -> ActivityType.SNOWSHOEING
    ExerciseSessionRecord.EXERCISE_TYPE_SOCCER -> ActivityType.SOCCER
    ExerciseSessionRecord.EXERCISE_TYPE_SOFTBALL -> ActivityType.SOFTBALL
    ExerciseSessionRecord.EXERCISE_TYPE_SQUASH -> ActivityType.SQUASH
    ExerciseSessionRecord.EXERCISE_TYPE_STAIR_CLIMBING -> ActivityType.STAIR_CLIMBING
    ExerciseSessionRecord.EXERCISE_TYPE_STAIR_CLIMBING_MACHINE -> ActivityType.STAIR_CLIMBING_MACHINE
    ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING -> ActivityType.STRENGTH_TRAINING
    ExerciseSessionRecord.EXERCISE_TYPE_STRETCHING -> ActivityType.STRETCHING
    ExerciseSessionRecord.EXERCISE_TYPE_SURFING -> ActivityType.SURFING
    ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER -> ActivityType.SWIMMING_OPEN_WATER
    ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL -> ActivityType.SWIMMING
    ExerciseSessionRecord.EXERCISE_TYPE_TABLE_TENNIS -> ActivityType.TABLE_TENNIS
    ExerciseSessionRecord.EXERCISE_TYPE_TENNIS -> ActivityType.TENNIS
    ExerciseSessionRecord.EXERCISE_TYPE_VOLLEYBALL -> ActivityType.VOLLEYBALL
    ExerciseSessionRecord.EXERCISE_TYPE_WALKING -> ActivityType.WALKING
    ExerciseSessionRecord.EXERCISE_TYPE_WATER_POLO -> ActivityType.WATER_POLO
    ExerciseSessionRecord.EXERCISE_TYPE_WEIGHTLIFTING -> ActivityType.WEIGHTLIFTING
    ExerciseSessionRecord.EXERCISE_TYPE_WHEELCHAIR -> ActivityType.WHEELCHAIR
    ExerciseSessionRecord.EXERCISE_TYPE_YOGA -> ActivityType.YOGA
    else -> ActivityType.UNKNOWN
}
