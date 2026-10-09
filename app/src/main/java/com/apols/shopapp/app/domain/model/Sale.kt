package com.apols.shopapp.app.domain.model

/** A completed sale transaction (the "Sell Product" flow). */
data class Sale(
    val id: Long = 0,
    val customerId: Long?,       // null = walk-in / no customer attached
    val items: List<SaleItem>,
    val totalAmount: Double,
    val amountPaid: Double,      // if < totalAmount, the remainder is added to customer's due
    val timestamp: Long = System.currentTimeMillis()
) {
    val balanceDue: Double get() = (totalAmount - amountPaid).coerceAtLeast(0.0)
}

data class SaleItem(
    val id: Long = 0,
    val saleId: Long = 0,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double
) {
    val lineTotal: Double get() = quantity * unitPrice
}
