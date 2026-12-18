package com.deino.feature.home.presentation

import com.deino.core.prayer.domain.DaySchedule
import com.deino.core.prayer.domain.Prayer
import com.deino.core.prayer.domain.UpcomingPrayer
import com.deino.core.prayer.domain.hasStarted
import com.deino.core.quran.domain.QuranDownloadState
import com.deino.core.quran.domain.model.LastRead
import kotlinx.datetime.LocalDateTime

/** Figma "Layar MVP" / Beranda: sapaan, streak + XP, sholat berikutnya, sholat hari ini, dan tilawah. */
data class HomeUiState(
    /** Nama dari onboarding/profil; null bila belum diisi. */
    val userName: String? = null,
    val streakDays: Int = 0,
    val xp: Int = 0,
    /** Banner unduhan tampil selama data Al-Qur'an belum lengkap. */
    val quranDownload: QuranDownloadState? = null,
    val prayer: HomePrayerState = HomePrayerState.Loading,
    /** Kartu tilawah berisi "Lanjutkan tilawah" setelah pengguna pernah membuka layar baca. */
    val lastRead: LastRead? = null,
    val weekPagesRead: Int = 0,
    val weekPageTarget: Int = 0,
) {
    val weekFraction: Float
        get() = if (weekPageTarget <= 0) 0f else (weekPagesRead.toFloat() / weekPageTarget).coerceIn(0f, 1f)
}

sealed interface HomePrayerState {
    data object Loading : HomePrayerState

    /** Lokasi belum dipilih. */
    data object NoLocation : HomePrayerState

    /** Jadwal hari ini belum ada di HP dan gagal diunduh. */
    data class Unavailable(val locationName: String, val offline: Boolean) : HomePrayerState

    data class Ready(
        val locationName: String,
        val now: LocalDateTime,
        val schedule: DaySchedule,
        val upcoming: UpcomingPrayer,
        val prayed: Set<Prayer>,
    ) : HomePrayerState {
        fun canMark(prayer: Prayer): Boolean = schedule.hasStarted(prayer, now)
    }
}
