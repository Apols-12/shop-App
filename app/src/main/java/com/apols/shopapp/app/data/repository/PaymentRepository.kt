package com.apols.shopapp.app.data.repository

import com.apols.shopapp.app.domain.model.Payment
import kotlinx.coroutines.flow.Flow

interface PaymentRepository {
    fun obServeAll(): Flow<List<Payment>>

    suspend fun save(payment: Payment): Long

    suspend fun getLatest(): Payment?

    suspend fun isActive(): Boolean
}