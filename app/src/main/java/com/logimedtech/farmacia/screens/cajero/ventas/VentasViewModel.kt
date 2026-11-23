package com.logimedtech.farmacia.screens.cajero.ventas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.logimedtech.farmacia.model.Producto
import com.logimedtech.farmacia.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VentasViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(VentasUiState())
    val uiState: StateFlow<VentasUiState> = _uiState.asStateFlow()

    init {
        cargarProductos()
    }

    fun cargarProductos(query: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val respuesta = RetrofitClient.api.obtenerProductos(buscar = query)
                if (respuesta.exito) {
                    _uiState.update { it.copy(listaProductos = respuesta.datos, cargando = false) }
                } else {
                    _uiState.update { it.copy(error = respuesta.mensaje, cargando = false) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al cargar productos: ${e.message}", cargando = false) }
            }
        }
    }

    fun enCambioTextoBusqueda(query: String) {
        _uiState.update { it.copy(textoBusqueda = query) }
        cargarProductos(query.ifBlank { null })
    }

    fun agregarAlCarrito(producto: Producto, cantidad: Int) {
        if (cantidad <= 0) return
        _uiState.update { state ->
            val carritoActual = state.carrito.toMutableList()
            val index = carritoActual.indexOfFirst { it.producto.codigo == producto.codigo }
            if (index >= 0) {
                val itemExistente = carritoActual[index]
                carritoActual[index] = itemExistente.copy(cantidad = itemExistente.cantidad + cantidad)
            } else {
                carritoActual.add(ItemCarrito(producto, cantidad))
            }
            state.copy(carrito = carritoActual)
        }
    }

    fun quitarDelCarrito(producto: Producto) {
        _uiState.update { state ->
            val carritoActual = state.carrito.filter { it.producto.codigo != producto.codigo }
            state.copy(carrito = carritoActual)
        }
    }

    fun realizarVenta(onSuccess: () -> Unit) {
        if (_uiState.value.carrito.isEmpty()) {
            _uiState.update { it.copy(error = "El carrito está vacío") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                kotlinx.coroutines.delay(1000)
                _uiState.update { it.copy(carrito = emptyList(), cargando = false, mensajeExito = "¡Venta realizada con éxito!") }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al realizar venta: ${e.message}", cargando = false) }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(error = null, mensajeExito = null) }
    }
}
