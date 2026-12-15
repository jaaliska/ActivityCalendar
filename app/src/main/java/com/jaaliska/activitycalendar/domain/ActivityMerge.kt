package com.jaaliska.activitycalendar.domain

import java.time.LocalDateTime

/** Sources ordered by how much their title is trusted, the most trusted one first. */
private val TITLE_SOURCES = listOf(
    ActivitySourceType.GARMIN_CSV,
    ActivitySourceType.HEALTH_CONNECT,
)

/** Sources ordered by how much their type is trusted, the most trusted one first. */
private val TYPE_SOURCES = listOf(
    ActivitySourceType.HEALTH_CONNECT,
    ActivitySourceType.GARMIN_CSV,
)

/** Sources ordered by how much their duration and distance are trusted, the most trusted one first. */
private val MEASUREMENT_SOURCES = listOf(
    ActivitySourceType.HEALTH_CONNECT,
    ActivitySourceType.GARMIN_CSV,
)

/**
 * Combines two records of the same activity into one, taking every field from the source
 * that is trusted with it. A missing value always loses to a present one, however the
 * sources rank; for the type, [ActivityType.UNKNOWN] counts as missing. When both records
 * come from one source, [other] wins: it is the newer word of that source. Identity of the
 * record — its id, source and source id — stays as it is here.
 *
 * @param other the same activity as told later, by another source or by the same one
 * @throws IllegalArgumentException if [other] starts at another time
 */
fun Activity.mergeWith(other: Activity): Activity {
    require(startTimeLocal == other.startTimeLocal) {
        "activities of different start time cannot be merged"
    }
    return copy(
        type = choose(other, TYPE_SOURCES) { it.type.takeIf { t -> t != ActivityType.UNKNOWN } }
            ?: type,
        duration = choose(other, MEASUREMENT_SOURCES) { it.duration.takeIf { d -> !d.isZero } }
            ?: duration,
        distanceMeters = choose(other, MEASUREMENT_SOURCES) { it.distanceMeters },
        title = choose(other, TITLE_SOURCES) { it.title?.takeIf(String::isNotBlank) },
    )
}

/**
 * Folds the records of one and the same activity into one, keeping the order of first
 * appearance. What wins in a fold is what [mergeWith] says.
 */
fun List<Activity>.mergeDuplicates(): List<Activity> {
    val byStart = LinkedHashMap<LocalDateTime, Activity>(size)
    forEach { activity ->
        val kept = byStart[activity.startTimeLocal]
        byStart[activity.startTimeLocal] = kept?.mergeWith(activity) ?: activity
    }
    return byStart.values.toList()
}

/**
 * Reads one field off the record whose source is trusted with it, [other] on a tie;
 * `null` if neither has it.
 */
private fun <T> Activity.choose(
    other: Activity,
    priority: List<ActivitySourceType>,
    value: (Activity) -> T?,
): T? {
    val own = value(this)
    val theirs = value(other)
    if (own == null) return theirs
    if (theirs == null) return own
    return if (priority.rankOf(source) < priority.rankOf(other.source)) own else theirs
}

/** An unlisted source is trusted least: a source nobody ranked cannot outrank a ranked one. */
private fun List<ActivitySourceType>.rankOf(source: ActivitySourceType): Int =
    indexOf(source).takeIf { it >= 0 } ?: Int.MAX_VALUE
