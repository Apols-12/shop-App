package com.apols.shopapp.app.presentation.supplier

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.apols.shopapp.app.domain.model.Supplier
import com.apols.shopapp.app.presentation.common.components.ErrorDialog
import com.apols.shopapp.app.presentation.navigation.bottomTabs
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupplierScreen(viewModel: SupplierViewModel = koinViewModel(), navController: NavController) {
    val suppliers by viewModel.suppliers.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedForSettle by remember { mutableStateOf<Supplier?>(null) }
    var selectedForDue by remember { mutableStateOf<Supplier?>(null) }
    val error by viewModel.error.collectAsState()
    val scope =  rememberCoroutineScope()
    Scaffold(
        topBar = { TopAppBar(title = { Text("Suppliers") }) },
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
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add supplier")
            }
        }
    ) { padding ->
        if (suppliers.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No suppliers yet. Tap + to add one.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(suppliers, key = { it.id }) { supplier ->
                    ListItem(
                        headlineContent = { Text(supplier.name, fontWeight = FontWeight.SemiBold) },
                        supportingContent = { Text(supplier.phone) },
                        trailingContent = {
                            Column(horizontalAlignment = Alignment.End) {
                                val balColor = if (supplier.payableBalance > 0) Color(0xFFD32F2F) else Color(0xFF2E7D32)
                                Text("₹${"%.2f".format(supplier.payableBalance)}", color = balColor, fontWeight = FontWeight.Bold)
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TextButton(onClick = { selectedForSettle = supplier }) { Text("Settle balance") }
                                    TextButton(onClick = { selectedForDue = supplier }) { Text("Add supplier due balance") }
                                    IconButton(onClick = {
                                        scope.launch {
                                            supplier.let { viewModel.deleteSupplier(it) }
                                        }
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                                    }
                                }
                            }
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    if (showAddDialog) {
        AddSupplierDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, phone, address ->
                viewModel.saveSupplier(Supplier(name = name, phone = phone, address = address.ifBlank { null }))
                showAddDialog = false
            }
        )
    }

    selectedForSettle?.let { supplier ->
        SettleBalanceDialog(
            supplier = supplier,
            onDismiss = { selectedForSettle = null },
            onConfirm = { amount ->
                viewModel.settleSupplierBalance(supplier.id, amount)
                selectedForSettle = null
            }
        )
    }

    selectedForDue?.let {
        AddSupplierDueBalanceDialog(
            supplier = it,
            onDismiss = { selectedForDue = null },
            onConfirm = { amount ->
                viewModel.addDue(it.id, amount)
                selectedForDue = null
            }
        )
    }

    error?.let {
        ErrorDialog(it) { viewModel.clearError() }
    }

}

@Composable
private fun AddSupplierDialog(onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Supplier") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                OutlinedTextField(
                    value = phone, onValueChange = { phone = it }, label = { Text("Phone") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address (optional)") })
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, phone, address) }, enabled = name.isNotBlank() && phone.isNotBlank()) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun SettleBalanceDialog(supplier: Supplier, onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var amount by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Settle balance — ${supplier.name}") },
        text = {
            Column {
                Text("Current payable: ₹${"%.2f".format(supplier.payableBalance)}")
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it },
                    label = { Text("Amount paid") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { amount.toDoubleOrNull()?.let(onConfirm) },
                enabled = amount.toDoubleOrNull() != null
            ) { Text("Confirm") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddSupplierDueBalanceDialog(supplier: Supplier, onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var amount by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add due amount — ${supplier.name}") },
        text = {
            Column {
                Text("Current payable: ₹${"%.2f".format(supplier.payableBalance)}")
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it },
                    label = { Text("Amount to be paid") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { amount.toDoubleOrNull()?.let(onConfirm) },
                enabled = amount.toDoubleOrNull() != null
            ) { Text("Confirm") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}