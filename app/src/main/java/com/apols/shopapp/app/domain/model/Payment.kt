package com.apols.shopapp.app.domain.model

import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

data class Payment(
    val id: Long = 0,
    val amount: Double,
    val currency: String = "XAF",
    val createdAt: Long = Clock.System.now().toEpochMilliseconds(),
    val endAt: Long = Clock.System.now().plus(30.days).toEpochMilliseconds()
)
