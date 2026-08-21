package com.example.data.api

data class PlayerInfoResult(
    val success: Boolean,
    val uid: String,
    val playerName: String = "",
    val level: Int = 0,
    val region: String = "BD",
    val likes: Long = 0L,
    val brRank: String = "",
    val brPoints: Int = 0,
    val csRank: String = "",
    val csPoints: Int = 0,
    val signature: String = "",
    val guildName: String = "",
    val guildLevel: Int = 0,
    val createdTime: String = "",
    val lastLoginTime: String = "",
    val avatarUrl: String = "",
    val badgeCount: Int = 0,
    val provider: String = "FreeFireInfo API",
    val isMock: Boolean = false,
    val responseTimeMs: Long = 0L,
    val error: String? = null,
    val rawStatus: String = "OK",
    val rawResponseSnippet: String = ""
)

data class TopUpResult(
    val success: Boolean,
    val internalOrderId: String,
    val providerOrderId: String = "",
    val status: String = "Pending", // Pending, Processing, Completed, Failed, Cancelled
    val message: String = "",
    val isMock: Boolean = false,
    val responseTimeMs: Long = 0L,
    val error: String? = null
)
