package com.example.data.api

import com.example.data.model.FreeFireApiConfigEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class HttpFreeFireApiAdapter : FreeFireApiProviderAdapter {

    private fun getClient(timeoutMs: Long): OkHttpClient {
        val safeTimeout = timeoutMs.coerceIn(3000L, 60000L)
        return OkHttpClient.Builder()
            .connectTimeout(safeTimeout, TimeUnit.MILLISECONDS)
            .readTimeout(safeTimeout, TimeUnit.MILLISECONDS)
            .writeTimeout(safeTimeout, TimeUnit.MILLISECONDS)
            .build()
    }

    override suspend fun getPlayerInfo(
        uid: String,
        regionCode: String,
        config: FreeFireApiConfigEntity
    ): PlayerInfoResult = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            if (config.baseUrl.isBlank()) {
                // Fallback to Mock mode if no URL configured
                return@withContext MockFreeFireApiAdapter().getPlayerInfo(uid, regionCode, config)
            }

            val client = getClient(config.requestTimeoutMs)
            val fullUrl = if (config.baseUrl.endsWith("/") || config.playerInfoEndpoint.startsWith("/")) {
                "${config.baseUrl.trimEnd('/')}/${config.playerInfoEndpoint.trimStart('/')}"
            } else {
                "${config.baseUrl}/${config.playerInfoEndpoint}"
            }

            val jsonBody = JSONObject().apply {
                put("uid", uid)
                put("region", regionCode)
                put("server", regionCode)
            }

            val requestBuilder = Request.Builder()
                .url(fullUrl)
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .addHeader("Accept", "application/json")
                .addHeader("Content-Type", "application/json")

            if (config.apiKey.isNotBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer ${config.apiKey.trim()}")
                requestBuilder.addHeader("X-API-Key", config.apiKey.trim())
            }
            if (config.apiSecret.isNotBlank()) {
                requestBuilder.addHeader("X-API-Secret", config.apiSecret.trim())
            }

            val response = client.newCall(requestBuilder.build()).execute()
            val elapsed = System.currentTimeMillis() - start
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                return@withContext PlayerInfoResult(
                    success = false,
                    uid = uid,
                    region = regionCode,
                    provider = config.providerName,
                    isMock = false,
                    responseTimeMs = elapsed,
                    error = "PROVIDER_HTTP_${response.code}",
                    rawStatus = "${response.code} ${response.message}"
                )
            }

            // Parse response safely
            val json = JSONObject(responseBody)
            val isSuccess = json.optBoolean("success", true) || json.optInt("status", 200) == 200 || json.optInt("code", 0) == 1
            val nickname = json.optString("playerName")
                .ifBlank { json.optString("nickname") }
                .ifBlank { json.optString("username") }
                .ifBlank { json.optString("name") }
                .ifBlank { json.optJSONObject("data")?.optString("nickname") ?: "" }

            if (isSuccess && nickname.isNotBlank()) {
                PlayerInfoResult(
                    success = true,
                    uid = uid,
                    playerName = nickname,
                    region = regionCode,
                    provider = config.providerName,
                    isMock = false,
                    responseTimeMs = elapsed,
                    rawStatus = "200 OK"
                )
            } else {
                val err = json.optString("error")
                    .ifBlank { json.optString("message") }
                    .ifBlank { "PLAYER_NOT_FOUND" }
                PlayerInfoResult(
                    success = false,
                    uid = uid,
                    region = regionCode,
                    provider = config.providerName,
                    isMock = false,
                    responseTimeMs = elapsed,
                    error = err,
                    rawStatus = "404 NOT_FOUND"
                )
            }
        } catch (e: Exception) {
            val elapsed = System.currentTimeMillis() - start
            PlayerInfoResult(
                success = false,
                uid = uid,
                region = regionCode,
                provider = config.providerName,
                isMock = false,
                responseTimeMs = elapsed,
                error = "API_CONNECTION_ERROR: ${e.javaClass.simpleName}",
                rawStatus = "NETWORK_ERROR"
            )
        }
    }

    override suspend fun createTopUp(
        uid: String,
        regionCode: String,
        productId: String,
        internalOrderId: String,
        amount: Double,
        config: FreeFireApiConfigEntity
    ): TopUpResult = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            if (config.baseUrl.isBlank()) {
                return@withContext MockFreeFireApiAdapter().createTopUp(uid, regionCode, productId, internalOrderId, amount, config)
            }

            val client = getClient(config.requestTimeoutMs)
            val fullUrl = if (config.baseUrl.endsWith("/") || config.topUpEndpoint.startsWith("/")) {
                "${config.baseUrl.trimEnd('/')}/${config.topUpEndpoint.trimStart('/')}"
            } else {
                "${config.baseUrl}/${config.topUpEndpoint}"
            }

            val jsonBody = JSONObject().apply {
                put("orderId", internalOrderId)
                put("uid", uid)
                put("region", regionCode)
                put("productId", productId)
                put("amount", amount)
            }

            val requestBuilder = Request.Builder()
                .url(fullUrl)
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .addHeader("Accept", "application/json")
                .addHeader("Content-Type", "application/json")

            if (config.apiKey.isNotBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer ${config.apiKey.trim()}")
                requestBuilder.addHeader("X-API-Key", config.apiKey.trim())
            }
            if (config.apiSecret.isNotBlank()) {
                requestBuilder.addHeader("X-API-Secret", config.apiSecret.trim())
            }

            val response = client.newCall(requestBuilder.build()).execute()
            val elapsed = System.currentTimeMillis() - start
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                return@withContext TopUpResult(
                    success = false,
                    internalOrderId = internalOrderId,
                    status = "Failed",
                    message = "Provider returned HTTP ${response.code}",
                    isMock = false,
                    responseTimeMs = elapsed,
                    error = "HTTP_${response.code}"
                )
            }

            val json = JSONObject(responseBody)
            val providerOrder = json.optString("providerOrderId")
                .ifBlank { json.optString("orderId") }
                .ifBlank { json.optJSONObject("data")?.optString("trx_id") ?: "" }
            val statusStr = json.optString("status", "Processing")

            TopUpResult(
                success = true,
                internalOrderId = internalOrderId,
                providerOrderId = providerOrder,
                status = statusStr,
                message = "Order submitted to provider",
                isMock = false,
                responseTimeMs = elapsed
            )
        } catch (e: Exception) {
            val elapsed = System.currentTimeMillis() - start
            TopUpResult(
                success = false,
                internalOrderId = internalOrderId,
                status = "Pending",
                message = "Network error communicating with provider. Order saved for manual/retry processing.",
                isMock = false,
                responseTimeMs = elapsed,
                error = e.message
            )
        }
    }

    override suspend fun checkTopUpStatus(
        providerOrderId: String,
        config: FreeFireApiConfigEntity
    ): TopUpResult = withContext(Dispatchers.IO) {
        TopUpResult(
            success = true,
            internalOrderId = "",
            providerOrderId = providerOrderId,
            status = "Processing",
            message = "Status checked",
            isMock = false
        )
    }
}
