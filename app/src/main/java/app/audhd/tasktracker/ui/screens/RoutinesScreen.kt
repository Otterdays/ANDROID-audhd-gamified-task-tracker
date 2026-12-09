package app.audhd.tasktracker.ui.screens

import android.Manifest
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.audhd.tasktracker.domain.model.RoutineItem
import app.audhd.tasktracker.notifications.AndroidReminderScheduler
import app.audhd.tasktracker.ui.components.formatMinuteOfDay

/**
 * Repeatable Routines Screen (FR-RTN-1..FR-RTN-3).
 * Stable step order, optional Plan B toggle, optional single reminder, and zero punishment for skipped routines.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun RoutinesScreen(
    routines: List<RoutineItem>,
    remindersGloballyEnabled: Boolean,
    onEnableGlobalReminders: () -> Unit,
    onToggleStep: (routineId: String, stepId: String) -> Unit,
    onTogglePlanB: (routineId: String, usePlanB: Boolean) -> Unit,
    onSetRoutineReminder: (routineId: String, minuteOfDay: Int?) -> Unit,
    onDeleteRoutine: (routineId: String) -> Unit,
    onAddRoutine: (title: String, steps: List<String>, planBSteps: List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var reminderPickerRoutineId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingPermissionRoutineId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingPermissionMinute by rememberSaveable { mutableStateOf<Int?>(null) }
    var deleteConfirmRoutineId by rememberSaveable { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val rId = pendingPermissionRoutineId
        val min = pendingPermissionMinute
        pendingPermissionRoutineId = null
        pendingPermissionMinute = null
        if (granted && rId != null && min != null) {
            onEnableGlobalReminders()
            onSetRoutineReminder(rId, min)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "routines-intro") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Repeatable routines reset calmly each day with no missed counts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = { showAddDialog = true },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New")
                }
            }
        }

        items(items = routines, key = { it.id }) { routine ->
            val steps = routine.activeSteps
            val doneCount = steps.count { it.id in routine.completedStepIdsToday }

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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = routine.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                shape = MaterialTheme.shapes.extraSmall,
                            ) {
                                Text(
                                    text = "$doneCount of ${steps.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            IconButton(
                                onClick = { deleteConfirmRoutineId = routine.id },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete routine ${routine.title}",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val activeReminder = routine.reminderMinuteOfDay
                        FilterChip(
                            selected = activeReminder != null && remindersGloballyEnabled,
                            onClick = { reminderPickerRoutineId = routine.id },
                            label = {
                                Text(
                                    if (activeReminder != null) {
                                        "Reminder: ${formatMinuteOfDay(activeReminder)}"
                                    } else {
                                        "Add reminder"
                                    },
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsNone,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                        if (activeReminder != null) {
                            TextButton(
                                onClick = { onSetRoutineReminder(routine.id, null) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("Clear reminder")
                            }
                        }
                    }

                    if (routine.planBSteps.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = !routine.usePlanB,
                                onClick = { onTogglePlanB(routine.id, false) },
                                label = { Text("Standard plan") },
                                leadingIcon = if (!routine.usePlanB) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                } else {
                                    null
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                            FilterChip(
                                selected = routine.usePlanB,
                                onClick = { onTogglePlanB(routine.id, true) },
                                label = { Text("Plan B (low energy)") },
                                leadingIcon = if (routine.usePlanB) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                } else {
                                    null
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }

                    steps.forEachIndexed { idx, step ->
                        val checked = step.id in routine.completedStepIdsToday
                        Surface(
                            onClick = { onToggleStep(routine.id, step.id) },
                            color = if (checked) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { onToggleStep(routine.id, step.id) },
                                    modifier = Modifier.size(48.dp),
                                )
                                Text(
                                    text = "${idx + 1}. ${step.title}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (checked) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val pickerRoutine = reminderPickerRoutineId?.let { id -> routines.firstOrNull { it.id == id } }
    if (pickerRoutine != null) {
        val initialMin = pickerRoutine.reminderMinuteOfDay ?: (9 * 60)
        val pickerState = rememberTimePickerState(
            initialHour = (initialMin / 60).coerceIn(0, 23),
            initialMinute = (initialMin % 60).coerceIn(0, 59),
        )
        AlertDialog(
            onDismissRequest = { reminderPickerRoutineId = null },
            title = { Text("Routine reminder time") },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                Button(
                    onClick = {
                        val chosenMinute = pickerState.hour * 60 + pickerState.minute
                        reminderPickerRoutineId = null
                        if (AndroidReminderScheduler.hasNotificationPermission(context)) {
                            onEnableGlobalReminders()
                            onSetRoutineReminder(pickerRoutine.id, chosenMinute)
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            pendingPermissionRoutineId = pickerRoutine.id
                            pendingPermissionMinute = chosenMinute
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onEnableGlobalReminders()
                            onSetRoutineReminder(pickerRoutine.id, chosenMinute)
                        }
                    },
                ) {
                    Text("Set reminder")
                }
            },
            dismissButton = {
                TextButton(onClick = { reminderPickerRoutineId = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    val deleteRoutine = deleteConfirmRoutineId?.let { id -> routines.firstOrNull { it.id == id } }
    if (deleteRoutine != null) {
        AlertDialog(
            onDismissRequest = { deleteConfirmRoutineId = null },
            title = { Text("Remove routine?") },
            text = { Text("You can undo right after removing \"${deleteRoutine.title}\".") },
            confirmButton = {
                Button(
                    onClick = {
                        deleteConfirmRoutineId = null
                        onDeleteRoutine(deleteRoutine.id)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmRoutineId = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showAddDialog) {
        var title by rememberSaveable { mutableStateOf("") }
        var stepsText by rememberSaveable { mutableStateOf("") }
        var planBText by rememberSaveable { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Create routine") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Routine name") },
                        placeholder = { Text("e.g. Desk reset") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = stepsText,
                        onValueChange = { stepsText = it },
                        label = { Text("Steps (one per line)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = planBText,
                        onValueChange = { planBText = it },
                        label = { Text("Plan B steps (optional, one per line)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddRoutine(
                            title,
                            stepsText.lines(),
                            planBText.lines(),
                        )
                        showAddDialog = false
                    },
                    enabled = title.isNotBlank() && stepsText.isNotBlank(),
                ) {
                    Text("Save routine")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}
