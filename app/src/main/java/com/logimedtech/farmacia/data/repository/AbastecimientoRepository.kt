package com.logimedtech.farmacia.data.repository

import com.logimedtech.farmacia.data.local.dao.AbastecimientoDao
import com.logimedtech.farmacia.data.local.entity.AbastecimientoEntity
import com.logimedtech.farmacia.model.Abastecimiento
import com.logimedtech.farmacia.network.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AbastecimientoRepository(
    private val abastecimientoDao: AbastecimientoDao,
    private val apiService: ApiService? = null
) {
    val allAbastecimientos: Flow<List<Abastecimiento>> = abastecimientoDao.getAllAbastecimientos()
        .map { entities -> entities.map { it.toDomain() } }

    suspend fun getById(id: Int): Abastecimiento? {
        return abastecimientoDao.getAbastecimientoById(id)?.toDomain()
    }

    suspend fun insert(abastecimiento: Abastecimiento) {
        abastecimientoDao.insertAbastecimiento(AbastecimientoEntity.fromDomain(abastecimiento))
    }

    suspend fun update(abastecimiento: Abastecimiento) {
        abastecimientoDao.updateAbastecimiento(AbastecimientoEntity.fromDomain(abastecimiento))
    }

    suspend fun delete(abastecimiento: Abastecimiento) {
        abastecimientoDao.deleteAbastecimiento(AbastecimientoEntity.fromDomain(abastecimiento))
    }
}
