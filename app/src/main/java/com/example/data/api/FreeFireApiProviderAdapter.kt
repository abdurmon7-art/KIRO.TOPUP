package com.example.data.api

import com.example.data.model.FreeFireApiConfigEntity

interface FreeFireApiProviderAdapter {
    suspend fun getPlayerInfo(
        uid: String,
        regionCode: String,
        config: FreeFireApiConfigEntity
    ): PlayerInfoResult

    suspend fun createTopUp(
        uid: String,
        regionCode: String,
        productId: String,
        internalOrderId: String,
        amount: Double,
        config: FreeFireApiConfigEntity
    ): TopUpResult

    suspend fun checkTopUpStatus(
        providerOrderId: String,
        config: FreeFireApiConfigEntity
    ): TopUpResult
}
