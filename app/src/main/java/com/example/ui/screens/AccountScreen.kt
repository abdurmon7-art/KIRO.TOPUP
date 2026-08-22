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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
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
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusSuccessGreen
import com.example.ui.theme.TextGrayMuted
import com.example.ui.theme.TextSlate500
import com.example.ui.theme.TextWhitePrimary
import com.example.ui.viewmodel.ScreenRoute
import com.example.ui.viewmodel.TopUpViewModel
import java.util.Locale

@Composable
fun AccountScreen(
    viewModel: TopUpViewModel,
    onNavigate: (ScreenRoute) -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val userOrders by viewModel.userOrders.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()

    var showAdminPinDialog by remember { mutableStateOf(false) }
    var showUserSwitcherDialog by remember { mutableStateOf(false) }
    var showRegisterDialog by remember { mutableStateOf(false) }

    val completedOrders = userOrders.filter { it.status.equals("completed", ignoreCase = true) }
    val totalSpent = completedOrders.sumOf { it.amount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandVioletBackground)
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 90.dp)
    ) {
        // 1. Profile Header Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BrandCardDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, BrandBorderVioletMedium),
                modifier = Modifier.fillMaxWidth().testTag("account_profile_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(
                                        Brush.linearGradient(listOf(BrandPurplePrimary, DiamondCyan)),
                                        CircleShape
                                    )
                                    .border(2.dp, DiamondCyan, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = currentUser?.name?.take(2)?.uppercase() ?: "US",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 20.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = currentUser?.name ?: "Sopon Ahmed",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = currentUser?.phone ?: "01712345678",
                                    color = TextGrayMuted,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = currentUser?.email ?: "sopon@gmail.com",
                                    color = DiamondCyan,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Role Badge
                        Box(
                            modifier = Modifier
                                .background(
                                    if (currentUser?.role == "admin") GoldCoin.copy(alpha = 0.2f) else BrandPurplePrimary.copy(alpha = 0.2f),
                                    RoundedCornerShape(6.dp)
                                )
                                .border(
                                    1.dp,
                                    if (currentUser?.role == "admin") GoldCoin else BrandPurplePrimary,
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (currentUser?.role == "admin") "ADMIN" else "VERIFIED",
                                color = if (currentUser?.role == "admin") GoldCoin else DiamondCyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = Color(0xFF243048))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Wallet Balance in profile
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Wallet Balance", color = TextGrayMuted, fontSize = 11.sp)
                            Text(
                                text = "৳ ${String.format(Locale.US, "%.2f", currentUser?.walletBalance ?: 0.0)}",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onNavigate(ScreenRoute.ADD_MONEY) },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("+ Add Money", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 2. Stats Row (Total Orders, Completed, Spent)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Orders",
                    value = "${userOrders.size}",
                    subtitle = "Placed",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Delivered",
                    value = "${completedOrders.size}",
                    subtitle = "Success",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Total Spent",
                    value = "৳${String.format(Locale.US, "%.0f", totalSpent)}",
                    subtitle = "Top-Up",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. User Switcher / Demo Accounts Button
        item {
            OutlinedButton(
                onClick = { showUserSwitcherDialog = true },
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DiamondCyan.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().testTag("switch_user_btn")
            ) {
                Icon(imageVector = Icons.Filled.SwapHoriz, contentDescription = null, tint = DiamondCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Switch Demo Account / Register Customer", color = DiamondCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        // 4. Admin Dashboard Access Portal
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (currentUser?.role == "admin") Color(0xFF1E1B4B) else Color(0xFF131C2E)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.5.dp,
                    if (currentUser?.role == "admin") GoldCoin else Color(0xFF243048)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (currentUser?.role == "admin") {
                            onNavigate(ScreenRoute.ADMIN_DASHBOARD)
                        } else {
                            showAdminPinDialog = true
                        }
                    }
                    .testTag("admin_portal_btn")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(GoldCoin.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                tint = GoldCoin,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Admin Management Portal",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (currentUser?.role == "admin") "Tap to open management dashboard" else "Protected • Enter 5-Digit Admin PIN",
                                color = if (currentUser?.role == "admin") StatusSuccessGreen else TextGrayMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = TextGrayMuted)
                }
            }
        }

        // 5. Account Navigation Menu Items
        item {
            Text(
                text = "Account Services",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243048)),
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
            ) {
                Column {
                    AccountMenuItem(
                        icon = Icons.Filled.ReceiptLong,
                        title = "My Orders",
                        subtitle = "Track real-time recharge status",
                        onClick = { onNavigate(ScreenRoute.MY_ORDERS) }
                    )
                    Divider(color = Color(0xFF243048))
                    AccountMenuItem(
                        icon = Icons.Filled.CardGiftcard,
                        title = "My Digital Codes",
                        subtitle = "Vouchers & subscription keys",
                        onClick = { onNavigate(ScreenRoute.MY_CODES) }
                    )
                    Divider(color = Color(0xFF243048))
                    AccountMenuItem(
                        icon = Icons.Filled.History,
                        title = "Wallet History & Statement",
                        subtitle = "View deposits, refunds and debits",
                        onClick = { onNavigate(ScreenRoute.WALLET_HISTORY) }
                    )
                    Divider(color = Color(0xFF243048))
                    AccountMenuItem(
                        icon = Icons.Filled.HeadsetMic,
                        title = "24/7 Support & Help Center",
                        subtitle = "WhatsApp, Telegram & Live Tickets",
                        onClick = { onNavigate(ScreenRoute.SUPPORT) }
                    )
                    Divider(color = Color(0xFF243048))
                    AccountMenuItem(
                        icon = Icons.Filled.Notifications,
                        title = "Notification Center",
                        subtitle = "System alerts and order updates",
                        onClick = { onNavigate(ScreenRoute.NOTIFICATIONS) }
                    )
                }
            }
        }
    }

    // Admin PIN Dialog
    if (showAdminPinDialog) {
        var pin by remember { mutableStateOf("") }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        Dialog(onDismissRequest = { showAdminPinDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, GoldCoin),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Filled.Lock, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Admin Access", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(text = "Enter 5-digit Admin PIN", color = TextGrayMuted, fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = pin,
                        onValueChange = { newValue ->
                            if (newValue.length <= 5 && newValue.all { it.isDigit() }) {
                                pin = newValue
                                errorMessage = null
                            }
                        },
                        placeholder = { Text("Enter 5-digit PIN", color = TextGrayMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        isError = errorMessage != null,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldCoin,
                            unfocusedBorderColor = Color(0xFF2E3D59),
                            focusedContainerColor = Color(0xFF0F172A),
                            unfocusedContainerColor = Color(0xFF0F172A),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("admin_pin_input")
                    )

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = errorMessage!!,
                            color = StatusErrorRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAdminPinDialog = false },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = {
                                if (pin.length != 5) {
                                    errorMessage = "Incorrect password"
                                    viewModel.showToast("Incorrect password", isError = true)
                                } else if (viewModel.authenticateAdmin(pin)) {
                                    showAdminPinDialog = false
                                    onNavigate(ScreenRoute.ADMIN_DASHBOARD)
                                } else {
                                    errorMessage = "Incorrect password"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldCoin, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("admin_pin_submit_btn")
                        ) {
                            Text("Unlock", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // User Switcher Dialog
    if (showUserSwitcherDialog) {
        Dialog(onDismissRequest = { showUserSwitcherDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                border = androidx.compose.foundation.BorderStroke(1.dp, BrandPurplePrimary),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Switch Active Account", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        IconButton(onClick = {
                            showUserSwitcherDialog = false
                            showRegisterDialog = true
                        }) {
                            Icon(imageVector = Icons.Filled.PersonAdd, contentDescription = "Add User", tint = DiamondCyan)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    allUsers.forEach { user ->
                        val isCurrent = user.id == currentUser?.id
                        Surface(
                            color = if (isCurrent) BrandPurplePrimary.copy(alpha = 0.2f) else Color(0xFF0F172A),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isCurrent) DiamondCyan else Color(0xFF2E3D59)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    viewModel.switchUser(user.id)
                                    showUserSwitcherDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = user.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(text = "${user.role.uppercase()} • ৳${String.format(Locale.US, "%.0f", user.walletBalance)}", color = DiamondCyan, fontSize = 11.sp)
                                }
                                if (isCurrent) {
                                    Text(text = "Active", color = StatusSuccessGreen, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showUserSwitcherDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }

    // Register Customer Dialog
    if (showRegisterDialog) {
        var newName by remember { mutableStateOf("") }
        var newEmail by remember { mutableStateOf("") }
        var newPhone by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showRegisterDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, BrandPurplePrimary),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Register New Customer", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Full Name", color = TextGrayMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newEmail,
                        onValueChange = { newEmail = it },
                        label = { Text("Email Address", color = TextGrayMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newPhone,
                        onValueChange = { newPhone = it },
                        label = { Text("Phone Number (11 digits)", color = TextGrayMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(onClick = { showRegisterDialog = false }, modifier = Modifier.weight(1f)) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                viewModel.registerNewCustomer(newName, newEmail, newPhone)
                                showRegisterDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Register")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243048)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, color = TextGrayMuted, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, color = GoldCoin, fontWeight = FontWeight.Black, fontSize = 16.sp)
            Text(text = subtitle, color = TextGrayMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun AccountMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = title, tint = DiamondCyan, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = subtitle, color = TextGrayMuted, fontSize = 11.sp)
            }
        }
        Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = TextGrayMuted, modifier = Modifier.size(18.dp))
    }
}
