package com.logimedtech.farmacia.screens.admin.reportes

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.logimedtech.farmacia.model.VentaTicketItem
import com.logimedtech.farmacia.ui.theme.FarmaciaTheme
import java.util.Calendar

@Composable
fun ReportesRoute(viewModel: ReportesViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ReportesScreen(
        uiState = uiState,
        onFiltroSelected = viewModel::seleccionarFiltro,
        onFechaChange = viewModel::actualizarFechaInput,
        onMesChange = viewModel::actualizarMesInput,
        onAnioChange = viewModel::actualizarAnioInput,
        onRefresh = viewModel::cargarTotales
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportesScreen(
    uiState: ReportesUiState,
    onFiltroSelected: (FiltroTiempo) -> Unit,
    onFechaChange: (String) -> Unit,
    onMesChange: (String) -> Unit,
    onAnioChange: (String) -> Unit,
    onRefresh: () -> Unit
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }
    var mesDropdownExpanded by remember { mutableStateOf(false) }

    val mesesList = listOf(
        "1" to "Enero", "2" to "Febrero", "3" to "Marzo",
        "4" to "Abril", "5" to "Mayo", "6" to "Junio",
        "7" to "Julio", "8" to "Agosto", "9" to "Septiembre",
        "10" to "Octubre", "11" to "Noviembre", "12" to "Diciembre"
    )

    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val mesFormateado = String.format("%02d", month + 1)
            val diaFormateado = String.format("%02d", dayOfMonth)
            val fechaSeleccionada = "$year-$mesFormateado-$diaFormateado"
            onFechaChange(fechaSeleccionada)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reportes y Ventas") },
                actions = {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menú de Filtros")
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Día Específico") },
                            onClick = {
                                onFiltroSelected(FiltroTiempo.DIA)
                                menuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Semana Específica") },
                            onClick = {
                                onFiltroSelected(FiltroTiempo.SEMANA)
                                menuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Mes Específico") },
                            onClick = {
                                onFiltroSelected(FiltroTiempo.MES)
                                menuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Totales Generales") },
                            onClick = {
                                onFiltroSelected(FiltroTiempo.ACUMULADOS)
                                menuExpanded = false
                            }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val tituloFiltro = when (uiState.filtroSeleccionado) {
                FiltroTiempo.DIA -> "Filtro: Día Específico"
                FiltroTiempo.SEMANA -> "Filtro: Semana Específica"
                FiltroTiempo.MES -> "Filtro: Mes Específico"
                FiltroTiempo.ACUMULADOS -> "Filtro: Totales Generales"
            }

            Text(text = tituloFiltro, style = FarmaciaTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))

            when (uiState.filtroSeleccionado) {
                FiltroTiempo.DIA, FiltroTiempo.SEMANA -> {
                    OutlinedButton(
                        onClick = { datePickerDialog.show() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.DateRange, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.filtroSeleccionado == FiltroTiempo.DIA)
                                "Fecha seleccionada: ${uiState.fechaInput.ifBlank { "Toca para elegir" }}"
                            else
                                "Semana de la fecha: ${uiState.fechaInput.ifBlank { "Toca para elegir" }}"
                        )
                    }
                }
                FiltroTiempo.MES -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1.5f)) {
                            OutlinedButton(
                                onClick = { mesDropdownExpanded = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val nombreMes = mesesList.find { it.first == uiState.mesInput }?.second ?: "Seleccionar Mes"
                                Text(nombreMes, maxLines = 1)
                            }
                            DropdownMenu(
                                expanded = mesDropdownExpanded,
                                onDismissRequest = { mesDropdownExpanded = false }
                            ) {
                                mesesList.forEach { (num, nombre) ->
                                    DropdownMenuItem(
                                        text = { Text(nombre) },
                                        onClick = {
                                            onMesChange(num)
                                            mesDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = uiState.anioInput,
                            onValueChange = onAnioChange,
                            label = { Text("Año (YYYY)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                }
                FiltroTiempo.ACUMULADOS -> {}
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (uiState.cargando) {
                Box(modifier = Modifier.height(200.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.error != null) {
                Box(modifier = Modifier.height(200.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = uiState.error, color = FarmaciaTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onRefresh) { Text("Reintentar") }
                    }
                }
            } else {
                if (uiState.filtroSeleccionado == FiltroTiempo.ACUMULADOS) {
                    val totales = uiState.totales
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ReporteCard(titulo = "Total del Día (Hoy)", monto = totales?.total_dia ?: 0f)
                        ReporteCard(titulo = "Total de la Semana (Actual)", monto = totales?.total_semana ?: 0f)
                        ReporteCard(titulo = "Total del Mes (Actual)", monto = totales?.total_mes ?: 0f)
                    }
                } else {
                    val nombreMesStr = mesesList.find { it.first == uiState.mesInput }?.second ?: uiState.mesInput
                    val titulo = when (uiState.filtroSeleccionado) {
                        FiltroTiempo.DIA -> "Ventas para la fecha: ${uiState.fechaInput}"
                        FiltroTiempo.SEMANA -> "Ventas de la semana de: ${uiState.fechaInput}"
                        FiltroTiempo.MES -> "Ventas de $nombreMesStr de ${uiState.anioInput}"
                        else -> "Reporte"
                    }
                    ReporteCard(titulo = titulo, monto = uiState.montoFiltrado)

                    // Si es el filtro de Día, mostramos los tickets de venta compactos
                    if (uiState.filtroSeleccionado == FiltroTiempo.DIA) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(text = "Tickets de Venta del Día", style = FarmaciaTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))

                        if (uiState.listaVentasDia.isEmpty()) {
                            Text(text = "No hay tickets registrados para esta fecha.", style = FarmaciaTheme.typography.bodyMedium)
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                uiState.listaVentasDia.forEach { item ->
                                    TicketVentaCard(item = item)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReporteCard(titulo: String, monto: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = FarmaciaTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = titulo, style = FarmaciaTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$${String.format("%.2f", monto)}",
                style = FarmaciaTheme.typography.headlineLarge,
                color = FarmaciaTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun TicketVentaCard(item: VentaTicketItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = FarmaciaTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Nota #${item.nota}", style = FarmaciaTheme.typography.titleMedium, color = FarmaciaTheme.colorScheme.primary)
                Text(text = "$${String.format("%.2f", item.total_item)}", style = FarmaciaTheme.typography.titleMedium, color = FarmaciaTheme.colorScheme.primary)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(text = "Producto: ${item.nombre_producto}", style = FarmaciaTheme.typography.bodyMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Piezas: ${item.piezas_vendidas}", style = FarmaciaTheme.typography.bodySmall)
                Text(text = "Empleado: ${item.empleado}", style = FarmaciaTheme.typography.bodySmall)
            }
            Text(text = "Cliente: ${item.cliente}", style = FarmaciaTheme.typography.bodySmall)
        }
    }
}
