package com.logimedtech.farmacia.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.logimedtech.farmacia.data.local.entity.VentaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VentaDao {
    @Query("SELECT * FROM ventas")
    fun getAllVentas(): Flow<List<VentaEntity>>

    @Query("SELECT * FROM ventas WHERE numero_nota = :numeroNota")
    suspend fun getVentaByNumeroNota(numeroNota: Int): VentaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVenta(venta: VentaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVentas(ventas: List<VentaEntity>)

    @Update
    suspend fun updateVenta(venta: VentaEntity)

    @Delete
    suspend fun deleteVenta(venta: VentaEntity)

    @Query("DELETE FROM ventas")
    suspend fun deleteAllVentas()
}
