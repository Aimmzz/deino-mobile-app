package com.deino.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.datastore.AdzanMode
import com.deino.core.datastore.AppSettingsRepository
import com.deino.core.datastore.ThemeMode
import com.deino.core.prayer.domain.PrayerRepository
import com.deino.core.target.domain.Level
import com.deino.core.target.domain.TargetRepository
import com.deino.core.target.domain.UserDataRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val name: String?,
    val locationName: String?,
    val level: Level,
    val streakDays: Int,
    val weekXp: Int,
    val juzRead: Int,
    val prayerRemindersOn: Boolean,
    /** Suara adzan pengingat sholat (Android). */
    val adzanMode: AdzanMode,
    /** Menit sejak tengah malam; null bila pengingat tilawah mati. */
    val tilawahMinute: Int?,
    val themeMode: ThemeMode,
    val notificationDenied: Boolean,
)

class ProfileViewModel(
    targets: TargetRepository,
    private val prayers: PrayerRepository,
    private val settings: AppSettingsRepository,
    private val userData: UserDataRepository,
) : ViewModel() {

    private val notificationDenied = MutableStateFlow(false)

    private data class Prefs(val name: String?, val tilawah: Int?, val theme: ThemeMode, val denied: Boolean, val adzan: AdzanMode)

    private val prefs = combine(
        settings.userName,
        settings.tilawahReminderMinute,
        settings.themeMode,
        notificationDenied,
        settings.adzanMode,
    ) { name, tilawah, theme, denied, adzan ->
        Prefs(name, tilawah, theme, denied, adzan)
    }

    val state: StateFlow<ProfileUiState?> = combine(
        targets.summary,
        prayers.location,
        prayers.reminders,
        prefs,
    ) { summary, location, reminders, prefs ->
        ProfileUiState(
            name = prefs.name,
            locationName = location?.name,
            level = summary.level,
            streakDays = summary.streakDays,
            weekXp = summary.weekXp,
            juzRead = summary.khatamJuzDone,
            prayerRemindersOn = reminders.isNotEmpty(),
            adzanMode = prefs.adzan,
            tilawahMinute = prefs.tilawah,
            themeMode = prefs.theme,
            notificationDenied = prefs.denied,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setName(name: String) {
        viewModelScope.launch { settings.setUserName(name) }
    }

    /** Saat menyalakan, UI sudah meminta izin notifikasi; [permitted] adalah hasilnya. */
    fun setPrayerReminders(enabled: Boolean, permitted: Boolean = true) {
        notificationDenied.value = enabled && !permitted
        if (enabled && !permitted) return
        viewModelScope.launch { prayers.setAllReminders(enabled) }
    }

    fun setAdzanMode(mode: AdzanMode) {
        viewModelScope.launch { settings.setAdzanMode(mode) }
    }

    fun setTilawahReminder(minute: Int?, permitted: Boolean = true) {
        notificationDenied.value = minute != null && !permitted
        if (minute != null && !permitted) return
        viewModelScope.launch { settings.setTilawahReminderMinute(minute) }
    }

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { settings.setThemeMode(mode) }
    }

    fun deleteAllData() {
        viewModelScope.launch { userData.clearAll() }
    }
}
