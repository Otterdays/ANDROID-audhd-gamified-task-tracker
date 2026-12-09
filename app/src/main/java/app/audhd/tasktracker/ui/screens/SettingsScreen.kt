package app.audhd.tasktracker.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.audhd.tasktracker.R
import app.audhd.tasktracker.domain.model.RewardLevel
import app.audhd.tasktracker.domain.model.SensorySettings
import app.audhd.tasktracker.domain.model.ThemeChoice
import app.audhd.tasktracker.notifications.AndroidReminderScheduler
import app.audhd.tasktracker.ui.components.formatMinuteOfDay

/**
 * Settings screen — Sensory & Accessibility placed first (docs/02 §13, SR-6, PR-1..PR-3, NC-1).
 * Uses full-width switches and discrete buttons rather than fine-motor sliders.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: SensorySettings,
    exportPreview: String?,
    onUpdateSettings: ((SensorySettings) -> SensorySettings) -> Unit,
    onResetSensory: () -> Unit,
    onExportData: () -> Unit,
    onDismissExport: () -> Unit,
    onDeleteAllData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var confirmDeleteAll by rememberSaveable { mutableStateOf(false) }
    var exportStatusMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            onUpdateSettings { it.copy(remindersEnabled = true) }
        }
    }

    val createExportDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val content = exportPreview
        if (uri != null && content != null) {
            val saved = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(content.toByteArray(Charsets.UTF_8))
                }
            }.isSuccess
            exportStatusMessage = if (saved) "Saved JSON file." else "Could not write file."
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "sensory-section") {
            SettingsCard(title = "Sensory and accessibility") {
                SettingToggleRow(
                    title = "Calm / Quiet mode",
                    subtitle = "Softens accent surfaces, hides reward chips, reduces motion, and keeps sound and haptics off.",
                    checked = settings.calmMode,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(calmMode = checked) } },
                )
                SettingToggleRow(
                    title = "Reduced motion",
                    subtitle = "Uses instant cuts instead of transitions. Always respects Android Remove Animations.",
                    checked = settings.reducedMotion,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(reducedMotion = checked) } },
                )
                SettingToggleRow(
                    title = "Simple layout",
                    subtitle = "Adds extra card spacing and hides secondary counters.",
                    checked = settings.simpleLayout,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(simpleLayout = checked) } },
                )
                SettingToggleRow(
                    title = "Completion sounds",
                    subtitle = "Off by default. Visual feedback always stays on.",
                    checked = settings.soundsEnabled,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(soundsEnabled = checked) } },
                )
                SettingToggleRow(
                    title = "Haptic feedback",
                    subtitle = "Off by default. Never used as the only signal.",
                    checked = settings.hapticsEnabled,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(hapticsEnabled = checked) } },
                )
                SettingToggleRow(
                    title = "Show daily energy check-in",
                    subtitle = "Optional Low / OK / Good chips on Today.",
                    checked = settings.showEnergyCheckIn,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(showEnergyCheckIn = checked) } },
                )
                SettingToggleRow(
                    title = "Use system font (Roboto)",
                    subtitle = "Switch from Atkinson Hyperlegible Next to your device default sans.",
                    checked = settings.useSystemFont,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(useSystemFont = checked) } },
                )

                Text(
                    text = "Theme and contrast",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val themes = listOf(
                        ThemeChoice.FOLLOW_SYSTEM to "Follow system",
                        ThemeChoice.LIGHT to "Light",
                        ThemeChoice.DARK to "Dark",
                        ThemeChoice.HIGH_CONTRAST_LIGHT to "High contrast light",
                        ThemeChoice.HIGH_CONTRAST_DARK to "High contrast dark",
                    )
                    themes.forEach { (choice, label) ->
                        FilterChip(
                            selected = settings.themeChoice == choice,
                            onClick = { onUpdateSettings { it.copy(themeChoice = choice) } },
                            label = { Text(label) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }

                SettingToggleRow(
                    title = "Use Android wallpaper colors",
                    subtitle = "Off by default so sensory-tested hues stay predictable.",
                    checked = settings.useWallpaperColors,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(useWallpaperColors = checked) } },
                )

                Text(
                    text = "Today visible task cap",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(2 to "2", 3 to "3", 4 to "4", 5 to "5", 0 to "No cap").forEach { (cap, label) ->
                        FilterChip(
                            selected = settings.todayCapOk == cap,
                            onClick = { onUpdateSettings { it.copy(todayCapOk = cap) } },
                            label = { Text(label) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }

                OutlinedButton(
                    onClick = onResetSensory,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("Reset sensory defaults")
                }
            }
        }

        item(key = "rewards-section") {
            SettingsCard(title = "Optional light rewards") {
                Text(
                    text = "Core task tracking always works with rewards off. Progress never resets.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        RewardLevel.OFF to "Off",
                        RewardLevel.MINIMAL to "Minimal",
                        RewardLevel.LIGHT to "Light (points + badges)",
                    ).forEach { (level, label) ->
                        FilterChip(
                            selected = settings.rewardLevel == level,
                            onClick = { onUpdateSettings { it.copy(rewardLevel = level) } },
                            label = { Text(label) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }
        }

        item(key = "reminders-section") {
            SettingsCard(title = "Reminders and quiet hours") {
                Text(
                    text = "Off by default. Silent notification channels with zero missed-day or streak reminders.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SettingToggleRow(
                    title = "Enable optional reminders",
                    subtitle = "Only sends a single reminder for tasks or routines where you turn it on.",
                    checked = settings.remindersEnabled,
                    onCheckedChange = { enabled ->
                        if (!enabled) {
                            onUpdateSettings { it.copy(remindersEnabled = false) }
                        } else if (AndroidReminderScheduler.hasNotificationPermission(context)) {
                            onUpdateSettings { it.copy(remindersEnabled = true) }
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onUpdateSettings { it.copy(remindersEnabled = true) }
                        }
                    },
                )
                SettingToggleRow(
                    title = "Quiet hours (${formatMinuteOfDay(settings.quietStartMinute)} \u2192 ${formatMinuteOfDay(settings.quietEndMinute)})",
                    subtitle = "Never send reminders during overnight quiet hours.",
                    checked = settings.quietHoursEnabled,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(quietHoursEnabled = checked) } },
                )
                SettingToggleRow(
                    title = "Hide task text on lock screen",
                    subtitle = "Shows a generic reminder label when your phone is locked.",
                    checked = settings.hideReminderTextOnLockScreen,
                    onCheckedChange = { checked ->
                        onUpdateSettings { it.copy(hideReminderTextOnLockScreen = checked) }
                    },
                )
            }
        }

        item(key = "privacy-section") {
            SettingsCard(title = "Privacy and local data") {
                Text(
                    text = "Stored offline on this device. No account, no ads, no analytics, and no diagnosis questions.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onExportData,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("Export local JSON")
                    }
                    OutlinedButton(
                        onClick = { confirmDeleteAll = true },
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("Delete all local data")
                    }
                }
            }
        }

        item(key = "about-section") {
            SettingsCard(title = "About") {
                Text(
                    text = stringResource(R.string.non_clinical_notice),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Accessibility target: WCAG 2.2 AA and Android accessibility best practices (pre-release hypothesis; not yet tested or certified).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (exportPreview != null) {
        AlertDialog(
            onDismissRequest = {
                exportStatusMessage = null
                onDismissExport()
            },
            title = { Text("Local JSON export") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    exportStatusMessage?.let { status ->
                        Text(
                            text = status,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = exportPreview,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .heightIn(max = 280.dp)
                            .verticalScroll(rememberScrollState()),
                    )
                }
            },
            confirmButton = {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(ClipData.newPlainText("Waymark export", exportPreview))
                            exportStatusMessage = "Copied JSON to clipboard."
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("Copy JSON")
                    }
                    OutlinedButton(
                        onClick = { createExportDocumentLauncher.launch("waymark-export.json") },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("Save file")
                    }
                    Button(
                        onClick = {
                            exportStatusMessage = null
                            onDismissExport()
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("Done")
                    }
                }
            },
        )
    }

    if (confirmDeleteAll) {
        AlertDialog(
            onDismissRequest = { confirmDeleteAll = false },
            title = { Text("Delete all local data?") },
            text = {
                Text("This removes all tasks, routines, effort history, and sensory settings stored on this device. This cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDeleteAll = false
                        onDeleteAllData()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Delete all")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteAll = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            content()
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
