package com.apols.shopapp.app.domain.model

data class Customer(
    val id: Long = 0,
    val name: String,
    val phone: String,
    val address: String? = null,
    val outstandingDue: Double = 0.0,
    val loyaltyPoints: Int = 0
)
