package com.jaaliska.activitycalendar.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.jaaliska.activitycalendar.domain.DistanceUnit

/** The unit every distance on screen is written in. */
val LocalDistanceUnit = staticCompositionLocalOf { DistanceUnit.KILOMETRES }
