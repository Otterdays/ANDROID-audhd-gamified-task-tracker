package app.audhd.tasktracker.rewards

import app.audhd.tasktracker.domain.model.EffortEvent
import app.audhd.tasktracker.domain.model.EffortEventType
import app.audhd.tasktracker.domain.model.RewardLevel

/**
 * Non-punitive effort badges (RR-4, RR-5, docs/03).
 * Never tied to streaks, social rank, randomness, or time-in-app.
 */
enum class EffortBadge(
    val title: String,
    val description: String,
) {
    STARTED_SMALL(
        title = "Started small",
        description = "Added a tiny first step or started a task.",
    ),
    HONEST_ADJUSTMENT(
        title = "Honest adjustment",
        description = "Moved a task to Not today or used Plan B without guilt.",
    ),
    REST_COUNTS(
        title = "Rest counts",
        description = "Chose a rest day when energy was low.",
    ),
    STEP_BY_STEP(
        title = "Step by step",
        description = "Completed 5 tasks or small steps at your own pace.",
    ),
    WELCOME_BACK(
        title = "Returned without rush",
        description = "Came back after a gap with progress kept.",
    ),
}

data class RewardSummary(
    val enabled: Boolean,
    val showPointsAndBadges: Boolean,
    val level: RewardLevel,
    val lifetimeEffortPoints: Int,
    val todayEffortPoints: Int,
    val tasksAndStepsCompleted: Int,
    val adjustmentsAndRestCount: Int,
    val earnedBadges: List<EffortBadge>,
) {
    companion object {
        val Disabled = RewardSummary(
            enabled = false,
            showPointsAndBadges = false,
            level = RewardLevel.OFF,
            lifetimeEffortPoints = 0,
            todayEffortPoints = 0,
            tasksAndStepsCompleted = 0,
            adjustmentsAndRestCount = 0,
            earnedBadges = emptyList(),
        )
    }
}

/**
 * Decoupled, strictly read-only reward interpreter (CLAUDE.md, docs/05, RR-1..RR-10).
 * Reads immutable EffortEvent history and never mutates tasks or routines.
 * Rules are deterministic and predictable: zero randomness, zero point loss, zero streaks.
 */
object RewardEngine {

    /** Predictable, fixed point schedule — effort counts, not just completion (RR-5, RR-8). */
    fun pointsFor(type: EffortEventType): Int = when (type) {
        EffortEventType.TASK_CAPTURED -> 1
        EffortEventType.TASK_STARTED -> 2
        EffortEventType.TINY_STEP_ADDED -> 2
        EffortEventType.SUBTASK_DONE -> 2
        EffortEventType.ROUTINE_STEP_DONE -> 2
        EffortEventType.TASK_DONE -> 3
        EffortEventType.HONEST_RESCHEDULE -> 1
        EffortEventType.PLAN_B_USED -> 2
        EffortEventType.REST_DAY_CHOSEN -> 3
        EffortEventType.RETURNED_AFTER_GAP -> 3
    }

    fun summarize(
        events: List<EffortEvent>,
        todayEpochDay: Long,
        rewardLevel: RewardLevel,
        calmMode: Boolean,
    ): RewardSummary {
        if (rewardLevel == RewardLevel.OFF || calmMode) {
            return RewardSummary.Disabled
        }

        if (rewardLevel == RewardLevel.MINIMAL) {
            return RewardSummary(
                enabled = true,
                showPointsAndBadges = false,
                level = RewardLevel.MINIMAL,
                lifetimeEffortPoints = 0,
                todayEffortPoints = 0,
                tasksAndStepsCompleted = 0,
                adjustmentsAndRestCount = 0,
                earnedBadges = emptyList(),
            )
        }

        val lifetimePoints = events.sumOf { pointsFor(it.type) }
        val todayPoints = events
            .filter { it.epochDay == todayEpochDay }
            .sumOf { pointsFor(it.type) }

        val completedCount = events.count {
            it.type == EffortEventType.TASK_DONE ||
                it.type == EffortEventType.SUBTASK_DONE ||
                it.type == EffortEventType.ROUTINE_STEP_DONE
        }

        val adjustmentsAndRest = events.count {
            it.type == EffortEventType.HONEST_RESCHEDULE ||
                it.type == EffortEventType.PLAN_B_USED ||
                it.type == EffortEventType.REST_DAY_CHOSEN
        }

        val badges = buildList {
            if (events.any { it.type == EffortEventType.TINY_STEP_ADDED || it.type == EffortEventType.TASK_STARTED }) {
                add(EffortBadge.STARTED_SMALL)
            }
            if (events.any { it.type == EffortEventType.HONEST_RESCHEDULE || it.type == EffortEventType.PLAN_B_USED }) {
                add(EffortBadge.HONEST_ADJUSTMENT)
            }
            if (events.any { it.type == EffortEventType.REST_DAY_CHOSEN }) {
                add(EffortBadge.REST_COUNTS)
            }
            if (completedCount >= 5) {
                add(EffortBadge.STEP_BY_STEP)
            }
            if (events.any { it.type == EffortEventType.RETURNED_AFTER_GAP }) {
                add(EffortBadge.WELCOME_BACK)
            }
        }

        return RewardSummary(
            enabled = true,
            showPointsAndBadges = true,
            level = rewardLevel,
            lifetimeEffortPoints = lifetimePoints,
            todayEffortPoints = todayPoints,
            tasksAndStepsCompleted = completedCount,
            adjustmentsAndRestCount = adjustmentsAndRest,
            earnedBadges = badges,
        )
    }

    /** Kind, literal, non-shaming immediate confirmation strings (docs/03, docs/09). */
    fun feedbackMessage(
        type: EffortEventType,
        rewardLevel: RewardLevel = RewardLevel.LIGHT,
        calmMode: Boolean = false,
    ): String {
        if (rewardLevel == RewardLevel.OFF || calmMode) {
            return when (type) {
                EffortEventType.TASK_CAPTURED -> "Saved."
                EffortEventType.TASK_STARTED -> "Started."
                EffortEventType.TINY_STEP_ADDED -> "Step saved."
                EffortEventType.SUBTASK_DONE -> "Step done."
                EffortEventType.ROUTINE_STEP_DONE -> "Routine step done."
                EffortEventType.TASK_DONE -> "Done."
                EffortEventType.HONEST_RESCHEDULE -> "Moved to Later."
                EffortEventType.PLAN_B_USED -> "Switched to Plan B."
                EffortEventType.REST_DAY_CHOSEN -> "Rest day set."
                EffortEventType.RETURNED_AFTER_GAP -> "Welcome back."
            }
        }
        return when (type) {
            EffortEventType.TASK_CAPTURED -> "Saved."
            EffortEventType.TASK_STARTED -> "You started."
            EffortEventType.TINY_STEP_ADDED -> "Made smaller."
            EffortEventType.SUBTASK_DONE -> "Small step done."
            EffortEventType.ROUTINE_STEP_DONE -> "Routine step done."
            EffortEventType.TASK_DONE -> "Done. Progress kept."
            EffortEventType.HONEST_RESCHEDULE -> "Not today. Moved, no penalty."
            EffortEventType.PLAN_B_USED -> "Nice adjustment."
            EffortEventType.REST_DAY_CHOSEN -> "Today is a good day to rest."
            EffortEventType.RETURNED_AFTER_GAP -> "Welcome back. No catch-up needed."
        }
    }
}
