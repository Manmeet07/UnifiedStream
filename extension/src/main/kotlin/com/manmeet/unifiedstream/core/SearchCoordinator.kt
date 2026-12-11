package com.manmeet.unifiedstream.core

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Runs selected providers concurrently with a strict upper bound.
 * A failing or slow provider does not block results from other providers.
 */
class SearchCoordinator(
    private val config: ProviderConfig = ProviderConfig()
) {
    suspend fun search(
        query: String,
        adapters: List<ProviderAdapter>
    ): List<UnifiedSearchResult> = coroutineScope {
        if (!config.enabled || query.isBlank() || adapters.isEmpty()) return@coroutineScope emptyList()
        val semaphore = Semaphore(config.maxConcurrentRequests)

        val batches = adapters.map { adapter ->
            async {
                semaphore.withPermit {
                    withTimeoutOrNull(config.requestTimeoutMillis) {
                        try {
                            adapter.search(query)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            emptyList()
                        }
                    } ?: emptyList()
                }
            }
        }.awaitAll()

        ResultNormalizer.deduplicate(batches.asSequence().flatten().asIterable())
    }
}
