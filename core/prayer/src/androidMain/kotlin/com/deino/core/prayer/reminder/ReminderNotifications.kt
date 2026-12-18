package com.deino.core.prayer.reminder

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.graphics.drawable.Icon
import com.deino.core.prayer.R

/** Saluran dan isi notifikasi pengingat, dipakai bersama oleh [PrayerAlarmReceiver] dan [AdzanService]. */
internal object ReminderNotifications {
    /** Pengingat biasa dengan suara notifikasi bawaan HP. */
    const val CHANNEL_REMINDER = "prayer_reminder"

    /** Notifikasi saat adzan diputar; salurannya senyap karena suaranya dari [AdzanService]. */
    const val CHANNEL_ADZAN = "prayer_adzan"

    private const val NOTIFICATION_BASE_ID = 1_000

    fun notificationId(slot: Int): Int = NOTIFICATION_BASE_ID + slot

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_REMINDER, "Pengingat ibadah", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Notifikasi waktu sholat dan tilawah"
            },
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ADZAN, "Adzan", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Muncul saat adzan diputar. Suara adzan bisa dimatikan di Profil."
                setSound(null, null)
                enableVibration(false)
            },
        )
    }

    /**
     * Notifikasi pengingat. Selama [playing], ada tombol "Hentikan adzan", dan menggeser notifikasi
     * juga menghentikan adzan.
     */
    fun build(context: Context, channel: String, title: String, body: String, playing: Boolean = false): Notification {
        val open = context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
            PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE)
        }
        return Notification.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_prayer_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setCategory(if (playing) Notification.CATEGORY_ALARM else Notification.CATEGORY_REMINDER)
            .setContentIntent(open)
            .setAutoCancel(true)
            .apply {
                if (!playing) return@apply
                val stop = AdzanService.stopIntent(context)
                addAction(
                    Notification.Action.Builder(
                        Icon.createWithResource(context, R.drawable.ic_prayer_notification),
                        "Hentikan adzan",
                        stop,
                    ).build(),
                )
                setDeleteIntent(stop)
            }
            .build()
    }
}
