# CineStream baseline: build compatibility gate

## Pinned source

The CineStream module in [SaurabhKaperwan/CSX](https://github.com/SaurabhKaperwan/CSX) is pinned as a Git submodule at commit `13903aa1c788a5cdd725b88d38bf2b9c1565a134`.

Upstream licence: GPL-3.0-or-later. The full licence text and attribution are included in this repository.

## Compatibility changes made

The migration branch has been aligned to the pinned CSX build toolchain:

| Setting | UnifiedStream migration branch |
|---|---:|
| Android Gradle Plugin | 9.1.0 |
| Kotlin Gradle plugin | 2.3.20 |
| CloudStream Gradle plugin | 81b1d424d2 |
| Gradle wrapper | 9.3.1 |
| Compile SDK | 36 |
| Java target | 1.8 |

CineStream Kotlin sources are wired into the existing UnifiedStream module. Its original standalone plugin entry point is excluded, and `CineStreamRegistrar` registers the CineStream, Simkl, TMDB, settings, and extractor components from the single UnifiedStream plugin entry point.

## Optional API configuration

The upstream CineStream module reads six build-time values. UnifiedStream now reads them from Gradle properties or environment variables and defaults missing values to empty strings:

- `SIMKL_API`
- `TMDB_KEY`
- `CASTLE_KEY`
- `MOVIEBLAST_TOKEN`
- `MOVIEBLAST_API`
- `MOVIEBLAST_KEY`

Simkl and TMDB registration is skipped when their respective keys are blank. No credentials are committed. CI can receive these values from repository Actions secrets.

## Current verification status

The source integration and build configuration are committed, but the manual workflow has not been run. A successful compile is still required to validate Gradle DSL compatibility, Kotlin source exclusion, dependency resolution, and CloudStream plugin packaging. Device testing on CloudStream 4.9.1 and Android TV remains outstanding.

No workflow is automatically triggered by push or commit.
