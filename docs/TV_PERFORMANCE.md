# TV performance requirements

UnifiedStream is a network-light extension, not a background service.

- Provider adapters are initialised lazily; no provider scraping at plugin startup.
- Search concurrency is bounded (default 4, hard maximum 8).
- Each provider request has a timeout and isolated failure handling.
- Search results are reduced to small metadata objects; raw response bodies are not retained.
- No polling, analytics loop, auto-refresh, or background prefetch.
- Posters are handed to CloudStream as URLs; the extension does not download or resize images.
- Playback URLs are resolved only after the user selects a result.
- Live TV remains a separate content category and is not queried during movie/series searches.

Performance checks before release:
1. Cold-start and idle memory on Android TV.
2. Search latency with 1, 4, and 8 enabled adapters.
3. Memory after repeated searches.
4. D-pad navigation while search results populate.
5. Slow/offline provider behaviour.
