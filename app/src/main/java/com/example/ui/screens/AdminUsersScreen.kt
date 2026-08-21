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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.UserEntity
import com.example.ui.theme.BrandPurplePrimary
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusSuccessGreen
import com.example.ui.theme.TextGrayMuted
import com.example.ui.viewmodel.TopUpViewModel
import java.util.Locale

@Composable
fun AdminUsersScreen(
    viewModel: TopUpViewModel,
    onBack: () -> Unit
) {
    val users by viewModel.allUsers.collectAsState()
    var adjustingUser by remember { mutableStateOf<UserEntity?>(null) }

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
                text = "Customer Accounts & Balances",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp)
        ) {
            items(users) { user ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243048)),
                    modifier = Modifier.fillMaxWidth().testTag("admin_user_${user.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(BrandPurplePrimary.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Filled.Person, contentDescription = null, tint = DiamondCyan, modifier = Modifier.size(20.dp))
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = user.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    if (user.isSuspended) {
                                        Text(text = "SUSPENDED", color = StatusErrorRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text(text = "${user.email} • ${user.phone}", color = TextGrayMuted, fontSize = 11.sp)
                                Text(
                                    text = "Wallet Balance: ৳${String.format(Locale.US, "%.0f", user.walletBalance)}",
                                    color = GoldCoin,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { adjustingUser = user }) {
                                Icon(imageVector = Icons.Filled.AccountBalanceWallet, contentDescription = "Adjust", tint = GoldCoin, modifier = Modifier.size(20.dp))
                            }

                            IconButton(onClick = { viewModel.toggleUserSuspension(user.id, !user.isSuspended) }) {
                                Icon(
                                    imageVector = if (user.isSuspended) Icons.Filled.CheckCircle else Icons.Filled.Block,
                                    contentDescription = "Toggle Ban",
                                    tint = if (user.isSuspended) StatusSuccessGreen else StatusErrorRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Wallet Balance Adjustment Modal Dialog
    if (adjustingUser != null) {
        val target = adjustingUser!!
        var amountChangeStr by remember { mutableStateOf("100") }
        var reason by remember { mutableStateOf("Admin Manual Wallet Adjustment") }
        var isCredit by remember { mutableStateOf(true) }

        Dialog(onDismissRequest = { adjustingUser = null }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                border = androidx.compose.foundation.BorderStroke(1.dp, BrandPurplePrimary),
                modifier = Modifier.fillMaxWidth().padding(14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Adjust Wallet: ${target.name}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = "Current Balance: ৳${String.format(Locale.US, "%.0f", target.walletBalance)}", color = GoldCoin, fontSize = 13.sp)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { isCredit = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCredit) StatusSuccessGreen else Color(0xFF1E293B)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("+ Credit Add ৳")
                        }

                        Button(
                            onClick = { isCredit = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isCredit) StatusErrorRed else Color(0xFF1E293B)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("- Debit Deduct ৳")
                        }
                    }

                    OutlinedTextField(
                        value = amountChangeStr,
                        onValueChange = { amountChangeStr = it },
                        label = { Text("Amount in BDT (৳)", color = TextGrayMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Adjustment Reason (Audit Note)", color = TextGrayMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { adjustingUser = null }, modifier = Modifier.weight(1f)) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                val amount = amountChangeStr.toDoubleOrNull() ?: 0.0
                                val effective = if (isCredit) amount else -amount
                                viewModel.adjustUserWallet(target.id, effective, reason)
                                adjustingUser = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Apply", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
