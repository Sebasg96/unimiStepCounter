package com.example.uniminutostepcounter.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * DAO para acceder a los registros de pasos en la base de datos.
 */
@Dao
interface StepDao {

    /**
     * Inserta o actualiza un registro de pasos.
     * Si ya existe un registro con el mismo id, lo actualiza.
     */
    @Upsert
    suspend fun upsert(record: StepRecord)

    /**
     * Obtiene el registro de pasos para una fecha específica.
     */
    @Query("SELECT * FROM step_records WHERE date = :date LIMIT 1")
    suspend fun getStepRecordByDate(date: String): StepRecord?

    /**
     * Obtiene el registro de pasos para una fecha específica como Flow (observación reactiva).
     */
    @Query("SELECT * FROM step_records WHERE date = :date LIMIT 1")
    fun observeStepRecordByDate(date: String): Flow<StepRecord?>

    /**
     * Obtiene todos los registros de pasos ordenados por fecha descendente.
     */
    @Query("SELECT * FROM step_records ORDER BY date DESC")
    fun getAllStepRecords(): Flow<List<StepRecord>>

    /**
     * Obtiene los últimos N registros de pasos ordenados por fecha ascendente (para gráficos).
     */
    @Query("SELECT * FROM (SELECT * FROM step_records ORDER BY date DESC LIMIT :days) ORDER BY date ASC")
    fun getLastNDaysRecords(days: Int): Flow<List<StepRecord>>
}
