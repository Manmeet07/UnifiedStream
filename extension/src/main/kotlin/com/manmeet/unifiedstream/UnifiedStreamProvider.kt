package com.manmeet.unifiedstream

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.lagradost.cloudstream3.ErrorLoadingException
import com.lagradost.cloudstream3.LoadResponse
import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.SubtitleFile
import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.app
import com.lagradost.cloudstream3.newMovieLoadResponse
import com.lagradost.cloudstream3.newMovieSearchResponse
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.StringUtils.encodeUri
import com.lagradost.cloudstream3.utils.newExtractorLink
import com.manmeet.unifiedstream.core.ContentCategory
import com.manmeet.unifiedstream.core.ProviderAdapter
import com.manmeet.unifiedstream.core.ProviderConfig
import com.manmeet.unifiedstream.core.SearchCoordinator
import com.manmeet.unifiedstream.providers.PrelingerArchiveAdapter

/** CloudStream-facing search, details and playback entry point. */
class UnifiedStreamProvider : MainAPI() {
    override var name = "UnifiedStream"
    override var lang = "en"
    override val hasMainPage = false
    override val hasQuickSearch = false
    override val supportedTypes = setOf(TvType.Movie)

    private val adapters: List<ProviderAdapter> by lazy { listOf(PrelingerArchiveAdapter()) }
    private val coordinator = SearchCoordinator(
        ProviderConfig(maxConcurrentRequests = 4, requestTimeoutMillis = 8_000L)
    )
    private val mapper by lazy {
        jacksonObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
    }

    override suspend fun search(query: String): List<SearchResponse> {
        if (query.isBlank()) return emptyList()
        return coordinator.search(query, adapters).map { result ->
            newMovieSearchResponse(result.title, result.url, TvType.Movie) {
                posterUrl = result.posterUrl
                year = result.year
            }
        }
    }

    override suspend fun load(url: String): LoadResponse? {
        val identifier = url.substringAfterLast('/').takeIf { it.isNotBlank() }
            ?: throw ErrorLoadingException("Invalid Internet Archive item")
        if (!url.startsWith("https://archive.org/details/")) {
            throw ErrorLoadingException("Unsupported item URL")
        }

        val archive = try {
            mapper.readValue<ArchiveMetadataResponse>(app.get("https://archive.org/metadata/$identifier").text)
        } catch (_: Exception) {
            throw ErrorLoadingException("Could not read Internet Archive item metadata")
        }

        val licenseUrl = archive.metadata?.licenseurl
        if (!PrelingerArchiveAdapter().isAllowedLicense(licenseUrl)) {
            throw ErrorLoadingException("This item does not have an approved Public Domain or CC0 license")
        }

        val videoFile = archive.files.orEmpty()
            .filter { file ->
                val filename = file.name?.lowercase().orEmpty()
                filename.endsWith(".mp4") && !filename.contains("_sample")
            }
            .minByOrNull { it.size?.toLongOrNull() ?: Long.MAX_VALUE }
            ?: throw ErrorLoadingException("No compatible MP4 file was found for this item")

        val fileName = videoFile.name ?: throw ErrorLoadingException("Invalid video file")
        val streamUrl = "https://archive.org/download/$identifier/" +
            fileName.split('/').joinToString("/") { it.encodeUri() }
        val title = archive.metadata?.title?.takeIf { it.isNotBlank() } ?: identifier
        val year = (archive.metadata?.year ?: archive.metadata?.date)?.take(4)?.toIntOrNull()

        return newMovieLoadResponse(
            title,
            url,
            TvType.Movie,
            streamUrl
        ) {
            posterUrl = "https://archive.org/services/img/$identifier"
            plot = archive.metadata?.description
            this.year = year
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        if (!data.startsWith("https://archive.org/download/")) return false
        callback(
            newExtractorLink(name, "Internet Archive", data) {
                referer = "https://archive.org/"
            }
        )
        return true
    }

    private data class ArchiveMetadataResponse(
        val metadata: ArchiveMetadata? = null,
        val files: List<ArchiveFile>? = null
    )

    private data class ArchiveMetadata(
        val title: String? = null,
        val description: String? = null,
        val year: String? = null,
        val date: String? = null,
        val licenseurl: String? = null
    )

    private data class ArchiveFile(
        val name: String? = null,
        val format: String? = null,
        val size: String? = null
    )
}
