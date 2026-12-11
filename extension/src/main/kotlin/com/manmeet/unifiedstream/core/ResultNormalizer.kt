package com.manmeet.unifiedstream.core

import java.util.Locale

/** Deduplicate without retaining provider response payloads. */
object ResultNormalizer {
    fun deduplicate(results: Iterable<UnifiedSearchResult>): List<UnifiedSearchResult> {
        val seen = HashSet<String>()
        return results.filter { result ->
            val key = result.stableId
                ?.takeIf { it.isNotBlank() }
                ?: "${result.category}:${result.title.trim().lowercase(Locale.ROOT)}:${result.year ?: 0}"
            seen.add(key)
        }
    }
}
