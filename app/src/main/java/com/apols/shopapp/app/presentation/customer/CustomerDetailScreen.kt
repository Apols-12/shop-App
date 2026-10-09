package com.apols.shopapp.app.presentation.customer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.apols.shopapp.app.domain.model.Sale
import com.apols.shopapp.app.presentation.navigation.bottomTabs
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailScreen(
    navController: NavController,
    customerId: Long,
    onBack: () -> Unit,
    onDone: () -> Unit,
    onNewSale: (Long) -> Unit,
    viewModel: CustomerDetailViewModel = koinViewModel(),
    viewmodel: CustomerViewModel = koinViewModel()
) {
    LaunchedEffect(customerId) { viewModel.load(customerId) }

    val scope = rememberCoroutineScope()
    val customer by viewModel.customer.collectAsState()
    val history by viewModel.purchaseHistory.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(customer?.name ?: "Customer") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    if (customer != null) {
                        IconButton(onClick = {
                            scope.launch {
                                customer?.let { viewmodel.deleteCustomer(it) }
                                onDone()
                            }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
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
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { onNewSale(customerId) }, text = { Text("New sale") }, icon = {})
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            customer?.let { c ->
                Card(Modifier.fillMaxWidth().padding(16.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(c.phone, style = MaterialTheme.typography.bodyMedium)
                        c.address?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val dueColor = if (c.outstandingDue > 0) Color(0xFFD32F2F) else Color(0xFF2E7D32)
                            Text("Due: ₹${"%.1f".format(c.outstandingDue)}", color = dueColor, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF9A825), modifier = Modifier.size(18.dp))
                                Text(" ${c.loyaltyPoints} pts", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Text(
                "Purchase history",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (history.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No purchases yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(Modifier.weight(1f)) {
                    items(history, key = { it.id }) { sale -> SaleRow(sale) }
                }
            }
        }
    }
}

@Composable
private fun SaleRow(sale: Sale) {
    val dateFormat = remember { SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()) }
    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(dateFormat.format(Date(sale.timestamp)), style = MaterialTheme.typography.labelMedium)
                Text("₹${"%.1f".format(sale.totalAmount)}", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            sale.items.forEach { item ->
                Text("${item.quantity} × ${item.productName}", style = MaterialTheme.typography.bodySmall)
            }
            if (sale.balanceDue > 0) {
                Text(
                    "Balance carried to due: ₹${"%.1f".format(sale.balanceDue)}",
                    color = Color(0xFFD32F2F),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
