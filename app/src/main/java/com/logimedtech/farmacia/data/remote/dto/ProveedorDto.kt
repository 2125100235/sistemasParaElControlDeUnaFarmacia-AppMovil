package com.logimedtech.farmacia.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.logimedtech.farmacia.model.Proveedor

data class ProveedorDto(
    @SerializedName("id_proveedor") val idProveedor: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("telefono") val telefono: String,
    @SerializedName("correo") val correo: String,
    @SerializedName("direccion") val direccion: String,
    @SerializedName("estado") val estado: Int
) {
    fun toDomain(): Proveedor = Proveedor(idProveedor, nombre, telefono, correo, direccion, estado)
}
