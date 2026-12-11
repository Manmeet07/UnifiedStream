# UnifiedStream extension

This module is the CloudStream plugin entry point and the home of the lightweight provider aggregation core.

## Current state

- CloudStream plugin registration is wired through `UnifiedStreamPlugin` and `UnifiedStreamProvider`.
- The provider advertises movie, series, anime, Asian drama and live-TV types.
- The provider intentionally returns no search results until real, reviewed provider adapters are integrated. No placeholder sources or fabricated playback links are included.
- Provider concurrency and result normalization live under `src/main/kotlin/com/manmeet/unifiedstream/core`.

## Build

The project uses the official CloudStream Gradle plugin and CloudStream pre-release API stubs. Run the Gradle `build` task with JDK 17 or newer. The GitHub Actions build workflow will provide the first compilation proof; this source tree has not yet been compiled locally.
