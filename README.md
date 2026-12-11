# UnifiedStream

UnifiedStream is a single CloudStream repository entry backed by one combined plugin index, following the simple installation layout used by repositories such as Megix / CSX.

## Add to CloudStream

Use either manifest URL:

- CineStream-style manifest: `https://raw.githubusercontent.com/Manmeet07/UnifiedStream/main/CS.json`
- Standard manifest: `https://raw.githubusercontent.com/Manmeet07/UnifiedStream/main/repo.json`

Both manifests point to the same single index:

`https://raw.githubusercontent.com/Manmeet07/UnifiedStream/builds/plugins.json`

## What is in the catalogue?

The combined index merges plugin metadata from:

1. Phisher
2. Megix / CSX
3. CNC Verse
4. The native UnifiedStream extension

Entries are deduplicated by case-insensitive `internalName`. The highest version wins; source priority breaks version ties. Separate filtered indexes are also published for Entertainment and Live TV:

- `builds/entertainment/plugins.json`
- `builds/live-tv/plugins.json`

These filtered lists are supplemental; the CloudStream repository uses the single combined index.

## Native extension status

The native `UnifiedStream.cs3` package is an early proof of concept with an Internet Archive / Prelinger public-domain movie source. It is not yet equivalent to CineStream's multi-provider implementation. The repository catalogue can list upstream plugins together, but combining their scraper code into one native extension requires compatible source code and individual provider implementations.

## Build and publishing

- **Extension build:** manually run `Extension build` on the `kotlin-core` branch. It publishes `UnifiedStream.cs3` and `unifiedstream-plugin.json` to the `builds` branch.
- **Catalogue sync:** manually run `Sync UnifiedStream catalogues` on `main`, or let its six-hour schedule refresh the indexes.
- The catalogue workflow updates only JSON index files. It does not replace the `builds` branch or delete published extension packages.
- Neither workflow runs on every push.

