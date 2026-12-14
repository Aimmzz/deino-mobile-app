package com.deino.core.prayer.domain

import com.deino.core.datastore.PrayerLocation

/**
 * Nama wilayah dari geocoder ("Kabupaten Kediri", "Kota Jakarta Selatan") dicocokkan
 * dengan nama kab/kota myQuran ("KAB. KEDIRI", "KOTA JAKARTA").
 */
internal data class AreaName(val base: String, val isCity: Boolean)

internal fun String.toAreaName(): AreaName {
    val lower = trim().lowercase()
    val base = PREFIXES.firstOrNull { lower.startsWith(it) }?.let { lower.removePrefix(it) } ?: lower
    return AreaName(base.trim(), isCity = lower.startsWith("kota"))
}

/** Kata kunci pencarian, dari yang paling spesifik. */
internal fun AreaName.searchKeywords(): List<String> =
    listOf(base, base.substringBefore(' ')).distinct().filter { it.length >= 3 }

internal fun AreaName.bestMatch(candidates: List<PrayerLocation>): PrayerLocation? {
    val named = candidates.map { it to it.name.toAreaName() }
    return named.firstOrNull { (_, area) -> area.base == base && area.isCity == isCity }?.first
        ?: named.firstOrNull { (_, area) -> area.base == base }?.first
        // "Jakarta Selatan" hanya ada sebagai "Kota Jakarta".
        ?: named.firstOrNull { (_, area) -> base.startsWith(area.base + " ") }?.first
}

private val PREFIXES = listOf("kabupaten ", "kab. ", "kab ", "kota administrasi ", "kota adm. ", "kota ")
