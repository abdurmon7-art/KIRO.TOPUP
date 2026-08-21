package com.example.data.api

data class PlayerInfoResult(
    val success: Boolean,
    val uid: String,
    val playerName: String = "",
    val region: String = "",
    val provider: String = "Internal",
    val isMock: Boolean = false,
    val responseTimeMs: Long = 0L,
    val error: String? = null,
    val rawStatus: String = "OK"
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
