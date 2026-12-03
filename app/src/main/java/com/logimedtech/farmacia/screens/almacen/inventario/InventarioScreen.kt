package com.logimedtech.farmacia.screens.almacen.inventario

import android.app.DatePickerDialog
import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.logimedtech.farmacia.model.Producto
import com.logimedtech.farmacia.network.ApiConstants
import com.logimedtech.farmacia.ui.theme.FarmaciaTheme
import java.util.Calendar

fun uriToBase64(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bytes = inputStream?.readBytes()
        inputStream?.close()
        if (bytes != null) Base64.encodeToString(bytes, Base64.DEFAULT) else null
    } catch (e: Exception) {
        null
    }
}

@Composable
fun InventarioRoute(
    isReadOnly: Boolean = false,
    viewModel: InventarioViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    InventarioScreen(
        uiState = uiState,
        isReadOnly = isReadOnly,
        onBusquedaChange = viewModel::enCambioTextoBusqueda,
        onAgregarClick = viewModel::abrirFormularioCrear,
        onEditarClick = viewModel::abrirFormularioEditar,
        onEliminarClick = viewModel::confirmarEliminar,
        onGuardarProducto = { nombre, tipo, lab, lote, cad, stock, precio, foto ->
            viewModel.guardarProducto(nombre, tipo, lab, lote, cad, stock, precio, foto)
        },
        onCerrarFormulario = viewModel::cerrarFormulario,
        onConfirmarEliminar = viewModel::ejecutarEliminacion,
        onCancelarEliminar = viewModel::cancelarEliminar
    )
}

@Composable
fun InventarioScreen(
    uiState: InventarioUiState,
    isReadOnly: Boolean = false,
    onBusquedaChange: (String) -> Unit,
    onAgregarClick: () -> Unit,
    onEditarClick: (Producto) -> Unit,
    onEliminarClick: (Producto) -> Unit,
    onGuardarProducto: (String, String, String, String, String, Int, Double, String?) -> Unit,
    onCerrarFormulario: () -> Unit,
    onConfirmarEliminar: () -> Unit,
    onCancelarEliminar: () -> Unit
) {
    Scaffold(
        floatingActionButton = {
            if (!isReadOnly) {
                FloatingActionButton(
                    onClick = onAgregarClick,
                    containerColor = FarmaciaTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar Producto")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(text = "Inventario de Productos", style = FarmaciaTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = uiState.textoBusqueda,
                onValueChange = onBusquedaChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar por nombre o código...") },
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
                    Text(
                        text = uiState.error,
                        style = FarmaciaTheme.typography.bodyMedium,
                        color = FarmaciaTheme.colorScheme.primary
                    )
                }
            } else if (uiState.listaProductos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay productos registrados.", style = FarmaciaTheme.typography.bodyMedium)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.listaProductos, key = { it.codigo }) { producto ->
                        ProductoItemCard(
                            producto = producto,
                            isReadOnly = isReadOnly,
                            onEditar = { onEditarClick(producto) },
                            onEliminar = { onEliminarClick(producto) }
                        )
                    }
                }
            }
        }
    }

    if (uiState.mostrarDialogoFormulario && !isReadOnly) {
        FormularioProductoDialog(
            producto = uiState.productoAEditar,
            onDismiss = onCerrarFormulario,
            onGuardar = onGuardarProducto
        )
    }

    if (uiState.productoAEliminar != null && !isReadOnly) {
        AlertDialog(
            onDismissRequest = onCancelarEliminar,
            title = { Text("Eliminar Producto") },
            text = { Text("¿Deseas eliminar '${uiState.productoAEliminar.nombre}'?") },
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
fun ProductoItemCard(
    producto: Producto,
    isReadOnly: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = FarmaciaTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val imageUrl = "${ApiConstants.ASSETS_URL}${producto.imagen}"
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                modifier = Modifier.size(100.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = producto.nombre,
                    style = FarmaciaTheme.typography.titleMedium,
                    color = FarmaciaTheme.colorScheme.onTertiaryContainer
                )
                Text(text = "Lab: ${producto.laboratorio} | Tipo: ${producto.tipoMedicamento}", style = FarmaciaTheme.typography.labelSmall)
                Text(text = "Stock: ${producto.existencia} u. | Caducidad: ${producto.fechaCaducidad}", style = FarmaciaTheme.typography.bodySmall)
                Text(text = "$${producto.precioVenta}", style = FarmaciaTheme.typography.titleMedium, color = FarmaciaTheme.colorScheme.primary)
            }
            if (!isReadOnly) {
                IconButton(onClick = onEditar) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                }
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = FarmaciaTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun FormularioProductoDialog(
    producto: Producto?,
    onDismiss: () -> Unit,
    onGuardar: (String, String, String, String, String, Int, Double, String?) -> Unit
) {
    var nombre by remember { mutableStateOf(producto?.nombre ?: "") }
    var tipo by remember { mutableStateOf(producto?.tipoMedicamento ?: "OTC / Libre Venta") }
    var laboratorio by remember { mutableStateOf(producto?.laboratorio ?: "") }
    var lote by remember { mutableStateOf(producto?.lote ?: "") }
    var caducidad by remember { mutableStateOf(producto?.fechaCaducidad ?: "") }
    var existencia by remember { mutableStateOf(producto?.existencia?.toString() ?: "0") }
    var precio by remember { mutableStateOf(producto?.precioVenta?.toString() ?: "0.0") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var imagenUri by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri ->
        imagenUri = uri
    }

    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val mesFormateado = String.format("%02d", month + 1)
            val diaFormateado = String.format("%02d", dayOfMonth)
            caducidad = "$year-$mesFormateado-$diaFormateado"
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (producto == null) "Nuevo Producto" else "Editar Producto") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Button(onClick = { launcher.launch("image/*") }) {
                    Text(if (imagenUri == null) "Seleccionar Foto" else "Foto Seleccionada")
                }
                if (imagenUri != null) {
                    AsyncImage(
                        model = imagenUri,
                        contentDescription = "Vista previa",
                        modifier = Modifier.size(100.dp)
                    )
                }

                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre *") }, singleLine = true)
                OutlinedTextField(value = laboratorio, onValueChange = { laboratorio = it }, label = { Text("Laboratorio *") }, singleLine = true)
                OutlinedTextField(value = lote, onValueChange = { lote = it }, label = { Text("Lote *") }, singleLine = true)

                OutlinedButton(
                    onClick = { datePickerDialog.show() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = if (caducidad.isBlank()) "Fecha Caducidad (YYYY-MM-DD) *" else "Caducidad: $caducidad")
                }

                OutlinedTextField(value = existencia, onValueChange = { existencia = it }, label = { Text("Existencia *") }, singleLine = true)
                OutlinedTextField(value = precio, onValueChange = { precio = it }, label = { Text("Precio Venta *") }, singleLine = true)

                if (errorMessage != null) {
                    Text(text = errorMessage!!, color = FarmaciaTheme.colorScheme.primary, style = FarmaciaTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val stockInt = existencia.toIntOrNull()
                val precioDouble = precio.toDoubleOrNull()
                if (nombre.isBlank() || laboratorio.isBlank() || lote.isBlank() || caducidad.isBlank()) {
                    errorMessage = "Por favor completa todos los campos obligatorios (*)."
                } else if (stockInt == null || stockInt < 0) {
                    errorMessage = "La existencia debe ser un número entero válido."
                } else {
                    errorMessage = null
                    val fotoBase64 = imagenUri?.let { uriToBase64(context, it) }
                    onGuardar(nombre, tipo, laboratorio, lote, caducidad, stockInt, precioDouble ?: 0.0, fotoBase64)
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
