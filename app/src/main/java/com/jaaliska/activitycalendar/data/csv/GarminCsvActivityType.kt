package com.jaaliska.activitycalendar.data.csv

import com.jaaliska.activitycalendar.domain.ActivityType

/**
 * What the `Activity Type` column of a Garmin export can say, by domain type, written the way
 * Garmin Connect shows it. The first name is the one an export writes.
 */
private val NAMES: Map<ActivityType, List<String>> = mapOf(
    ActivityType.AMERICAN_FOOTBALL to listOf("American Football"),
    ActivityType.AUSTRALIAN_FOOTBALL to listOf("Australian Football"),
    ActivityType.BADMINTON to listOf("Badminton"),
    ActivityType.BASEBALL to listOf("Baseball"),
    ActivityType.BASKETBALL to listOf("Basketball"),
    ActivityType.BOOT_CAMP to listOf("Boot Camp"),
    ActivityType.BOXING to listOf("Boxing"),
    ActivityType.CALISTHENICS to listOf("Calisthenics"),
    ActivityType.CLIMBING to listOf("Rock Climbing", "Indoor Climbing", "Bouldering", "Climbing"),
    ActivityType.CRICKET to listOf("Cricket"),
    ActivityType.CYCLING to listOf(
        "Cycling", "Road Cycling", "Gravel/Unpaved Cycling", "Mountain Biking", "eBike Ride",
    ),
    ActivityType.CYCLING_STATIONARY to listOf("Indoor Cycling", "Virtual Cycling"),
    ActivityType.DANCING to listOf("Dancing", "Dance"),
    ActivityType.DIVING to listOf(
        "Diving", "Single-Gas Diving", "Multi-Gas Diving", "Gauge Diving", "Apnea Diving",
    ),
    ActivityType.ELLIPTICAL to listOf("Elliptical"),
    ActivityType.EXERCISE_CLASS to listOf("Exercise Class"),
    ActivityType.FENCING to listOf("Fencing"),
    ActivityType.FRISBEE to listOf("Ultimate Disc", "Frisbee"),
    ActivityType.GOLF to listOf("Golf"),
    ActivityType.GUIDED_BREATHING to listOf("Breathwork"),
    ActivityType.GYMNASTICS to listOf("Gymnastics"),
    ActivityType.HANDBALL to listOf("Handball"),
    ActivityType.HIIT to listOf("HIIT"),
    ActivityType.HIKING to listOf("Hiking"),
    ActivityType.ICE_HOCKEY to listOf("Hockey", "Ice Hockey"),
    ActivityType.ICE_SKATING to listOf("Ice Skating"),
    ActivityType.MARTIAL_ARTS to listOf("Martial Arts", "Mixed Martial Arts"),
    ActivityType.PADDLING to listOf(
        "Kayaking", "Stand Up Paddleboarding", "Paddling", "Whitewater Kayaking/Rafting",
    ),
    ActivityType.PARAGLIDING to listOf("Paragliding"),
    ActivityType.PILATES to listOf("Pilates"),
    ActivityType.RACQUETBALL to listOf("Racquetball"),
    ActivityType.ROLLER_HOCKEY to listOf("Roller Hockey"),
    ActivityType.ROWING to listOf("Rowing"),
    ActivityType.ROWING_MACHINE to listOf("Indoor Rowing"),
    ActivityType.RUGBY to listOf("Rugby"),
    ActivityType.RUNNING to listOf("Running", "Trail Running"),
    ActivityType.RUNNING_TREADMILL to listOf("Treadmill Running", "Indoor Running", "Virtual Run"),
    ActivityType.SAILING to listOf("Sailing"),
    ActivityType.SKATING to listOf("Inline Skating", "Skating"),
    ActivityType.SKIING to listOf(
        "Skiing", "Resort Skiing", "Resort Skiing/Snowboarding", "Backcountry Skiing",
        "Cross Country Classic Ski", "Cross Country Skate Ski", "Skate Skiing",
    ),
    ActivityType.SNOWBOARDING to listOf("Snowboarding", "Resort Snowboarding"),
    ActivityType.SNOWSHOEING to listOf("Snowshoeing"),
    ActivityType.SOCCER to listOf("Soccer", "Football", "Indoor Soccer"),
    ActivityType.SOFTBALL to listOf("Softball"),
    ActivityType.SQUASH to listOf("Squash"),
    ActivityType.STAIR_CLIMBING to listOf("Floor Climbing", "Stair Climbing"),
    ActivityType.STAIR_CLIMBING_MACHINE to listOf("Stair Stepper"),
    ActivityType.STRENGTH_TRAINING to listOf("Strength Training", "Weight Training"),
    ActivityType.STRETCHING to listOf("Stretching"),
    ActivityType.SURFING to listOf("Surfing"),
    ActivityType.SWIMMING to listOf("Swimming", "Pool Swim", "Pool Swimming", "Lap Swimming"),
    ActivityType.SWIMMING_OPEN_WATER to listOf("Open Water Swimming", "Open Water Swim"),
    ActivityType.TABLE_TENNIS to listOf("Table Tennis", "Ping Pong"),
    ActivityType.TENNIS to listOf("Tennis"),
    ActivityType.VOLLEYBALL to listOf("Volleyball", "Indoor Volleyball", "Beach Volleyball"),
    ActivityType.WALKING to listOf("Walking", "Indoor Walking", "Casual Walking"),
    ActivityType.WATER_POLO to listOf("Water Polo"),
    ActivityType.WEIGHTLIFTING to listOf("Weightlifting"),
    ActivityType.WHEELCHAIR to listOf("Wheelchair Push Walk", "Wheelchair Push Run"),
    ActivityType.YOGA to listOf("Yoga"),
)

private val TYPES_BY_NAME: Map<String, ActivityType> =
    NAMES.flatMap { (type, names) -> names.map { it.lowercase() to type } }.toMap()

/**
 * Maps the `Activity Type` column of a Garmin export onto a domain type.
 *
 * @param raw the column value, `null` when the row has no such column
 * @return the domain type, [ActivityType.UNKNOWN] for anything not in English or not supported
 */
internal fun garminCsvActivityTypeOf(raw: String?): ActivityType =
    TYPES_BY_NAME[raw?.trim()?.lowercase()] ?: ActivityType.UNKNOWN

/**
 * Names a domain type the way a Garmin export does.
 *
 * @return the `Activity Type` value; [ActivityType.UNKNOWN] becomes `Other`, which reads back
 * as unknown again
 */
internal fun garminCsvNameOf(type: ActivityType): String = NAMES[type]?.first() ?: "Other"
