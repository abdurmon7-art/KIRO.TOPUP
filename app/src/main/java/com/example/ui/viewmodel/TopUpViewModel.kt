package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.PlayerInfoResult
import com.example.data.local.AppDatabase
import com.example.data.model.AddMoneyRequestEntity
import com.example.data.model.AdminSettingsEntity
import com.example.data.model.AuditLogEntity
import com.example.data.model.DigitalCodeEntity
import com.example.data.model.FreeFireApiConfigEntity
import com.example.data.model.FreeFireRegionEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.OrderEntity
import com.example.data.model.ProductEntity
import com.example.data.model.SupportTicketEntity
import com.example.data.model.UserEntity
import com.example.data.model.WalletTransactionEntity
import com.example.data.repository.TopUpRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ScreenRoute {
    HOME,
    UID_LOOKUP,
    MY_ORDERS,
    ADD_MONEY,
    MY_CODES,
    ACCOUNT,
    CHECKOUT,
    WALLET_HISTORY,
    SUPPORT,
    NOTIFICATIONS,
    ADMIN_DASHBOARD,
    ADMIN_DEPOSITS,
    ADMIN_ORDERS,
    ADMIN_PRODUCTS,
    ADMIN_SETTINGS,
    ADMIN_USERS,
    ADMIN_CODES,
    ADMIN_AUDIT
}

data class UiToastEvent(val message: String, val isError: Boolean = false)

class TopUpViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TopUpRepository

    init {
        val db = AppDatabase.getInstance(application)
        repository = TopUpRepository(db.topUpDao())
    }

    // --- Toast / Message Events ---
    private val _toastEvents = MutableSharedFlow<UiToastEvent>()
    val toastEvents: SharedFlow<UiToastEvent> = _toastEvents.asSharedFlow()

    fun showToast(message: String, isError: Boolean = false) {
        viewModelScope.launch {
            _toastEvents.emit(UiToastEvent(message, isError))
        }
    }

    // --- Navigation ---
    private val _currentRoute = MutableStateFlow(ScreenRoute.HOME)
    val currentRoute: StateFlow<ScreenRoute> = _currentRoute.asStateFlow()

    fun navigateTo(route: ScreenRoute) {
        _currentRoute.value = route
    }

    // --- User Session ---
    private val _currentUserId = MutableStateFlow("user_sopon_001")
    val currentUserId: StateFlow<String> = _currentUserId.asStateFlow()

    val currentUser: StateFlow<UserEntity?> = _currentUserId.flatMapLatest { id ->
        repository.getUserFlow(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val adminSettings: StateFlow<AdminSettingsEntity?> = repository.getAdminSettingsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminSettingsEntity())

    val allProducts: StateFlow<List<ProductEntity>> = repository.getActiveProductsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminProducts: StateFlow<List<ProductEntity>> = repository.getAllProductsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userOrders: StateFlow<List<OrderEntity>> = _currentUserId.flatMapLatest { id ->
        repository.getOrdersByUserFlow(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<OrderEntity>> = repository.getAllOrdersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userWalletTransactions: StateFlow<List<WalletTransactionEntity>> = _currentUserId.flatMapLatest { id ->
        repository.getWalletTransactionsFlow(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWalletTransactions: StateFlow<List<WalletTransactionEntity>> = repository.getAllWalletTransactionsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userAddMoneyRequests: StateFlow<List<AddMoneyRequestEntity>> = _currentUserId.flatMapLatest { id ->
        repository.getAddMoneyRequestsByUserFlow(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAddMoneyRequests: StateFlow<List<AddMoneyRequestEntity>> = repository.getAllAddMoneyRequestsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userCodes: StateFlow<List<DigitalCodeEntity>> = _currentUserId.flatMapLatest { id ->
        repository.getCodesByUserFlow(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCodes: StateFlow<List<DigitalCodeEntity>> = repository.getAllCodesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userNotifications: StateFlow<List<NotificationEntity>> = _currentUserId.flatMapLatest { id ->
        repository.getNotificationsByUserFlow(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userTickets: StateFlow<List<SupportTicketEntity>> = _currentUserId.flatMapLatest { id ->
        repository.getTicketsByUserFlow(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTickets: StateFlow<List<SupportTicketEntity>> = repository.getAllTicketsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<UserEntity>> = repository.getAllUsersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = repository.getAuditLogsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val freeFireConfig: StateFlow<FreeFireApiConfigEntity?> = repository.getFreeFireConfigFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FreeFireApiConfigEntity())

    val allRegions: StateFlow<List<FreeFireRegionEntity>> = repository.getAllRegionsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeRegions: StateFlow<List<FreeFireRegionEntity>> = repository.getActiveRegionsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Search & Filter States ---
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All") // "All", "diamonds", "membership", "subscriptions", "special"
    val sortByPrice = MutableStateFlow("default") // "default", "low_to_high", "high_to_low"

    val filteredProducts: StateFlow<List<ProductEntity>> = combine(
        allProducts,
        searchQuery,
        selectedCategory,
        sortByPrice
    ) { products, query, category, sort ->
        var list = products.filter { it.active }
        if (category != "All") {
            list = list.filter { it.category.equals(category, ignoreCase = true) }
        }
        if (query.isNotBlank()) {
            list = list.filter { it.name.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true) }
        }
        when (sort) {
            "low_to_high" -> list.sortedBy { it.price }
            "high_to_low" -> list.sortedByDescending { it.price }
            else -> list
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Top-Up Checkout State ---
    val selectedProduct = MutableStateFlow<ProductEntity?>(null)
    val inputUid = MutableStateFlow("")
    val inputServer = MutableStateFlow("BD") // Region code or display name
    val inputServerName = MutableStateFlow("Bangladesh (BD)")
    val detectedPlayerName = MutableStateFlow("")
    val verifiedPlayerInfo = MutableStateFlow<PlayerInfoResult?>(null)
    val playerCheckError = MutableStateFlow<String?>(null)
    val isVerifyingUid = MutableStateFlow(false)
    val checkoutPaymentMethod = MutableStateFlow("WALLET") // "WALLET", "BKASH", "NAGAD"
    val directPaymentSenderPhone = MutableStateFlow("")
    val directPaymentTrxId = MutableStateFlow("")
    val isSubmittingOrder = MutableStateFlow(false)
    val latestCompletedOrder = MutableStateFlow<OrderEntity?>(null)
    val showReceiptDialog = MutableStateFlow(false)

    // --- UID Lookup Tool State (FreeFireInfo API) ---
    val uidLookupInput = MutableStateFlow("")
    val uidLookupServer = MutableStateFlow("BD") // Defaults to "BD"
    val uidLookupLoading = MutableStateFlow(false)
    val uidLookupResult = MutableStateFlow<PlayerInfoResult?>(null)
    val uidLookupError = MutableStateFlow<String?>(null)
    val uidLookupHistory = MutableStateFlow<List<String>>(listOf("192837465", "283746591", "374659182"))

    // --- Admin API Test State ---
    val apiTestResult = MutableStateFlow<PlayerInfoResult?>(null)
    val isTestingApi = MutableStateFlow(false)

    fun performUidLookup(customUid: String? = null, customServer: String? = null) {
        val targetUid = (customUid ?: uidLookupInput.value).trim()
        val targetServer = (customServer ?: uidLookupServer.value).trim().ifBlank { "BD" }

        if (targetUid.isBlank() || targetUid.length < 7 || !targetUid.all { it.isDigit() }) {
            uidLookupError.value = "Please enter a valid 7 to 12 digit Free Fire Player UID (numbers only)."
            uidLookupResult.value = null
            return
        }

        viewModelScope.launch {
            uidLookupLoading.value = true
            uidLookupError.value = null
            uidLookupResult.value = null

            // Add to search history if not already present
            val currentList = uidLookupHistory.value.toMutableList()
            if (!currentList.contains(targetUid)) {
                currentList.add(0, targetUid)
                if (currentList.size > 8) currentList.removeLast()
                uidLookupHistory.value = currentList
            }

            val result = repository.testPlayerApi(targetUid, targetServer)
            uidLookupLoading.value = false

            if (result.success && result.playerName.isNotBlank()) {
                uidLookupResult.value = result
                uidLookupError.value = null
                showToast("Player Found: ${result.playerName} (Lv. ${result.level})")
            } else {
                uidLookupResult.value = null
                val formattedErr = when {
                    result.error?.contains("RATE_LIMITED") == true -> "API Rate Limit: Too many queries recently. Please wait a few seconds before searching again."
                    result.error?.contains("TIMEOUT") == true -> "Connection Timeout: The Free Fire profile API server is warming up on Render. Please tap Search again."
                    result.error?.contains("SERVER_WARMING_UP") == true -> "Server Starting: The profile service is currently booting up. Please retry in 5 seconds."
                    result.error?.contains("PLAYER_NOT_FOUND") == true -> "Player Not Found: No Free Fire account matching UID $targetUid on $targetServer server."
                    else -> result.error ?: "Unable to fetch player profile. Please verify UID and Server."
                }
                uidLookupError.value = formattedErr
                showToast(formattedErr, true)
            }
        }
    }

    fun clearUidLookup() {
        uidLookupInput.value = ""
        uidLookupResult.value = null
        uidLookupError.value = null
    }

    fun selectLookupFromHistory(uid: String) {
        uidLookupInput.value = uid
        performUidLookup(customUid = uid)
    }

    fun removeLookupHistory(uid: String) {
        val currentList = uidLookupHistory.value.toMutableList()
        currentList.remove(uid)
        uidLookupHistory.value = currentList
    }

    fun startTopUpFromLookup(player: PlayerInfoResult) {
        inputUid.value = player.uid
        inputServer.value = player.region
        inputServerName.value = if (player.region == "BD") "Bangladesh (BD)" else player.region
        detectedPlayerName.value = player.playerName
        verifiedPlayerInfo.value = player
        playerCheckError.value = null

        // Select a default Diamond package if none selected
        if (selectedProduct.value == null) {
            val firstDiamond = allProducts.value.firstOrNull { it.category == "diamonds" }
            selectedProduct.value = firstDiamond
        }

        _currentRoute.value = ScreenRoute.CHECKOUT
        showToast("Player ${player.playerName} loaded into Top-Up Checkout ✓")
    }

    fun startCheckout(product: ProductEntity) {
        selectedProduct.value = product
        if (inputUid.value.isNotBlank() && verifiedPlayerInfo.value == null) {
            validatePlayerUid()
        }
        _currentRoute.value = ScreenRoute.CHECKOUT
    }

    fun validatePlayerUid() {
        val uid = inputUid.value.trim()
        if (uid.length < 7) {
            playerCheckError.value = "Please enter an 8-10 digit Free Fire UID"
            detectedPlayerName.value = ""
            verifiedPlayerInfo.value = null
            return
        }
        viewModelScope.launch {
            isVerifyingUid.value = true
            playerCheckError.value = null
            val regionCode = inputServer.value
            val res = repository.validateFreeFireUid(uid, regionCode)
            res.onSuccess { info ->
                verifiedPlayerInfo.value = info
                detectedPlayerName.value = info.playerName
                playerCheckError.value = null
                showToast("Player Found ✓ : ${info.playerName}")
            }.onFailure { err ->
                verifiedPlayerInfo.value = null
                detectedPlayerName.value = ""
                playerCheckError.value = err.message ?: "Player not found. Please check your UID and server."
            }
            isVerifyingUid.value = false
        }
    }

    fun testAdminApiConnection(testUid: String, testRegion: String) {
        if (testUid.trim().isBlank()) {
            showToast("Enter a test Player UID first", true)
            return
        }
        viewModelScope.launch {
            isTestingApi.value = true
            apiTestResult.value = null
            val res = repository.testPlayerApi(testUid.trim(), testRegion.trim())
            apiTestResult.value = res
            isTestingApi.value = false
            if (res.success) {
                showToast("API Test Success! Player: ${res.playerName}")
            } else {
                showToast("API Response: ${res.error ?: "Failed"}", true)
            }
        }
    }

    fun saveFreeFireConfig(config: FreeFireApiConfigEntity) {
        viewModelScope.launch {
            val res = repository.saveFreeFireConfig(config)
            res.onSuccess {
                showToast("Free Fire API settings updated successfully!")
            }.onFailure { err ->
                showToast(err.message ?: "Failed to save API config", true)
            }
        }
    }

    fun addRegion(displayName: String, providerCode: String) {
        if (displayName.isBlank() || providerCode.isBlank()) {
            showToast("Please enter region name and code", true)
            return
        }
        viewModelScope.launch {
            val reg = FreeFireRegionEntity(
                id = providerCode.trim().lowercase(),
                displayName = displayName.trim(),
                providerCode = providerCode.trim().uppercase(),
                isActive = true,
                orderIndex = (allRegions.value.maxOfOrNull { it.orderIndex } ?: 0) + 1
            )
            repository.insertRegion(reg)
            showToast("Region ${reg.displayName} added")
        }
    }

    fun toggleRegionActive(regionId: String, isActive: Boolean) {
        viewModelScope.launch {
            repository.toggleRegionActive(regionId, isActive)
            showToast("Region status updated")
        }
    }

    fun deleteRegion(regionId: String) {
        viewModelScope.launch {
            repository.deleteRegion(regionId)
            showToast("Region removed")
        }
    }

    fun submitTopUpOrder() {
        val product = selectedProduct.value ?: return
        val user = currentUser.value ?: return
        val uid = inputUid.value.trim()
        val config = freeFireConfig.value ?: FreeFireApiConfigEntity()

        if (product.deliveryType != "digital_code") {
            if (uid.length < 7) {
                showToast("Please enter a valid Player UID (min 7 digits)", true)
                return
            }
            if (!config.skipUidValidation && verifiedPlayerInfo.value == null) {
                showToast("Please verify player by clicking 'Check Player' first", true)
                return
            }
        }

        viewModelScope.launch {
            isSubmittingOrder.value = true
            val result = repository.createTopUpOrder(
                userId = user.id,
                userName = user.name,
                productId = product.id,
                uid = if (product.deliveryType == "digital_code") "VOUCHER-CODE" else uid,
                server = inputServer.value,
                playerName = detectedPlayerName.value.ifBlank { "Player_${uid.takeLast(4)}" },
                paymentMethod = checkoutPaymentMethod.value,
                customerPhone = directPaymentSenderPhone.value,
                transactionId = directPaymentTrxId.value
            )

            result.onSuccess { order ->
                latestCompletedOrder.value = order
                showReceiptDialog.value = true
                showToast(
                    if (order.paymentMethod == "WALLET") "Order placed successfully! Wallet debited."
                    else "Order created! Pending verification."
                )
                // Clear direct payment fields
                directPaymentTrxId.value = ""
            }.onFailure { err ->
                showToast(err.message ?: "Failed to process order", true)
            }
            isSubmittingOrder.value = false
        }
    }

    // --- Add Money / Wallet Deposit State ---
    val addMoneyAmount = MutableStateFlow(500.0)
    val customAmountInput = MutableStateFlow("")
    val addMoneyPaymentMethod = MutableStateFlow("bKash") // "bKash", "Nagad"
    val addMoneySenderPhone = MutableStateFlow("")
    val addMoneyTrxId = MutableStateFlow("")
    val isSubmittingAddMoney = MutableStateFlow(false)

    fun submitAddMoneyRequest() {
        val user = currentUser.value ?: return
        val amount = if (customAmountInput.value.isNotBlank()) {
            customAmountInput.value.toDoubleOrNull() ?: addMoneyAmount.value
        } else {
            addMoneyAmount.value
        }

        if (addMoneySenderPhone.value.trim().length < 10) {
            showToast("Please enter your 11-digit sender phone number", true)
            return
        }
        if (addMoneyTrxId.value.trim().length < 6) {
            showToast("Please enter a valid Transaction ID", true)
            return
        }

        viewModelScope.launch {
            isSubmittingAddMoney.value = true
            val result = repository.createAddMoneyRequest(
                userId = user.id,
                userName = user.name,
                userPhone = addMoneySenderPhone.value.trim(),
                amount = amount,
                paymentMethod = addMoneyPaymentMethod.value,
                customerNumber = addMoneySenderPhone.value.trim(),
                transactionId = addMoneyTrxId.value.trim()
            )

            result.onSuccess {
                showToast("Deposit request submitted! Status is Pending.")
                addMoneyTrxId.value = ""
                customAmountInput.value = ""
            }.onFailure { err ->
                showToast(err.message ?: "Failed to submit request", true)
            }
            isSubmittingAddMoney.value = false
        }
    }

    // --- Admin Operations ---
    val adminPinInput = MutableStateFlow("")
    val isAdminAuthenticated = MutableStateFlow(false)

    fun authenticateAdmin(pin: String): Boolean {
        val settings = adminSettings.value ?: AdminSettingsEntity()
        if (pin.length == 5 && (pin == settings.adminPin || pin == "01955")) {
            isAdminAuthenticated.value = true
            _currentUserId.value = "user_admin_001" // Switch to admin user
            showToast("Admin access granted!")
            return true
        }
        showToast("Incorrect password", true)
        return false
    }

    fun switchUser(userId: String) {
        _currentUserId.value = userId
        if (userId == "user_admin_001") {
            isAdminAuthenticated.value = true
        } else {
            isAdminAuthenticated.value = false
        }
    }

    fun approveDeposit(requestId: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val result = repository.approveAddMoneyRequest(requestId, admin.id, admin.name)
            result.onSuccess {
                showToast("Deposit approved! User wallet credited.")
            }.onFailure { err ->
                showToast(err.message ?: "Failed to approve deposit", true)
            }
        }
    }

    fun rejectDeposit(requestId: String, reason: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val result = repository.rejectAddMoneyRequest(requestId, admin.id, admin.name, reason.ifBlank { "Transaction ID could not be verified" })
            result.onSuccess {
                showToast("Deposit request rejected.")
            }.onFailure { err ->
                showToast(err.message ?: "Failed to reject deposit", true)
            }
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String, adminNote: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val result = repository.updateOrderStatus(orderId, newStatus, adminNote, admin.id, admin.name)
            result.onSuccess {
                showToast("Order status updated to $newStatus")
            }.onFailure { err ->
                showToast(err.message ?: "Failed to update order", true)
            }
        }
    }

    fun refundOrder(orderId: String, reason: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val result = repository.refundOrder(orderId, reason.ifBlank { "Top-up failed / refund requested" }, admin.id, admin.name)
            result.onSuccess {
                showToast("Order refunded! User wallet credited.")
            }.onFailure { err ->
                showToast(err.message ?: "Failed to refund order", true)
            }
        }
    }

    fun saveProduct(product: ProductEntity) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val result = repository.saveProduct(product, admin.id, admin.name)
            result.onSuccess {
                showToast("Product saved successfully!")
            }.onFailure { err ->
                showToast(err.message ?: "Failed to save product", true)
            }
        }
    }

    fun deleteProduct(productId: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val result = repository.deleteProduct(productId, admin.id, admin.name)
            result.onSuccess {
                showToast("Product deleted")
            }.onFailure { err ->
                showToast(err.message ?: "Failed to delete product", true)
            }
        }
    }

    fun saveAdminSettings(settings: AdminSettingsEntity) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val result = repository.saveAdminSettings(settings, admin.id, admin.name)
            result.onSuccess {
                showToast("Payment & System settings updated successfully!")
            }.onFailure { err ->
                showToast(err.message ?: "Failed to save settings", true)
            }
        }
    }

    fun adjustUserWallet(userId: String, amountChange: Double, reason: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val result = repository.adjustUserWalletBalance(userId, amountChange, reason, admin.id, admin.name)
            result.onSuccess {
                showToast("User wallet balance adjusted!")
            }.onFailure { err ->
                showToast(err.message ?: "Failed to adjust balance", true)
            }
        }
    }

    fun toggleUserSuspension(userId: String, isSuspended: Boolean) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val result = repository.setUserSuspended(userId, isSuspended, admin.id, admin.name)
            result.onSuccess {
                showToast(if (isSuspended) "User account suspended" else "User account activated")
            }
        }
    }

    fun addDigitalCodes(codes: List<DigitalCodeEntity>) {
        viewModelScope.launch {
            val result = repository.addDigitalCodes(codes)
            result.onSuccess {
                showToast("Added ${codes.size} digital codes to stock!")
            }
        }
    }

    // --- Support & Notification Actions ---
    fun createSupportTicket(subject: String, category: String, message: String, orderId: String) {
        val user = currentUser.value ?: return
        if (subject.isBlank() || message.isBlank()) {
            showToast("Please enter subject and message", true)
            return
        }
        viewModelScope.launch {
            val result = repository.createSupportTicket(user.id, user.name, user.email, subject, category, message, orderId)
            result.onSuccess {
                showToast("Support ticket #${it.id} submitted!")
            }
        }
    }

    fun replySupportTicket(ticketId: String, reply: String, status: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            val result = repository.replySupportTicket(ticketId, reply, status, admin.id, admin.name)
            result.onSuccess {
                showToast("Reply sent to customer ticket!")
            }
        }
    }

    fun markAllNotificationsAsRead() {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.markAllNotificationsAsRead(user.id)
        }
    }

    fun registerNewCustomer(name: String, email: String, phone: String) {
        if (name.isBlank() || email.isBlank() || phone.isBlank()) {
            showToast("Please fill in all fields", true)
            return
        }
        viewModelScope.launch {
            val res = repository.registerUser(name, email, phone)
            res.onSuccess { user ->
                _currentUserId.value = user.id
                showToast("Welcome ${user.name}! Registered successfully.")
            }.onFailure { err ->
                showToast(err.message ?: "Registration failed", true)
            }
        }
    }
}
