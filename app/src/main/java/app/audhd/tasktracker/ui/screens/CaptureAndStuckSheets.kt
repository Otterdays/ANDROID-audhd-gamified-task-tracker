package app.audhd.tasktracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import app.audhd.tasktracker.domain.model.TaskItem

/**
 * Fast Capture Sheet (FR-CAP-1..FR-CAP-7):
 * - <= 2 actions from Today (tap FAB -> type -> Save)
 * - Zero required fields beyond title
 * - Progressive disclosure for optional next step and duration
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickCaptureSheet(
    onDismiss: () -> Unit,
    onSave: (title: String, nextStep: String, durationMinutes: Int?) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        QuickCaptureSheetContent(
            onSave = onSave,
            autoFocus = true,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickCaptureSheetContent(
    onSave: (title: String, nextStep: String, durationMinutes: Int?) -> Unit,
    autoFocus: Boolean = false,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var nextStep by rememberSaveable { mutableStateOf("") }
    var showNextStep by rememberSaveable { mutableStateOf(false) }
    var showDuration by rememberSaveable { mutableStateOf(false) }
    var selectedDuration by rememberSaveable { mutableStateOf<Int?>(null) }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }
    val focusRequester = remember { FocusRequester() }

    if (autoFocus) {
        LaunchedEffect(Unit) {
            withFrameNanos { }
            try {
                focusRequester.requestFocus()
            } catch (_: IllegalStateException) {
                // Sheet dismissed before layout attached focus requester.
            }
        }
    }

    fun trySave() {
        val cleaned = title.trim()
        if (cleaned.isEmpty()) {
            validationError = "Add a short task name before saving."
            return
        }
        onSave(cleaned, nextStep.trim(), selectedDuration)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Add task",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                if (validationError != null) validationError = null
            },
            label = { Text("Task name") },
            placeholder = { Text("e.g. Put mugs by the sink") },
            isError = validationError != null,
            supportingText = validationError?.let { msg -> { Text(msg) } },
            singleLine = false,
            maxLines = 3,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { trySave() }),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
        )

        Button(
            onClick = { trySave() },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp),
        ) {
            Text("Save")
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = showNextStep,
                onClick = { showNextStep = !showNextStep },
                label = { Text("+ First 2-min step") },
                modifier = Modifier.heightIn(min = 48.dp),
            )
            FilterChip(
                selected = showDuration || selectedDuration != null,
                onClick = { showDuration = !showDuration },
                label = {
                    Text(
                        selectedDuration?.let { "Duration: $it min" } ?: "+ Duration",
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }

        if (showNextStep) {
            OutlinedTextField(
                value = nextStep,
                onValueChange = { nextStep = it },
                label = { Text("First 2-minute step (optional)") },
                placeholder = { Text("Smallest physical start") },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (showDuration) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(2, 5, 10, 15, 25, 45).forEach { mins ->
                    FilterChip(
                        selected = selectedDuration == mins,
                        onClick = {
                            selectedDuration = if (selectedDuration == mins) null else mins
                        },
                        label = { Text("$mins min") },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

/**
 * "I'm Stuck" shame-free escape sheet (FR-BD-2, docs/09 §7 Screen 3).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StuckHelpSheet(
    task: TaskItem,
    onDismiss: () -> Unit,
    onSetTinyStep: (String) -> Unit,
    onOpenBreakdown: () -> Unit,
    onUsePlanB: (String) -> Unit,
    onNotToday: () -> Unit,
    onTakeRest: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        StuckHelpSheetContent(
            task = task,
            onDismiss = onDismiss,
            onSetTinyStep = onSetTinyStep,
            onOpenBreakdown = onOpenBreakdown,
            onUsePlanB = onUsePlanB,
            onNotToday = onNotToday,
            onTakeRest = onTakeRest,
        )
    }
}

@Composable
fun StuckHelpSheetContent(
    task: TaskItem,
    onDismiss: () -> Unit,
    onSetTinyStep: (String) -> Unit,
    onOpenBreakdown: () -> Unit,
    onUsePlanB: (String) -> Unit,
    onNotToday: () -> Unit,
    onTakeRest: () -> Unit,
) {
    var tinyStep by rememberSaveable(task.id) { mutableStateOf(task.nextStep) }
    var planBText by rememberSaveable(task.id) { mutableStateOf(task.planB) }
    var showTinyInput by rememberSaveable(task.id) { mutableStateOf(true) }
    var showPlanBInput by rememberSaveable(task.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Make this easier",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "Pick any option—adjusting a plan counts as effort.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (showTinyInput) {
            OutlinedTextField(
                value = tinyStep,
                onValueChange = { tinyStep = it },
                label = { Text("First 2-minute step") },
                placeholder = { Text("e.g. Open the file or move 1 item") },
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = { onSetTinyStep(tinyStep) },
                enabled = tinyStep.isNotBlank(),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text("Save 2-minute step")
            }
        } else {
            FilledTonalButton(
                onClick = { showTinyInput = true },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text("Write a 2-minute first step")
            }
        }

        FilledTonalButton(
            onClick = {
                onDismiss()
                onOpenBreakdown()
            },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Text("Break into smaller steps")
        }

        if (showPlanBInput) {
            OutlinedTextField(
                value = planBText,
                onValueChange = { planBText = it },
                label = { Text("Plan B (smaller version)") },
                placeholder = { Text("What is the easiest version that still helps?") },
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = { onUsePlanB(planBText) },
                enabled = planBText.isNotBlank(),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text("Switch to Plan B")
            }
        } else {
            FilledTonalButton(
                onClick = {
                    if (task.planB.isNotBlank()) {
                        onUsePlanB(task.planB)
                    } else {
                        showPlanBInput = true
                    }
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(
                    if (task.planB.isNotBlank()) "Switch to Plan B: ${task.planB}" else "Set a Plan B version",
                )
            }
        }

        OutlinedButton(
            onClick = onNotToday,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Text("Not today (no penalty)")
        }

        OutlinedButton(
            onClick = onTakeRest,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Text("Take a rest day")
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
