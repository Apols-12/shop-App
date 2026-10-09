package com.apols.shopapp.app.domain.model

data class Supplier(
    val id: Long = 0,
    val name: String,
    val phone: String,
    val address: String? = null,
    val payableBalance: Double = 0.0
)
