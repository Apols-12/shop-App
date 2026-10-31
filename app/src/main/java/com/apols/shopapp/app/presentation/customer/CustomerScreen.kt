package com.apols.shopapp.app.presentation.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.apols.shopapp.app.domain.model.Customer
import com.apols.shopapp.app.presentation.common.components.ErrorDialog
import com.apols.shopapp.app.presentation.navigation.bottomTabs
import com.apols.shopapp.ui.theme.ShopManagerTheme
import org.koin.androidx.compose.koinViewModel
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerScreen(
    navController: NavController,
    onCustomerClick: (Long) -> Unit,
    viewModel: CustomerViewModel = koinViewModel()
) {
    val customers by viewModel.customers.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedForPayment by remember { mutableStateOf<Customer?>(null) }
    var selectedForDueRecord  by remember { mutableStateOf<Customer?>(null) }
    val error by viewModel.error.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Customers") }) },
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
                Icon(Icons.Default.Add, contentDescription = "Add customer")
            }
        }
    ) { padding ->
        if (customers.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No customers yet. Tap + to add one.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(customers, key = { it.id }) { customer ->
                    Customer(customer = customer, onCustomerClick = { onCustomerClick(customer.id) }, onSelectedForPayment = { selectedForPayment = customer }, onSelectedForDue = { selectedForDueRecord = customer })
                    Spacer(Modifier.height(5.dp))
                }
            }
        }
    }

    if (showAddDialog) {
        AddCustomerDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, phone, address ->
                viewModel.saveCustomer(Customer(name = name, phone = phone, address = address.ifBlank { null }))
                showAddDialog = false
            }
        )
    }

    selectedForPayment?.let { customer ->
        RecordPaymentDialog(
            customer = customer,
            onDismiss = { selectedForPayment = null },
            onConfirm = { amount ->
                viewModel.recordPayment(customer.id, amount)
                selectedForPayment = null
            }
        )
    }

    selectedForDueRecord?.let { customer ->
        AddDueBalanceDialog (
            customer = customer,
            onDismiss = { selectedForDueRecord = null },
            onConfirm = { amount ->
                viewModel.addDue(customer.id, amount)
                selectedForDueRecord = null
            }
        )
    }

    error?.let { error ->
        ErrorDialog(error) { viewModel.clearError()}
    }

}

@Composable
private fun AddCustomerDialog(onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Customer") },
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
private fun RecordPaymentDialog(customer: Customer, onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var amount by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record payment — ${customer.name}") },
        text = {
            Column {
                Text("Current due: ₹${"%.2f".format(customer.outstandingDue)}")
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it },
                    label = { Text("Amount received") },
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
private fun AddDueBalanceDialog(customer: Customer, onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var amount by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record due amount — ${customer.name}") },
        text = {
            Column {
                Text("Current due: ₹${"%.2f".format(customer.outstandingDue)}")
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

        dismissButton = { TextButton(onClick = { onDismiss() }) { Text("Cancel") } }
    )
}


@Composable
private fun Customer(customer: Customer, onCustomerClick: (Long) -> Unit, onSelectedForPayment: () -> Unit, onSelectedForDue: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(25.dp))
            .background(Color(0xE26394C0))
            .border(width = 4.dp, color = Color(0xD0464544).copy(alpha = 0.3f), shape = RoundedCornerShape(25.dp))
            .clickable {
                onCustomerClick(customer.id)
            }
    ){
        Row(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth()

        ) {
            Column(
                modifier = Modifier.padding(5.dp)
            ) {
                Text(customer.name, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(11.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(customer.phone)
                    if (customer.loyaltyPoints > 0) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF9A825), modifier = Modifier.size(14.dp).padding(start = 6.dp))
                        Text(" ${customer.loyaltyPoints}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Column(
                modifier = Modifier.weight(2f),
                horizontalAlignment = Alignment.End
            ) {
                val dueColor = if (customer.outstandingDue > 0) Color(0xFFD32F2F) else Color(0xFF2E7D32)
                Text("₹${"%.2f".format(customer.outstandingDue)}", color = dueColor, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(onClick = { onSelectedForDue() }) { Text("Record due ", maxLines = 1)}
                    TextButton(onClick = { onSelectedForPayment() }) { Text("Record payment", maxLines = 1) }
                }
            }
        }

    }
}


@Preview(showBackground = true)
@Composable
fun CustomerPreview() {
    val customer = Customer(
        0,
        "Apollinaire",
        "62149123",
        "Walia",
        loyaltyPoints = 10
    )
    MiuixTheme {
        Customer(customer, {}, {}) { }
    }
}