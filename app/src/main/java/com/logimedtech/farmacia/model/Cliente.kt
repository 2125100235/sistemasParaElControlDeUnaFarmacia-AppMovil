package com.logimedtech.farmacia.model

data class Cliente(
    val codigo: Int = 0,
    val nombre: String = "",
    val telefono: String = "",
    val rfc: String = "",
    val direccion: String = "",
    val estado: Int = 1
)

data class ClientesResponse(
    val exito: Boolean = false,
    val mensaje: String = "",
    val datos: List<Cliente> = emptyList()
)
