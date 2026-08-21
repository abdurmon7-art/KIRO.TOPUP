package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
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

@Dao
interface TopUpDao {

    // --- Users ---
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun getUserByIdFlow(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET walletBalance = :newBalance WHERE id = :userId")
    suspend fun updateUserWalletBalance(userId: String, newBalance: Double)

    @Query("UPDATE users SET isSuspended = :isSuspended WHERE id = :userId")
    suspend fun setUserSuspended(userId: String, isSuspended: Boolean)

    // --- Products ---
    @Query("SELECT * FROM products ORDER BY price ASC")
    fun getAllProductsFlow(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE active = 1 ORDER BY price ASC")
    fun getActiveProductsFlow(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun getProductById(productId: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteProduct(productId: String)

    @Query("UPDATE products SET price = :price, originalPrice = :originalPrice WHERE id = :productId")
    suspend fun updateProductPrice(productId: String, price: Double, originalPrice: Double)

    @Query("UPDATE products SET active = :active WHERE id = :productId")
    suspend fun toggleProductActive(productId: String, active: Boolean)

    // --- Orders ---
    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY createdAt DESC")
    fun getOrdersByUserIdFlow(userId: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun getAllOrdersFlow(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: String): OrderEntity?

    @Query("SELECT * FROM orders WHERE transactionId = :trxId AND transactionId != '' LIMIT 1")
    suspend fun getOrderByTransactionId(trxId: String): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Update
    suspend fun updateOrder(order: OrderEntity)

    @Query("UPDATE orders SET status = :status, adminNote = :note, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: String, note: String, updatedAt: Long = System.currentTimeMillis())

    // --- Wallet Transactions ---
    @Query("SELECT * FROM wallet_transactions WHERE userId = :userId ORDER BY createdAt DESC")
    fun getWalletTransactionsFlow(userId: String): Flow<List<WalletTransactionEntity>>

    @Query("SELECT * FROM wallet_transactions ORDER BY createdAt DESC")
    fun getAllWalletTransactionsFlow(): Flow<List<WalletTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWalletTransaction(tx: WalletTransactionEntity)

    // --- Add Money Requests ---
    @Query("SELECT * FROM add_money_requests WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAddMoneyRequestsByUserFlow(userId: String): Flow<List<AddMoneyRequestEntity>>

    @Query("SELECT * FROM add_money_requests ORDER BY createdAt DESC")
    fun getAllAddMoneyRequestsFlow(): Flow<List<AddMoneyRequestEntity>>

    @Query("SELECT * FROM add_money_requests WHERE id = :requestId LIMIT 1")
    suspend fun getAddMoneyRequestById(requestId: String): AddMoneyRequestEntity?

    @Query("SELECT * FROM add_money_requests WHERE transactionId = :trxId LIMIT 1")
    suspend fun getAddMoneyRequestByTransactionId(trxId: String): AddMoneyRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddMoneyRequest(request: AddMoneyRequestEntity)

    @Update
    suspend fun updateAddMoneyRequest(request: AddMoneyRequestEntity)

    // --- Digital Codes ---
    @Query("SELECT * FROM digital_codes WHERE assignedUserId = :userId ORDER BY createdAt DESC")
    fun getCodesByUserFlow(userId: String): Flow<List<DigitalCodeEntity>>

    @Query("SELECT * FROM digital_codes ORDER BY createdAt DESC")
    fun getAllCodesFlow(): Flow<List<DigitalCodeEntity>>

    @Query("SELECT * FROM digital_codes WHERE productId = :productId AND status = 'Unused' LIMIT 1")
    suspend fun getAvailableCodeForProduct(productId: String): DigitalCodeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDigitalCodes(codes: List<DigitalCodeEntity>)

    @Update
    suspend fun updateDigitalCode(code: DigitalCodeEntity)

    @Query("SELECT COUNT(*) FROM digital_codes WHERE productId = :productId AND status = 'Unused'")
    fun getAvailableStockCountFlow(productId: String): Flow<Int>

    // --- Support Tickets ---
    @Query("SELECT * FROM support_tickets WHERE id = :ticketId LIMIT 1")
    suspend fun getTicketById(ticketId: String): SupportTicketEntity?

    @Query("SELECT * FROM support_tickets WHERE userId = :userId ORDER BY createdAt DESC")
    fun getTicketsByUserFlow(userId: String): Flow<List<SupportTicketEntity>>

    @Query("SELECT * FROM support_tickets ORDER BY createdAt DESC")
    fun getAllTicketsFlow(): Flow<List<SupportTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: SupportTicketEntity)

    @Update
    suspend fun updateTicket(ticket: SupportTicketEntity)

    // --- Notifications ---
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
    fun getNotificationsByUserFlow(userId: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllNotificationsAsRead(userId: String)

    @Query("DELETE FROM notifications WHERE id = :notificationId")
    suspend fun deleteNotification(notificationId: String)

    // --- Admin Settings ---
    @Query("SELECT * FROM admin_settings WHERE id = 1 LIMIT 1")
    fun getAdminSettingsFlow(): Flow<AdminSettingsEntity?>

    @Query("SELECT * FROM admin_settings WHERE id = 1 LIMIT 1")
    suspend fun getAdminSettings(): AdminSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAdminSettings(settings: AdminSettingsEntity)

    // --- Audit Logs ---
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 200")
    fun getAuditLogsFlow(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)

    // --- Free Fire API Config ---
    @Query("SELECT * FROM free_fire_api_config WHERE id = 1 LIMIT 1")
    fun getFreeFireConfigFlow(): Flow<FreeFireApiConfigEntity?>

    @Query("SELECT * FROM free_fire_api_config WHERE id = 1 LIMIT 1")
    suspend fun getFreeFireConfig(): FreeFireApiConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveFreeFireConfig(config: FreeFireApiConfigEntity)

    // --- Free Fire Regions ---
    @Query("SELECT * FROM free_fire_regions ORDER BY orderIndex ASC")
    fun getAllRegionsFlow(): Flow<List<FreeFireRegionEntity>>

    @Query("SELECT * FROM free_fire_regions WHERE isActive = 1 ORDER BY orderIndex ASC")
    fun getActiveRegionsFlow(): Flow<List<FreeFireRegionEntity>>

    @Query("SELECT * FROM free_fire_regions WHERE id = :id LIMIT 1")
    suspend fun getRegionById(id: String): FreeFireRegionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegion(region: FreeFireRegionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegions(regions: List<FreeFireRegionEntity>)

    @Update
    suspend fun updateRegion(region: FreeFireRegionEntity)

    @Query("DELETE FROM free_fire_regions WHERE id = :id")
    suspend fun deleteRegion(id: String)

    @Query("UPDATE free_fire_regions SET isActive = :isActive WHERE id = :id")
    suspend fun toggleRegionActive(id: String, isActive: Boolean)
}
