package com.deino.core.doa.domain

import co.touchlab.kermit.Logger
import com.deino.core.common.result.AppResult
import com.deino.core.database.dao.DoaDao
import com.deino.core.database.dao.QuranDao
import com.deino.core.database.entity.DoaEntity
import com.deino.core.database.entity.DoaFavoriteEntity
import com.deino.core.doa.data.DoaApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock

class DoaRepository internal constructor(
    private val api: DoaApi,
    private val dao: DoaDao,
    private val quranDao: QuranDao,
    private val clock: Clock = Clock.System,
) {
    private val mutex = Mutex()
    private val _syncState = MutableStateFlow<DoaSyncState>(DoaSyncState.Idle)
    val syncState: StateFlow<DoaSyncState> = _syncState.asStateFlow()

    val doas: Flow<List<Doa>> = combine(dao.observeAll(), dao.observeFavoriteIds()) { all, favorites ->
        val favoriteSet = favorites.toSet()
        all.map { it.toDoa(it.id in favoriteSet) }
    }

    fun doa(id: Int): Flow<Doa?> = combine(dao.observe(id), dao.observeFavoriteIds()) { entity, favorites ->
        entity?.toDoa(entity.id in favorites)
    }

    /** Unduh daftar doa sekali (sekitar 200 KB); setelah itu semuanya dibaca dari database. */
    suspend fun ensureDownloaded() = mutex.withLock {
        if (dao.count() > 0) return@withLock
        _syncState.value = DoaSyncState.Loading
        when (val result = api.getAll()) {
            is AppResult.Success -> {
                dao.upsertAll(
                    result.data.map {
                        DoaEntity(it.id, it.grup.trim(), it.nama.trim(), it.ar.trim(), it.tr.trim(), it.idn.trim(), it.tentang.trim())
                    },
                )
                _syncState.value = DoaSyncState.Idle
            }
            is AppResult.Failure -> {
                Logger.w("DoaRepository") { "Gagal mengunduh doa: ${result.error}" }
                _syncState.value = DoaSyncState.Failed
            }
        }
    }

    suspend fun setFavorite(id: Int, favorite: Boolean) {
        if (favorite) {
            dao.insertFavorite(DoaFavoriteEntity(id, clock.now().toEpochMilliseconds()))
        } else {
            dao.deleteFavorite(id)
        }
    }

    /** Rangkaian dzikir setelah sholat; Ayat Kursi ikut bila Al-Qur'an sudah diunduh. */
    suspend fun afterPrayerDzikir(): List<DzikirItem> {
        val ayatKursi = quranDao.getAyah(AfterPrayerDzikir.AYAT_KURSI_SURAH, AfterPrayerDzikir.AYAT_KURSI_AYAH)?.let {
            DzikirItem(
                arabic = it.textArabic,
                latin = null,
                translation = it.translation,
                shortMeaning = "Ayat Kursi",
                count = 1,
                source = AfterPrayerDzikir.AYAT_KURSI_SOURCE,
            )
        }
        return AfterPrayerDzikir.beforeAyatKursi + listOfNotNull(ayatKursi)
    }
}

private fun DoaEntity.toDoa(isFavorite: Boolean) = Doa(id, group, name, arabic, latin, translation, about, isFavorite)
