package com.logimedtech.farmacia.screens.cajero.ventas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.logimedtech.farmacia.model.Cliente
import com.logimedtech.farmacia.model.Producto
import com.logimedtech.farmacia.ui.theme.FarmaciaTheme

@Composable
fun VentasRoute(viewModel: VentasViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    VentasScreen(
        uiState = uiState,
        onBusquedaChange = viewModel::enCambioTextoBusqueda,
        onAgregarAlCarrito = viewModel::agregarAlCarrito,
        onSeleccionarCliente = viewModel::seleccionarCliente,
        onRealizarVenta = { viewModel.realizarVenta {} }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VentasScreen(
    uiState: VentasUiState,
    onBusquedaChange: (String) -> Unit,
    onAgregarAlCarrito: (Producto, Int) -> Unit,
    onSeleccionarCliente: (Cliente?) -> Unit,
    onRealizarVenta: () -> Unit
) {
    var productoSeleccionado by remember { mutableStateOf<Producto?>(null) }
    var cantidadTexto by remember { mutableStateOf("1") }
    var mostrarDialogoCantidad by remember { mutableStateOf(false) }
    var clienteDropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Punto de Venta (Cajero)") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Selector de Cliente
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { clienteDropdownExpanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = uiState.clienteSeleccionado?.let { "Cliente: ${it.nombre} (${it.rfc})" } ?: "Seleccionar Cliente (Obligatorio)")
                }
                DropdownMenu(
                    expanded = clienteDropdownExpanded,
                    onDismissRequest = { clienteDropdownExpanded = false }
                ) {
                    if (uiState.listaClientes.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No hay clientes registrados") },
                            onClick = {}
                        )
                    } else {
                        uiState.listaClientes.forEach { cliente ->
                            DropdownMenuItem(
                                text = { Text("${cliente.nombre} - ${cliente.rfc}") },
                                onClick = {
                                    onSeleccionarCliente(cliente)
                                    clienteDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = uiState.textoBusqueda,
                onValueChange = onBusquedaChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar producto para vender...") },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(text = "Productos Disponibles", style = FarmaciaTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.cargando) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.listaProductos) { producto ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = FarmaciaTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = producto.nombre, style = FarmaciaTheme.typography.bodyLarge)
                                    Text(text = "Precio: $${producto.precioVenta} | Stock: ${producto.existencia}", style = FarmaciaTheme.typography.bodySmall)
                                }
                                Button(onClick = {
                                    productoSeleccionado = producto
                                    cantidadTexto = "1"
                                    mostrarDialogoCantidad = true
                                }) {
                                    Icon(Icons.Default.AddShoppingCart, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Añadir")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.error != null) {
                Text(text = uiState.error, color = FarmaciaTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (uiState.mensajeExito != null) {
                Text(text = uiState.mensajeExito, color = FarmaciaTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = FarmaciaTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Resumen de Venta", style = FarmaciaTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Artículos en carrito: ${uiState.carrito.sumOf { it.cantidad }}")
                    Text(text = "Subtotal: $${String.format("%.2f", uiState.subtotalGeneral)}")
                    Text(text = "IVA (16%): $${String.format("%.2f", uiState.ivaGeneral)}")
                    Text(text = "Total: $${String.format("%.2f", uiState.totalGeneral)}", style = FarmaciaTheme.typography.titleLarge, color = FarmaciaTheme.colorScheme.primary)

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onRealizarVenta,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = uiState.carrito.isNotEmpty() && uiState.clienteSeleccionado != null
                    ) {
                        Text("Completar Venta")
                    }
                }
            }
        }
    }

    if (mostrarDialogoCantidad && productoSeleccionado != null) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoCantidad = false },
            title = { Text("Cantidad para ${productoSeleccionado?.nombre}") },
            text = {
                OutlinedTextField(
                    value = cantidadTexto,
                    onValueChange = { cantidadTexto = it },
                    label = { Text("Cantidad") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val cant = cantidadTexto.toIntOrNull() ?: 1
                    productoSeleccionado?.let { onAgregarAlCarrito(it, cant) }
                    mostrarDialogoCantidad = false
                }) {
                    Text("Agregar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoCantidad = false }) { Text("Cancelar") }
            }
        )
    }
}
