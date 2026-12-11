# UnifiedStream — CineStream-based migration plan

## Status

This branch is the migration workspace. The existing `main`, `builds`, and `kotlin-core` branches remain untouched.

The intended foundation is the CineStream module in [SaurabhKaperwan/CSX](https://github.com/SaurabhKaperwan/CSX/tree/master/CineStream), distributed under GPL-3.0-or-later according to the upstream repository. Preserve its copyright notices, attribution, and corresponding-source obligations in any derivative distribution.

## Target architecture

- **Metadata/discovery:** retain CineStream's TMDB-backed metadata flow and its existing Simkl integration where credentials and upstream services are available.
- **Provider execution:** retain the provider registry pattern; every provider gets a stable key, display name, supported media types, enable/disable state, and a bounded execution path.
- **Source adapters:** port source implementations from Phisher, CSX, and CNC Verse only when source code and licence terms permit. A `plugins.json` entry is only install metadata and is not an implementation that can be linked into another plugin.
- **Extractors:** reuse compatible extractor code with attribution and deduplicate extractor registrations.
- **Live TV:** implement as a separate provider group and home-page section; do not mix channel entries into movie/series metadata.
- **TV performance:** default to bounded concurrency, avoid parallel fan-out across every provider, lazy-load artwork/details, and keep provider settings granular.

## Integration rules

1. Keep a source/provenance record for each imported adapter.
2. Do not copy API keys, user tokens, cookies, or private credentials from upstream repositories.
3. Make optional integrations fail gracefully when a key or service is unavailable.
4. Normalize results by stable IDs (IMDb/TMDB/TVDB/MAL/Anilist where available), then title/year as a fallback.
5. Never merge providers merely because their display names match; use stable source IDs and explicit compatibility checks.
6. Keep the build manual-only until the migrated extension passes compilation and device testing.

## Source repositories

- CineStream foundation: https://github.com/SaurabhKaperwan/CSX/tree/master/CineStream
- Phisher extensions: https://github.com/phisher98/cloudstream-extensions-phisher
- CSX / Megix extensions: https://github.com/SaurabhKaperwan/CSX
- CNC Verse: https://github.com/NivinCNC/CNCVerse-Cloud-Stream-Extension

## Milestones

- [ ] Pin and audit the CineStream baseline, licence, build toolchain, and required configuration.
- [ ] Make the CineStream baseline build as the UnifiedStream package without changing provider behavior.
- [ ] Preserve metadata, discovery, settings, and extractor behavior.
- [ ] Port and test compatible source adapters one family at a time.
- [ ] Add a separate Live TV provider group.
- [ ] Add source health reporting and duplicate normalization.
- [ ] Test on CloudStream 4.9.1 and a low-memory Android TV device before release.

## Important distinction

The current catalogue aggregator can continue to publish upstream plugin indexes, but it does not turn those separate plugins into one Kotlin extension. A true single-package build requires source-level integration and testing; this document does not claim that integration is already complete.
