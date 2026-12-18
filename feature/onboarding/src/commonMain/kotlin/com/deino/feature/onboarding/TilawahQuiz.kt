package com.deino.feature.onboarding

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.math.ceil
import kotlin.math.roundToInt

/** Satu pilihan jawaban; [value] dipakai sesuai pertanyaannya (halaman, menit, dsb.). */
data class QuizOption(val label: String, val hint: String? = null, val value: Int)

data class QuizQuestion(val text: String, val options: List<QuizOption>)

internal const val QURAN_PAGES = 604
internal const val PAGES_PER_JUZ = 20

/** Kuis tilawah dari Figma "Onboarding 3-6". Jawaban terakhir (pengingat) bernilai menit dalam sehari, -1 = tanpa pengingat. */
internal object TilawahQuiz {
    val fluency = QuizQuestion(
        "Seberapa lancar kamu membaca Al-Qur'an?",
        listOf(
            QuizOption("Masih belajar huruf hijaiyah", value = 0),
            QuizOption("Bisa, tapi masih terbata-bata", value = 1),
            QuizOption("Cukup lancar", value = 2),
            QuizOption("Lancar dan paham tajwid", value = 3),
        ),
    )

    /** Nilai = halaman per sekali tilawah (0 = belum rutin). */
    val perSession = QuizQuestion(
        "Biasanya sekali tilawah kamu baca berapa?",
        listOf(
            QuizOption("Belum rutin tilawah", value = 0),
            QuizOption("Beberapa ayat", value = 0),
            QuizOption("1 halaman", value = 1),
            QuizOption("2 halaman", value = 2),
            QuizOption("5 halaman", value = 5),
            QuizOption("10 halaman", "Setengah juz", value = 10),
            QuizOption("1 juz atau lebih", value = 20),
        ),
    )

    /** Nilai = halaman per minggu. */
    val weekly = QuizQuestion(
        "Mau menargetkan berapa dalam seminggu?",
        listOf(
            QuizOption("7 halaman", "Sekitar 1 halaman sehari", value = 7),
            QuizOption("14 halaman", "Sekitar 2 halaman sehari", value = 14),
            QuizOption("21 halaman", "Sekitar 1 juz, 3 halaman sehari", value = 21),
            QuizOption("42 halaman", "Sekitar 2 juz, 6 halaman sehari", value = 42),
        ),
    )

    /** Nilai = menit dalam sehari untuk pengingat, -1 bila tidak perlu. */
    val reminder = QuizQuestion(
        "Kapan aku perlu mengingatkanmu tilawah?",
        listOf(
            QuizOption("Setiap hari setelah Subuh", "Pukul 05.30", value = 5 * 60 + 30),
            QuizOption("Setiap hari setelah Maghrib", "Pukul 18.30", value = 18 * 60 + 30),
            QuizOption("Setiap hari sebelum tidur", "Pukul 21.00", value = 21 * 60),
            QuizOption("Tidak perlu diingatkan", value = -1),
        ),
    )

    val questions = listOf(fluency, perSession, weekly, reminder)

    /**
     * Target mingguan yang disarankan: kira-kira empat sesi seperti biasanya, tapi tidak melebihi
     * kemampuan baca. Yang belum lancar disarankan mulai dari target paling ringan.
     */
    fun suggestedWeeklyIndex(fluency: Int?, pagesPerSession: Int?): Int {
        if (fluency != null && fluency <= 1) return 0
        val wanted = (pagesPerSession ?: 0) * 4
        return weekly.options.indexOfLast { it.value <= wanted }.coerceAtLeast(0)
    }
}

/** Ringkasan pada layar "Onboarding 7 · Hasil". */
data class KhatamPlan(val weeklyPages: Int, val weeks: Int, val finishDate: LocalDate) {
    val pagesPerDay: Int get() = (weeklyPages / 7.0).roundToInt().coerceAtLeast(1)
    val juzPerMonth: Double get() = weeklyPages * 30.0 / 7 / PAGES_PER_JUZ

    companion object {
        fun of(weeklyPages: Int, start: LocalDate): KhatamPlan {
            val weeks = ceil(QURAN_PAGES.toDouble() / weeklyPages).toInt()
            return KhatamPlan(weeklyPages, weeks, start.plus(weeks * 7, DateTimeUnit.DAY))
        }
    }
}
