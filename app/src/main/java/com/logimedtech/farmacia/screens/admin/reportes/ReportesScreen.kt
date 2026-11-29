package com.logimedtech.farmacia.screens.admin.reportes

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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

    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val mesFormateado = String.format("%02d", month + 1)
            val diaFormateado = String.format("%02d", dayOfMonth)
            val fechaSeleccionada = "$year-$mesFormateado-$diaFormateado"
            onFechaChange(fechaSeleccionada)
            if (uiState.filtroSeleccionado == FiltroTiempo.MES) {
                onMesChange(mesFormateado)
                onAnioChange(year.toString())
            }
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

            if (uiState.filtroSeleccionado != FiltroTiempo.ACUMULADOS) {
                OutlinedButton(
                    onClick = { datePickerDialog.show() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (uiState.filtroSeleccionado) {
                            FiltroTiempo.DIA -> "Fecha seleccionada: ${uiState.fechaInput.ifBlank { "Toca para elegir" }}"
                            FiltroTiempo.SEMANA -> "Semana de la fecha: ${uiState.fechaInput.ifBlank { "Toca para elegir" }}"
                            FiltroTiempo.MES -> "Mes/Año: ${uiState.mesInput}/${uiState.anioInput} (Toca para cambiar)"
                            else -> "Seleccionar Fecha"
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (uiState.cargando) {
                Box(modifier = Modifier.height(200.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.error != null) {
                Box(modifier = Modifier.height(200.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = uiState.error, color = FarmaciaTheme.colorScheme.error)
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
                    val titulo = when (uiState.filtroSeleccionado) {
                        FiltroTiempo.DIA -> "Ventas para la fecha: ${uiState.fechaInput}"
                        FiltroTiempo.SEMANA -> "Ventas de la semana de: ${uiState.fechaInput}"
                        FiltroTiempo.MES -> "Ventas del mes ${uiState.mesInput}/${uiState.anioInput}"
                        else -> "Reporte"
                    }
                    ReporteCard(titulo = titulo, monto = uiState.montoFiltrado)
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
