package com.example.data.api

import com.example.data.local.TopUpDao
import com.example.data.model.FreeFireApiConfigEntity

class FreeFirePlayerService(private val dao: TopUpDao) {

    private val mockAdapter = MockFreeFireApiAdapter()
    private val httpAdapter = HttpFreeFireApiAdapter()

    suspend fun getPlayerInfo(uid: String, regionCode: String, forceOnline: Boolean = false): PlayerInfoResult {
        val cleanUid = uid.trim()
        if (cleanUid.length < 7 || cleanUid.length > 12 || !cleanUid.all { it.isDigit() }) {
            return PlayerInfoResult(
                success = false,
                uid = cleanUid,
                region = regionCode,
                error = "INVALID_UID: Please enter a valid 7 to 12 digit Free Fire UID.",
                rawStatus = "400 BAD_REQUEST"
            )
        }

        val config = dao.getFreeFireConfig() ?: FreeFireApiConfigEntity(
            providerName = "FreeFireInfo API",
            baseUrl = "https://freefireinfo-zy9l.onrender.com",
            playerInfoEndpoint = "/api/v1/player-profile",
            isMockMode = false,
            apiEnabled = true
        )

        if (!config.apiEnabled && !forceOnline) {
            return PlayerInfoResult(
                success = false,
                uid = cleanUid,
                region = regionCode,
                provider = config.providerName,
                error = "API_DISABLED: Free Fire Player Profile verification service is currently disabled in Admin settings.",
                rawStatus = "DISABLED"
            )
        }

        val targetRegion = if (regionCode.isBlank()) config.defaultRegionCode else regionCode

        // If mock mode is strictly configured by admin
        if (config.isMockMode && !forceOnline) {
            return mockAdapter.getPlayerInfo(cleanUid, targetRegion, config)
        }

        // Call the online API adapter
        val onlineResult = httpAdapter.getPlayerInfo(cleanUid, targetRegion, config)

        // If HTTP failed because of network/connection error and admin allows simulation mode fallback
        if (!onlineResult.success && config.isMockMode) {
            val mockRes = mockAdapter.getPlayerInfo(cleanUid, targetRegion, config)
            if (mockRes.success) {
                return mockRes
            }
        }

        return onlineResult
    }

    suspend fun validatePlayer(uid: String, regionCode: String): Result<PlayerInfoResult> {
        val result = getPlayerInfo(uid, regionCode)
        return if (result.success && result.playerName.isNotBlank()) {
            Result.success(result)
        } else {
            val errMsg = when {
                result.error?.contains("INVALID_UID") == true -> "Please enter a valid 7-12 digit Free Fire UID."
                result.error?.contains("PLAYER_NOT_FOUND") == true -> "Player not found. Please check your UID and server."
                result.error?.contains("RATE_LIMITED") == true -> "API rate limit reached. Please wait a few seconds."
                result.error?.contains("SERVER_WARMING_UP") == true -> "Free Fire API server is waking up. Please retry in 5 seconds."
                result.error?.contains("TIMEOUT") == true -> "Request timed out. Please retry in a few seconds."
                result.error?.contains("API_DISABLED") == true -> "Free Fire Player Check is currently offline."
                else -> result.error ?: "Player not found. Please check your UID and server."
            }
            Result.failure(Exception(errMsg))
        }
    }
}
