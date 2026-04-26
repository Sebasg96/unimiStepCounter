package com.example.uniminutostepcounter.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.uniminutostepcounter.data.StepDatabase
import com.example.uniminutostepcounter.data.StepRecord
import com.example.uniminutostepcounter.sensor.AccelerometerManager
import com.example.uniminutostepcounter.sensor.StepDetector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ViewModel que gestiona el estado del contador de pasos.
 * Coordina el sensor del acelerómetro, el algoritmo de detección de pasos,
 * y la persistencia de datos en Room.
 */
class StepCounterViewModel(application: Application) : AndroidViewModel(application) {

    // Base de datos
    private val database = StepDatabase.getDatabase(application)
    private val stepDao = database.stepDao()

    // Sensor y detector
    val accelerometerManager = AccelerometerManager(application)
    private val stepDetector = StepDetector()

    // Estado del conteo de pasos
    private val _stepCount = MutableStateFlow(0)
    val stepCount: StateFlow<Int> = _stepCount.asStateFlow()

    // Estado de tracking activo
    private val _isTracking = MutableStateFlow(false)
    val isTracking: StateFlow<Boolean> = _isTracking.asStateFlow()

    // Datos del acelerómetro en tiempo real
    private val _accelX = MutableStateFlow(0f)
    val accelX: StateFlow<Float> = _accelX.asStateFlow()

    private val _accelY = MutableStateFlow(0f)
    val accelY: StateFlow<Float> = _accelY.asStateFlow()

    private val _accelZ = MutableStateFlow(0f)
    val accelZ: StateFlow<Float> = _accelZ.asStateFlow()

    // Meta diaria de pasos
    val dailyGoal = 10_000

    // Historial de los últimos 7 días
    val historyRecords: StateFlow<List<StepRecord>> = stepDao.getLastNDaysRecords(7)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Todos los registros
    val allRecords: StateFlow<List<StepRecord>> = stepDao.getAllStepRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Formato de fecha para el registro diario
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // Contador para guardar periódicamente
    private var stepsSinceLastSave = 0
    private val SAVE_INTERVAL = 10 // Guardar cada 10 pasos

    init {
        // Cargar el conteo del día actual al iniciar
        loadTodaySteps()

        // Configurar callback del acelerómetro
        accelerometerManager.onAccelerometerData = { x, y, z, timestamp ->
            _accelX.value = x
            _accelY.value = y
            _accelZ.value = z

            if (_isTracking.value) {
                val stepDetected = stepDetector.processAccelerometerData(x, y, z, timestamp)
                if (stepDetected) {
                    _stepCount.value++
                    stepsSinceLastSave++

                    // Guardar periódicamente para no sobrecargar el DB
                    if (stepsSinceLastSave >= SAVE_INTERVAL) {
                        saveTodaySteps()
                        stepsSinceLastSave = 0
                    }
                }
            }
        }
    }

    /**
     * Carga los pasos del día actual desde la base de datos.
     */
    private fun loadTodaySteps() {
        viewModelScope.launch {
            val today = dateFormat.format(Date())
            val record = stepDao.getStepRecordByDate(today)
            if (record != null) {
                _stepCount.value = record.stepCount
            }
        }
    }

    /**
     * Guarda el conteo actual de pasos para el día de hoy.
     */
    fun saveTodaySteps() {
        viewModelScope.launch {
            val today = dateFormat.format(Date())
            val existingRecord = stepDao.getStepRecordByDate(today)
            if (existingRecord != null) {
                stepDao.upsert(existingRecord.copy(stepCount = _stepCount.value))
            } else {
                stepDao.upsert(StepRecord(date = today, stepCount = _stepCount.value))
            }
        }
    }

    /**
     * Inicia o detiene el tracking de pasos.
     */
    fun toggleTracking() {
        if (_isTracking.value) {
            stopTracking()
        } else {
            startTracking()
        }
    }

    /**
     * Inicia el tracking de pasos.
     */
    fun startTracking() {
        _isTracking.value = true
        accelerometerManager.startListening()
    }

    /**
     * Detiene el tracking y guarda los pasos.
     */
    fun stopTracking() {
        _isTracking.value = false
        accelerometerManager.stopListening()
        saveTodaySteps()
    }

    /**
     * Reinicia el conteo de pasos del día.
     */
    fun resetSteps() {
        _stepCount.value = 0
        stepDetector.reset()
        saveTodaySteps()
    }

    override fun onCleared() {
        super.onCleared()
        accelerometerManager.stopListening()
        saveTodaySteps()
    }
}
