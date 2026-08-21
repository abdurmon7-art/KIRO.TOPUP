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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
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
import com.example.ui.viewmodel.TopUpViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminOrdersScreen(
    viewModel: TopUpViewModel,
    onBack: () -> Unit
) {
    val allOrders by viewModel.allOrders.collectAsState()
    var selectedFilter by remember { mutableStateOf("All") }
    val clipboardManager = LocalClipboardManager.current
    val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

    val filtered = allOrders.filter { order ->
        when (selectedFilter) {
            "All" -> true
            else -> order.status.equals(selectedFilter, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F172A))
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "Order Management & Delivery",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp)
        ) {
            // Status Pills
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Pending", "Processing", "Completed", "Cancelled").forEach { s ->
                        val isSel = selectedFilter.equals(s, ignoreCase = true)
                        Surface(
                            color = if (isSel) BrandPurplePrimary else Color(0xFF131C2E),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) DiamondCyan else Color(0xFF243048)),
                            modifier = Modifier.clickable { selectedFilter = s }
                        ) {
                            Text(
                                text = s,
                                color = if (isSel) Color.White else TextGrayMuted,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                    ) {
                        Box(modifier = Modifier.padding(24.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No orders in this status", color = TextGrayMuted, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                items(filtered) { order ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243048)),
                        modifier = Modifier.fillMaxWidth().testTag("admin_order_${order.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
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

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(text = order.productName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    if (order.uid.isNotBlank() && order.uid != "VOUCHER-CODE") {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = "Player UID: ${order.uid}", color = GoldCoin, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Filled.ContentCopy,
                                                contentDescription = "Copy UID",
                                                tint = GoldCoin,
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clickable {
                                                        clipboardManager.setText(AnnotatedString(order.uid))
                                                        viewModel.showToast("Player UID Copied!")
                                                    }
                                            )
                                        }
                                        Text(text = "Server: ${order.server} • Name: ${order.playerName}", color = TextGrayMuted, fontSize = 11.sp)
                                    }
                                    Text(text = "User: ${order.userName} (${order.paymentMethod})", color = TextGrayMuted, fontSize = 11.sp)
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(text = "৳${String.format(Locale.US, "%.0f", order.amount)}", color = GoldCoin, fontWeight = FontWeight.Black, fontSize = 16.sp)
                                    Text(text = dateFormat.format(Date(order.createdAt)), color = TextGrayMuted, fontSize = 10.sp)
                                }
                            }

                            // Quick Action Buttons
                            if (order.status != "Completed" && order.status != "Cancelled") {
                                Spacer(modifier = Modifier.height(10.dp))
                                Divider(color = Color(0xFF243048))
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (order.status == "Pending") {
                                        Button(
                                            onClick = { viewModel.updateOrderStatus(order.id, "Processing", "Top-Up is in progress") },
                                            colors = ButtonDefaults.buttonColors(containerColor = StatusProcessingBlue),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Set Processing", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Button(
                                        onClick = { viewModel.updateOrderStatus(order.id, "Completed", "Top-Up delivered successfully") },
                                        colors = ButtonDefaults.buttonColors(containerColor = StatusSuccessGreen),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f).testTag("admin_complete_order_${order.id}")
                                    ) {
                                        Icon(imageVector = Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Complete", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = { viewModel.refundOrder(order.id, "Admin cancelled and refunded order") },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                            contentColor = StatusErrorRed
                                        ),
                                        modifier = Modifier.weight(1f).testTag("admin_refund_order_${order.id}")
                                    ) {
                                        Icon(imageVector = Icons.Filled.MoneyOff, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Refund", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
