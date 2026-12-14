package com.deino.core.platform.compass

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.deino.core.platform.location.Coordinates
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** Kompas dari sensor rotation vector, dikoreksi ke utara sejati dengan GeomagneticField. */
internal class AndroidCompass(context: Context) : Compass {
    private val manager = context.getSystemService(SensorManager::class.java)
    private val sensor: Sensor? = manager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    override val isSupported: Boolean = sensor != null

    override fun readings(position: Coordinates): Flow<CompassReading> = callbackFlow {
        val rotation = sensor ?: run {
            close()
            return@callbackFlow
        }
        val declination = GeomagneticField(
            position.latitude.toFloat(),
            position.longitude.toFloat(),
            0f,
            System.currentTimeMillis(),
        ).declination
        val matrix = FloatArray(9)
        val orientation = FloatArray(3)
        // Rata-rata vektor (sin, cos) supaya jarum tidak bergetar dan aman melewati 0/360.
        var smoothSin = 0.0
        var smoothCos = 0.0
        var started = false
        var lowAccuracy = false
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(matrix, event.values)
                SensorManager.getOrientation(matrix, orientation)
                val azimuth = Math.toRadians(Math.toDegrees(orientation[0].toDouble()) + declination)
                if (!started) {
                    smoothSin = sin(azimuth)
                    smoothCos = cos(azimuth)
                    started = true
                } else {
                    smoothSin += SMOOTHING * (sin(azimuth) - smoothSin)
                    smoothCos += SMOOTHING * (cos(azimuth) - smoothCos)
                }
                val degrees = (Math.toDegrees(atan2(smoothSin, smoothCos)) + 360.0) % 360.0
                trySend(CompassReading(degrees.toFloat(), lowAccuracy))
            }

            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
                lowAccuracy = accuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW
            }
        }
        manager?.registerListener(listener, rotation, SensorManager.SENSOR_DELAY_UI)
        awaitClose { manager?.unregisterListener(listener) }
    }.conflate()

    private companion object {
        const val SMOOTHING = 0.15
    }
}
