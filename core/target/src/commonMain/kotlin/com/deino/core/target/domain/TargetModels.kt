package com.deino.core.target.domain

import kotlinx.datetime.LocalDate

/** Ibadah sunnah yang bisa dicatat harian. */
enum class IbadahKind(val label: String) {
    Dhuha("Sholat Dhuha"),
    Puasa("Puasa sunnah"),
    DzikirPagi("Dzikir pagi"),
}

/** Jenis target yang bisa dibuat. */
enum class TargetKind(val label: String) {
    /** [ActiveTarget.goal] = lama waktu dalam hari. */
    Khatam("Khatam Al-Qur'an"),

    /** Jumlah per bulan. */
    Dhuha("Sholat Dhuha"),

    /** Jumlahnya mengikuti banyaknya Senin dan Kamis bulan ini. */
    PuasaSeninKamis("Puasa Senin-Kamis"),

    /** Jumlah per bulan. */
    DzikirPagi("Dzikir pagi"),
}

/** Warna kartu dan badge. */
enum class Tone { Green, Gold, Blue }

data class ActiveTarget(
    val id: Long,
    val kind: TargetKind,
    val title: String,
    val current: Int,
    val goal: Int,
    /** "6 dari 30 juz". */
    val progressLabel: String,
    /** "Sisa 20 hari", "Kamis depan", atau "Selesai". */
    val timeLabel: String,
    val tone: Tone,
) {
    val fraction: Float get() = if (goal == 0) 0f else (current.toFloat() / goal).coerceIn(0f, 1f)
    val isDone: Boolean get() = current >= goal
}

enum class StreakDayStatus { Done, Today, Missed, Future }

data class StreakDay(val date: LocalDate, val status: StreakDayStatus)

enum class BadgeIcon { Check, Sun, Flame, Moon, Leaf, Quran, Star }

data class Badge(
    val id: String,
    val title: String,
    val icon: BadgeIcon,
    val tone: Tone,
    val earned: Boolean,
    /** Cara mendapatkannya, untuk badge yang belum didapat. */
    val hint: String,
)

data class TargetSummary(
    /** Hari berturut-turut dengan lima sholat wajib tercatat. */
    val streakDays: Int,
    val todayComplete: Boolean,
    /** Senin sampai Minggu minggu ini. */
    val week: List<StreakDay>,
    val targets: List<ActiveTarget>,
    val badges: List<Badge>,
    val xp: Int,
    /** XP dari ibadah Senin sampai hari ini. */
    val weekXp: Int,
    /** Juz yang selesai pada khatam yang sedang berjalan. */
    val khatamJuzDone: Int,
) {
    val level: Level get() = Level.of(xp)

    val earnedBadges: Int get() = badges.count { it.earned }
}

/** Ibadah hari ini, untuk lembar "Catat ibadah hari ini". */
data class DayLog(
    val prayers: Set<com.deino.core.prayer.domain.Prayer>,
    val ibadah: Set<IbadahKind>,
    val tilawahPages: Int,
)

/** Poin XP untuk tiap ibadah yang tercatat. */
object XpRules {
    const val PRAYER = 10
    const val DHUHA = 15
    const val PUASA = 25
    const val DZIKIR = 5
    const val TILAWAH_PAGE = 2

    fun of(kind: IbadahKind): Int = when (kind) {
        IbadahKind.Dhuha -> DHUHA
        IbadahKind.Puasa -> PUASA
        IbadahKind.DzikirPagi -> DZIKIR
    }
}

/** Level dari total XP, dengan julukan. */
data class Level(val number: Int, val title: String, val minXp: Int, val nextXp: Int?) {
    companion object {
        private val THRESHOLDS = listOf(0, 100, 250, 500, 1_000, 2_000, 3_500, 5_500, 8_000, 12_000)
        private val TITLES = listOf(
            "Pemula", "Santri Baru", "Rajin Sholat", "Penjaga Subuh", "Sahabat Al-Qur'an",
            "Ahli Dhuha", "Pejuang Istiqomah", "Penjaga Waktu", "Teladan", "Bintang Deino",
        )

        fun of(xp: Int): Level {
            val index = THRESHOLDS.indexOfLast { xp >= it }.coerceAtLeast(0)
            return Level(index + 1, TITLES[index], THRESHOLDS[index], THRESHOLDS.getOrNull(index + 1))
        }
    }
}
