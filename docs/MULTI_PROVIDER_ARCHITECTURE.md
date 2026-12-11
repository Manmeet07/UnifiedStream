# UnifiedStream Multi-Provider Extension Architecture

## Status

Design baseline for the native Kotlin extension. The existing catalogue aggregator remains unchanged on `main`.

## Product goals

- One CloudStream extension that can query multiple compatible providers.
- Broad, clearly-labelled coverage: movies, series, anime, Asian drama and live TV.
- TV-first responsiveness on low- and mid-range Android TV hardware.
- Provider failures must not prevent healthy providers from returning results.
- Playback remains integrated with CloudStream's normal load and extractor flow.

## Non-goals

- Do not download or mirror provider catalogues at app startup.
- Do not run continuous background polling.
- Do not bundle a browser engine, database server, analytics SDK or large UI framework.
- Do not copy provider implementation code without checking its licence and compatibility.
- Do not bypass authentication, paywalls, DRM, geo-controls or other access restrictions.

## Proposed runtime flow

1. Initialise the small provider registry only.
2. On a user search, select providers relevant to the requested content type.
3. Run eligible providers with a bounded concurrency limit (initial target: 3).
4. Apply per-provider timeouts and isolate errors.
5. Convert results into a compact common result model.
6. Deduplicate by stable provider/content identifiers where available, with conservative title/year matching as a fallback.
7. Return results as providers finish; do not wait indefinitely for the slowest provider.
8. Resolve the selected item's provider-specific page data only when the user opens it.
9. Resolve stream links only when playback is requested.

## Provider adapter contract

Each adapter should declare:
- Stable provider ID and display name.
- Supported content types and languages.
- Whether search, home-page browsing and live-channel listing are supported.
- A lightweight search operation returning common result records.
- A load operation that returns the details required by CloudStream.
- A link-resolution operation invoked only for playback.

Adapters must not start work in their constructor. Network work is on-demand.

## Common result model

Keep result records small:
- provider ID
- provider content ID
- title
- content type
- optional year
- optional poster URL
- optional language
- opaque provider page key

Avoid storing full HTML documents, image bitmaps, extractor responses or duplicate metadata in the aggregator.

## TV and low-memory constraints

- Initial maximum concurrent provider requests: 3; make it easy to tune.
- Search only after explicit user input or CloudStream's search invocation.
- No startup prefetch across all providers.
- No polling or background refresh service.
- Keep posters as URLs and let CloudStream handle image loading/caching.
- Bound result counts and avoid unbounded in-memory collections.
- Cache only small metadata/results with a short TTL; never cache video bytes.
- Do not create custom navigation UI unless CloudStream's provider API requires it.
- Use cancellation and timeouts so leaving a screen stops unnecessary work.

## Trust, licensing and source review

Before adding an adapter, record:
- upstream repository and exact source path
- source licence and attribution requirements
- provider website/API terms and permitted use
- whether the source is public and accessible without bypassing controls
- current CloudStream API compatibility
- a repeatable test for search, load and playback

A catalogue entry is not proof that its Kotlin implementation is licensed for reuse or that its source is reliable. Prefer a clean-room adapter against a documented, permitted endpoint when reuse rights are unclear.

## Delivery sequence

1. Verify current CloudStream plugin template and API.
2. Add a minimal buildable extension module and CI.
3. Implement the common result model and bounded coordinator.
4. Add one permitted, stable provider as a proof of concept.
5. Verify search, load, link resolution, cancellation and TV performance.
6. Add providers one at a time, with licence and compatibility review.
7. Publish a separate extension package/index only after successful builds and tests.

## Acceptance checks

- One provider timing out does not block results from other providers.
- A search does not initialise or contact unrelated providers.
- Leaving/cancelling a search cancels outstanding work.
- Result count and concurrency remain bounded.
- No network activity occurs periodically in the background.
- Playback works through CloudStream's normal player integration.
- Build and smoke tests pass before release.
