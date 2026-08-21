package com.example.data.api

import com.example.data.local.TopUpDao
import com.example.data.model.FreeFireApiConfigEntity

class FreeFireTopUpService(private val dao: TopUpDao) {

    private val mockAdapter = MockFreeFireApiAdapter()
    private val httpAdapter = HttpFreeFireApiAdapter()

    suspend fun createTopUp(
        uid: String,
        regionCode: String,
        productId: String,
        internalOrderId: String,
        amount: Double
    ): TopUpResult {
        val config = dao.getFreeFireConfig() ?: FreeFireApiConfigEntity()

        val adapter: FreeFireApiProviderAdapter = if (config.isMockMode || config.baseUrl.isBlank()) {
            mockAdapter
        } else {
            httpAdapter
        }

        return adapter.createTopUp(uid, regionCode, productId, internalOrderId, amount, config)
    }

    suspend fun checkTopUpStatus(providerOrderId: String): TopUpResult {
        val config = dao.getFreeFireConfig() ?: FreeFireApiConfigEntity()
        val adapter: FreeFireApiProviderAdapter = if (config.isMockMode || config.baseUrl.isBlank()) {
            mockAdapter
        } else {
            httpAdapter
        }
        return adapter.checkTopUpStatus(providerOrderId, config)
    }
}
