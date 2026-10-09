package com.apols.shopapp.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.apols.shopapp.app.domain.model.Product

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sku: String,
    val barcode: String?,
    val category: String,
    val imgUrl: String?,
    val unit: String,
    val costPrice: Double,
    val sellingPrice: Double,
    val stockQty: Int,
    val reorderLevel: Int
)

fun ProductEntity.toDomain() = Product(
    id, name, sku, barcode, category, imgUrl, unit, costPrice, sellingPrice, stockQty, reorderLevel
)

fun Product.toEntity() = ProductEntity(
    id, name, sku, barcode, category, imgUrl, unit, costPrice, sellingPrice, stockQty, reorderLevel
)
