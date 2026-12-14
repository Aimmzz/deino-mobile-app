package com.deino.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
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

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val QURAN_DOWNLOAD_DISMISSED = booleanPreferencesKey("quran_download_dismissed")
    }
}
