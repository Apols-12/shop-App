package com.apols.shopapp.app.presentation.supplier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apols.shopapp.app.data.repository.ProductRepository
import com.apols.shopapp.app.data.repository.SupplierRepository
import com.apols.shopapp.app.domain.model.Purchase
import com.apols.shopapp.app.domain.model.Supplier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SupplierViewModel(
    private val supplierRepository: SupplierRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    val suppliers: StateFlow<List<Supplier>> =
        supplierRepository.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

/*
    val purchases: StateFlow<List<Purchase>> =
        supplierRepository.observePurchases().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
*/

    private val _error: MutableStateFlow<String?> = MutableStateFlow(null)
    val error = _error.asStateFlow()

    /******************************************************************
    * Save supplier                                                   *
    * *****************************************************************/
    fun saveSupplier(supplier: Supplier, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            supplierRepository.save(supplier)
            onSaved()
        }
    }

    /*****************************************************************
    * Delete supplier                                                *
    * ****************************************************************/
    fun deleteSupplier(supplier: Supplier) {
        viewModelScope.launch { supplierRepository.delete(supplier) }
    }

    /****************************************************************************************
     * Records a purchase order received from a supplier: logs the purchase,                *
     * increases stock for the product, and adds the cost to the supplier's payable balance.*
     ****************************************************************************************/
    fun recordPurchase(purchase: Purchase) {
        viewModelScope.launch {
            supplierRepository.recordPurchase(purchase)
            productRepository.adjustStock(purchase.productId, purchase.quantity)
            supplierRepository.adjustBalance(purchase.supplierId, purchase.total)
        }
    }

     /********************************************
     * Add supplier due balance                  *
     * ******************************************/
    fun addDue(supplierId: Long, amount: Double) {
        viewModelScope.launch { supplierRepository.adjustBalance(supplierId, amount) }
    }

    /************************************************************
     * Settle balance, but first check if there is a due balance*
     * and if so settle else don't.                             *
     * *********************************************************/
    fun settleSupplierBalance(supplierId: Long, amount: Double) {
        viewModelScope.launch {
            _error.value = null
            val supplierBalance = supplierRepository.getById(supplierId)?.payableBalance
            if (supplierBalance != null) {
                val canPayBalance = supplierBalance >= amount
                if (canPayBalance) {
                    supplierRepository.adjustBalance(supplierId, -amount)
                }
            } else {
               _error.value = "Error there is no due balance, or the provided amount is greater than due balance"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
