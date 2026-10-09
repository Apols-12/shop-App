package com.apols.shopapp.app.presentation.sales

import androidx.compose.ui.graphics.ImageBitmap
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apols.shopapp.app.data.repository.CustomerRepository
import com.apols.shopapp.app.data.repository.ProductRepository
import com.apols.shopapp.app.data.repository.SalesRepository
import com.apols.shopapp.app.domain.model.Customer
import com.apols.shopapp.app.domain.model.Product
import com.apols.shopapp.app.domain.model.Sale
import com.apols.shopapp.app.domain.model.SaleItem
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.compose.util.toImageBitmap
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class CartLine(val product: Product, val quantity: Int) {
    val lineTotal: Double get() = product.sellingPrice * quantity
}

data class SellUiState(
    val cart: List<CartLine> = emptyList(),
    val selectedCustomer: Customer? = null,
    val amountPaid: String = "",
    val lastError: String? = null,
    val checkoutComplete: Boolean = false
) {
    val total: Double get() = cart.sumOf { it.lineTotal }
}

class SellProductViewModel(
    private val salesRepository: SalesRepository,
    private val productRepository: ProductRepository,
    private val customerRepository: CustomerRepository
) : ViewModel() {

    val allProducts: StateFlow<List<Product>> =
        productRepository.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /*val allPurchases: StateFlow<List<Sale>> =
        salesRepository.observeAll().stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), emptyList())
*/
    val allCustomers: StateFlow<List<Customer>> =
        customerRepository.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(SellUiState())
    val uiState: StateFlow<SellUiState> = _uiState

    fun selectCustomer(customer: Customer?) {
        _uiState.value = _uiState.value.copy(selectedCustomer = customer)
    }


    fun addToCart(product: Product, quantity: Int = 1) {
        if (quantity <= 0) return
        val current = _uiState.value.cart.toMutableList()
        val idx = current.indexOfFirst { it.product.id == product.id }
        val availableStock = product.stockQty
        val existingQty = if (idx >= 0) current[idx].quantity else 0

        if (existingQty + quantity > availableStock) {
            _uiState.value = _uiState.value.copy(lastError = "Only $availableStock ${product.unit} of ${product.name} in stock")
            return
        }

        if (idx >= 0) {
            current[idx] = current[idx].copy(quantity = existingQty + quantity)
        } else {
            current.add(CartLine(product, quantity))
        }
        _uiState.value = _uiState.value.copy(cart = current, lastError = null)
    }

    /** Used by the barcode/QR scanner: looks up a product by scanned code and adds one unit. */
    fun addByBarcode(code: String) {
        viewModelScope.launch {
            val product = productRepository.getByBarcode(code)
            if (product == null) {
                _uiState.value = _uiState.value.copy(lastError = "No product matches scanned code: $code")
            } else {
                addToCart(product, 1)
            }
        }
    }

    fun updateQuantity(productId: Long, quantity: Int) {
        val current = _uiState.value.cart.toMutableList()
        val idx = current.indexOfFirst { it.product.id == productId }
        if (idx < 0) return
        if (quantity <= 0) {
            current.removeAt(idx)
        } else if (quantity <= current[idx].product.stockQty) {
            current[idx] = current[idx].copy(quantity = quantity)
        } else {
            _uiState.value = _uiState.value.copy(lastError = "Only ${current[idx].product.stockQty} in stock")
            return
        }
        _uiState.value = _uiState.value.copy(cart = current, lastError = null)
    }

    fun removeFromCart(productId: Long) {
        _uiState.value = _uiState.value.copy(
            cart = _uiState.value.cart.filterNot { it.product.id == productId }
        )
    }

    fun onAmountPaidChanged(value: String) {
        _uiState.value = _uiState.value.copy(amountPaid = value)
    }

    fun checkout() {
        val state = _uiState.value
        if (state.cart.isEmpty()) {
            _uiState.value = state.copy(lastError = "Cart is empty")
            return
        }
        val paid = state.amountPaid.toDoubleOrNull() ?: state.total
        if (paid < state.total && state.selectedCustomer == null) {
            _uiState.value = state.copy(lastError = "Select a customer to record a partial/credit payment")
            return
        }

        viewModelScope.launch {
            salesRepository.checkout(
                Sale(
                    customerId = state.selectedCustomer?.id,
                    items = state.cart.map {
                        SaleItem(
                            productId = it.product.id,
                            productName = it.product.name,
                            quantity = it.quantity,
                            unitPrice = it.product.sellingPrice
                        )
                    },
                    totalAmount = state.total,
                    amountPaid = paid
                )
            )
            _uiState.value = SellUiState(checkoutComplete = true)
        }
    }

    suspend fun getImageBitMap(file: String): PlatformFile {
        return viewModelScope.async {
            val javaFile = file.toUri()
            PlatformFile(javaFile)
        }.await()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(lastError = null)
    }
}
