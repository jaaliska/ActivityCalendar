package com.jaaliska.activitycalendar.ui.settings

import android.app.Activity
import android.content.Intent
import android.os.Build
import com.jaaliska.activitycalendar.BuildConfig
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class ContactDeveloperTest {

    private val activity = Robolectric.buildActivity(Activity::class.java).setup().get()

    @Test
    fun `only email apps get a message to the developer with a subject`() {
        val intent = activity.contactDeveloperIntent()

        assertEquals(Intent.ACTION_SENDTO, intent.selector?.action)
        assertEquals("mailto:", intent.selector?.dataString)
        assertArrayEquals(arrayOf(DEVELOPER_EMAIL), intent.getStringArrayExtra(Intent.EXTRA_EMAIL))
        assertEquals("Activity Calendar feedback", intent.getStringExtra(Intent.EXTRA_SUBJECT))
    }

    @Test
    fun `body carries app version, Android version and phone model`() {
        val body = activity.contactDeveloperIntent().getStringExtra(Intent.EXTRA_TEXT).orEmpty()

        assertTrue(body.startsWith("\n"))
        assertTrue(body.contains("App version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"))
        assertTrue(body.contains("Android ${Build.VERSION.RELEASE}"))
        assertTrue(body.contains(Build.MODEL))
    }

    @Test
    fun `without an email app the call reports failure instead of crashing`() {
        shadowOf(activity.application).checkActivities(true)

        assertFalse(activity.contactDeveloper())
    }
}
