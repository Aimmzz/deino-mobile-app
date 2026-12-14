package com.deino.core.prayer.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

/**
 * Satu alarm untuk tiap slot (lima sholat dan tilawah): hanya kemunculan berikutnya yang dijadwalkan,
 * lalu saat alarm berbunyi [PrayerAlarmReceiver] menjadwalkan yang berikutnya lagi.
 */
internal class AndroidPrayerReminderScheduler(private val context: Context) : PrayerReminderScheduler {
    private val alarms = context.getSystemService(AlarmManager::class.java)

    override suspend fun replaceAll(reminders: List<Reminder>) {
        val next = reminders.groupBy { it.slot }.mapValues { (_, list) -> list.minBy { it.at } }
        val exact = canScheduleExact()
        (0 until REMINDER_SLOTS).forEach { slot ->
            val reminder = next[slot]
            val intent = PrayerAlarmReceiver.alarmIntent(context, slot, reminder)
            val pending = PendingIntent.getBroadcast(
                context,
                slot,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            alarms.cancel(pending)
            if (reminder != null) {
                val at = reminder.at.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
                if (exact) {
                    alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
                } else {
                    alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
                }
            }
        }
    }

    override fun canScheduleExact(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()

    override fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
