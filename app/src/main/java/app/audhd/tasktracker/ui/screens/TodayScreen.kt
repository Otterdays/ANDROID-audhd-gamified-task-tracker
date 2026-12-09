package app.audhd.tasktracker.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.audhd.tasktracker.domain.model.EnergyLevel
import app.audhd.tasktracker.domain.model.TaskItem
import app.audhd.tasktracker.ui.AppUiState
import app.audhd.tasktracker.ui.components.ProportionalTimeStrip
import app.audhd.tasktracker.ui.components.TaskCard
import app.audhd.tasktracker.ui.theme.LocalSensoryState
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(
    state: AppUiState,
    onSelectEnergy: (EnergyLevel?) -> Unit,
    onToggleOneThing: (Boolean) -> Unit,
    onContinueOneThing: () -> Unit,
    onOpenQuickCapture: () -> Unit,
    onOpenRoutines: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onDone: (String) -> Unit,
    onStuck: (String) -> Unit,
    onNotToday: (String) -> Unit,
    onMoveToToday: (String) -> Unit,
    onToggleRestDay: (Boolean) -> Unit,
    onDismissWelcomeBack: () -> Unit,
    onFreshStart: () -> Unit,
    onToggleLaterExpanded: () -> Unit,
    onToggleDoneExpanded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.isRestDayToday) {
        RestDayView(
            onResumeTasks = { onToggleRestDay(false) },
            modifier = modifier,
        )
        return
    }

    if (state.oneThingMode) {
        BackHandler { onToggleOneThing(false) }
        OneThingFocusView(
            activeTask = state.visibleTodayTasks.firstOrNull(),
            awaitingNext = state.oneThingAwaitingNext,
            currentMinuteOfDay = state.currentMinuteOfDay,
            onExitOneThing = { onToggleOneThing(false) },
            onContinueNext = onContinueOneThing,
            onDone = onDone,
            onStuck = onStuck,
            onNotToday = onNotToday,
            onTakeRest = { onToggleRestDay(true) },
            onOpenQuickCapture = onOpenQuickCapture,
            modifier = modifier,
        )
        return
    }

    val sensory = LocalSensoryState.current
    val itemSpacing = if (sensory.simpleLayout) 16.dp else 12.dp

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(itemSpacing),
    ) {
        if (state.showWelcomeBackBanner) {
            item(key = "welcome-back") {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "Welcome back. No catch-up needed.",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "Progress kept. Pick what fits today.",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            IconButton(
                                onClick = onDismissWelcomeBack,
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss welcome message",
                                )
                            }
                        }
                        if (state.allTodayTasks.isNotEmpty()) {
                            OutlinedButton(
                                onClick = onFreshStart,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("Fresh start (move all to Later)")
                            }
                        }
                    }
                }
            }
        }

        // Optional Energy Check-In & One-Thing toggle (FR-EN-1, FR-BD-3)
        item(key = "energy-and-mode") {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.settings.showEnergyCheckIn) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        EnergyChip(
                            label = "Low",
                            selected = state.todayEnergy == EnergyLevel.LOW,
                            onClick = {
                                onSelectEnergy(
                                    if (state.todayEnergy == EnergyLevel.LOW) null else EnergyLevel.LOW,
                                )
                            },
                        )
                        EnergyChip(
                            label = "OK",
                            selected = state.todayEnergy == EnergyLevel.OK,
                            onClick = {
                                onSelectEnergy(
                                    if (state.todayEnergy == EnergyLevel.OK) null else EnergyLevel.OK,
                                )
                            },
                        )
                        EnergyChip(
                            label = "Good",
                            selected = state.todayEnergy == EnergyLevel.GOOD,
                            onClick = {
                                onSelectEnergy(
                                    if (state.todayEnergy == EnergyLevel.GOOD) null else EnergyLevel.GOOD,
                                )
                            },
                        )
                    }
                }

                TextButton(
                    onClick = { onToggleOneThing(true) },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FilterCenterFocus,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("One thing")
                }
            }
        }

        if (state.todayEnergy == EnergyLevel.LOW) {
            item(key = "low-energy-note") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Small-day view: showing up to ${state.todayVisibleCap} tasks.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(
                            onClick = { onToggleRestDay(true) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("Rest day")
                        }
                    }
                }
            }
        }

        if (state.visibleTodayTasks.isEmpty()) {
            item(key = "today-empty") {
                EmptyTodayCard(
                    hasLaterTasks = state.laterTasks.isNotEmpty(),
                    hasDoneToday = state.completedTasks.isNotEmpty(),
                    onAddTask = onOpenQuickCapture,
                    onOpenRoutines = onOpenRoutines,
                    onRestDay = { onToggleRestDay(true) },
                )
            }
        } else {
            itemsIndexed(
                items = state.visibleTodayTasks,
                key = { _, task -> task.id },
            ) { index, task ->
                TaskCard(
                    task = task,
                    isActiveFocus = index == 0,
                    currentMinuteOfDay = state.currentMinuteOfDay,
                    onOpenDetail = { onOpenDetail(task.id) },
                    onDone = { onDone(task.id) },
                    onStuck = { onStuck(task.id) },
                    onNotToday = { onNotToday(task.id) },
                )
            }
        }

        if (state.laterTasks.isNotEmpty()) {
            item(key = "later-toggle") {
                Surface(
                    onClick = onToggleLaterExpanded,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Later (${state.laterTasks.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Icon(
                            imageVector = if (state.laterExpanded) {
                                Icons.Rounded.ExpandLess
                            } else {
                                Icons.Rounded.ExpandMore
                            },
                            contentDescription = if (state.laterExpanded) {
                                "Hide later tasks"
                            } else {
                                "Show later tasks"
                            },
                        )
                    }
                }
            }

            if (state.laterExpanded) {
                itemsIndexed(
                    items = state.laterTasks,
                    key = { _, task -> "later-${task.id}" },
                ) { _, task ->
                    Surface(
                        onClick = { onOpenDetail(task.id) },
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (task.nextStep.isNotBlank()) {
                                    Text(
                                        text = "Next step: ${task.nextStep}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(
                                onClick = { onMoveToToday(task.id) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("Bring to Today")
                            }
                        }
                    }
                }
            }
        }

        // Collapsible Done section so completed tasks can always be viewed or restored (FR-TASK-2)
        if (state.completedTasks.isNotEmpty()) {
            item(key = "done-toggle") {
                Surface(
                    onClick = onToggleDoneExpanded,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Done (${state.completedTasks.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Icon(
                            imageVector = if (state.doneExpanded) {
                                Icons.Rounded.ExpandLess
                            } else {
                                Icons.Rounded.ExpandMore
                            },
                            contentDescription = if (state.doneExpanded) {
                                "Hide completed tasks"
                            } else {
                                "Show completed tasks"
                            },
                        )
                    }
                }
            }

            if (state.doneExpanded) {
                itemsIndexed(
                    items = state.completedTasks,
                    key = { _, task -> "done-${task.id}" },
                ) { _, task ->
                    Surface(
                        onClick = { onOpenDetail(task.id) },
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(
                                onClick = { onMoveToToday(task.id) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("Restore")
                            }
                        }
                    }
                }
            }
        }

        // Decoupled optional effort chip (RR-1, RR-4) — completely hidden when rewards off, Minimal, or Calm Mode
        if (state.rewardSummary.showPointsAndBadges && !sensory.simpleLayout) {
            item(key = "quiet-effort-chip") {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Effort today: ${state.rewardSummary.todayEffortPoints} pts · Progress kept",
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            text = "Total ${state.rewardSummary.lifetimeEffortPoints}",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EnergyChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if (selected) {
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
        shape = MaterialTheme.shapes.large,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            selectedBorderColor = MaterialTheme.colorScheme.primary,
            selectedBorderWidth = 1.5.dp,
        ),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = "Energy level $label" },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptyTodayCard(
    hasLaterTasks: Boolean,
    hasDoneToday: Boolean,
    onAddTask: () -> Unit,
    onOpenRoutines: () -> Unit,
    onRestDay: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (hasDoneToday) {
                    "Today's list is clear."
                } else {
                    "Choose what fits today."
                },
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = when {
                    hasDoneToday -> "Progress kept. Rest, or pull one item from Later if you want."
                    hasLaterTasks -> "Nothing scheduled for Today yet. Pull a task from Later or capture one small step."
                    else -> "Add one small task when ready—no required fields, no setup gate."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onAddTask,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add task")
                }
                FilledTonalButton(
                    onClick = onOpenRoutines,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("Routines")
                }
                OutlinedButton(
                    onClick = onRestDay,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("Rest day")
                }
            }
        }
    }
}

/**
 * One-Thing-at-a-Time Focus View (FR-BD-3, FR-TIME-3, FR-TIME-4).
 * Never auto-advances on completion; optional pausable timer carries zero penalty.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OneThingFocusView(
    activeTask: TaskItem?,
    awaitingNext: Boolean,
    currentMinuteOfDay: Int,
    onExitOneThing: () -> Unit,
    onContinueNext: () -> Unit,
    onDone: (String) -> Unit,
    onStuck: (String) -> Unit,
    onNotToday: (String) -> Unit,
    onTakeRest: () -> Unit,
    onOpenQuickCapture: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var timerRunning by rememberSaveable(activeTask?.id) { mutableStateOf(false) }
    var elapsedSeconds by rememberSaveable(activeTask?.id) { mutableIntStateOf(0) }

    LaunchedEffect(timerRunning, activeTask?.id) {
        while (timerRunning) {
            delay(1000L)
            elapsedSeconds += 1
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TextButton(
            onClick = onExitOneThing,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Back to Today list")
        }

        if (awaitingNext) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "Small step done.",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (activeTask != null) {
                            "Progress kept. Ready for the next task or a quiet break?"
                        } else {
                            "Today's list is clear. Progress kept."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (activeTask != null) {
                            Button(
                                onClick = onContinueNext,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("Show next task")
                            }
                        }
                        FilledTonalButton(
                            onClick = onTakeRest,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("Take a break")
                        }
                        OutlinedButton(
                            onClick = onExitOneThing,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("All today")
                        }
                    }
                }
            }
            return
        }

        if (activeTask == null) {
            EmptyTodayCard(
                hasLaterTasks = false,
                hasDoneToday = false,
                onAddTask = onOpenQuickCapture,
                onOpenRoutines = onExitOneThing,
                onRestDay = onTakeRest,
            )
            return
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ProportionalTimeStrip(
                    task = activeTask,
                    currentMinuteOfDay = currentMinuteOfDay,
                )

                Text(
                    text = activeTask.title,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (activeTask.nextStep.isNotBlank()) {
                            "First 2-minute step: ${activeTask.nextStep}"
                        } else {
                            "Tip: Tap I'm stuck to add a tiny 2-minute first step."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(14.dp),
                    )
                }

                // Optional pausable task timer — never required, never punishes pausing (FR-TIME-3)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val mins = elapsedSeconds / 60
                    val secs = elapsedSeconds % 60
                    val timerLabel = String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
                    Text(
                        text = "Optional timer: $timerLabel",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FilledTonalButton(
                        onClick = { timerRunning = !timerRunning },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(
                            imageVector = if (timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (timerRunning) "Pause timer" else "Start timer")
                    }
                }

                Button(
                    onClick = {
                        timerRunning = false
                        onDone(activeTask.id)
                    },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Done")
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(
                        onClick = { onStuck(activeTask.id) },
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("I'm stuck")
                    }
                    FilledTonalButton(
                        onClick = { onNotToday(activeTask.id) },
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("Not today")
                    }
                }
            }
        }
    }
}

@Composable
private fun RestDayView(
    onResumeTasks: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Hotel,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(28.dp),
                )
                Text(
                    text = "Today is a good day to rest.",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Your tasks stay safe for later, and progress is kept. No catch-up required.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onResumeTasks,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("Resume tasks anytime")
                }
            }
        }
    }
}
