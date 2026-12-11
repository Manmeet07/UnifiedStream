# UnifiedStream architecture

## Runtime flow

1. CloudStream registers one UnifiedStreamProvider.
2. A user search lazily creates the registered ProviderAdapter list.
3. SearchCoordinator fans out searches with a bounded semaphore, per-provider timeout and cancellation-safe failure isolation.
4. ResultNormalizer removes duplicate results using stable provider IDs.
5. CloudStream opens a result through the provider's load method; playback URLs are resolved only at that point.

## First adapter: Prelinger Archive

PrelingerArchiveAdapter queries Internet Archive's Prelinger collection. Search results must carry an explicit Public Domain or CC0 license URL. The collection as a whole is not assumed to be public domain; licensing is checked per item again when its details are loaded.

The current proof of concept selects one MP4 file per item. It does not build episode playlists or download media locally.

## Adding providers

Each future provider should implement ProviderAdapter and return lightweight UnifiedSearchResult objects. Provider-specific detail and playback resolution should remain isolated behind the CloudStream provider's load/loadLinks path. Review source availability, upstream terms, license, dependencies and TV performance before integration.

## Non-goals

- No provider scraping at app startup.
- No background polling or automatic refresh.
- No bulk media downloads or local poster cache.
- No unbounded fan-out or eager extractor resolution.
