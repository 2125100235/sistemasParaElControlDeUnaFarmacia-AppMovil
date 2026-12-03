package com.logimedtech.farmacia.screens.admin.reportes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.logimedtech.farmacia.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ReportesViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ReportesUiState())
    val uiState: StateFlow<ReportesUiState> = _uiState.asStateFlow()

    init {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = dateFormat.format(Date())
        val cal = Calendar.getInstance()
        val currentMonth = (cal.get(Calendar.MONTH) + 1).toString()
        val currentYear = cal.get(Calendar.YEAR).toString()

        _uiState.update {
            it.copy(
                fechaInput = today,
                mesInput = currentMonth,
                anioInput = currentYear
            )
        }

        cargarTotales()
        consultarReporteEspecifico()
    }

    fun cargarTotales() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val totales = RetrofitClient.api.getTotales()
                _uiState.update { it.copy(totales = totales, cargando = false) }
                consultarReporteEspecifico()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al cargar reportes: ${e.message}", cargando = false) }
            }
        }
    }

    fun seleccionarFiltro(filtro: FiltroTiempo) {
        _uiState.update { it.copy(filtroSeleccionado = filtro) }
        consultarReporteEspecifico()
    }

    fun actualizarFechaInput(nuevaFecha: String) {
        _uiState.update { it.copy(fechaInput = nuevaFecha) }
        consultarReporteEspecifico()
    }

    fun actualizarMesInput(nuevoMes: String) {
        _uiState.update { it.copy(mesInput = nuevoMes) }
        consultarReporteEspecifico()
    }

    fun actualizarAnioInput(nuevoAnio: String) {
        _uiState.update { it.copy(anioInput = nuevoAnio) }
        consultarReporteEspecifico()
    }

    fun consultarReporteEspecifico() {
        viewModelScope.launch {
            val state = _uiState.value
            val tipoStr = when (state.filtroSeleccionado) {
                FiltroTiempo.DIA -> "dia"
                FiltroTiempo.SEMANA -> "semana"
                FiltroTiempo.MES -> "mes"
                FiltroTiempo.ACUMULADOS -> return@launch
            }

            try {
                val response = RetrofitClient.api.getReportePorFecha(
                    tipo = tipoStr,
                    fecha = if (state.filtroSeleccionado == FiltroTiempo.DIA || state.filtroSeleccionado == FiltroTiempo.SEMANA) state.fechaInput.ifBlank { null } else null,
                    mes = if (state.filtroSeleccionado == FiltroTiempo.MES) state.mesInput.toIntOrNull() else null,
                    anio = if (state.filtroSeleccionado == FiltroTiempo.MES) state.anioInput.toIntOrNull() else null
                )
                if (response.exito) {
                    _uiState.update { it.copy(montoFiltrado = response.total) }
                }

                if (state.filtroSeleccionado == FiltroTiempo.DIA && state.fechaInput.isNotBlank()) {
                    val respVentas = RetrofitClient.api.obtenerVentasPorDia(state.fechaInput)
                    if (respVentas.exito) {
                        _uiState.update { it.copy(listaVentasDia = respVentas.datos) }
                    }
                } else {
                    _uiState.update { it.copy(listaVentasDia = emptyList()) }
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
}
