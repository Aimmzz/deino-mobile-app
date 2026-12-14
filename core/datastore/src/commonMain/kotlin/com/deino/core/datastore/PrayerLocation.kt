package com.deino.core.datastore

/** Kab/kota untuk jadwal sholat. [id] adalah id lokasi myQuran v3. */
data class PrayerLocation(val id: String, val name: String, val province: String? = null)
