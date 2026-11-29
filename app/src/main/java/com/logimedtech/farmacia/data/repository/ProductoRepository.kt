package com.logimedtech.farmacia.data.repository

import com.logimedtech.farmacia.data.local.dao.ProductoDao
import com.logimedtech.farmacia.data.local.entity.ProductoEntity
import com.logimedtech.farmacia.model.Producto
import com.logimedtech.farmacia.network.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProductoRepository(
    private val productoDao: ProductoDao,
    private val apiService: ApiService? = null
) {
    val allProductos: Flow<List<Producto>> = productoDao.getAllProductos()
        .map { list -> list.map { it.toDomain() } }

    fun searchProductos(query: String): Flow<List<Producto>> =
        productoDao.searchProductos(query).map { list -> list.map { it.toDomain() } }

    suspend fun getByCodigo(codigo: Int): Producto? = productoDao.getProductoByCodigo(codigo)?.toDomain()

    suspend fun refreshProductos() {
        try {
            if (apiService != null) {
                val response = apiService.obtenerProductos()
                if (response.exito) {
                    productoDao.insertProductos(response.datos.map { ProductoEntity.fromDomain(it) })
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun insert(producto: Producto) = productoDao.insertProducto(ProductoEntity.fromDomain(producto))

    suspend fun update(producto: Producto) = productoDao.updateProducto(ProductoEntity.fromDomain(producto))

    suspend fun delete(producto: Producto) = productoDao.deleteProducto(ProductoEntity.fromDomain(producto))
}
