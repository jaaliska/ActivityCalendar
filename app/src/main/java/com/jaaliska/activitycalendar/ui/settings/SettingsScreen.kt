package com.jaaliska.activitycalendar.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.jaaliska.activitycalendar.R
import com.jaaliska.activitycalendar.ui.UI_DATE
import com.jaaliska.activitycalendar.ui.UI_FILE_DATE
import com.jaaliska.activitycalendar.domain.ColorSchemeChoice
import com.jaaliska.activitycalendar.domain.DistanceUnit
import com.jaaliska.activitycalendar.domain.healthconnect.ConnectionStatus
import com.jaaliska.activitycalendar.ui.components.DetailTopBar
import com.jaaliska.activitycalendar.ui.components.DialogText
import com.jaaliska.activitycalendar.ui.components.TextWithTrailing
import com.jaaliska.activitycalendar.ui.components.OnResume
import com.jaaliska.activitycalendar.ui.healthconnect.timeAgo
import com.jaaliska.activitycalendar.ui.openPrivacyPolicy
import com.jaaliska.activitycalendar.ui.theme.swatch
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onBack: () -> Unit,
    onImportClick: () -> Unit,
    onHealthConnectClick: () -> Unit,
    onColorSchemeClick: (ColorSchemeChoice) -> Unit,
    onDistanceUnitClick: (DistanceUnit) -> Unit,
    onDemoLoadClick: () -> Unit,
    onDemoRemoveClick: () -> Unit,
    onExport: (Uri) -> Unit,
    onMessageShown: () -> Unit,
    onScreenResumed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OnResume(onScreenResumed)

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val noEmailApp = stringResource(R.string.settings_contact_no_email_app, DEVELOPER_EMAIL)
    var confirmingDemo by rememberSaveable { mutableStateOf(false) }
    var confirmingDemoRemoval by rememberSaveable { mutableStateOf(false) }

    if (confirmingDemo) {
        DemoDialog(
            title = stringResource(R.string.settings_demo_confirm_title),
            text = stringResource(R.string.settings_demo_confirm_text),
            confirmText = stringResource(R.string.action_ok),
            onConfirm = {
                confirmingDemo = false
                onDemoLoadClick()
            },
            onDismiss = { confirmingDemo = false },
        )
    }
    if (confirmingDemoRemoval) {
        DemoDialog(
            title = stringResource(R.string.settings_demo_remove_title),
            text = stringResource(R.string.settings_demo_remove_text),
            confirmText = stringResource(R.string.settings_demo_remove),
            onConfirm = {
                confirmingDemoRemoval = false
                onDemoRemoveClick()
            },
            onDismiss = { confirmingDemoRemoval = false },
        )
    }
    val exportName = stringResource(R.string.settings_export_file_name, LocalDate.now().format(UI_FILE_DATE))
    val exportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(CSV_MIME_TYPE),
    ) { uri -> if (uri != null) onExport(uri) }

    MessageSnackbar(state.message, snackbarHostState, onMessageShown)

    Scaffold(
        modifier = modifier,
        topBar = { DetailTopBar(title = stringResource(R.string.settings_title), onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            SectionHeader(stringResource(R.string.settings_section_data))

            SettingsRow(
                title = stringResource(R.string.settings_import_title),
                subtitle = importSubtitle(state.lastImport),
                onClick = onImportClick,
            )
            RowDivider()
            SettingsRow(
                title = stringResource(R.string.settings_health_connect_title),
                subtitle = healthConnectSubtitle(state.healthConnect),
                onClick = onHealthConnectClick,
            )
            RowDivider()
            if (state.demoActivities == 0) {
                SettingsRow(
                    title = stringResource(R.string.settings_demo_title),
                    subtitle = stringResource(R.string.settings_demo_subtitle),
                    onClick = { confirmingDemo = true },
                    trailing = {},
                )
            } else {
                SettingsRow(
                    title = stringResource(R.string.settings_demo_loaded_title),
                    subtitle = pluralStringResource(
                        R.plurals.settings_demo_loaded_subtitle,
                        state.demoActivities,
                        state.demoActivities,
                    ),
                    trailing = {
                        TextButton(onClick = { confirmingDemoRemoval = true }) {
                            Text(stringResource(R.string.settings_demo_remove))
                        }
                    },
                )
            }

            RowDivider()
            SettingsRow(
                title = stringResource(R.string.settings_export_title),
                subtitle = stringResource(R.string.settings_export_subtitle),
                onClick = { exportPicker.launch(exportName) },
                trailing = {},
            )

            SectionHeader(stringResource(R.string.settings_section_appearance))

            SettingsRow(
                title = stringResource(R.string.settings_color_scheme_title),
                subtitle = stringResource(schemeName(state.colorScheme)),
                trailing = {
                    SchemeCircles(selected = state.colorScheme, onSelect = onColorSchemeClick)
                },
            )
            RowDivider()
            SettingsRow(
                title = stringResource(R.string.settings_distance_unit_title),
                subtitle = stringResource(unitName(state.distanceUnit)),
                trailing = {
                    UnitButtons(selected = state.distanceUnit, onSelect = onDistanceUnitClick)
                },
            )

            SectionHeader(stringResource(R.string.settings_section_about))

            SettingsRow(
                title = stringResource(R.string.settings_privacy_policy_title),
                subtitle = stringResource(R.string.settings_privacy_policy_subtitle),
                onClick = { context.openPrivacyPolicy() },
                trailing = {},
            )
            RowDivider()
            SettingsRow(
                title = stringResource(R.string.settings_contact_title),
                subtitle = stringResource(R.string.settings_contact_subtitle),
                onClick = {
                    if (!context.contactDeveloper()) {
                        scope.launch { snackbarHostState.showSnackbar(noEmailApp, duration = SnackbarDuration.Long) }
                    }
                },
                trailing = {},
            )
        }
    }
}

@Composable
private fun DemoDialog(
    title: String,
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { DialogText(text) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(confirmText) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun MessageSnackbar(
    message: SettingsMessage?,
    snackbarHostState: SnackbarHostState,
    onShown: () -> Unit,
) {
    val text = when (message) {
        is SettingsMessage.Exported -> pluralStringResource(
            R.plurals.settings_export_done,
            message.activities,
            message.activities,
        )

        SettingsMessage.ExportFailed -> stringResource(R.string.settings_export_failed)
        SettingsMessage.DemoFailed -> stringResource(R.string.demo_failed)
        null -> null
    }
    LaunchedEffect(message) {
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            onShown()
        }
    }
}

@Composable
private fun importSubtitle(lastImport: LocalDate?): String =
    if (lastImport == null) {
        stringResource(R.string.settings_import_never)
    } else {
        stringResource(R.string.settings_import_last, lastImport.format(UI_DATE))
    }

@Composable
private fun healthConnectSubtitle(status: ConnectionStatus): String = when (status) {
    is ConnectionStatus.Connected ->
        if (status.lastSync == null) {
            stringResource(R.string.health_connect_connected_status)
        } else {
            stringResource(R.string.settings_health_connect_connected, timeAgo(status.lastSync))
        }

    ConnectionStatus.Unavailable -> stringResource(R.string.settings_health_connect_unavailable)
    else -> stringResource(R.string.settings_health_connect_not_connected)
}

@Composable
private fun SectionHeader(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.BottomStart,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp),
        )
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    TextWithTrailing(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        trailing = {
            when {
                trailing != null -> trailing()
                onClick != null -> Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

@Composable
private fun SchemeCircles(
    selected: ColorSchemeChoice,
    onSelect: (ColorSchemeChoice) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        ColorSchemeChoice.entries.forEach { choice ->
            val name = stringResource(schemeName(choice))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color = choice.swatch)
                    .then(
                        if (choice != selected) {
                            Modifier
                        } else {
                            Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                        },
                    )
                    .clickable(onClickLabel = name) { onSelect(choice) }
                    .semantics { contentDescription = name },
            )
        }
    }
}

@StringRes
private fun schemeName(choice: ColorSchemeChoice): Int = when (choice) {
    ColorSchemeChoice.CRIMSON -> R.string.settings_color_scheme_crimson
    ColorSchemeChoice.BLUE -> R.string.settings_color_scheme_blue
    ColorSchemeChoice.ORANGE -> R.string.settings_color_scheme_orange
    ColorSchemeChoice.GREEN -> R.string.settings_color_scheme_green
}

@Composable
private fun UnitButtons(
    selected: DistanceUnit,
    onSelect: (DistanceUnit) -> Unit,
) {
    SingleChoiceSegmentedButtonRow {
        DistanceUnit.entries.forEachIndexed { index, unit ->
            val name = stringResource(unitName(unit))
            SegmentedButton(
                selected = unit == selected,
                onClick = { onSelect(unit) },
                shape = SegmentedButtonDefaults.itemShape(index, DistanceUnit.entries.size),
                icon = {},
                modifier = Modifier.semantics { contentDescription = name },
            ) {
                Text(stringResource(unitShortName(unit)))
            }
        }
    }
}

@StringRes
private fun unitName(unit: DistanceUnit): Int = when (unit) {
    DistanceUnit.KILOMETRES -> R.string.settings_distance_unit_kilometres
    DistanceUnit.MILES -> R.string.settings_distance_unit_miles
}

@StringRes
private fun unitShortName(unit: DistanceUnit): Int = when (unit) {
    DistanceUnit.KILOMETRES -> R.string.settings_distance_unit_kilometres_short
    DistanceUnit.MILES -> R.string.settings_distance_unit_miles_short
}

@Composable
private fun RowDivider() {
    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
}

private const val CSV_MIME_TYPE = "text/csv"
