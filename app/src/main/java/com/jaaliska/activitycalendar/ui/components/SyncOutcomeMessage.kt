package com.jaaliska.activitycalendar.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.jaaliska.activitycalendar.R

/** What a synchronisation that [added] and [removed] that many workouts tells the user. */
@Composable
fun syncOutcomeMessage(added: Int, removed: Int): String {
    val addedText = pluralStringResource(R.plurals.health_connect_sync_added, added, added)
    val removedText = pluralStringResource(R.plurals.health_connect_sync_removed, removed, removed)
    return when {
        added == 0 && removed == 0 -> stringResource(R.string.health_connect_sync_up_to_date)
        removed == 0 -> addedText
        added == 0 -> removedText
        else -> stringResource(R.string.health_connect_sync_added_and_removed, addedText, removedText)
    }
}
