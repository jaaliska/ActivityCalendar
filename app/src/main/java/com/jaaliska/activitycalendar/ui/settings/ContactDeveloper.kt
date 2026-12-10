package com.jaaliska.activitycalendar.ui.settings

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.net.toUri
import com.jaaliska.activitycalendar.BuildConfig
import com.jaaliska.activitycalendar.R

/** The address that "Contact the developer" writes to. */
const val DEVELOPER_EMAIL = "support@amberfox.dev"

/** Opens the email app with a message to the developer. Returns false when no app on the phone can send it. */
fun Context.contactDeveloper(): Boolean = runCatching {
    startActivity(contactDeveloperIntent())
}.isSuccess

/**
 * Builds an email to the developer: recipient, subject, and a body that leaves room for the
 * user's text above the app version, Android version and phone model.
 */
fun Context.contactDeveloperIntent(): Intent {
    val details = getString(
        R.string.contact_details,
        BuildConfig.VERSION_NAME,
        BuildConfig.VERSION_CODE,
        Build.VERSION.RELEASE,
        phoneModel(),
    )
    return Intent(Intent.ACTION_SEND)
        .putExtra(Intent.EXTRA_EMAIL, arrayOf(DEVELOPER_EMAIL))
        .putExtra(Intent.EXTRA_SUBJECT, getString(R.string.contact_subject))
        .putExtra(Intent.EXTRA_TEXT, "\n\n\n---\n$details")
        .apply { selector = Intent(Intent.ACTION_SENDTO, "mailto:".toUri()) }
}

private fun phoneModel(): String {
    val manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
    return if (Build.MODEL.startsWith(Build.MANUFACTURER, ignoreCase = true)) {
        Build.MODEL
    } else {
        "$manufacturer ${Build.MODEL}"
    }
}
