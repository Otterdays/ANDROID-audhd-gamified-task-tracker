package app.audhd.tasktracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.audhd.tasktracker.data.AppStateStore
import app.audhd.tasktracker.domain.model.AppSnapshot
import app.audhd.tasktracker.domain.model.EffortEvent
import app.audhd.tasktracker.domain.model.EffortEventType
import app.audhd.tasktracker.domain.model.EnergyLevel
import app.audhd.tasktracker.domain.model.RoutineItem
import app.audhd.tasktracker.domain.model.RoutineStep
import app.audhd.tasktracker.domain.model.SensorySettings
import app.audhd.tasktracker.domain.model.Subtask
import app.audhd.tasktracker.domain.model.TaskBucket
import app.audhd.tasktracker.domain.model.TaskItem
import app.audhd.tasktracker.notifications.NoOpReminderScheduler
import app.audhd.tasktracker.notifications.ReminderScheduler
import app.audhd.tasktracker.rewards.RewardEngine
import app.audhd.tasktracker.rewards.RewardSummary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

enum class AppDestination {
    TODAY,
    ROUTINES,
    PROGRESS,
    SETTINGS,
}

data class UndoRecord(
    val previousSnapshot: AppSnapshot,
    val message: String,
)

data class AppUiState(
    val loaded: Boolean = false,
    val snapshot: AppSnapshot = AppSnapshot(),
    val selectedDestination: AppDestination = AppDestination.TODAY,
    val oneThingMode: Boolean = false,
    val oneThingAwaitingNext: Boolean = false,
    val showWelcomeBackBanner: Boolean = false,
    val activeDetailTaskId: String? = null,
    val stuckSheetTaskId: String? = null,
    val showQuickCapture: Boolean = false,
    val laterExpanded: Boolean = false,
    val doneExpanded: Boolean = false,
    val currentEpochDay: Long = LocalDate.now().toEpochDay(),
    val currentMinuteOfDay: Int = LocalTime.now().let { it.hour * 60 + it.minute },
    val activeUndo: UndoRecord? = null,
    val lastExportPreview: String? = null,
) {
    val settings: SensorySettings get() = snapshot.settings

    val isRestDayToday: Boolean
        get() = snapshot.restDayEpochDay == currentEpochDay

    val todayEnergy: EnergyLevel?
        get() = if (snapshot.energyEpochDay == currentEpochDay) snapshot.energyToday else null

    val todayVisibleCap: Int
        get() = when (todayEnergy) {
            EnergyLevel.LOW -> settings.todayCapLow
            EnergyLevel.OK, EnergyLevel.GOOD, null -> settings.todayCapOk
        }

    val allTodayTasks: List<TaskItem>
        get() = snapshot.tasks.filter { it.bucket == TaskBucket.TODAY }

    val visibleTodayTasks: List<TaskItem>
        get() = if (todayVisibleCap <= 0) allTodayTasks else allTodayTasks.take(todayVisibleCap)

    val overflowTodayTasks: List<TaskItem>
        get() = if (todayVisibleCap <= 0) emptyList() else allTodayTasks.drop(todayVisibleCap)

    val laterTasks: List<TaskItem>
        get() = snapshot.tasks.filter { it.bucket == TaskBucket.LATER } + overflowTodayTasks

    val completedTasks: List<TaskItem>
        get() = snapshot.tasks.filter { it.bucket == TaskBucket.DONE }

    val rewardSummary: RewardSummary
        get() = RewardEngine.summarize(
            events = snapshot.effortEvents,
            todayEpochDay = currentEpochDay,
            rewardLevel = settings.rewardLevel,
            calmMode = settings.calmMode,
        )

    val visibleDestinations: List<AppDestination>
        get() = if (rewardSummary.showPointsAndBadges) {
            listOf(
                AppDestination.TODAY,
                AppDestination.ROUTINES,
                AppDestination.PROGRESS,
                AppDestination.SETTINGS,
            )
        } else {
            listOf(
                AppDestination.TODAY,
                AppDestination.ROUTINES,
                AppDestination.SETTINGS,
            )
        }
}

class TaskTrackerViewModel(
    store: AppStateStore,
    reminderScheduler: ReminderScheduler = NoOpReminderScheduler,
) : ViewModel() {

    val controller: TaskTrackerController = TaskTrackerController(
        store = store,
        reminderScheduler = reminderScheduler,
        scope = viewModelScope,
    )

    class Factory(
        private val store: AppStateStore,
        private val reminderScheduler: ReminderScheduler,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TaskTrackerViewModel(store = store, reminderScheduler = reminderScheduler) as T
        }
    }
}

class TaskTrackerController(
    private val store: AppStateStore,
    private val reminderScheduler: ReminderScheduler = NoOpReminderScheduler,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
    private val clockEpochDay: () -> Long = { LocalDate.now().toEpochDay() },
    private val clockMinuteOfDay: () -> Int = { LocalTime.now().let { it.hour * 60 + it.minute } },
    private val clockEpochMillis: () -> Long = { System.currentTimeMillis() },
) {
    private val _uiState = MutableStateFlow(
        AppUiState(
            currentEpochDay = clockEpochDay(),
            currentMinuteOfDay = clockMinuteOfDay(),
        ),
    )
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init {
        scope.launch {
            val loaded = store.load()
            val today = clockEpochDay()
            val hadGap = loaded.lastOpenedEpochDay in 1 until (today - 1)

            // Reset daily routine checkboxes quietly on a new day with zero "missed" tally (FR-RTN-1).
            val refreshedRoutines = loaded.routines.map { routine ->
                if (routine.lastActiveEpochDay != today) {
                    routine.copy(completedStepIdsToday = emptySet(), lastActiveEpochDay = today)
                } else {
                    routine
                }
            }

            val updatedEvents = if (hadGap) {
                loaded.effortEvents + newEvent(EffortEventType.RETURNED_AFTER_GAP, today, sourceKey = "return:$today")
            } else {
                loaded.effortEvents
            }

            val updatedSnapshot = loaded.copy(
                routines = refreshedRoutines,
                lastOpenedEpochDay = today,
                effortEvents = updatedEvents,
            )
            store.save(updatedSnapshot)
            reminderScheduler.syncReminders(updatedSnapshot)

            _uiState.update {
                it.copy(
                    loaded = true,
                    snapshot = updatedSnapshot,
                    showWelcomeBackBanner = hadGap,
                    currentEpochDay = today,
                    currentMinuteOfDay = clockMinuteOfDay(),
                )
            }
        }
    }

    fun refreshClock() {
        _uiState.update {
            it.copy(
                currentEpochDay = clockEpochDay(),
                currentMinuteOfDay = clockMinuteOfDay(),
            )
        }
    }

    fun selectDestination(destination: AppDestination) {
        _uiState.update {
            it.copy(
                selectedDestination = destination,
                activeDetailTaskId = null,
            )
        }
    }

    fun openQuickCapture() = _uiState.update { it.copy(showQuickCapture = true) }
    fun closeQuickCapture() = _uiState.update { it.copy(showQuickCapture = false) }
    fun dismissWelcomeBack() = _uiState.update { it.copy(showWelcomeBackBanner = false) }
    fun toggleLaterExpanded() = _uiState.update { it.copy(laterExpanded = !it.laterExpanded) }
    fun toggleDoneExpanded() = _uiState.update { it.copy(doneExpanded = !it.doneExpanded) }

    /** Q23 / FR-TIME-5: Calm 1-tap fresh start moves all Today tasks to Later with Undo. */
    fun freshStartMoveTodayToLater() {
        val hasToday = _uiState.value.allTodayTasks.isNotEmpty()
        if (!hasToday) {
            dismissWelcomeBack()
            return
        }
        mutateSnapshot(
            eventType = EffortEventType.HONEST_RESCHEDULE,
            sourceKey = "fresh-start:${clockEpochDay()}",
            undoable = true,
            customMessage = "Fresh start. Tasks moved to Later.",
            extraUiUpdate = { it.copy(showWelcomeBackBanner = false, oneThingMode = false) },
        ) { snap ->
            snap.copy(
                tasks = snap.tasks.map { task ->
                    if (task.bucket == TaskBucket.TODAY) task.copy(bucket = TaskBucket.LATER) else task
                },
            )
        }
    }

    fun toggleOneThingMode(enabled: Boolean) {
        _uiState.update {
            it.copy(
                oneThingMode = enabled,
                oneThingAwaitingNext = false,
            )
        }
    }

    fun continueToNextInOneThing() {
        _uiState.update { it.copy(oneThingAwaitingNext = false) }
    }

    fun openTaskDetail(taskId: String) = _uiState.update { it.copy(activeDetailTaskId = taskId) }
    fun closeTaskDetail() = _uiState.update { it.copy(activeDetailTaskId = null) }
    fun openStuckSheet(taskId: String) = _uiState.update { it.copy(stuckSheetTaskId = taskId) }
    fun closeStuckSheet() = _uiState.update { it.copy(stuckSheetTaskId = null) }
    fun clearUndo() = _uiState.update { it.copy(activeUndo = null) }

    /**
     * FR-CAP-1: Capture a task with only a title; zero required metadata or setup gate.
     */
    fun captureTask(
        title: String,
        nextStep: String = "",
        scheduledMinuteOfDay: Int? = null,
        durationMinutes: Int? = null,
        bucket: TaskBucket = TaskBucket.TODAY,
    ) {
        val cleaned = title.trim()
        if (cleaned.isEmpty()) return

        val task = TaskItem(
            id = UUID.randomUUID().toString(),
            title = cleaned,
            nextStep = nextStep.trim(),
            scheduledMinuteOfDay = scheduledMinuteOfDay,
            durationMinutes = durationMinutes,
            bucket = bucket,
            createdAtEpochMillis = clockEpochMillis(),
        )
        mutateSnapshot(
            eventType = EffortEventType.TASK_CAPTURED,
            undoable = true,
            extraUiUpdate = { it.copy(showQuickCapture = false) },
        ) { snap ->
            snap.copy(tasks = listOf(task) + snap.tasks)
        }
    }

    fun markTaskDone(taskId: String) {
        mutateSnapshot(
            eventType = EffortEventType.TASK_DONE,
            undoable = true,
            extraUiUpdate = { state ->
                state.copy(
                    oneThingAwaitingNext = state.oneThingMode,
                    stuckSheetTaskId = null,
                )
            },
        ) { snap ->
            snap.copy(
                tasks = snap.tasks.map { task ->
                    if (task.id == taskId) {
                        task.copy(
                            bucket = TaskBucket.DONE,
                            completedAtEpochMillis = clockEpochMillis(),
                        )
                    } else {
                        task
                    }
                },
            )
        }
    }

    fun markTaskStarted(taskId: String) {
        mutateSnapshot(
            eventType = EffortEventType.TASK_STARTED,
            undoable = false,
        ) { snap ->
            snap.copy(
                tasks = snap.tasks.map { task ->
                    if (task.id == taskId) task.copy(started = true) else task
                },
            )
        }
    }

    /** FR-TIME-5 / FR-TASK-2: Move to Later with zero penalty. */
    fun moveTaskNotToday(taskId: String) {
        mutateSnapshot(
            eventType = EffortEventType.HONEST_RESCHEDULE,
            undoable = true,
            extraUiUpdate = { it.copy(stuckSheetTaskId = null) },
        ) { snap ->
            snap.copy(
                tasks = snap.tasks.map { task ->
                    if (task.id == taskId) task.copy(bucket = TaskBucket.LATER) else task
                },
            )
        }
    }

    fun moveTaskToToday(taskId: String) {
        mutateSnapshot(eventType = null, undoable = true, customMessage = "Moved to Today.") { snap ->
            val target = snap.tasks.firstOrNull { it.id == taskId } ?: return@mutateSnapshot snap
            val remaining = snap.tasks.filterNot { it.id == taskId }
            snap.copy(tasks = listOf(target.copy(bucket = TaskBucket.TODAY, completedAtEpochMillis = null)) + remaining)
        }
    }

    fun updateTask(updated: TaskItem, eventType: EffortEventType? = null) {
        mutateSnapshot(eventType = eventType, undoable = false) { snap ->
            snap.copy(
                tasks = snap.tasks.map { if (it.id == updated.id) updated else it },
            )
        }
    }

    fun setTinyFirstStep(taskId: String, step: String) {
        val cleaned = step.trim()
        if (cleaned.isEmpty()) return
        mutateSnapshot(
            eventType = EffortEventType.TINY_STEP_ADDED,
            undoable = true,
            extraUiUpdate = { it.copy(stuckSheetTaskId = null) },
        ) { snap ->
            snap.copy(
                tasks = snap.tasks.map {
                    if (it.id == taskId) it.copy(nextStep = cleaned) else it
                },
            )
        }
    }

    fun applyTaskPlanB(taskId: String, planBText: String) {
        val cleaned = planBText.trim()
        if (cleaned.isEmpty()) return
        mutateSnapshot(
            eventType = EffortEventType.PLAN_B_USED,
            undoable = true,
            extraUiUpdate = { it.copy(stuckSheetTaskId = null) },
        ) { snap ->
            snap.copy(
                tasks = snap.tasks.map {
                    if (it.id == taskId) it.copy(title = cleaned, planB = it.planB.ifBlank { cleaned }) else it
                },
            )
        }
    }

    fun addSubtask(taskId: String, title: String) {
        val cleaned = title.trim()
        if (cleaned.isEmpty()) return
        val newSub = Subtask(id = UUID.randomUUID().toString(), title = cleaned)
        mutateSnapshot(eventType = EffortEventType.TINY_STEP_ADDED, undoable = false) { snap ->
            snap.copy(
                tasks = snap.tasks.map { task ->
                    if (task.id == taskId) task.copy(subtasks = task.subtasks + newSub) else task
                },
            )
        }
    }

    fun toggleSubtask(taskId: String, subtaskId: String) {
        val task = _uiState.value.snapshot.tasks.firstOrNull { it.id == taskId } ?: return
        val wasDone = task.subtasks.firstOrNull { it.id == subtaskId }?.done ?: false
        mutateSnapshot(
            eventType = if (!wasDone) EffortEventType.SUBTASK_DONE else null,
            sourceKey = if (!wasDone) "subtask:$taskId:$subtaskId" else null,
            undoable = false,
        ) { snap ->
            snap.copy(
                tasks = snap.tasks.map { item ->
                    if (item.id == taskId) {
                        item.copy(
                            subtasks = item.subtasks.map { sub ->
                                if (sub.id == subtaskId) sub.copy(done = !sub.done) else sub
                            },
                        )
                    } else {
                        item
                    }
                },
            )
        }
    }

    /** Explicit button reordering for Switch Access / keyboard parity (AR-3, AR-5). */
    fun moveSubtask(taskId: String, subtaskId: String, direction: Int) {
        mutateSnapshot(eventType = null, undoable = false) { snap ->
            snap.copy(
                tasks = snap.tasks.map { item ->
                    if (item.id != taskId) return@map item
                    val list = item.subtasks.toMutableList()
                    val index = list.indexOfFirst { it.id == subtaskId }
                    val target = index + direction
                    if (index !in list.indices || target !in list.indices) return@map item
                    val moved = list.removeAt(index)
                    list.add(target, moved)
                    item.copy(subtasks = list)
                },
            )
        }
    }

    fun removeSubtask(taskId: String, subtaskId: String) {
        mutateSnapshot(eventType = null, undoable = true, customMessage = "Step removed.") { snap ->
            snap.copy(
                tasks = snap.tasks.map { item ->
                    if (item.id == taskId) {
                        item.copy(subtasks = item.subtasks.filterNot { it.id == subtaskId })
                    } else {
                        item
                    }
                },
            )
        }
    }

    fun deleteTask(taskId: String) {
        mutateSnapshot(
            eventType = null,
            undoable = true,
            customMessage = "Task removed.",
            extraUiUpdate = { it.copy(activeDetailTaskId = null, stuckSheetTaskId = null) },
        ) { snap ->
            snap.copy(tasks = snap.tasks.filterNot { it.id == taskId })
        }
    }

    fun setEnergyLevel(level: EnergyLevel?) {
        val today = clockEpochDay()
        mutateSnapshot(eventType = null, undoable = false) { snap ->
            snap.copy(energyToday = level, energyEpochDay = today)
        }
    }

    fun toggleRestDay(enableRest: Boolean) {
        val today = clockEpochDay()
        mutateSnapshot(
            eventType = if (enableRest) EffortEventType.REST_DAY_CHOSEN else null,
            undoable = enableRest,
            extraUiUpdate = { it.copy(stuckSheetTaskId = null, oneThingMode = false) },
        ) { snap ->
            snap.copy(restDayEpochDay = if (enableRest) today else null)
        }
    }

    fun toggleRoutineStep(routineId: String, stepId: String) {
        val routine = _uiState.value.snapshot.routines.firstOrNull { it.id == routineId } ?: return
        val alreadyDone = stepId in routine.completedStepIdsToday
        mutateSnapshot(
            eventType = if (!alreadyDone) EffortEventType.ROUTINE_STEP_DONE else null,
            sourceKey = if (!alreadyDone) "routine-step:$routineId:$stepId" else null,
            undoable = false,
        ) { snap ->
            snap.copy(
                routines = snap.routines.map { item ->
                    if (item.id == routineId) {
                        val nextSet = if (alreadyDone) {
                            item.completedStepIdsToday - stepId
                        } else {
                            item.completedStepIdsToday + stepId
                        }
                        item.copy(completedStepIdsToday = nextSet)
                    } else {
                        item
                    }
                },
            )
        }
    }

    fun toggleRoutinePlanB(routineId: String, usePlanB: Boolean) {
        mutateSnapshot(
            eventType = if (usePlanB) EffortEventType.PLAN_B_USED else null,
            sourceKey = if (usePlanB) "routine-planb:$routineId" else null,
            undoable = false,
        ) { snap ->
            snap.copy(
                routines = snap.routines.map { item ->
                    if (item.id == routineId) item.copy(usePlanB = usePlanB) else item
                },
            )
        }
    }

    fun setRoutineReminder(routineId: String, minuteOfDay: Int?) {
        mutateSnapshot(eventType = null, undoable = false) { snap ->
            snap.copy(
                routines = snap.routines.map { item ->
                    if (item.id == routineId) item.copy(reminderMinuteOfDay = minuteOfDay) else item
                },
            )
        }
    }

    fun deleteRoutine(routineId: String) {
        mutateSnapshot(eventType = null, undoable = true, customMessage = "Routine removed.") { snap ->
            snap.copy(routines = snap.routines.filterNot { it.id == routineId })
        }
    }

    fun addRoutine(title: String, steps: List<String>, planBSteps: List<String>) {
        val cleaned = title.trim()
        val cleanSteps = steps.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleaned.isEmpty() || cleanSteps.isEmpty()) return
        val routine = RoutineItem(
            id = UUID.randomUUID().toString(),
            title = cleaned,
            standardSteps = cleanSteps.map { RoutineStep(UUID.randomUUID().toString(), it) },
            planBSteps = planBSteps.map { it.trim() }.filter { it.isNotEmpty() }
                .map { RoutineStep(UUID.randomUUID().toString(), it) },
            lastActiveEpochDay = clockEpochDay(),
        )
        mutateSnapshot(eventType = null, undoable = true, customMessage = "Routine saved.") { snap ->
            snap.copy(routines = snap.routines + routine)
        }
    }

    fun updateSettings(transform: (SensorySettings) -> SensorySettings) {
        mutateSnapshot(eventType = null, undoable = false) { snap ->
            snap.copy(settings = transform(snap.settings))
        }
        // If user hid points/badges while viewing Progress, return smoothly to Settings.
        _uiState.update { state ->
            if (!state.rewardSummary.showPointsAndBadges && state.selectedDestination == AppDestination.PROGRESS) {
                state.copy(selectedDestination = AppDestination.SETTINGS)
            } else {
                state
            }
        }
    }

    fun resetSensoryDefaults() {
        updateSettings { SensorySettings() }
    }

    fun undoLastAction() {
        val record = _uiState.value.activeUndo ?: return
        _uiState.update {
            it.copy(
                snapshot = record.previousSnapshot,
                activeUndo = null,
                oneThingAwaitingNext = false,
            )
        }
        reminderScheduler.syncReminders(record.previousSnapshot)
        scope.launch { store.save(record.previousSnapshot) }
    }

    fun generateExportPreview() {
        scope.launch {
            val exported = store.exportJson(_uiState.value.snapshot)
            _uiState.update { it.copy(lastExportPreview = exported) }
        }
    }

    fun dismissExportPreview() = _uiState.update { it.copy(lastExportPreview = null) }

    fun deleteAllLocalData() {
        scope.launch {
            reminderScheduler.cancelAll()
            store.clearAll()
            val fresh = AppSnapshot(lastOpenedEpochDay = clockEpochDay())
            store.save(fresh)
            _uiState.update {
                it.copy(
                    snapshot = fresh,
                    activeUndo = null,
                    activeDetailTaskId = null,
                    stuckSheetTaskId = null,
                    oneThingMode = false,
                    showWelcomeBackBanner = false,
                    lastExportPreview = null,
                )
            }
        }
    }

    private fun mutateSnapshot(
        eventType: EffortEventType?,
        sourceKey: String? = null,
        undoable: Boolean,
        customMessage: String? = null,
        extraUiUpdate: (AppUiState) -> AppUiState = { it },
        transform: (AppSnapshot) -> AppSnapshot,
    ) {
        val previous = _uiState.value.snapshot
        val today = clockEpochDay()
        val transformed = transform(previous)
        val alreadyRecorded = eventType != null && sourceKey != null &&
            transformed.effortEvents.any {
                it.type == eventType && it.sourceKey == sourceKey && it.epochDay == today
            }
        val withEvent = if (eventType != null && !alreadyRecorded) {
            transformed.copy(
                effortEvents = transformed.effortEvents + newEvent(eventType, today, sourceKey),
            )
        } else {
            transformed
        }

        val activeSettings = withEvent.settings
        val message = customMessage ?: eventType?.let {
            RewardEngine.feedbackMessage(
                type = it,
                rewardLevel = activeSettings.rewardLevel,
                calmMode = activeSettings.calmMode,
            )
        }
        val undoRecord = if (undoable && message != null) {
            UndoRecord(previousSnapshot = previous, message = message)
        } else {
            _uiState.value.activeUndo
        }

        _uiState.update { current ->
            extraUiUpdate(
                current.copy(
                    snapshot = withEvent,
                    activeUndo = undoRecord,
                ),
            )
        }
        reminderScheduler.syncReminders(withEvent)
        scope.launch { store.save(withEvent) }
    }

    private fun newEvent(
        type: EffortEventType,
        epochDay: Long,
        sourceKey: String? = null,
    ): EffortEvent = EffortEvent(
        id = UUID.randomUUID().toString(),
        type = type,
        timestampEpochMillis = clockEpochMillis(),
        epochDay = epochDay,
        sourceKey = sourceKey,
    )
}
