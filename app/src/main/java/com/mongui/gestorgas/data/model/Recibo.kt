package com.mongui.gestorgas.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recibo_actual")
data class Recibo(
    @PrimaryKey val id: Int = 1,
    val montoTotal: Double,
    val fechaVencimiento: Long,
    val elAdminYaPagoElRecibo: Boolean = false
)