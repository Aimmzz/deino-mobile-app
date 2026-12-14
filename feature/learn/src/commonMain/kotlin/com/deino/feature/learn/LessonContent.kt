package com.deino.feature.learn

/** Satu pelajaran singkat. [steps] tampil sebagai daftar bernomor. */
data class Lesson(
    val id: String,
    val title: String,
    val minutes: Int,
    val intro: String,
    val steps: List<String> = emptyList(),
    val notes: List<String> = emptyList(),
    val source: String? = null,
)

enum class TopicIcon { Wudhu, Sholat, Puasa, Quran }

data class Topic(val id: String, val title: String, val icon: TopicIcon, val lessons: List<Lesson>)

/**
 * Materi dasar yang disepakati luas, ditulis ringkas. Bila ada perbedaan pendapat, yang dipakai
 * adalah pendapat mazhab Syafi'i (umum di Indonesia) dan disebutkan bahwa ada pendapat lain.
 */
internal object LessonContent {
    val topics: List<Topic> = listOf(
        Topic(
            "thaharah",
            "Thaharah dan wudhu",
            TopicIcon.Wudhu,
            listOf(
                Lesson(
                    "thaharah-1",
                    "Mengenal thaharah",
                    2,
                    "Thaharah artinya bersuci. Sholat tidak sah kecuali dalam keadaan suci dari hadas dan najis.",
                    notes = listOf(
                        "Hadas kecil (misalnya setelah buang air) dihilangkan dengan wudhu.",
                        "Hadas besar (junub, selesai haid atau nifas) dihilangkan dengan mandi wajib.",
                        "Bila tidak ada air atau tidak boleh terkena air karena sakit, bersuci diganti dengan tayamum.",
                        "Najis pada badan, pakaian, dan tempat sholat dibersihkan dengan air sampai hilang wujud, warna, dan baunya.",
                    ),
                    source = "QS. Al-Ma'idah: 6",
                ),
                Lesson(
                    "thaharah-2",
                    "Air untuk bersuci",
                    2,
                    "Bersuci memakai air mutlak, yaitu air yang masih alami dan belum tercampur sesuatu yang mengubah sifatnya.",
                    notes = listOf(
                        "Contoh air mutlak: air hujan, air sumur, air sungai, air laut, dan mata air.",
                        "Air yang berubah warna, bau, atau rasanya karena najis tidak boleh dipakai untuk bersuci.",
                        "Air yang sudah tercampur sabun atau teh sampai berubah namanya bukan lagi air mutlak.",
                    ),
                    source = "Air laut: HR. Abu Dawud no. 83 dan At-Tirmidzi no. 69",
                ),
                Lesson(
                    "thaharah-3",
                    "Tata cara wudhu",
                    3,
                    "Urutan wudhu yang lengkap dengan sunnah-sunnahnya:",
                    steps = listOf(
                        "Niat dalam hati untuk berwudhu, lalu membaca bismillah.",
                        "Membasuh kedua telapak tangan tiga kali.",
                        "Berkumur dan memasukkan air ke hidung lalu mengeluarkannya, tiga kali.",
                        "Membasuh seluruh wajah tiga kali.",
                        "Membasuh tangan kanan lalu kiri sampai siku, tiga kali.",
                        "Mengusap kepala dengan tangan yang basah.",
                        "Mengusap kedua telinga.",
                        "Membasuh kaki kanan lalu kiri sampai mata kaki, tiga kali.",
                        "Membaca doa setelah wudhu.",
                    ),
                    notes = listOf(
                        "Yang wajib menurut mazhab Syafi'i ada enam: niat, membasuh wajah, membasuh tangan sampai siku, " +
                            "mengusap sebagian kepala, membasuh kaki sampai mata kaki, dan tertib (berurutan).",
                    ),
                    source = "HR. Al-Bukhari no. 159 dan Muslim no. 226 (wudhu Utsman bin Affan)",
                ),
                Lesson(
                    "thaharah-4",
                    "Pembatal wudhu",
                    2,
                    "Wudhu batal dan perlu diulang bila terjadi salah satu hal berikut:",
                    steps = listOf(
                        "Keluar sesuatu dari kemaluan atau dubur, misalnya buang air kecil, buang air besar, atau kentut.",
                        "Tidur nyenyak yang tidak dalam posisi duduk tetap.",
                        "Hilang akal, misalnya pingsan.",
                        "Menyentuh kemaluan dengan telapak tangan tanpa penghalang.",
                        "Bersentuhan kulit laki-laki dan perempuan yang bukan mahram (pendapat mazhab Syafi'i).",
                    ),
                    notes = listOf("Untuk poin 4 dan 5 ada ulama yang berpendapat lain; ikuti yang kamu yakini bersama gurumu."),
                ),
                Lesson(
                    "thaharah-5",
                    "Tayamum",
                    2,
                    "Tayamum menggantikan wudhu atau mandi wajib saat tidak ada air, atau saat air bisa membahayakan karena sakit.",
                    steps = listOf(
                        "Niat tayamum untuk diperbolehkan sholat.",
                        "Menepukkan kedua telapak tangan ke debu atau tanah yang suci.",
                        "Mengusap wajah.",
                        "Mengusap kedua tangan.",
                    ),
                    notes = listOf(
                        "Menurut mazhab Syafi'i tangan diusap sampai siku dengan dua kali tepukan; " +
                            "menurut hadits Ammar bin Yasir cukup sampai pergelangan dengan satu tepukan.",
                    ),
                    source = "QS. Al-Ma'idah: 6, HR. Al-Bukhari no. 338 dan Muslim no. 368",
                ),
            ),
        ),
        Topic(
            "sholat",
            "Sholat",
            TopicIcon.Sholat,
            listOf(
                Lesson(
                    "sholat-1",
                    "Syarat sah sholat",
                    2,
                    "Sebelum sholat, pastikan syarat-syarat ini terpenuhi:",
                    steps = listOf(
                        "Suci dari hadas kecil dan hadas besar.",
                        "Badan, pakaian, dan tempat sholat suci dari najis.",
                        "Menutup aurat.",
                        "Sudah masuk waktu sholat.",
                        "Menghadap kiblat.",
                    ),
                ),
                Lesson(
                    "sholat-2",
                    "Waktu dan jumlah rakaat",
                    2,
                    "Lima sholat wajib dalam sehari semalam:",
                    steps = listOf(
                        "Subuh, 2 rakaat: sejak terbit fajar sampai sebelum matahari terbit.",
                        "Dzuhur, 4 rakaat: sejak matahari tergelincir dari tengah langit.",
                        "Ashar, 4 rakaat: sejak bayangan benda sama panjang dengan bendanya.",
                        "Maghrib, 3 rakaat: sejak matahari terbenam.",
                        "Isya, 4 rakaat: sejak hilangnya mega merah di langit.",
                    ),
                    notes = listOf("Jadwal di tab Sholat mengikuti data Kemenag untuk kab/kotamu."),
                ),
                Lesson(
                    "sholat-3",
                    "Gerakan sholat",
                    3,
                    "Urutan gerakan untuk satu rakaat, lalu penutupnya:",
                    steps = listOf(
                        "Berdiri menghadap kiblat dan berniat.",
                        "Takbiratul ihram: mengucapkan Allahu akbar sambil mengangkat kedua tangan.",
                        "Bersedekap, membaca doa iftitah, Al-Fatihah, lalu surat atau ayat lain.",
                        "Rukuk dengan tenang (thuma'ninah).",
                        "I'tidal: bangkit dari rukuk sambil membaca sami'allahu liman hamidah.",
                        "Sujud, duduk di antara dua sujud, lalu sujud kedua.",
                        "Berdiri lagi untuk rakaat berikutnya.",
                        "Pada rakaat kedua sholat tiga atau empat rakaat, duduk tasyahud awal.",
                        "Di rakaat terakhir duduk tasyahud akhir, lalu salam ke kanan dan ke kiri.",
                    ),
                    source = "HR. Al-Bukhari no. 757 dan Muslim no. 397",
                ),
                Lesson(
                    "sholat-4",
                    "Rukun sholat",
                    2,
                    "Rukun adalah bagian yang harus ada; bila tertinggal, sholat tidak sah sampai rukun itu dikerjakan.",
                    steps = listOf(
                        "Niat.",
                        "Takbiratul ihram.",
                        "Berdiri bagi yang mampu.",
                        "Membaca Al-Fatihah di setiap rakaat.",
                        "Rukuk, i'tidal, sujud, dan duduk di antara dua sujud, semuanya dengan thuma'ninah.",
                        "Tasyahud akhir dan duduknya.",
                        "Shalawat kepada Nabi setelah tasyahud akhir (mazhab Syafi'i).",
                        "Salam.",
                        "Tertib, mengerjakan semuanya berurutan.",
                    ),
                ),
                Lesson(
                    "sholat-5",
                    "Pembatal sholat",
                    2,
                    "Sholat batal dan perlu diulang bila:",
                    steps = listOf(
                        "Wudhu batal di tengah sholat.",
                        "Sengaja berbicara di luar bacaan sholat.",
                        "Makan atau minum.",
                        "Sengaja meninggalkan rukun.",
                        "Banyak bergerak tanpa keperluan sampai keluar dari keadaan sholat.",
                        "Aurat terbuka dengan sengaja.",
                    ),
                ),
                Lesson(
                    "sholat-6",
                    "Sujud sahwi",
                    2,
                    "Sujud sahwi adalah dua kali sujud untuk menutup kekurangan karena lupa dalam sholat, misalnya lupa tasyahud awal atau ragu jumlah rakaat.",
                    notes = listOf(
                        "Caranya seperti sujud biasa, dua kali, dengan duduk di antaranya.",
                        "Dikerjakan sebelum atau sesudah salam sesuai keadaannya; keduanya ada contohnya dari Nabi.",
                        "Bila ragu jumlah rakaat, ambil yang lebih sedikit lalu sujud sahwi.",
                    ),
                    source = "HR. Muslim no. 571",
                ),
            ),
        ),
        Topic(
            "puasa",
            "Puasa",
            TopicIcon.Puasa,
            listOf(
                Lesson(
                    "puasa-1",
                    "Rukun dan syarat puasa",
                    2,
                    "Puasa adalah menahan diri dari makan, minum, dan hal yang membatalkan, sejak terbit fajar sampai terbenam matahari, dengan niat.",
                    notes = listOf(
                        "Niat puasa Ramadhan dilakukan pada malam hari sebelum fajar.",
                        "Wajib bagi muslim yang baligh, berakal, dan mampu.",
                        "Yang sakit atau dalam perjalanan boleh tidak berpuasa lalu menggantinya di hari lain.",
                        "Perempuan yang haid atau nifas tidak berpuasa dan menggantinya setelah suci.",
                    ),
                    source = "QS. Al-Baqarah: 183-187",
                ),
                Lesson(
                    "puasa-2",
                    "Pembatal puasa",
                    2,
                    "Puasa batal bila:",
                    steps = listOf(
                        "Sengaja makan atau minum.",
                        "Sengaja muntah.",
                        "Berhubungan suami istri di siang hari.",
                        "Datang haid atau nifas.",
                    ),
                    notes = listOf("Makan atau minum karena lupa tidak membatalkan puasa; lanjutkan puasamu."),
                    source = "Lupa makan: HR. Al-Bukhari no. 1933 dan Muslim no. 1155",
                ),
                Lesson(
                    "puasa-3",
                    "Sunnah saat berpuasa",
                    2,
                    "Amalan yang dianjurkan agar puasa lebih sempurna:",
                    steps = listOf(
                        "Makan sahur, karena di dalamnya ada berkah.",
                        "Mengakhirkan sahur mendekati waktu fajar.",
                        "Menyegerakan berbuka begitu masuk Maghrib.",
                        "Berbuka dengan kurma, atau air bila tidak ada kurma.",
                        "Menjaga lisan dari perkataan buruk.",
                    ),
                    source = "Sahur: HR. Al-Bukhari no. 1923; menyegerakan berbuka: HR. Al-Bukhari no. 1957",
                ),
                Lesson(
                    "puasa-4",
                    "Puasa sunnah",
                    2,
                    "Beberapa puasa sunnah yang bisa dibiasakan:",
                    steps = listOf(
                        "Senin dan Kamis setiap pekan.",
                        "Ayyamul bidh: tanggal 13, 14, dan 15 setiap bulan Hijriah.",
                        "Enam hari di bulan Syawal.",
                        "Hari Arafah (9 Dzulhijjah) bagi yang tidak berhaji.",
                        "Hari Asyura (10 Muharram), dianjurkan bersama tanggal 9.",
                    ),
                    notes = listOf("Halaman Puasa dan menu di Beranda membantu menyiapkan puasa Senin dan Kamis."),
                ),
            ),
        ),
        Topic(
            "adab-quran",
            "Adab membaca Al-Qur'an",
            TopicIcon.Quran,
            listOf(
                Lesson(
                    "adab-1",
                    "Sebelum membaca",
                    2,
                    "Persiapan yang dianjurkan sebelum membaca Al-Qur'an:",
                    steps = listOf(
                        "Dalam keadaan suci; menyentuh mushaf dalam keadaan berwudhu menurut mayoritas ulama.",
                        "Memilih tempat yang bersih dan tenang.",
                        "Membaca ta'awudz: a'udzu billahi minasy syaithanir rajim.",
                        "Membaca basmalah di awal surat, kecuali surat At-Taubah.",
                    ),
                    source = "QS. An-Nahl: 98",
                ),
                Lesson(
                    "adab-2",
                    "Saat membaca",
                    2,
                    "Bacalah dengan tartil, yaitu perlahan dan jelas sesuai tajwid.",
                    notes = listOf(
                        "Perindah suara sesuai kemampuan.",
                        "Renungkan maknanya; terjemahan di Deino bisa membantu.",
                        "Saat membaca ayat sajdah dianjurkan sujud tilawah.",
                    ),
                    source = "QS. Al-Muzzammil: 4",
                ),
                Lesson(
                    "adab-3",
                    "Membiasakan tilawah",
                    2,
                    "Amal yang paling dicintai Allah adalah yang rutin walaupun sedikit. Mulailah dengan target kecil yang bisa dijaga setiap hari.",
                    notes = listOf(
                        "Setiap huruf yang dibaca bernilai satu kebaikan, dan satu kebaikan dilipatgandakan sepuluh kali.",
                        "Pasang pengingat tilawah di tab Profil agar tidak terlewat.",
                    ),
                    source = "HR. Al-Bukhari no. 6464 dan Muslim no. 783; HR. At-Tirmidzi no. 2910",
                ),
            ),
        ),
    )

    fun lesson(id: String): Lesson? = topics.asSequence().flatMap { it.lessons }.firstOrNull { it.id == id }

    fun topicOf(lessonId: String): Topic? = topics.firstOrNull { topic -> topic.lessons.any { it.id == lessonId } }
}
