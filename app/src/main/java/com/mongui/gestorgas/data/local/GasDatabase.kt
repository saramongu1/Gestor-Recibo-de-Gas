package com.mongui.gestorgas.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mongui.gestorgas.data.model.Habitante
import com.mongui.gestorgas.data.model.Recibo


@Database(entities = [Habitante::class, Recibo::class], version = 1, exportSchema = false)
abstract class GasDatabase : RoomDatabase() {

    abstract fun gasDao(): GasDao

    companion object {
        @Volatile
        private var INSTANCE: GasDatabase? = null

        fun getDatabase(context: Context): GasDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GasDatabase::class.java,
                    "gas_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}