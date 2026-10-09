package com.apols.shopapp.app.data.repository

import com.apols.shopapp.app.data.local.dao.ProductDao
import com.apols.shopapp.app.data.local.entity.toDomain
import com.apols.shopapp.app.data.local.entity.toEntity
import com.apols.shopapp.app.domain.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProductRepositoryImpl(private val dao: ProductDao) : ProductRepository {

    override fun observeAll(): Flow<List<Product>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeLowStock(): Flow<List<Product>> =
        dao.observeLowStock().map { list -> list.map { it.toDomain() } }

    override fun search(query: String): Flow<List<Product>> =
        dao.search(query).map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): Product? = dao.getById(id)?.toDomain()

    override suspend fun getByBarcode(barcode: String): Product? =
        dao.getByBarcode(barcode)?.toDomain()

    override suspend fun save(product: Product): Long = dao.upsert(product.toEntity())

    override suspend fun delete(product: Product) = dao.delete(product.toEntity())

    override suspend fun adjustStock(productId: Long, delta: Int) = dao.adjustStock(productId, delta)
}
