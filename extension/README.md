# UnifiedStream CloudStream extension

UnifiedStream is being built as one lightweight CloudStream extension with a common provider adapter contract.

## Integrated source

The first provider is **Prelinger Archive (Internet Archive)**.

- Searches only the Prelinger collection and requests items with a declared license.
- Displays only items whose per-item metadata explicitly identifies the Creative Commons Public Domain dedication/mark or CC0.
- Fetches item metadata only after a result is opened.
- Selects one MP4 file and passes its direct Internet Archive URL to CloudStream for playback.
- Does not scan providers or make network requests at plugin startup.

The Prelinger collection is not uniformly public domain. Items without one of the explicitly accepted license URLs are excluded. The source is based on Internet Archive's public search and metadata endpoints; see the [Internet Archive metadata documentation](https://internetarchive.readthedocs.io/en/stable/metadata.html) and [Prelinger Archive rights guidance](https://archivesupport.zendesk.com/hc/en-us/articles/360004715031-Prelinger-Archive).

## TV performance choices

- Search requests are bounded by a four-provider concurrency cap (hard maximum eight).
- Each provider search has an eight-second timeout and failure isolation.
- Search is lazy; no startup scraping, polling, background service, poster downloading or automatic refresh.
- Only a single compatible MP4 stream is resolved after the user opens a title.

## Build and validation

The project follows the current CloudStream extension build conventions. The GitHub Actions workflow is **manual-only** (workflow_dispatch); pushes and commits do not trigger it. Run it from the repository's Actions tab when you explicitly want a build.

The source has not yet been compiled or installed on a TV. Keep the plugin marked beta until a manual build and playback test succeed.
