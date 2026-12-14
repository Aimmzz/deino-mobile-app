package com.deino.core.quran.domain.reading

import com.deino.core.database.dao.QuranDao
import com.deino.core.datastore.AppSettingsRepository
import com.deino.core.datastore.LastReadPosition
import com.deino.core.quran.domain.model.LastRead
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlin.time.Clock

/** Posisi terakhir dibaca, disimpan otomatis tanpa bookmark. */
class LastReadRepository internal constructor(
    private val settings: AppSettingsRepository,
    private val dao: QuranDao,
    private val clock: Clock = Clock.System,
) {
    val lastRead: Flow<LastRead?> = combine(settings.lastRead, dao.observeSurahs()) { position, surahs ->
        position ?: return@combine null
        val surah = surahs.firstOrNull { it.number == position.surahNumber } ?: return@combine null
        val ayah = dao.getAyah(position.surahNumber, position.ayahNumber)
        LastRead(
            surahNumber = position.surahNumber,
            ayahNumber = position.ayahNumber,
            surahName = surah.nameLatin,
            surahNameArabic = surah.nameArabic,
            page = ayah?.page,
            juz = ayah?.juz,
            savedAtEpochMillis = position.savedAtEpochMillis,
        )
    }

    suspend fun save(surahNumber: Int, ayahNumber: Int) {
        settings.setLastRead(
            LastReadPosition(surahNumber, ayahNumber, savedAtEpochMillis = clock.now().toEpochMilliseconds()),
        )
    }
}
