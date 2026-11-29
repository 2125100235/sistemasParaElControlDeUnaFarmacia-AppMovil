package com.logimedtech.farmacia.data.repository

import com.logimedtech.farmacia.data.local.dao.VentaDao
import com.logimedtech.farmacia.data.local.entity.VentaEntity
import com.logimedtech.farmacia.model.Venta
import com.logimedtech.farmacia.network.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class VentaRepository(
    private val ventaDao: VentaDao,
    private val apiService: ApiService? = null
) {
    val allVentas: Flow<List<Venta>> = ventaDao.getAllVentas()
        .map { list -> list.map { it.toDomain() } }

    suspend fun getByNumeroNota(numeroNota: Int): Venta? = ventaDao.getVentaByNumeroNota(numeroNota)?.toDomain()

    suspend fun insert(venta: Venta) = ventaDao.insertVenta(VentaEntity.fromDomain(venta))

    suspend fun update(venta: Venta) = ventaDao.updateVenta(VentaEntity.fromDomain(venta))

    suspend fun delete(venta: Venta) = ventaDao.deleteVenta(VentaEntity.fromDomain(venta))
}
