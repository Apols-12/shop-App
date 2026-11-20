package com.apols.shopapp.app.presentation.inventory

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.apols.shopapp.app.domain.model.Product
import com.apols.shopapp.app.presentation.common.components.ErrorDialog
import com.apols.shopapp.app.presentation.common.components.TakeProductPicture
import com.apols.shopapp.ui.theme.ShopManagerTheme
import io.github.vinceglb.filekit.dialogs.FileKitCameraFacing
import io.github.vinceglb.filekit.dialogs.compose.rememberCameraPickerLauncher
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

import androidx.compose.ui.res.stringResource
import com.apols.shopapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductScreen(
    productId: Long?,
    onDone: () -> Unit,
    onScanRequested: () -> Unit,
    scannedBarcode: String?,
    onScannedBarcodeConsumed: () -> Unit,
    viewModel: InventoryViewModel = koinViewModel()
) {
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("pcs") }
    var costPrice by remember { mutableStateOf("") }
    var sellingPrice by remember { mutableStateOf("") }
    var stockQty by remember { mutableStateOf("") }
    var reorderLevel by remember { mutableStateOf("5") }
    var loadedExisting by remember { mutableStateOf<Product?>(null) }
    val error by viewModel.error.collectAsState()
    val imgLoading by viewModel.imgUploading.collectAsState()

    LaunchedEffect(scannedBarcode) {
        if (scannedBarcode != null) {
            barcode = scannedBarcode
            onScannedBarcodeConsumed()
        }
    }

    LaunchedEffect(productId) {
        if (productId != null) {
            viewModel.getProduct(productId)?.let { p ->
                loadedExisting = p
                name = p.name
                sku = p.sku
                barcode = p.barcode ?: ""
                category = p.category
                unit = p.unit
                costPrice = p.costPrice.toString()
                sellingPrice = p.sellingPrice.toString()
                stockQty = p.stockQty.toString()
                reorderLevel = p.reorderLevel.toString()
            }
        }
    }

    fun save() {
        val product = Product(
            id = loadedExisting?.id ?: 0,
            name = name.trim(),
            sku = sku.trim(),
            barcode = barcode.trim().ifBlank { null },
            category = category.trim(),
            unit = unit.trim().ifBlank { "pcs" },
            costPrice = costPrice.toDoubleOrNull() ?: 0.0,
            sellingPrice = sellingPrice.toDoubleOrNull() ?: 0.0,
            stockQty = stockQty.toIntOrNull() ?: 0,
            reorderLevel = reorderLevel.toIntOrNull() ?: 5
        )
        viewModel.saveProduct(product) { onDone() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (productId == null) R.string.add_product else R.string.edit_product)) },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (loadedExisting != null) {
                        IconButton(onClick = {
                            scope.launch {
                                loadedExisting?.let { viewModel.deleteProduct(it) }
                                onDone()
                            }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete))
                        }

                        loadedExisting?.let {
                            if (imgLoading) {
                                Box(Modifier.size(25.dp)) {
                                    CircularProgressIndicator()
                                }
                            } else {
                                TakeProductPicture(onTake = { onDone() }, productId = it.id)
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(stringResource(R.string.product_name)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp))
            OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text(stringResource(R.string.sku)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp))
            OutlinedTextField(
                value = barcode,
                onValueChange = { barcode = it },
                label = { Text(stringResource(R.string.barcode_qr_optional)) },
                trailingIcon = {
                    IconButton(onClick = onScanRequested) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = stringResource(R.string.scan_barcode))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            )

            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text(stringResource(R.string.category)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp))
            OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text(stringResource(R.string.unit_placeholder)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = costPrice, onValueChange = { costPrice = it },
                    label = { Text(stringResource(R.string.cost_price)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = sellingPrice, onValueChange = { sellingPrice = it },
                    label = { Text(stringResource(R.string.selling_price)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = stockQty, onValueChange = { stockQty = it },
                    label = { Text(stringResource(R.string.stock_quantity)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = reorderLevel, onValueChange = { reorderLevel = it },
                    label = { Text(stringResource(R.string.reorder_level)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { save() },
                enabled = name.isNotBlank() && sku.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(if (productId == null) R.string.add_product else R.string.save_changes))
            }

            error?.let {
                ErrorDialog(it) { viewModel.clearError() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TestAddProductScreen() {
    val productId: Long? = null
    var name by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("pcs") }
    var costPrice by remember { mutableStateOf("") }
    var sellingPrice by remember { mutableStateOf("") }
    var stockQty by remember { mutableStateOf("") }
    var reorderLevel by remember { mutableStateOf("5") }
    var loadedExisting by remember { mutableStateOf<Product?>(Product(
        id = 2L,
        name = "Omo",
        sku = "A really good omo",
        barcode = "83737282920",
        category = "Detergent",
        costPrice = 50.0,
        sellingPrice = 100.0,
        stockQty = 100
    )) }

    val imgLoading by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (productId == null) "Add Product" else "Edit Product") },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (loadedExisting != null) {

                        loadedExisting?.let {
                            if (imgLoading) {
                                Box(Modifier.size(25.dp)) {
                                    CircularProgressIndicator()
                                }
                            } else {
                                TestTakePicture()
                            }
                        }

                        IconButton(onClick = {

                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }

                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp))
            OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text("SKU") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp))
            OutlinedTextField(
                value = barcode,
                onValueChange = { barcode = it },
                label = { Text("Barcode / QR code (optional)") },
                trailingIcon = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan barcode")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            )

            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp))
            OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit (pcs, kg, box...)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = costPrice, onValueChange = { costPrice = it },
                    label = { Text("Cost price") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = sellingPrice, onValueChange = { sellingPrice = it },
                    label = { Text("Selling price") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = stockQty, onValueChange = { stockQty = it },
                    label = { Text("Stock quantity") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = reorderLevel, onValueChange = { reorderLevel = it },
                    label = { Text("Reorder level") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {  },
                enabled = name.isNotBlank() && sku.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (productId == null) "Add Product" else "Save Changes")
            }
        }
    }
}

@Composable
private fun TestTakePicture() {
    val scope = rememberCoroutineScope()
    Column {
        val launcher = rememberCameraPickerLauncher { file ->
            scope.launch {

            }
        }

        IconButton(
            onClick = { launcher.launch(cameraFacing = FileKitCameraFacing.Back)}
        ) {
            Icon(Icons.Outlined.AddAPhoto, contentDescription = "Add a photo")
        }
    }

}


@Preview
@Composable
private fun AddProductScreenPreview() {
    ShopManagerTheme {
        TestAddProductScreen()
    }
}