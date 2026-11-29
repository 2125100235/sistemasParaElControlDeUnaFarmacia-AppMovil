package com.logimedtech.farmacia.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.logimedtech.farmacia.data.local.entity.TotalesEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TotalesDao {
    @Query("SELECT * FROM totales WHERE id = 1")
    fun getTotales(): Flow<TotalesEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTotales(totales: TotalesEntity)

    @Query("DELETE FROM totales")
    suspend fun deleteTotales()
}
