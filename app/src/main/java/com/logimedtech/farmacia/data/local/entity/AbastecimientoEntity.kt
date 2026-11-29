package com.logimedtech.farmacia.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.logimedtech.farmacia.model.Abastecimiento
import java.time.LocalDate

@Entity(tableName = "abastecimiento")
data class AbastecimientoEntity(
    @PrimaryKey(autoGenerate = true)
    val id_abastecimiento: Int = 0,
    val fecha: LocalDate,
    val cantidad_ingresada: Int,
    val codigo_producto: Int,
    val id_empleado: Int,
    val id_proveedor: Int
) {
    fun toDomain(): Abastecimiento {
        return Abastecimiento(
            id_abastecimiento = id_abastecimiento,
            fecha = fecha,
            cantidad_ingresada = cantidad_ingresada,
            codigo_producto = codigo_producto,
            id_empleado = id_empleado,
            id_proveedor = id_proveedor
        )
    }

    companion object {
        fun fromDomain(abastecimiento: Abastecimiento): AbastecimientoEntity {
            return AbastecimientoEntity(
                id_abastecimiento = abastecimiento.id_abastecimiento,
                fecha = abastecimiento.fecha,
                cantidad_ingresada = abastecimiento.cantidad_ingresada,
                codigo_producto = abastecimiento.codigo_producto,
                id_empleado = abastecimiento.id_empleado,
                id_proveedor = abastecimiento.id_proveedor
            )
        }
    }
}
