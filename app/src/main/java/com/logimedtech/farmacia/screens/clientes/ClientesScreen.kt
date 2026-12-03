package com.logimedtech.farmacia.screens.clientes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.logimedtech.farmacia.model.Cliente
import com.logimedtech.farmacia.ui.theme.FarmaciaTheme

@Composable
fun ClientesRoute(viewModel: ClientesViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ClientesScreen(
        uiState = uiState,
        onBusquedaChange = viewModel::enCambioTextoBusqueda,
        onAgregarClick = viewModel::abrirFormularioCrear,
        onEditarClick = viewModel::abrirFormularioEditar,
        onEliminarClick = viewModel::confirmarEliminar,
        onGuardarCliente = viewModel::guardarCliente,
        onCerrarFormulario = viewModel::cerrarFormulario,
        onConfirmarEliminar = viewModel::ejecutarEliminacion,
        onCancelarEliminar = viewModel::cancelarEliminar
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientesScreen(
    uiState: ClientesUiState,
    onBusquedaChange: (String) -> Unit,
    onAgregarClick: () -> Unit,
    onEditarClick: (Cliente) -> Unit,
    onEliminarClick: (Cliente) -> Unit,
    onGuardarCliente: (String, String, String, String) -> Unit,
    onCerrarFormulario: () -> Unit,
    onConfirmarEliminar: () -> Unit,
    onCancelarEliminar: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Gestión de Clientes") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAgregarClick) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Cliente")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = uiState.textoBusqueda,
                onValueChange = onBusquedaChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar cliente por nombre o RFC...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.cargando) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.error != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = uiState.error, color = FarmaciaTheme.colorScheme.primary)
                }
            } else if (uiState.listaClientes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay clientes registrados.")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.listaClientes, key = { it.codigo }) { cliente ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = FarmaciaTheme.colorScheme.primaryContainer)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = cliente.nombre, style = FarmaciaTheme.typography.titleMedium)
                                    Text(text = "Tel: ${cliente.telefono} | RFC: ${cliente.rfc}", style = FarmaciaTheme.typography.bodySmall)
                                    Text(text = cliente.direccion, style = FarmaciaTheme.typography.labelSmall)
                                }
                                IconButton(onClick = { onEditarClick(cliente) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                                }
                                IconButton(onClick = { onEliminarClick(cliente) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = FarmaciaTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.mostrarDialogoFormulario) {
        FormularioClienteDialog(
            cliente = uiState.clienteAEditar,
            onDismiss = onCerrarFormulario,
            onGuardar = onGuardarCliente
        )
    }

    if (uiState.clienteAEliminar != null) {
        AlertDialog(
            onDismissRequest = onCancelarEliminar,
            title = { Text("Eliminar Cliente") },
            text = { Text("¿Deseas eliminar a '${uiState.clienteAEliminar.nombre}'?") },
            confirmButton = {
                TextButton(onClick = onConfirmarEliminar) { Text("Eliminar", color = FarmaciaTheme.colorScheme.primary) }
            },
            dismissButton = {
                TextButton(onClick = onCancelarEliminar) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun FormularioClienteDialog(
    cliente: Cliente?,
    onDismiss: () -> Unit,
    onGuardar: (String, String, String, String) -> Unit
) {
    var nombre by remember { mutableStateOf(cliente?.nombre ?: "") }
    var telefono by remember { mutableStateOf(cliente?.telefono ?: "") }
    var rfc by remember { mutableStateOf(cliente?.rfc ?: "") }
    var direccion by remember { mutableStateOf(cliente?.direccion ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (cliente == null) "Nuevo Cliente" else "Editar Cliente") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre *") }, singleLine = true)
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) telefono = it },
                    label = { Text("Teléfono (máx 10 dígitos) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = rfc,
                    onValueChange = { if (it.length <= 13) rfc = it.uppercase() },
                    label = { Text("RFC (12-13 caracteres) *") },
                    singleLine = true
                )
                OutlinedTextField(value = direccion, onValueChange = { direccion = it }, label = { Text("Dirección *") }, singleLine = true)

                if (errorMessage != null) {
                    Text(text = errorMessage!!, color = FarmaciaTheme.colorScheme.primary, style = FarmaciaTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (nombre.isBlank() || telefono.isBlank() || rfc.isBlank() || direccion.isBlank()) {
                    errorMessage = "Por favor completa todos los campos obligatorios (*)."
                } else if (telefono.length > 10 || !telefono.all { it.isDigit() }) {
                    errorMessage = "El teléfono no debe ser mayor a 10 dígitos numéricos."
                } else if (rfc.length !in 12..13) {
                    errorMessage = "El RFC debe tener entre 12 y 13 caracteres."
                } else {
                    errorMessage = null
                    onGuardar(nombre, telefono, rfc, direccion)
                }
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
