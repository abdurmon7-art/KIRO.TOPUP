package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.OrderEntity
import com.example.ui.components.AppBottomNavBar
import com.example.ui.components.AppHeader
import com.example.ui.components.FloatingSupportButton
import com.example.ui.components.OrderReceiptDialog
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AddMoneyScreen
import com.example.ui.screens.AdminAuditScreen
import com.example.ui.screens.AdminCodesScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminDepositsScreen
import com.example.ui.screens.AdminOrdersScreen
import com.example.ui.screens.AdminProductsScreen
import com.example.ui.screens.AdminSettingsScreen
import com.example.ui.screens.AdminUsersScreen
import com.example.ui.screens.FreeFireUidLookupScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyCodesScreen
import com.example.ui.screens.MyOrdersScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.TopUpCheckoutScreen
import com.example.ui.screens.WalletHistoryScreen
import com.example.ui.theme.BrandVioletBackground
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.StatusErrorRed
import com.example.ui.viewmodel.ScreenRoute
import com.example.ui.viewmodel.TopUpViewModel
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {

    private val viewModel: TopUpViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                MainAppContent(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: TopUpViewModel) {
    val currentRoute by viewModel.currentRoute.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val notifications by viewModel.userNotifications.collectAsState()
    val adminSettings by viewModel.adminSettings.collectAsState()
    val showReceipt by viewModel.showReceiptDialog.collectAsState()
    val latestOrder by viewModel.latestCompletedOrder.collectAsState()

    var viewingReceiptOrder by remember { mutableStateOf<OrderEntity?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val unreadNotifs = notifications.count { !it.isRead }

    // Toast and Snackbar Listener
    LaunchedEffect(Unit) {
        viewModel.toastEvents.collectLatest { event ->
            Toast.makeText(context, event.message, if (event.isError) Toast.LENGTH_LONG else Toast.LENGTH_SHORT).show()
            snackbarHostState.showSnackbar(event.message)
        }
    }

    // Handle Android Back Navigation
    BackHandler(enabled = currentRoute != ScreenRoute.HOME) {
        when (currentRoute) {
            ScreenRoute.CHECKOUT, ScreenRoute.WALLET_HISTORY, ScreenRoute.SUPPORT, ScreenRoute.NOTIFICATIONS -> {
                viewModel.navigateTo(ScreenRoute.HOME)
            }
            ScreenRoute.ADMIN_DEPOSITS, ScreenRoute.ADMIN_ORDERS, ScreenRoute.ADMIN_PRODUCTS,
            ScreenRoute.ADMIN_SETTINGS, ScreenRoute.ADMIN_USERS, ScreenRoute.ADMIN_CODES, ScreenRoute.ADMIN_AUDIT -> {
                viewModel.navigateTo(ScreenRoute.ADMIN_DASHBOARD)
            }
            ScreenRoute.ADMIN_DASHBOARD -> {
                viewModel.navigateTo(ScreenRoute.ACCOUNT)
            }
            else -> viewModel.navigateTo(ScreenRoute.HOME)
        }
    }

    val isCustomerBottomNavRoute = currentRoute in listOf(
        ScreenRoute.HOME,
        ScreenRoute.MY_ORDERS,
        ScreenRoute.ADD_MONEY,
        ScreenRoute.MY_CODES,
        ScreenRoute.ACCOUNT
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("app_main_scaffold"),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (isCustomerBottomNavRoute) {
                AppHeader(
                    currentUser = currentUser,
                    unreadNotificationsCount = unreadNotifs,
                    currentRoute = currentRoute,
                    onNavigate = { viewModel.navigateTo(it) },
                    onSwitchUserClick = { viewModel.navigateTo(ScreenRoute.ACCOUNT) }
                )
            }
        },
        bottomBar = {
            if (isCustomerBottomNavRoute) {
                AppBottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { viewModel.navigateTo(it) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BrandVioletBackground)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Global Notice / Announcement Banner if configured
                if (adminSettings?.noticeBanner?.isNotBlank() == true && isCustomerBottomNavRoute) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF3B1D82))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "📢 ${adminSettings!!.noticeBanner}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Maintenance Notice if active
                if (adminSettings?.maintenanceMode == true) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StatusErrorRed)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "⚠️ MAINTENANCE MODE ACTIVE: Top-ups temporarily queued.",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Router
                Box(modifier = Modifier.fillMaxSize()) {
                    when (currentRoute) {
                        ScreenRoute.HOME -> HomeScreen(
                            viewModel = viewModel,
                            onProductClick = { product -> viewModel.startCheckout(product) },
                            onAddMoneyClick = { viewModel.navigateTo(ScreenRoute.ADD_MONEY) }
                        )

                        ScreenRoute.CHECKOUT -> TopUpCheckoutScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateTo(ScreenRoute.HOME) },
                            onNavigateToAddMoney = { viewModel.navigateTo(ScreenRoute.ADD_MONEY) }
                        )

                        ScreenRoute.ADD_MONEY -> AddMoneyScreen(
                            viewModel = viewModel,
                            onNavigateToHistory = { viewModel.navigateTo(ScreenRoute.WALLET_HISTORY) }
                        )

                        ScreenRoute.MY_ORDERS -> MyOrdersScreen(
                            viewModel = viewModel,
                            onViewReceipt = { order -> viewingReceiptOrder = order },
                            onReorder = { order ->
                                val prod = viewModel.allProducts.value.find { it.id == order.productId }
                                if (prod != null) {
                                    viewModel.inputUid.value = order.uid
                                    viewModel.startCheckout(prod)
                                } else {
                                    viewModel.navigateTo(ScreenRoute.HOME)
                                }
                            }
                        )

                        ScreenRoute.MY_CODES -> MyCodesScreen(
                            viewModel = viewModel
                        )

                        ScreenRoute.ACCOUNT -> AccountScreen(
                            viewModel = viewModel,
                            onNavigate = { viewModel.navigateTo(it) }
                        )

                        ScreenRoute.WALLET_HISTORY -> WalletHistoryScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateTo(ScreenRoute.ACCOUNT) }
                        )

                        ScreenRoute.SUPPORT -> SupportScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateTo(ScreenRoute.ACCOUNT) }
                        )

                        ScreenRoute.NOTIFICATIONS -> NotificationsScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateTo(ScreenRoute.HOME) }
                        )

                        ScreenRoute.UID_LOOKUP -> FreeFireUidLookupScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateTo(ScreenRoute.HOME) }
                        )

                        // Admin Screens
                        ScreenRoute.ADMIN_DASHBOARD -> AdminDashboardScreen(
                            viewModel = viewModel,
                            onNavigate = { viewModel.navigateTo(it) },
                            onBackToStore = { viewModel.navigateTo(ScreenRoute.HOME) }
                        )

                        ScreenRoute.ADMIN_DEPOSITS -> AdminDepositsScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateTo(ScreenRoute.ADMIN_DASHBOARD) }
                        )

                        ScreenRoute.ADMIN_ORDERS -> AdminOrdersScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateTo(ScreenRoute.ADMIN_DASHBOARD) }
                        )

                        ScreenRoute.ADMIN_PRODUCTS -> AdminProductsScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateTo(ScreenRoute.ADMIN_DASHBOARD) }
                        )

                        ScreenRoute.ADMIN_SETTINGS -> AdminSettingsScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateTo(ScreenRoute.ADMIN_DASHBOARD) }
                        )

                        ScreenRoute.ADMIN_USERS -> AdminUsersScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateTo(ScreenRoute.ADMIN_DASHBOARD) }
                        )

                        ScreenRoute.ADMIN_CODES -> AdminCodesScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateTo(ScreenRoute.ADMIN_DASHBOARD) }
                        )

                        ScreenRoute.ADMIN_AUDIT -> AdminAuditScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateTo(ScreenRoute.ADMIN_DASHBOARD) }
                        )
                    }
                }
            }

            // Floating Support Button on Customer Pages
            if (isCustomerBottomNavRoute) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    FloatingSupportButton(
                        onClick = { viewModel.navigateTo(ScreenRoute.SUPPORT) }
                    )
                }
            }

            // Order Receipt Dialog (Auto after checkout or manual from My Orders)
            if (showReceipt && latestOrder != null) {
                OrderReceiptDialog(
                    order = latestOrder!!,
                    onDismiss = {
                        viewModel.showReceiptDialog.value = false
                        viewModel.navigateTo(ScreenRoute.MY_ORDERS)
                    },
                    onReorder = {
                        viewModel.showReceiptDialog.value = false
                        viewModel.navigateTo(ScreenRoute.HOME)
                    }
                )
            }

            if (viewingReceiptOrder != null) {
                OrderReceiptDialog(
                    order = viewingReceiptOrder!!,
                    onDismiss = { viewingReceiptOrder = null },
                    onReorder = {
                        val order = viewingReceiptOrder!!
                        viewingReceiptOrder = null
                        val prod = viewModel.allProducts.value.find { it.id == order.productId }
                        if (prod != null) {
                            viewModel.inputUid.value = order.uid
                            viewModel.startCheckout(prod)
                        }
                    }
                )
            }
        }
    }
}
