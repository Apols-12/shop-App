package com.apols.shopapp.app.presentation.common.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.apols.shopapp.app.presentation.inventory.InventoryViewModel
import com.apols.shopapp.app.presentation.sales.CartLine
import io.github.vinceglb.filekit.PlatformFile
import org.koin.androidx.compose.koinViewModel
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.io.File

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Search",
    onScan: () -> Unit = {}
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .innerShadow(RoundedCornerShape(24.dp), Shadow(radius = 10.dp)),
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
        trailingIcon = { IconButton(onClick = onScan) {
            Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan to add product")
        } },
        singleLine = true,
        shape = RoundedCornerShape(24.dp)
    )
}


@Composable
fun TakeProductPicture(viewModel: InventoryViewModel = koinViewModel(), onTake: () -> Unit, productId: Long) {
    val context = LocalContext.current
    Column {
        IconButton(
            onClick = {
                viewModel.takePicture(context, productId) { onTake() }
            }
        ) {
            Icon(Icons.Outlined.AddAPhoto, contentDescription = "Add a photo")
        }
    }
}

@Composable
fun ErrorDialog(message: String, onDismiss: () -> Unit) {
    Dialog (
        onDismissRequest = onDismiss,
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Error,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = message,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartSummary(
    cart: List<CartLine>,
    total: Double,
    amountPaid: String,
    onAmountPaidChanged: (String) -> Unit,
    onQuantityChange: (Long, Int) -> Unit,
    onRemove: (Long) -> Unit,
    onDismiss: () -> Unit,
    onCheckout: () -> Unit
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.background(Color.White.copy(0.5f)).fillMaxSize(),
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )) {
        Column(Modifier.padding(16.dp).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Cart (${cart.size})", style = MaterialTheme.typography.titleSmall)
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            HorizontalDivider()

            if (cart.isEmpty()) {
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("No items added yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn {
                    items(cart, key = {it.product.id}) { line ->
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            if (line.product.imgUrl != null) {
                                Log.d("Product Cart", "Product image url is not null")
                                AsyncImage(
                                    model = PlatformFile(File(line.product.imgUrl)),
                                    modifier = Modifier.size(100.dp).clip(RoundedCornerShape(25.dp)),
                                    contentDescription = "Product image",
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Log.d("Product Cart", "Product image url is null")
                                Box(
                                    Modifier.size(100.dp)
                                        .clip(RoundedCornerShape(25.dp))
                                        .background(Color.Gray.copy(alpha = 0.3f))
                                )
                            }
                            Spacer(Modifier.width(5.dp))
                            Text(line.product.name, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onQuantityChange(line.product.id, line.quantity - 1) }) { Text("−") }
                            Text("${line.quantity}")
                            IconButton(onClick = { onQuantityChange(line.product.id, line.quantity + 1) }) { Text("+") }
                            Text("₹${"%.1f".format(line.lineTotal)}", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                            IconButton(onClick = { onRemove(line.product.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove")
                            }
                        }
                    }
                }

                HorizontalDivider()

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", style = MaterialTheme.typography.titleMedium)
                    Text("₹${"%.1f".format(total)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                OutlinedTextField(
                    value = amountPaid,
                    onValueChange = onAmountPaidChanged,
                    label = { Text("Amount paid (leave blank for full amount)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(onClick = onCheckout, modifier = Modifier.fillMaxWidth()) {
                    Text("Complete Sale")
                }
            }
        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SearchPreview() {
    MiuixTheme {
        Column(Modifier.fillMaxSize()) {
//            SearchField("", {})
//            ErrorDialog("Failed to get product") { }
//            CartSummary(emptyList(), 0.0, "", {}, { q, p -> }, {}, {}) { }
        }
    }
}