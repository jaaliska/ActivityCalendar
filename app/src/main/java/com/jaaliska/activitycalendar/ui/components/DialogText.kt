package com.jaaliska.activitycalendar.ui.components

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** The body of a dialog: scrolls when the dialog is taller than the screen leaves room for. */
@Composable
fun DialogText(text: String) {
    Text(text = text, modifier = Modifier.verticalScroll(rememberScrollState()))
}
