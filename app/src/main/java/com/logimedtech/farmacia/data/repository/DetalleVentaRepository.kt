package com.logimedtech.farmacia.data.repository

import com.logimedtech.farmacia.data.local.dao.DetalleVentaDao
import com.logimedtech.farmacia.data.local.entity.DetalleVentaEntity
import com.logimedtech.farmacia.model.DetalleVenta
import com.logimedtech.farmacia.network.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DetalleVentaRepository(
    private val detalleVentaDao: DetalleVentaDao,
    private val apiService: ApiService? = null
) {
    val allDetalles: Flow<List<DetalleVenta>> = detalleVentaDao.getAllDetalles()
        .map { list -> list.map { it.toDomain() } }

    fun getByNota(numeroNota: Int): Flow<List<DetalleVenta>> =
        detalleVentaDao.getDetallesByNota(numeroNota).map { list -> list.map { it.toDomain() } }

    suspend fun insert(detalle: DetalleVenta) = detalleVentaDao.insertDetalle(DetalleVentaEntity.fromDomain(detalle))

    suspend fun update(detalle: DetalleVenta) = detalleVentaDao.updateDetalle(DetalleVentaEntity.fromDomain(detalle))

    suspend fun delete(detalle: DetalleVenta) = detalleVentaDao.deleteDetalle(DetalleVentaEntity.fromDomain(detalle))
}
