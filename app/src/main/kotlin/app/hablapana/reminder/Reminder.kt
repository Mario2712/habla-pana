package app.hablapana.reminder

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import app.hablapana.HablaApp
import app.hablapana.MainActivity
import app.hablapana.R
import app.hablapana.core.Reminders
import app.hablapana.core.Settings
import app.hablapana.data.ProgressRepository
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Tägliche Erinnerung. Ein ungenauer Wecker (braucht keine Sonderrechte) weckt den
 * [ReminderReceiver]; der zeigt die Benachrichtigung und plant den nächsten Tag.
 */
object Reminder {
    private const val CHANNEL = "reminder"
    private const val NOTIFICATION_ID = 43
    const val ACTION_FIRE = "app.hablapana.REMINDER"

    fun schedule(context: Context, settings: Settings) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val pi = pending(context)
        alarms.cancel(pi)
        if (!settings.reminder) return
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTime(settings.reminderMinute), pi)
    }

    /** Nächster Zeitpunkt zur gewählten Uhrzeit: heute, wenn noch nicht vorbei, sonst morgen. */
    fun nextTime(minuteOfDay: Int, now: ZonedDateTime = ZonedDateTime.now()): Long {
        val time = LocalTime.of(minuteOfDay / 60, minuteOfDay % 60)
        var at = ZonedDateTime.of(LocalDate.now(now.zone), time, now.zone)
        if (!at.isAfter(now.plusMinutes(1))) at = at.plusDays(1)
        return at.toInstant().toEpochMilli()
    }

    fun label(minuteOfDay: Int): String = "%02d:%02d".format(minuteOfDay / 60, minuteOfDay % 60)

    private fun pending(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, 7,
        Intent(context, ReminderReceiver::class.java).setAction(ACTION_FIRE),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    internal fun show(context: Context) {
        val app = context.applicationContext as HablaApp
        val progress = app.progress.state.value
        val (title, text) = Reminders.message(progress, app.lessons.all, ProgressRepository.today()) ?: return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, "Tägliche Erinnerung", NotificationManager.IMPORTANCE_DEFAULT),
        )
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        runCatching { manager.notify(NOTIFICATION_ID, notification) }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as HablaApp
        if (intent.action == Reminder.ACTION_FIRE) Reminder.show(context)
        Reminder.schedule(context, app.progress.state.value.settings)
    }
}
