package com.apols.shopapp.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apols.shopapp.app.data.repository.CustomerRepository
import com.apols.shopapp.app.data.repository.ProductRepository
import com.apols.shopapp.app.data.repository.SalesRepository
import com.apols.shopapp.app.data.repository.SupplierRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

data class HomeUiState(
    val totalProductsCount: Int = 0,
    val lowStockCount: Int = 0,
    val todaySalesCount: Int = 0,
    val todayRevenue: Double = 0.0,
    val totalCustomersCount: Int = 0,
    val totalSuppliersCount: Int = 0
)

class HomeViewModel(
    private val productRepository: ProductRepository,
    private val salesRepository: SalesRepository,
    private val customerRepository: CustomerRepository,
    private val supplierRepository: SupplierRepository
) : ViewModel() {

    private val zone = TimeZone.currentSystemDefault()

    val uiState: StateFlow<HomeUiState> = combine(
        productRepository.observeAll(),
        productRepository.observeLowStock(),
        salesRepository.observeAll(),
        customerRepository.observeAll(),
        supplierRepository.observeAll()
    ) { products, lowStock, sales, customers, suppliers ->
        val today = Clock.System.now().toLocalDateTime(zone).date
        val todaySalesList = sales.filter {
            Instant.fromEpochMilliseconds(it.timestamp).toLocalDateTime(zone).date == today
        }
        val todayRevenue = todaySalesList.sumOf { it.totalAmount }
        val todaySalesCount = todaySalesList.sumOf { sale -> sale.items.sumOf { it.quantity } }

        HomeUiState(
            totalProductsCount = products.size,
            lowStockCount = lowStock.size,
            todaySalesCount = todaySalesCount,
            todayRevenue = todayRevenue,
            totalCustomersCount = customers.size,
            totalSuppliersCount = suppliers.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )
}
