package com.deino.core.platform.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

/** Lokasi dari LocationManager (cukup izin lokasi perkiraan) lalu Geocoder bawaan Android. */
internal class AndroidDeviceLocator(private val context: Context) : DeviceLocator {
    override val isSupported: Boolean = true

    override suspend fun currentArea(): LocateResult = when (val position = locate()) {
        is Located.Found -> reverseGeocode(position.location)?.let { LocateResult.Found(it) } ?: LocateResult.Failed
        Located.NoPermission -> LocateResult.NoPermission
        Located.LocationOff -> LocateResult.LocationOff
        Located.Failed -> LocateResult.Failed
    }

    override suspend fun currentPosition(): PositionResult = when (val position = locate()) {
        is Located.Found -> PositionResult.Found(Coordinates(position.location.latitude, position.location.longitude))
        Located.NoPermission -> PositionResult.NoPermission
        Located.LocationOff -> PositionResult.LocationOff
        Located.Failed -> PositionResult.Failed
    }

    @Suppress("DEPRECATION")
    override suspend fun coordinatesOf(placeName: String): Coordinates? = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null
        runCatching { Geocoder(context, Locale.forLanguageTag("id-ID")).getFromLocationName(placeName, 1) }
            .onFailure { Log.w(TAG, "Geocoder nama tempat gagal", it) }
            .getOrNull()?.firstOrNull()
            ?.let { Coordinates(it.latitude, it.longitude) }
    }

    private sealed interface Located {
        data class Found(val location: Location) : Located
        data object NoPermission : Located
        data object LocationOff : Located
        data object Failed : Located
    }

    private suspend fun locate(): Located {
        if (!hasPermission()) return Located.NoPermission
        val manager = context.getSystemService(LocationManager::class.java) ?: return Located.Failed
        val providers = manager.getProviders(true).filter { it != LocationManager.PASSIVE_PROVIDER }
        if (providers.isEmpty()) return Located.LocationOff
        val location = currentLocation(manager, providers)
            ?: return Located.Failed.also { Log.w(TAG, "Posisi tidak didapat dari $providers") }
        return Located.Found(location)
    }

    private fun hasPermission(): Boolean = listOf(
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ).any { context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }

    /** Minta posisi dari semua penyedia sekaligus dan pakai yang pertama menjawab. */
    @SuppressLint("MissingPermission")
    private suspend fun currentLocation(manager: LocationManager, providers: List<String>): Location? {
        val fresh = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            withTimeoutOrNull(LOCATE_TIMEOUT_MS) {
                suspendCancellableCoroutine<Location?> { cont ->
                    val signal = CancellationSignal()
                    cont.invokeOnCancellation { signal.cancel() }
                    var pending = providers.size
                    providers.forEach { provider ->
                        val started = runCatching {
                            manager.getCurrentLocation(provider, signal, context.mainExecutor) { location ->
                                pending--
                                if (!cont.isActive) return@getCurrentLocation
                                if (location != null) {
                                    signal.cancel()
                                    cont.resume(location)
                                } else if (pending == 0) {
                                    cont.resume(null)
                                }
                            }
                        }.isSuccess
                        // Penyedia yang menolak (misalnya GPS tanpa izin lokasi akurat di Android lama).
                        if (!started) pending--
                    }
                    if (pending == 0 && cont.isActive) cont.resume(null)
                }
            }
        } else {
            null
        }
        // Lokasi lama tetap cukup untuk menentukan kab/kota.
        return fresh ?: providers.mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocode(location: Location): DeviceArea? = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null
        val address = runCatching {
            Geocoder(context, Locale.forLanguageTag("id-ID")).getFromLocation(location.latitude, location.longitude, 1)
        }.onFailure { Log.w(TAG, "Geocoder gagal", it) }.getOrNull()?.firstOrNull() ?: return@withContext null
        DeviceArea(district = address.subAdminArea, locality = address.locality, province = address.adminArea)
    }

    private companion object {
        const val LOCATE_TIMEOUT_MS = 15_000L
        const val TAG = "DeviceLocator"
    }
}
