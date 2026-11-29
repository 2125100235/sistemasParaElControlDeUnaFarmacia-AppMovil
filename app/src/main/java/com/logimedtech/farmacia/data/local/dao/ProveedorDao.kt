package com.logimedtech.farmacia.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.logimedtech.farmacia.data.local.entity.ProveedorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProveedorDao {
    @Query("SELECT * FROM proveedores")
    fun getAllProveedores(): Flow<List<ProveedorEntity>>

    @Query("SELECT * FROM proveedores WHERE id_proveedor = :id")
    suspend fun getProveedorById(id: Int): ProveedorEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProveedor(proveedor: ProveedorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProveedores(proveedores: List<ProveedorEntity>)

    @Update
    suspend fun updateProveedor(proveedor: ProveedorEntity)

    @Delete
    suspend fun deleteProveedor(proveedor: ProveedorEntity)

    @Query("DELETE FROM proveedores")
    suspend fun deleteAllProveedores()
}
