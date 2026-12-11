# Upstream source audit

This audit is a planning snapshot, not a claim that source code has been merged.

| Upstream | Repository state observed | Integration implication |
|---|---|---|
| CSX / CineStream | Public Kotlin source; CineStream is a standalone Gradle module with metadata providers, a provider registry, extractor implementations, settings UI, and API configuration. The repository README states GPL-3.0-or-later. | Best architectural baseline. Build configuration and optional API credentials must be adapted before it can build reproducibly in UnifiedStream. |
| Phisher | Public repository; very large repository (GitHub reports roughly 781 MB). Repository API did not expose a licence identifier. | Do not bulk-copy. Audit individual modules and their licence/attribution first; select a small number of compatible providers. |
| CNC Verse | Public repository; GitHub reports roughly 8.8 MB. Repository API did not expose a licence identifier. | Inspect module-by-module and confirm redistribution terms before porting. |

## CineStream capabilities observed

The CineStream module registers three main APIs (CineStream, Simkl, TMDB), a central provider registry, extractor handlers, and a settings dialog. The TMDB provider includes metadata-oriented fields such as posters, backdrops, ratings, genres, cast, trailers, recommendations, IMDb IDs, and season/episode information. The source also contains optional API-key-backed integrations.

## Integration risks to resolve before building

- The upstream CineStream Gradle module reads `local.properties` and expects multiple API values at build time. UnifiedStream must not assume those secrets exist in CI.
- The CSX root build uses a newer Android Gradle Plugin, Kotlin plugin, Gradle wrapper, and CloudStream Gradle plugin than the current UnifiedStream project. The toolchain needs to be pinned as a coherent set.
- Some providers use dynamic remote URL configuration. Add timeouts, bounded concurrency, and failure isolation rather than launching every provider at once.
- Provider indexes contain plugin manifests and package URLs, not source implementations. A binary `.cs3` cannot be merged into CineStream's Kotlin registry as if it were a source adapter.
- Do not import API keys, session tokens, cookies, or other credentials from upstream build files or binaries.
- Keep the existing catalogue aggregator separate until the single-extension build has passed compilation and real-device tests.

## Initial provider selection policy

Prioritize a small, diverse set of source adapters with clear licences, active maintenance, and stable metadata matching. Add further providers only after a successful compile and test. Live TV remains a separate registry and home-page category so it does not increase normal movie/series scraping cost.
