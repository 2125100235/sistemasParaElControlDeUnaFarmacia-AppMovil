package com.logimedtech.farmacia.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.logimedtech.farmacia.model.Totales

data class TotalesDto(
    @SerializedName("total_dia") val totalDia: Float,
    @SerializedName("total_semana") val totalSemana: Float,
    @SerializedName("total_mes") val totalMes: Float
) {
    fun toDomain(): Totales = Totales(totalDia, totalSemana, totalMes)
}
