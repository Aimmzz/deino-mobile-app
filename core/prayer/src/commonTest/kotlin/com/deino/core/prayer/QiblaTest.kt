package com.deino.core.prayer

import com.deino.core.platform.location.Coordinates
import com.deino.core.prayer.qibla.angleDifference
import com.deino.core.prayer.qibla.qiblaBearing
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class QiblaTest {
    @Test
    fun bearingFromIndonesianCities() {
        // Nilai acuan kalkulator kiblat: Kediri sekitar 294 derajat, Jakarta sekitar 295.
        assertNear(294.0, qiblaBearing(Coordinates(-7.8166, 112.0114)), 1.0)
        assertNear(295.15, qiblaBearing(Coordinates(-6.2088, 106.8456)), 0.5)
    }

    @Test
    fun bearingFromLondonPointsSoutheast() {
        assertNear(119.0, qiblaBearing(Coordinates(51.5074, -0.1278)), 1.0)
    }

    @Test
    fun angleDifferenceWrapsAroundNorth() {
        assertEquals(20.0, angleDifference(350.0, 10.0), 1e-9)
        assertEquals(-20.0, angleDifference(10.0, 350.0), 1e-9)
        assertEquals(0.0, angleDifference(294.0, 294.0), 1e-9)
    }

    private fun assertNear(expected: Double, actual: Double, tolerance: Double) =
        assertTrue(abs(expected - actual) <= tolerance, "expected $expected, was $actual")
}
