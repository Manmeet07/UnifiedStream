package com.manmeet.unifiedstream.core

/**
 * Lightweight contract implemented by each content provider.
 * Adapters are created only when a search needs them.
 */
interface ProviderAdapter {
    val id: String
    val category: ContentCategory
    suspend fun search(query: String): List<UnifiedSearchResult>
}

enum class ContentCategory {
    MOVIE, SERIES, ANIME, ASIAN_DRAMA, LIVE_TV
}

/** Keep only fields needed by CloudStream's search and playback flow. */
data class UnifiedSearchResult(
    val title: String,
    val url: String,
    val providerId: String,
    val category: ContentCategory,
    val posterUrl: String? = null,
    val year: Int? = null,
    val stableId: String? = null
)
