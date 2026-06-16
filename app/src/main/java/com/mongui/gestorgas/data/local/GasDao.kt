package com.mongui.gestorgas.data.local

import androidx.room.Dao
import androidx.room.*
import com.mongui.gestorgas.data.model.Habitante
import com.mongui.gestorgas.data.model.Recibo
import kotlinx.coroutines.flow.Flow

@Dao
interface GasDao {

    // --- LÓGICA DE HABITANTES ---
    @Query("SELECT * FROM habitantes")
    fun obtenerTodosLosHabitantes(): Flow<List<Habitante>>

    @Query("SELECT * FROM habitantes WHERE activo = 1")
    fun obtenerHabitantesActivos(): Flow<List<Habitante>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarHabitante(habitante: Habitante)

    @Update
    suspend fun actualizarHabitante(habitante: Habitante)

    @Delete
    suspend fun eliminarHabitante(habitante: Habitante)

    @Query("UPDATE habitantes SET haPagado = 0")
    suspend fun reiniciarPagosDeHabitantes()


    // --- LÓGICA DEL RECIBO ÚNICO ---
    @Query("SELECT * FROM recibo_actual WHERE id = 1")
    fun obtenerReciboActual(): Flow<Recibo?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarRecibo(recibo: Recibo)

    @Query("DELETE FROM recibo_actual WHERE id = 1")
    suspend fun eliminarReciboActual()
}