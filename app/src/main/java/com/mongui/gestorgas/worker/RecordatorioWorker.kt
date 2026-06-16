package com.mongui.gestorgas.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class RecordatorioWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val tipoRecordatorio = inputData.getString("TIPO_ALERTA") ?: "Recordatorio"

        mostrarNotificación(
            titulo = "⚠️ ¡Recibo de Gas próximo a vencer!",
            contenido = "Falta poco para la fecha límite ($tipoRecordatorio). Revisa quién falta por pagar."
        )

        return Result.success()
    }

    private fun mostrarNotificación(titulo: String, contenido: String) {
        val channelId = "canal_recibo_gas"
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Alertas de Recibo", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setContentTitle(titulo)
            .setContentText(contenido)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // Icono temporal del sistema
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}