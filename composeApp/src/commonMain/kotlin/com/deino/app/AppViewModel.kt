package com.deino.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.prayer.reminder.PrayerReminderSync
import com.deino.core.datastore.AppSettingsRepository
import com.deino.core.datastore.ThemeMode
import com.deino.core.quran.domain.QuranDownloadRepository
import com.deino.feature.home.navigation.HomeDestination
import com.deino.feature.onboarding.navigation.OnboardingDestination
import com.deino.feature.quran.navigation.QuranDownloadDestination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Status tingkat aplikasi: tema dan layar pertama. */
class AppViewModel(
    settings: AppSettingsRepository,
    private val quranDownload: QuranDownloadRepository,
    reminderSync: PrayerReminderSync,
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> =
        settings.themeMode.stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.SYSTEM)

    /** `null` sampai keputusan layar pertama siap, supaya tidak berkedip. */
    private val _startDestination = MutableStateFlow<Any?>(null)
    val startDestination: StateFlow<Any?> = _startDestination.asStateFlow()

    init {
        // Unduhan Al-Qur'an selalu dilanjutkan; WorkManager (KEEP) mencegah duplikat.
        quranDownload.start()
        // Pengingat sholat disusun ulang saat aplikasi dibuka dan tiap kali pengaturannya berubah.
        viewModelScope.launch { reminderSync.syncOnChanges() }
        viewModelScope.launch {
            val skipDownloadScreen = settings.quranDownloadDismissed.first() || quranDownload.isCompleteNow()
            _startDestination.value = when {
                !settings.onboardingDone.first() -> OnboardingDestination
                skipDownloadScreen -> HomeDestination
                else -> QuranDownloadDestination
            }
        }
    }
}
