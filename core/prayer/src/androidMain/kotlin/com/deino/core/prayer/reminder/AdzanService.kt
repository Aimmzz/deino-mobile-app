package com.deino.core.prayer.reminder

import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import co.touchlab.kermit.Logger
import com.deino.core.prayer.R

/**
 * Memutar adzan sebagai layanan latar depan (mediaPlayback) supaya tidak dihentikan sistem di tengah jalan.
 * Notifikasinya punya tombol "Hentikan adzan"; setelah selesai, notifikasi tetap ada sebagai pengingat biasa.
 * Diputar lewat aliran alarm, jadi volumenya mengikuti volume alarm HP.
 */
class AdzanService : Service() {
    private var player: MediaPlayer? = null
    private var focus: AudioFocusRequest? = null
    private var current: Playing? = null

    private data class Playing(val notificationId: Int, val title: String, val body: String)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action != ACTION_PLAY) {
            finish()
            return START_NOT_STICKY
        }
        val sound = intent.getStringExtra(EXTRA_SOUND)?.let { name -> ReminderSound.entries.firstOrNull { it.name == name } }
        val playing = Playing(
            notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 0),
            title = intent.getStringExtra(EXTRA_TITLE).orEmpty(),
            body = intent.getStringExtra(EXTRA_BODY).orEmpty(),
        )
        // Adzan baru menggantikan yang masih berbunyi.
        releasePlayer()
        current?.let { if (it.notificationId != playing.notificationId) postFinal(it) }
        current = playing

        ReminderNotifications.ensureChannels(this)
        val notification = ReminderNotifications.build(
            this, ReminderNotifications.CHANNEL_ADZAN, playing.title, playing.body, playing = true,
        )
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(playing.notificationId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            } else {
                startForeground(playing.notificationId, notification)
            }
        } catch (e: Exception) {
            // Sistem menolak layanan latar depan: tampilkan pengingat biasa saja.
            Logger.w("AdzanService", e) { "Gagal memulai layanan adzan" }
            current = null
            notificationManager().notify(
                playing.notificationId,
                ReminderNotifications.build(this, ReminderNotifications.CHANNEL_REMINDER, playing.title, playing.body),
            )
            stopSelf()
            return START_NOT_STICKY
        }

        val raw = when (sound) {
            ReminderSound.Adzan -> R.raw.adzan
            ReminderSound.AdzanSubuh -> R.raw.adzan_subuh
            ReminderSound.Takbir -> R.raw.adzan_takbir
            ReminderSound.Default, null -> null
        }
        if (raw == null || !play(raw)) finish()
        return START_NOT_STICKY
    }

    /** `false` bila adzan tidak bisa diputar, misalnya sedang ada panggilan telepon. */
    private fun play(raw: Int): Boolean {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(attributes)
            .setOnAudioFocusChangeListener { change ->
                if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) finish()
            }
            .build()
        if (audioManager().requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_FAILED) return false
        focus = request
        return try {
            // Simpan dulu supaya tetap dilepas bila prepare() gagal.
            player = MediaPlayer()
            player?.apply {
                setAudioAttributes(attributes)
                setWakeMode(this@AdzanService, PowerManager.PARTIAL_WAKE_LOCK)
                setDataSource(this@AdzanService, Uri.parse("android.resource://$packageName/$raw"))
                setOnCompletionListener { finish() }
                setOnErrorListener { _, _, _ ->
                    finish()
                    true
                }
                prepare()
                start()
            }
            true
        } catch (e: Exception) {
            Logger.w("AdzanService", e) { "Gagal memutar adzan" }
            false
        }
    }

    /** Hentikan adzan, sisakan notifikasinya sebagai pengingat biasa, lalu matikan layanan. */
    private fun finish() {
        releasePlayer()
        stopForeground(STOP_FOREGROUND_DETACH)
        current?.let { postFinal(it) }
        current = null
        stopSelf()
    }

    private fun postFinal(playing: Playing) {
        notificationManager().notify(
            playing.notificationId,
            ReminderNotifications.build(this, ReminderNotifications.CHANNEL_ADZAN, playing.title, playing.body),
        )
    }

    private fun releasePlayer() {
        player?.run {
            runCatching { stop() }
            release()
        }
        player = null
        focus?.let { audioManager().abandonAudioFocusRequest(it) }
        focus = null
    }

    override fun onDestroy() {
        if (player != null) finish()
        super.onDestroy()
    }

    private fun audioManager() = getSystemService(AudioManager::class.java)

    private fun notificationManager() = getSystemService(NotificationManager::class.java)

    internal companion object {
        private const val ACTION_PLAY = "com.deino.core.prayer.ADZAN_PLAY"
        private const val ACTION_STOP = "com.deino.core.prayer.ADZAN_STOP"
        private const val EXTRA_SOUND = "sound"
        private const val EXTRA_NOTIFICATION_ID = "notification_id"
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_BODY = "body"

        /**
         * Mulai adzan. `false` bila sistem menolak (misalnya alarm tidak tepat waktu di Android 12+),
         * sehingga pemanggil perlu menampilkan pengingat biasa.
         */
        fun start(context: Context, notificationId: Int, title: String, body: String, sound: ReminderSound): Boolean {
            val intent = Intent(context, AdzanService::class.java)
                .setAction(ACTION_PLAY)
                .putExtra(EXTRA_SOUND, sound.name)
                .putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                .putExtra(EXTRA_TITLE, title)
                .putExtra(EXTRA_BODY, body)
            return try {
                context.startForegroundService(intent)
                true
            } catch (e: Exception) {
                Logger.w("AdzanService", e) { "Layanan adzan tidak diizinkan berjalan" }
                false
            }
        }

        fun stopIntent(context: Context): PendingIntent = PendingIntent.getService(
            context,
            0,
            Intent(context, AdzanService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
