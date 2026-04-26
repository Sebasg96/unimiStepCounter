package com.example.uniminutostepcounter.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

/**
 * Gestiona el sensor acelerómetro del dispositivo.
 * Proporciona datos en tiempo real del acelerómetro mediante un callback.
 */
class AccelerometerManager(context: Context) : SensorEventListener {

    private val sensorManager: SensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    /**
     * Callback que se invoca con cada lectura del acelerómetro.
     * Parámetros: x, y, z (m/s²), timestamp (nanosegundos)
     */
    var onAccelerometerData: ((x: Float, y: Float, z: Float, timestamp: Long) -> Unit)? = null

    /**
     * Indica si el sensor acelerómetro está disponible en el dispositivo.
     */
    val isAvailable: Boolean
        get() = accelerometer != null

    private var isListening = false

    /**
     * Comienza a escuchar datos del acelerómetro.
     * Usa SENSOR_DELAY_GAME para una buena frecuencia de muestreo (~50Hz).
     */
    fun startListening() {
        if (isListening || accelerometer == null) return
        sensorManager.registerListener(
            this,
            accelerometer,
            SensorManager.SENSOR_DELAY_GAME
        )
        isListening = true
    }

    /**
     * Detiene la escucha del acelerómetro para ahorrar batería.
     */
    fun stopListening() {
        if (!isListening) return
        sensorManager.unregisterListener(this)
        isListening = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            if (it.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                onAccelerometerData?.invoke(
                    it.values[0], // x
                    it.values[1], // y
                    it.values[2], // z
                    it.timestamp
                )
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No se necesita manejar cambios de precisión para esta implementación
    }
}
