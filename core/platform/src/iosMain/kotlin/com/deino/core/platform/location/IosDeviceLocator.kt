package com.deino.core.platform.location

/** Belum diimplementasikan di iOS; tombol "Gunakan lokasiku" disembunyikan. */
internal class IosDeviceLocator : DeviceLocator {
    override val isSupported: Boolean = false

    override suspend fun currentArea(): LocateResult = LocateResult.Failed

    override suspend fun currentPosition(): PositionResult = PositionResult.Failed

    override suspend fun coordinatesOf(placeName: String): Coordinates? = null
}
