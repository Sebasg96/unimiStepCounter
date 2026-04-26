package com.example.uniminutostepcounter.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad de Room que representa el registro de pasos de un día.
 * El campo 'date' tiene un índice único para garantizar un solo registro por día.
 */
@Entity(
    tableName = "step_records",
    indices = [Index(value = ["date"], unique = true)]
)
data class StepRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // Formato "yyyy-MM-dd"
    val stepCount: Int = 0
)
