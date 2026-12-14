package com.deino.feature.fasting

/** Sajian sahur atau berbuka: bahan sehari-hari yang mudah didapat. */
data class Menu(val name: String, val subtitle: String, val reason: String, val tags: List<String>)

enum class Meal(val label: String) { Sahur("Sahur"), Buka("Buka") }

internal object FastingMenus {
    val sahur = listOf(
        Menu(
            "Nasi merah, telur dadar sayur, pisang",
            "Pilihan seimbang",
            "Serat dan protein membuat kenyang lebih lama, cocok untuk puasa sekitar 14 jam.",
            listOf("Serat tinggi", "Protein", "Murah"),
        ),
        Menu("Oat, susu, kurma", "Siap 5 menit", "Praktis untuk yang bangun mepet imsak, tetap mengenyangkan.", listOf("Cepat", "Serat")),
        Menu("Sup ayam, nasi, tempe", "Hangat dan ringan", "Kuah hangat menambah cairan, tempe dan ayam memberi protein.", listOf("Hangat", "Protein")),
        Menu("Nasi, pepes ikan, tumis kangkung", "Lauk kukus", "Ikan yang dikukus tidak berminyak, sayur menambah serat.", listOf("Protein", "Sayur")),
        Menu("Roti gandum, telur rebus, alpukat", "Tanpa masak nasi", "Gandum dan alpukat dicerna perlahan sehingga tidak cepat lapar.", listOf("Cepat", "Lemak baik")),
        Menu("Nasi, tahu tempe bacem, sayur bening bayam", "Hemat", "Lauk nabati yang murah dengan sayur berkuah.", listOf("Murah", "Sayur")),
        Menu("Ubi rebus, telur, segelas susu", "Ganti nasi", "Ubi termasuk karbohidrat kompleks, pas untuk variasi.", listOf("Murah", "Serat")),
    )

    val buka = listOf(
        Menu(
            "Kurma, air putih, lalu nasi ikan bakar dan lalapan",
            "Sesuai sunnah",
            "Awali dengan kurma dan air seperti dicontohkan Nabi, makan berat setelah sholat Maghrib.",
            listOf("Sunnah", "Protein"),
        ),
        Menu("Kolak pisang ubi, lalu sayur asem dan tempe goreng", "Favorit keluarga", "Manis secukupnya untuk membuka, lalu sayur berkuah yang segar.", listOf("Hangat", "Sayur")),
        Menu("Bubur kacang hijau, lalu nasi sop ayam", "Lembut di perut", "Hidangan lembut dan berkuah setelah seharian perut kosong.", listOf("Hangat", "Mudah dicerna")),
        Menu("Buah potong, lalu gado-gado", "Segar", "Buah menambah cairan, gado-gado kaya sayur dan protein nabati.", listOf("Sayur", "Segar")),
        Menu("Teh hangat, kurma, lalu soto ayam", "Hangat", "Minuman hangat dan kuah soto untuk menghangatkan perut.", listOf("Hangat", "Protein")),
        Menu("Air kelapa, lalu nasi, capcay, dan telur", "Banyak sayur", "Air kelapa mengganti cairan, capcay memberi aneka sayur.", listOf("Sayur", "Cairan")),
    )

    fun of(meal: Meal): List<Menu> = if (meal == Meal.Sahur) sahur else buka
}
