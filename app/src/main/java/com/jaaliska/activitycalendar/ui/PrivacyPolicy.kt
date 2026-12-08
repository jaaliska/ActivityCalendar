package com.jaaliska.activitycalendar.ui

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/** Opens the privacy policy in a browser. Returns false when no app on the phone can show it. */
fun Context.openPrivacyPolicy(): Boolean = runCatching {
    startActivity(Intent(Intent.ACTION_VIEW, PRIVACY_POLICY_URL.toUri()))
}.isSuccess

private const val PRIVACY_POLICY_URL = "https://amberfox.dev/activity-calendar/privacy"
