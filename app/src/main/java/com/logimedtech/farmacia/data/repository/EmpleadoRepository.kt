package com.logimedtech.farmacia.data.repository

import com.logimedtech.farmacia.data.local.dao.EmpleadoDao
import com.logimedtech.farmacia.data.local.entity.EmpleadoEntity
import com.logimedtech.farmacia.model.Empleado
import com.logimedtech.farmacia.network.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EmpleadoRepository(
    private val empleadoDao: EmpleadoDao,
    private val apiService: ApiService? = null
) {
    val allEmpleados: Flow<List<Empleado>> = empleadoDao.getAllEmpleados()
        .map { list -> list.map { it.toDomain() } }

    suspend fun getById(id: Int): Empleado? = empleadoDao.getEmpleadoById(id)?.toDomain()

    suspend fun refreshEmpleados() {
        try {
            if (apiService != null) {
                val response = apiService.obtenerEmpleados()
                if (response.exito) {
                    empleadoDao.insertEmpleados(response.datos.map { EmpleadoEntity.fromDomain(it) })
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun insert(empleado: Empleado) = empleadoDao.insertEmpleado(EmpleadoEntity.fromDomain(empleado))

    suspend fun update(empleado: Empleado) = empleadoDao.updateEmpleado(EmpleadoEntity.fromDomain(empleado))

    suspend fun delete(empleado: Empleado) = empleadoDao.deleteEmpleado(EmpleadoEntity.fromDomain(empleado))
}
