package com.deino.core.doa.domain

/**
 * Dzikir setelah sholat wajib, mengikuti hadits shahih. Ayat Kursi tidak ditulis di sini:
 * teksnya diambil dari database Al-Qur'an yang sudah diunduh (QS. Al-Baqarah: 255).
 */
internal object AfterPrayerDzikir {
    val beforeAyatKursi: List<DzikirItem> = listOf(
        DzikirItem(
            arabic = "أَسْتَغْفِرُ اللّٰهَ",
            latin = "Astaghfirullah",
            translation = "Aku memohon ampun kepada Allah.",
            shortMeaning = "Aku memohon ampun kepada Allah",
            count = 3,
            source = "HR. Muslim no. 591",
        ),
        DzikirItem(
            arabic = "اللّٰهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            latin = "Allahumma antas-salam wa minkas-salam, tabarakta ya dzal-jalali wal-ikram",
            translation = "Ya Allah, Engkau Maha Pemberi keselamatan dan dari-Mu keselamatan. " +
                "Maha Berkah Engkau, wahai Pemilik keagungan dan kemuliaan.",
            shortMeaning = "Engkau Maha Pemberi keselamatan",
            count = 1,
            source = "HR. Muslim no. 591",
        ),
        DzikirItem(
            arabic = "سُبْحَانَ اللّٰهِ",
            latin = "Subhanallah",
            translation = "Maha Suci Allah.",
            shortMeaning = "Maha Suci Allah",
            count = 33,
            source = "HR. Muslim no. 597",
        ),
        DzikirItem(
            arabic = "الْحَمْدُ لِلّٰهِ",
            latin = "Alhamdulillah",
            translation = "Segala puji bagi Allah.",
            shortMeaning = "Segala puji bagi Allah",
            count = 33,
            source = "HR. Muslim no. 597",
        ),
        DzikirItem(
            arabic = "اللّٰهُ أَكْبَرُ",
            latin = "Allahu akbar",
            translation = "Allah Maha Besar.",
            shortMeaning = "Allah Maha Besar",
            count = 33,
            source = "HR. Muslim no. 597",
        ),
        DzikirItem(
            arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            latin = "La ilaha illallahu wahdahu la syarika lah, lahul-mulku wa lahul-hamdu wa huwa 'ala kulli syai'in qadir",
            translation = "Tidak ada sesembahan yang berhak disembah selain Allah semata, tiada sekutu bagi-Nya. " +
                "Milik-Nya kerajaan dan pujian, dan Dia Maha Kuasa atas segala sesuatu.",
            shortMeaning = "Penyempurna seratus",
            count = 1,
            source = "HR. Muslim no. 597",
        ),
    )

    const val AYAT_KURSI_SURAH = 2
    const val AYAT_KURSI_AYAH = 255
    const val AYAT_KURSI_SOURCE = "QS. Al-Baqarah: 255. Dibaca setelah sholat, HR. An-Nasa'i dalam As-Sunan Al-Kubra no. 9848"
}
