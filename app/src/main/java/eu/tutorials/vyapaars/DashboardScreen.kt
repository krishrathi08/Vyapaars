package eu.tutorials.vyapaars.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DashboardScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Dashboard Overview", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Monitor your inventory and sales performance", color = Color.Gray)

        Spacer(modifier = Modifier.height(24.dp))

        // Dashboard Cards
        OverviewCard(title = "Total Products", value = "5", subtitle = "Items In Inventory", icon = Icons.Default.Widgets)
        Spacer(modifier = Modifier.height(16.dp))
        OverviewCard(title = "Total Sales", value = "0", subtitle = "Transactions Completed", icon = Icons.Default.Leaderboard)
        Spacer(modifier = Modifier.height(16.dp))
        OverviewCard(title = "Today's Revenue", value = "₹0.00", subtitle = "Total earning's today", icon = Icons.Default.AttachMoney)

        Spacer(modifier = Modifier.height(24.dp))

        // Low Stock Alert
        LowStockAlertCard(count = 2)

        Spacer(modifier = Modifier.height(24.dp))

        // Low Stock Items Section
        LowStockItemsSection()
    }
}

@Composable
fun OverviewCard(title: String, value: String, subtitle: String, icon: ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.Gray, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color.Gray, fontSize = 14.sp)
            }
            Icon(icon, contentDescription = title, modifier = Modifier.size(36.dp), tint = Color.Gray)
        }
    }
}

@Composable
fun LowStockAlertCard(count: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
        border = BorderStroke(1.dp, Color(0xFFFBBF24))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Warning, contentDescription = "Warning", tint = Color(0xFFF59E0B))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("$count product(s) are running low on stock", fontWeight = FontWeight.Bold)
                Text("Please restock soon")
            }
        }
    }
}

@Composable
fun LowStockItemsSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Low Stock Items", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Products that need restocking", color = Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))
            Divider()
            Spacer(modifier = Modifier.height(16.dp))
            LowStockItem(name = "Britannia Milk Bikis", stock = 8)
            Spacer(modifier = Modifier.height(16.dp))
            LowStockItem(name = "Amul Butter 500g", stock = 6)
        }
    }
}

@Composable
fun LowStockItem(name: String, stock: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Current Stock", color = Color.Gray)
                Text("$stock units", fontWeight = FontWeight.Medium)
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color.Red)) {
                Text("Low", color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 12.sp)
            }
        }
    }
}
