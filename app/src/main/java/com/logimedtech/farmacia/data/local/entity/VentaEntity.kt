package com.logimedtech.farmacia.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.logimedtech.farmacia.model.Venta
import java.time.LocalDate

@Entity(tableName = "ventas")
data class VentaEntity(
    @PrimaryKey
    val numero_nota: Int,
    val fecha: LocalDate,
    val metodo_pago: String,
    val total_pagar: Float,
    val codigo_cliente: Int,
    val id_empleado: Int
) {
    fun toDomain(): Venta = Venta(numero_nota, fecha, metodo_pago, total_pagar, codigo_cliente, id_empleado)

    companion object {
        fun fromDomain(v: Venta): VentaEntity =
            VentaEntity(v.numero_nota, v.fecha, v.metodo_pago, v.total_pagar, v.codigo_cliente, v.id_empleado)
    }
}
