package com.logimedtech.farmacia.screens.cajero.ventas

import com.logimedtech.farmacia.model.Cliente
import com.logimedtech.farmacia.model.Producto

data class ItemCarrito(
    val producto: Producto,
    val cantidad: Int
) {
    val subtotal: Double
        get() = producto.precioVenta * cantidad
}

data class VentasUiState(
    val listaProductos: List<Producto> = emptyList(),
    val listaClientes: List<Cliente> = emptyList(),
    val clienteSeleccionado: Cliente? = null,
    val carrito: List<ItemCarrito> = emptyList(),
    val textoBusqueda: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val mensajeExito: String? = null
) {
    val subtotalGeneral: Double
        get() = carrito.sumOf { it.subtotal }

    val ivaGeneral: Double
        get() = subtotalGeneral * 0.16

    val totalGeneral: Double
        get() = subtotalGeneral + ivaGeneral
}
