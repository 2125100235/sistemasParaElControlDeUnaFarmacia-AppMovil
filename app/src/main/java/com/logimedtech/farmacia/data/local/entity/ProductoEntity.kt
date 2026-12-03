package com.logimedtech.farmacia.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.logimedtech.farmacia.model.Producto

@Entity(tableName = "productos")
data class ProductoEntity(
    @PrimaryKey
    val codigo: Int = 0,
    val nombre: String = "",
    val tipoMedicamento: String = "OTC / Libre Venta",
    val laboratorio: String = "",
    val lote: String = "",
    val fechaCaducidad: String = "",
    val existencia: Int = 0,
    val precioVenta: Double = 0.0,
    val idProveedor: Int? = null,
    val imagen: String = "placeholderFotoUsuario.png",
    val foto: String? = null
) {
    fun toDomain(): Producto = Producto(codigo, nombre, tipoMedicamento, laboratorio, lote, fechaCaducidad, existencia, precioVenta, idProveedor, imagen, foto)

    companion object {
        fun fromDomain(p: Producto): ProductoEntity =
            ProductoEntity(p.codigo, p.nombre, p.tipoMedicamento, p.laboratorio, p.lote, p.fechaCaducidad, p.existencia, p.precioVenta, p.idProveedor, p.imagen, p.foto)
    }
}
