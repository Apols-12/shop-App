package com.apols.shopapp.app.presentation.inventory

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import coil3.compose.AsyncImage
import com.apols.shopapp.app.domain.model.Product
import com.apols.shopapp.app.presentation.common.components.ErrorDialog
import com.apols.shopapp.app.presentation.common.components.SearchField
import com.apols.shopapp.app.presentation.navigation.bottomTabs
import com.apols.shopapp.ui.theme.ShopManagerTheme
import io.github.vinceglb.filekit.PlatformFile
import org.koin.androidx.compose.koinViewModel
import java.io.File

import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.apols.shopapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    navController: NavController,
    onAddProduct: () -> Unit,
    onLowStock: () -> Unit,
    onEditProduct: (Long) -> Unit,
    onBack: () -> Unit,
    barCode: String?,
    onScantRequest: () -> Unit,
    viewModel: InventoryViewModel = koinViewModel()
) {
    val products by viewModel.products.collectAsState()
    val query by viewModel.searchQuery.collectAsState()
    val error by viewModel.error.collectAsState()
    val filtered = remember(products, query) {
        if (query.isBlank()) products
        if (barCode != null) products.filter {
            if (it.barcode != null) it.barcode == barCode else false
        }
        else products.filter {
            it.name.contains(query, ignoreCase = true) || it.sku.contains(query, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.inventory_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back)) }
                },
                actions = {
                    IconButton(onClick = {
                        onLowStock()
                    }) {
                        Icon(Icons.Default.Bolt, contentDescription = stringResource(R.string.low_stock_products))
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
                            icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                            label = { Text(stringResource(tab.labelRes)) }
                        )
                    }
                }
            }
        },

        floatingActionButton = {
            FloatingActionButton(onClick = onAddProduct) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_product))
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            item {
                SearchField(
                    query = query,
                    onQueryChange = viewModel::onSearchQueryChanged,
                    onScan = { onScantRequest() },
                    placeholder = stringResource(R.string.search_by_name_or_sku)
                )
            }
            if (filtered.isEmpty()) {
                item {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.no_products_yet), color = MaterialTheme.colorScheme.onSurfaceVariant) }

                }
            } else {
                items(filtered, key = { it.id }) { product ->
                    Product(product) { onEditProduct(product.id)}
                    Spacer(Modifier.height(5.dp))
                }
            }

        }

        error?.let {
            ErrorDialog(it) { viewModel.clearError() }
        }
    }
}

/*
@Composable
private fun ProductRow(product: Product, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        headlineContent = { Text(product.name, fontWeight = FontWeight.SemiBold) },
        supportingContent = {
            Text("SKU: ${product.sku} • ${product.category} • Stock: ${product.stockQty} ${product.unit}")
        },
        trailingContent = {
            Column(horizontalAlignment = Alignment.End) {
                Text("₹${"%.2f".format(product.sellingPrice)}", fontWeight = FontWeight.Bold)
                if (product.isLowStock) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                        Text(" Low stock", color = Color(0xFFD32F2F), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    )
}
*/

@Composable
fun Product(product: Product, onClick: () -> Unit) {
    val isOutOfStock = product.stockQty <= 0
    val isLowStock = product.stockQty in 1..5
    Card(
        onClick = onClick,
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
                            text = if (isOutOfStock) "Out of Stock" else stringResource(
                                R.string.stock_label,
                                product.stockQty,
                                product.unit
                            ),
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
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TestInventoryScreen() {
    var query =  remember { "" }
    val products = remember { listOf(
        Product(
        id = 1L,
        name = "Dudu Beautiful soap",
        sku = "A really good soap",
        barcode = "iuhfjoijqwojio",
        category = "Soap",
        costPrice = 250.0,
        sellingPrice = 500.0,
        stockQty = 100
    ), Product(
        id = 2L,
        name = "Omo",
        sku = "A really good omo",
        barcode = "83737282920",
        category = "Detergent",
        costPrice = 50.0,
        sellingPrice = 100.0,
        stockQty = 100
    )) }
    val filtered = remember(products, query) {
        if (query.isBlank()) products
        else products.filter {
            it.name.contains(query, ignoreCase = true) || it.sku.contains(query, ignoreCase = true)
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventory") },
                navigationIcon = {
                    IconButton(onClick = {}) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    IconButton(onClick = {

                    }) {
                        Icon(Icons.Default.Bolt, contentDescription = "Low stock products")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {}) {
                Icon(Icons.Default.Add, contentDescription = "Add product")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            SearchField(
                query = query,
                onQueryChange = {query = it},
                onScan = {  },
                placeholder = "Search by name or SKU"
            )

            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No products yet. Tap + to add one.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(modifier = Modifier.padding(vertical = 8.dp)) {
                    items(filtered, key = { it.id }) { product ->
//                        ProductRow(product = product, onClick = { onEditProduct(product.id) })
                        Product(product) { }
                        Spacer(Modifier.height(5.dp))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProductPreview() {
/*    val product = Product(
        id = 2L,
        name = "Omo",
        sku = "A really good omo",
        barcode = "83737282920",
        category = "Detergent",
        costPrice = 50.0,
        sellingPrice = 100.0,
        stockQty = 100
    )*/
    ShopManagerTheme {
        TestInventoryScreen()
    }

}