package com.deino.core.platform.compass

import com.deino.core.platform.location.Coordinates
import kotlinx.coroutines.flow.Flow

/** Arah hadap HP terhadap utara sejati. */
data class CompassReading(
    /** 0 sampai 360, searah jarum jam dari utara sejati. */
    val headingDegrees: Float,
    /** Sensor magnet melaporkan akurasi rendah; pengguna perlu kalibrasi. */
    val needsCalibration: Boolean,
)

interface Compass {
    /** False bila HP tidak punya sensor kompas. */
    val isSupported: Boolean

    /** Pembacaan terus-menerus selama dikoleksi; [position] dipakai untuk koreksi deklinasi magnet. */
    fun readings(position: Coordinates): Flow<CompassReading>
}
