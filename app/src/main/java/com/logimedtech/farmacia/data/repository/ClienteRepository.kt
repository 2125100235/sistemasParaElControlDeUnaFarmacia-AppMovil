package com.logimedtech.farmacia.data.repository

import com.logimedtech.farmacia.data.local.dao.ClienteDao
import com.logimedtech.farmacia.data.local.entity.ClienteEntity
import com.logimedtech.farmacia.model.Cliente
import com.logimedtech.farmacia.network.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ClienteRepository(
    private val clienteDao: ClienteDao,
    private val apiService: ApiService? = null
) {
    val allClientes: Flow<List<Cliente>> = clienteDao.getAllClientes()
        .map { list -> list.map { it.toDomain() } }

    suspend fun getByCodigo(codigo: Int): Cliente? = clienteDao.getClienteByCodigo(codigo)?.toDomain()

    suspend fun insert(cliente: Cliente) = clienteDao.insertCliente(ClienteEntity.fromDomain(cliente))

    suspend fun update(cliente: Cliente) = clienteDao.updateCliente(ClienteEntity.fromDomain(cliente))

    suspend fun delete(cliente: Cliente) = clienteDao.deleteCliente(ClienteEntity.fromDomain(cliente))
}
