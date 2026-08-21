package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import java.util.Locale

@Composable
fun TopUpCheckoutScreen(
    viewModel: TopUpViewModel,
    onBack: () -> Unit,
    onNavigateToAddMoney: () -> Unit
) {
    val product by viewModel.selectedProduct.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val adminSettings by viewModel.adminSettings.collectAsState()

    val inputUid by viewModel.inputUid.collectAsState()
    val inputServer by viewModel.inputServer.collectAsState()
    val detectedPlayerName by viewModel.detectedPlayerName.collectAsState()
    val isVerifyingUid by viewModel.isVerifyingUid.collectAsState()
    val paymentMethod by viewModel.checkoutPaymentMethod.collectAsState()
    val directSenderPhone by viewModel.directPaymentSenderPhone.collectAsState()
    val directTrxId by viewModel.directPaymentTrxId.collectAsState()
    val isSubmitting by viewModel.isSubmittingOrder.collectAsState()

    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    if (product == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(BrandVioletBackground),
            contentAlignment = Alignment.Center
        ) {
            Text("No product selected", color = Color.White)
        }
        return
    }

    val currentProduct = product!!
    val userBalance = currentUser?.walletBalance ?: 0.0
    val isWalletSufficient = userBalance >= currentProduct.price

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandVioletBackground)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrandSurfaceNavy)
                .border(1.dp, BrandBorderViolet, RoundedCornerShape(0.dp))
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("checkout_back_btn")) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                text = "Free Fire Top-Up Checkout",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // STEP 1: Selected Product Card
            StepHeader(stepNumber = "1", title = "Select Recharge")
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandCardDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, BrandBorderVioletMedium),
                modifier = Modifier.fillMaxWidth().testTag("checkout_product_summary")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(BrandPurplePrimary.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Diamond,
                                contentDescription = null,
                                tint = DiamondCyan,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = currentProduct.name,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = if (currentProduct.bonusDiamonds > 0) "+${currentProduct.bonusDiamonds} Bonus Diamond"
                                else currentProduct.description.ifBlank { "Instant Delivery" },
                                color = StatusSuccessGreen,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Text(
                        text = "৳${String.format(Locale.US, "%.0f", currentProduct.price)}",
                        color = GoldCoin,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                }
            }

            // STEP 2: Player Information (UID & Server)
            if (currentProduct.deliveryType != "digital_code") {
                StepHeader(stepNumber = "2", title = "Player Information")
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243048)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Free Fire Player UID",
                            color = TextWhitePrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )

                        OutlinedTextField(
                            value = inputUid,
                            onValueChange = {
                                viewModel.inputUid.value = it
                                if (it.length >= 7) viewModel.validateUid()
                            },
                            placeholder = { Text("Enter 8-10 digit Player UID (e.g. 192837465)", color = TextGrayMuted, fontSize = 12.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            trailingIcon = {
                                if (isVerifyingUid) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = DiamondCyan, strokeWidth = 2.dp)
                                } else if (detectedPlayerName.isNotBlank()) {
                                    Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = "Valid", tint = StatusSuccessGreen)
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandPurplePrimary,
                                unfocusedBorderColor = Color(0xFF2E3D59),
                                focusedContainerColor = Color(0xFF0F172A),
                                unfocusedContainerColor = Color(0xFF0F172A),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("checkout_uid_input")
                        )

                        if (detectedPlayerName.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(StatusSuccessGreen.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = StatusSuccessGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Verified Player: $detectedPlayerName",
                                    color = StatusSuccessGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Server / Region Selector
                        Text(
                            text = "Server / Region",
                            color = TextWhitePrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )

                        val servers = listOf("Bangladesh (BD)", "Singapore", "Global")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            servers.forEach { srv ->
                                val isSel = inputServer == srv
                                Surface(
                                    color = if (isSel) BrandPurplePrimary else Color(0xFF0F172A),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) DiamondCyan else Color(0xFF2E3D59)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { viewModel.inputServer.value = srv }
                                ) {
                                    Text(
                                        text = srv,
                                        color = if (isSel) Color.White else TextGrayMuted,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // STEP 3: Payment Method
            StepHeader(stepNumber = if (currentProduct.deliveryType != "digital_code") "3" else "2", title = "Select Payment")

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Option A: Wallet Balance
                PaymentMethodOptionCard(
                    title = "Wallet Balance (Recommended)",
                    subtitle = "Current: ৳${String.format(Locale.US, "%.0f", userBalance)}",
                    isSelected = paymentMethod == "WALLET",
                    onClick = { viewModel.checkoutPaymentMethod.value = "WALLET" },
                    iconColor = GoldCoin,
                    badgeText = if (isWalletSufficient) "Instant Top-Up" else "Insufficient",
                    badgeColor = if (isWalletSufficient) StatusSuccessGreen else StatusErrorRed
                )

                // If Wallet is selected but insufficient
                if (paymentMethod == "WALLET" && !isWalletSufficient) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = StatusErrorRed.copy(alpha = 0.1f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StatusErrorRed.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Filled.Info, contentDescription = null, tint = StatusErrorRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Insufficient Wallet Balance!",
                                    color = StatusErrorRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "You have ৳${String.format(Locale.US, "%.0f", userBalance)}, but need ৳${String.format(Locale.US, "%.0f", currentProduct.price)}. Please deposit ৳${String.format(Locale.US, "%.0f", currentProduct.price - userBalance)} more.",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = onNavigateToAddMoney,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Add Money to Wallet", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Option B: bKash Direct Send Money
                PaymentMethodOptionCard(
                    title = "bKash (Send Money)",
                    subtitle = "Manual verification",
                    isSelected = paymentMethod == "BKASH",
                    onClick = { viewModel.checkoutPaymentMethod.value = "BKASH" },
                    iconColor = BkashPink
                )

                // Option C: Nagad Direct Send Money
                PaymentMethodOptionCard(
                    title = "Nagad (Send Money)",
                    subtitle = "Manual verification",
                    isSelected = paymentMethod == "NAGAD",
                    onClick = { viewModel.checkoutPaymentMethod.value = "NAGAD" },
                    iconColor = NagadOrange
                )
            }

            // Direct Payment Instructions & Inputs if bKash or Nagad selected
            if (paymentMethod == "BKASH" || paymentMethod == "NAGAD") {
                val merchantNum = if (paymentMethod == "BKASH") adminSettings?.bKashNumber ?: "01768527329" else adminSettings?.nagadNumber ?: "01768527329"
                val gatewayColor = if (paymentMethod == "BKASH") BkashPink else NagadOrange

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, gatewayColor.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().testTag("direct_payment_instruction_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Merchant $paymentMethod Number",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Box(
                                modifier = Modifier
                                    .background(gatewayColor, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = paymentMethod,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        // Copyable Merchant Box
                        Surface(
                            color = Color(0xFF0F172A),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E3D59)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "Amount: ৳${String.format(Locale.US, "%.0f", currentProduct.price)}", color = GoldCoin, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(text = merchantNum, color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                                }
                                Button(
                                    onClick = { clipboardManager.setText(AnnotatedString(merchantNum)) },
                                    colors = ButtonDefaults.buttonColors(containerColor = gatewayColor),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Filled.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Copy", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Bangla Instruction
                        Text(
                            text = adminSettings?.paymentInstructionBn ?: "এই নম্বরে Send Money করুন। Payment করার পর নিচে Transaction ID দিন।",
                            color = Color(0xFFFDE047),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )

                        // Customer sender phone
                        OutlinedTextField(
                            value = directSenderPhone,
                            onValueChange = { viewModel.directPaymentSenderPhone.value = it },
                            placeholder = { Text("Your $paymentMethod Number (11 digits)", color = TextGrayMuted, fontSize = 12.sp) },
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
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Transaction ID
                        OutlinedTextField(
                            value = directTrxId,
                            onValueChange = { viewModel.directPaymentTrxId.value = it },
                            placeholder = { Text("Enter Transaction ID (e.g. BK8912A34)", color = TextGrayMuted, fontSize = 12.sp) },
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
                            modifier = Modifier.fillMaxWidth().testTag("direct_trx_input")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Order Confirmation Button
            Button(
                onClick = { viewModel.submitTopUpOrder() },
                enabled = !isSubmitting && (paymentMethod != "WALLET" || isWalletSufficient),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandPurplePrimary,
                    disabledContainerColor = Color(0xFF334155)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_topup_order_btn")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Security, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Confirm Top-Up (৳${String.format(Locale.US, "%.0f", currentProduct.price)})",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun StepHeader(stepNumber: String, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(BrandPurplePrimary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun PaymentMethodOptionCard(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    iconColor: Color,
    badgeText: String = "",
    badgeColor: Color = StatusSuccessGreen
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF1E293B) else Color(0xFF131C2E)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.5.dp,
            if (isSelected) BrandPurplePrimary else Color(0xFF243048)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .border(
                            2.dp,
                            if (isSelected) BrandPurplePrimary else TextGrayMuted,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(BrandPurplePrimary, CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = subtitle,
                        color = TextGrayMuted,
                        fontSize = 11.sp
                    )
                }
            }

            if (badgeText.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .background(badgeColor.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                        .border(1.dp, badgeColor.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = badgeColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
