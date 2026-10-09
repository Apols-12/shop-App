package com.apols.shopapp.app.domain.model

data class Purchase(
    val id: Long = 0,
    val supplierId: Long,
    val productId: Long,
    val quantity: Int,
    val costPrice: Double,
    val timestamp: Long = System.currentTimeMillis()
) {
    val total: Double get() = quantity * costPrice
}
