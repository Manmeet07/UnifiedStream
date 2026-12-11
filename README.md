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
- The generated indexes are published to the `builds` branch.

Plugins without an explicit Live TV type are retained in Entertainment rather than guessed to be live sources. Review the generated `builds/build-report.json` and upstream metadata when a provider is missing from Live TV.

## Setup

1. Create a public GitHub repository named `UnifiedStream`.
2. Upload these files to the `main` branch.
3. Replace `YOUR_GITHUB_USERNAME` in `repo.json` with your GitHub username.
4. Enable GitHub Actions and allow workflow write access if repository policy requires it.
5. Run **Actions → Sync upstream CloudStream indexes → Run workflow**.
6. Add this repository manifest in CloudStream:

   `https://raw.githubusercontent.com/YOUR_GITHUB_USERNAME/UnifiedStream/refs/heads/main/repo.json`

## Important: aggregator vs multi-provider extension

These are two separately indexed plugin catalogues, not two compiled Kotlin providers. This project preserves upstream extension packages and URLs. A true single multi-provider extension needs separately implemented, compatible Kotlin adapters for each provider and permission/licence review. The index merger does not merge scraper code or force providers to run in parallel.

## Updating sources

Edit `sources.json` to change upstream plugin-list URLs or source priority. The scheduled workflow refreshes the generated indexes every six hours. Manual workflow dispatch is also available.
