package com.logimedtech.farmacia.data.repository

import com.logimedtech.farmacia.data.local.dao.ProveedorDao
import com.logimedtech.farmacia.data.local.entity.ProveedorEntity
import com.logimedtech.farmacia.model.Proveedor
import com.logimedtech.farmacia.network.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProveedorRepository(
    private val proveedorDao: ProveedorDao,
    private val apiService: ApiService? = null
) {
    val allProveedores: Flow<List<Proveedor>> = proveedorDao.getAllProveedores()
        .map { list -> list.map { it.toDomain() } }

    suspend fun getById(id: Int): Proveedor? = proveedorDao.getProveedorById(id)?.toDomain()

    suspend fun insert(proveedor: Proveedor) = proveedorDao.insertProveedor(ProveedorEntity.fromDomain(proveedor))

    suspend fun update(proveedor: Proveedor) = proveedorDao.updateProveedor(ProveedorEntity.fromDomain(proveedor))

    suspend fun delete(proveedor: Proveedor) = proveedorDao.deleteProveedor(ProveedorEntity.fromDomain(proveedor))
}
