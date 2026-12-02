package app.cartogliss.location

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.pow

/** Barometric altitude maths (international standard atmosphere, same formula as [SensorManager.getAltitude]). */
object Baro {
    const val STANDARD_HPA = 1013.25

    /** Altitude in metres for pressure [hpa], given the sea-level reference pressure [seaLevelHpa]. */
    fun altitude(hpa: Double, seaLevelHpa: Double): Double = 44330.0 * (1.0 - (hpa / seaLevelHpa).pow(1.0 / 5.255))

    /** The sea-level reference pressure that makes [hpa] read as [altitudeM]. */
    fun seaLevelPressure(hpa: Double, altitudeM: Double): Double = hpa / (1.0 - altitudeM / 44330.0).pow(5.255)
}

/** Air pressure (hPa) from the barometer, lightly smoothed. Users call [acquire]/[release]. */
class PressureTracker(context: Context) {
    private val sm = context.applicationContext.getSystemService(SensorManager::class.java)
    private val sensor: Sensor? = sm?.getDefaultSensor(Sensor.TYPE_PRESSURE)

    private val _hpa = MutableStateFlow<Double?>(null)
    val hpa: StateFlow<Double?> = _hpa

    /** False when the device has no barometer: the barometric altitude is then hidden. */
    val available: Boolean get() = sensor != null

    private var users = 0

    private val listener = object : SensorEventListener {
        override fun onSensorChanged(e: SensorEvent) {
            val v = e.values[0].toDouble()
            _hpa.value = _hpa.value?.let { it + SMOOTHING * (v - it) } ?: v
        }

        override fun onAccuracyChanged(s: Sensor?, accuracy: Int) = Unit
    }

    fun acquire() {
        if (users++ == 0 && sensor != null) sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
    }

    fun release() {
        if (users == 0) return
        if (--users == 0) {
            sm?.unregisterListener(listener)
            _hpa.value = null
        }
    }

    companion object {
        private const val SMOOTHING = 0.1
    }
}
