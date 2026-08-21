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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BrandPurpleDark
import com.example.ui.theme.BrandPurplePrimary
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusPendingYellow
import com.example.ui.theme.StatusSuccessGreen
import com.example.ui.theme.TextGrayMuted
import com.example.ui.viewmodel.ScreenRoute
import com.example.ui.viewmodel.TopUpViewModel
import java.util.Locale

@Composable
fun AdminDashboardScreen(
    viewModel: TopUpViewModel,
    onNavigate: (ScreenRoute) -> Unit,
    onBackToStore: () -> Unit
) {
    val allOrders by viewModel.allOrders.collectAsState()
    val allDeposits by viewModel.allAddMoneyRequests.collectAsState()
    val allProducts by viewModel.adminProducts.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val allCodes by viewModel.allCodes.collectAsState()
    val adminSettings by viewModel.adminSettings.collectAsState()

    val pendingDeposits = allDeposits.filter { it.status.equals("pending", ignoreCase = true) }
    val pendingOrders = allOrders.filter { it.status.equals("pending", ignoreCase = true) }
    val completedOrders = allOrders.filter { it.status.equals("completed", ignoreCase = true) }
    val totalRevenue = completedOrders.sumOf { it.amount }
    val availableCodes = allCodes.filter { it.status.equals("available", ignoreCase = true) }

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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackToStore) {
                    Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = "KIRO.TOPUP Admin Center",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Box(
                modifier = Modifier
                    .background(GoldCoin.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                    .border(1.dp, GoldCoin, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(text = "SUPER ADMIN", color = GoldCoin, fontWeight = FontWeight.Black, fontSize = 10.sp)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 90.dp)
        ) {
            // 1. Pending Alerts Banner if any
            if (pendingDeposits.isNotEmpty() || pendingOrders.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E1A1A)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StatusErrorRed),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Filled.Warning, contentDescription = null, tint = StatusErrorRed, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Action Required",
                                    color = StatusErrorRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "You have ${pendingDeposits.size} pending bKash/Nagad deposit(s) and ${pendingOrders.size} pending order(s) awaiting processing.",
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // 2. Metrics Overview Grid
            item {
                Text(
                    text = "Business Overview & Stats",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminMetricCard(
                        title = "Total Revenue",
                        value = "৳${String.format(Locale.US, "%.0f", totalRevenue)}",
                        subtitle = "${completedOrders.size} Completed",
                        color = GoldCoin,
                        modifier = Modifier.weight(1f)
                    )
                    AdminMetricCard(
                        title = "Pending Deposits",
                        value = "${pendingDeposits.size}",
                        subtitle = "Needs approval",
                        color = if (pendingDeposits.isNotEmpty()) StatusPendingYellow else StatusSuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminMetricCard(
                        title = "Total Orders",
                        value = "${allOrders.size}",
                        subtitle = "${pendingOrders.size} Pending",
                        color = DiamondCyan,
                        modifier = Modifier.weight(1f)
                    )
                    AdminMetricCard(
                        title = "Digital Stock",
                        value = "${availableCodes.size}",
                        subtitle = "Available Codes",
                        color = StatusSuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Admin Management Navigation Tiles
            item {
                Text(
                    text = "Management Modules",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            // Module 1: Deposits
            item {
                AdminNavTile(
                    title = "Deposit Requests (Add Money)",
                    subtitle = "Approve or reject bKash / Nagad deposits",
                    icon = Icons.Filled.AccountBalanceWallet,
                    iconTint = BkashPink,
                    badgeCount = pendingDeposits.size,
                    onClick = { onNavigate(ScreenRoute.ADMIN_DEPOSITS) },
                    testTag = "admin_tile_deposits"
                )
            }

            // Module 2: Orders
            item {
                AdminNavTile(
                    title = "Orders & Top-Up Delivery",
                    subtitle = "Process, complete, cancel and refund Free Fire orders",
                    icon = Icons.Filled.ReceiptLong,
                    iconTint = DiamondCyan,
                    badgeCount = pendingOrders.size,
                    onClick = { onNavigate(ScreenRoute.ADMIN_ORDERS) },
                    testTag = "admin_tile_orders"
                )
            }

            // Module 3: Product Pricing & Catalog
            item {
                AdminNavTile(
                    title = "Product Catalog & Pricing",
                    subtitle = "Edit diamond prices (৳), add products, toggle stock",
                    icon = Icons.Filled.Diamond,
                    iconTint = GoldCoin,
                    badgeCount = 0,
                    onClick = { onNavigate(ScreenRoute.ADMIN_PRODUCTS) },
                    testTag = "admin_tile_products"
                )
            }

            // Module 4: Payment Numbers & Settings
            item {
                AdminNavTile(
                    title = "Payment Numbers & System Settings",
                    subtitle = "Update bKash/Nagad merchant numbers & notice text",
                    icon = Icons.Filled.Settings,
                    iconTint = BrandPurplePrimary,
                    badgeCount = 0,
                    onClick = { onNavigate(ScreenRoute.ADMIN_SETTINGS) },
                    testTag = "admin_tile_settings"
                )
            }

            // Module 5: User Management & Wallet Adjustment
            item {
                AdminNavTile(
                    title = "User Management & Wallets",
                    subtitle = "View ${allUsers.size} customers, adjust balances, toggle bans",
                    icon = Icons.Filled.People,
                    iconTint = StatusSuccessGreen,
                    badgeCount = 0,
                    onClick = { onNavigate(ScreenRoute.ADMIN_USERS) },
                    testTag = "admin_tile_users"
                )
            }

            // Module 6: Digital Voucher Stock
            item {
                AdminNavTile(
                    title = "Digital Voucher Codes Stock",
                    subtitle = "Upload and manage subscription / game codes",
                    icon = Icons.Filled.CardGiftcard,
                    iconTint = DiamondCyan,
                    badgeCount = 0,
                    onClick = { onNavigate(ScreenRoute.ADMIN_CODES) },
                    testTag = "admin_tile_codes"
                )
            }

            // Module 7: Security Audit Logs
            item {
                AdminNavTile(
                    title = "Security Audit Logs",
                    subtitle = "View immutable logs of all admin actions",
                    icon = Icons.Filled.History,
                    iconTint = TextGrayMuted,
                    badgeCount = 0,
                    onClick = { onNavigate(ScreenRoute.ADMIN_AUDIT) },
                    testTag = "admin_tile_audit"
                )
            }
        }
    }
}

@Composable
private fun AdminMetricCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, color = TextGrayMuted, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, color = color, fontWeight = FontWeight.Black, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, color = TextGrayMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun AdminNavTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    badgeCount: Int,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF243048)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(iconTint.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = subtitle, color = TextGrayMuted, fontSize = 11.sp)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (badgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .background(StatusErrorRed, RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(text = "$badgeCount New", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = TextGrayMuted)
            }
        }
    }
}
