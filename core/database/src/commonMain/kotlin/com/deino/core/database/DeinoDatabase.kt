package com.deino.core.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.deino.core.database.dao.QuranDao
import com.deino.core.database.entity.AyahEntity
import com.deino.core.database.entity.SurahEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(
    entities = [SurahEntity::class, AyahEntity::class],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(DeinoDatabaseConstructor::class)
abstract class DeinoDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao

    companion object {
        const val NAME = "deino.db"
    }
}

// Implementasi actual dibuat otomatis oleh Room (KSP) untuk tiap platform.
@Suppress("KotlinNoActualForExpect")
expect object DeinoDatabaseConstructor : RoomDatabaseConstructor<DeinoDatabase> {
    override fun initialize(): DeinoDatabase
}

internal fun RoomDatabase.Builder<DeinoDatabase>.buildDeinoDatabase(): DeinoDatabase =
    setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
