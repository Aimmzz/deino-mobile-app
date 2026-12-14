package com.deino.feature.quran.download

import kotlin.math.roundToLong

/** 6236 -> "6.236" (format angka Indonesia). */
internal fun Int.formatThousands(): String =
    toString().reversed().chunked(3).joinToString(".").reversed()

/** 10_500_000 -> "10,5 MB" (1 desimal, koma desimal). */
internal fun Long.formatMegabytes(): String {
    val tenths = (this / 100_000.0).roundToLong()
    return "${tenths / 10},${tenths % 10} MB"
}
