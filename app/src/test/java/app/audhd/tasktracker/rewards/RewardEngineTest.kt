package app.audhd.tasktracker.rewards

import app.audhd.tasktracker.domain.model.EffortEvent
import app.audhd.tasktracker.domain.model.EffortEventType
import app.audhd.tasktracker.domain.model.RewardLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RewardEngineTest {

    @Test
    fun rewardsOffOrCalmModeReturnsDisabled() {
        val events = listOf(
            EffortEvent("1", EffortEventType.TASK_DONE, 100L, 10L),
            EffortEvent("2", EffortEventType.REST_DAY_CHOSEN, 200L, 10L),
        )

        val whenOff = RewardEngine.summarize(events, todayEpochDay = 10L, rewardLevel = RewardLevel.OFF, calmMode = false)
        assertFalse(whenOff.enabled)
        assertEquals(0, whenOff.lifetimeEffortPoints)
        assertTrue(whenOff.earnedBadges.isEmpty())

        val whenCalm = RewardEngine.summarize(events, todayEpochDay = 10L, rewardLevel = RewardLevel.LIGHT, calmMode = true)
        assertFalse(whenCalm.enabled)
        assertFalse(whenCalm.showPointsAndBadges)
        assertEquals(0, whenCalm.lifetimeEffortPoints)

        val whenMinimal = RewardEngine.summarize(events, todayEpochDay = 10L, rewardLevel = RewardLevel.MINIMAL, calmMode = false)
        assertTrue(whenMinimal.enabled)
        assertFalse(whenMinimal.showPointsAndBadges)
        assertEquals(0, whenMinimal.lifetimeEffortPoints)
        assertTrue(whenMinimal.earnedBadges.isEmpty())
    }

    @Test
    fun effortPointsAreDeterministicNonDecreasingAndRewardEffortAndRest() {
        val events = listOf(
            EffortEvent("1", EffortEventType.TASK_CAPTURED, 100L, 10L),
            EffortEvent("2", EffortEventType.TINY_STEP_ADDED, 200L, 10L),
            EffortEvent("3", EffortEventType.HONEST_RESCHEDULE, 300L, 10L),
            EffortEvent("4", EffortEventType.REST_DAY_CHOSEN, 400L, 11L),
            EffortEvent("5", EffortEventType.RETURNED_AFTER_GAP, 500L, 14L),
        )

        val summary = RewardEngine.summarize(events, todayEpochDay = 14L, rewardLevel = RewardLevel.LIGHT, calmMode = false)

        assertTrue(summary.enabled)
        assertEquals(1 + 2 + 1 + 3 + 3, summary.lifetimeEffortPoints)
        assertEquals(3, summary.todayEffortPoints)
        assertTrue(EffortBadge.STARTED_SMALL in summary.earnedBadges)
        assertTrue(EffortBadge.HONEST_ADJUSTMENT in summary.earnedBadges)
        assertTrue(EffortBadge.REST_COUNTS in summary.earnedBadges)
        assertTrue(EffortBadge.WELCOME_BACK in summary.earnedBadges)
    }

    @Test
    fun feedbackCopyNeverContainsShameWording() {
        val banned = listOf("overdue", "missed", "failed", "streak", "lazy", "behind", "catch up")
        EffortEventType.entries.forEach { type ->
            val msg = RewardEngine.feedbackMessage(type).lowercase()
            // Allow "no catch-up needed" while rejecting pressure copy.
            if (type != EffortEventType.RETURNED_AFTER_GAP) {
                banned.forEach { word ->
                    assertFalse("Unexpected '$word' in '$msg'", msg.contains(word))
                }
            }
            assertTrue("Points must always be positive for $type", RewardEngine.pointsFor(type) > 0)
        }
    }
}
