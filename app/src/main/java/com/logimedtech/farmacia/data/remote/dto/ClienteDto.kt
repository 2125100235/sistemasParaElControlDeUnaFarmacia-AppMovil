package com.logimedtech.farmacia.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.logimedtech.farmacia.model.Cliente

data class ClienteDto(
    @SerializedName("codigo") val codigo: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("telefono") val telefono: String,
    @SerializedName("rfc") val rfc: String,
    @SerializedName("direccion") val direccion: String,
    @SerializedName("estado") val estado: Int
) {
    fun toDomain(): Cliente = Cliente(codigo, nombre, telefono, rfc, direccion, estado)
}
