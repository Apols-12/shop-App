package com.apols.shopapp.app.domain.model

data class Product(
    val id: Long = 0,
    val name: String,
    val sku: String,
    val barcode: String? = null,
    val category: String,
    val imgUrl: String? = null,
    val unit: String = "pcs",
    val costPrice: Double,
    val sellingPrice: Double,
    val stockQty: Int,
    val reorderLevel: Int = 5
) {
    val isLowStock: Boolean get() = stockQty <= reorderLevel
}
