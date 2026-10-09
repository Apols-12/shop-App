package com.apols.shopapp.app.presentation.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apols.shopapp.app.data.repository.CustomerRepository
import com.apols.shopapp.app.data.repository.SalesRepository
import com.apols.shopapp.app.domain.model.Customer
import com.apols.shopapp.app.domain.model.Sale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CustomerDetailViewModel(
    private val customerRepository: CustomerRepository,
    private val salesRepository: SalesRepository
) : ViewModel() {

    private val _customer = MutableStateFlow<Customer?>(null)
    val customer: StateFlow<Customer?> = _customer.asStateFlow()

    private var purchaseHistoryFlowStarted = false
    private val _purchaseHistory = MutableStateFlow<List<Sale>>(emptyList())
    val purchaseHistory: StateFlow<List<Sale>> = _purchaseHistory.asStateFlow()

    fun load(customerId: Long) {
        viewModelScope.launch {
            _customer.value = customerRepository.getById(customerId)
        }
        if (!purchaseHistoryFlowStarted) {
            purchaseHistoryFlowStarted = true
            viewModelScope.launch {
                salesRepository.observeForCustomer(customerId)
                    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
                    .collect { _purchaseHistory.value = it }
            }
        }
    }
}
