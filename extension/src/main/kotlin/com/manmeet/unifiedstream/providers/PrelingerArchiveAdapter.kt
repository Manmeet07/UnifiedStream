package com.manmeet.unifiedstream.providers

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.lagradost.cloudstream3.app
import com.lagradost.cloudstream3.utils.StringUtils.encodeUri
import com.manmeet.unifiedstream.core.ContentCategory
import com.manmeet.unifiedstream.core.ProviderAdapter
import com.manmeet.unifiedstream.core.UnifiedSearchResult

/**
 * First-party UnifiedStream adapter for the Prelinger collection on Internet Archive.
 * Only items explicitly marked Public Domain or CC0 are surfaced.
 */
class PrelingerArchiveAdapter : ProviderAdapter {
    override val id: String = "prelinger-archive"
    override val category: ContentCategory = ContentCategory.MOVIE

    private val mapper by lazy {
        jacksonObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
    }

    override suspend fun search(query: String): List<UnifiedSearchResult> {
        val safeQuery = query
            .replace(Regex("[^\\p{L}\\p{N} ]"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")
        if (safeQuery.isBlank()) return emptyList()

        val archiveQuery = "collection:prelinger AND mediatype:movies AND licenseurl:* AND title:(\\\"$safeQuery\\\")"
        val url = "$BASE_URL/advancedsearch.php?q=${archiveQuery.encodeUri()}" +
            "&fl%5B%5D=identifier&fl%5B%5D=title&fl%5B%5D=year&fl%5B%5D=licenseurl" +
            "&rows=30&page=1&output=json"

        val response = app.get(url).text
        val parsed = mapper.readValue<ArchiveSearchResponse>(response)

        return parsed.response?.docs.orEmpty().mapNotNull { item ->
            val identifier = item.identifier?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            if (!isAllowedLicense(item.licenseurl)) return@mapNotNull null

            UnifiedSearchResult(
                title = item.title?.takeIf { it.isNotBlank() } ?: identifier,
                url = "$BASE_URL/details/$identifier",
                providerId = id,
                category = category,
                posterUrl = "$BASE_URL/services/img/$identifier",
                year = item.year?.take(4)?.toIntOrNull(),
                stableId = "$id:$identifier"
            )
        }
    }

    fun isAllowedLicense(licenseUrl: String?): Boolean {
        val license = licenseUrl?.trim()?.lowercase() ?: return false
        return license == "http://creativecommons.org/licenses/publicdomain/" ||
            license == "https://creativecommons.org/licenses/publicdomain/" ||
            license == "http://creativecommons.org/publicdomain/mark/1.0/" ||
            license == "https://creativecommons.org/publicdomain/mark/1.0/" ||
            license == "http://creativecommons.org/publicdomain/zero/1.0/" ||
            license == "https://creativecommons.org/publicdomain/zero/1.0/"
    }

    data class ArchiveSearchResponse(val response: ArchiveSearchDocs? = null)
    data class ArchiveSearchDocs(val docs: List<ArchiveSearchItem> = emptyList())
    data class ArchiveSearchItem(
        val identifier: String? = null,
        val title: String? = null,
        val year: String? = null,
        val licenseurl: String? = null
    )

    companion object {
        const val BASE_URL = "https://archive.org"
    }
}
