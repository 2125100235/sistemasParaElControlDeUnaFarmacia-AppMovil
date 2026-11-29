package com.logimedtech.farmacia.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.logimedtech.farmacia.model.DetalleVenta

data class DetalleVentaDto(
    @SerializedName("numero_nota") val numeroNota: Int,
    @SerializedName("codigo_producto") val codigoProducto: Int,
    @SerializedName("cantidad_salida") val cantidadSalida: Int,
    @SerializedName("precio_venta") val precioVenta: Float,
    @SerializedName("subTotal") val subTotal: Float
) {
    fun toDomain(): DetalleVenta = DetalleVenta(numeroNota, codigoProducto, cantidadSalida, precioVenta, subTotal)
}
