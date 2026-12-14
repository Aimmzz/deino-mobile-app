package com.deino.core.target.domain

import com.deino.core.prayer.domain.Prayer
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/** Semua catatan yang dibutuhkan untuk menghitung streak, target, badge, dan XP. */
internal data class TargetInputs(
    val today: LocalDate,
    /** Sholat wajib per hari (epochDay). */
    val prayers: Map<Long, Set<Prayer>>,
    /** Ibadah sunnah per jenis: kumpulan epochDay. */
    val ibadah: Map<IbadahKind, Set<Long>>,
    val targets: List<StoredTarget>,
    /** Juz yang sudah selesai pada khatam yang sedang berjalan. */
    val khatamJuzDone: Int,
    /** Halaman berbeda yang pernah dibaca. */
    val distinctPagesEver: Int,
    /** Jumlah catatan halaman semua hari, untuk XP. */
    val tilawahPagesTotal: Int,
    /** Halaman per hari (epochDay), untuk XP minggu ini. */
    val tilawahPagesByDay: Map<Long, Int> = emptyMap(),
)

internal data class StoredTarget(val id: Long, val kind: TargetKind, val goal: Int, val startEpochDay: Long)

internal fun buildTargetSummary(input: TargetInputs): TargetSummary {
    val today = input.today.toEpochDays()
    val fullDays = input.prayers.filterValues { it.size == Prayer.entries.size }.keys
    val todayComplete = today in fullDays
    val streak = runEndingAt(fullDays, if (todayComplete) today else today - 1)
    return TargetSummary(
        streakDays = streak,
        todayComplete = todayComplete,
        week = week(input.today, fullDays),
        targets = input.targets.map { it.toActive(input) },
        badges = badges(input, fullDays),
        xp = xp(input),
        weekXp = weekXp(input),
        khatamJuzDone = input.khatamJuzDone,
    )
}

/** Panjang deret hari berturut-turut yang berakhir di [end]. */
internal fun runEndingAt(days: Set<Long>, end: Long): Int {
    var count = 0
    while ((end - count) in days) count++
    return count
}

internal fun longestRun(days: Set<Long>): Int =
    days.filter { (it - 1) !in days }.maxOfOrNull { start ->
        var length = 0
        while ((start + length) in days) length++
        length
    } ?: 0

private fun week(today: LocalDate, fullDays: Set<Long>): List<StreakDay> {
    val monday = today.minus(today.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
    return (0 until 7).map { offset ->
        val date = monday.plus(offset, DateTimeUnit.DAY)
        val day = date.toEpochDays()
        val status = when {
            day in fullDays -> StreakDayStatus.Done
            date == today -> StreakDayStatus.Today
            date < today -> StreakDayStatus.Missed
            else -> StreakDayStatus.Future
        }
        StreakDay(date, status)
    }
}

private fun xp(input: TargetInputs): Int =
    input.prayers.values.sumOf { it.size } * XpRules.PRAYER +
        input.ibadah.entries.sumOf { (kind, days) -> days.size * XpRules.of(kind) } +
        input.tilawahPagesTotal * XpRules.TILAWAH_PAGE

private fun weekXp(input: TargetInputs): Int {
    val today = input.today.toEpochDays()
    val monday = today - (input.today.dayOfWeek.isoDayNumber - 1)
    fun inWeek(day: Long) = day in monday..today
    return input.prayers.filterKeys(::inWeek).values.sumOf { it.size } * XpRules.PRAYER +
        input.ibadah.entries.sumOf { (kind, days) -> days.count(::inWeek) * XpRules.of(kind) } +
        input.tilawahPagesByDay.filterKeys(::inWeek).values.sum() * XpRules.TILAWAH_PAGE
}

private fun StoredTarget.toActive(input: TargetInputs): ActiveTarget {
    val today = input.today
    val monthStart = LocalDate(today.year, today.month, 1)
    val nextMonth = monthStart.plus(1, DateTimeUnit.MONTH)
    val daysLeftInMonth = (nextMonth.toEpochDays() - today.toEpochDays()).toInt()
    fun countThisMonth(kind: IbadahKind, filter: (LocalDate) -> Boolean = { true }): Int =
        input.ibadah[kind].orEmpty().count { day ->
            val date = LocalDate.fromEpochDays(day)
            date >= monthStart && date < nextMonth && filter(date)
        }
    return when (kind) {
        TargetKind.Khatam -> {
            val left = (startEpochDay + goal - today.toEpochDays()).toInt()
            ActiveTarget(
                id, kind, "Khatam Al-Qur'an", input.khatamJuzDone, 30, "${input.khatamJuzDone} dari 30 juz",
                timeLabel = when {
                    input.khatamJuzDone >= 30 -> "Selesai"
                    left > 0 -> "Sisa $left hari"
                    left == 0 -> "Hari terakhir"
                    else -> "Lewat ${-left} hari"
                },
                tone = Tone.Green,
            )
        }
        TargetKind.Dhuha, TargetKind.DzikirPagi -> {
            val ibadah = if (kind == TargetKind.Dhuha) IbadahKind.Dhuha else IbadahKind.DzikirPagi
            val name = if (kind == TargetKind.Dhuha) "Dhuha" else "Dzikir pagi"
            val done = countThisMonth(ibadah)
            ActiveTarget(
                id, kind, "$name $goal kali bulan ini", done, goal, "$done dari $goal",
                timeLabel = if (done >= goal) "Selesai" else "Sisa $daysLeftInMonth hari",
                tone = if (kind == TargetKind.Dhuha) Tone.Gold else Tone.Green,
            )
        }
        TargetKind.PuasaSeninKamis -> {
            val fastingDays = generateSequence(monthStart) { it.plus(1, DateTimeUnit.DAY) }
                .takeWhile { it < nextMonth }
                .filter { it.isSunnahFastingDay() }
                .toList()
            val done = countThisMonth(IbadahKind.Puasa) { it.isSunnahFastingDay() }
            ActiveTarget(
                id, kind, "Puasa Senin-Kamis", done, fastingDays.size, "$done dari ${fastingDays.size}",
                timeLabel = nextFastingLabel(today, input.ibadah[IbadahKind.Puasa].orEmpty()),
                tone = Tone.Blue,
            )
        }
    }
}

private fun LocalDate.isSunnahFastingDay(): Boolean = dayOfWeek == DayOfWeek.MONDAY || dayOfWeek == DayOfWeek.THURSDAY

/** "Hari ini", "Besok", "Kamis", atau "Senin depan". */
internal fun nextFastingLabel(today: LocalDate, fasted: Set<Long>): String {
    if (today.isSunnahFastingDay() && today.toEpochDays() !in fasted) return "Hari ini"
    val next = generateSequence(today.plus(1, DateTimeUnit.DAY)) { it.plus(1, DateTimeUnit.DAY) }
        .first { it.isSunnahFastingDay() }
    val gap = next.toEpochDays() - today.toEpochDays()
    val name = if (next.dayOfWeek == DayOfWeek.MONDAY) "Senin" else "Kamis"
    val nextWeek = next.dayOfWeek.isoDayNumber <= today.dayOfWeek.isoDayNumber
    return when {
        gap == 1L -> "Besok"
        nextWeek -> "$name depan"
        else -> name
    }
}

private fun badges(input: TargetInputs, fullDays: Set<Long>): List<Badge> {
    val subuhDays = input.prayers.filterValues { Prayer.Subuh in it }.keys
    val bestStreak = longestRun(fullDays)
    fun count(kind: IbadahKind) = input.ibadah[kind].orEmpty().size
    val xp = xp(input)
    return listOf(
        Badge("full_day", "Sholat lengkap", BadgeIcon.Check, Tone.Green, fullDays.isNotEmpty(), "Catat lima sholat wajib dalam sehari"),
        Badge("subuh_7", "Subuh 7 hari", BadgeIcon.Sun, Tone.Gold, longestRun(subuhDays) >= 7, "Sholat Subuh 7 hari berturut-turut"),
        Badge("streak_7", "Streak 7 hari", BadgeIcon.Flame, Tone.Gold, bestStreak >= 7, "Lima waktu lengkap 7 hari berturut-turut"),
        Badge("streak_30", "Streak 30 hari", BadgeIcon.Flame, Tone.Gold, bestStreak >= 30, "Lima waktu lengkap 30 hari berturut-turut"),
        Badge("dhuha_10", "Dhuha 10 kali", BadgeIcon.Sun, Tone.Green, count(IbadahKind.Dhuha) >= 10, "Catat sholat Dhuha 10 kali"),
        Badge("dhuha_40", "Dhuha 40 kali", BadgeIcon.Sun, Tone.Green, count(IbadahKind.Dhuha) >= 40, "Catat sholat Dhuha 40 kali"),
        Badge("puasa_5", "Puasa 5 kali", BadgeIcon.Moon, Tone.Blue, count(IbadahKind.Puasa) >= 5, "Catat puasa sunnah 5 kali"),
        Badge("puasa_20", "Puasa 20 kali", BadgeIcon.Moon, Tone.Blue, count(IbadahKind.Puasa) >= 20, "Catat puasa sunnah 20 kali"),
        Badge("dzikir_7", "Dzikir pagi 7 kali", BadgeIcon.Leaf, Tone.Green, count(IbadahKind.DzikirPagi) >= 7, "Catat dzikir pagi 7 kali"),
        Badge("pages_100", "100 halaman", BadgeIcon.Quran, Tone.Blue, input.distinctPagesEver >= 100, "Baca 100 halaman Al-Qur'an"),
        Badge("khatam_1", "Khatam pertama", BadgeIcon.Quran, Tone.Gold, input.distinctPagesEver >= 604, "Baca seluruh 604 halaman"),
        Badge("xp_1000", "1.000 XP", BadgeIcon.Star, Tone.Gold, xp >= 1000, "Kumpulkan 1.000 XP"),
    )
}
