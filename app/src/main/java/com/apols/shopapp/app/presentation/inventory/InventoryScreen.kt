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
                title = { Text("Inventory") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    IconButton(onClick = {
                        onLowStock()
                    }) {
                        Icon(Icons.Default.Bolt, contentDescription = "Low stock products")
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
        },

        floatingActionButton = {
            FloatingActionButton(onClick = onAddProduct) {
                Icon(Icons.Default.Add, contentDescription = "Add product")
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            item {
                SearchField(
                    query = query,
                    onQueryChange = viewModel::onSearchQueryChanged,
                    onScan = { onScantRequest() },
                    placeholder = "Search by name or SKU"
                )
            }
            if (filtered.isEmpty()) {
                item {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No products yet. Tap + to add one.", color = MaterialTheme.colorScheme.onSurfaceVariant) }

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
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(25.dp))
            .background(Color(0xF8F6F3F1).copy(alpha = 0.7f))
            .border(width = 4.dp, color = Color(0xD0D5D3D2), shape = RoundedCornerShape(25.dp))
            .clickable {
                onClick()
            }
            .padding(8.dp)
            .fillMaxWidth()
    ) {
        if (product.imgUrl != null) {
            Log.d("Product Inventory", "Product image url is not null")
            AsyncImage(
                model = PlatformFile(File(product.imgUrl)),
                contentDescription = "Product image",
                modifier = Modifier.size(100.dp).clip(RoundedCornerShape(25.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            Log.d("Product Inventory", "Product image url is null")
            Box(
                Modifier.size(100.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Color.Gray.copy(alpha = 0.3f))
            )
        }

        Spacer(Modifier.width(5.dp))
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.weight(2f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.Absolute.SpaceBetween
            ) {
                Text(product.name, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(10.dp))
                Text("₹${"%.2f".format(product.sellingPrice)}", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Text("SKU: ${product.sku} • ${product.category} • Stock: ${product.stockQty} ${product.unit}")

            if (product.isLowStock) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                    Text(" Low stock", color = Color(0xFFD32F2F), style = MaterialTheme.typography.labelSmall)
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