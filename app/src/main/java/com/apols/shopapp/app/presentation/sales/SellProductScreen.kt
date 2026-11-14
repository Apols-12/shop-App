package com.apols.shopapp.app.presentation.sales

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil3.compose.AsyncImage
import androidx.compose.ui.res.stringResource
import com.apols.shopapp.R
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

    SellProductScreenContent(
        navController = navController,
        uiState = uiState,
        filteredProducts = filteredProducts,
        customers = customers,
        productQuery = productQuery,
        onQueryChange = { productQuery = it },
        openCart = openCart,
        onOpenCartChange = { openCart = it },
        onBack = onBack,
        onScanRequested = onScanRequested,
        onSelectCustomer = viewModel::selectCustomer,
        onAddToCart = viewModel::addToCart,
        onUpdateQuantity = viewModel::updateQuantity,
        onRemoveFromCart = viewModel::removeFromCart,
        onAmountPaidChanged = viewModel::onAmountPaidChanged,
        onCheckout = viewModel::checkout,
        onClearError = viewModel::clearError
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellProductScreenContent(
    navController: NavController,
    uiState: SellUiState,
    filteredProducts: List<Product>,
    customers: List<Customer>,
    productQuery: String,
    onQueryChange: (String) -> Unit,
    openCart: Boolean,
    onOpenCartChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onScanRequested: () -> Unit,
    onSelectCustomer: (Customer?) -> Unit,
    onAddToCart: (Product) -> Unit,
    onUpdateQuantity: (Long, Int) -> Unit,
    onRemoveFromCart: (Long) -> Unit,
    onAmountPaidChanged: (String) -> Unit,
    onCheckout: () -> Unit,
    onClearError: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.new_sale_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    BadgedBox(
                        badge = {
                            if (uiState.cart.isNotEmpty()) {
                                Badge {
                                    Text("${uiState.cart.sumOf { it.quantity }}")
                                }
                            }
                        },
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        IconButton(onClick = { onOpenCartChange(true) }) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = stringResource(R.string.cart_icon))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            Column {
                if (uiState.cart.isNotEmpty() && !openCart) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        tonalElevation = 6.dp,
                        shadowElevation = 8.dp,
                        onClick = { onOpenCartChange(true) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingCart,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "${uiState.cart.sumOf { it.quantity }} items in cart",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = "₹${"%.2f".format(uiState.total)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }

                            Button(
                                onClick = { onOpenCartChange(true) },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Text(
                                    text = "View Cart",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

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
                                icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                                label = { Text(stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(Modifier.fillMaxSize()) {
                SearchField(
                    query = productQuery,
                    onQueryChange = onQueryChange,
                    onScan = { onScanRequested() },
                    placeholder = stringResource(R.string.search_products_to_add)
                )

                CustomerPicker(
                    customers = customers,
                    selected = uiState.selectedCustomer,
                    onSelect = onSelectCustomer
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Products (${filteredProducts.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )

                if (filteredProducts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Text(
                                text = "No products found",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Try searching with a different name or SKU",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 90.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filteredProducts, key = { it.id }) { product ->
                            ProductPick(product = product, onAdd = { onAddToCart(product) })
                        }
                    }
                }
            }

            if (openCart) {
                CartSummary(
                    cart = uiState.cart,
                    total = uiState.total,
                    amountPaid = uiState.amountPaid,
                    onAmountPaidChanged = onAmountPaidChanged,
                    onQuantityChange = onUpdateQuantity,
                    onRemove = onRemoveFromCart,
                    onDismiss = { onOpenCartChange(false) },
                    onCheckout = onCheckout
                )
            }

            uiState.lastError?.let { error ->
                ErrorDialog(error, onDismiss = onClearError)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerPicker(
    customers: List<Customer>,
    selected: Customer?,
    onSelect: (Customer?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        OutlinedTextField(
            value = selected?.let { "${it.name} (${it.phone})" } ?: stringResource(R.string.walk_in_customer),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.tab_customer)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            shape = RoundedCornerShape(24.dp),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = RoundedCornerShape(20.dp)
        ) {
            DropdownMenuItem(
                text = {
                    Column {
                        Text(
                            text = stringResource(R.string.walk_in_customer),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Standard cash sale",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                onClick = { onSelect(null); expanded = false },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.PersonOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))
            customers.forEach { customer ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = customer.name,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (customer.phone.isNotBlank()) {
                                Text(
                                    text = customer.phone,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    onClick = { onSelect(customer); expanded = false },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = customer.name.take(1).uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ProductPick(
    product: Product,
    onAdd: () -> Unit
) {
    val isOutOfStock = product.stockQty <= 0
    val isLowStock = product.stockQty in 1..5

    Card(
        onClick = onAdd,
        enabled = !isOutOfStock,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Product Image / Placeholder
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                if (!product.imgUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = PlatformFile(File(product.imgUrl)),
                        modifier = Modifier.fillMaxSize(),
                        contentDescription = stringResource(R.string.product_image),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingBag,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            // Product Details
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "₹${"%.2f".format(product.sellingPrice)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = when {
                            isOutOfStock -> MaterialTheme.colorScheme.errorContainer
                            isLowStock -> MaterialTheme.colorScheme.tertiaryContainer
                            else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                        }
                    ) {
                        Text(
                            text = if (isOutOfStock) "Out of Stock" else stringResource(R.string.stock_label, product.stockQty, product.unit),
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                isOutOfStock -> MaterialTheme.colorScheme.onErrorContainer
                                isLowStock -> MaterialTheme.colorScheme.onTertiaryContainer
                                else -> MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    if (product.sku.isNotBlank()) {
                        Text(
                            text = "SKU: ${product.sku}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Add Button
            FilledTonalButton(
                onClick = onAdd,
                enabled = !isOutOfStock,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.add_button),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProductPickPreview() {
    val product = Product(
        id = 1L,
        name = "Dudu Beautiful Soap",
        sku = "SOAP-001",
        barcode = "iuhfjoijqwojio",
        category = "Soap",
        costPrice = 250.0,
        sellingPrice = 500.0,
        stockQty = 100
    )
    ShopManagerTheme {
        ProductPick(product) { }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SellProductScreenPreview() {
    ShopManagerTheme {
        SellProductScreenContent(
            navController = rememberNavController(),
            uiState = SellUiState(
                cart = listOf(
                    CartLine(
                        product = Product(
                            id = 1L,
                            name = "Dudu Beautiful Soap",
                            sku = "SOAP-001",
                            category = "Soap",
                            costPrice = 250.0,
                            sellingPrice = 500.0,
                            stockQty = 10
                        ),
                        quantity = 2
                    )
                ),
                amountPaid = "1000"
            ),
            filteredProducts = listOf(
                Product(
                    id = 1L,
                    name = "Dudu Beautiful Soap",
                    sku = "SOAP-001",
                    category = "Soap",
                    costPrice = 250.0,
                    sellingPrice = 500.0,
                    stockQty = 10
                ),
                Product(
                    id = 2L,
                    name = "Omo Detergent",
                    sku = "DET-002",
                    category = "Detergent",
                    costPrice = 100.0,
                    sellingPrice = 250.0,
                    stockQty = 25
                )
            ),
            customers = listOf(
                Customer(
                    id = 1L,
                    name = "John Doe",
                    phone = "123456789"
                )
            ),
            productQuery = "",
            onQueryChange = {},
            openCart = false,
            onOpenCartChange = {},
            onBack = {},
            onScanRequested = {},
            onSelectCustomer = {},
            onAddToCart = {},
            onUpdateQuantity = { _, _ -> },
            onRemoveFromCart = {},
            onAmountPaidChanged = {},
            onCheckout = {},
            onClearError = {}
        )
    }
}
