package com.apols.shopapp.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.apols.shopapp.app.domain.model.Purchase

@Entity(tableName = "purchases")
data class PurchaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val supplierId: Long,
    val productId: Long,
    val quantity: Int,
    val costPrice: Double,
    val timestamp: Long
)

fun PurchaseEntity.toDomain() = Purchase(id, supplierId, productId, quantity, costPrice, timestamp)
fun Purchase.toEntity() = PurchaseEntity(id, supplierId, productId, quantity, costPrice, timestamp)
