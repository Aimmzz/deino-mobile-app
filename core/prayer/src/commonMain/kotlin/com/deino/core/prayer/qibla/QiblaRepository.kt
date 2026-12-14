package com.deino.core.prayer.qibla

import com.deino.core.datastore.AppSettingsRepository
import com.deino.core.platform.location.Coordinates
import com.deino.core.platform.location.DeviceLocator
import com.deino.core.platform.location.PositionResult
import com.deino.core.prayer.domain.PrayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Dari mana koordinat kiblat diambil. */
enum class QiblaSource { Device, City }

data class QiblaPosition(val coordinates: Coordinates, val source: QiblaSource)

sealed interface RefreshResult {
    data object Updated : RefreshResult
    data object NoPermission : RefreshResult
    data object LocationOff : RefreshResult
    data object Failed : RefreshResult
}

/** Koordinat untuk kompas kiblat: posisi HP bila ada, kalau tidak pusat kab/kota jadwal sholat. */
class QiblaRepository internal constructor(
    private val settings: AppSettingsRepository,
    private val prayers: PrayerRepository,
    private val locator: DeviceLocator,
) {
    /** Koordinat yang terakhir disimpan; null bila belum pernah ditentukan. */
    val savedPosition: Flow<Coordinates?> =
        settings.lastCoordinates.map { pair -> pair?.let { Coordinates(it.first, it.second) } }

    val canUseDevice: Boolean get() = locator.isSupported

    /** Ambil posisi HP. Izin lokasi diminta oleh UI sebelum memanggil ini. */
    suspend fun refreshFromDevice(): RefreshResult = when (val result = locator.currentPosition()) {
        is PositionResult.Found -> {
            settings.setLastCoordinates(result.coordinates.latitude, result.coordinates.longitude, SOURCE_DEVICE)
            RefreshResult.Updated
        }
        PositionResult.NoPermission -> RefreshResult.NoPermission
        PositionResult.LocationOff -> RefreshResult.LocationOff
        PositionResult.Failed -> RefreshResult.Failed
    }

    val usesDevicePosition: Flow<Boolean> = settings.lastCoordinatesSource.map { it == SOURCE_DEVICE }

    /**
     * Perkiraan dari kab/kota jadwal sholat (butuh internet sekali). Tidak menimpa posisi HP,
     * dan tidak mengulang bila kab/kotanya sama dengan yang terakhir dipakai.
     */
    suspend fun refreshFromCityIfNeeded() {
        val location = prayers.location.first() ?: return
        val source = settings.lastCoordinatesSource.first()
        val hasPosition = savedPosition.first() != null
        if (hasPosition && (source == SOURCE_DEVICE || source == cityKey(location.id))) return
        val query = listOfNotNull(location.name, location.province).joinToString(", ")
        val coordinates = locator.coordinatesOf(query) ?: return
        settings.setLastCoordinates(coordinates.latitude, coordinates.longitude, cityKey(location.id))
    }

    private fun cityKey(id: String) = "city:$id"

    private companion object {
        const val SOURCE_DEVICE = "device"
    }
}
