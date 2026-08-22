package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val avatar: String = "",
    val role: String = "customer", // "customer" or "admin"
    val walletBalance: Double = 0.0,
    val isSuspended: Boolean = false,
    val twoFactorEnabled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // "diamonds", "membership", "subscriptions", "special"
    val price: Double,
    val originalPrice: Double = 0.0,
    val diamondCount: Int = 0,
    val bonusDiamonds: Int = 0,
    val description: String = "",
    val image: String = "",
    val active: Boolean = true,
    val stock: Int = 999,
    val deliveryType: String = "instant_uid", // "instant_uid", "digital_code"
    val badge: String = "", // "Hot", "Popular", "Promo", "Special"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val productId: String,
    val productName: String,
    val uid: String,
    val server: String = "Bangladesh (BD)",
    val playerName: String = "",
    val amount: Double,
    val paymentMethod: String, // "WALLET", "BKASH", "NAGAD"
    val transactionId: String = "",
    val customerPhone: String = "",
    val status: String = "Pending", // "Pending", "Processing", "Completed", "Failed", "Cancelled"
    val adminNote: String = "",
    val isRefunded: Boolean = false,
    val digitalCode: String = "",
    val providerOrderId: String = "",
    val providerStatus: String = "",
    val isMockOrder: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val type: String, // "Add Money", "Top-Up Purchase", "Refund", "Admin Adjustment"
    val amount: Double, // positive for credit, negative for debit
    val paymentMethod: String,
    val transactionId: String = "",
    val status: String = "Approved", // "Approved", "Pending", "Rejected", "Completed"
    val referenceId: String = "",
    val description: String = "",
    val balanceAfter: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "add_money_requests")
data class AddMoneyRequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val userPhone: String,
    val amount: Double,
    val paymentMethod: String, // "bKash", "Nagad"
    val customerNumber: String,
    val merchantNumber: String,
    val transactionId: String,
    val screenshotUri: String = "",
    val status: String = "Pending", // "Pending", "Approved", "Rejected"
    val adminNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val processedAt: Long? = null,
    val processedBy: String = ""
)

@Entity(tableName = "digital_codes")
data class DigitalCodeEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val productName: String,
    val code: String,
    val assignedUserId: String? = null,
    val assignedOrderId: String? = null,
    val status: String = "Unused", // "Unused", "Used", "Expired", "Disabled"
    val expiresAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val userEmail: String,
    val subject: String,
    val category: String, // "Order Issue", "Payment Problem", "Wallet Problem", "UID Top-Up", "Other"
    val message: String,
    val orderId: String = "",
    val status: String = "Open", // "Open", "In Progress", "Resolved", "Closed"
    val adminReply: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val message: String,
    val type: String = "system", // "order", "wallet", "system", "promo"
    val isRead: Boolean = false,
    val linkRoute: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_settings")
data class AdminSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val bKashNumber: String = "01768527329",
    val nagadNumber: String = "01768527329",
    val bKashEnabled: Boolean = true,
    val nagadEnabled: Boolean = true,
    val minAddMoney: Double = 50.0,
    val maxAddMoney: Double = 10000.0,
    val paymentInstructionBn: String = "এই নম্বরে Send Money করুন। Payment করার পর নিচে Transaction ID দিন।",
    val whatsappNumber: String = "+8801768527329",
    val telegramLink: String = "https://t.me/kirotopupbd",
    val youtubeLink: String = "https://youtube.com/@kirotopup",
    val supportHours: String = "10:00 AM – 12:00 AM (Daily)",
    val noticeBanner: String = "Welcome to KIRO.TOPUP! Instant 24/7 Free Fire BD Top-Up.",
    val maintenanceMode: Boolean = false,
    val registrationEnabled: Boolean = true,
    val walletSystemEnabled: Boolean = true,
    val ordersEnabled: Boolean = true,
    val isMockMode: Boolean = false,
    val adminPin: String = "01955",
    val websiteName: String = "KIRO.TOPUP",
    val currencySymbol: String = "৳",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val adminId: String,
    val adminName: String,
    val action: String,
    val targetType: String,
    val targetId: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "free_fire_api_config")
data class FreeFireApiConfigEntity(
    @PrimaryKey val id: Int = 1,
    val providerName: String = "FreeFireInfo API",
    val baseUrl: String = "https://freefireinfo-zy9l.onrender.com",
    val playerInfoEndpoint: String = "/api/v1/player-profile",
    val topUpEndpoint: String = "/api/v1/topup/create",
    val apiKey: String = "",
    val apiSecret: String = "",
    val defaultRegionCode: String = "BD",
    val requestTimeoutMs: Long = 18000L,
    val apiEnabled: Boolean = true,
    val isMockMode: Boolean = false,
    val skipUidValidation: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "free_fire_regions")
data class FreeFireRegionEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val providerCode: String,
    val isActive: Boolean = true,
    val orderIndex: Int = 0
)

