package com.logimedtech.farmacia.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.logimedtech.farmacia.data.local.dao.*
import com.logimedtech.farmacia.data.local.entity.*

@Database(
    entities = [
        AbastecimientoEntity::class,
        ClienteEntity::class,
        DetalleVentaEntity::class,
        EmpleadoEntity::class,
        ProductoEntity::class,
        ProveedorEntity::class,
        TotalesEntity::class,
        VentaEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun abastecimientoDao(): AbastecimientoDao
    abstract fun clienteDao(): ClienteDao
    abstract fun detalleVentaDao(): DetalleVentaDao
    abstract fun empleadoDao(): EmpleadoDao
    abstract fun productoDao(): ProductoDao
    abstract fun proveedorDao(): ProveedorDao
    abstract fun totalesDao(): TotalesDao
    abstract fun ventaDao(): VentaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "farmacia_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
