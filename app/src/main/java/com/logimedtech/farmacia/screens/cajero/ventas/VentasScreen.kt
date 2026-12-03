package com.logimedtech.farmacia.screens.cajero.ventas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.logimedtech.farmacia.model.Cliente
import com.logimedtech.farmacia.model.Producto
import com.logimedtech.farmacia.network.ApiConstants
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Selector de Cliente
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { clienteDropdownExpanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.clienteSeleccionado?.let { "Cliente: ${it.nombre} (${it.rfc})" } ?: "Seleccionar Cliente (Obligatorio)",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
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

            OutlinedTextField(
                value = uiState.textoBusqueda,
                onValueChange = onBusquedaChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar producto para vender...") },
                singleLine = true
            )

            Text(text = "Productos Disponibles", style = FarmaciaTheme.typography.titleMedium)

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
                            colors = CardDefaults.cardColors(containerColor = FarmaciaTheme.colorScheme.primaryContainer)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val imageUrl = "${ApiConstants.ASSETS_URL}${producto.imagen}"
                                AsyncImage(
                                    model = imageUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = producto.nombre,
                                        style = FarmaciaTheme.typography.bodyLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Precio: $${producto.precioVenta} | Stock: ${producto.existencia}",
                                        style = FarmaciaTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Button(
                                    onClick = {
                                        productoSeleccionado = producto
                                        cantidadTexto = "1"
                                        mostrarDialogoCantidad = true
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Añadir")
                                }
                            }
                        }
                    }
                }
            }

            if (uiState.error != null) {
                Text(text = uiState.error, color = FarmaciaTheme.colorScheme.primary)
            }

            if (uiState.mensajeExito != null) {
                Text(text = uiState.mensajeExito, color = FarmaciaTheme.colorScheme.primary)
            }

            // Resumen de Venta Card compacto
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = FarmaciaTheme.colorScheme.tertiaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "Resumen de Venta", style = FarmaciaTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Artículos: ${uiState.carrito.sumOf { it.cantidad }}")
                        Text(text = "Subtotal: $${String.format("%.2f", uiState.subtotalGeneral)}")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "IVA (16%): $${String.format("%.2f", uiState.ivaGeneral)}")
                        Text(
                            text = "Total: $${String.format("%.2f", uiState.totalGeneral)}",
                            style = FarmaciaTheme.typography.titleMedium,
                            color = FarmaciaTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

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
