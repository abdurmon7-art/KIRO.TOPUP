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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.window.Dialog
import com.example.data.model.AddMoneyRequestEntity
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BrandPurplePrimary
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusSuccessGreen
import com.example.ui.theme.TextGrayMuted
import com.example.ui.viewmodel.TopUpViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminDepositsScreen(
    viewModel: TopUpViewModel,
    onBack: () -> Unit
) {
    val allRequests by viewModel.allAddMoneyRequests.collectAsState()
    var selectedFilter by remember { mutableStateOf("Pending") }
    var rejectTargetRequest by remember { mutableStateOf<AddMoneyRequestEntity?>(null) }
    val clipboardManager = LocalClipboardManager.current
    val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

    val filtered = allRequests.filter { req ->
        when (selectedFilter) {
            "All" -> true
            else -> req.status.equals(selectedFilter, ignoreCase = true)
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
                text = "Deposit Verification (Add Money)",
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
            // Filter Pills
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Pending", "Approved", "Rejected", "All").forEach { f ->
                        val isSel = selectedFilter.equals(f, ignoreCase = true)
                        Surface(
                            color = if (isSel) BrandPurplePrimary else Color(0xFF131C2E),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) DiamondCyan else Color(0xFF243048)),
                            modifier = Modifier.clickable { selectedFilter = f }
                        ) {
                            Text(
                                text = f,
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
                            Text("No $selectedFilter deposit requests found", color = TextGrayMuted, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                items(filtered) { req ->
                    val isNagad = req.paymentMethod.equals("Nagad", ignoreCase = true)
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (req.status == "Pending") GoldCoin.copy(alpha = 0.6f) else Color(0xFF243048)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("admin_deposit_${req.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(if (isNagad) NagadOrange else BkashPink, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${req.paymentMethod} • ${req.userName}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                StatusBadge(status = req.status)
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Amount: ৳${String.format(Locale.US, "%.0f", req.amount)}",
                                        color = GoldCoin,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp
                                    )
                                    Text(text = "Sender Phone: ${req.customerNumber}", color = Color.White, fontSize = 12.sp)

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "TrxID: ${req.transactionId}", color = DiamondCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "Copy",
                                            tint = DiamondCyan,
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clickable {
                                                    clipboardManager.setText(AnnotatedString(req.transactionId))
                                                    viewModel.showToast("TrxID Copied!")
                                                }
                                        )
                                    }
                                }

                                Text(text = dateFormat.format(Date(req.createdAt)), color = TextGrayMuted, fontSize = 11.sp)
                            }

                            if (req.status == "Pending") {
                                Spacer(modifier = Modifier.height(12.dp))
                                Divider(color = Color(0xFF243048))
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { rejectTargetRequest = req },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                            contentColor = StatusErrorRed
                                        ),
                                        modifier = Modifier.weight(1f).testTag("reject_deposit_btn_${req.id}")
                                    ) {
                                        Icon(imageVector = Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reject", fontSize = 12.sp)
                                    }

                                    Button(
                                        onClick = { viewModel.approveDeposit(req.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = StatusSuccessGreen),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f).testTag("approve_deposit_btn_${req.id}")
                                    ) {
                                        Icon(imageVector = Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Approve & Credit", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Rejection Dialog
    if (rejectTargetRequest != null) {
        var reason by remember { mutableStateOf("Invalid TrxID or payment not received") }

        Dialog(onDismissRequest = { rejectTargetRequest = null }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Reject Deposit Request", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = "Please specify a reason so the customer can see why:", color = TextGrayMuted, fontSize = 12.sp)

                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        singleLine = false,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { rejectTargetRequest = null }, modifier = Modifier.weight(1f)) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                viewModel.rejectDeposit(rejectTargetRequest!!.id, reason)
                                rejectTargetRequest = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusErrorRed),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reject")
                        }
                    }
                }
            }
        }
    }
}
