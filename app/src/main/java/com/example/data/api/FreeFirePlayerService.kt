package com.example.data.api

import com.example.data.local.TopUpDao
import com.example.data.model.FreeFireApiConfigEntity

class FreeFirePlayerService(private val dao: TopUpDao) {

    private val mockAdapter = MockFreeFireApiAdapter()
    private val httpAdapter = HttpFreeFireApiAdapter()

    suspend fun getPlayerInfo(uid: String, regionCode: String): PlayerInfoResult {
        val cleanUid = uid.trim()
        if (cleanUid.length < 7 || cleanUid.length > 12 || !cleanUid.all { it.isDigit() }) {
            return PlayerInfoResult(
                success = false,
                uid = cleanUid,
                region = regionCode,
                error = "INVALID_UID",
                rawStatus = "400 BAD_REQUEST"
            )
        }

        val config = dao.getFreeFireConfig() ?: FreeFireApiConfigEntity()

        if (!config.apiEnabled) {
            return PlayerInfoResult(
                success = false,
                uid = cleanUid,
                region = regionCode,
                provider = config.providerName,
                error = "API_DISABLED",
                rawStatus = "DISABLED"
            )
        }

        val adapter: FreeFireApiProviderAdapter = if (config.isMockMode || config.baseUrl.isBlank()) {
            mockAdapter
        } else {
            httpAdapter
        }

        return adapter.getPlayerInfo(cleanUid, regionCode, config)
    }

    suspend fun validatePlayer(uid: String, regionCode: String): Result<PlayerInfoResult> {
        val result = getPlayerInfo(uid, regionCode)
        return if (result.success && result.playerName.isNotBlank()) {
            Result.success(result)
        } else {
            val errMsg = when (result.error) {
                "INVALID_UID" -> "Please enter a valid 7-12 digit Free Fire UID."
                "PLAYER_NOT_FOUND" -> "Player not found. Please check your UID and server."
                "API_DISABLED" -> "Free Fire Player Check is currently offline."
                else -> result.error ?: "Player not found. Please check your UID and server."
            }
            Result.failure(Exception(errMsg))
        }
    }
}
