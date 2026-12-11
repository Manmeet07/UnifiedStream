package com.manmeet.unifiedstream

import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.TvType

/** CloudStream-facing entry point. Provider adapters will be registered here as they are integrated. */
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

    /** Returns no results until at least one real provider adapter is installed. */
    override suspend fun search(query: String): List<SearchResponse> = emptyList()
}
