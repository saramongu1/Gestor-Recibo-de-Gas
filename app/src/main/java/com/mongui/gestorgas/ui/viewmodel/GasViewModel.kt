package com.mongui.gestorgas.ui.viewmodel


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.mongui.gestorgas.data.local.GasDatabase
import com.mongui.gestorgas.data.model.Habitante
import com.mongui.gestorgas.data.model.Recibo
import com.mongui.gestorgas.data.repository.GasRepository
import com.mongui.gestorgas.worker.RecordatorioWorker
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class GasViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GasRepository
    private val workManager = WorkManager.getInstance(application)

    // Conexión directa a los flujos de la base de datos
    val habitantesTodos: StateFlow<List<Habitante>>
    val reciboActual: StateFlow<Recibo?>

    // MATEMÁTICA EN TIEMPO REAL: Calcula la cuota por persona dinámicamente
    val cuotaPorPersona: StateFlow<Double>

    init {
        val gasDao = GasDatabase.getDatabase(application).gasDao()
        repository = GasRepository(gasDao)

        habitantesTodos = repository.habitantesTodos
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        reciboActual = repository.reciboActual
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

        // Combinamos el recibo y los habitantes activos para calcular la división exacta automáticamente
        cuotaPorPersona = combine(repository.reciboActual, repository.habitantesActivos) { recibo, activos ->
            if (recibo != null && activos.isNotEmpty()) {
                recibo.montoTotal / activos.size
            } else {
                0.0
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    }

    // --- ACCIONES DE LOS HABITANTES ---
    fun agregarHabitante(nombre: String) = viewModelScope.launch {
        repository.insertarHabitante(Habitante(nombre = nombre))
    }

    fun cambiarEstadoPagoHabitante(habitante: Habitante, haPagado: Boolean) = viewModelScope.launch {
        repository.actualizarHabitante(habitante.copy(haPagado = haPagado))
    }

    fun cambiarActivacionHabitante(habitante: Habitante, activo: Boolean) = viewModelScope.launch {
        repository.actualizarHabitante(habitante.copy(activo = activo))
    }

    fun eliminarHabitante(habitante: Habitante) = viewModelScope.launch {
        repository.eliminarHabitante(habitante)
    }

    // --- ACCIONES DEL RECIBO ---
    fun registrarNuevoRecibo(monto: Double, fechaVencimiento: Long) = viewModelScope.launch {
        val nuevoRecibo = Recibo(montoTotal = monto, fechaVencimiento = fechaVencimiento)
        repository.guardarNuevoRecibo(nuevoRecibo)
        programarTresRecordatorios(fechaVencimiento)
    }

    fun registrarPagoFinalDelAdmin() = viewModelScope.launch {
        // Borrón y cuenta nueva físico en la DB
        repository.borrarReciboTerminado()
        // Apaga todas las notificaciones programadas
        workManager.cancelAllWorkByTag("alertas_gas")
    }

    // --- SISTEMA AUTOMÁTICO DE RECORDATORIOS ---
    private fun programarTresRecordatorios(fechaVencimientoMs: Long) {
        workManager.cancelAllWorkByTag("alertas_gas") // Limpiar alertas previas por seguridad

        val tiempoActualMs = System.currentTimeMillis()
        val unDiaMs = 24 * 60 * 60 * 1000L

        // 1. Alerta: El mero día del vencimiento
        crearAlertaDiferida(fechaVencimientoMs - tiempoActualMs, "Hoy vence el recibo")

        // 2. Alerta: 1 día antes
        val tiempo1DiaAntes = (fechaVencimientoMs - unDiaMs) - tiempoActualMs
        crearAlertaDiferida(tiempo1DiaAntes, "Mañana vence el recibo")

        // 3. Alerta: 2 días antes
        val tiempo2DiasAntes = (fechaVencimientoMs - (unDiaMs * 2)) - tiempoActualMs
        crearAlertaDiferida(tiempo2DiasAntes, "En 2 días vence el recibo")
    }

    private fun crearAlertaDiferida(retrasoMs: Long, etiquetaTipo: String) {
        if (retrasoMs > 0) { // Solo si la fecha no ha pasado ya
            val data = Data.Builder().putString("TIPO_ALERTA", etiquetaTipo).build()

            val solicitud = OneTimeWorkRequestBuilder<RecordatorioWorker>()
                .setInitialDelay(retrasoMs, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .addTag("alertas_gas")
                .build()

            workManager.enqueue(solicitud)
        }
    }
}