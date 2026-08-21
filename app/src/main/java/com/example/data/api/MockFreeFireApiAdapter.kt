package com.example.data.api

import com.example.data.model.FreeFireApiConfigEntity
import kotlinx.coroutines.delay
import java.util.UUID
import kotlin.math.abs

class MockFreeFireApiAdapter : FreeFireApiProviderAdapter {

    private val bdSampleNicks = listOf(
        "BD_Rony_Fire",
        "Sniper_Sakib",
        "Legend_Tanvir",
        "Viper_Apex",
        "Shadow_Nafis",
        "Pro_Shooter_BD",
        "Ghost_Rahim",
        "Thunder_Samir",
        "FireStorm_BD",
        "Silent_Killer_BD",
        "EagleEye_Araf",
        "Dragon_Hasan"
    )

    override suspend fun getPlayerInfo(
        uid: String,
        regionCode: String,
        config: FreeFireApiConfigEntity
    ): PlayerInfoResult {
        val start = System.currentTimeMillis()
        // Simulate realistic network latency between 150ms and 300ms
        delay(200)
        val elapsed = System.currentTimeMillis() - start

        val cleanUid = uid.trim()
        if (cleanUid.length < 7 || cleanUid.length > 12 || !cleanUid.all { it.isDigit() }) {
            return PlayerInfoResult(
                success = false,
                uid = cleanUid,
                region = regionCode,
                provider = config.providerName + " (Mock)",
                isMock = true,
                responseTimeMs = elapsed,
                error = "INVALID_UID",
                rawStatus = "400 BAD_REQUEST"
            )
        }

        // Simulate not found if UID is test all zeroes
        if (cleanUid.startsWith("00000")) {
            return PlayerInfoResult(
                success = false,
                uid = cleanUid,
                region = regionCode,
                provider = config.providerName + " (Mock)",
                isMock = true,
                responseTimeMs = elapsed,
                error = "PLAYER_NOT_FOUND",
                rawStatus = "404 NOT_FOUND"
            )
        }

        val hash = abs(cleanUid.hashCode())
        val suffix = cleanUid.takeLast(4)
        val index = hash % bdSampleNicks.size
        val generatedName = "${bdSampleNicks[index]}_$suffix"

        val level = 55 + (hash % 25) // 55..79
        val likes = 1200L + (hash % 8500)
        val brRanks = listOf("Heroic (3,420 Pts)", "Grandmaster (4,680 Pts)", "Master (3,890 Pts)", "Diamond IV (2,980 Pts)")
        val csRanks = listOf("Master 18★", "Grandmaster (65 Stars)", "Heroic 8★", "Master 25★")
        val signatures = listOf(
            "Rush player! 🎮 BD E-Sports Champion",
            "Headshot King 🔥 Always Booyah",
            "Gaming with friends | Free Fire BD Squad",
            "No Mercy in Ranked 🔥 1v4 Specialist"
        )
        val guilds = listOf("TEAM_BD_LEGENDS", "VIPER_SQUAD_BD", "FIRE_STORM_PRO", "DHAKA_DOMINATORS")

        return PlayerInfoResult(
            success = true,
            uid = cleanUid,
            playerName = generatedName,
            level = level,
            region = regionCode.ifBlank { "BD" },
            likes = likes,
            brRank = brRanks[hash % brRanks.size],
            brPoints = 3200 + (hash % 1800),
            csRank = csRanks[hash % csRanks.size],
            csPoints = 15 + (hash % 60),
            signature = signatures[hash % signatures.size],
            guildName = guilds[hash % guilds.size],
            guildLevel = 4,
            createdTime = "2021-08-14",
            lastLoginTime = "Just now",
            provider = config.providerName.ifBlank { "FreeFireInfo API" } + " (Mock)",
            isMock = true,
            responseTimeMs = elapsed,
            rawStatus = "200 OK"
        )
    }

    override suspend fun createTopUp(
        uid: String,
        regionCode: String,
        productId: String,
        internalOrderId: String,
        amount: Double,
        config: FreeFireApiConfigEntity
    ): TopUpResult {
        val start = System.currentTimeMillis()
        delay(250)
        val elapsed = System.currentTimeMillis() - start
        val mockProviderTrx = "MOCK-FF-" + UUID.randomUUID().toString().take(8).uppercase()

        return TopUpResult(
            success = true,
            internalOrderId = internalOrderId,
            providerOrderId = mockProviderTrx,
            status = "Completed",
            message = "Simulated top-up completed successfully in Test/Mock Mode",
            isMock = true,
            responseTimeMs = elapsed
        )
    }

    override suspend fun checkTopUpStatus(
        providerOrderId: String,
        config: FreeFireApiConfigEntity
    ): TopUpResult {
        return TopUpResult(
            success = true,
            internalOrderId = "",
            providerOrderId = providerOrderId,
            status = "Completed",
            message = "Order verified in Mock Mode",
            isMock = true,
            responseTimeMs = 120L
        )
    }
}
