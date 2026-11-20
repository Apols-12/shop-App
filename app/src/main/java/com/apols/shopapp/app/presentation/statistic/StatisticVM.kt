package com.apols.shopapp.app.presentation.statistic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apols.shopapp.app.data.repository.ProductRepository
import com.apols.shopapp.app.data.repository.SalesRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.toList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

class StatisticViewModel(
    private val salesRepository: SalesRepository,
    private val productRepository: ProductRepository
): ViewModel() {

    /************************************************************************************
    * Sell chart data(sell count chart)                                                 *
    * **********************************************************************************/
    private val _sellChart = MutableStateFlow<Map<String, Float>>(emptyMap())
    val sellChart = _sellChart.asStateFlow()

    /**************************************************************************************
    * Profit chart data(profit chart)                                                     *
    * ************************************************************************************/
    private val _profitChart = MutableStateFlow<Map<String, Float>>(emptyMap())
    val profitChart = _profitChart.asStateFlow()

    val totalProfit = salesRepository.observeAll().map {
        it.sumOf { i ->
            i.items.asFlow().map { item ->
                viewModelScope.async {
                    val product = productRepository.getById(item.productId)
                    item.quantity * (product?.sellingPrice ?: 0.0) - item.quantity * (product?.costPrice ?: 0.0)
                }.await()
            }.toList().sum()
        }
    }.stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), 0.0)

    val monthlyProfit = salesRepository.observeAll().map { salesList ->
        val today = Instant.fromEpochMilliseconds(System.currentTimeMillis()).toLocalDateTime(TimeZone.UTC).date
        salesList.filter { i ->
            val d = Instant.fromEpochMilliseconds(i.timestamp).toLocalDateTime(TimeZone.UTC).date
            d.year == today.year && d.month == today.month
        }.sumOf { i ->
            i.items.asFlow().map { item ->
                viewModelScope.async {
                    val product = productRepository.getById(item.productId)
                    item.quantity * (product?.sellingPrice ?: 0.0) - item.quantity * (product?.costPrice ?: 0.0)
                }.await()
            }.toList().sum()
        }
    }.stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), 0.0)

    val totalSellCount = salesRepository.observeAll().map {
        it.sumOf { s ->
            s.items.sumOf { item ->
                item.quantity
            }
        }
    }.stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), 0)

    val monthlySellCount = salesRepository.observeAll().map { salesList ->
        val today = Instant.fromEpochMilliseconds(System.currentTimeMillis()).toLocalDateTime(TimeZone.UTC).date
        salesList.filter { i ->
            val d = Instant.fromEpochMilliseconds(i.timestamp).toLocalDateTime(TimeZone.UTC).date
            d.year == today.year && d.month == today.month
        }.sumOf { s ->
            s.items.sumOf { item ->
                item.quantity
            }
        }
    }.stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), 0)

    /******************************************
    * Profit chart helper function            *
    * ****************************************/
    suspend fun getProfitChart(days: String) {
        val count = days.toIntOrNull()?.coerceIn(1, 365) ?: 7
        val today = Instant.fromEpochMilliseconds(System.currentTimeMillis()).toLocalDateTime(TimeZone.UTC).date
        val todayEpoch = today.toEpochDays()
        val startEpoch = todayEpoch - count + 1

        val allSales = salesRepository.observeAll().first()
        val salesByDate = allSales.groupBy {
            Instant.fromEpochMilliseconds(it.timestamp).toLocalDateTime(TimeZone.UTC).date
        }.mapValues { (_, sales) ->
            sales.sumOf { i ->
                i.items.asFlow().map { item ->
                    viewModelScope.async {
                        val product = productRepository.getById(item.productId)
                        item.quantity * (product?.sellingPrice ?: 0.0) - item.quantity * (product?.costPrice ?: 0.0)
                    }.await()
                }.toList().sum()
            }.toFloat()
        }

        val map = LinkedHashMap<String, Float>()
        for (epoch in startEpoch..todayEpoch) {
            val d = LocalDate.fromEpochDays(epoch)
            val label = "${d.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${d.day}"
            map[label] = salesByDate[d] ?: 0f
        }
        _profitChart.value = map
    }

    /*********************************************
    * Sell chart helper function                 *
    * *******************************************/
    suspend fun getSellCountChart(days: String) {
        val count = days.toIntOrNull()?.coerceIn(1, 365) ?: 7
        val today = Instant.fromEpochMilliseconds(System.currentTimeMillis()).toLocalDateTime(TimeZone.UTC).date
        val todayEpoch = today.toEpochDays()
        val startEpoch = todayEpoch - count + 1

        val allSales = salesRepository.observeAll().first()
        val salesByDate = allSales.groupBy {
            Instant.fromEpochMilliseconds(it.timestamp).toLocalDateTime(TimeZone.UTC).date
        }.mapValues { (_, sales) ->
            sales.sumOf { s -> s.items.sumOf { it.quantity } }.toFloat()
        }

        val map = LinkedHashMap<String, Float>()
        for (epoch in startEpoch..todayEpoch) {
            val d = LocalDate.fromEpochDays(epoch)
            val label = "${d.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${d.day}"
            map[label] = salesByDate[d] ?: 0f
        }
        _sellChart.value = map
    }
}
