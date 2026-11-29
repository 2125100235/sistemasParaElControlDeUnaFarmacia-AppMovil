package com.logimedtech.farmacia.screens.clientes

import com.logimedtech.farmacia.model.Cliente

data class ClientesUiState(
    val listaClientes: List<Cliente> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val mensajeExito: String? = null,
    val textoBusqueda: String = "",
    val mostrarDialogoFormulario: Boolean = false,
    val clienteAEditar: Cliente? = null,
    val clienteAEliminar: Cliente? = null
)
