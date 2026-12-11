# CineStream baseline: build compatibility gate

## Pinned source

The inspected CineStream baseline is the `CineStream/` module in [SaurabhKaperwan/CSX](https://github.com/SaurabhKaperwan/CSX), pinned for this audit to commit `13903aa1c788a5cdd725b88d38bf2b9c1565a134` (2026-10-02).

Upstream licence: GPL-3.0-or-later. Any derivative integration must preserve copyright/licence notices and comply with GPL source-distribution obligations.

## Why it is not copied into the current module yet

The current UnifiedStream root build and the upstream CSX root build are materially different:

| Setting | UnifiedStream | CSX / CineStream |
|---|---:|---:|
| Android Gradle Plugin | 8.7.3 | 9.1.0 |
| Kotlin Gradle plugin | 2.3.0 | 2.3.20 |
| CloudStream Gradle plugin | -SNAPSHOT | 81b1d424d2 |
| Gradle wrapper / CI Gradle | 8.12 in CI | 9.3.1 wrapper |
| Compile SDK | 35 | 36 |

The CineStream module's Gradle script also reads `local.properties` during configuration. It declares these build-time properties:

- `SIMKL_API`
- `TMDB_KEY`
- `CASTLE_KEY`
- `MOVIEBLAST_TOKEN`
- `MOVIEBLAST_API`
- `MOVIEBLAST_KEY`

The upstream CI workflow supplies them through GitHub Actions secrets. No values are embedded here. Missing properties currently risk failing Gradle configuration, even if the corresponding provider is not used at runtime.

## Safe integration sequence

1. Make all six integrations optional at build time and runtime, with clear disabled-state behavior when a credential is absent.
2. Align the root Gradle/AGP/Kotlin/CloudStream plugin versions on a dedicated branch and validate the existing UnifiedStream module still compiles.
3. Bring in the pinned CineStream module with its licence and notices intact; resolve package/namespace collisions before merging modules.
4. Build CineStream alone as a CloudStream package, then verify metadata search, details, settings, and playback.
5. Only after that baseline passes, port a small number of individually audited source adapters.
6. Keep Live TV separate and cap parallel provider requests for Android TV.

## Current status

This file records the compatibility gate and the inspected upstream revision. It does not claim that CineStream source has been imported, that the six secrets are configured, or that a migrated package has been built. No workflow is triggered by this documentation commit.
