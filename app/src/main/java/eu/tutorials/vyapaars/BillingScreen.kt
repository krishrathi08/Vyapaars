package eu.tutorials.vyapaars.ui

import android.Manifest
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

// Data class for cart items
data class CartItem(
    val id: String,
    val name: String,
    val price: Double,
    var quantity: Int = 1
)

// Dummy product database
val productDatabase = mapOf(
    "8901063013101" to CartItem("Britannia Milk Bikis", "Britannia Milk Bikis", 30.00),
    "8901262010023" to CartItem("Amul Butter 500g", "Amul Butter 500g", 250.00),
    "8901719123456" to CartItem("Parle-G Biscuit", "Parle-G Biscuit", 10.00)
)


@Composable
fun BillingScreen() {
    val cartItems = remember { mutableStateListOf<CartItem>() }
    var eanNumber by rememberSaveable { mutableStateOf("") }
    var customerName by rememberSaveable { mutableStateOf("") }

    val subtotal by remember {
        derivedStateOf {
            cartItems.sumOf { it.price * it.quantity }
        }
    }

    // Function to add or update item in cart
    fun addItemToCart(item: CartItem) {
        val existingItem = cartItems.find { it.id == item.id }
        if (existingItem != null) {
            val index = cartItems.indexOf(existingItem)
            cartItems[index] = existingItem.copy(quantity = existingItem.quantity + 1)
        } else {
            cartItems.add(item.copy(quantity = 1))
        }
    }

    // ZXing Scanner Launcher
    val scanLauncher = rememberLauncherForActivityResult(
        contract = ScanContract(),
        onResult = { result ->
            if (result.contents != null) {
                productDatabase[result.contents]?.let {
                    addItemToCart(it)
                }
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Point of Sale", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Scan items to add them to the cart", color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))

        // Add Items Card
        AddItemsCard(
            eanValue = eanNumber,
            onEanChange = { eanNumber = it },
            onAddClick = {
                productDatabase[eanNumber]?.let {
                    addItemToCart(it)
                }
                eanNumber = "" // Clear input after adding
            },
            onScanClick = {
                // ZXing scanner ko launch karein
                val options = ScanOptions()
                options.setPrompt("Scan a barcode")
                options.setBeepEnabled(true)
                options.setOrientationLocked(false)
                scanLauncher.launch(options)
            }
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Cart Card
        CartCard(
            items = cartItems,
            onQuantityChange = { item, newQuantity ->
                val index = cartItems.indexOf(item)
                if (index != -1) {
                    if (newQuantity > 0) {
                        cartItems[index] = item.copy(quantity = newQuantity)
                    } else {
                        cartItems.removeAt(index)
                    }
                }
            },
            onClearAll = { cartItems.clear() }
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Customer Details Card
        CustomerDetailsCard(
            customerName = customerName,
            onCustomerNameChange = { customerName = it }
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Bill Summary Card
        BillSummaryCard(subtotal = subtotal)
    }
}


@Composable
fun AddItemsCard(eanValue: String, onEanChange: (String) -> Unit, onAddClick: () -> Unit, onScanClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Add Items", style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = eanValue,
                    onValueChange = onEanChange,
                    placeholder = { Text("Enter EAN Number") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onAddClick) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("OR")
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onScanClick, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Scan")
            }
        }
    }
}

@Composable
fun CartCard(items: List<CartItem>, onQuantityChange: (CartItem, Int) -> Unit, onClearAll: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cart", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = onClearAll) {
                    Text("Clear All")
                }
            }
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            if (items.isEmpty()) {
                Column(modifier = Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.RemoveShoppingCart, contentDescription = "Empty Cart", tint = Color.Gray, modifier = Modifier.size(48.dp))
                    Text("Cart is empty", color = Color.Gray)
                    Text("Add or Scan items to get started", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                items.forEach { item ->
                    CartItemRow(item = item, onQuantityChange = { newQuantity -> onQuantityChange(item, newQuantity) })
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun CartItemRow(item: CartItem, onQuantityChange: (Int) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, Color.LightGray)) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.Bold)
                Text("Price: ₹%.2f".format(item.price), color = Color.Gray, fontSize = 14.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { onQuantityChange(item.quantity - 1) }, modifier = Modifier.size(24.dp).background(Color.LightGray, CircleShape)) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease")
                }
                Text(item.quantity.toString(), fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                IconButton(onClick = { onQuantityChange(item.quantity + 1) }, modifier = Modifier.size(24.dp).background(Color.LightGray, CircleShape)) {
                    Icon(Icons.Default.Add, contentDescription = "Increase")
                }
            }
        }
    }
}


@Composable
fun CustomerDetailsCard(customerName: String, onCustomerNameChange: (String) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Customer Details", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = customerName,
                onValueChange = onCustomerNameChange,
                label = { Text("Customer Name (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
    }
}

@Composable
fun BillSummaryCard(subtotal: Double) {
    val total = subtotal // Yahan tax, discount etc. add kar sakte hain
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Bill Summary", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Subtotal:", color = Color.Gray)
                Text("₹%.2f".format(subtotal))
            }
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total:", fontWeight = FontWeight.Bold)
                Text("₹%.2f".format(total), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { /* Complete Sale Logic */ }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Done, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Complete Sale")
            }
        }
    }
}

