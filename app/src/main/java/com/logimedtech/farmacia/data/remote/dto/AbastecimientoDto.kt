package com.logimedtech.farmacia.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.logimedtech.farmacia.model.Abastecimiento
import java.time.LocalDate

data class AbastecimientoDto(
    @SerializedName("id_abastecimiento") val idAbastecimiento: Int,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("cantidad_ingresada") val cantidadIngresada: Int,
    @SerializedName("codigo_producto") val codigoProducto: Int,
    @SerializedName("id_empleado") val idEmpleado: Int,
    @SerializedName("id_proveedor") val idProveedor: Int
) {
    fun toDomain(): Abastecimiento {
        return Abastecimiento(
            id_abastecimiento = idAbastecimiento,
            fecha = try { LocalDate.parse(fecha) } catch (e: Exception) { LocalDate.now() },
            cantidad_ingresada = cantidadIngresada,
            codigo_producto = codigoProducto,
            id_empleado = idEmpleado,
            id_proveedor = idProveedor
        )
    }
}
