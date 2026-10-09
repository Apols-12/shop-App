package com.apols.shopapp.app.data.repository

import com.apols.shopapp.app.domain.model.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun observeAll(): Flow<List<Product>>
    fun observeLowStock(): Flow<List<Product>>
    fun search(query: String): Flow<List<Product>>
    suspend fun getById(id: Long): Product?
    suspend fun getByBarcode(barcode: String): Product?
    suspend fun save(product: Product): Long
    suspend fun delete(product: Product)
    suspend fun adjustStock(productId: Long, delta: Int)
}
