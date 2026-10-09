package com.apols.shopapp.app.presentation.sales

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import coil3.compose.AsyncImage
import com.apols.shopapp.app.domain.model.Customer
import com.apols.shopapp.app.domain.model.Product
import com.apols.shopapp.app.presentation.common.components.CartSummary
import com.apols.shopapp.app.presentation.common.components.ErrorDialog
import com.apols.shopapp.app.presentation.common.components.SearchField
import com.apols.shopapp.app.presentation.navigation.bottomTabs
import com.apols.shopapp.ui.theme.ShopManagerTheme
import io.github.vinceglb.filekit.PlatformFile
import org.koin.androidx.compose.koinViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellProductScreen(
    navController: NavController,
    preselectedCustomerId: Long?,
    onBack: () -> Unit,
    onScanRequested: () -> Unit,
    onCheckoutComplete: () -> Unit,
    scannedBarcode: String?,
    onScannedBarcodeConsumed: () -> Unit,
    viewModel: SellProductViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val products by viewModel.allProducts.collectAsState()
    val customers by viewModel.allCustomers.collectAsState()
    var productQuery by remember { mutableStateOf("") }
    var openCart by remember { mutableStateOf(false) }

    // Preselect a customer when navigating in from their detail screen
    LaunchedEffect(preselectedCustomerId, customers) {
        if (preselectedCustomerId != null && uiState.selectedCustomer == null) {
            customers.firstOrNull { it.id == preselectedCustomerId }?.let { viewModel.selectCustomer(it) }
        }
    }

    LaunchedEffect(uiState.checkoutComplete) {
        if (uiState.checkoutComplete) onCheckoutComplete()
    }

    // Consume a barcode scanned via the scanner screen
    LaunchedEffect(scannedBarcode) {
        if (scannedBarcode != null) {
            viewModel.addByBarcode(scannedBarcode)
            onScannedBarcodeConsumed()
        }
    }

    val filteredProducts = remember(products, productQuery) {
        if (productQuery.isBlank()) products
        else products.filter { it.name.contains(productQuery, true) || it.sku.contains(productQuery, true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Sale") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    IconButton(onClick = { openCart = true }) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                    }
                }
            )
        },
        bottomBar = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = backStackEntry?.destination
            val onTopLevel = currentDestination?.hierarchy?.any { dest ->
                bottomTabs.any { it.route == dest.route }
            } == true

            if (onTopLevel) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val selected = currentDestination.hierarchy.any { it.route == tab.route }
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->

        Column(Modifier.padding(padding).fillMaxSize()) {

            LazyColumn(Modifier.weight(1f)) {
                item { SearchField(query = productQuery, onQueryChange = { productQuery = it }, onScan = { onScanRequested() }, placeholder = "Search products to add") }

                item {  HorizontalDivider() }

                item {
                    CustomerPicker(
                    customers = customers,
                    selected = uiState.selectedCustomer,
                    onSelect = viewModel::selectCustomer)
                }

                item { Spacer(Modifier.height(20.dp)) }

                items(filteredProducts, key = { it.id }) { product ->
                    ProductPick(product = product, onAdd = { viewModel.addToCart(product) })
                    Spacer(Modifier.height(5.dp))
                }
            }

            if (openCart) {
                CartSummary(
                    cart = uiState.cart,
                    total = uiState.total,
                    amountPaid = uiState.amountPaid,
                    onAmountPaidChanged = viewModel::onAmountPaidChanged,
                    onQuantityChange = viewModel::updateQuantity,
                    onRemove = viewModel::removeFromCart,
                    onDismiss = { openCart = false },
                    onCheckout = viewModel::checkout
                )
            }

            uiState.lastError?.let { error ->
                ErrorDialog(error, onDismiss = { viewModel.clearError() })
            }
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerPicker(customers: List<Customer>, selected: Customer?, onSelect: (Customer?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        OutlinedTextField(
            value = selected?.name ?: "Walk-in customer (no ledger)",
            onValueChange = {},
            readOnly = true,
            label = { Text("Customer") },
            shape = RoundedCornerShape(24.dp),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = RoundedCornerShape(24.dp)
        ) {
            DropdownMenuItem(text = { Text("Walk-in customer (no ledger)") }, onClick = { onSelect(null); expanded = false })
            customers.forEach { customer ->
                DropdownMenuItem(text = { Text("${customer.name} — ${customer.phone}") }, onClick = { onSelect(customer); expanded = false })
            }
        }
    }
}

/*@Composable
private fun ProductPickRow(product: Product, onAdd: () -> Unit) {
    ListItem(
        headlineContent = { Text(product.name) },
        supportingContent = { Text("₹${"%.2f".format(product.sellingPrice)} • Stock: ${product.stockQty} ${product.unit}") },
        trailingContent = {
            FilledTonalButton(onClick = onAdd, enabled = product.stockQty > 0) { Text("Add") }
        }
    )
    HorizontalDivider()
}*/

@Composable
private fun ProductPick(product: Product, onAdd: () -> Unit) {

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(25.dp))
            .background(Color(0xF8FDFDFB).copy(alpha = 0.7f))
            .border(width = 4.dp, color = Color(0xD0D5D3D1), shape = RoundedCornerShape(25.dp))
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (product.imgUrl != null) {
            Log.d("Product Sales", "Product image url is not null")
            AsyncImage(
                model = PlatformFile(File(product.imgUrl)),
                modifier = Modifier.size(100.dp).clip(RoundedCornerShape(25.dp)),
                contentDescription = "Product image",
                contentScale = ContentScale.Crop
            )
        } else {
            Log.d("Product Sales", "Product image url is null")
            Box(
                Modifier.size(100.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Color.Gray.copy(alpha = 0.3f))
            )
        }
        Spacer(Modifier.width(3.dp))
        Column {
            Text(product.name)
            Text("₹${"%.2f".format(product.sellingPrice)}")
            Text("Stock: ${product.stockQty} ${product.unit}")
        }
        Spacer(Modifier.width(95.dp))
        FilledTonalButton(onClick = onAdd, enabled = product.stockQty > 0) { Text("Add", maxLines = 1, fontSize = 10.sp) }
    }
}

@Preview(showBackground = true)
@Composable
fun ProductPickPreview() {
    val product = Product(
        id = 1L,
        name = "Dudu Beautiful",
        sku = "A really good soap",
        barcode = "iuhfjoijqwojio",
        category = "Soap",
        costPrice = 250.0,
        sellingPrice = 500.0,
        stockQty = 100
    )
    ShopManagerTheme {
        ProductPick(product) { }
//        CustomerPicker(emptyList(), null) { }
    }
}