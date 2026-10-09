package com.apols.shopapp.app.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation
import com.apols.shopapp.app.domain.model.Sale
import com.apols.shopapp.app.domain.model.SaleItem

data class SaleWithItems(
    @Embedded val sale: SaleEntity,
    @Relation(parentColumn = "id", entityColumn = "saleId")
    val items: List<SaleItemEntity>
)

fun SaleWithItems.toDomain() = Sale(
    id = sale.id,
    customerId = sale.customerId,
    items = items.map {
        SaleItem(it.id, it.saleId, it.productId, it.productName, it.quantity, it.unitPrice)
    },
    totalAmount = sale.totalAmount,
    amountPaid = sale.amountPaid,
    timestamp = sale.timestamp
)
