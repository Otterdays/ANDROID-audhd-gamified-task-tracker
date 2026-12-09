package app.audhd.tasktracker.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import app.audhd.tasktracker.MainActivity
import app.audhd.tasktracker.R
import app.audhd.tasktracker.data.LocalJsonAppStore
import app.audhd.tasktracker.domain.model.AppSnapshot
import app.audhd.tasktracker.domain.model.TaskBucket
import kotlinx.coroutines.runBlocking
import java.io.File
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

interface ReminderScheduler {
    fun syncReminders(snapshot: AppSnapshot)
    fun cancelAll()
}

object NoOpReminderScheduler : ReminderScheduler {
    override fun syncReminders(snapshot: AppSnapshot) = Unit
    override fun cancelAll() = Unit
}

/**
 * Pure helper for scheduling the next upcoming occurrence of a clock time (0..1439)
 * without ever scheduling into the past or creating nag loops (FR-TIME-2).
 */
fun computeNextTriggerMillis(
    minuteOfDay: Int,
    now: ZonedDateTime = ZonedDateTime.now(),
    allowNextDayFallback: Boolean = false,
): Long? {
    val clamped = ((minuteOfDay % 1440) + 1440) % 1440
    val targetTime = LocalTime.of(clamped / 60, clamped % 60)
    val todayCandidate = now.toLocalDate().atTime(targetTime).atZone(now.zone)
    return when {
        todayCandidate.isAfter(now) -> todayCandidate.toInstant().toEpochMilli()
        allowNextDayFallback -> todayCandidate.plusDays(1).toInstant().toEpochMilli()
        else -> null
    }
}

/**
 * Opt-in, silent-by-default Android notification scheduler (FR-TIME-2, SR-2, SR-3, PR-2).
 * Uses AlarmManager.setWindow (5-minute window) so SCHEDULE_EXACT_ALARM is never required.
 * Never creates missed-day or streak channels.
 */
class AndroidReminderScheduler(
    private val context: Context,
) : ReminderScheduler {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun ensureChannels() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val taskChannel = NotificationChannel(
            CHANNEL_TASK_REMINDERS,
            "Task reminders",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Optional single reminders you set on individual tasks. Silent by default."
            setSound(null, null)
            enableVibration(false)
        }
        val routineChannel = NotificationChannel(
            CHANNEL_ROUTINE_REMINDERS,
            "Routine reminders",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Optional single reminders you set on routines. Silent by default."
            setSound(null, null)
            enableVibration(false)
        }
        manager.createNotificationChannel(taskChannel)
        manager.createNotificationChannel(routineChannel)
    }

    override fun syncReminders(snapshot: AppSnapshot) {
        cancelAll()

        val settings = snapshot.settings
        val today = LocalDate.now().toEpochDay()
        if (!settings.remindersEnabled || snapshot.restDayEpochDay == today) {
            return
        }
        if (!hasNotificationPermission(context)) {
            return
        }

        ensureChannels()
        val now = ZonedDateTime.now()
        val scheduledKeys = mutableSetOf<String>()

        snapshot.tasks
            .filter {
                it.bucket == TaskBucket.TODAY &&
                    it.reminderEnabled &&
                    it.scheduledMinuteOfDay != null
            }
            .forEach { task ->
                val minute = task.scheduledMinuteOfDay ?: return@forEach
                if (settings.isInQuietHours(minute)) return@forEach
                val triggerAt = computeNextTriggerMillis(minute, now, allowNextDayFallback = false)
                    ?: return@forEach
                val key = "task:${task.id}"
                scheduleWindow(
                    requestCode = key.hashCode(),
                    triggerAtMillis = triggerAt,
                    kind = KIND_TASK,
                    entityId = task.id,
                )
                scheduledKeys.add(key)
            }

        snapshot.routines
            .filter { it.reminderMinuteOfDay != null }
            .forEach { routine ->
                val minute = routine.reminderMinuteOfDay ?: return@forEach
                if (settings.isInQuietHours(minute)) return@forEach
                val triggerAt = computeNextTriggerMillis(minute, now, allowNextDayFallback = true)
                    ?: return@forEach
                val key = "routine:${routine.id}"
                scheduleWindow(
                    requestCode = key.hashCode(),
                    triggerAtMillis = triggerAt,
                    kind = KIND_ROUTINE,
                    entityId = routine.id,
                )
                scheduledKeys.add(key)
            }

        prefs.edit().putStringSet(KEY_SCHEDULED_IDS, scheduledKeys).apply()
    }

    override fun cancelAll() {
        val manager = alarmManager ?: return
        val previous = prefs.getStringSet(KEY_SCHEDULED_IDS, emptySet()).orEmpty()
        previous.forEach { key ->
            val parts = key.split(":", limit = 2)
            if (parts.size == 2) {
                val intent = buildReceiverIntent(context, parts[0], parts[1])
                val pending = PendingIntent.getBroadcast(
                    context,
                    key.hashCode(),
                    intent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
                )
                if (pending != null) {
                    manager.cancel(pending)
                    pending.cancel()
                }
            }
        }
        prefs.edit().remove(KEY_SCHEDULED_IDS).apply()
    }

    private fun scheduleWindow(
        requestCode: Int,
        triggerAtMillis: Long,
        kind: String,
        entityId: String,
    ) {
        val manager = alarmManager ?: return
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            buildReceiverIntent(context, kind, entityId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        manager.setWindow(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            REMINDER_WINDOW_MILLIS,
            pending,
        )
    }

    companion object {
        const val CHANNEL_TASK_REMINDERS = "task_reminders"
        const val CHANNEL_ROUTINE_REMINDERS = "routine_reminders"
        const val EXTRA_KIND = "extra_reminder_kind"
        const val EXTRA_ENTITY_ID = "extra_reminder_entity_id"
        const val KIND_TASK = "task"
        const val KIND_ROUTINE = "routine"
        private const val PREFS_NAME = "waymark_reminders"
        private const val KEY_SCHEDULED_IDS = "scheduled_ids"
        private const val REMINDER_WINDOW_MILLIS = 5 * 60 * 1000L

        fun hasNotificationPermission(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        }

        fun buildReceiverIntent(context: Context, kind: String, entityId: String): Intent =
            Intent(context, ReminderReceiver::class.java).apply {
                putExtra(EXTRA_KIND, kind)
                putExtra(EXTRA_ENTITY_ID, entityId)
            }
    }
}

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (!AndroidReminderScheduler.hasNotificationPermission(context)) return

        val kind = intent.getStringExtra(AndroidReminderScheduler.EXTRA_KIND) ?: return
        val entityId = intent.getStringExtra(AndroidReminderScheduler.EXTRA_ENTITY_ID) ?: return

        val store = LocalJsonAppStore(File(context.filesDir, "audhd_task_tracker_v1.json"))
        val snapshot = runBlocking { store.load() }
        val settings = snapshot.settings
        val today = LocalDate.now().toEpochDay()
        val nowMinute = LocalTime.now().let { it.hour * 60 + it.minute }

        // Respect user opt-out, Rest Day, and Quiet Hours (FR-TIME-2, SR-2).
        if (!settings.remindersEnabled || snapshot.restDayEpochDay == today || settings.isInQuietHours(nowMinute)) {
            return
        }

        val (channelId, title, body, publicBody) = when (kind) {
            AndroidReminderScheduler.KIND_TASK -> {
                val task = snapshot.tasks.firstOrNull {
                    it.id == entityId && it.bucket == TaskBucket.TODAY && it.reminderEnabled
                } ?: return
                val detail = task.nextStep.ifBlank { "Scheduled time. Start or move anytime." }
                ReminderPayload(
                    channelId = AndroidReminderScheduler.CHANNEL_TASK_REMINDERS,
                    title = task.title,
                    body = detail,
                    publicBody = "Scheduled task reminder",
                )
            }

            AndroidReminderScheduler.KIND_ROUTINE -> {
                val routine = snapshot.routines.firstOrNull {
                    it.id == entityId && it.reminderMinuteOfDay != null
                } ?: return
                ReminderPayload(
                    channelId = AndroidReminderScheduler.CHANNEL_ROUTINE_REMINDERS,
                    title = routine.title,
                    body = "Routine ready when you are. Plan B is available anytime.",
                    publicBody = "Scheduled routine reminder",
                )
            }

            else -> return
        }

        AndroidReminderScheduler(context).ensureChannels()

        val openAppIntent = PendingIntent.getActivity(
            context,
            entityId.hashCode(),
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        if (settings.hideReminderTextOnLockScreen) {
            val publicVersion = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(context.getString(R.string.app_name))
                .setContentText(publicBody)
                .setSilent(true)
                .build()
            builder
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setPublicVersion(publicVersion)
        } else {
            builder.setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        }

        try {
            NotificationManagerCompat.from(context).notify(entityId.hashCode(), builder.build())
        } catch (_: SecurityException) {
            // Permission revoked concurrently; fail silently without crashing.
        }
    }

    private data class ReminderPayload(
        val channelId: String,
        val title: String,
        val body: String,
        val publicBody: String,
    )
}
