package com.logimedtech.farmacia.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.logimedtech.farmacia.model.Producto

data class ProductoDto(
    @SerializedName("codigo") val codigo: Int = 0,
    @SerializedName("nombre") val nombre: String = "",
    @SerializedName("tipo_medicamento") val tipoMedicamento: String = "OTC / Libre Venta",
    @SerializedName("laboratorio") val laboratorio: String = "",
    @SerializedName("lote") val lote: String = "",
    @SerializedName("fecha_caducidad") val fechaCaducidad: String = "",
    @SerializedName("existencia") val existencia: Int = 0,
    @SerializedName("precio_venta") val precioVenta: Double = 0.0,
    @SerializedName("id_proveedor") val idProveedor: Int? = null,
    @SerializedName("imagen") val imagen: String = "placeholderFotoUsuario.png",
    @SerializedName("foto") val foto: String? = null
) {
    fun toDomain(): Producto = Producto(codigo, nombre, tipoMedicamento, laboratorio, lote, fechaCaducidad, existencia, precioVenta, idProveedor, imagen, foto)
}
