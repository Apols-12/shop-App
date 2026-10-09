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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.toList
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

    val todayProfit = salesRepository.observeAll().map {
        it.filter { i ->
            Instant.fromEpochMilliseconds(i.timestamp).toLocalDateTime(TimeZone.UTC).date < Instant.fromEpochMilliseconds(System.currentTimeMillis()).toLocalDateTime(TimeZone.UTC).date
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

    val todaySellCount = salesRepository.observeAll().map {
        it.filter { i ->
            Instant.fromEpochMilliseconds(i.timestamp).toLocalDateTime(TimeZone.UTC).date < Instant.fromEpochMilliseconds(System.currentTimeMillis()).toLocalDateTime(TimeZone.UTC).date
        }.sumOf { s ->
            s.items.sumOf { item ->
                item.quantity
            }
        }
    }.stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), 0)

    /******************************************
    * Profit chart helper function            *
    * ****************************************/
    suspend fun getProfitChart(month: String) {
        _profitChart.value  = salesRepository.observeAll().toList().flatMap {
            it.groupBy { t -> Instant.fromEpochMilliseconds(t.timestamp).toLocalDateTime(TimeZone.UTC).date.month.name }.map { e ->
                e.key to e.value.sumOf { i ->
                    i.items.asFlow().map { item ->
                        viewModelScope.async {
                            val product = productRepository.getById(item.productId)
                            item.quantity * (product?.sellingPrice ?: 0.0) - item.quantity * (product?.costPrice ?: 0.0)
                        }.await()
                    }.toList().takeLast(month.toInt()).sum()
                }.toFloat()
            }
        }.toMap()
    }

    /*********************************************
    * Sell chart helper function                 *
    * *******************************************/
    suspend fun getSellCountChart(month: String) {
        _sellChart.value  = salesRepository.observeAll().toList().flatMap {
            it.groupBy { t -> Instant.fromEpochMilliseconds(t.timestamp).toLocalDateTime(TimeZone.UTC).date.month.name }.map { e ->
                e.key to e.value.sumOf { i ->
                    i.items.sumOf { e ->
                        e.quantity
                    }
                }.toFloat()
            }
        }.takeLast(month.toInt()).toMap()
    }

}