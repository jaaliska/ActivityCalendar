package com.jaaliska.activitycalendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.jaaliska.activitycalendar.data.healthconnect.HealthConnectSyncWorker
import com.jaaliska.activitycalendar.ui.LocalDistanceUnit
import com.jaaliska.activitycalendar.ui.navigation.AppNavHost
import com.jaaliska.activitycalendar.ui.navigation.Destination
import com.jaaliska.activitycalendar.ui.openPrivacyPolicy
import com.jaaliska.activitycalendar.ui.theme.ActivityCalendarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val rationaleRequested = intent?.action in RATIONALE_ACTIONS
        if (rationaleRequested && savedInstanceState == null && openPrivacyPolicy()) {
            finish()
            return
        }
        enableEdgeToEdge()
        val container = (application as ActivityCalendarApp).container
        // Opening the app is what asks for a catch-up sync; a rotation is not a new opening.
        if (savedInstanceState == null) {
            container.syncHealthConnectOnOpen()
            HealthConnectSyncWorker.schedule(this)
        }
        // A rationale request lands here only when no browser could show the policy.
        val startDestination = if (rationaleRequested) {
            Destination.HEALTH_CONNECT
        } else {
            Destination.CALENDAR
        }
        setContent {
            val scheme by container.colorScheme.collectAsState()
            val distanceUnit by container.distanceUnit.collectAsState()
            ActivityCalendarTheme(scheme = scheme) {
                distanceUnit?.let { unit ->
                    CompositionLocalProvider(LocalDistanceUnit provides unit) {
                        AppNavHost(container, startDestination)
                    }
                }
            }
        }
    }

    private companion object {
        // Health Connect opens the app on these to show its privacy policy.
        val RATIONALE_ACTIONS = setOf(
            "androidx.health.ACTION_SHOW_PERMISSIONS_RATIONALE",
            "android.intent.action.VIEW_PERMISSION_USAGE",
        )
    }
}
