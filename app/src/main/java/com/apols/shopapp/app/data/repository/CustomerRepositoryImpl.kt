package com.apols.shopapp.app.data.repository

import com.apols.shopapp.app.data.local.dao.CustomerDao
import com.apols.shopapp.app.data.local.entity.toDomain
import com.apols.shopapp.app.data.local.entity.toEntity
import com.apols.shopapp.app.domain.model.Customer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CustomerRepositoryImpl(private val dao: CustomerDao) : CustomerRepository {

    override fun observeAll(): Flow<List<Customer>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun search(query: String): Flow<List<Customer>> =
        dao.search(query).map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): Customer? = dao.getById(id)?.toDomain()

    override suspend fun save(customer: Customer): Long = dao.upsert(customer.toEntity())

    override suspend fun delete(customer: Customer) = dao.delete(customer.toEntity())

    override suspend fun adjustDue(customerId: Long, delta: Double) = dao.adjustDue(customerId, delta)
}
