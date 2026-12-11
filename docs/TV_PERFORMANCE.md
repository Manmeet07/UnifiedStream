# Android TV performance requirements

- Do no network work while the plugin is being registered.
- Instantiate provider adapters lazily on search.
- Keep provider search concurrency at four by default and never above eight.
- Apply an eight-second timeout to each provider search and isolate provider failures.
- Do not start background polling, automatic refresh, animations or media downloads.
- Fetch detail metadata only after a user selects a result.
- Resolve a single direct stream only after playback is requested.
- Avoid retaining raw HTML or large API payloads after parsing.

## Current proof of concept

The first adapter searches only Internet Archive's Prelinger collection and filters by per-item Public Domain/CC0 license metadata. It returns compact search records, then fetches metadata and selects one MP4 only when the title is opened.

## TV test checklist

- [ ] Install and launch on Android TV.
- [ ] Confirm plugin registration makes no network requests.
- [ ] Search a known Prelinger title and confirm only explicitly licensed items appear.
- [ ] Open a result and confirm detail metadata loads.
- [ ] Play the selected MP4 and test seeking/resume.
- [ ] Confirm an item without an accepted license is rejected.
- [ ] Confirm a failed provider request does not crash CloudStream.
- [ ] Measure search latency and memory use on a low-end TV device.
