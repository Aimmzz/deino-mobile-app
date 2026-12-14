package com.deino.core.platform.compass

import com.deino.core.platform.location.Coordinates
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** Belum diimplementasikan di iOS; layar kiblat hanya menampilkan sudutnya. */
internal class IosCompass : Compass {
    override val isSupported: Boolean = false

    override fun readings(position: Coordinates): Flow<CompassReading> = emptyFlow()
}
