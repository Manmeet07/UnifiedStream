# UnifiedStream Kotlin architecture

The existing repository catalogue aggregator remains independent from the runtime extension.

## Runtime flow

1. CloudStream invokes the single UnifiedStream provider.
2. The provider selects adapters relevant to the requested content category.
3. SearchCoordinator executes adapters concurrently under a bounded semaphore.
4. ResultNormalizer removes duplicates using stable IDs where available, with a conservative title/category/year fallback.
5. CloudStream receives the merged lightweight result list.
6. The selected adapter resolves playback only when requested.

## Adapter contract

Each adapter implements ProviderAdapter. It owns its own request, parsing, and playback integration. Adapters must not start background work or retain full response payloads.

## Content groups

- Movies and series
- Anime
- Asian dramas
- Live TV

Live TV adapters are selected only for live-TV requests. The first implementation will be a small proof-of-concept adapter; additional providers are added only after source, maintenance, and licence review.
