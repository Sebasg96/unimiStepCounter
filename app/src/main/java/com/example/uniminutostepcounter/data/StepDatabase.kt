package com.example.uniminutostepcounter.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base de datos Room para almacenar los registros de pasos.
 * Utiliza el patrón Singleton para evitar múltiples instancias.
 */
@Database(entities = [StepRecord::class], version = 1, exportSchema = false)
abstract class StepDatabase : RoomDatabase() {

    abstract fun stepDao(): StepDao

    companion object {
        @Volatile
        private var INSTANCE: StepDatabase? = null

        fun getDatabase(context: Context): StepDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StepDatabase::class.java,
                    "step_counter_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
