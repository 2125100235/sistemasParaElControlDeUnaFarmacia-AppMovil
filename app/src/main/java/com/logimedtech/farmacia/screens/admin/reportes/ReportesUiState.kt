package com.logimedtech.farmacia.screens.admin.reportes

import com.logimedtech.farmacia.model.Totales
import com.logimedtech.farmacia.model.VentaTicketItem

data class ReportesUiState(
    val totales: Totales? = null,
    val filtroSeleccionado: FiltroTiempo = FiltroTiempo.DIA,
    val fechaInput: String = "", // "YYYY-MM-DD"
    val mesInput: String = "1", // 1-12
    val anioInput: String = "2025", // YYYY
    val montoFiltrado: Float = 0f,
    val listaVentasDia: List<VentaTicketItem> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

enum class FiltroTiempo {
    DIA, SEMANA, MES, ACUMULADOS
}
