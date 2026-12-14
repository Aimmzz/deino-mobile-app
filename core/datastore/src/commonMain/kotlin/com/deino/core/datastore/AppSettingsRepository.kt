package com.deino.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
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
    }
}
