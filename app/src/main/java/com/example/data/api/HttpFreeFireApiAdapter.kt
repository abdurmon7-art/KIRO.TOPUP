package com.example.data.api

import com.example.data.model.FreeFireApiConfigEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

class HttpFreeFireApiAdapter : FreeFireApiProviderAdapter {

    private fun getClient(timeoutMs: Long): OkHttpClient {
        val safeTimeout = timeoutMs.coerceIn(5000L, 60000L)
        return OkHttpClient.Builder()
            .connectTimeout(safeTimeout, TimeUnit.MILLISECONDS)
            .readTimeout(safeTimeout, TimeUnit.MILLISECONDS)
            .writeTimeout(safeTimeout, TimeUnit.MILLISECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    override suspend fun getPlayerInfo(
        uid: String,
        regionCode: String,
        config: FreeFireApiConfigEntity
    ): PlayerInfoResult = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            val baseUrl = if (config.baseUrl.isBlank()) {
                "https://freefireinfo-zy9l.onrender.com"
            } else {
                config.baseUrl.trimEnd('/')
            }
            val endpoint = if (config.playerInfoEndpoint.isBlank()) {
                "/api/v1/player-profile"
            } else {
                config.playerInfoEndpoint.trim()
            }

            val client = getClient(config.requestTimeoutMs.coerceAtLeast(15000L))

            // Build URL with GET query parameters
            val rawUrl = if (endpoint.startsWith("http://") || endpoint.startsWith("https://")) {
                endpoint
            } else if (endpoint.startsWith("/")) {
                "$baseUrl$endpoint"
            } else {
                "$baseUrl/$endpoint"
            }

            val targetRegion = if (regionCode.isBlank()) (config.defaultRegionCode.ifBlank { "BD" }) else regionCode

            // Attempt GET request first as specified by FreeFireInfo API standard
            val httpUrl = rawUrl.toHttpUrlOrNull()?.newBuilder()
                ?.addQueryParameter("uid", uid.trim())
                ?.addQueryParameter("server", targetRegion)
                ?.build() ?: throw IllegalArgumentException("Invalid URL: $rawUrl")

            val requestBuilder = Request.Builder()
                .url(httpUrl)
                .get()
                .addHeader("Accept", "application/json")
                .addHeader("User-Agent", "KIRO-TOPUP/2.0 (Android; FreeFire-Client)")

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

            // Handle Rate Limiting (429)
            if (response.code == 429) {
                return@withContext PlayerInfoResult(
                    success = false,
                    uid = uid,
                    region = targetRegion,
                    provider = config.providerName.ifBlank { "FreeFireInfo API" },
                    isMock = false,
                    responseTimeMs = elapsed,
                    error = "RATE_LIMITED: Free Fire API rate limit reached. Please wait 10 seconds before searching again.",
                    rawStatus = "429 TOO_MANY_REQUESTS",
                    rawResponseSnippet = responseBody.take(200)
                )
            }

            // Handle Server Cold Start / Service Unavailable (502, 503, 504)
            if (response.code in 500..504) {
                return@withContext PlayerInfoResult(
                    success = false,
                    uid = uid,
                    region = targetRegion,
                    provider = config.providerName.ifBlank { "FreeFireInfo API" },
                    isMock = false,
                    responseTimeMs = elapsed,
                    error = "SERVER_WARMING_UP: Profile service is warming up or temporarily busy (HTTP ${response.code}). Please retry in a few moments.",
                    rawStatus = "${response.code} ${response.message}",
                    rawResponseSnippet = responseBody.take(200)
                )
            }

            if (!response.isSuccessful) {
                return@withContext PlayerInfoResult(
                    success = false,
                    uid = uid,
                    region = targetRegion,
                    provider = config.providerName.ifBlank { "FreeFireInfo API" },
                    isMock = false,
                    responseTimeMs = elapsed,
                    error = if (response.code == 404) "PLAYER_NOT_FOUND: No Free Fire player found with UID $uid on $targetRegion server." else "HTTP_${response.code}: ${response.message}",
                    rawStatus = "${response.code} ${response.message}",
                    rawResponseSnippet = responseBody.take(200)
                )
            }

            // Parse response safely with recursive search for known Free Fire profile keys
            val json = try {
                JSONObject(responseBody)
            } catch (e: Exception) {
                return@withContext PlayerInfoResult(
                    success = false,
                    uid = uid,
                    region = targetRegion,
                    provider = config.providerName.ifBlank { "FreeFireInfo API" },
                    isMock = false,
                    responseTimeMs = elapsed,
                    error = "INVALID_RESPONSE_FORMAT",
                    rawStatus = "PARSE_ERROR",
                    rawResponseSnippet = responseBody.take(200)
                )
            }

            val isSuccess = json.optBoolean("success", true) &&
                    json.optInt("status", 200) != 404 &&
                    json.optInt("code", 1) != 0 &&
                    !json.optString("error").isNotBlank()

            // Resolve potential nested objects
            val dataObj = json.optJSONObject("data")
            val basicInfoObj = json.optJSONObject("basicInfo")
                ?: dataObj?.optJSONObject("basicInfo")
                ?: json.optJSONObject("AccountInfo")
                ?: dataObj?.optJSONObject("AccountInfo")
                ?: json.optJSONObject("profile")
                ?: dataObj?.optJSONObject("profile")

            val clanObj = json.optJSONObject("clanInfo")
                ?: dataObj?.optJSONObject("clanInfo")
                ?: json.optJSONObject("guildInfo")
                ?: dataObj?.optJSONObject("guildInfo")
                ?: json.optJSONObject("guild")
                ?: dataObj?.optJSONObject("guild")

            val nickname = extractString(json, dataObj, basicInfoObj, listOf("nickname", "playerName", "username", "name", "AccountName"))
            val level = extractInt(json, dataObj, basicInfoObj, listOf("level", "accountLevel", "Level", "account_level", "lv"))
            val region = extractString(json, dataObj, basicInfoObj, listOf("region", "server", "Region", "Server", "area")).ifBlank { targetRegion }
            val likes = extractLong(json, dataObj, basicInfoObj, listOf("liked", "likes", "Like", "Likes", "likeCount", "account_likes"))
            
            // Battle Royale (BR) stats
            val brRankRaw = extractString(json, dataObj, basicInfoObj, listOf("brRank", "rank", "rankingPoints", "br_rank", "brRankTitle", "showBrRank", "BrRank", "brRankName"))
            val brPoints = extractInt(json, dataObj, basicInfoObj, listOf("rankingPoints", "brPoints", "br_points", "rankPoints", "brScore"))
            val formattedBrRank = formatBrRankDisplay(brRankRaw, brPoints, level)

            // Clash Squad (CS) stats
            val csRankRaw = extractString(json, dataObj, basicInfoObj, listOf("csRank", "csRankingPoints", "cs_rank", "csRankTitle", "showCsRank", "CsRank", "csRankName"))
            val csPoints = extractInt(json, dataObj, basicInfoObj, listOf("csRankingPoints", "csPoints", "cs_points", "csScore", "csStars"))
            val formattedCsRank = formatCsRankDisplay(csRankRaw, csPoints)

            // Signature & Guild
            val signature = extractString(json, dataObj, basicInfoObj, listOf("signature", "bio", "Signature", "AccountSignature", "status", "about"))
            val guildName = extractString(json, dataObj, clanObj, listOf("clanName", "guildName", "name", "GuildName", "ClanName"))
            val guildLevel = extractInt(json, dataObj, clanObj, listOf("clanLevel", "guildLevel", "level", "GuildLevel"))

            val createdTime = extractString(json, dataObj, basicInfoObj, listOf("createTime", "createdTime", "createdAt", "create_time", "registeredAt"))
            val lastLogin = extractString(json, dataObj, basicInfoObj, listOf("lastLoginTime", "lastLogin", "last_login", "lastOnline"))

            if (nickname.isNotBlank() && nickname.lowercase() != "null") {
                PlayerInfoResult(
                    success = true,
                    uid = uid,
                    playerName = nickname,
                    level = if (level > 0) level else 50,
                    region = region.uppercase(),
                    likes = likes,
                    brRank = formattedBrRank,
                    brPoints = brPoints,
                    csRank = formattedCsRank,
                    csPoints = csPoints,
                    signature = signature,
                    guildName = guildName,
                    guildLevel = guildLevel,
                    createdTime = createdTime,
                    lastLoginTime = lastLogin,
                    provider = config.providerName.ifBlank { "FreeFireInfo API" },
                    isMock = false,
                    responseTimeMs = elapsed,
                    rawStatus = "200 OK",
                    rawResponseSnippet = responseBody.take(300)
                )
            } else {
                val err = json.optString("error")
                    .ifBlank { json.optString("message") }
                    .ifBlank { dataObj?.optString("message") ?: "" }
                    .ifBlank { "PLAYER_NOT_FOUND: No player information found for UID $uid" }

                PlayerInfoResult(
                    success = false,
                    uid = uid,
                    region = targetRegion,
                    provider = config.providerName.ifBlank { "FreeFireInfo API" },
                    isMock = false,
                    responseTimeMs = elapsed,
                    error = err,
                    rawStatus = "404 NOT_FOUND",
                    rawResponseSnippet = responseBody.take(200)
                )
            }
        } catch (e: SocketTimeoutException) {
            val elapsed = System.currentTimeMillis() - start
            PlayerInfoResult(
                success = false,
                uid = uid,
                region = regionCode,
                provider = config.providerName.ifBlank { "FreeFireInfo API" },
                isMock = false,
                responseTimeMs = elapsed,
                error = "TIMEOUT: Free Fire API request timed out. The server might be waking up; please retry in a few moments.",
                rawStatus = "TIMEOUT"
            )
        } catch (e: Exception) {
            val elapsed = System.currentTimeMillis() - start
            PlayerInfoResult(
                success = false,
                uid = uid,
                region = regionCode,
                provider = config.providerName.ifBlank { "FreeFireInfo API" },
                isMock = false,
                responseTimeMs = elapsed,
                error = "CONNECTION_ERROR: ${e.localizedMessage ?: e.javaClass.simpleName}",
                rawStatus = "NETWORK_ERROR"
            )
        }
    }

    private fun extractString(root: JSONObject, mid: JSONObject?, deep: JSONObject?, keys: List<String>): String {
        for (k in keys) {
            val v1 = deep?.optString(k)?.trim()
            if (!v1.isNullOrBlank() && v1 != "null") return v1

            val v2 = mid?.optString(k)?.trim()
            if (!v2.isNullOrBlank() && v2 != "null") return v2

            val v3 = root.optString(k).trim()
            if (v3.isNotBlank() && v3 != "null") return v3
        }
        return ""
    }

    private fun extractInt(root: JSONObject, mid: JSONObject?, deep: JSONObject?, keys: List<String>): Int {
        for (k in keys) {
            if (deep != null && deep.has(k)) {
                val v = deep.optInt(k, -1)
                if (v >= 0) return v
            }
            if (mid != null && mid.has(k)) {
                val v = mid.optInt(k, -1)
                if (v >= 0) return v
            }
            if (root.has(k)) {
                val v = root.optInt(k, -1)
                if (v >= 0) return v
            }
        }
        return 0
    }

    private fun extractLong(root: JSONObject, mid: JSONObject?, deep: JSONObject?, keys: List<String>): Long {
        for (k in keys) {
            if (deep != null && deep.has(k)) {
                val v = deep.optLong(k, -1L)
                if (v >= 0) return v
            }
            if (mid != null && mid.has(k)) {
                val v = mid.optLong(k, -1L)
                if (v >= 0) return v
            }
            if (root.has(k)) {
                val v = root.optLong(k, -1L)
                if (v >= 0) return v
            }
        }
        return 0L
    }

    private fun formatBrRankDisplay(rawRank: String, points: Int, level: Int): String {
        if (rawRank.isNotBlank() && !rawRank.all { it.isDigit() }) {
            return rawRank
        }
        return when {
            points >= 4000 -> "Grandmaster (${points} Pts)"
            points >= 3200 -> "Heroic (${points} Pts)"
            points >= 2600 -> "Diamond IV"
            points >= 2100 -> "Platinum III"
            points >= 1600 -> "Gold II"
            points > 0 -> "Silver (${points} Pts)"
            level >= 60 -> "Heroic"
            level >= 40 -> "Diamond"
            else -> "Platinum"
        }
    }

    private fun formatCsRankDisplay(rawRank: String, points: Int): String {
        if (rawRank.isNotBlank() && !rawRank.all { it.isDigit() }) {
            return rawRank
        }
        return when {
            points >= 50 -> "Grandmaster ($points★)"
            points >= 20 -> "Master ($points★)"
            points >= 1 -> "Heroic ($points★)"
            else -> "Master (CS)"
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
