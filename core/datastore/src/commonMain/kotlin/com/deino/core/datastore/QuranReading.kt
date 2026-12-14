package com.deino.core.datastore

data class LastReadPosition(
    val surahNumber: Int,
    val ayahNumber: Int,
    val savedAtEpochMillis: Long,
)

enum class QuranReaderMode { Page, PerAyah }
