package com.apols.shopapp.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.apols.shopapp.app.domain.model.Supplier

@Entity(tableName = "suppliers")
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val address: String?,
    val payableBalance: Double
)

fun SupplierEntity.toDomain() = Supplier(id, name, phone, address, payableBalance)
fun Supplier.toEntity() = SupplierEntity(id, name, phone, address, payableBalance)
