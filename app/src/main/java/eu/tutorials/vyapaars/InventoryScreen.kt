package eu.tutorials.vyapaars.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

// Inventory products ke liye data class
data class Product(
    val barcode: String,
    var name: String,
    var costPrice: Double,
    var sellingPrice: Double,
    var stockQuantity: Int,
    var minStock: Int
)

// Dummy Inventory Database
val initialInventory = mutableStateListOf(
    Product("8901030721733", "Lays Classic Chips 52g", 18.00, 20.00, 45, 10),
    Product("8901063013101", "Britannia Milk Bikis", 27.00, 30.00, 12, 5),
    Product("8901233019017", "Himalaya Face Wash", 140.00, 150.00, 45, 15),
    Product("8901126123456", "Parker Pen Blue", 75.00, 80.00, 45, 20)
)

@Composable
fun InventoryScreen() {
    val inventoryList = remember { initialInventory }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<Product?>(null) }
    var showAdjustDialog by remember { mutableStateOf<Product?>(null) }

    val filteredList by remember(searchQuery, inventoryList) {
        derivedStateOf {
            if (searchQuery.isBlank()) {
                inventoryList.toList() // Return a copy to trigger recomposition on list changes
            } else {
                inventoryList.filter {
                    it.name.contains(searchQuery, ignoreCase = true) || it.barcode.contains(searchQuery)
                }
            }
        }
    }

    if (showAddDialog) {
        AddProductDialog(
            onDismiss = { showAddDialog = false },
            onProductAdd = { newProduct ->
                inventoryList.add(newProduct)
                showAddDialog = false
            }
        )
    }

    showEditDialog?.let { product ->
        EditProductDialog(
            product = product,
            onDismiss = { showEditDialog = null },
            onSave = { updatedProduct ->
                val index = inventoryList.indexOf(product)
                if (index != -1) {
                    inventoryList[index] = updatedProduct
                }
                showEditDialog = null
            }
        )
    }

    showAdjustDialog?.let { product ->
        AdjustStockDialog(
            product = product,
            onDismiss = { showAdjustDialog = null },
            onUpdate = { updatedProduct ->
                val index = inventoryList.indexOf(product)
                if (index != -1) {
                    inventoryList[index] = updatedProduct
                }
                showAdjustDialog = null
            }
        )
    }


    Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Inventory Management", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Button(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Product")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Product")
            }
        }
        Text("Manage your product inventory", color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))

        // Search Card
        Card(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text("Search by name or barcode") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                singleLine = true
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Products List
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text("Products", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
            }
            items(filteredList, key = { it.barcode }) { product ->
                ProductCard(
                    product = product,
                    onEditClick = { showEditDialog = product },
                    onAdjustClick = { showAdjustDialog = product },
                    onDeleteClick = { inventoryList.remove(product) }
                )
            }
        }
    }
}

@Composable
fun ProductCard(product: Product, onEditClick: () -> Unit, onAdjustClick: () -> Unit, onDeleteClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(product.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row {
                    IconButton(onClick = onEditClick, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Stock Units: ${product.stockQuantity} Units", fontWeight = FontWeight.Medium)
                OutlinedButton(onClick = onAdjustClick,
                    shape = MaterialTheme.shapes.small,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Adjust Stock", fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Cost Price: ₹${"%.2f".format(product.costPrice)}", fontSize = 14.sp, color = Color.Gray)
                Text("Selling Price: ₹${"%.2f".format(product.sellingPrice)}", fontSize = 14.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun AddProductDialog(onDismiss: () -> Unit, onProductAdd: (Product) -> Unit) {
    var barcode by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var costPrice by rememberSaveable { mutableStateOf("") }
    var sellingPrice by rememberSaveable { mutableStateOf("") }
    var stock by rememberSaveable { mutableStateOf("") }
    var minStock by rememberSaveable { mutableStateOf("10") }

    val scanLauncher = rememberLauncherForActivityResult(
        contract = ScanContract(),
        onResult = { result ->
            if (result.contents != null) {
                barcode = result.contents
            }
        }
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.padding(16.dp)) {
            Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
                Text("Add New Product", style = MaterialTheme.typography.headlineSmall)
                Text("Scan or enter product details", color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))

                // Scanner Section
                Box(
                    modifier = Modifier.fillMaxWidth().height(120.dp).border(1.dp, Color.Gray, MaterialTheme.shapes.medium).clickable {
                        val options = ScanOptions().setPrompt("Scan a product barcode").setBeepEnabled(true)
                        scanLauncher.launch(options)
                    },
                    contentAlignment = Alignment.Center
                ){
                    Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan", modifier = Modifier.size(60.dp), tint=Color.Gray)
                }
                Text("OR", modifier = Modifier.align(Alignment.CenterHorizontally).padding(8.dp))

                // Manual Entry
                OutlinedTextField(value = barcode, onValueChange = { barcode = it }, label = { Text("Barcode *") })
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name *") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)){
                    OutlinedTextField(value = costPrice, onValueChange = { costPrice = it }, label = { Text("Cost Price *") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = sellingPrice, onValueChange = { sellingPrice = it }, label = { Text("Selling Price *") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)){
                    OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock Qty *") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = minStock, onValueChange = { minStock = it }, label = { Text("Min Stock") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        val newProduct = Product(
                            barcode = barcode, name = name,
                            costPrice = costPrice.toDoubleOrNull() ?: 0.0,
                            sellingPrice = sellingPrice.toDoubleOrNull() ?: 0.0,
                            stockQuantity = stock.toIntOrNull() ?: 0,
                            minStock = minStock.toIntOrNull() ?: 0
                        )
                        onProductAdd(newProduct)
                    }, modifier = Modifier.weight(1f)) { Text("Add Product") }
                }
            }
        }
    }
}

@Composable
fun AdjustStockDialog(product: Product, onDismiss: () -> Unit, onUpdate: (Product) -> Unit) {
    var adjustmentValue by rememberSaveable { mutableStateOf("") }
    val newStock = remember(adjustmentValue) {
        val adjustment = adjustmentValue.toIntOrNull() ?: 0
        product.stockQuantity + adjustment
    }

    Dialog(onDismissRequest = onDismiss) {
        Card {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Adjust Stock", style = MaterialTheme.typography.headlineSmall)
                Text("Current Stock: ${product.stockQuantity} Units", color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = adjustmentValue,
                    onValueChange = { adjustmentValue = it },
                    label = { Text("Stock Adjustment") },
                    placeholder = { Text("e.g., +50 or -10") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Text("Use positive numbers to add, negative to reduce.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))

                if (adjustmentValue.isNotEmpty()) {
                    Text("New Stock: $newStock", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        onUpdate(product.copy(stockQuantity = newStock))
                    }, modifier = Modifier.weight(1f)) { Text("Update Stock") }
                }
            }
        }
    }
}

@Composable
fun EditProductDialog(product: Product, onDismiss: () -> Unit, onSave: (Product) -> Unit) {
    var name by remember { mutableStateOf(product.name) }
    var costPrice by remember { mutableStateOf(product.costPrice.toString()) }
    var sellingPrice by remember { mutableStateOf(product.sellingPrice.toString()) }
    var stock by remember { mutableStateOf(product.stockQuantity.toString()) }
    var minStock by remember { mutableStateOf(product.minStock.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card {
            Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
                Text("Edit Product", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Text("Update Product Details", color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(value = product.barcode, onValueChange = {}, label = { Text("Barcode *") }, enabled = false)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name *") })
                OutlinedTextField(value = costPrice, onValueChange = { costPrice = it }, label = { Text("Cost Price *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = sellingPrice, onValueChange = { sellingPrice = it }, label = { Text("Selling Price *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))

                NumberStepper(label = "Stock Quantity *", value = stock, onValueChange = { stock = it })
                NumberStepper(label = "Minimum Stock", value = minStock, onValueChange = { minStock = it })

                Spacer(modifier = Modifier.height(16.dp))
                Row {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        val updatedProduct = product.copy(
                            name = name,
                            costPrice = costPrice.toDoubleOrNull() ?: product.costPrice,
                            sellingPrice = sellingPrice.toDoubleOrNull() ?: product.sellingPrice,
                            stockQuantity = stock.toIntOrNull() ?: product.stockQuantity,
                            minStock = minStock.toIntOrNull() ?: product.minStock
                        )
                        onSave(updatedProduct)
                    }, modifier = Modifier.weight(1f)) { Text("Save Changes") }
                }
            }
        }
    }
}

@Composable
fun NumberStepper(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        trailingIcon = {
            Row {
                IconButton(onClick = { onValueChange(((value.toIntOrNull() ?: 0) - 1).toString()) }, modifier = Modifier.size(20.dp)) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Decrease")
                }
                IconButton(onClick = { onValueChange(((value.toIntOrNull() ?: 0) + 1).toString()) }, modifier = Modifier.size(20.dp)) {
                    Icon(Icons.Default.ArrowDropUp, contentDescription = "Increase")
                }
            }
        }
    )
}

