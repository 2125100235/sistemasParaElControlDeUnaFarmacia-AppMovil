package com.logimedtech.farmacia.model

data class Totales(
    val total_dia: Float,
    val total_semana: Float,
    val total_mes: Float
)

data class ReporteFechaResponse(
    val exito: Boolean = false,
    val total: Float = 0f
)

data class VentaTicketItem(
    val nota: Int,
    val nombre_producto: String,
    val piezas_vendidas: Int,
    val empleado: String,
    val cliente: String,
    val total_item: Double
)

data class VentasDiaResponse(
    val exito: Boolean = false,
    val mensaje: String = "",
    val datos: List<VentaTicketItem> = emptyList()
)
