package com.logimedtech.farmacia.data.local.entity

import androidx.room.Entity
import com.logimedtech.farmacia.model.DetalleVenta

@Entity(tableName = "detalle_venta", primaryKeys = ["numero_nota", "codigo_producto"])
data class DetalleVentaEntity(
    val numero_nota: Int,
    val codigo_producto: Int,
    val cantidad_salida: Int,
    val precio_venta: Float,
    val subTotal: Float
) {
    fun toDomain(): DetalleVenta = DetalleVenta(numero_nota, codigo_producto, cantidad_salida, precio_venta, subTotal)

    companion object {
        fun fromDomain(d: DetalleVenta): DetalleVentaEntity =
            DetalleVentaEntity(d.numero_nota, d.codigo_producto, d.cantidad_salida, d.precio_venta, d.subTotal)
    }
}
