package com.apols.shopapp.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.apols.shopapp.app.domain.model.Customer

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val address: String?,
    val outstandingDue: Double,
    val loyaltyPoints: Int = 0
)

fun CustomerEntity.toDomain() = Customer(id, name, phone, address, outstandingDue, loyaltyPoints)
fun Customer.toEntity() = CustomerEntity(id, name, phone, address, outstandingDue, loyaltyPoints)
