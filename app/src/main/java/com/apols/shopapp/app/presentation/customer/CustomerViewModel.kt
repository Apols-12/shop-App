package com.apols.shopapp.app.presentation.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apols.shopapp.app.data.repository.CustomerRepository
import com.apols.shopapp.app.domain.model.Customer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CustomerViewModel(private val repository: CustomerRepository) : ViewModel() {

    val customers: StateFlow<List<Customer>> =
        repository.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _error: MutableStateFlow<String?> = MutableStateFlow(null)
    val error = _error.asStateFlow()


    fun saveCustomer(customer: Customer, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.save(customer)
            onSaved()
        }
    }

    fun setError(error: String) {
        _error.value = error
    }

    fun clearError() {
        _error.value = null
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch { repository.delete(customer) }
    }

    /** Record a payment against a customer's outstanding due (negative delta reduces due). */
    fun recordPayment(customerId: Long, amount: Double) {
        viewModelScope.launch {
            val customerBalance = repository.getById(customerId)?.outstandingDue
            _error.value = null
            if (customerBalance != null) {
                val canPayBalance = customerBalance >= amount
                if (canPayBalance) {
                    repository.adjustDue(customerId, -amount)
                } else {
                    setError("Error customer balance is less than the amount, please check and try again.")
                }
            } else {
                setError("Error there is no due balance, or the provided amount is greater than due balance.")
            }
        }
    }

    /** Add a new due, e.g. for a credit sale. */
    fun addDue(customerId: Long, amount: Double) {
        viewModelScope.launch { repository.adjustDue(customerId, amount) }
    }

}
