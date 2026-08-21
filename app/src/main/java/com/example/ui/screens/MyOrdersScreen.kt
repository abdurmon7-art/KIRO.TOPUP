package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.OrderEntity
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BrandPurplePrimary
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusProcessingBlue
import com.example.ui.theme.StatusSuccessGreen
import com.example.ui.theme.TextGrayMuted
import com.example.ui.viewmodel.ScreenRoute
import com.example.ui.viewmodel.TopUpViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MyOrdersScreen(
    viewModel: TopUpViewModel,
    onViewReceipt: (OrderEntity) -> Unit,
    onReorder: (OrderEntity) -> Unit
) {
    val orders by viewModel.userOrders.collectAsState()
    var selectedFilter by remember { mutableStateOf("All") }
    var orderSearch by remember { mutableStateOf("") }

    val filteredOrders = orders.filter { order ->
        val matchesFilter = when (selectedFilter) {
            "All" -> true
            else -> order.status.equals(selectedFilter, ignoreCase = true)
        }
        val matchesSearch = if (orderSearch.isBlank()) true else {
            order.id.contains(orderSearch, ignoreCase = true) ||
                    order.productName.contains(orderSearch, ignoreCase = true) ||
                    order.uid.contains(orderSearch, ignoreCase = true)
        }
        matchesFilter && matchesSearch
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 90.dp)
    ) {
        item {
            Text(
                text = "My Top-Up Orders",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(
                text = "Track your Free Fire recharge status in real-time.",
                color = TextGrayMuted,
                fontSize = 12.sp
            )
        }

        // Search
        item {
            OutlinedTextField(
                value = orderSearch,
                onValueChange = { orderSearch = it },
                placeholder = { Text("Search by Order ID, Product or UID...", color = TextGrayMuted, fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = DiamondCyan, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPurplePrimary,
                    unfocusedBorderColor = Color(0xFF243048),
                    focusedContainerColor = Color(0xFF131C2E),
                    unfocusedContainerColor = Color(0xFF131C2E),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth().testTag("orders_search_input")
            )
        }

        // Status Filter Pills
        item {
            val statusFilters = listOf("All", "Pending", "Processing", "Completed", "Cancelled")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(statusFilters) { st ->
                    val isSel = selectedFilter.equals(st, ignoreCase = true)
                    Surface(
                        color = if (isSel) BrandPurplePrimary else Color(0xFF131C2E),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) DiamondCyan else Color(0xFF243048)),
                        modifier = Modifier.clickable { selectedFilter = st }
                    ) {
                        Text(
                            text = st,
                            color = if (isSel) Color.White else TextGrayMuted,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Filled.HourglassTop, contentDescription = null, tint = TextGrayMuted, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "No orders found", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(text = "Your placed top-up orders will appear here.", color = TextGrayMuted, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(filteredOrders) { order ->
                OrderItemCard(
                    order = order,
                    onViewReceipt = { onViewReceipt(order) },
                    onReorder = { onReorder(order) }
                )
            }
        }
    }
}

@Composable
fun OrderItemCard(
    order: OrderEntity,
    onViewReceipt: () -> Unit,
    onReorder: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243048)),
        modifier = Modifier.fillMaxWidth().testTag("order_card_${order.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top Row: ID & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Order #${order.id}",
                    color = DiamondCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                StatusBadge(status = order.status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Middle: Product & Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = order.productName,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    if (order.uid.isNotBlank() && order.uid != "VOUCHER-CODE") {
                        Text(
                            text = "UID: ${order.uid} (${order.playerName.ifBlank { "Player" }})",
                            color = TextGrayMuted,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = "Payment: ${order.paymentMethod} • ${dateFormat.format(Date(order.createdAt))}",
                        color = TextGrayMuted,
                        fontSize = 11.sp
                    )
                }

                Text(
                    text = "৳${String.format(Locale.US, "%.0f", order.amount)}",
                    color = GoldCoin,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp
                )
            }

            // Order Timeline Visualizer
            Spacer(modifier = Modifier.height(10.dp))
            OrderTimeline(status = order.status)

            if (order.adminNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E293B), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Note: ${order.adminNote}",
                        color = Color(0xFFCBD5E1),
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color(0xFF243048))
            Spacer(modifier = Modifier.height(8.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onViewReceipt,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Filled.Receipt, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Receipt", fontSize = 12.sp)
                }

                Button(
                    onClick = onReorder,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reorder", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun OrderTimeline(status: String) {
    val steps = listOf("Created", "Verified", "Processing", "Delivered")
    val currentStep = when (status.lowercase()) {
        "pending" -> 1
        "processing" -> 2
        "completed" -> 4
        "cancelled", "failed" -> 0
        else -> 1
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, stepName ->
            val isDone = (index + 1) <= currentStep
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(
                            if (isDone) StatusSuccessGreen else Color(0xFF334155),
                            CircleShape
                        )
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stepName,
                    color = if (isDone) Color.White else TextGrayMuted,
                    fontSize = 10.sp,
                    fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal
                )
            }
            if (index < steps.size - 1) {
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(1.dp)
                        .background(if ((index + 1) < currentStep) StatusSuccessGreen else Color(0xFF334155))
                )
            }
        }
    }
}
