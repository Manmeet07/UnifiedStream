# UnifiedStream — CineStream-based migration

## Status

The `cinestream-foundation` branch now references CineStream source as a pinned Git submodule and wires its Kotlin source into the single UnifiedStream module. The source has not yet passed a CI build or device test. The existing `main`, `builds`, and `kotlin-core` branches remain untouched.

## Target architecture

- **Metadata/discovery:** CineStream, Simkl and TMDB APIs, with TMDB-backed posters, backdrops, ratings, genres, cast, trailers, recommendations, IMDb IDs, and season/episode details.
- **Provider execution:** preserve CineStream's provider registry and settings UI.
- **Source adapters:** port additional source implementations only when source code and licence terms permit. A `plugins.json` entry is install metadata, not Kotlin source.
- **Extractors:** register CineStream's extractor handlers in the same package.
- **Live TV:** add as a separate provider group; it is not merged yet.
- **TV performance:** bounded concurrency, lazy metadata loading, granular provider settings, and failure isolation remain acceptance criteria.

## What has been implemented on this branch

1. Added `vendor/CSX` as a Git submodule pinned to CSX commit `13903aa1c788a5cdd725b88d38bf2b9c1565a134`.
2. Added a UnifiedStream registration adapter so the CineStream APIs, provider settings, and extractors are registered from the single UnifiedStream plugin entry point.
3. Wired the CineStream Kotlin source directory into the UnifiedStream module and excluded the upstream standalone plugin entry-point source file.
4. Aligned the Android Gradle Plugin, Kotlin, CloudStream Gradle plugin, Gradle wrapper, and compile SDK with the pinned CSX build.
5. Made all six upstream build-time API values optional and supplied them only through Gradle properties/environment variables.
6. Kept the extension build workflow manual-only and enabled recursive submodule checkout.
7. Added third-party GPL attribution in `THIRD_PARTY_NOTICES.md`.

## API credentials

The following optional GitHub Actions secrets can be configured in the repository settings:

- `TMDB_KEY`
- `SIMKL_API`
- `CASTLE_KEY`
- `MOVIEBLAST_TOKEN`
- `MOVIEBLAST_API`
- `MOVIEBLAST_KEY`

Without `TMDB_KEY` or `SIMKL_API`, the respective API provider is not registered. The extension should still be buildable with blank values, but this must be confirmed by CI.

**Credential warning:** values supplied through GitHub Actions secrets are embedded into the compiled `.cs3` package as BuildConfig constants. GitHub Secrets prevent them from being committed to source, but do not hide them from people who obtain the package. Only use API keys/tokens that their provider permits for public client-side distribution. Never use personal session tokens, account passwords, or private credentials; leave sensitive values blank.


## Licensing

CineStream is stated by its upstream README to be GPL-3.0-or-later. Keep the submodule pinned, retain its source notices, and meet corresponding-source obligations when distributing the derivative package. See `THIRD_PARTY_NOTICES.md`.

## Acceptance sequence

- [ ] Manual CI build succeeds and produces exactly one UnifiedStream `.cs3` package.
- [ ] Confirm only one plugin entry point is packaged.
- [ ] Confirm CineStream settings open and metadata search/details work.
- [ ] Confirm playback/extractor registration.
- [ ] Test on CloudStream 4.9.1 and an Android TV device.
- [ ] Audit and port selected Phisher/CNC source adapters.
- [ ] Add a separate Live TV registry and UI section.
- [ ] Add performance and duplicate-normalization tests.

## Workflow policy

The extension build remains `workflow_dispatch` only. No build is automatically triggered on push or commit. This branch has not yet been built by Actions.
