package app.audhd.tasktracker.ui

import app.audhd.tasktracker.data.AppStateStore
import app.audhd.tasktracker.domain.model.AppSnapshot
import app.audhd.tasktracker.domain.model.EnergyLevel
import app.audhd.tasktracker.domain.model.RewardLevel
import app.audhd.tasktracker.domain.model.RoutineItem
import app.audhd.tasktracker.domain.model.RoutineStep
import app.audhd.tasktracker.domain.model.SensorySettings
import app.audhd.tasktracker.domain.model.TaskBucket
import app.audhd.tasktracker.domain.model.TaskItem
import app.audhd.tasktracker.notifications.ReminderScheduler
import app.audhd.tasktracker.notifications.computeNextTriggerMillis
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneOffset
import java.time.ZonedDateTime

private class FakeReminderScheduler : ReminderScheduler {
    var syncCount = 0
    var cancelCount = 0
    var lastSynced: AppSnapshot? = null

    override fun syncReminders(snapshot: AppSnapshot) {
        syncCount += 1
        lastSynced = snapshot
    }

    override fun cancelAll() {
        cancelCount += 1
    }
}

private class InMemoryAppStore(initial: AppSnapshot = AppSnapshot()) : AppStateStore {
    var current: AppSnapshot = initial

    override suspend fun load(): AppSnapshot = current
    override suspend fun save(snapshot: AppSnapshot) {
        current = snapshot
    }

    override suspend fun exportJson(snapshot: AppSnapshot): String = "{\"tasks\":${snapshot.tasks.size}}"
    override suspend fun clearAll() {
        current = AppSnapshot()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TaskTrackerControllerTest {

    @Test
    fun defaultSensorySettingsKeepSoundAndHapticsOff() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val controller = TaskTrackerController(
            store = InMemoryAppStore(),
            scope = TestScope(dispatcher),
            clockEpochDay = { 100L },
            clockMinuteOfDay = { 600 },
            clockEpochMillis = { 1000L },
        )
        advanceUntilIdle()

        val settings = controller.uiState.value.settings
        assertFalse(settings.soundsEnabled)
        assertFalse(settings.hapticsEnabled)
        assertFalse(settings.useWallpaperColors)
        assertFalse(settings.remindersEnabled)
        assertTrue(settings.quietHoursEnabled)
        assertTrue(settings.hideReminderTextOnLockScreen)
    }

    @Test
    fun fastCaptureDoneUndoAndNotTodayWorkWithRewardsOff() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val store = InMemoryAppStore()
        val controller = TaskTrackerController(
            store = store,
            scope = TestScope(dispatcher),
            clockEpochDay = { 100L },
            clockMinuteOfDay = { 600 },
            clockEpochMillis = { 1000L },
        )
        advanceUntilIdle()

        // Turn rewards completely off (RR-1): core task tracking must remain fully functional.
        controller.updateSettings { it.copy(rewardLevel = RewardLevel.OFF) }
        assertFalse(controller.uiState.value.rewardSummary.enabled)
        assertFalse(AppDestination.PROGRESS in controller.uiState.value.visibleDestinations)

        // FR-CAP-1: Capture with title only, zero required fields.
        controller.captureTask(title = "Clear kitchen counter")
        advanceUntilIdle()
        val task = controller.uiState.value.allTodayTasks.single()
        assertEquals("Clear kitchen counter", task.title)

        // Done + Undo restores exact state (FR-TASK-2).
        controller.markTaskDone(task.id)
        advanceUntilIdle()
        assertTrue(controller.uiState.value.allTodayTasks.isEmpty())
        assertEquals(1, controller.uiState.value.completedTasks.size)

        controller.undoLastAction()
        advanceUntilIdle()
        assertEquals(1, controller.uiState.value.allTodayTasks.size)

        // Not today moves to Later without penalty (FR-TIME-5).
        controller.moveTaskNotToday(task.id)
        advanceUntilIdle()
        assertTrue(controller.uiState.value.allTodayTasks.isEmpty())
        assertEquals(1, controller.uiState.value.laterTasks.size)
    }

    @Test
    fun oneThingModeDoesNotAutoAdvanceAfterCompletion() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val controller = TaskTrackerController(
            store = InMemoryAppStore(),
            scope = TestScope(dispatcher),
            clockEpochDay = { 100L },
            clockMinuteOfDay = { 600 },
            clockEpochMillis = { 1000L },
        )
        advanceUntilIdle()

        controller.captureTask("Task one")
        controller.captureTask("Task two")
        controller.toggleOneThingMode(true)
        advanceUntilIdle()

        val firstId = controller.uiState.value.visibleTodayTasks.first().id
        controller.markTaskDone(firstId)
        advanceUntilIdle()

        assertTrue(controller.uiState.value.oneThingAwaitingNext)
        controller.continueToNextInOneThing()
        assertFalse(controller.uiState.value.oneThingAwaitingNext)
    }

    @Test
    fun lowEnergyScopingAndWelcomeBackAfterGap() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val initial = AppSnapshot(
            lastOpenedEpochDay = 95L,
            routines = listOf(
                RoutineItem(
                    id = "r1",
                    title = "Morning",
                    standardSteps = listOf(RoutineStep("s1", "Water")),
                    completedStepIdsToday = setOf("s1"),
                    lastActiveEpochDay = 95L,
                ),
            ),
        )
        val controller = TaskTrackerController(
            store = InMemoryAppStore(initial),
            scope = TestScope(dispatcher),
            clockEpochDay = { 100L },
            clockMinuteOfDay = { 600 },
            clockEpochMillis = { 1000L },
        )
        advanceUntilIdle()

        assertTrue(controller.uiState.value.showWelcomeBackBanner)
        assertTrue(controller.uiState.value.snapshot.routines.single().completedStepIdsToday.isEmpty())

        controller.captureTask("A")
        controller.captureTask("B")
        controller.captureTask("C")
        controller.setEnergyLevel(EnergyLevel.LOW)
        advanceUntilIdle()

        assertEquals(2, controller.uiState.value.visibleTodayTasks.size)
        assertEquals(1, controller.uiState.value.overflowTodayTasks.size)
    }

    @Test
    fun timeStripAndScheduledTimePassedHelpers() {
        val untimed = TaskItem(id = "1", title = "Call clinic")
        assertNull(untimed.timeStripFillFraction())
        assertFalse(untimed.hasScheduledTimePassed(currentMinuteOfDay = 700))

        val timed = TaskItem(
            id = "2",
            title = "Reply to email",
            scheduledMinuteOfDay = 600,
            durationMinutes = 15,
            bucket = TaskBucket.TODAY,
        )
        assertEquals(0.25f, timed.timeStripFillFraction()!!, 0.001f)
        assertFalse(timed.hasScheduledTimePassed(currentMinuteOfDay = 590))
        assertTrue(timed.hasScheduledTimePassed(currentMinuteOfDay = 610))
    }

    @Test
    fun minimalRewardLevelHidesProgressTabAndIdempotentTogglingPreventsSpam() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val controller = TaskTrackerController(
            store = InMemoryAppStore(),
            scope = TestScope(dispatcher),
            clockEpochDay = { 100L },
            clockMinuteOfDay = { 600 },
            clockEpochMillis = { 1000L },
        )
        advanceUntilIdle()

        controller.updateSettings { it.copy(rewardLevel = RewardLevel.MINIMAL) }
        assertTrue(controller.uiState.value.rewardSummary.enabled)
        assertFalse(controller.uiState.value.rewardSummary.showPointsAndBadges)
        assertFalse(AppDestination.PROGRESS in controller.uiState.value.visibleDestinations)

        // Repeatedly toggling a subtask (harmless fidgeting/stimming) does not inflate effort events.
        controller.captureTask("Sort desk")
        advanceUntilIdle()
        val taskId = controller.uiState.value.allTodayTasks.single().id
        controller.addSubtask(taskId, "Pick up 1 pen")
        advanceUntilIdle()
        val subId = controller.uiState.value.allTodayTasks.single().subtasks.single().id

        val beforeEvents = controller.uiState.value.snapshot.effortEvents.size
        controller.toggleSubtask(taskId, subId) // done -> records 1 SUBTASK_DONE
        controller.toggleSubtask(taskId, subId) // undone
        controller.toggleSubtask(taskId, subId) // done again -> deduplicated same day
        advanceUntilIdle()

        assertEquals(beforeEvents + 1, controller.uiState.value.snapshot.effortEvents.size)
    }

    @Test
    fun freshStartMovesTodayToLaterWithUndoAndSyncsReminders() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val scheduler = FakeReminderScheduler()
        val controller = TaskTrackerController(
            store = InMemoryAppStore(AppSnapshot(lastOpenedEpochDay = 90L)),
            reminderScheduler = scheduler,
            scope = TestScope(dispatcher),
            clockEpochDay = { 100L },
            clockMinuteOfDay = { 600 },
            clockEpochMillis = { 1000L },
        )
        advanceUntilIdle()
        assertTrue(controller.uiState.value.showWelcomeBackBanner)

        controller.captureTask("Task A")
        controller.captureTask("Task B")
        advanceUntilIdle()
        assertEquals(2, controller.uiState.value.allTodayTasks.size)

        controller.freshStartMoveTodayToLater()
        advanceUntilIdle()
        assertFalse(controller.uiState.value.showWelcomeBackBanner)
        assertTrue(controller.uiState.value.allTodayTasks.isEmpty())
        assertEquals(2, controller.uiState.value.laterTasks.size)

        controller.undoLastAction()
        advanceUntilIdle()
        assertEquals(2, controller.uiState.value.allTodayTasks.size)
        assertTrue(scheduler.syncCount > 0)

        controller.deleteAllLocalData()
        advanceUntilIdle()
        assertEquals(1, scheduler.cancelCount)
    }

    @Test
    fun quietHoursAndNextTriggerComputationRespectScheduleRules() {
        val settings = SensorySettings(
            quietHoursEnabled = true,
            quietStartMinute = 22 * 60,
            quietEndMinute = 8 * 60,
        )
        assertTrue(settings.isInQuietHours(23 * 60))
        assertTrue(settings.isInQuietHours(2 * 60))
        assertFalse(settings.isInQuietHours(10 * 60))
        assertFalse(settings.copy(quietHoursEnabled = false).isInQuietHours(23 * 60))

        val now = ZonedDateTime.of(2026, 12, 9, 10, 0, 0, 0, ZoneOffset.UTC)
        assertNotNull(computeNextTriggerMillis(11 * 60, now = now, allowNextDayFallback = false))
        assertNull(computeNextTriggerMillis(9 * 60, now = now, allowNextDayFallback = false))
        assertNotNull(computeNextTriggerMillis(9 * 60, now = now, allowNextDayFallback = true))
    }
}
