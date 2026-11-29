package com.logimedtech.farmacia.screens.clientes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.logimedtech.farmacia.model.Cliente
import com.logimedtech.farmacia.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClientesViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ClientesUiState())
    val uiState: StateFlow<ClientesUiState> = _uiState.asStateFlow()

    init {
        cargarClientes()
    }

    fun cargarClientes(query: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val respuesta = RetrofitClient.api.obtenerClientes(buscar = query)
                if (respuesta.exito) {
                    _uiState.update { it.copy(listaClientes = respuesta.datos, cargando = false) }
                } else {
                    _uiState.update { it.copy(error = respuesta.mensaje, cargando = false) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al conectar: ${e.message}", cargando = false) }
            }
        }
    }

    fun enCambioTextoBusqueda(query: String) {
        _uiState.update { it.copy(textoBusqueda = query) }
        cargarClientes(query.ifBlank { null })
    }

    fun abrirFormularioCrear() {
        _uiState.update { it.copy(mostrarDialogoFormulario = true, clienteAEditar = null) }
    }

    fun abrirFormularioEditar(cliente: Cliente) {
        _uiState.update { it.copy(mostrarDialogoFormulario = true, clienteAEditar = cliente) }
    }

    fun cerrarFormulario() {
        _uiState.update { it.copy(mostrarDialogoFormulario = false, clienteAEditar = null) }
    }

    fun confirmarEliminar(cliente: Cliente) {
        _uiState.update { it.copy(clienteAEliminar = cliente) }
    }

    fun cancelarEliminar() {
        _uiState.update { it.copy(clienteAEliminar = null) }
    }

    fun guardarCliente(nombre: String, telefono: String, rfc: String, direccion: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                val clienteActual = _uiState.value.clienteAEditar
                val respuesta = if (clienteActual == null) {
                    RetrofitClient.api.crearCliente(nombre, telefono, rfc, direccion)
                } else {
                    RetrofitClient.api.actualizarCliente(clienteActual.codigo, nombre, telefono, rfc, direccion)
                }

                if (respuesta.exito) {
                    cerrarFormulario()
                    cargarClientes(_uiState.value.textoBusqueda.ifBlank { null })
                } else {
                    _uiState.update { it.copy(error = respuesta.mensaje, cargando = false) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al guardar: ${e.message}", cargando = false) }
            }
        }
    }

    fun ejecutarEliminacion() {
        val cliente = _uiState.value.clienteAEliminar ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                val respuesta = RetrofitClient.api.eliminarCliente(cliente.codigo)
                if (respuesta.exito) {
                    cancelarEliminar()
                    cargarClientes(_uiState.value.textoBusqueda.ifBlank { null })
                } else {
                    _uiState.update { it.copy(error = respuesta.mensaje, cargando = false) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al eliminar: ${e.message}", cargando = false) }
            }
        }
    }
}
