package com.manmeet.unifiedstream

import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.MovieSearchResponse
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.TvType
import com.manmeet.unifiedstream.core.ContentCategory
import com.manmeet.unifiedstream.core.ProviderAdapter
import com.manmeet.unifiedstream.core.ProviderConfig
import com.manmeet.unifiedstream.core.SearchCoordinator

/** CloudStream-facing entry point for all UnifiedStream provider adapters. */
class UnifiedStreamProvider : MainAPI() {
    override var name = "UnifiedStream"
    override var mainUrl = "https://github.com/Manmeet07/UnifiedStream"
    override var lang = "en"
    override val hasMainPage = false
    override val hasQuickSearch = false
    override val supportedTypes = setOf(
        TvType.Movie,
        TvType.TvSeries,
        TvType.Anime,
        TvType.AsianDrama,
        TvType.Live
    )

    // Lazy construction avoids provider setup and network work during plugin registration.
    private val adapters: List<ProviderAdapter> by lazy { emptyList() }
    private val coordinator = SearchCoordinator(
        ProviderConfig(maxConcurrentRequests = 4, requestTimeoutMillis = 8_000L)
    )

    override suspend fun search(query: String): List<SearchResponse> {
        if (query.isBlank()) return emptyList()

        return coordinator.search(query, adapters).map { result ->
            val type = when (result.category) {
                ContentCategory.MOVIE -> TvType.Movie
                ContentCategory.SERIES -> TvType.TvSeries
                ContentCategory.ANIME -> TvType.Anime
                ContentCategory.ASIAN_DRAMA -> TvType.AsianDrama
                ContentCategory.LIVE_TV -> TvType.Live
            }

            MovieSearchResponse(
                result.title,
                result.url,
                name,
                type,
                result.posterUrl,
                result.year,
                null
            )
        }
    }
}
