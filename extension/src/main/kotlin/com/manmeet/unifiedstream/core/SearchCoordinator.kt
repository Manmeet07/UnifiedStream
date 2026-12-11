package com.manmeet.unifiedstream.core

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Runs enabled providers concurrently with a strict upper bound.
 * A failing or slow provider does not block results from other providers.
 */
class SearchCoordinator(
    private val config: ProviderConfig = ProviderConfig()
) {
    suspend fun search(
        query: String,
        adapters: List<ProviderAdapter>
    ): List<UnifiedSearchResult> = coroutineScope {
        val semaphore = Semaphore(config.maxConcurrentRequests)

        val batches = adapters
            .filter { config.enabled }
            .map { adapter ->
                async {
                    semaphore.withPermit {
                        withTimeoutOrNull(config.requestTimeoutMillis) {
                            runCatching { adapter.search(query) }.getOrDefault(emptyList())
                        } ?: emptyList()
                    }
                }
            }
            .awaitAll()

        ResultNormalizer.deduplicate(batches.asSequence().flatten().asIterable())
    }
}
