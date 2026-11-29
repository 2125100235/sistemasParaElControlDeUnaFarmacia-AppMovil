package com.logimedtech.farmacia.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.logimedtech.farmacia.data.local.entity.AbastecimientoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AbastecimientoDao {
    @Query("SELECT * FROM abastecimiento")
    fun getAllAbastecimientos(): Flow<List<AbastecimientoEntity>>

    @Query("SELECT * FROM abastecimiento WHERE id_abastecimiento = :id")
    suspend fun getAbastecimientoById(id: Int): AbastecimientoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAbastecimiento(abastecimiento: AbastecimientoEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAbastecimientos(abastecimientos: List<AbastecimientoEntity>)

    @Update
    suspend fun updateAbastecimiento(abastecimiento: AbastecimientoEntity)

    @Delete
    suspend fun deleteAbastecimiento(abastecimiento: AbastecimientoEntity)

    @Query("DELETE FROM abastecimiento")
    suspend fun deleteAllAbastecimientos()
}
