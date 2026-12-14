package com.deino.feature.home.presentation

import com.deino.core.quran.domain.QuranDownloadState
import com.deino.core.quran.domain.model.LastRead

data class HomeUiState(
    val greeting: String = "Assalamu'alaikum!",
    /** Banner unduhan tampil selama data Al-Qur'an belum lengkap. */
    val quranDownload: QuranDownloadState? = null,
    /** Kartu "Lanjut baca" muncul setelah pengguna pernah membuka layar baca. */
    val lastRead: LastRead? = null,
)
