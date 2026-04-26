package com.example.uniminutostepcounter.sensor

import kotlin.math.sqrt

/**
 * Algoritmo de detección de pasos basado en datos del acelerómetro.
 *
 * Funciona detectando picos en la magnitud del vector de aceleración:
 * 1. Calcula la magnitud: √(x² + y² + z²)
 * 2. Aplica un filtro de paso bajo para suavizar la señal
 * 3. Detecta cruces por umbral (cuando la magnitud supera un threshold después de estar debajo)
 * 4. Aplica un intervalo mínimo entre pasos para evitar falsos positivos
 */
class StepDetector {

    companion object {
        // Umbral de magnitud para detectar un paso (en m/s²)
        // La gravedad es ~9.81, así que buscamos picos por encima de este valor
        private const val STEP_THRESHOLD = 11.0f

        // Intervalo mínimo entre pasos en nanosegundos (250ms)
        private const val MIN_STEP_INTERVAL_NS = 250_000_000L

        // Factor del filtro de paso bajo (0-1, más bajo = más suavizado)
        private const val LOW_PASS_ALPHA = 0.2f
    }

    private var filteredMagnitude = 0f
    private var lastStepTimestamp = 0L
    private var wasAboveThreshold = false
    private var isInitialized = false

    /**
     * Procesa una nueva lectura del acelerómetro.
     *
     * @param x Aceleración en el eje X (m/s²)
     * @param y Aceleración en el eje Y (m/s²)
     * @param z Aceleración en el eje Z (m/s²)
     * @param timestamp Timestamp de la lectura en nanosegundos
     * @return true si se detectó un paso, false en caso contrario
     */
    fun processAccelerometerData(x: Float, y: Float, z: Float, timestamp: Long): Boolean {
        // Calcular la magnitud del vector de aceleración
        val magnitude = sqrt(x * x + y * y + z * z)

        // Aplicar filtro de paso bajo para suavizar la señal
        if (!isInitialized) {
            filteredMagnitude = magnitude
            isInitialized = true
            return false
        }
        filteredMagnitude = LOW_PASS_ALPHA * magnitude + (1 - LOW_PASS_ALPHA) * filteredMagnitude

        // Detectar cruce por umbral (de abajo hacia arriba)
        val isAboveThreshold = filteredMagnitude > STEP_THRESHOLD

        if (isAboveThreshold && !wasAboveThreshold) {
            // La señal acaba de cruzar el umbral hacia arriba
            val timeSinceLastStep = timestamp - lastStepTimestamp

            if (timeSinceLastStep > MIN_STEP_INTERVAL_NS) {
                lastStepTimestamp = timestamp
                wasAboveThreshold = true
                return true // ¡Paso detectado!
            }
        }

        wasAboveThreshold = isAboveThreshold
        return false
    }

    /**
     * Reinicia el detector a su estado inicial.
     */
    fun reset() {
        filteredMagnitude = 0f
        lastStepTimestamp = 0L
        wasAboveThreshold = false
        isInitialized = false
    }
}
