package com.logimedtech.farmacia.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.logimedtech.farmacia.model.Cliente

@Entity(tableName = "clientes")
data class ClienteEntity(
    @PrimaryKey
    val codigo: Int,
    val nombre: String,
    val telefono: String,
    val rfc: String,
    val direccion: String,
    val estado: Int
) {
    fun toDomain(): Cliente = Cliente(codigo, nombre, telefono, rfc, direccion, estado)

    companion object {
        fun fromDomain(cliente: Cliente): ClienteEntity =
            ClienteEntity(cliente.codigo, cliente.nombre, cliente.telefono, cliente.rfc, cliente.direccion, cliente.estado)
    }
}
