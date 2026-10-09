package com.apols.shopapp.app.data.repository

import com.apols.shopapp.app.domain.model.Purchase
import com.apols.shopapp.app.domain.model.Supplier
import kotlinx.coroutines.flow.Flow

interface SupplierRepository {
    fun observeAll(): Flow<List<Supplier>>
    suspend fun getById(id: Long): Supplier?
    suspend fun save(supplier: Supplier): Long
    suspend fun delete(supplier: Supplier)
    suspend fun adjustBalance(supplierId: Long, delta: Double)

    fun observePurchases(): Flow<List<Purchase>>
    suspend fun recordPurchase(purchase: Purchase): Long
}
