package com.mongui.gestorgas.data.repository

import com.mongui.gestorgas.data.local.GasDao
import com.mongui.gestorgas.data.model.Habitante
import com.mongui.gestorgas.data.model.Recibo
import kotlinx.coroutines.flow.Flow

class GasRepository(private val gasDao: GasDao) {

    val habitantesTodos: Flow<List<Habitante>> = gasDao.obtenerTodosLosHabitantes()
    val habitantesActivos: Flow<List<Habitante>> = gasDao.obtenerHabitantesActivos()
    val reciboActual: Flow<Recibo?> = gasDao.obtenerReciboActual()

    suspend fun insertarHabitante(habitante: Habitante) {
        gasDao.insertarHabitante(habitante)
    }

    suspend fun actualizarHabitante(habitante: Habitante) {
        gasDao.actualizarHabitante(habitante)
    }

    suspend fun eliminarHabitante(habitante: Habitante) {
        gasDao.eliminarHabitante(habitante)
    }

    suspend fun guardarNuevoRecibo(recibo: Recibo) {
        // Cuando llega un recibo nuevo, nos aseguramos de poner a todos en "Pendiente" (false)
        gasDao.reiniciarPagosDeHabitantes()
        gasDao.guardarRecibo(recibo)
    }

    suspend fun borrarReciboTerminado() {
        // Borrón y cuenta nueva: eliminamos el recibo de la base de datos
        gasDao.eliminarReciboActual()
        gasDao.reiniciarPagosDeHabitantes()
    }
}