package com.logimedtech.farmacia.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.logimedtech.farmacia.model.Empleado

data class EmpleadoDto(
    @SerializedName("id_empleado") val idEmpleado: Int = 0,
    @SerializedName("nombre") val nombre: String = "",
    @SerializedName("apellido_paterno") val apellidoPaterno: String = "",
    @SerializedName("apellido_materno") val apellidoMaterno: String = "",
    @SerializedName("clave") val clave: String = "",
    @SerializedName("correo") val correo: String = "",
    @SerializedName("telefono") val telefono: String = "",
    @SerializedName("rol") val rol: String = "Empleado",
    @SerializedName("estado") val estado: Int = 1,
    @SerializedName("foto") val foto: String? = "fotoDefectoEmpleado.png"
) {
    fun toDomain(): Empleado = Empleado(idEmpleado, nombre, apellidoPaterno, apellidoMaterno, clave, correo, telefono, rol, estado, foto)
}
