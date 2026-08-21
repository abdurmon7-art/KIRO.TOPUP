package com.example.data.repository

import com.example.data.api.FreeFirePlayerService
import com.example.data.api.FreeFireTopUpService
import com.example.data.api.PlayerInfoResult
import com.example.data.api.TopUpResult
import com.example.data.local.TopUpDao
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
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class TopUpRepository(private val dao: TopUpDao) {

    val playerService = FreeFirePlayerService(dao)
    val topUpService = FreeFireTopUpService(dao)

    // --- Flows ---
    fun getUserFlow(userId: String): Flow<UserEntity?> = dao.getUserByIdFlow(userId)
    fun getAllUsersFlow(): Flow<List<UserEntity>> = dao.getAllUsersFlow()
    fun getActiveProductsFlow(): Flow<List<ProductEntity>> = dao.getActiveProductsFlow()
    fun getAllProductsFlow(): Flow<List<ProductEntity>> = dao.getAllProductsFlow()
    fun getOrdersByUserFlow(userId: String): Flow<List<OrderEntity>> = dao.getOrdersByUserIdFlow(userId)
    fun getAllOrdersFlow(): Flow<List<OrderEntity>> = dao.getAllOrdersFlow()
    fun getWalletTransactionsFlow(userId: String): Flow<List<WalletTransactionEntity>> = dao.getWalletTransactionsFlow(userId)
    fun getAllWalletTransactionsFlow(): Flow<List<WalletTransactionEntity>> = dao.getAllWalletTransactionsFlow()
    fun getAddMoneyRequestsByUserFlow(userId: String): Flow<List<AddMoneyRequestEntity>> = dao.getAddMoneyRequestsByUserFlow(userId)
    fun getAllAddMoneyRequestsFlow(): Flow<List<AddMoneyRequestEntity>> = dao.getAllAddMoneyRequestsFlow()
    fun getCodesByUserFlow(userId: String): Flow<List<DigitalCodeEntity>> = dao.getCodesByUserFlow(userId)
    fun getAllCodesFlow(): Flow<List<DigitalCodeEntity>> = dao.getAllCodesFlow()
    fun getTicketsByUserFlow(userId: String): Flow<List<SupportTicketEntity>> = dao.getTicketsByUserFlow(userId)
    fun getAllTicketsFlow(): Flow<List<SupportTicketEntity>> = dao.getAllTicketsFlow()
    fun getNotificationsByUserFlow(userId: String): Flow<List<NotificationEntity>> = dao.getNotificationsByUserFlow(userId)
    fun getAdminSettingsFlow(): Flow<AdminSettingsEntity?> = dao.getAdminSettingsFlow()
    fun getAuditLogsFlow(): Flow<List<AuditLogEntity>> = dao.getAuditLogsFlow()
    fun getFreeFireConfigFlow(): Flow<FreeFireApiConfigEntity?> = dao.getFreeFireConfigFlow()
    fun getAllRegionsFlow(): Flow<List<FreeFireRegionEntity>> = dao.getAllRegionsFlow()
    fun getActiveRegionsFlow(): Flow<List<FreeFireRegionEntity>> = dao.getActiveRegionsFlow()

    // --- Authentication & User Operations ---
    suspend fun getUserById(userId: String): UserEntity? = dao.getUserById(userId)
    suspend fun getUserByEmail(email: String): UserEntity? = dao.getUserByEmail(email)

    suspend fun registerUser(name: String, email: String, phone: String): Result<UserEntity> {
        val existing = dao.getUserByEmail(email.trim().lowercase())
        if (existing != null) {
            return Result.failure(Exception("Email already registered!"))
        }
        val newUser = UserEntity(
            id = "user_" + UUID.randomUUID().toString().take(8),
            name = name.trim(),
            email = email.trim().lowercase(),
            phone = phone.trim(),
            role = "customer",
            walletBalance = 0.0
        )
        dao.insertUser(newUser)
        dao.insertNotification(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = newUser.id,
                title = "Welcome to KIRO.TOPUP!",
                message = "Your account has been created successfully. Add money via bKash/Nagad to start instant top-ups."
            )
        )
        return Result.success(newUser)
    }

    suspend fun updateUserProfile(user: UserEntity): Result<Unit> {
        dao.updateUser(user)
        return Result.success(Unit)
    }

    suspend fun setUserSuspended(userId: String, isSuspended: Boolean, adminId: String, adminName: String): Result<Unit> {
        dao.setUserSuspended(userId, isSuspended)
        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                adminId = adminId,
                adminName = adminName,
                action = if (isSuspended) "SUSPEND_USER" else "ACTIVATE_USER",
                targetType = "USER",
                targetId = userId,
                details = "User status changed to ${if (isSuspended) "Suspended" else "Active"}"
            )
        )
        return Result.success(Unit)
    }

    suspend fun adjustUserWalletBalance(
        userId: String,
        amountChange: Double,
        reason: String,
        adminId: String,
        adminName: String
    ): Result<Unit> {
        val user = dao.getUserById(userId) ?: return Result.failure(Exception("User not found"))
        val newBalance = (user.walletBalance + amountChange).coerceAtLeast(0.0)
        dao.updateUserWalletBalance(userId, newBalance)

        dao.insertWalletTransaction(
            WalletTransactionEntity(
                id = "tx_" + UUID.randomUUID().toString().take(8),
                userId = userId,
                type = "Admin Adjustment",
                amount = amountChange,
                paymentMethod = "Admin Manual",
                transactionId = "MANUAL-${System.currentTimeMillis() % 100000}",
                status = "Completed",
                description = reason
            )
        )

        dao.insertNotification(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                title = "Wallet Balance Adjusted",
                message = "Admin adjusted your wallet balance by ${if (amountChange >= 0) "+৳$amountChange" else "-৳${-amountChange}"}. Reason: $reason"
            )
        )

        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                adminId = adminId,
                adminName = adminName,
                action = "ADJUST_WALLET",
                targetType = "USER",
                targetId = userId,
                details = "Adjusted wallet balance by $amountChange (New balance: ৳$newBalance). Reason: $reason"
            )
        )

        return Result.success(Unit)
    }

    // --- Free Fire API Config & Regions ---
    suspend fun getFreeFireConfig(): FreeFireApiConfigEntity {
        return dao.getFreeFireConfig() ?: FreeFireApiConfigEntity().also { dao.saveFreeFireConfig(it) }
    }

    suspend fun saveFreeFireConfig(config: FreeFireApiConfigEntity): Result<Unit> {
        dao.saveFreeFireConfig(config.copy(updatedAt = System.currentTimeMillis()))
        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                adminId = "admin_sopon_001",
                adminName = "Sopon Admin",
                action = "UPDATE_FREE_FIRE_API_CONFIG",
                targetType = "API_CONFIG",
                targetId = "1",
                details = "Updated Free Fire API Provider: ${config.providerName}, Mock: ${config.isMockMode}, Enabled: ${config.apiEnabled}, SkipUID: ${config.skipUidValidation}"
            )
        )
        return Result.success(Unit)
    }

    suspend fun insertRegion(region: FreeFireRegionEntity): Result<Unit> {
        dao.insertRegion(region)
        return Result.success(Unit)
    }

    suspend fun toggleRegionActive(id: String, isActive: Boolean): Result<Unit> {
        dao.toggleRegionActive(id, isActive)
        return Result.success(Unit)
    }

    suspend fun deleteRegion(id: String): Result<Unit> {
        dao.deleteRegion(id)
        return Result.success(Unit)
    }

    // --- Free Fire UID / Player Info Validation ---
    suspend fun validateFreeFireUid(uid: String, region: String): Result<PlayerInfoResult> {
        val cleanUid = uid.trim()
        if (cleanUid.length < 7 || cleanUid.length > 12 || !cleanUid.all { it.isDigit() }) {
            return Result.failure(Exception("Please enter a valid 7-12 digit Free Fire Player UID"))
        }
        return playerService.validatePlayer(cleanUid, region)
    }

    suspend fun testPlayerApi(uid: String, region: String): PlayerInfoResult {
        return playerService.getPlayerInfo(uid, region)
    }

    // --- Order Checkout Flow ---
    suspend fun createTopUpOrder(
        userId: String,
        userName: String,
        productId: String,
        uid: String,
        server: String,
        playerName: String,
        paymentMethod: String, // "WALLET", "BKASH", "NAGAD"
        customerPhone: String,
        transactionId: String
    ): Result<OrderEntity> {
        val product = dao.getProductById(productId) ?: return Result.failure(Exception("Product unavailable or not found"))
        if (!product.active) {
            return Result.failure(Exception("This product is currently unavailable"))
        }

        val orderPrice = product.price // ALWAYS server-side price!
        val user = dao.getUserById(userId) ?: return Result.failure(Exception("User not found"))
        if (user.isSuspended) {
            return Result.failure(Exception("Account is suspended. Please contact support."))
        }

        val apiConfig = getFreeFireConfig()

        // Verify Player UID unless digital code product or skipUidValidation is enabled
        var verifiedPlayerName = playerName
        var isMockOrder = apiConfig.isMockMode

        if (product.deliveryType != "digital_code" && !apiConfig.skipUidValidation) {
            val playerValidation = playerService.validatePlayer(uid, server)
            if (playerValidation.isFailure) {
                return Result.failure(Exception(playerValidation.exceptionOrNull()?.message ?: "Player UID validation failed. Please check your UID and server."))
            }
            val validatedResult = playerValidation.getOrNull()
            if (validatedResult != null) {
                verifiedPlayerName = validatedResult.playerName
                isMockOrder = validatedResult.isMock
            }
        }

        val orderId = "ORD-" + (System.currentTimeMillis() % 10000000)

        if (paymentMethod == "WALLET") {
            // Check wallet balance
            if (user.walletBalance < orderPrice) {
                val needed = orderPrice - user.walletBalance
                return Result.failure(Exception("Insufficient Wallet Balance! Current: ৳${user.walletBalance}, Required: ৳$orderPrice. Please add ৳$needed."))
            }

            // Check digital code availability if code product
            var assignedCode = ""
            if (product.deliveryType == "digital_code") {
                val availableCode = dao.getAvailableCodeForProduct(productId)
                if (availableCode == null) {
                    return Result.failure(Exception("Out of stock for this digital code product. Please choose another."))
                }
                assignedCode = availableCode.code
                dao.updateDigitalCode(
                    availableCode.copy(
                        assignedUserId = userId,
                        assignedOrderId = orderId,
                        status = "Used"
                    )
                )
            }

            // Deduct balance atomically
            val newBalance = user.walletBalance - orderPrice
            dao.updateUserWalletBalance(userId, newBalance)

            // Create wallet debit record
            dao.insertWalletTransaction(
                WalletTransactionEntity(
                    id = "tx_" + UUID.randomUUID().toString().take(8),
                    userId = userId,
                    type = "Top-Up Purchase",
                    amount = -orderPrice,
                    paymentMethod = "Wallet Balance",
                    transactionId = "WALLET-ORD-$orderId",
                    status = "Completed",
                    referenceId = orderId,
                    description = "Purchase of ${product.name} for UID: $uid ($verifiedPlayerName)"
                )
            )

            // Execute Top-Up through Provider API if direct diamond delivery
            var providerOrderId = ""
            var providerStatus = if (product.deliveryType == "digital_code") "Completed" else "Processing"
            var finalOrderStatus = if (product.deliveryType == "digital_code") "Completed" else "Processing"

            if (product.deliveryType != "digital_code") {
                val topUpResult = topUpService.createTopUp(uid, server, productId, orderId, orderPrice)
                providerOrderId = topUpResult.providerOrderId
                providerStatus = topUpResult.status
                isMockOrder = topUpResult.isMock
                if (topUpResult.status == "Completed") {
                    finalOrderStatus = "Completed"
                }
            }

            // Create Order
            val order = OrderEntity(
                id = orderId,
                userId = userId,
                userName = userName,
                productId = productId,
                productName = product.name,
                uid = uid,
                server = server,
                playerName = verifiedPlayerName,
                amount = orderPrice,
                paymentMethod = "WALLET",
                transactionId = "WALLET-$orderId",
                customerPhone = customerPhone,
                status = finalOrderStatus,
                digitalCode = assignedCode,
                providerOrderId = providerOrderId,
                providerStatus = providerStatus,
                isMockOrder = isMockOrder,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            dao.insertOrder(order)

            // Create notification
            dao.insertNotification(
                NotificationEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    title = "Top-Up Order Successful!",
                    message = "Your order #$orderId for ${product.name} (Player: $verifiedPlayerName, UID: $uid) has been processed via Wallet (৳$orderPrice).",
                    type = "order",
                    linkRoute = "orders"
                )
            )

            return Result.success(order)

        } else {
            // bKash or Nagad Direct Payment
            val cleanTrxId = transactionId.trim().uppercase()
            if (cleanTrxId.isBlank() || cleanTrxId.length < 6) {
                return Result.failure(Exception("Please enter a valid Transaction ID"))
            }

            // Fraud Prevention: Check if transaction ID was already used
            val existingOrder = dao.getOrderByTransactionId(cleanTrxId)
            val existingDeposit = dao.getAddMoneyRequestByTransactionId(cleanTrxId)
            if (existingOrder != null || existingDeposit != null) {
                return Result.failure(Exception("This Transaction ID has already been submitted. Please check and enter a unique Transaction ID."))
            }

            val order = OrderEntity(
                id = orderId,
                userId = userId,
                userName = userName,
                productId = productId,
                productName = product.name,
                uid = uid,
                server = server,
                playerName = verifiedPlayerName,
                amount = orderPrice,
                paymentMethod = paymentMethod,
                transactionId = cleanTrxId,
                customerPhone = customerPhone,
                status = "Pending",
                isMockOrder = isMockOrder,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            dao.insertOrder(order)

            dao.insertNotification(
                NotificationEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    title = "Order Submitted (Pending Verification)",
                    message = "Your order #$orderId for ${product.name} (Player: $verifiedPlayerName) is pending payment verification for TrxID: $cleanTrxId.",
                    type = "order",
                    linkRoute = "orders"
                )
            )

            return Result.success(order)
        }
    }

    // --- Add Money Flow ---
    suspend fun createAddMoneyRequest(
        userId: String,
        userName: String,
        userPhone: String,
        amount: Double,
        paymentMethod: String,
        customerNumber: String,
        transactionId: String,
        screenshotUri: String = ""
    ): Result<AddMoneyRequestEntity> {
        val settings = dao.getAdminSettings() ?: AdminSettingsEntity()
        if (amount < settings.minAddMoney) {
            return Result.failure(Exception("Minimum Add Money amount is ৳${settings.minAddMoney}"))
        }
        if (amount > settings.maxAddMoney) {
            return Result.failure(Exception("Maximum Add Money amount is ৳${settings.maxAddMoney}"))
        }

        val cleanTrxId = transactionId.trim().uppercase()
        if (cleanTrxId.isBlank() || cleanTrxId.length < 6) {
            return Result.failure(Exception("Please enter a valid Transaction ID"))
        }

        // Fraud Prevention: Check duplicate TrxID
        val existingDeposit = dao.getAddMoneyRequestByTransactionId(cleanTrxId)
        val existingOrder = dao.getOrderByTransactionId(cleanTrxId)
        if (existingDeposit != null || existingOrder != null) {
            return Result.failure(Exception("This Transaction ID ($cleanTrxId) is already registered in our system."))
        }

        val merchantNum = if (paymentMethod.equals("Nagad", ignoreCase = true)) settings.nagadNumber else settings.bKashNumber

        val request = AddMoneyRequestEntity(
            id = "REQ-" + (System.currentTimeMillis() % 10000000),
            userId = userId,
            userName = userName,
            userPhone = userPhone,
            amount = amount,
            paymentMethod = paymentMethod,
            customerNumber = customerNumber.trim(),
            merchantNumber = merchantNum,
            transactionId = cleanTrxId,
            screenshotUri = screenshotUri,
            status = "Pending",
            createdAt = System.currentTimeMillis()
        )
        dao.insertAddMoneyRequest(request)

        dao.insertNotification(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                title = "Add Money Request Submitted",
                message = "Your deposit request for ৳$amount via $paymentMethod (TrxID: $cleanTrxId) is under review.",
                type = "wallet"
            )
        )

        return Result.success(request)
    }

    // --- Admin Add Money Approval Flow ---
    suspend fun approveAddMoneyRequest(
        requestId: String,
        adminId: String,
        adminName: String
    ): Result<Unit> {
        val request = dao.getAddMoneyRequestById(requestId) ?: return Result.failure(Exception("Deposit request not found"))
        if (request.status != "Pending") {
            return Result.failure(Exception("Request is already ${request.status} - duplicate approval prevented!"))
        }

        val user = dao.getUserById(request.userId) ?: return Result.failure(Exception("User not found"))

        // Atomically increase wallet balance
        val newBalance = user.walletBalance + request.amount
        dao.updateUserWalletBalance(user.id, newBalance)

        // Create wallet credit record
        dao.insertWalletTransaction(
            WalletTransactionEntity(
                id = "tx_" + UUID.randomUUID().toString().take(8),
                userId = user.id,
                type = "Add Money",
                amount = request.amount,
                paymentMethod = request.paymentMethod,
                transactionId = request.transactionId,
                status = "Approved",
                referenceId = request.id,
                description = "Deposit via ${request.paymentMethod} approved by Admin"
            )
        )

        // Mark request approved
        dao.updateAddMoneyRequest(
            request.copy(
                status = "Approved",
                processedAt = System.currentTimeMillis(),
                processedBy = adminName
            )
        )

        // Log Audit
        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                adminId = adminId,
                adminName = adminName,
                action = "APPROVE_DEPOSIT",
                targetType = "DEPOSIT",
                targetId = request.id,
                details = "Approved ৳${request.amount} for user ${user.name} (${user.email}) via ${request.paymentMethod}"
            )
        )

        // Notify user
        dao.insertNotification(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = user.id,
                title = "Add Money Approved! ৳${request.amount}",
                message = "Your deposit of ৳${request.amount} via ${request.paymentMethod} has been approved. Current Wallet Balance: ৳$newBalance.",
                type = "wallet"
            )
        )

        return Result.success(Unit)
    }

    suspend fun rejectAddMoneyRequest(
        requestId: String,
        adminId: String,
        adminName: String,
        rejectionReason: String
    ): Result<Unit> {
        val request = dao.getAddMoneyRequestById(requestId) ?: return Result.failure(Exception("Deposit request not found"))
        if (request.status != "Pending") {
            return Result.failure(Exception("Request is already ${request.status}"))
        }

        dao.updateAddMoneyRequest(
            request.copy(
                status = "Rejected",
                adminNote = rejectionReason,
                processedAt = System.currentTimeMillis(),
                processedBy = adminName
            )
        )

        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                adminId = adminId,
                adminName = adminName,
                action = "REJECT_DEPOSIT",
                targetType = "DEPOSIT",
                targetId = request.id,
                details = "Rejected deposit of ৳${request.amount} (TrxID: ${request.transactionId}). Reason: $rejectionReason"
            )
        )

        dao.insertNotification(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = request.userId,
                title = "Add Money Request Rejected",
                message = "Your deposit request for ৳${request.amount} was rejected. Reason: $rejectionReason",
                type = "wallet"
            )
        )

        return Result.success(Unit)
    }

    // --- Admin Order Management ---
    suspend fun updateOrderStatus(
        orderId: String,
        newStatus: String,
        adminNote: String,
        adminId: String,
        adminName: String
    ): Result<Unit> {
        val order = dao.getOrderById(orderId) ?: return Result.failure(Exception("Order not found"))
        dao.updateOrderStatus(orderId, newStatus, adminNote)

        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                adminId = adminId,
                adminName = adminName,
                action = "UPDATE_ORDER_STATUS",
                targetType = "ORDER",
                targetId = orderId,
                details = "Order #$orderId status changed from ${order.status} to $newStatus. Note: $adminNote"
            )
        )

        dao.insertNotification(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = order.userId,
                title = "Order Status: $newStatus",
                message = "Your order #$orderId (${order.productName}) status is now $newStatus.${if (adminNote.isNotBlank()) " Note: $adminNote" else ""}",
                type = "order",
                linkRoute = "orders"
            )
        )

        return Result.success(Unit)
    }

    // --- Refund Flow ---
    suspend fun refundOrder(
        orderId: String,
        refundReason: String,
        adminId: String,
        adminName: String
    ): Result<Unit> {
        val order = dao.getOrderById(orderId) ?: return Result.failure(Exception("Order not found"))
        if (order.isRefunded) {
            return Result.failure(Exception("This order has already been refunded!"))
        }

        val user = dao.getUserById(order.userId) ?: return Result.failure(Exception("User not found"))

        // Atomically refund wallet
        val newBalance = user.walletBalance + order.amount
        dao.updateUserWalletBalance(user.id, newBalance)

        // Insert Refund transaction
        dao.insertWalletTransaction(
            WalletTransactionEntity(
                id = "tx_" + UUID.randomUUID().toString().take(8),
                userId = user.id,
                type = "Refund",
                amount = order.amount,
                paymentMethod = "Wallet Refund",
                transactionId = "REFUND-ORD-$orderId",
                status = "Completed",
                referenceId = orderId,
                description = "Refund for order #$orderId. Reason: $refundReason"
            )
        )

        // Mark order refunded
        dao.updateOrder(
            order.copy(
                isRefunded = true,
                status = "Cancelled",
                adminNote = "Refunded: $refundReason",
                updatedAt = System.currentTimeMillis()
            )
        )

        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                adminId = adminId,
                adminName = adminName,
                action = "REFUND_ORDER",
                targetType = "ORDER",
                targetId = orderId,
                details = "Refunded ৳${order.amount} to user ${user.name} for order #$orderId. Reason: $refundReason"
            )
        )

        dao.insertNotification(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = user.id,
                title = "Order Refunded! ৳${order.amount}",
                message = "Order #$orderId has been refunded to your wallet balance. Reason: $refundReason",
                type = "wallet"
            )
        )

        return Result.success(Unit)
    }

    // --- Product & Digital Code Management ---
    suspend fun saveProduct(product: ProductEntity, adminId: String, adminName: String): Result<Unit> {
        dao.insertProduct(product)
        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                adminId = adminId,
                adminName = adminName,
                action = "SAVE_PRODUCT",
                targetType = "PRODUCT",
                targetId = product.id,
                details = "Product saved: ${product.name} (Price: ৳${product.price}, Active: ${product.active})"
            )
        )
        return Result.success(Unit)
    }

    suspend fun deleteProduct(productId: String, adminId: String, adminName: String): Result<Unit> {
        dao.deleteProduct(productId)
        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                adminId = adminId,
                adminName = adminName,
                action = "DELETE_PRODUCT",
                targetType = "PRODUCT",
                targetId = productId,
                details = "Deleted product $productId"
            )
        )
        return Result.success(Unit)
    }

    suspend fun addDigitalCodes(codes: List<DigitalCodeEntity>): Result<Unit> {
        dao.insertDigitalCodes(codes)
        return Result.success(Unit)
    }

    // --- Settings & Audit ---
    suspend fun saveAdminSettings(settings: AdminSettingsEntity, adminId: String, adminName: String): Result<Unit> {
        dao.saveAdminSettings(settings)
        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                adminId = adminId,
                adminName = adminName,
                action = "UPDATE_SETTINGS",
                targetType = "SETTINGS",
                targetId = "1",
                details = "Updated Payment & System Settings (bKash: ${settings.bKashNumber}, Nagad: ${settings.nagadNumber}, Maintenance: ${settings.maintenanceMode})"
            )
        )
        return Result.success(Unit)
    }

    suspend fun markAllNotificationsAsRead(userId: String) {
        dao.markAllNotificationsAsRead(userId)
    }

    // --- Support Tickets ---
    suspend fun createSupportTicket(
        userId: String,
        userName: String,
        userEmail: String,
        subject: String,
        category: String,
        message: String,
        orderId: String
    ): Result<SupportTicketEntity> {
        val ticket = SupportTicketEntity(
            id = "TCK-" + (System.currentTimeMillis() % 1000000),
            userId = userId,
            userName = userName,
            userEmail = userEmail,
            subject = subject.trim(),
            category = category,
            message = message.trim(),
            orderId = orderId.trim(),
            status = "Open"
        )
        dao.insertTicket(ticket)
        return Result.success(ticket)
    }

    suspend fun replySupportTicket(
        ticketId: String,
        adminReply: String,
        status: String,
        adminId: String,
        adminName: String
    ): Result<Unit> {
        val existing = dao.getTicketById(ticketId) ?: return Result.failure(Exception("Ticket not found"))
        dao.updateTicket(
            existing.copy(
                status = status,
                adminReply = adminReply,
                updatedAt = System.currentTimeMillis()
            )
        )
        dao.insertNotification(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = existing.userId,
                title = "Support Ticket Update: ${existing.subject}",
                message = "Admin replied to ticket #${existing.id}: $adminReply",
                type = "system"
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                adminId = adminId,
                adminName = adminName,
                action = "REPLY_SUPPORT_TICKET",
                targetType = "TICKET",
                targetId = ticketId,
                details = "Replied to ticket #$ticketId ($status): $adminReply"
            )
        )
        return Result.success(Unit)
    }
}
