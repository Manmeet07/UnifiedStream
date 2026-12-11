# Upstream source audit

This audit records the actual integration state on `cinestream-foundation`. Compilation and device playback have not yet been verified.

| Upstream | Observed state | Integration decision |
|---|---|---|
| CSX / CineStream | Public Kotlin source, GPL-3.0-or-later. | Added as a Git submodule pinned to commit `13903aa1c788a5cdd725b88d38bf2b9c1565a134`. Only the CineStream module source is added to the UnifiedStream compile source set. |
| Phisher | Very large public repository; repository API did not expose a licence identifier. | Not imported. Individual modules require source and licence audit before redistribution. |
| CNC Verse | Public repository; repository API did not expose a licence identifier. | Not imported. Individual modules require source and licence audit before redistribution. |

## CineStream source now wired into UnifiedStream

- Three metadata/discovery APIs: CineStream, Simkl, and TMDB.
- CineStream provider registry and provider settings.
- CineStream extractor handlers.
- TMDB metadata includes posters, backdrops, ratings, genres, cast, trailers, recommendations, IMDb IDs, and season/episode information.
- The original upstream plugin entry point is excluded from compilation; UnifiedStream's single plugin entry point calls a registration adapter instead.
- The upstream source is referenced through a Git submodule, not copied into a second source tree.

## Pinned upstream baseline

- Repository: https://github.com/SaurabhKaperwan/CSX
- Inspected branch: `master`
- Pinned commit: `13903aa1c788a5cdd725b88d38bf2b9c1565a134`
- Module: `CineStream/`
- Licence: GPL-3.0-or-later according to the upstream README. See `THIRD_PARTY_NOTICES.md`.

## Build and credential handling

- The upstream module expects six build-time values: `SIMKL_API`, `TMDB_KEY`, `CASTLE_KEY`, `MOVIEBLAST_TOKEN`, `MOVIEBLAST_API`, and `MOVIEBLAST_KEY`.
- UnifiedStream now reads these from Gradle properties or environment variables and defaults to empty strings. No credentials are committed.
- Simkl and TMDB APIs are not registered if their respective keys are empty. This keeps the extension buildable without secrets, but those services will remain unavailable until keys are configured.
- The CI workflow maps optional GitHub Actions secrets to the build environment.

## Build toolchain alignment

The branch has been moved to the toolchain used by the pinned CSX root build:

- Android Gradle Plugin 9.1.0
- Kotlin Gradle plugin 2.3.20
- CloudStream Gradle plugin commit `81b1d424d2`
- Gradle wrapper 9.3.1
- Compile SDK 36

This is a deliberate branch-only upgrade. It has not yet been verified by a CI build.

## Remaining risks and work

- Confirm the Android Gradle/Kotlin source-set exclusion correctly omits upstream `CineStream.kt` and leaves only one CloudStream plugin entry point.
- Run the manual build and fix any Kotlin/API incompatibilities.
- Test CineStream, Simkl and TMDB settings/search/detail/episode flows on CloudStream 4.9.1.
- Audit Phisher and CNC Verse provider source/licences one module at a time before adding any of them.
- Keep Live TV in a separate provider group; no Live TV source code has been merged yet.
- Add bounded concurrency, timeouts, cancellation and failure isolation where provider fan-out occurs.
