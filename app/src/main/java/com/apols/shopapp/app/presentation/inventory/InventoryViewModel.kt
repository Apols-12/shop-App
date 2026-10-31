package com.apols.shopapp.app.presentation.inventory

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apols.shopapp.app.data.repository.ProductRepository
import com.apols.shopapp.app.domain.model.Product
import io.github.vinceglb.filekit.ImageFormat
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.compose.util.encodeToByteArray
import io.github.vinceglb.filekit.dialogs.compose.util.toImageBitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.absolutePath
import io.github.vinceglb.filekit.delete
import io.github.vinceglb.filekit.dialogs.FileKitOpenCameraSettings
import io.github.vinceglb.filekit.dialogs.openCameraPicker
import io.github.vinceglb.filekit.filesDir
import io.github.vinceglb.filekit.write
import kotlin.uuid.Uuid

/*
data class InventoryUiState(
    val products: List<Product> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false
)
*/

class InventoryViewModel(private val repository: ProductRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    val products: StateFlow<List<Product>> =
        repository.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStockProducts: StateFlow<List<Product>> =
        repository.observeLowStock().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun setError(error: String) {
        _error.value = error
    }

    fun clearError() {
        _error.value = null
    }

    fun saveProduct(product: Product, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.save(product)
            onSaved()
        }
    }

    fun addImgUrl(path: String, product: Product, onSaved: () -> Unit) {
        viewModelScope.launch {
            val updatedProduct = product.copy(imgUrl = path)
            repository.save(updatedProduct)
            onSaved()
        }
    }

    fun takePicture(context: Context, productId: Long, onTake: () -> Unit) {
        val packageName = context.packageName
        val destinationFile = PlatformFile(FileKit.filesDir, "${Uuid.random()}.png")
        viewModelScope.launch {
            try {
                val file = FileKit.openCameraPicker(
                    openCameraSettings = FileKitOpenCameraSettings(
                        authority = "$packageName.fileprovider"
                    )
                )
                Log.d("Picture", "Taking picture")

                if (file != null) {
                    Log.d("Picture", "Picture captured and it is not null")
                    val product = getProduct(productId)
                    if (product != null) {
                        Log.d("Product", "Product not null")
                        product.imgUrl?.let { oldImg ->
                            Log.d("ImageUrl", "There is an old image, deleting image")
                            PlatformFile(oldImg).delete()
                            Log.d("ImageUrl", "Old image deleted")
                        }
                        Log.d("ImageByte", "Encoding image bytes to png")
                        val bytes = file.toImageBitmap().encodeToByteArray(ImageFormat.PNG)
                        Log.d("Image", "Writing image to destination path")
                        destinationFile.write(bytes)
                        addImgUrl(destinationFile.absolutePath(), product) { onTake() }
                        Log.d("AddingImage", "Image url added to product")
                    } else {
                        setError("Error: product doesn't exist")
                        Log.d("Error", "Product not found")
                    }
                } else {
                    setError("Error: failed to add product's image")
                    Log.d("Error", "Failed to add image to product")
                }
            } catch (e: Exception) {
                Log.e("InventoryViewModel", "Exception while taking picture", e)
                setError("Error: ${e.localizedMessage ?: "Failed to take picture"}")
            }
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch { repository.delete(product) }
    }

    fun adjustStock(productId: Long, delta: Int) {
        viewModelScope.launch { repository.adjustStock(productId, delta) }
    }

    suspend fun getProduct(id: Long): Product? = repository.getById(id)
}
