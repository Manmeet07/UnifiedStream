package com.manmeet.unifiedstream.core

data class ProviderConfig(
    val enabled: Boolean = true,
    val maxConcurrentRequests: Int = 4,
    val requestTimeoutMillis: Long = 8_000L
) {
    init {
        require(maxConcurrentRequests in 1..8) {
            "Concurrency must stay between 1 and 8 to protect low-powered TV devices."
        }
        require(requestTimeoutMillis > 0)
    }
}
