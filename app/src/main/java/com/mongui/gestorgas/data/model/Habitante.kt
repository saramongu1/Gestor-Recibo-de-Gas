package com.mongui.gestorgas.data.model
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habitantes")
data class Habitante(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val activo: Boolean = true,
    val haPagado: Boolean = false
)