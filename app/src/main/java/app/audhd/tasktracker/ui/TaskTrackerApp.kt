package app.audhd.tasktracker.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.audhd.tasktracker.ui.components.ClockAnchorPill
import app.audhd.tasktracker.ui.screens.ProgressScreen
import app.audhd.tasktracker.ui.screens.QuickCaptureSheet
import app.audhd.tasktracker.ui.screens.RoutinesScreen
import app.audhd.tasktracker.ui.screens.SettingsScreen
import app.audhd.tasktracker.ui.screens.StuckHelpSheet
import app.audhd.tasktracker.ui.screens.TaskDetailScreen
import app.audhd.tasktracker.ui.screens.TodayScreen
import app.audhd.tasktracker.ui.theme.QuietWayfinderTheme
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskTrackerApp(
    controller: TaskTrackerController,
    widthSizeClass: WindowWidthSizeClass,
) {
    val state by controller.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Keep concrete clock anchor current once per minute without animations or alarms.
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            controller.refreshClock()
        }
    }

    // Actionable Undo Snackbar (FR-TASK-2, AR-8: long duration so assistive tech can reach Undo).
    LaunchedEffect(state.activeUndo) {
        val undo = state.activeUndo ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = undo.message,
            actionLabel = "Undo",
            duration = SnackbarDuration.Long,
        )
        if (result == SnackbarResult.ActionPerformed) {
            controller.undoLastAction()
        } else {
            controller.clearUndo()
        }
    }

    QuietWayfinderTheme(settings = state.settings) {
        val useRail = widthSizeClass != WindowWidthSizeClass.Compact
        val detailTask = state.activeDetailTaskId?.let { id ->
            state.snapshot.tasks.firstOrNull { it.id == id }
        }
        val stuckTask = state.stuckSheetTaskId?.let { id ->
            state.snapshot.tasks.firstOrNull { it.id == id }
        }

        val todayHeader = remember(state.currentEpochDay) {
            val dayLabel = LocalDate.ofEpochDay(state.currentEpochDay)
                .format(DateTimeFormatter.ofPattern("EEE", Locale.getDefault()))
            "Today · $dayLabel"
        }

        val topTitle = when {
            detailTask != null -> "Task details"
            state.oneThingMode -> "One thing"
            state.selectedDestination == AppDestination.TODAY -> todayHeader
            state.selectedDestination == AppDestination.ROUTINES -> "Routines"
            state.selectedDestination == AppDestination.PROGRESS -> "Progress"
            else -> "Settings"
        }

        val showFab = detailTask == null &&
            !state.isRestDayToday &&
            (state.selectedDestination == AppDestination.TODAY || state.selectedDestination == AppDestination.ROUTINES)

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail && detailTask == null) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    state.visibleDestinations.forEach { dest ->
                        NavigationRailItem(
                            selected = state.selectedDestination == dest,
                            onClick = { controller.selectDestination(dest) },
                            icon = { Icon(destinationIcon(dest), contentDescription = null) },
                            label = { Text(destinationLabel(dest)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.surface,
                topBar = {
                    Column {
                        TopAppBar(
                            title = {
                                Text(
                                    text = topTitle,
                                    style = MaterialTheme.typography.headlineSmall,
                                )
                            },
                            actions = {
                                if (detailTask == null) {
                                    ClockAnchorPill(
                                        currentMinuteOfDay = state.currentMinuteOfDay,
                                        modifier = Modifier.padding(end = 16.dp),
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                },
                bottomBar = {
                    if (!useRail && detailTask == null) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            tonalElevation = 0.dp,
                        ) {
                            state.visibleDestinations.forEach { dest ->
                                NavigationBarItem(
                                    selected = state.selectedDestination == dest,
                                    onClick = { controller.selectDestination(dest) },
                                    icon = { Icon(destinationIcon(dest), contentDescription = null) },
                                    label = {
                                        Text(
                                            text = destinationLabel(dest),
                                            maxLines = 1,
                                            softWrap = false,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (showFab) {
                        ExtendedFloatingActionButton(
                            onClick = controller::openQuickCapture,
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("Add task") },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = MaterialTheme.shapes.large,
                        )
                    }
                },
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val contentModifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)

                    if (detailTask != null) {
                        TaskDetailScreen(
                            task = detailTask,
                            currentMinuteOfDay = state.currentMinuteOfDay,
                            remindersGloballyEnabled = state.settings.remindersEnabled,
                            onEnableGlobalReminders = {
                                controller.updateSettings { it.copy(remindersEnabled = true) }
                            },
                            onBack = controller::closeTaskDetail,
                            onUpdateTask = { controller.updateTask(it) },
                            onAddSubtask = { controller.addSubtask(detailTask.id, it) },
                            onToggleSubtask = { controller.toggleSubtask(detailTask.id, it) },
                            onMoveSubtask = { subId, dir -> controller.moveSubtask(detailTask.id, subId, dir) },
                            onRemoveSubtask = { controller.removeSubtask(detailTask.id, it) },
                            onMarkDone = { controller.markTaskDone(detailTask.id) },
                            onNotToday = { controller.moveTaskNotToday(detailTask.id) },
                            onDelete = { controller.deleteTask(detailTask.id) },
                            modifier = contentModifier,
                        )
                    } else {
                        when (state.selectedDestination) {
                            AppDestination.TODAY -> TodayScreen(
                                state = state,
                                onSelectEnergy = controller::setEnergyLevel,
                                onToggleOneThing = controller::toggleOneThingMode,
                                onContinueOneThing = controller::continueToNextInOneThing,
                                onOpenQuickCapture = controller::openQuickCapture,
                                onOpenRoutines = { controller.selectDestination(AppDestination.ROUTINES) },
                                onOpenDetail = controller::openTaskDetail,
                                onDone = controller::markTaskDone,
                                onStuck = controller::openStuckSheet,
                                onNotToday = controller::moveTaskNotToday,
                                onMoveToToday = controller::moveTaskToToday,
                                onToggleRestDay = controller::toggleRestDay,
                                onDismissWelcomeBack = controller::dismissWelcomeBack,
                                onFreshStart = controller::freshStartMoveTodayToLater,
                                onToggleLaterExpanded = controller::toggleLaterExpanded,
                                onToggleDoneExpanded = controller::toggleDoneExpanded,
                                modifier = contentModifier,
                            )

                            AppDestination.ROUTINES -> RoutinesScreen(
                                routines = state.snapshot.routines,
                                remindersGloballyEnabled = state.settings.remindersEnabled,
                                onEnableGlobalReminders = {
                                    controller.updateSettings { it.copy(remindersEnabled = true) }
                                },
                                onToggleStep = controller::toggleRoutineStep,
                                onTogglePlanB = controller::toggleRoutinePlanB,
                                onSetRoutineReminder = controller::setRoutineReminder,
                                onDeleteRoutine = controller::deleteRoutine,
                                onAddRoutine = controller::addRoutine,
                                modifier = contentModifier,
                            )

                            AppDestination.PROGRESS -> ProgressScreen(
                                summary = state.rewardSummary,
                                modifier = contentModifier,
                            )

                            AppDestination.SETTINGS -> SettingsScreen(
                                settings = state.settings,
                                exportPreview = state.lastExportPreview,
                                onUpdateSettings = controller::updateSettings,
                                onResetSensory = controller::resetSensoryDefaults,
                                onExportData = controller::generateExportPreview,
                                onDismissExport = controller::dismissExportPreview,
                                onDeleteAllData = controller::deleteAllLocalData,
                                modifier = contentModifier,
                            )
                        }
                    }
                }
            }
        }

        if (state.showQuickCapture) {
            QuickCaptureSheet(
                onDismiss = controller::closeQuickCapture,
                onSave = { title, nextStep, duration ->
                    controller.captureTask(
                        title = title,
                        nextStep = nextStep,
                        durationMinutes = duration,
                    )
                },
            )
        }

        if (stuckTask != null) {
            StuckHelpSheet(
                task = stuckTask,
                onDismiss = controller::closeStuckSheet,
                onSetTinyStep = { controller.setTinyFirstStep(stuckTask.id, it) },
                onOpenBreakdown = { controller.openTaskDetail(stuckTask.id) },
                onUsePlanB = { controller.applyTaskPlanB(stuckTask.id, it) },
                onNotToday = { controller.moveTaskNotToday(stuckTask.id) },
                onTakeRest = { controller.toggleRestDay(true) },
            )
        }
    }
}

private fun destinationLabel(dest: AppDestination): String = when (dest) {
    AppDestination.TODAY -> "Today"
    AppDestination.ROUTINES -> "Routines"
    AppDestination.PROGRESS -> "Progress"
    AppDestination.SETTINGS -> "Settings"
}

private fun destinationIcon(dest: AppDestination): ImageVector = when (dest) {
    AppDestination.TODAY -> Icons.Rounded.Today
    AppDestination.ROUTINES -> Icons.Rounded.Repeat
    AppDestination.PROGRESS -> Icons.Rounded.CheckCircleOutline
    AppDestination.SETTINGS -> Icons.Rounded.Settings
}
