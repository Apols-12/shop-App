package com.apols.shopapp.app.data.repository

import com.apols.shopapp.app.domain.model.Sale
import kotlinx.coroutines.flow.Flow

interface SalesRepository {
    fun observeAll(): Flow<List<Sale>>
    fun observeForCustomer(customerId: Long): Flow<List<Sale>>

    /**
     * Records a sale: persists the sale + line items, decrements stock for every
     * product sold, and (if the sale isn't fully paid) adds the balance to the
     * customer's outstanding due. Also awards loyalty points (1 point per 100 spent).
     * Returns the new sale's id.
     */
    suspend fun checkout(sale: Sale): Long
}
