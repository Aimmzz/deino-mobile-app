package com.deino.core.prayer.reminder

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.deino.core.prayer.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.datetime.toInstant
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Menampilkan notifikasi waktu sholat atau tilawah, lalu menyusun ulang pengingat berikutnya. */
class PrayerAlarmReceiver : BroadcastReceiver(), KoinComponent {
    private val sync: PrayerReminderSync by inject()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_PRAYER_ALARM) showNotification(context, intent)
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                sync.sync()
            } finally {
                pending.finish()
            }
        }
    }

    private fun showNotification(context: Context, intent: Intent) {
        val slot = intent.getIntExtra(EXTRA_SLOT, -1).takeIf { it in 0 until REMINDER_SLOTS } ?: return
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        // HP mati saat waktunya tiba: jangan beri notifikasi yang sudah basi.
        val at = intent.getLongExtra(EXTRA_AT, 0L)
        if (System.currentTimeMillis() - at > STALE_AFTER_MS) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Pengingat ibadah", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Notifikasi waktu sholat dan tilawah"
            },
        )
        val open = context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
            PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE)
        }
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_prayer_notification)
            .setContentTitle(title)
            .setContentText(intent.getStringExtra(EXTRA_BODY).orEmpty())
            .setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        manager.notify(NOTIFICATION_BASE_ID + slot, notification)
    }

    internal companion object {
        private const val ACTION_PRAYER_ALARM = "com.deino.core.prayer.PRAYER_ALARM"
        private const val EXTRA_SLOT = "slot"
        private const val EXTRA_AT = "at"
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_BODY = "body"
        private const val CHANNEL_ID = "prayer_reminder"
        private const val NOTIFICATION_BASE_ID = 1_000
        private const val STALE_AFTER_MS = 30 * 60 * 1_000L

        /** Intent alarm untuk [slot]; ekstra diabaikan saat membatalkan, jadi [reminder] boleh null. */
        fun alarmIntent(context: Context, slot: Int, reminder: Reminder?): Intent =
            Intent(context, PrayerAlarmReceiver::class.java)
                .setAction(ACTION_PRAYER_ALARM)
                .putExtra(EXTRA_SLOT, slot)
                .apply {
                    if (reminder == null) return@apply
                    putExtra(EXTRA_AT, reminder.at.toInstantMillis())
                    putExtra(EXTRA_TITLE, reminder.title)
                    putExtra(EXTRA_BODY, reminder.body)
                }
    }
}

private fun kotlinx.datetime.LocalDateTime.toInstantMillis(): Long =
    toInstant(kotlinx.datetime.TimeZone.currentSystemDefault()).toEpochMilliseconds()
