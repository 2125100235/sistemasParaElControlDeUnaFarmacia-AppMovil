package com.logimedtech.farmacia.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.logimedtech.farmacia.model.Proveedor

@Entity(tableName = "proveedores")
data class ProveedorEntity(
    @PrimaryKey
    val id_proveedor: Int,
    val nombre: String,
    val telefono: String,
    val correo: String,
    val direccion: String,
    val estado: Int
) {
    fun toDomain(): Proveedor = Proveedor(id_proveedor, nombre, telefono, correo, direccion, estado)

    companion object {
        fun fromDomain(p: Proveedor): ProveedorEntity =
            ProveedorEntity(p.id_proveedor, p.nombre, p.telefono, p.correo, p.direccion, p.estado)
    }
}
