package com.deino.core.prayer.qibla

import com.deino.core.platform.location.Coordinates
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** Ka'bah, Makkah. */
val KAABA = Coordinates(latitude = 21.422487, longitude = 39.826206)

/** Arah kiblat dari [from], dalam derajat searah jarum jam dari utara sejati (great-circle bearing). */
fun qiblaBearing(from: Coordinates): Double {
    val lat1 = from.latitude.toRadians()
    val lat2 = KAABA.latitude.toRadians()
    val deltaLng = (KAABA.longitude - from.longitude).toRadians()
    val y = sin(deltaLng) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(deltaLng)
    return (atan2(y, x).toDegrees() + 360.0) % 360.0
}

/** Selisih bertanda terkecil dari [from] ke [to], -180 sampai 180; positif berarti putar ke kanan. */
fun angleDifference(from: Double, to: Double): Double = ((to - from) % 360.0 + 540.0) % 360.0 - 180.0

private fun Double.toRadians() = this * PI / 180.0

private fun Double.toDegrees() = this * 180.0 / PI
