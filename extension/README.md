# UnifiedStream extension core

This directory contains the Kotlin runtime core scaffold. It is intentionally separate from the existing JSON catalogue aggregator.

The adapter contract, bounded search coordinator, lightweight result model, and deduplicator are in place. CloudStream API wiring and the Gradle build configuration are the next integration task; this scaffold is not yet a buildable/installable plugin.

See [architecture](../../docs/ARCHITECTURE.md) and [TV performance requirements](../../docs/TV_PERFORMANCE.md).
