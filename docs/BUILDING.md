# Building UnifiedStream

The extension build is intentionally manual-only.

## Build locally

Use JDK 17 and Gradle 9.3.1 (the repository does not include a Gradle wrapper script):

```bash
gradle make makePluginsJson --no-daemon
```

The CineStream source is a pinned Git submodule. Clone with submodules enabled:

```bash
git clone --recurse-submodules --branch cinestream-foundation https://github.com/Manmeet07/UnifiedStream.git
```

## Optional API configuration

Set any available values as environment variables or Gradle properties:

- `TMDB_KEY`
- `SIMKL_API`
- `CASTLE_KEY`
- `MOVIEBLAST_TOKEN`
- `MOVIEBLAST_API`
- `MOVIEBLAST_KEY`

The build defaults missing values to empty strings. TMDB and Simkl providers are skipped when their respective keys are absent. Do not commit keys or tokens to the repository.

For GitHub Actions, add optional values under repository Settings → Secrets and variables → Actions → New repository secret. The manual workflow passes them to Gradle as environment variables.

## Current verification status

The source wiring and build configuration are committed, but the workflow has not been run. A successful compile and Android device test are still required before installing this package.
