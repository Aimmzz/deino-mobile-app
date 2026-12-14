package com.deino.core.platform.connectivity

import kotlinx.coroutines.flow.Flow

/** Status koneksi internet perangkat. Lokasi, kompas, dan notifikasi menyusul di modul ini. */
interface ConnectivityObserver {
    /** Memancarkan `true` saat ada jaringan dengan akses internet. Nilai awal langsung dipancarkan. */
    val isOnline: Flow<Boolean>
}
