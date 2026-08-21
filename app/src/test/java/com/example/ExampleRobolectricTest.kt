package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.ProductEntity
import com.example.data.model.UserEntity
import com.example.data.repository.TopUpRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: TopUpRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TopUpRepository(database.topUpDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun read_string_app_name_from_context() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("KIRO.TOPUP", appName)
    }

    @Test
    fun test_wallet_deduction_and_order_creation() = runBlocking {
        val user = UserEntity(
            id = "user_test_1",
            name = "Rakib Hassan",
            email = "rakib@example.com",
            phone = "01712345678",
            walletBalance = 500.0
        )
        database.topUpDao().insertUser(user)

        val product = ProductEntity(
            id = "prod_test_115",
            name = "115 Diamonds",
            category = "diamonds",
            price = 85.0,
            diamondCount = 115
        )
        database.topUpDao().insertProduct(product)

        val result = repository.createTopUpOrder(
            userId = user.id,
            userName = user.name,
            productId = product.id,
            uid = "1234567890",
            server = "Bangladesh (BD)",
            playerName = "ProGamerBD",
            paymentMethod = "WALLET",
            customerPhone = user.phone,
            transactionId = ""
        )

        assertTrue(result.isSuccess)
        val order = result.getOrNull()
        assertNotNull(order)

        val updatedUser = repository.getUserById(user.id)
        assertEquals(415.0, updatedUser?.walletBalance ?: 0.0, 0.01)
    }

    @Test
    fun test_deposit_and_admin_approval() = runBlocking {
        val user = UserEntity(
            id = "user_test_2",
            name = "Tanvir Ahmed",
            email = "tanvir@example.com",
            phone = "01812345678",
            walletBalance = 50.0
        )
        database.topUpDao().insertUser(user)

        val reqResult = repository.createAddMoneyRequest(
            userId = user.id,
            userName = user.name,
            userPhone = user.phone,
            amount = 200.0,
            paymentMethod = "bKash",
            customerNumber = "01812345678",
            transactionId = "BK992837482"
        )

        assertTrue(reqResult.isSuccess)
        val reqId = reqResult.getOrNull()?.id ?: ""

        val approveResult = repository.approveAddMoneyRequest(
            requestId = reqId,
            adminId = "admin_super",
            adminName = "Super Admin"
        )

        assertTrue(approveResult.isSuccess)

        val updatedUser = repository.getUserById(user.id)
        assertEquals(250.0, updatedUser?.walletBalance ?: 0.0, 0.01)
    }
}
