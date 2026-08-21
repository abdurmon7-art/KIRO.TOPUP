package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.model.OrderEntity
import com.example.data.model.UserEntity
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BrandBorderViolet
import com.example.ui.theme.BrandBorderVioletGlow
import com.example.ui.theme.BrandBorderVioletMedium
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
import com.example.ui.theme.StatusPendingYellow
import com.example.ui.theme.StatusProcessingBlue
import com.example.ui.theme.StatusSuccessGreen
import com.example.ui.theme.TextGrayMuted
import com.example.ui.theme.TextSlate500
import com.example.ui.theme.TextWhitePrimary
import com.example.ui.viewmodel.ScreenRoute
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppHeader(
    currentUser: UserEntity?,
    unreadNotificationsCount: Int,
    currentRoute: ScreenRoute,
    onNavigate: (ScreenRoute) -> Unit,
    onSwitchUserClick: () -> Unit
) {
    Surface(
        color = BrandSurfaceNavy,
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = BrandBorderViolet,
                shape = RoundedCornerShape(0.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Logo + Brand Name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable { onNavigate(ScreenRoute.HOME) }
                    .testTag("app_logo_header")
            ) {
                // Gradient badge with KT
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF7C3AED), Color(0xFFD946EF))
                            )
                        )
                        .border(1.dp, Color(0xFFD946EF).copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "KT",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "PREMIUM",
                            color = BrandPurpleLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF006A4E), RoundedCornerShape(3.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "BD",
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = "KIRO.TOPUP",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        letterSpacing = 0.3.sp
                    )
                }
            }

            // Right actions: Real Wallet Balance Chip & Notifications & Switcher
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Wallet Balance Button (৳ REAL BALANCE)
                Surface(
                    color = Color(0xFF4C1D95).copy(alpha = 0.35f),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BrandBorderVioletMedium),
                    modifier = Modifier
                        .clickable { onNavigate(ScreenRoute.ADD_MONEY) }
                        .testTag("wallet_balance_header_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "৳",
                            color = Color(0xFFC4B5FD),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format(Locale.US, "%.2f", currentUser?.walletBalance ?: 0.0),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                // Notification Bell
                IconButton(
                    onClick = { onNavigate(ScreenRoute.NOTIFICATIONS) },
                    modifier = Modifier
                        .size(34.dp)
                        .background(Color(0xFF1E293B), CircleShape)
                        .border(1.dp, BrandBorderViolet, CircleShape)
                        .testTag("notifications_bell_btn")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotificationsCount > 0) {
                                Badge(
                                    containerColor = StatusErrorRed,
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = "$unreadNotificationsCount",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Notifications",
                            tint = if (currentRoute == ScreenRoute.NOTIFICATIONS) BrandPurplePrimary else Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                // Profile / User Switcher
                IconButton(
                    onClick = onSwitchUserClick,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (currentUser?.role == "admin") BrandPurplePrimary else Color(0xFF334155),
                            CircleShape
                        )
                        .border(1.5.dp, BrandBorderVioletGlow, CircleShape)
                        .testTag("user_avatar_btn")
                ) {
                    if (currentUser?.role == "admin") {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Admin",
                            tint = GoldCoin,
                            modifier = Modifier.size(17.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Profile",
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppBottomNavBar(
    currentRoute: ScreenRoute,
    onNavigate: (ScreenRoute) -> Unit
) {
    Surface(
        color = BrandSurfaceNavy,
        shadowElevation = 20.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .border(1.dp, BrandBorderViolet, RoundedCornerShape(0.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            // Tab 1: Home
            BottomNavItem(
                icon = if (currentRoute == ScreenRoute.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                label = "Home",
                isSelected = currentRoute == ScreenRoute.HOME,
                onClick = { onNavigate(ScreenRoute.HOME) },
                testTag = "nav_home"
            )

            // Tab 2: My Orders
            BottomNavItem(
                icon = if (currentRoute == ScreenRoute.MY_ORDERS) Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong,
                label = "Orders",
                isSelected = currentRoute == ScreenRoute.MY_ORDERS,
                onClick = { onNavigate(ScreenRoute.MY_ORDERS) },
                testTag = "nav_my_orders"
            )

            // Tab 3: + Add Money (Special Center Elevated Button)
            Box(
                modifier = Modifier
                    .offset(y = (-10).dp)
                    .clickable { onNavigate(ScreenRoute.ADD_MONEY) }
                    .testTag("nav_add_money_center"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .shadow(12.dp, RoundedCornerShape(16.dp), spotColor = BrandPurplePrimary)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF8B5CF6), Color(0xFF4338CA))
                                ),
                                RoundedCornerShape(16.dp)
                            )
                            .border(3.dp, BrandSurfaceNavy, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add Money",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "ADD MONEY",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (currentRoute == ScreenRoute.ADD_MONEY) BrandPurpleLight else TextSlate500
                    )
                }
            }

            // Tab 4: My Codes
            BottomNavItem(
                icon = if (currentRoute == ScreenRoute.MY_CODES) Icons.Filled.CardGiftcard else Icons.Outlined.CardGiftcard,
                label = "Codes",
                isSelected = currentRoute == ScreenRoute.MY_CODES,
                onClick = { onNavigate(ScreenRoute.MY_CODES) },
                testTag = "nav_my_codes"
            )

            // Tab 5: My Account
            BottomNavItem(
                icon = if (currentRoute == ScreenRoute.ACCOUNT) Icons.Filled.Person else Icons.Outlined.Person,
                label = "Account",
                isSelected = currentRoute == ScreenRoute.ACCOUNT,
                onClick = { onNavigate(ScreenRoute.ACCOUNT) },
                testTag = "nav_my_account"
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) BrandPurplePrimary else TextSlate500,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label.uppercase(),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) BrandPurplePrimary else TextSlate500
        )
    }
}

@Composable
fun FloatingSupportButton(
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = Modifier
            .padding(bottom = 76.dp, end = 16.dp)
            .scale(scale)
            .shadow(16.dp, CircleShape, spotColor = BrandPurplePrimary)
            .size(54.dp)
            .clip(CircleShape)
            .background(Color(0xFF7C3AED))
            .border(3.dp, BrandVioletBackground, CircleShape)
            .clickable { onClick() }
            .testTag("floating_support_btn"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.HeadsetMic,
            contentDescription = "Support",
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun StatusBadge(status: String) {
    val (bgColor, textColor) = when (status.lowercase()) {
        "completed", "approved" -> Pair(StatusSuccessGreen.copy(alpha = 0.2f), StatusSuccessGreen)
        "pending" -> Pair(StatusPendingYellow.copy(alpha = 0.2f), StatusPendingYellow)
        "processing" -> Pair(StatusProcessingBlue.copy(alpha = 0.2f), StatusProcessingBlue)
        "failed", "rejected", "cancelled" -> Pair(StatusErrorRed.copy(alpha = 0.2f), StatusErrorRed)
        else -> Pair(Color.Gray.copy(alpha = 0.2f), Color.White)
    }

    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(6.dp))
            .border(1.dp, textColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = status,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun OrderReceiptDialog(
    order: OrderEntity,
    onDismiss: () -> Unit,
    onReorder: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E)),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, BrandPurplePrimary.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("order_receipt_modal")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Icon & Title
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(StatusSuccessGreen.copy(alpha = 0.15f), CircleShape)
                        .border(1.5.dp, StatusSuccessGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Success",
                        tint = StatusSuccessGreen,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "KIRO.TOPUP RECEIPT",
                    color = DiamondCyan,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Order #${order.id}",
                    color = TextGrayMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(14.dp))
                Divider(color = Color(0xFF2D3748), thickness = 1.dp)
                Spacer(modifier = Modifier.height(14.dp))

                // Detail Rows
                ReceiptRow(label = "Product", value = order.productName)
                if (order.uid.isNotBlank() && order.uid != "VOUCHER-CODE") {
                    ReceiptRow(label = "Player UID", value = order.uid, canCopy = true)
                }
                if (order.playerName.isNotBlank()) {
                    ReceiptRow(label = "Player Name", value = order.playerName, valueColor = DiamondCyan, isBold = true)
                }
                ReceiptRow(label = "Region", value = order.server)
                ReceiptRow(label = "Amount", value = "৳${order.amount}", isBold = true, valueColor = GoldCoin)
                ReceiptRow(label = "Payment Method", value = order.paymentMethod)
                if (order.transactionId.isNotBlank()) {
                    ReceiptRow(label = "Transaction ID", value = order.transactionId, canCopy = true)
                }
                if (order.providerOrderId.isNotBlank()) {
                    ReceiptRow(label = "Provider Ref ID", value = order.providerOrderId, canCopy = true)
                }
                if (order.digitalCode.isNotBlank()) {
                    ReceiptRow(label = "Digital Code", value = order.digitalCode, canCopy = true, valueColor = DiamondCyan)
                }
                ReceiptRow(label = "Date", value = dateFormat.format(Date(order.createdAt)))
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Status", color = TextGrayMuted, fontSize = 13.sp)
                    StatusBadge(status = order.status)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val receiptText = """
                                KIRO.TOPUP OFFICIAL RECEIPT
                                ---------------------------
                                Order ID: #${order.id}
                                Product: ${order.productName}
                                UID: ${order.uid}
                                Amount: ৳${order.amount}
                                Payment: ${order.paymentMethod}
                                TrxID: ${order.transactionId}
                                Status: ${order.status}
                                Date: ${dateFormat.format(Date(order.createdAt))}
                            """.trimIndent()
                            clipboardManager.setText(AnnotatedString(receiptText))
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy", fontSize = 12.sp)
                    }

                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptRow(
    label: String,
    value: String,
    canCopy: Boolean = false,
    isBold: Boolean = false,
    valueColor: Color = Color.White
) {
    val clipboardManager = LocalClipboardManager.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = TextGrayMuted, fontSize = 13.sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = if (canCopy) Modifier.clickable { clipboardManager.setText(AnnotatedString(value)) } else Modifier
        ) {
            Text(
                text = value,
                color = valueColor,
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (canCopy) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Copy",
                    tint = DiamondCyan,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
