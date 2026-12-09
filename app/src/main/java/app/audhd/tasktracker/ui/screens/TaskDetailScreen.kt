package app.audhd.tasktracker.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import app.audhd.tasktracker.domain.model.TaskItem
import app.audhd.tasktracker.notifications.AndroidReminderScheduler
import app.audhd.tasktracker.ui.components.ProportionalTimeStrip
import app.audhd.tasktracker.ui.components.formatMinuteOfDay

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    task: TaskItem,
    currentMinuteOfDay: Int,
    remindersGloballyEnabled: Boolean,
    onEnableGlobalReminders: () -> Unit,
    onBack: () -> Unit,
    onUpdateTask: (TaskItem) -> Unit,
    onAddSubtask: (String) -> Unit,
    onToggleSubtask: (String) -> Unit,
    onMoveSubtask: (String, Int) -> Unit,
    onRemoveSubtask: (String) -> Unit,
    onMarkDone: () -> Unit,
    onNotToday: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var title by rememberSaveable(task.id, task.title) { mutableStateOf(task.title) }
    var nextStep by rememberSaveable(task.id, task.nextStep) { mutableStateOf(task.nextStep) }
    var planB by rememberSaveable(task.id, task.planB) { mutableStateOf(task.planB) }
    var notes by rememberSaveable(task.id, task.notes) { mutableStateOf(task.notes) }
    var newSubtaskTitle by rememberSaveable(task.id) { mutableStateOf("") }
    var confirmDelete by rememberSaveable(task.id) { mutableStateOf(false) }
    var showTimePicker by rememberSaveable(task.id) { mutableStateOf(false) }

    fun saveFieldEdits(
        nextTitle: String = title,
        nextFirstStep: String = nextStep,
        nextPlanB: String = planB,
        nextNotes: String = notes,
        scheduledMinute: Int? = task.scheduledMinuteOfDay,
        durationMinutes: Int? = task.durationMinutes,
        reminderEnabled: Boolean = task.reminderEnabled,
    ) {
        val cleaned = nextTitle.trim().ifEmpty { task.title }
        onUpdateTask(
            task.copy(
                title = cleaned,
                nextStep = nextFirstStep.trim(),
                planB = nextPlanB.trim(),
                notes = nextNotes,
                scheduledMinuteOfDay = scheduledMinute,
                durationMinutes = durationMinutes,
                reminderEnabled = if (scheduledMinute == null) false else reminderEnabled,
            ),
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            onEnableGlobalReminders()
            saveFieldEdits(reminderEnabled = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = {
                    saveFieldEdits()
                    onBack()
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Back")
            }

            TextButton(
                onClick = { confirmDelete = true },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Delete")
            }
        }

        ProportionalTimeStrip(
            task = task,
            currentMinuteOfDay = currentMinuteOfDay,
        )

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                if (it.isNotBlank()) saveFieldEdits(nextTitle = it)
            },
            label = { Text("Task title") },
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = nextStep,
            onValueChange = {
                nextStep = it
                saveFieldEdits(nextFirstStep = it)
            },
            label = { Text("First 2-minute step (optional)") },
            placeholder = { Text("Smallest physical start") },
            modifier = Modifier.fillMaxWidth(),
        )

        // Subtasks with explicit up/down/remove buttons (AR-3, AR-5: no drag-only or swipe-only)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Smaller steps",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            task.subtasks.forEachIndexed { index, sub ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = sub.done,
                            onCheckedChange = { onToggleSubtask(sub.id) },
                            modifier = Modifier.size(48.dp),
                        )
                        Text(
                            text = sub.title,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = { onMoveSubtask(sub.id, -1) },
                            enabled = index > 0,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = "Move step ${sub.title} up",
                            )
                        }
                        IconButton(
                            onClick = { onMoveSubtask(sub.id, +1) },
                            enabled = index < task.subtasks.lastIndex,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowDownward,
                                contentDescription = "Move step ${sub.title} down",
                            )
                        }
                        IconButton(
                            onClick = { onRemoveSubtask(sub.id) },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove step ${sub.title}",
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = newSubtaskTitle,
                    onValueChange = { newSubtaskTitle = it },
                    label = { Text("Add a small step") },
                    modifier = Modifier.weight(1f),
                )
                FilledTonalButton(
                    onClick = {
                        if (newSubtaskTitle.isNotBlank()) {
                            onAddSubtask(newSubtaskTitle)
                            newSubtaskTitle = ""
                        }
                    },
                    enabled = newSubtaskTitle.isNotBlank(),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.heightIn(min = 52.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        // Concrete time & duration controls (FR-TIME-1, FR-TASK-6)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Duration (optional)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(2, 5, 10, 15, 25, 45).forEach { mins ->
                    FilterChip(
                        selected = task.durationMinutes == mins,
                        onClick = {
                            val nextDur = if (task.durationMinutes == mins) null else mins
                            saveFieldEdits(durationMinutes = nextDur)
                        },
                        label = { Text("$mins min") },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }

            Text(
                text = "Concrete clock time (optional)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val quickTimes = listOf(9 * 60, 10 * 60, 12 * 60, 14 * 60, 16 * 60, 19 * 60)
                quickTimes.forEach { minute ->
                    FilterChip(
                        selected = task.scheduledMinuteOfDay == minute,
                        onClick = {
                            val nextTime = if (task.scheduledMinuteOfDay == minute) null else minute
                            saveFieldEdits(scheduledMinute = nextTime)
                        },
                        label = { Text(formatMinuteOfDay(minute)) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
                val scheduledMinute = task.scheduledMinuteOfDay
                val isCustomTime = scheduledMinute != null && scheduledMinute !in quickTimes
                FilterChip(
                    selected = isCustomTime,
                    onClick = { showTimePicker = true },
                    label = {
                        Text(
                            if (isCustomTime) {
                                formatMinuteOfDay(scheduledMinute)
                            } else {
                                "Pick custom time"
                            },
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
                if (task.scheduledMinuteOfDay != null) {
                    TextButton(
                        onClick = { saveFieldEdits(scheduledMinute = null, reminderEnabled = false) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("Clear time")
                    }
                }
            }

            if (task.scheduledMinuteOfDay != null) {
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
                            text = "Optional reminder at ${formatMinuteOfDay(task.scheduledMinuteOfDay)}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Single quiet reminder within ~5 minutes. Off on rest days and during quiet hours.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = task.reminderEnabled && remindersGloballyEnabled,
                        onCheckedChange = { wantEnabled ->
                            if (!wantEnabled) {
                                saveFieldEdits(reminderEnabled = false)
                            } else if (AndroidReminderScheduler.hasNotificationPermission(context)) {
                                onEnableGlobalReminders()
                                saveFieldEdits(reminderEnabled = true)
                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onEnableGlobalReminders()
                                saveFieldEdits(reminderEnabled = true)
                            }
                        },
                    )
                }
            }
        }

        OutlinedTextField(
            value = planB,
            onValueChange = {
                planB = it
                saveFieldEdits(nextPlanB = it)
            },
            label = { Text("Plan B (low-energy fallback, optional)") },
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = notes,
            onValueChange = {
                notes = it
                saveFieldEdits(nextNotes = it)
            },
            label = { Text("Notes (optional)") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    onMarkDone()
                    onBack()
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Done")
            }
            OutlinedButton(
                onClick = {
                    onNotToday()
                    onBack()
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("Not today")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showTimePicker) {
        val initialMinute = task.scheduledMinuteOfDay ?: currentMinuteOfDay
        val pickerState = rememberTimePickerState(
            initialHour = (initialMinute / 60).coerceIn(0, 23),
            initialMinute = (initialMinute % 60).coerceIn(0, 59),
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Pick concrete time") },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                Button(
                    onClick = {
                        val chosenMinute = pickerState.hour * 60 + pickerState.minute
                        saveFieldEdits(scheduledMinute = chosenMinute)
                        showTimePicker = false
                    },
                ) {
                    Text("Set time")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete task?") },
            text = { Text("You can undo right after removing \"${task.title}\".") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}
