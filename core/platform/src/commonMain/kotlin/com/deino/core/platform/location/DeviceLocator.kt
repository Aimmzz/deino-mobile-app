package com.deino.core.platform.location

/** Wilayah administratif posisi HP, hasil reverse geocoding. */
data class DeviceArea(
    /** Kab/kota, contoh "Kota Kediri" atau "Kabupaten Kediri". */
    val district: String?,
    /** Kecamatan/kota kecil, dipakai bila [district] kosong. */
    val locality: String?,
    val province: String?,
)

/** Titik di bumi, dalam derajat. */
data class Coordinates(val latitude: Double, val longitude: Double)

sealed interface PositionResult {
    data class Found(val coordinates: Coordinates) : PositionResult
    data object NoPermission : PositionResult
    data object LocationOff : PositionResult
    data object Failed : PositionResult
}

sealed interface LocateResult {
    data class Found(val area: DeviceArea) : LocateResult
    data object NoPermission : LocateResult
    data object LocationOff : LocateResult
    data object Failed : LocateResult
}

/** Mencari kab/kota tempat HP berada. Izin lokasi diminta oleh UI sebelum memanggil ini. */
interface DeviceLocator {
    val isSupported: Boolean

    suspend fun currentArea(): LocateResult

    /** Posisi HP saat ini, tanpa reverse geocoding. */
    suspend fun currentPosition(): PositionResult

    /** Koordinat sebuah nama tempat, contoh "Kota Kediri, Jawa Timur"; null bila tidak ketemu atau offline. */
    suspend fun coordinatesOf(placeName: String): Coordinates?
}
