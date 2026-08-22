package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        ProductEntity::class,
        OrderEntity::class,
        WalletTransactionEntity::class,
        AddMoneyRequestEntity::class,
        DigitalCodeEntity::class,
        SupportTicketEntity::class,
        NotificationEntity::class,
        AdminSettingsEntity::class,
        AuditLogEntity::class,
        FreeFireApiConfigEntity::class,
        FreeFireRegionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun topUpDao(): TopUpDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kiro_topup.db"
                ).fallbackToDestructiveMigration()
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            getInstance(context).seedInitialData()
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }
    }

    suspend fun seedInitialData() {
        val dao = topUpDao()
        
        // Initial Admin Settings with Merchant bKash & Nagad number 01768527329
        dao.saveAdminSettings(
            AdminSettingsEntity(
                id = 1,
                bKashNumber = "01768527329",
                nagadNumber = "01768527329",
                bKashEnabled = true,
                nagadEnabled = true,
                minAddMoney = 50.0,
                maxAddMoney = 10000.0,
                paymentInstructionBn = "এই নম্বরে Send Money করুন। Payment করার পর নিচে Transaction ID দিন।",
                whatsappNumber = "+8801768527329",
                telegramLink = "https://t.me/kirotopupbd",
                youtubeLink = "https://youtube.com/@kirotopup",
                supportHours = "10:00 AM – 12:00 AM (Daily)",
                maintenanceMode = false,
                registrationEnabled = true,
                walletSystemEnabled = true,
                ordersEnabled = true,
                isMockMode = false,
                adminPin = "01955",
                websiteName = "KIRO.TOPUP",
                currencySymbol = "৳"
            )
        )

        // Seed Users: Admin and Demo Customer
        val adminUser = UserEntity(
            id = "user_admin_001",
            name = "KIRO Admin",
            email = "admin@kirotopup.bd",
            phone = "01768527329",
            role = "admin",
            walletBalance = 50000.0,
            twoFactorEnabled = true
        )
        val customerUser = UserEntity(
            id = "user_sopon_001",
            name = "Sopon Bhai",
            email = "soponbhai811@gmail.com",
            phone = "01712345678",
            role = "customer",
            walletBalance = 500.0
        )
        dao.insertUser(adminUser)
        dao.insertUser(customerUser)

        // Seed Products
        val products = listOf(
            // Free Fire Diamonds
            ProductEntity("ff_25_d", "25 Diamond", "diamonds", 20.0, 25.0, 25, 0, "Instant UID Top-Up for Free Fire", badge = "Starter"),
            ProductEntity("ff_50_d", "50 Diamond", "diamonds", 35.0, 45.0, 50, 0, "Instant UID Top-Up for Free Fire"),
            ProductEntity("ff_115_d", "115 Diamond", "diamonds", 79.0, 95.0, 115, 5, "Instant UID Top-Up with bonus", badge = "Popular"),
            ProductEntity("ff_240_d", "240 Diamond", "diamonds", 158.0, 190.0, 240, 10, "Instant UID Top-Up with bonus", badge = "Best Value"),
            ProductEntity("ff_355_d", "355 Diamond", "diamonds", 237.0, 280.0, 355, 15, "Instant UID Top-Up with bonus"),
            ProductEntity("ff_480_d", "480 Diamond", "diamonds", 316.0, 380.0, 480, 20, "Instant UID Top-Up"),
            ProductEntity("ff_505_d", "505 Diamond", "diamonds", 336.0, 400.0, 505, 25, "Instant UID Top-Up with bonus"),
            ProductEntity("ff_610_d", "610 Diamond", "diamonds", 400.0, 480.0, 610, 30, "Instant UID Top-Up"),
            ProductEntity("ff_850_d", "850 Diamond", "diamonds", 558.0, 670.0, 850, 40, "Instant UID Top-Up", badge = "Hot"),
            ProductEntity("ff_1090_d", "1090 Diamond", "diamonds", 716.0, 850.0, 1090, 50, "Instant UID Top-Up"),
            ProductEntity("ff_1240_d", "1240 Diamond", "diamonds", 800.0, 950.0, 1240, 60, "Instant UID Top-Up"),
            ProductEntity("ff_1720_d", "1720 Diamond", "diamonds", 1116.0, 1340.0, 1720, 80, "Instant UID Top-Up", badge = "Mega"),
            ProductEntity("ff_2180_d", "2180 Diamond", "diamonds", 1415.0, 1700.0, 2180, 100, "Instant UID Top-Up"),
            ProductEntity("ff_2530_d", "2530 Diamond", "diamonds", 1640.0, 1950.0, 2530, 120, "Instant UID Top-Up", badge = "VIP"),

            // Free Fire Memberships & Passes
            ProductEntity("ff_w_lite", "Weekly Lite", "membership", 45.0, 60.0, 0, 0, "Free Fire Weekly Lite Pass (7 days daily rewards)", badge = "Hot"),
            ProductEntity("ff_weekly", "Weekly Membership", "membership", 158.0, 190.0, 0, 0, "Free Fire Weekly Diamond Card (440 Diamonds total)", badge = "Popular"),
            ProductEntity("ff_monthly", "Monthly Membership", "membership", 790.0, 950.0, 0, 0, "Free Fire Monthly Diamond Card (2600 Diamonds total)", badge = "Best"),
            ProductEntity("ff_lvl_up", "Level Up Pass", "membership", 158.0, 200.0, 0, 0, "Free Fire Level Up Pass (802 Diamonds instant/level claims)", badge = "Special"),
            ProductEntity("ff_evo_access", "Evo Access", "membership", 350.0, 420.0, 0, 0, "Monthly Evo Gun Perk & Privilege Pass"),
            ProductEntity("ff_id_topup", "ID Top-Up Pack", "membership", 150.0, 180.0, 200, 0, "Custom Player Top-Up Pack"),

            // Special Offers
            ProductEntity("sp_mystery", "Mystery Shop Pass", "special", 120.0, 160.0, 150, 0, "Exclusive Mystery Shop discount bundle", badge = "Limited"),
            ProductEntity("sp_weekly_bundle", "Weekly Offer Bundle", "special", 199.0, 250.0, 280, 0, "Special diamond + voucher package", badge = "Promo"),
            ProductEntity("sp_premium_vip", "Premium Customer Pass", "special", 299.0, 399.0, 450, 0, "VIP priority top-up and cashbacks", badge = "VIP"),

            // Premium Subscriptions
            ProductEntity("sub_capcut", "CapCut Pro (1 Month)", "subscriptions", 199.0, 250.0, 0, 0, "CapCut Pro Video Editor 1 Month Shared / Private", deliveryType = "digital_code", badge = "Code"),
            ProductEntity("sub_yt", "YouTube Premium (1 Month)", "subscriptions", 180.0, 220.0, 0, 0, "Ad-free YouTube + YT Music 1 Month", deliveryType = "digital_code", badge = "Code"),
            ProductEntity("sub_netflix", "Netflix Ultra HD (1 Month)", "subscriptions", 350.0, 420.0, 0, 0, "Netflix 4K UHD 1 Month Shared Profile", deliveryType = "digital_code", badge = "Code"),
            ProductEntity("sub_crunchy", "Crunchyroll Mega Fan (1 Month)", "subscriptions", 160.0, 200.0, 0, 0, "Ad-Free Anime in 1080p", deliveryType = "digital_code", badge = "Code"),
            ProductEntity("sub_apple", "Apple TV+ (1 Month)", "subscriptions", 240.0, 300.0, 0, 0, "Apple Originals streaming subscription", deliveryType = "digital_code", badge = "Code"),
            ProductEntity("sub_chatgpt", "ChatGPT Plus (1 Month)", "subscriptions", 2400.0, 2800.0, 0, 0, "OpenAI ChatGPT Plus GPT-4o Access", deliveryType = "digital_code", badge = "Code")
        )
        dao.insertProducts(products)

        // Seed Sample Digital Codes for Subscriptions
        val codes = listOf(
            DigitalCodeEntity("code_001", "sub_capcut", "CapCut Pro (1 Month)", "CAPCUT-PRO-8892-BD3X", null, null, "Unused"),
            DigitalCodeEntity("code_002", "sub_capcut", "CapCut Pro (1 Month)", "CAPCUT-PRO-1144-KL99", null, null, "Unused"),
            DigitalCodeEntity("code_003", "sub_yt", "YouTube Premium (1 Month)", "YTPR-2026-BD91-MM22", null, null, "Unused"),
            DigitalCodeEntity("code_004", "sub_netflix", "Netflix Ultra HD (1 Month)", "NFLX-UHD-7712-PASS-44", null, null, "Unused")
        )
        dao.insertDigitalCodes(codes)

        // Seed Initial Wallet Transactions for Demo Customer
        val tx = WalletTransactionEntity(
            id = "tx_init_001",
            userId = "user_sopon_001",
            type = "Add Money",
            amount = 500.0,
            paymentMethod = "bKash",
            transactionId = "BKASH9827361",
            status = "Approved",
            description = "Initial Wallet Welcome Bonus"
        )
        dao.insertWalletTransaction(tx)

        // Seed Sample Notification
        val notif = NotificationEntity(
            id = "notif_001",
            userId = "user_sopon_001",
            title = "Welcome to KIRO.TOPUP!",
            message = "Your wallet has been credited with ৳500 welcome balance. Enjoy fast Free Fire top-ups!",
            type = "wallet",
            isRead = false
        )
        dao.insertNotification(notif)

        // Seed Initial Free Fire API Config
        dao.saveFreeFireConfig(
            FreeFireApiConfigEntity(
                id = 1,
                providerName = "FreeFireInfo API",
                baseUrl = "https://freefireinfo-zy9l.onrender.com",
                playerInfoEndpoint = "/api/v1/player-profile",
                topUpEndpoint = "/api/v1/topup/create",
                apiKey = "",
                apiSecret = "",
                defaultRegionCode = "BD",
                requestTimeoutMs = 18000L,
                apiEnabled = true,
                isMockMode = false,
                skipUidValidation = false
            )
        )

        // Seed Initial Free Fire Regions
        val initialRegions = listOf(
            FreeFireRegionEntity("bd", "Bangladesh", "BD", isActive = true, orderIndex = 0),
            FreeFireRegionEntity("sg", "Singapore", "SG", isActive = true, orderIndex = 1),
            FreeFireRegionEntity("ind", "India", "IND", isActive = true, orderIndex = 2),
            FreeFireRegionEntity("id", "Indonesia", "ID", isActive = true, orderIndex = 3),
            FreeFireRegionEntity("global", "Global", "GLOBAL", isActive = true, orderIndex = 4)
        )
        dao.insertRegions(initialRegions)
    }
}
