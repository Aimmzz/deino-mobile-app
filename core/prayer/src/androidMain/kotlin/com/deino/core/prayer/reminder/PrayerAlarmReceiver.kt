package com.deino.core.prayer.reminder

import android.Manifest
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.datetime.toInstant
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Menampilkan notifikasi waktu sholat (dengan adzan bila aktif) atau tilawah, lalu menyusun ulang pengingat berikutnya. */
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
        val body = intent.getStringExtra(EXTRA_BODY).orEmpty()
        // HP mati saat waktunya tiba: jangan beri notifikasi yang sudah basi.
        val late = System.currentTimeMillis() - intent.getLongExtra(EXTRA_AT, 0L)
        if (late > STALE_AFTER_MS) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ReminderNotifications.ensureChannels(context)
        val id = ReminderNotifications.notificationId(slot)
        val sound = intent.getStringExtra(EXTRA_SOUND)
            ?.let { name -> ReminderSound.entries.firstOrNull { it.name == name } }
            ?: ReminderSound.Default
        if (sound != ReminderSound.Default && late <= ADZAN_LATE_MS && canPlayAloud(context) &&
            AdzanService.start(context, id, title, body, sound)
        ) {
            return
        }
        context.getSystemService(NotificationManager::class.java)
            .notify(id, ReminderNotifications.build(context, ReminderNotifications.CHANNEL_REMINDER, title, body))
    }

    /** Adzan hanya diputar bila HP tidak sedang senyap, getar, atau Jangan Ganggu, dan volume alarm tidak nol. */
    private fun canPlayAloud(context: Context): Boolean {
        val audio = context.getSystemService(AudioManager::class.java)
        val filter = context.getSystemService(NotificationManager::class.java).currentInterruptionFilter
        return audio.ringerMode == AudioManager.RINGER_MODE_NORMAL &&
            (filter == NotificationManager.INTERRUPTION_FILTER_ALL || filter == NotificationManager.INTERRUPTION_FILTER_UNKNOWN) &&
            audio.getStreamVolume(AudioManager.STREAM_ALARM) > 0
    }

    internal companion object {
        private const val ACTION_PRAYER_ALARM = "com.deino.core.prayer.PRAYER_ALARM"
        private const val EXTRA_SLOT = "slot"
        private const val EXTRA_AT = "at"
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_BODY = "body"
        private const val EXTRA_SOUND = "sound"
        private const val STALE_AFTER_MS = 30 * 60 * 1_000L

        /** Lewat dari ini (alarm telat, misalnya izin alarm tepat waktu belum ada) cukup notifikasi biasa. */
        private const val ADZAN_LATE_MS = 5 * 60 * 1_000L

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
                    putExtra(EXTRA_SOUND, reminder.sound.name)
                }
    }
}

private fun kotlinx.datetime.LocalDateTime.toInstantMillis(): Long =
    toInstant(kotlinx.datetime.TimeZone.currentSystemDefault()).toEpochMilliseconds()
