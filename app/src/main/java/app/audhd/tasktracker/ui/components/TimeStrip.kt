package app.audhd.tasktracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.audhd.tasktracker.domain.model.TaskItem
import app.audhd.tasktracker.ui.theme.LocalSensoryState
import java.util.Locale

fun formatMinuteOfDay(minuteOfDay: Int): String {
    val wrapped = ((minuteOfDay % 1440) + 1440) % 1440
    val hour24 = wrapped / 60
    val minute = wrapped % 60
    val amPm = if (hour24 < 12) "AM" else "PM"
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return String.format(Locale.US, "%d:%02d %s", hour12, minute, amPm)
}

fun formatTimeWindow(startMinute: Int?, durationMinutes: Int?): String? {
    return when {
        startMinute != null && durationMinutes != null && durationMinutes > 0 ->
            "${formatMinuteOfDay(startMinute)} \u2192 ${formatMinuteOfDay(startMinute + durationMinutes)}"
        startMinute != null -> formatMinuteOfDay(startMinute)
        durationMinutes != null && durationMinutes > 0 -> "Flexible time"
        else -> null
    }
}

@Composable
fun ClockAnchorPill(
    currentMinuteOfDay: Int,
    modifier: Modifier = Modifier,
) {
    val formatted = formatMinuteOfDay(currentMinuteOfDay)
    Surface(
        modifier = modifier.semantics { contentDescription = "Current time $formatted" },
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text = formatted,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

/**
 * Signature Pattern: The Proportional Time-Strip (DESIGN.md, docs/09 §5).
 * Makes concrete clock windows and durations spatially legible without ticking anxiety or red alarms.
 */
@Composable
fun ProportionalTimeStrip(
    task: TaskItem,
    currentMinuteOfDay: Int,
    modifier: Modifier = Modifier,
) {
    val windowLabel = formatTimeWindow(task.scheduledMinuteOfDay, task.durationMinutes)
    val duration = task.durationMinutes?.takeIf { it > 0 }
    if (windowLabel == null && duration == null) return

    val sensory = LocalSensoryState.current
    val timePassed = task.hasScheduledTimePassed(currentMinuteOfDay)
    val fillFraction = task.timeStripFillFraction()

    val anchorColor = if (timePassed) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.primary
    }

    val summaryDesc = buildString {
        if (timePassed) append("Scheduled time passed. ")
        if (windowLabel != null) append(windowLabel).append(". ")
        if (duration != null) append("$duration minutes.")
    }.trim()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = summaryDesc },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (windowLabel != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = anchorColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = windowLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = anchorColor,
                    )
                }
            }
            if (duration != null) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = MaterialTheme.shapes.extraSmall,
                ) {
                    Text(
                        text = "$duration min",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }

        if (fillFraction != null) {
            val trackShape = RoundedCornerShape(4.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(trackShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clearAndSetSemantics {},
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fillFraction)
                        .fillMaxHeight()
                        .clip(trackShape)
                        .background(
                            if (sensory.calmMode && !timePassed) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                anchorColor
                            },
                        ),
                )
            }
        }
    }
}

/**
 * Quiet Wayfinder Task Card (docs/09 §6.3).
 * Uses full border + tonal surface contrast (no one-sided border bar per craft-floor.md),
 * explicit multi-cue states (never color alone), and FlowRow button wrapping for 200% font scale.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskCard(
    task: TaskItem,
    isActiveFocus: Boolean,
    currentMinuteOfDay: Int,
    onOpenDetail: () -> Unit,
    onDone: () -> Unit,
    onStuck: () -> Unit,
    onNotToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sensory = LocalSensoryState.current
    val timePassed = task.hasScheduledTimePassed(currentMinuteOfDay)
    val completedSubs = task.subtasks.count { it.done }

    val borderStroke = when {
        isActiveFocus -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        sensory.highContrast -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Surface(
        onClick = onOpenDetail,
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction("Mark ${task.title} done") {
                        onDone()
                        true
                    },
                    CustomAccessibilityAction("I'm stuck on ${task.title}") {
                        onStuck()
                        true
                    },
                    CustomAccessibilityAction("Move ${task.title} to Not today") {
                        onNotToday()
                        true
                    },
                )
            },
        shape = MaterialTheme.shapes.medium,
        color = if (isActiveFocus) {
            MaterialTheme.colorScheme.surfaceContainerLowest
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = borderStroke,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ProportionalTimeStrip(
                task = task,
                currentMinuteOfDay = currentMinuteOfDay,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (isActiveFocus) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = MaterialTheme.shapes.extraSmall,
                    ) {
                        Text(
                            text = "Up next",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            if (task.nextStep.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Next step: ${task.nextStep}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    )
                }
            }

            if (task.subtasks.isNotEmpty() && !sensory.simpleLayout) {
                Text(
                    text = "Steps: $completedSubs of ${task.subtasks.size} done",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (timePassed) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbTwilight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Scheduled time passed · Move or start anytime",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }

            if (isActiveFocus) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onDone,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics { contentDescription = "Mark ${task.title} done" },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Done")
                    }

                    FilledTonalButton(
                        onClick = onStuck,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics { contentDescription = "Shrink or break down ${task.title}" },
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
                        onClick = onNotToday,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics { contentDescription = "Move ${task.title} to Not today" },
                    ) {
                        Text("Not today")
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Tap for steps and options",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
