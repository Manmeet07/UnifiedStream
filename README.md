# UnifiedStream

One GitHub project publishing two CloudStream catalogues:

1. **UnifiedStream — Entertainment:** Movies, TV shows, anime and Asian dramas.
2. **UnifiedStream — Live TV:** TV channels and live feeds.

Both catalogues aggregate plugin indexes from Phisher, Megix / CSX and CNC Verse.

## How it works

- GitHub Actions checks upstream indexes every six hours.
- `scripts/build_index.py` downloads each upstream `plugins.json`.
- Plugin entries are deduplicated by case-insensitive `internalName`.
- Highest numeric version wins; source priority breaks ties (Phisher, then Megix, then CNC).
- Live TV classification uses explicit `tvTypes` metadata (`Live`, `Live TV`, `IPTV`, etc.).
- Mixed-capability plugins appear in both catalogues.
- Generated indexes are published to the `builds` branch.

Plugins without an explicit Live TV type remain in Entertainment rather than being guessed to be live sources. Review `builds/build-report.json` and upstream metadata if a provider is missing from Live TV.

## Setup

1. Enable GitHub Actions and allow workflow write access if repository policy requires it.
2. Run **Actions → Sync UnifiedStream catalogues → Run workflow**.
3. Add this manifest in CloudStream:

   `https://raw.githubusercontent.com/Manmeet07/UnifiedStream/refs/heads/main/repo.json`

## Important: aggregator vs multi-provider extension

These are two separately indexed plugin catalogues, not compiled Kotlin providers. The project preserves upstream extension packages and URLs. A true single multi-provider extension needs separately implemented, compatible Kotlin adapters and permission/licence review. The index merger does not merge scraper code or force providers to run in parallel.

## Updating sources

Edit `sources.json` to change upstream plugin-list URLs or priorities. The scheduled workflow refreshes indexes every six hours; manual workflow dispatch is also available.
