package com.apols.shopapp.app.data.repository

import com.apols.shopapp.app.data.local.dao.PurchaseDao
import com.apols.shopapp.app.data.local.dao.SupplierDao
import com.apols.shopapp.app.data.local.entity.toDomain
import com.apols.shopapp.app.data.local.entity.toEntity
import com.apols.shopapp.app.domain.model.Purchase
import com.apols.shopapp.app.domain.model.Supplier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SupplierRepositoryImpl(
    private val supplierDao: SupplierDao,
    private val purchaseDao: PurchaseDao
) : SupplierRepository {

    override fun observeAll(): Flow<List<Supplier>> =
        supplierDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): Supplier? = supplierDao.getById(id)?.toDomain()

    override suspend fun save(supplier: Supplier): Long = supplierDao.upsert(supplier.toEntity())

    override suspend fun delete(supplier: Supplier) = supplierDao.delete(supplier.toEntity())

    override suspend fun adjustBalance(supplierId: Long, delta: Double) =
        supplierDao.adjustBalance(supplierId, delta)

    override fun observePurchases(): Flow<List<Purchase>> =
        purchaseDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun recordPurchase(purchase: Purchase): Long =
        purchaseDao.insert(purchase.toEntity())
}
