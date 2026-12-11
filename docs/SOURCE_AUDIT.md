# Upstream source audit

This audit is a planning snapshot, not a claim that source code has been merged.

| Upstream | Repository state observed | Integration implication |
|---|---|---|
| CSX / CineStream | Public Kotlin source; CineStream is a standalone Gradle module with metadata providers, a provider registry, extractor implementations, and settings UI. Repository licence is GPL-3.0-or-later. | Best architectural baseline. Pin the inspected upstream revision and adapt build configuration before compiling it inside UnifiedStream. |
| Phisher | Public repository; very large repository (GitHub reports roughly 781 MB). Repository API did not expose a licence identifier. | Do not bulk-copy. Audit individual modules and their licence/attribution first; select a small number of compatible providers. |
| CNC Verse | Public repository; GitHub reports roughly 8.8 MB. Repository API did not expose a licence identifier. | Inspect module-by-module and confirm redistribution terms before porting. |

## CineStream capabilities observed

The CineStream module registers CineStream, Simkl, and TMDB APIs, a central provider registry, extractor handlers, and a settings dialog. The TMDB provider includes posters, backdrops, ratings, genres, cast, trailers, recommendations, IMDb IDs, and season/episode information.

## Pinned upstream baseline

- Repository: https://github.com/SaurabhKaperwan/CSX
- Inspected branch: `master`
- Inspected commit: `13903aa1c788a5cdd725b88d38bf2b9c1565a134`
- Module: `CineStream/`
- Module build file: `CineStream/build.gradle.kts`
- Licence: GPL-3.0-or-later; retain notices and meet corresponding-source obligations for any derivative distribution.

## Build and integration risks

- CineStream's module build reads root `local.properties` and declares six build-time values: `SIMKL_API`, `TMDB_KEY`, `CASTLE_KEY`, `MOVIEBLAST_TOKEN`, `MOVIEBLAST_API`, and `MOVIEBLAST_KEY`.
- The upstream CI workflow injects those values from GitHub Actions secrets. The values are not included in the source repository and must not be copied from binaries or public logs.
- CineStream's current build configuration uses Android Gradle Plugin 9.1.0, Kotlin Gradle plugin 2.3.20, CloudStream Gradle plugin commit `81b1d424d2`, Gradle wrapper 9.3.1, and compile SDK 36.
- UnifiedStream currently uses Android Gradle Plugin 8.7.3, Kotlin Gradle plugin 2.3.0, CloudStream Gradle plugin `-SNAPSHOT`, Gradle 8.12, and compile SDK 35. These are not a compatible drop-in combination; align and test the toolchain as one deliberate change.
- The existing UnifiedStream build workflow does not currently provision CineStream's six properties. A direct module copy would fail during Gradle configuration unless the module is adapted for optional/missing values or the required secrets are configured.
- Provider indexes contain plugin manifests and package URLs, not source implementations. A binary `.cs3` cannot be merged into CineStream's Kotlin registry as if it were a source adapter.
- Do not import API keys, session tokens, cookies, or other credentials from upstream build files or binaries.
- Keep the existing catalogue aggregator separate until the single-extension build passes compilation and real-device tests.

## Integration policy

1. Keep a source/provenance record for every imported adapter.
2. Port only providers with clear redistribution terms and compatible CloudStream APIs.
3. Add bounded concurrency, timeouts, cancellation, and failure isolation.
4. Normalize by stable external IDs first, then title/year as fallback.
5. Keep Live TV in a separate registry and UI section.
6. Keep the build manual-only until compilation and device testing pass.
