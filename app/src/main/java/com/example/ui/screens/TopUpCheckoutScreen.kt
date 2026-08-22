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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BrandBorderViolet
import com.example.ui.theme.BrandBorderVioletGlow
import com.example.ui.theme.BrandBorderVioletMedium
import com.example.ui.theme.BrandCardDark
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
    val ffConfig by viewModel.freeFireConfig.collectAsState()
    val activeRegions by viewModel.activeRegions.collectAsState()

    val inputUid by viewModel.inputUid.collectAsState()
    val inputServer by viewModel.inputServer.collectAsState()
    val detectedPlayerName by viewModel.detectedPlayerName.collectAsState()
    val verifiedPlayerInfo by viewModel.verifiedPlayerInfo.collectAsState()
    val playerCheckError by viewModel.playerCheckError.collectAsState()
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
    val isDigitalCode = currentProduct.deliveryType == "digital_code"
    val skipUidValidation = ffConfig?.skipUidValidation ?: false
    val isPlayerValidated = isDigitalCode || skipUidValidation || (verifiedPlayerInfo != null && verifiedPlayerInfo!!.success)

    val userBalance = currentUser?.walletBalance ?: 0.0
    val isWalletSufficient = userBalance >= currentProduct.price

    // Regions list with fallback
    val availableRegions = if (activeRegions.isNotEmpty()) {
        activeRegions
    } else {
        listOf(
            com.example.data.model.FreeFireRegionEntity("bd", "Bangladesh", "BD", true, 0),
            com.example.data.model.FreeFireRegionEntity("sg", "Singapore", "SG", true, 1),
            com.example.data.model.FreeFireRegionEntity("ind", "India", "IND", true, 2),
            com.example.data.model.FreeFireRegionEntity("id", "Indonesia", "ID", true, 3),
            com.example.data.model.FreeFireRegionEntity("global", "Global", "GLOBAL", true, 4)
        )
    }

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
            StepHeader(stepNumber = "1", title = "Select Recharge Package")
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

            // STEP 2: Player Information (UID & Server) + Check Player
            if (!isDigitalCode) {
                StepHeader(stepNumber = "2", title = "Player Information & Verification")
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isPlayerValidated && verifiedPlayerInfo != null) StatusSuccessGreen else Color(0xFF243048)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("player_info_card")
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
                                // Reset verified state if user edits UID
                                if (viewModel.verifiedPlayerInfo.value?.uid != it.trim()) {
                                    viewModel.verifiedPlayerInfo.value = null
                                    viewModel.playerCheckError.value = null
                                    viewModel.detectedPlayerName.value = ""
                                }
                            },
                            placeholder = { Text("Enter 8-10 digit Player UID (e.g. 192837465)", color = TextGrayMuted, fontSize = 12.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            trailingIcon = {
                                if (isVerifyingUid) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = DiamondCyan, strokeWidth = 2.dp)
                                } else if (verifiedPlayerInfo != null && verifiedPlayerInfo!!.success) {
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

                        // Server / Region Selector
                        Text(
                            text = "Server / Region",
                            color = TextWhitePrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            availableRegions.take(4).forEach { reg ->
                                val isSel = inputServer == reg.providerCode || inputServer == reg.displayName
                                Surface(
                                    color = if (isSel) BrandPurplePrimary else Color(0xFF0F172A),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) DiamondCyan else Color(0xFF2E3D59)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            viewModel.inputServer.value = reg.providerCode
                                            viewModel.inputServerName.value = "${reg.displayName} (${reg.providerCode})"
                                            // Reset verified state if user changes server
                                            if (viewModel.verifiedPlayerInfo.value?.region != reg.providerCode) {
                                                viewModel.verifiedPlayerInfo.value = null
                                                viewModel.playerCheckError.value = null
                                            }
                                        }
                                ) {
                                    Text(
                                        text = "${reg.displayName}\n(${reg.providerCode})",
                                        color = if (isSel) Color.White else TextGrayMuted,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        lineHeight = 13.sp
                                    )
                                }
                            }
                        }

                        // "Check Player" Action Button
                        Button(
                            onClick = { viewModel.validatePlayerUid() },
                            enabled = !isVerifyingUid && inputUid.trim().length >= 7,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPlayerValidated && verifiedPlayerInfo != null) Color(0xFF065F46) else Color(0xFF0284C7),
                                disabledContainerColor = Color(0xFF1E293B)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("check_player_btn")
                        ) {
                            if (isVerifyingUid) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Checking Player Information...", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(
                                    imageVector = if (isPlayerValidated && verifiedPlayerInfo != null) Icons.Filled.Check else Icons.Filled.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPlayerValidated && verifiedPlayerInfo != null) "Re-Check Player" else "Check Player",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        // API Response: Player Found ✓
                        if (verifiedPlayerInfo != null && verifiedPlayerInfo!!.success) {
                            val player = verifiedPlayerInfo!!
                            Surface(
                                color = Color(0xFF064E3B).copy(alpha = 0.4f),
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, StatusSuccessGreen),
                                modifier = Modifier.fillMaxWidth().testTag("player_verified_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.VerifiedUser,
                                                contentDescription = null,
                                                tint = StatusSuccessGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Player Found ✓",
                                                color = StatusSuccessGreen,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 14.sp
                                            )
                                        }

                                        if (player.isMock) {
                                            Box(
                                                modifier = Modifier
                                                    .background(GoldCoin.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("Simulation Mode", color = GoldCoin, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    Divider(color = StatusSuccessGreen.copy(alpha = 0.3f))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Player UID:", color = TextGrayMuted, fontSize = 11.sp)
                                            Text(player.uid, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Server:", color = TextGrayMuted, fontSize = 11.sp)
                                            Text("${player.region} / Bangladesh", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Player Name:", color = TextGrayMuted, fontSize = 11.sp)
                                            Text(
                                                text = player.playerName,
                                                color = DiamondCyan,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 15.sp
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .background(StatusSuccessGreen, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text("Confirmed Player", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    // Display Extended Profile Stats (Level, Likes, BR Rank, CS Rank)
                                    if (player.level > 0 || player.brRank.isNotBlank() || player.likes > 0) {
                                        Divider(color = StatusSuccessGreen.copy(alpha = 0.2f))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Level: Lv. ${player.level}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            Text("Likes: ${player.likes} ❤️", color = Color(0xFFF43F5E), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            Text("BR: ${player.brRank.ifBlank { "Unranked" }}", color = DiamondCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        if (player.csRank.isNotBlank()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("CS Rank: ${player.csRank}", color = BrandPurpleLight, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                                if (player.guildName.isNotBlank()) {
                                                    Text("Guild: ${player.guildName}", color = GoldCoin, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // API Response: Player Not Found Error
                        if (playerCheckError != null) {
                            Surface(
                                color = StatusErrorRed.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, StatusErrorRed.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth().testTag("player_error_card")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = StatusErrorRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = playerCheckError ?: "Player not found. Please check your UID and server.",
                                        color = StatusErrorRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // STEP 3: Payment Method
            StepHeader(stepNumber = if (!isDigitalCode) "3" else "2", title = "Select Payment")

            if (!isPlayerValidated) {
                // Notice to verify player first
                Surface(
                    color = Color(0xFF1E293B),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Filled.Info, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Please enter your UID and click 'Check Player' above to unlock payment.",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.then(if (!isPlayerValidated) Modifier.background(Color.Transparent) else Modifier)
            ) {
                // Option A: Wallet Balance
                PaymentMethodOptionCard(
                    title = "Wallet Balance (Recommended)",
                    subtitle = "Current: ৳${String.format(Locale.US, "%.0f", userBalance)}",
                    isSelected = paymentMethod == "WALLET",
                    onClick = { if (isPlayerValidated) viewModel.checkoutPaymentMethod.value = "WALLET" },
                    iconColor = GoldCoin,
                    badgeText = if (isWalletSufficient) "Instant Top-Up" else "Insufficient",
                    badgeColor = if (isWalletSufficient) StatusSuccessGreen else StatusErrorRed,
                    enabled = isPlayerValidated
                )

                // If Wallet is selected but insufficient
                if (paymentMethod == "WALLET" && !isWalletSufficient && isPlayerValidated) {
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
                    onClick = { if (isPlayerValidated) viewModel.checkoutPaymentMethod.value = "BKASH" },
                    iconColor = BkashPink,
                    enabled = isPlayerValidated
                )

                // Option C: Nagad Direct Send Money
                PaymentMethodOptionCard(
                    title = "Nagad (Send Money)",
                    subtitle = "Manual verification",
                    isSelected = paymentMethod == "NAGAD",
                    onClick = { if (isPlayerValidated) viewModel.checkoutPaymentMethod.value = "NAGAD" },
                    iconColor = NagadOrange,
                    enabled = isPlayerValidated
                )
            }

            // Direct Payment Instructions & Inputs if bKash or Nagad selected
            if (isPlayerValidated && (paymentMethod == "BKASH" || paymentMethod == "NAGAD")) {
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
                enabled = isPlayerValidated && !isSubmitting && (paymentMethod != "WALLET" || isWalletSufficient),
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
                            text = if (isPlayerValidated) "Confirm Top-Up (৳${String.format(Locale.US, "%.0f", currentProduct.price)})" else "Check Player to Continue",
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
    badgeColor: Color = StatusSuccessGreen,
    enabled: Boolean = true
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
            .clickable(enabled = enabled) { onClick() }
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
                        .size(38.dp)
                        .background(iconColor.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        color = if (enabled) Color.White else TextGrayMuted,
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
                        .background(badgeColor.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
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
