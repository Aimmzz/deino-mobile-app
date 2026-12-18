package com.deino.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Preferensi aplikasi (tema, dst). Lokasi & notifikasi ditambahkan bersama fiturnya. */
class AppSettingsRepository(private val dataStore: DataStore<Preferences>) {

    val themeMode: Flow<ThemeMode> = dataStore.data.map { prefs ->
        prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM
    }

    /** `true` setelah pengguna memilih lanjut di latar atau "pakai yang sudah ada dulu". */
    val quranDownloadDismissed: Flow<Boolean> = dataStore.data.map { it[Keys.QURAN_DOWNLOAD_DISMISSED] ?: false }

    suspend fun setQuranDownloadDismissed(dismissed: Boolean) {
        dataStore.edit { it[Keys.QURAN_DOWNLOAD_DISMISSED] = dismissed }
    }

    /** Posisi terakhir dibaca, disimpan otomatis oleh layar baca. `null` jika belum pernah membaca. */
    val lastRead: Flow<LastReadPosition?> = dataStore.data.map { prefs ->
        val surah = prefs[Keys.LAST_READ_SURAH] ?: return@map null
        LastReadPosition(
            surahNumber = surah,
            ayahNumber = prefs[Keys.LAST_READ_AYAH] ?: 1,
            savedAtEpochMillis = prefs[Keys.LAST_READ_AT] ?: 0L,
        )
    }

    suspend fun setLastRead(position: LastReadPosition) {
        dataStore.edit {
            it[Keys.LAST_READ_SURAH] = position.surahNumber
            it[Keys.LAST_READ_AYAH] = position.ayahNumber
            it[Keys.LAST_READ_AT] = position.savedAtEpochMillis
        }
    }

    val quranReaderMode: Flow<QuranReaderMode> = dataStore.data.map { prefs ->
        prefs[Keys.QURAN_READER_MODE]?.let { runCatching { QuranReaderMode.valueOf(it) }.getOrNull() }
            ?: QuranReaderMode.PerAyah
    }

    suspend fun setQuranReaderMode(mode: QuranReaderMode) {
        dataStore.edit { it[Keys.QURAN_READER_MODE] = mode.name }
    }

    /** Pengali ukuran huruf Arab (tombol Aa), 1.0 = ukuran desain. */
    val arabicFontScale: Flow<Float> = dataStore.data.map { it[Keys.ARABIC_FONT_SCALE] ?: 1f }

    suspend fun setArabicFontScale(scale: Float) {
        dataStore.edit { it[Keys.ARABIC_FONT_SCALE] = scale }
    }

    /** Hari (epoch day) khatam saat ini dimulai; null berarti belum pernah memulai ulang. */
    val khatamStartEpochDay: Flow<Long?> = dataStore.data.map { it[Keys.KHATAM_START_EPOCH_DAY] }

    suspend fun setKhatamStartEpochDay(epochDay: Long) {
        dataStore.edit { it[Keys.KHATAM_START_EPOCH_DAY] = epochDay }
    }

    /** Target halaman tilawah per minggu. */
    val weeklyPageTarget: Flow<Int> = dataStore.data.map { it[Keys.WEEKLY_PAGE_TARGET] ?: DEFAULT_WEEKLY_PAGE_TARGET }

    suspend fun setWeeklyPageTarget(pages: Int) {
        dataStore.edit { it[Keys.WEEKLY_PAGE_TARGET] = pages }
    }

    val prayerLocation: Flow<PrayerLocation?> = dataStore.data.map { prefs ->
        val id = prefs[Keys.PRAYER_LOCATION_ID] ?: return@map null
        PrayerLocation(id, prefs[Keys.PRAYER_LOCATION_NAME].orEmpty(), prefs[Keys.PRAYER_LOCATION_PROVINCE])
    }

    suspend fun setPrayerLocation(location: PrayerLocation) {
        dataStore.edit { prefs ->
            prefs[Keys.PRAYER_LOCATION_ID] = location.id
            prefs[Keys.PRAYER_LOCATION_NAME] = location.name
            location.province?.let { prefs[Keys.PRAYER_LOCATION_PROVINCE] = it }
                ?: prefs.remove(Keys.PRAYER_LOCATION_PROVINCE)
        }
    }

    /** Nama sholat (enum Prayer) yang pengingatnya aktif. */
    val prayerReminders: Flow<Set<String>> = dataStore.data.map { it[Keys.PRAYER_REMINDERS].orEmpty() }

    suspend fun setPrayerReminders(prayers: Set<String>) {
        dataStore.edit { it[Keys.PRAYER_REMINDERS] = prayers }
    }

    /** Pengingat tilawah harian, dalam menit sejak tengah malam; null bila mati. */
    val tilawahReminderMinute: Flow<Int?> = dataStore.data.map { it[Keys.TILAWAH_REMINDER_MINUTE] }

    suspend fun setTilawahReminderMinute(minute: Int?) {
        dataStore.edit { prefs ->
            minute?.let { prefs[Keys.TILAWAH_REMINDER_MINUTE] = it } ?: prefs.remove(Keys.TILAWAH_REMINDER_MINUTE)
        }
    }

    /** Suara adzan saat pengingat sholat berbunyi (Android). Bawaan: adzan lengkap. */
    val adzanMode: Flow<AdzanMode> = dataStore.data.map { prefs ->
        prefs[Keys.ADZAN_MODE]?.let { runCatching { AdzanMode.valueOf(it) }.getOrNull() } ?: AdzanMode.FULL
    }

    suspend fun setAdzanMode(mode: AdzanMode) {
        dataStore.edit { it[Keys.ADZAN_MODE] = mode.name }
    }

    /** Koordinat terakhir yang diketahui (untuk arah kiblat), [latitude, longitude]; null bila belum ada. */
    val lastCoordinates: Flow<Pair<Double, Double>?> = dataStore.data.map { prefs ->
        val lat = prefs[Keys.LAST_LATITUDE] ?: return@map null
        val lng = prefs[Keys.LAST_LONGITUDE] ?: return@map null
        lat to lng
    }

    /** Asal [lastCoordinates]: "device" atau "city:<id lokasi jadwal sholat>". */
    val lastCoordinatesSource: Flow<String?> = dataStore.data.map { it[Keys.LAST_COORDINATES_SOURCE] }

    suspend fun setLastCoordinates(latitude: Double, longitude: Double, source: String) {
        dataStore.edit {
            it[Keys.LAST_LATITUDE] = latitude
            it[Keys.LAST_LONGITUDE] = longitude
            it[Keys.LAST_COORDINATES_SOURCE] = source
        }
    }

    /** Pengguna sudah melewati onboarding (sambutan, lokasi, kuis tilawah). */
    val onboardingDone: Flow<Boolean> = dataStore.data.map { it[Keys.ONBOARDING_DONE] ?: false }

    suspend fun setOnboardingDone() {
        dataStore.edit { it[Keys.ONBOARDING_DONE] = true }
    }

    /** Id pelajaran edukasi yang sudah selesai dibaca. */
    val completedLessons: Flow<Set<String>> = dataStore.data.map { it[Keys.COMPLETED_LESSONS].orEmpty() }

    suspend fun setLessonCompleted(id: String, completed: Boolean) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_LESSONS].orEmpty()
            prefs[Keys.COMPLETED_LESSONS] = if (completed) current + id else current - id
        }
    }

    /** Nama panggilan pengguna; null bila belum diisi. */
    val userName: Flow<String?> = dataStore.data.map { it[Keys.USER_NAME] }

    suspend fun setUserName(name: String) {
        dataStore.edit { prefs ->
            name.trim().takeIf { it.isNotEmpty() }?.let { prefs[Keys.USER_NAME] = it } ?: prefs.remove(Keys.USER_NAME)
        }
    }

    /**
     * Hapus data pribadi: nama, lokasi, pengingat, posisi baca, dan target tilawah. Onboarding tampil lagi.
     * Tema, mode baca, ukuran huruf, dan status unduhan Al-Qur'an tetap.
     */
    suspend fun clearUserData() {
        dataStore.edit { prefs ->
            listOf(
                Keys.LAST_READ_SURAH, Keys.LAST_READ_AYAH, Keys.LAST_READ_AT, Keys.KHATAM_START_EPOCH_DAY,
                Keys.WEEKLY_PAGE_TARGET, Keys.PRAYER_LOCATION_ID, Keys.PRAYER_LOCATION_NAME, Keys.PRAYER_LOCATION_PROVINCE,
                Keys.PRAYER_REMINDERS, Keys.TILAWAH_REMINDER_MINUTE, Keys.USER_NAME, Keys.LAST_LATITUDE, Keys.LAST_LONGITUDE, Keys.LAST_COORDINATES_SOURCE, Keys.COMPLETED_LESSONS,
                Keys.ONBOARDING_DONE,
            ).forEach { prefs.remove(it) }
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val QURAN_DOWNLOAD_DISMISSED = booleanPreferencesKey("quran_download_dismissed")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val LAST_READ_AT = longPreferencesKey("last_read_at")
        val QURAN_READER_MODE = stringPreferencesKey("quran_reader_mode")
        val ARABIC_FONT_SCALE = floatPreferencesKey("arabic_font_scale")
        val KHATAM_START_EPOCH_DAY = longPreferencesKey("khatam_start_epoch_day")
        val WEEKLY_PAGE_TARGET = intPreferencesKey("weekly_page_target")
        val PRAYER_LOCATION_ID = stringPreferencesKey("prayer_location_id")
        val PRAYER_LOCATION_NAME = stringPreferencesKey("prayer_location_name")
        val PRAYER_LOCATION_PROVINCE = stringPreferencesKey("prayer_location_province")
        val PRAYER_REMINDERS = stringSetPreferencesKey("prayer_reminders")
        val TILAWAH_REMINDER_MINUTE = intPreferencesKey("tilawah_reminder_minute")
        val ADZAN_MODE = stringPreferencesKey("adzan_mode")
        val USER_NAME = stringPreferencesKey("user_name")
        val LAST_LATITUDE = doublePreferencesKey("last_latitude")
        val LAST_LONGITUDE = doublePreferencesKey("last_longitude")
        val LAST_COORDINATES_SOURCE = stringPreferencesKey("last_coordinates_source")
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lessons")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }
}

/** 3 halaman sehari, sampai kuis onboarding mengaturnya. Kelipatan 7 agar pas dengan slider. */
const val DEFAULT_WEEKLY_PAGE_TARGET = 21
