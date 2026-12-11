# UnifiedStream

UnifiedStream is being developed in two stages:

1. **Current published catalogues** on the production branches aggregate upstream CloudStream plugin indexes from Phisher, CSX/Megix, and CNC Verse.
2. **Single-package migration** on the isolated `cinestream-foundation` branch uses CineStream as a Kotlin foundation and registers its metadata APIs and extractors from one UnifiedStream plugin entry point.

## Production catalogue

The existing `main` / `builds` catalogue flow remains unchanged. It publishes separate Entertainment and Live TV indexes and preserves upstream plugin packages. The index merger does not combine provider source code.

## CineStream foundation branch

The `cinestream-foundation` branch currently:

- Pins the CineStream source as a Git submodule at CSX commit `13903aa1c788a5cdd725b88d38bf2b9c1565a134`.
- Wires CineStream, Simkl, TMDB, provider settings, and extractor registrations into one UnifiedStream plugin module.
- Keeps TMDB and Simkl integrations disabled when their API keys are not configured.
- Uses the CSX-compatible Android Gradle Plugin, Kotlin, CloudStream Gradle plugin, and Gradle wrapper versions.
- Keeps the build workflow manual-only.

**This branch is experimental and has not yet passed a GitHub Actions build or CloudStream device test.** It is not published to the production `builds` branch.

### Build the migration branch

Clone with the CineStream submodule:

```bash
git clone --recurse-submodules --branch cinestream-foundation https://github.com/Manmeet07/UnifiedStream.git
cd UnifiedStream
gradle make makePluginsJson --no-daemon
```

Optional values may be supplied as environment variables or Gradle properties:

- `TMDB_KEY`
- `SIMKL_API`
- `CASTLE_KEY`
- `MOVIEBLAST_TOKEN`
- `MOVIEBLAST_API`
- `MOVIEBLAST_KEY`

Do not commit API keys or tokens. For CI, configure permitted public-client keys as repository Actions secrets. Missing keys default to empty; TMDB and Simkl APIs are skipped until configured.

**Credential warning:** values supplied through GitHub Actions secrets are embedded into the compiled `.cs3` package as BuildConfig constants. GitHub Secrets prevent them from being committed to source, but do not hide them from people who obtain the package. Only use API keys/tokens that their provider permits for public client-side distribution. Never use personal session tokens, account passwords, or private credentials; leave sensitive values blank.


See [docs/BUILDING.md](docs/BUILDING.md), [docs/CINESTREAM_MIGRATION.md](docs/CINESTREAM_MIGRATION.md), and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## Licensing

The CineStream submodule is stated by its upstream README to be GPL-3.0-or-later. The full licence text is included at `licenses/GPL-3.0-or-later.txt`. Preserve upstream attribution and comply with the corresponding-source requirements when distributing a derivative package.
