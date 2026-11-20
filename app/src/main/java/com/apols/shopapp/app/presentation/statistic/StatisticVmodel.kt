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

    val monthlyProfit: StateFlow<Double> =
        combine(sales, products) { s, p ->
            val today = Clock.System.now().toLocalDateTime(zone).date
            s.filter {
                val d = it.date(zone)
                d.year == today.year && d.month == today.month
            }.sumOf { it.profit(p) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    val totalSellCount: StateFlow<Int> =
        sales.map { s -> s.sumOf { it.totalQuantity } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val monthlySellCount: StateFlow<Int> =
        sales.map { s ->
            val today = Clock.System.now().toLocalDateTime(zone).date
            s.filter {
                val d = it.date(zone)
                d.year == today.year && d.month == today.month
            }.sumOf { it.totalQuantity }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    /************************************************************************************
     * Charts: derived, so they update when sales change — no toList(), no hangs        *
     * **********************************************************************************/
    private val dayWindow = MutableStateFlow(DEFAULT_DAYS)   // e.g. 7 days

    val sellChart: StateFlow<Map<String, Float>> =
        combine(sales, dayWindow) { s, n ->
            s.daily(zone, n) { it.totalQuantity.toFloat() }
                .associate { it.date.label() to it.value }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val profitChart: StateFlow<Map<String, Float>> =
        combine(sales, products, dayWindow) { s, p, n ->
            s.daily(zone, n) { it.profit(p).toFloat() }
                .associate { it.date.label() to it.value }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    fun getProfitChart(days: String) {
        dayWindow.value = days.toIntOrNull()?.coerceIn(1, 365) ?: DEFAULT_DAYS
    }

    fun getSellCountChart(days: String) {
        dayWindow.value = days.toIntOrNull()?.coerceIn(1, 365) ?: DEFAULT_DAYS
    }

    /************************************************************************************
     * Helpers                                                                          *
     * **********************************************************************************/
    private data class DayPoint(val date: LocalDate, val value: Float)

    private val Sale.totalQuantity: Int
        get() = items.sumOf { it.quantity }

    private fun Sale.date(zone: TimeZone): LocalDate =
        Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(zone).date

    private fun Sale.profit(products: Map<Long, Product?>): Double =
        items.sumOf { item ->
            val p = products[item.productId]
            item.quantity * ((p?.sellingPrice ?: 0.0) - (p?.costPrice ?: 0.0))
        }

    /** Groups by calendar day for the last N days, filling missing days with 0. */
    private fun List<Sale>.daily(
        zone: TimeZone,
        daysCount: Int,
        value: (Sale) -> Float
    ): List<DayPoint> {
        val today = Clock.System.now().toLocalDateTime(zone).date
        val todayEpoch = today.toEpochDays()
        val startEpoch = todayEpoch - daysCount + 1

        val salesByDate = groupBy { it.date(zone) }
            .mapValues { (_, sales) -> sales.sumOf { value(it).toDouble() }.toFloat() }

        val points = mutableListOf<DayPoint>()
        for (epoch in startEpoch..todayEpoch) {
            val d = LocalDate.fromEpochDays(epoch)
            val sum = salesByDate[d] ?: 0f
            points.add(DayPoint(d, sum))
        }
        return points
    }

    private fun LocalDate.label(): String =
        "${month.name.lowercase().replaceFirstChar { it.uppercase() }} $day"   // e.g. "Jan 15"

    private companion object { const val DEFAULT_DAYS = 7 }
}
