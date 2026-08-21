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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AddMoneyRequestEntity
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BrandBorderViolet
import com.example.ui.theme.BrandBorderVioletGlow
import com.example.ui.theme.BrandBorderVioletMedium
import com.example.ui.theme.BrandCardAlt
import com.example.ui.theme.BrandCardDark
import com.example.ui.theme.BrandPurpleDark
import com.example.ui.theme.BrandPurpleLight
import com.example.ui.theme.BrandPurplePrimary
import com.example.ui.theme.BrandSurfaceNavy
import com.example.ui.theme.BrandVioletBackground
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusSuccessGreen
import com.example.ui.theme.TextGrayMuted
import com.example.ui.theme.TextWhitePrimary
import com.example.ui.viewmodel.ScreenRoute
import com.example.ui.viewmodel.TopUpViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AddMoneyScreen(
    viewModel: TopUpViewModel,
    onNavigateToHistory: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val adminSettings by viewModel.adminSettings.collectAsState()
    val userRequests by viewModel.userAddMoneyRequests.collectAsState()

    val selectedAmount by viewModel.addMoneyAmount.collectAsState()
    val customAmountInput by viewModel.customAmountInput.collectAsState()
    val selectedMethod by viewModel.addMoneyPaymentMethod.collectAsState()
    val senderPhone by viewModel.addMoneySenderPhone.collectAsState()
    val trxId by viewModel.addMoneyTrxId.collectAsState()
    val isSubmitting by viewModel.isSubmittingAddMoney.collectAsState()

    val clipboardManager = LocalClipboardManager.current
    val currentBalance = currentUser?.walletBalance ?: 0.0

    val effectiveAmount = if (customAmountInput.isNotBlank()) {
        customAmountInput.toDoubleOrNull() ?: selectedAmount
    } else {
        selectedAmount
    }

    val merchantNumber = if (selectedMethod.equals("Nagad", ignoreCase = true)) {
        adminSettings?.nagadNumber ?: "01768527329"
    } else {
        adminSettings?.bKashNumber ?: "01768527329"
    }

    val gatewayColor = if (selectedMethod.equals("Nagad", ignoreCase = true)) NagadOrange else BkashPink

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandVioletBackground)
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 90.dp)
    ) {
        // 1. Current Wallet Balance Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = Color(0x666D28D9))
                    .testTag("add_money_balance_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF6D28D9), Color(0xFF312E81))
                            )
                        )
                        .border(1.dp, BrandBorderVioletMedium, RoundedCornerShape(20.dp))
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Current Wallet Balance",
                                color = Color(0xFFD8B4FE),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "৳ ${String.format(Locale.US, "%.2f", currentBalance)}",
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Instant top-ups 24/7 with wallet balance",
                                color = TextGrayMuted,
                                fontSize = 11.sp
                            )
                        }

                        IconButton(
                            onClick = onNavigateToHistory,
                            modifier = Modifier
                                .size(44.dp)
                                .background(Color(0xFF1E293B), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = "History",
                                tint = DiamondCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Select Add Money Amount Preset Chips
        item {
            Text(
                text = "1. Select Deposit Amount",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            val presetAmounts = listOf(50.0, 100.0, 200.0, 500.0, 1000.0, 2000.0)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                items(presetAmounts) { amt ->
                    val isSelected = customAmountInput.isBlank() && selectedAmount == amt
                    Surface(
                        color = if (isSelected) BrandPurplePrimary else Color(0xFF131C2E),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) DiamondCyan else Color(0xFF243048)
                        ),
                        modifier = Modifier
                            .clickable {
                                viewModel.customAmountInput.value = ""
                                viewModel.addMoneyAmount.value = amt
                            }
                            .testTag("preset_amount_${amt.toInt()}")
                    ) {
                        Text(
                            text = "৳${amt.toInt()}",
                            color = if (isSelected) Color.White else TextGrayMuted,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Custom Amount Input
            OutlinedTextField(
                value = customAmountInput,
                onValueChange = { viewModel.customAmountInput.value = it },
                placeholder = { Text("Or enter custom amount (Min ৳50, Max ৳10000)", color = TextGrayMuted, fontSize = 12.sp) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPurplePrimary,
                    unfocusedBorderColor = Color(0xFF243048),
                    focusedContainerColor = Color(0xFF131C2E),
                    unfocusedContainerColor = Color(0xFF131C2E),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            )
        }

        // 3. Select Payment Method (Exactly 2: bKash & Nagad)
        item {
            Text(
                text = "2. Select Payment Method",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // bKash Button
                PaymentGatewaySelectorCard(
                    name = "bKash",
                    color = BkashPink,
                    isSelected = selectedMethod.equals("bKash", ignoreCase = true),
                    onClick = { viewModel.addMoneyPaymentMethod.value = "bKash" },
                    modifier = Modifier.weight(1f),
                    testTag = "select_bkash_btn"
                )

                // Nagad Button
                PaymentGatewaySelectorCard(
                    name = "Nagad",
                    color = NagadOrange,
                    isSelected = selectedMethod.equals("Nagad", ignoreCase = true),
                    onClick = { viewModel.addMoneyPaymentMethod.value = "Nagad" },
                    modifier = Modifier.weight(1f),
                    testTag = "select_nagad_btn"
                )
            }
        }

        // 4. Professional Merchant Card & Send Money Instructions
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, gatewayColor.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("merchant_payment_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Merchant $selectedMethod Number",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Box(
                            modifier = Modifier
                                .background(gatewayColor, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Personal Send Money",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Copy Box
                    Surface(
                        color = Color(0xFF0A0F1A),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E3D59)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Amount: ৳${String.format(Locale.US, "%.0f", effectiveAmount)}",
                                    color = GoldCoin,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = merchantNumber,
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp
                                )
                            }

                            Button(
                                onClick = { clipboardManager.setText(AnnotatedString(merchantNumber)) },
                                colors = ButtonDefaults.buttonColors(containerColor = gatewayColor),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("copy_merchant_number_btn")
                            ) {
                                Icon(imageVector = Icons.Filled.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Bangla Instruction
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1E293B), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = adminSettings?.paymentInstructionBn ?: "এই নম্বরে Send Money করুন। Payment করার পর নিচে Transaction ID দিন।",
                            color = Color(0xFFFDE047),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 17.sp
                        )
                    }

                    // Fields: Customer Phone & Transaction ID
                    OutlinedTextField(
                        value = senderPhone,
                        onValueChange = { viewModel.addMoneySenderPhone.value = it },
                        label = { Text("Customer $selectedMethod Number (Sender)", color = TextGrayMuted, fontSize = 12.sp) },
                        placeholder = { Text("e.g. 01712345678", color = TextGrayMuted, fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandPurplePrimary,
                            unfocusedBorderColor = Color(0xFF2E3D59),
                            focusedContainerColor = Color(0xFF0F172A),
                            unfocusedContainerColor = Color(0xFF0F172A),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("add_money_sender_phone_input")
                    )

                    OutlinedTextField(
                        value = trxId,
                        onValueChange = { viewModel.addMoneyTrxId.value = it },
                        label = { Text("Transaction ID (TrxID)", color = TextGrayMuted, fontSize = 12.sp) },
                        placeholder = { Text("e.g. 9J82KL091", color = TextGrayMuted, fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandPurplePrimary,
                            unfocusedBorderColor = Color(0xFF2E3D59),
                            focusedContainerColor = Color(0xFF0F172A),
                            unfocusedContainerColor = Color(0xFF0F172A),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("add_money_trx_input")
                    )

                    Button(
                        onClick = { viewModel.submitAddMoneyRequest() },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_add_money_btn")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Request Add Money (৳${String.format(Locale.US, "%.0f", effectiveAmount)})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Recent Add Money Requests List
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Deposit Requests History",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "${userRequests.size} Requests",
                    color = TextGrayMuted,
                    fontSize = 12.sp
                )
            }
        }

        if (userRequests.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(20.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No deposit requests yet. Submit your first request above!",
                            color = TextGrayMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else {
            items(userRequests) { req ->
                AddMoneyRequestItemCard(request = req)
            }
        }
    }
}

@Composable
private fun PaymentGatewaySelectorCard(
    name: String,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        color = if (isSelected) color.copy(alpha = 0.2f) else Color(0xFF131C2E),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.5.dp,
            if (isSelected) color else Color(0xFF243048)
        ),
        modifier = modifier
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(color, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun AddMoneyRequestItemCard(request: AddMoneyRequestEntity) {
    val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243048)),
        modifier = Modifier.fillMaxWidth().testTag("deposit_req_${request.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                if (request.paymentMethod.equals("Nagad", ignoreCase = true)) NagadOrange else BkashPink,
                                CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${request.paymentMethod} Deposit",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                StatusBadge(status = request.status)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Amount: ৳${request.amount}", color = GoldCoin, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    Text(text = "TrxID: ${request.transactionId}", color = TextGrayMuted, fontSize = 11.sp)
                    Text(text = "From: ${request.customerNumber}", color = TextGrayMuted, fontSize = 11.sp)
                }

                Text(
                    text = dateFormat.format(Date(request.createdAt)),
                    color = TextGrayMuted,
                    fontSize = 11.sp
                )
            }

            if (request.status == "Rejected" && request.adminNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StatusErrorRed.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Rejection Reason: ${request.adminNote}",
                        color = StatusErrorRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
