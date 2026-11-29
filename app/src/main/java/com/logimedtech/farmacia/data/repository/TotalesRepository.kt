package com.logimedtech.farmacia.data.repository

import com.logimedtech.farmacia.data.local.dao.TotalesDao
import com.logimedtech.farmacia.data.local.entity.TotalesEntity
import com.logimedtech.farmacia.model.Totales
import com.logimedtech.farmacia.network.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TotalesRepository(
    private val totalesDao: TotalesDao,
    private val apiService: ApiService? = null
) {
    val totales: Flow<Totales?> = totalesDao.getTotales()
        .map { it?.toDomain() }

    suspend fun refreshTotales() {
        try {
            if (apiService != null) {
                val t = apiService.getTotales()
                totalesDao.insertTotales(TotalesEntity.fromDomain(t))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun insertOrUpdate(t: Totales) {
        totalesDao.insertTotales(TotalesEntity.fromDomain(t))
    }
}
