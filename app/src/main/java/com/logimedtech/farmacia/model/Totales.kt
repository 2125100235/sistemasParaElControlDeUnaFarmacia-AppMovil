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
