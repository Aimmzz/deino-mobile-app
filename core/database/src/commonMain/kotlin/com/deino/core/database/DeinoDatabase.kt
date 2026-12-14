package com.deino.core.database

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.deino.core.database.dao.BookmarkDao
import com.deino.core.database.dao.PrayerDao
import com.deino.core.database.dao.QuranDao
import com.deino.core.database.dao.TilawahDao
import com.deino.core.database.entity.AyahEntity
import com.deino.core.database.entity.BookmarkEntity
import com.deino.core.database.entity.BookmarkLabelEntity
import com.deino.core.database.entity.PrayerLogEntity
import com.deino.core.database.entity.PrayerScheduleEntity
import com.deino.core.database.entity.SurahEntity
import com.deino.core.database.entity.TilawahLogEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(
    entities = [
        SurahEntity::class, AyahEntity::class, BookmarkLabelEntity::class, BookmarkEntity::class, TilawahLogEntity::class,
        PrayerScheduleEntity::class, PrayerLogEntity::class,
    ],
    version = 4,
    exportSchema = true,
    autoMigrations = [
        // v2: tabel bookmark dan label bookmark.
        AutoMigration(from = 1, to = 2),
        // v3: catatan halaman yang dibaca per hari (tilawah dan khatam).
        AutoMigration(from = 2, to = 3),
        // v4: cache jadwal sholat dan catatan sholat harian.
        AutoMigration(from = 3, to = 4),
    ],
)
@ConstructedBy(DeinoDatabaseConstructor::class)
abstract class DeinoDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao

    abstract fun bookmarkDao(): BookmarkDao

    abstract fun tilawahDao(): TilawahDao

    abstract fun prayerDao(): PrayerDao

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
