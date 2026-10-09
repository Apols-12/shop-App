package com.apols.shopapp.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.apols.shopapp.app.domain.model.Payment
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days


@Entity("payments")
data class PaymentEntity (
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val currency: String = "XAF",
    val createdAt: Long = Clock.System.now().toEpochMilliseconds(),
    val endAt: Long = Clock.System.now().plus(30.days).toEpochMilliseconds()
)

fun PaymentEntity.toDomain() =  Payment(
    id, amount, currency, createdAt, endAt
)

fun Payment.toEntity() = PaymentEntity(
    id, amount, currency, createdAt, endAt
)
