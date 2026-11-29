package com.logimedtech.farmacia.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.logimedtech.farmacia.data.local.entity.DetalleVentaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DetalleVentaDao {
    @Query("SELECT * FROM detalle_venta")
    fun getAllDetalles(): Flow<List<DetalleVentaEntity>>

    @Query("SELECT * FROM detalle_venta WHERE numero_nota = :numeroNota")
    fun getDetallesByNota(numeroNota: Int): Flow<List<DetalleVentaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDetalle(detalle: DetalleVentaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDetalles(detalles: List<DetalleVentaEntity>)

    @Update
    suspend fun updateDetalle(detalle: DetalleVentaEntity)

    @Delete
    suspend fun deleteDetalle(detalle: DetalleVentaEntity)

    @Query("DELETE FROM detalle_venta")
    suspend fun deleteAllDetalles()
}
