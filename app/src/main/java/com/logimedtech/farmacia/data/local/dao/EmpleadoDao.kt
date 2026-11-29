package com.logimedtech.farmacia.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.logimedtech.farmacia.data.local.entity.EmpleadoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EmpleadoDao {
    @Query("SELECT * FROM empleados")
    fun getAllEmpleados(): Flow<List<EmpleadoEntity>>

    @Query("SELECT * FROM empleados WHERE id_empleado = :id")
    suspend fun getEmpleadoById(id: Int): EmpleadoEntity?

    @Query("SELECT * FROM empleados WHERE correo = :correo LIMIT 1")
    suspend fun getEmpleadoByCorreo(correo: String): EmpleadoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmpleado(empleado: EmpleadoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmpleados(empleados: List<EmpleadoEntity>)

    @Update
    suspend fun updateEmpleado(empleado: EmpleadoEntity)

    @Delete
    suspend fun deleteEmpleado(empleado: EmpleadoEntity)

    @Query("DELETE FROM empleados")
    suspend fun deleteAllEmpleados()
}
