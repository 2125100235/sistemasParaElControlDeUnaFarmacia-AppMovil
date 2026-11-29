package com.logimedtech.farmacia.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.logimedtech.farmacia.model.Totales

@Entity(tableName = "totales")
data class TotalesEntity(
    @PrimaryKey
    val id: Int = 1,
    val total_dia: Float,
    val total_semana: Float,
    val total_mes: Float
) {
    fun toDomain(): Totales = Totales(total_dia, total_semana, total_mes)

    companion object {
        fun fromDomain(t: Totales): TotalesEntity =
            TotalesEntity(1, t.total_dia, t.total_semana, t.total_mes)
    }
}
