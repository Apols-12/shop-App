package com.apols.shopapp.app.presentation.statistic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apols.shopapp.app.data.repository.ProductRepository
import com.apols.shopapp.app.data.repository.SalesRepository
import com.apols.shopapp.app.domain.model.Product
import com.apols.shopapp.app.domain.model.Sale
import kotlinx.coroutines.flow.*
import kotlinx.datetime.*
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlin.time.Clock
import kotlin.time.Instant

class StatisticViewModel1(
    private val salesRepository: SalesRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val zone: TimeZone get() = TimeZone.currentSystemDefault()

    /************************************************************************************
     * Single source of truth: observe the DB ONCE, share it with every stat            *
     * **********************************************************************************/
    private val sales: StateFlow<List<Sale>> = salesRepository.observeAll()
        // .catch { e -> log(e); emit(emptyList()) }   // don't fail silently
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Distinct products of the current sales, resolved once per emission (no N+1). */
    private val products: StateFlow<Map<Long, Product?>> = sales
        .map { list ->
            list.asSequence()
                .flatMap { it.items.asSequence() }
                .map { it.productId }
                .distinct()
                .toList()
                .associateWith { id -> productRepository.getById(id) }   // suspend is fine here
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    /************************************************************************************
     * Totals                                                                           *
     * **********************************************************************************/
    val totalProfit: StateFlow<Double> =
        combine(sales, products) { s, p -> s.sumOf { it.profit(p) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    val todayProfit: StateFlow<Double> =
        combine(sales, products) { s, p ->
            val today = Clock.System.now().toLocalDateTime(zone).date
            s.filter { it.date(zone) == today }.sumOf { it.profit(p) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    val totalSellCount: StateFlow<Int> =
        sales.map { s -> s.sumOf { it.totalQuantity } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val todaySellCount: StateFlow<Int> =
        sales.map { s ->
            val today = Clock.System.now().toLocalDateTime(zone).date
            s.filter { it.date(zone) == today }.sumOf { it.totalQuantity }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    /************************************************************************************
     * Charts: derived, so they update when sales change — no toList(), no hangs        *
     * **********************************************************************************/
    private val monthWindow = MutableStateFlow(DEFAULT_MONTHS)   // e.g. 12

    val sellChart: StateFlow<Map<String, Float>> =
        combine(sales, monthWindow) { s, n ->
            s.monthly(zone) { it.totalQuantity.toFloat() }
                .takeLast(n)
                .associate { it.month.label() to it.value }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val profitChart: StateFlow<Map<String, Float>> =
        combine(sales, products, monthWindow) { s, p, n ->
            s.monthly(zone) { it.profit(p).toFloat() }
                .takeLast(n)
                .associate { it.month.label() to it.value }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    /** Kept for the existing UI. Safe for any input: never throws, never empties the chart. */
    fun getProfitChart(month: String) {
        monthWindow.value = month.toIntOrNull()?.coerceIn(1, 120) ?: DEFAULT_MONTHS
    }

    fun getSellCountChart(month: String) {
        monthWindow.value = month.toIntOrNull()?.coerceIn(1, 120) ?: DEFAULT_MONTHS
    }

    /************************************************************************************
     * Helpers                                                                          *
     * **********************************************************************************/
    private data class MonthPoint(val month: LocalDate, val value: Float)

    private val Sale.totalQuantity: Int
        get() = items.sumOf { it.quantity }

    private fun Sale.date(zone: TimeZone): LocalDate =
        Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(zone).date

    private fun Sale.profit(products: Map<Long, Product?>): Double =
        items.sumOf { item ->
            val p = products[item.productId]
            item.quantity * ((p?.sellingPrice ?: 0.0) - (p?.costPrice ?: 0.0))
        }

    /** Groups by calendar month (year + month, not just month name), oldest → newest. */
    private fun List<Sale>.monthly(
        zone: TimeZone,
        value: (Sale) -> Float
    ): List<MonthPoint> =
        groupBy { sale ->
            val d = sale.date(zone)
            LocalDate(d.year, d.month.number, 1)          // keeps the year, sorts correctly
        }.map { (month, sales) ->
            MonthPoint(month, sales.sumOf { it.totalAmount }.toFloat())
        }.sortedBy { it.month }  // then takeLast(n) = latest n months

    private fun LocalDate.label(): String =
        "${month.name.lowercase().replaceFirstChar { it.uppercase() }} $year"   // "Jan 2025"

    private companion object { const val DEFAULT_MONTHS = 12 }
}