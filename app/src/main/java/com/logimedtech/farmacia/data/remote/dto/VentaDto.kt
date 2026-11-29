package com.logimedtech.farmacia.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.logimedtech.farmacia.model.Venta
import java.time.LocalDate

data class VentaDto(
    @SerializedName("numero_nota") val numeroNota: Int,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("metodo_pago") val metodoPago: String,
    @SerializedName("total_pagar") val totalPagar: Float,
    @SerializedName("codigo_cliente") val codigoCliente: Int,
    @SerializedName("id_empleado") val idEmpleado: Int
) {
    fun toDomain(): Venta = Venta(
        numero_nota = numeroNota,
        fecha = try { LocalDate.parse(fecha) } catch (e: Exception) { LocalDate.now() },
        metodo_pago = metodoPago,
        total_pagar = totalPagar,
        codigo_cliente = codigoCliente,
        id_empleado = idEmpleado
    )
}
