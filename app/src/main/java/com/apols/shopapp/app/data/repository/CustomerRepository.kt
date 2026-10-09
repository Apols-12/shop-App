package com.apols.shopapp.app.data.repository

import com.apols.shopapp.app.domain.model.Customer
import kotlinx.coroutines.flow.Flow

interface CustomerRepository {
    fun observeAll(): Flow<List<Customer>>
    fun search(query: String): Flow<List<Customer>>
    suspend fun getById(id: Long): Customer?
    suspend fun save(customer: Customer): Long
    suspend fun delete(customer: Customer)
    suspend fun adjustDue(customerId: Long, delta: Double)
}
