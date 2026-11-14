package com.apols.shopapp.app.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import com.apols.shopapp.app.presentation.common.scanner.BarcodeScannerScreen
import com.apols.shopapp.app.presentation.customer.CustomerDetailScreen
import com.apols.shopapp.app.presentation.customer.CustomerScreen
import com.apols.shopapp.app.presentation.home.Home
import com.apols.shopapp.app.presentation.inventory.AddEditProductScreen
import com.apols.shopapp.app.presentation.inventory.InventoryScreen
import com.apols.shopapp.app.presentation.inventory.LowStockScreen
import com.apols.shopapp.app.presentation.sales.SellProductScreen
import com.apols.shopapp.app.presentation.statistic.StatisticScreen
import com.apols.shopapp.app.presentation.supplier.SupplierScreen
import io.github.vinceglb.filekit.coil.addPlatformFileSupport

import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import com.apols.shopapp.R

sealed class BottomTab(val route: String, @StringRes val labelRes: Int, val icon: ImageVector) {
    data object Home: BottomTab("home", R.string.tab_home, Icons.Default.Home)
    data object Inventory : BottomTab("inventory", R.string.tab_inventory, Icons.Default.Inventory2)
    data object Sell : BottomTab("sell", R.string.tab_sell, Icons.Default.PointOfSale)
    data object Customers : BottomTab("customers", R.string.tab_customers, Icons.Default.People)
    data object Suppliers : BottomTab("suppliers", R.string.tab_suppliers, Icons.Default.LocalShipping)
}

val bottomTabs = listOf(BottomTab.Home, BottomTab.Sell, BottomTab.Inventory, BottomTab.Customers)

object Routes {
    const val ADD_PRODUCT = "add_product"
    const val EDIT_PRODUCT = "edit_product/{productId}"
    fun editProduct(id: Long) = "edit_product/$id"

    const val CUSTOMER_DETAIL = "customer_detail/{customerId}"
    fun customerDetail(id: Long) = "customer_detail/$id"

    const val SELL_FOR_CUSTOMER = "sell/{customerId}"
    fun sellForCustomer(id: Long) = "sell/$id"

    const val SCAN_FOR_PRODUCT = "scan_for_product"
    const val SCAN_FOR_SALE = "scan_for_sale"
    const val SCAN_FOR_SEARCH = "scan_for_search"
    const val STATS = "Statistic_screen"
    const val LOW_STOCK = "low_stock_screen"
}

// Keys used to pass a scanned code back to the screen that requested the scan,
// via the previous back stack entry's SavedStateHandle.
private const val SCANNED_CODE_KEY = "scanned_code"

@Composable
fun ShopManagerNavHost() {
    val navController = rememberNavController()

    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
                addPlatformFileSupport()
            }
            .build()
    }

    NavHost(
        navController = navController,
        startDestination = BottomTab.Home.route
    ) {
        composable(BottomTab.Home.route) {
            Home(
                navController = navController,
                onSellRequest = { navController.navigate(BottomTab.Sell.route) },
                onSupplierRequest = { navController.navigate(BottomTab.Suppliers.route) },
                onCustomerRequest = { navController.navigate(BottomTab.Customers.route) },
                onInventoryRequest = { navController.navigate(BottomTab.Inventory.route) },
                onStatisticRequest = { navController.navigate(Routes.STATS) }
            )
        }

        composable(Routes.STATS) {
            StatisticScreen(onBack = { navController.popBackStack() }, navController)
        }

        composable(Routes.LOW_STOCK) {
            LowStockScreen(navController) { navController.popBackStack() }
        }

        composable(BottomTab.Inventory.route) { backStackEntry ->
            val scannedCode by backStackEntry.savedStateHandle
                .getStateFlow<String?>(SCANNED_CODE_KEY, null)
                .collectAsState()

            InventoryScreen(
                navController = navController,
                onAddProduct = { navController.navigate(Routes.ADD_PRODUCT) },
                onEditProduct = { id -> navController.navigate(Routes.editProduct(id)) },
                onLowStock = { navController.navigate(Routes.LOW_STOCK) },
                barCode = scannedCode,
                onBack = { navController.popBackStack() },
                onScantRequest = {navController.navigate(Routes.SCAN_FOR_SEARCH)}
            )
        }

        composable(BottomTab.Sell.route) { backStackEntry ->
            val scannedCode by backStackEntry.savedStateHandle
                .getStateFlow<String?>(SCANNED_CODE_KEY, null)
                .collectAsState()
            SellProductScreen(
                navController,
                preselectedCustomerId = null,
                onBack = { navController.popBackStack() },
                onScanRequested = { navController.navigate(Routes.SCAN_FOR_SALE) },
                scannedBarcode = scannedCode,
                onScannedBarcodeConsumed = { backStackEntry.savedStateHandle[SCANNED_CODE_KEY] = null },
                onCheckoutComplete = { navController.popBackStack() }
            )
        }

        composable(BottomTab.Customers.route) {
            CustomerScreen(navController, onCustomerClick = { id -> navController.navigate(Routes.customerDetail(id)) })
        }

        composable(BottomTab.Suppliers.route) { SupplierScreen(navController = navController) }

        composable(Routes.ADD_PRODUCT) { backStackEntry ->
            val scannedCode by backStackEntry.savedStateHandle
                .getStateFlow<String?>(SCANNED_CODE_KEY, null)
                .collectAsState()
            AddEditProductScreen(
                productId = null,
                onDone = { navController.popBackStack() },
                onScanRequested = { navController.navigate(Routes.SCAN_FOR_PRODUCT) },
                scannedBarcode = scannedCode,
                onScannedBarcodeConsumed = { backStackEntry.savedStateHandle[SCANNED_CODE_KEY] = null }
            )
        }

        composable(
            route = Routes.EDIT_PRODUCT,
            arguments = listOf(navArgument("productId") { type = NavType.LongType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId")
            val scannedCode by backStackEntry.savedStateHandle
                .getStateFlow<String?>(SCANNED_CODE_KEY, null)
                .collectAsState()
            AddEditProductScreen(
                productId = productId,
                onDone = { navController.popBackStack() },
                onScanRequested = { navController.navigate(Routes.SCAN_FOR_PRODUCT) },
                scannedBarcode = scannedCode,
                onScannedBarcodeConsumed = { backStackEntry.savedStateHandle[SCANNED_CODE_KEY] = null }
            )
        }

        composable(
            route = Routes.CUSTOMER_DETAIL,
            arguments = listOf(navArgument("customerId") { type = NavType.LongType })
        ) { backStackEntry ->
            val customerId = backStackEntry.arguments?.getLong("customerId") ?: return@composable
            CustomerDetailScreen(
                navController,
                customerId = customerId,
                onBack = { navController.popBackStack() },
                onDone = { navController.popBackStack()},
                onNewSale = { id -> navController.navigate(Routes.sellForCustomer(id)) }
            )
        }

        composable(
            route = Routes.SELL_FOR_CUSTOMER,
            arguments = listOf(navArgument("customerId") { type = NavType.LongType })
        ) { backStackEntry ->
            val customerId = backStackEntry.arguments?.getLong("customerId")
            val scannedCode by backStackEntry.savedStateHandle
                .getStateFlow<String?>(SCANNED_CODE_KEY, null)
                .collectAsState()
            SellProductScreen(
                navController,
                preselectedCustomerId = customerId,
                onBack = { navController.popBackStack() },
                onScanRequested = { navController.navigate(Routes.SCAN_FOR_SALE) },
                onCheckoutComplete = { navController.popBackStack() },
                scannedBarcode = scannedCode,
                onScannedBarcodeConsumed = { backStackEntry.savedStateHandle[SCANNED_CODE_KEY] = null },
            )
        }

        composable(Routes.SCAN_FOR_PRODUCT) {
            BarcodeScannerScreen(
                title = stringResource(R.string.scan_product_barcode),
                onScanned = { code ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(SCANNED_CODE_KEY, code)
                    navController.popBackStack()
                },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(Routes.SCAN_FOR_SALE) {
            BarcodeScannerScreen(
                title = stringResource(R.string.scan_product_to_cart),
                onScanned = { code ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(SCANNED_CODE_KEY, code)
                    navController.popBackStack()
                },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(Routes.SCAN_FOR_SEARCH) {
            BarcodeScannerScreen(
                title = stringResource(R.string.scan_product_to_search),
                onScanned = { code ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(SCANNED_CODE_KEY, code)
                    navController.popBackStack()
                },
                onCancel = { navController.popBackStack() }
            )
        }
    }
}
