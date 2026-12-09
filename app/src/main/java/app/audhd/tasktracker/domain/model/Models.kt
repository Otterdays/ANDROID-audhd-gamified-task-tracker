package app.audhd.tasktracker.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class TaskBucket {
    TODAY,
    LATER,
    DONE,
}

@Serializable
data class Subtask(
    val id: String,
    val title: String,
    val done: Boolean = false,
)

@Serializable
data class TaskItem(
    val id: String,
    val title: String,
    val notes: String = "",
    val nextStep: String = "",
    val planB: String = "",
    val subtasks: List<Subtask> = emptyList(),
    /** Minutes since midnight (0..1439) for concrete clock scheduling, or null if untimed. */
    val scheduledMinuteOfDay: Int? = null,
    /** Estimated duration in minutes, or null if untimed (FR-TASK-6). */
    val durationMinutes: Int? = null,
    /** Opt-in single calm reminder at scheduledMinuteOfDay (FR-TIME-2). Off by default. */
    val reminderEnabled: Boolean = false,
    val bucket: TaskBucket = TaskBucket.TODAY,
    val started: Boolean = false,
    val createdAtEpochMillis: Long = 0L,
    val completedAtEpochMillis: Long? = null,
) {
    /**
     * Returns true when a concrete scheduled time has passed today without shaming copy
     * (FR-TASK-4: rendered neutrally as "Scheduled time passed").
     */
    fun hasScheduledTimePassed(currentMinuteOfDay: Int): Boolean {
        val scheduled = scheduledMinuteOfDay ?: return false
        return bucket == TaskBucket.TODAY && currentMinuteOfDay > scheduled
    }

    /**
     * Proportional Time-Strip fill fraction clamped against a 60-minute visual reference.
     * Returns null when duration is unset so no fake estimate is rendered.
     */
    fun timeStripFillFraction(): Float? {
        val mins = durationMinutes ?: return null
        if (mins <= 0) return null
        return (mins / 60f).coerceIn(0.12f, 1.0f)
    }
}

@Serializable
data class RoutineStep(
    val id: String,
    val title: String,
)

@Serializable
data class RoutineItem(
    val id: String,
    val title: String,
    val standardSteps: List<RoutineStep>,
    val planBSteps: List<RoutineStep> = emptyList(),
    val usePlanB: Boolean = false,
    val completedStepIdsToday: Set<String> = emptySet(),
    val lastActiveEpochDay: Long = 0L,
    /** Optional opt-in daily reminder time in minutes since midnight (FR-RTN-1, FR-TIME-2). */
    val reminderMinuteOfDay: Int? = null,
) {
    val activeSteps: List<RoutineStep>
        get() = if (usePlanB && planBSteps.isNotEmpty()) planBSteps else standardSteps
}

@Serializable
enum class EnergyLevel {
    LOW,
    OK,
    GOOD,
}

@Serializable
enum class ThemeChoice {
    FOLLOW_SYSTEM,
    LIGHT,
    DARK,
    HIGH_CONTRAST_LIGHT,
    HIGH_CONTRAST_DARK,
}

@Serializable
enum class RewardLevel {
    OFF,
    MINIMAL,
    LIGHT,
}

/**
 * Persisted sensory & accessibility preferences (SR-1..SR-6, AR-1..AR-12, RR-1, FR-TIME-2).
 * Sound, haptics, and notifications are strictly OFF by default (CLAUDE.md).
 */
@Serializable
data class SensorySettings(
    val calmMode: Boolean = false,
    val reducedMotion: Boolean = false,
    val soundsEnabled: Boolean = false,
    val hapticsEnabled: Boolean = false,
    val simpleLayout: Boolean = false,
    val themeChoice: ThemeChoice = ThemeChoice.FOLLOW_SYSTEM,
    val useWallpaperColors: Boolean = false,
    val useSystemFont: Boolean = false,
    val rewardLevel: RewardLevel = RewardLevel.LIGHT,
    val showEnergyCheckIn: Boolean = true,
    val todayCapOk: Int = 4,
    val todayCapLow: Int = 2,
    val remindersEnabled: Boolean = false,
    val quietHoursEnabled: Boolean = true,
    val quietStartMinute: Int = 22 * 60,
    val quietEndMinute: Int = 8 * 60,
    val hideReminderTextOnLockScreen: Boolean = true,
) {
    /** Returns true when currentMinuteOfDay falls inside user-configured Quiet Hours. */
    fun isInQuietHours(currentMinuteOfDay: Int): Boolean {
        if (!quietHoursEnabled) return false
        val current = ((currentMinuteOfDay % 1440) + 1440) % 1440
        val start = ((quietStartMinute % 1440) + 1440) % 1440
        val end = ((quietEndMinute % 1440) + 1440) % 1440
        if (start == end) return false
        return if (start < end) {
            current in start until end
        } else {
            current >= start || current < end
        }
    }
}

@Serializable
enum class EffortEventType {
    TASK_CAPTURED,
    TASK_STARTED,
    TINY_STEP_ADDED,
    SUBTASK_DONE,
    TASK_DONE,
    ROUTINE_STEP_DONE,
    HONEST_RESCHEDULE,
    PLAN_B_USED,
    REST_DAY_CHOSEN,
    RETURNED_AFTER_GAP,
}

@Serializable
data class EffortEvent(
    val id: String,
    val type: EffortEventType,
    val timestampEpochMillis: Long,
    val epochDay: Long,
    /** Optional entity key so harmless repeated toggling never inflates or spams events. */
    val sourceKey: String? = null,
)

@Serializable
data class AppSnapshot(
    val schemaVersion: Int = 1,
    val tasks: List<TaskItem> = emptyList(),
    val routines: List<RoutineItem> = emptyList(),
    val settings: SensorySettings = SensorySettings(),
    val energyToday: EnergyLevel? = null,
    val energyEpochDay: Long = 0L,
    val restDayEpochDay: Long? = null,
    val lastOpenedEpochDay: Long = 0L,
    val effortEvents: List<EffortEvent> = emptyList(),
)
