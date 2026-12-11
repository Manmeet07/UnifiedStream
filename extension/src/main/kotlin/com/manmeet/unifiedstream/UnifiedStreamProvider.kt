package com.manmeet.unifiedstream

import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.newAnimeSearchResponse
import com.lagradost.cloudstream3.newLiveSearchResponse
import com.lagradost.cloudstream3.newMovieSearchResponse
import com.lagradost.cloudstream3.newTvSeriesSearchResponse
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

            when (result.category) {
                ContentCategory.MOVIE -> newMovieSearchResponse(result.title, result.url, type) {
                    posterUrl = result.posterUrl
                    year = result.year
                }
                ContentCategory.SERIES, ContentCategory.ASIAN_DRAMA ->
                    newTvSeriesSearchResponse(result.title, result.url, type) {
                        posterUrl = result.posterUrl
                    }
                ContentCategory.ANIME -> newAnimeSearchResponse(result.title, result.url, type) {
                    posterUrl = result.posterUrl
                }
                ContentCategory.LIVE_TV -> newLiveSearchResponse(result.title, result.url, type) {
                    posterUrl = result.posterUrl
                }
            }
        }
    }
}
