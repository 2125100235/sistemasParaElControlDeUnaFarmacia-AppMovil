package com.logimedtech.farmacia.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.logimedtech.farmacia.model.Empleado

@Entity(tableName = "empleados")
data class EmpleadoEntity(
    @PrimaryKey
    val id_empleado: Int = 0,
    val nombre: String = "",
    val apellido_paterno: String = "",
    val apellido_materno: String = "",
    val clave: String = "",
    val correo: String = "",
    val telefono: String = "",
    val rol: String = "Empleado",
    val estado: Int = 1,
    val foto: String? = "fotoDefectoEmpleado.png"
) {
    fun toDomain(): Empleado = Empleado(id_empleado, nombre, apellido_paterno, apellido_materno, clave, correo, telefono, rol, estado, foto)

    companion object {
        fun fromDomain(e: Empleado): EmpleadoEntity =
            EmpleadoEntity(e.id_empleado, e.nombre, e.apellido_paterno, e.apellido_materno, e.clave, e.correo, e.telefono, e.rol, e.estado, e.foto)
    }
}
