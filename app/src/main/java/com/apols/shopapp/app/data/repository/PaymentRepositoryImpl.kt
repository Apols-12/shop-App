package com.apols.shopapp.app.data.repository

import com.apols.shopapp.app.data.local.dao.PaymentDao
import com.apols.shopapp.app.data.local.entity.toDomain
import com.apols.shopapp.app.data.local.entity.toEntity
import com.apols.shopapp.app.domain.model.Payment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

class PaymentRepositoryImpl(private val paymentDao: PaymentDao): PaymentRepository {
    override fun obServeAll(): Flow<List<Payment>> =
        paymentDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun save(payment: Payment): Long =
        paymentDao.upsert(payment.toEntity())

    override suspend fun getLatest(): Payment? =
        paymentDao.getLatest()?.toDomain()

    override suspend fun isActive(): Boolean {
        val latest = getLatest() ?: return false
        return latest.endAt > Clock.System.now().toEpochMilliseconds()
    }

}