package com.logimedtech.farmacia.screens.admin.personal

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.logimedtech.farmacia.model.Empleado
import com.logimedtech.farmacia.network.ApiConstants
import com.logimedtech.farmacia.screens.almacen.inventario.uriToBase64

@Composable
fun PersonalRoute(viewModel: PersonalViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PersonalScreen(
        uiState = uiState,
        onBusquedaChange = viewModel::enCambioTextoBusqueda,
        onAgregarClick = viewModel::abrirFormularioCrear,
        onEditarClick = viewModel::abrirFormularioEditar,
        onEliminarClick = viewModel::confirmarEliminar,
        onGuardarEmpleado = { nombre, apePaterno, apeMaterno, correo, telefono, rol, clave, foto ->
            viewModel.guardarEmpleado(nombre, apePaterno, apeMaterno, correo, telefono, rol, clave, foto)
        },
        onCerrarFormulario = viewModel::cerrarFormulario,
        onConfirmarEliminar = viewModel::ejecutarEliminacion,
        onCancelarEliminar = viewModel::cancelarEliminar
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalScreen(
    uiState: PersonalUiState,
    onBusquedaChange: (String) -> Unit,
    onAgregarClick: () -> Unit,
    onEditarClick: (Empleado) -> Unit,
    onEliminarClick: (Empleado) -> Unit,
    onGuardarEmpleado: (String, String, String, String, String, String, String, String?) -> Unit,
    onCerrarFormulario: () -> Unit,
    onConfirmarEliminar: () -> Unit,
    onCancelarEliminar: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Gestión de Personal") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAgregarClick) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Empleado")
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
                placeholder = { Text("Buscar empleado...") },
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
                    Text(text = uiState.error, color = MaterialTheme.colorScheme.primary)
                }
            } else if (uiState.listaEmpleados.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay empleados registrados.")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.listaEmpleados, key = { it.id_empleado }) { empleado ->
                        EmpleadoItemCard(
                            empleado = empleado,
                            onEditar = { onEditarClick(empleado) },
                            onEliminar = { onEliminarClick(empleado) }
                        )
                    }
                }
            }
        }
    }

    if (uiState.mostrarDialogoFormulario) {
        FormularioEmpleadoDialog(
            empleado = uiState.empleadoAEditar,
            onDismiss = onCerrarFormulario,
            onGuardar = onGuardarEmpleado
        )
    }

    if (uiState.empleadoAEliminar != null) {
        AlertDialog(
            onDismissRequest = onCancelarEliminar,
            title = { Text("Eliminar Empleado") },
            text = { Text("¿Deseas dar de baja a ${uiState.empleadoAEliminar.nombre}?") },
            confirmButton = {
                TextButton(onClick = onConfirmarEliminar) { Text("Eliminar", color = MaterialTheme.colorScheme.primary) }
            },
            dismissButton = {
                TextButton(onClick = onCancelarEliminar) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun EmpleadoItemCard(empleado: Empleado, onEditar: () -> Unit, onEliminar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val fotoUrl = empleado.foto?.takeIf { it.isNotBlank() && it != "fotoDefectoEmpleado.png" }?.let { "${ApiConstants.ASSETS_URL}$it" }
            AsyncImage(
                model = fotoUrl ?: "${ApiConstants.ASSETS_URL}fotoDefectoEmpleado.png",
                contentDescription = null,
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = "${empleado.nombre} ${empleado.apellido_paterno}", style = MaterialTheme.typography.titleMedium)
                Text(text = "Rol: ${empleado.rol}", style = MaterialTheme.typography.labelMedium)
                Text(text = "Correo: ${empleado.correo}", style = MaterialTheme.typography.bodySmall)
            }

            IconButton(onClick = onEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Editar")
            }

            val rolEmpleado = empleado.rol.lowercase()
            if (rolEmpleado != "admin" && rolEmpleado != "administrador") {
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun FormularioEmpleadoDialog(
    empleado: Empleado?,
    onDismiss: () -> Unit,
    onGuardar: (String, String, String, String, String, String, String, String?) -> Unit
) {
    var nombre by remember { mutableStateOf(empleado?.nombre ?: "") }
    var apePaterno by remember { mutableStateOf(empleado?.apellido_paterno ?: "") }
    var apeMaterno by remember { mutableStateOf(empleado?.apellido_materno ?: "") }
    var correo by remember { mutableStateOf(empleado?.correo ?: "") }
    var telefono by remember { mutableStateOf(empleado?.telefono ?: "") }
    var rol by remember { mutableStateOf(empleado?.rol.takeIf { !it.isNullOrBlank() } ?: "Cajero") }
    var clave by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var rolExpanded by remember { mutableStateOf(false) }
    val rolesDisponibles = listOf("Administrador", "Cajero", "Almacenista")

    var imagenUri by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri ->
        imagenUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (empleado == null) "Nuevo Empleado" else "Editar Empleado") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Button(onClick = { launcher.launch("image/*") }) {
                    Text(if (imagenUri == null) "Seleccionar Foto de Perfil" else "Foto Seleccionada")
                }
                if (imagenUri != null) {
                    AsyncImage(
                        model = imagenUri,
                        contentDescription = "Vista previa",
                        modifier = Modifier.size(80.dp).clip(CircleShape)
                    )
                }

                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre *") }, singleLine = true)
                OutlinedTextField(value = apePaterno, onValueChange = { apePaterno = it }, label = { Text("Apellido Paterno *") }, singleLine = true)
                OutlinedTextField(value = apeMaterno, onValueChange = { apeMaterno = it }, label = { Text("Apellido Materno") }, singleLine = true)
                OutlinedTextField(value = correo, onValueChange = { correo = it }, label = { Text("Correo Electrónico *") }, singleLine = true)
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) telefono = it },
                    label = { Text("Teléfono (máx 10 dígitos)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                // Dropdown para Rol
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { rolExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Rol: $rol")
                    }
                    DropdownMenu(
                        expanded = rolExpanded,
                        onDismissRequest = { rolExpanded = false }
                    ) {
                        rolesDisponibles.forEach { opcionRol ->
                            DropdownMenuItem(
                                text = { Text(opcionRol) },
                                onClick = {
                                    rol = opcionRol
                                    rolExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = clave,
                    onValueChange = { clave = it },
                    label = { Text(if (empleado == null) "Contraseña *" else "Nueva Contraseña (Opcional)") },
                    singleLine = true
                )

                if (errorMessage != null) {
                    Text(text = errorMessage!!, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (nombre.isBlank() || apePaterno.isBlank() || correo.isBlank() || (empleado == null && clave.isBlank())) {
                    errorMessage = "Por favor completa los campos obligatorios (*)."
                } else if (telefono.isNotBlank() && (telefono.length > 10 || !telefono.all { it.isDigit() })) {
                    errorMessage = "El teléfono no debe ser mayor a 10 dígitos numéricos."
                } else {
                    errorMessage = null
                    val fotoBase64 = imagenUri?.let { uriToBase64(context, it) }
                    onGuardar(nombre, apePaterno, apeMaterno, correo, telefono, rol, clave, fotoBase64)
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
