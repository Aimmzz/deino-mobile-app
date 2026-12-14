package com.deino.core.target.domain

import com.deino.core.database.dao.UserDataDao
import com.deino.core.datastore.AppSettingsRepository

/** "Hapus data saya": catatan ibadah, target, tilawah, bookmark, dan pengaturan pribadi. */
class UserDataRepository internal constructor(
    private val dao: UserDataDao,
    private val settings: AppSettingsRepository,
) {
    suspend fun clearAll() {
        dao.clearPrayerLogs()
        dao.clearIbadahLogs()
        dao.clearTargets()
        dao.clearTilawah()
        dao.clearBookmarks()
        dao.clearBookmarkLabels()
        // Pengingat ikut dibatalkan karena penjadwal memantau pengaturan ini.
        settings.clearUserData()
    }
}
