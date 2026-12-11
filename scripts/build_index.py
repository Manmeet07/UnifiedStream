#!/usr/bin/env python3
"""Build two deduplicated CloudStream plugin indexes from upstream repositories."""
import json
import sys
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCES = json.loads((ROOT / "sources.json").read_text(encoding="utf-8"))["sources"]
TIMEOUT = 30
LIVE_TYPES = {"live", "livetv", "live tv", "tv live", "iptv", "tvchannel", "tv channel"}

def fetch_json(url):
    req = urllib.request.Request(url, headers={"User-Agent": "UnifiedStream-index-builder/1.0"})
    with urllib.request.urlopen(req, timeout=TIMEOUT) as response:
        return json.loads(response.read().decode("utf-8"))

def plugin_types(plugin):
    value = plugin.get("tvTypes", plugin.get("tv_types", []))
    if isinstance(value, str): value = [value]
    if not isinstance(value, list): value = []
    return {str(x).strip().casefold() for x in value if x is not None}

def dedupe(entries):
    selected = {}
    for item in entries:
        key = item["internalName"].strip().casefold()
        try: version = int(item.get("version", 0))
        except (TypeError, ValueError): version = 0
        rank = (version, -int(item.get("_priority", 999)))
        if key not in selected or rank > selected[key][0]:
            selected[key] = (rank, {k:v for k,v in item.items() if not k.startswith("_")})
    return sorted((v[1] for v in selected.values()), key=lambda x:x.get("name",x.get("internalName","")).casefold())

def main():
    entertainment, live, failures = [], [], []
    for source in SOURCES:
        try:
            entries = fetch_json(source["plugins"])
            if not isinstance(entries, list): raise ValueError("plugin index is not a JSON array")
            for entry in entries:
                if not isinstance(entry, dict) or not entry.get("url") or not entry.get("internalName"): continue
                item = dict(entry)
                item["_priority"] = int(source.get("priority",999))
                types = plugin_types(item)
                has_live = bool(types & LIVE_TYPES)
                if has_live: live.append(item)
                if not has_live or bool(types - LIVE_TYPES): entertainment.append(item)
            print(f'{source["name"]}: {len(entries)} upstream entries')
        except Exception as exc:
            failures.append({"name":source["name"],"error":str(exc)})
            print(f'WARNING: {source["name"]} failed: {exc}',file=sys.stderr)
    if not entertainment and not live:
        raise SystemExit("No upstream plugin metadata retrieved; refusing to publish empty indexes.")
    out_ent, out_live = dedupe(entertainment), dedupe(live)
    ent_dir, live_dir = ROOT/"builds"/"entertainment", ROOT/"builds"/"live-tv"
    ent_dir.mkdir(parents=True,exist_ok=True); live_dir.mkdir(parents=True,exist_ok=True)
    (ent_dir/"plugins.json").write_text(json.dumps(out_ent,indent=2,ensure_ascii=False)+"\n",encoding="utf-8")
    (live_dir/"plugins.json").write_text(json.dumps(out_live,indent=2,ensure_ascii=False)+"\n",encoding="utf-8")
    report = {"sources_configured":len(SOURCES),"sources_failed":failures,"entertainment_plugins":len(out_ent),"live_tv_plugins":len(out_live),"duplicates_removed_entertainment":len(entertainment)-len(out_ent),"duplicates_removed_live_tv":len(live)-len(out_live),"classification_note":"Live TV is detected from explicit tvTypes metadata; mixed-capability plugins are included in both lists."}
    (ROOT/"builds"/"build-report.json").write_text(json.dumps(report,indent=2)+"\n",encoding="utf-8")
    print(json.dumps(report,indent=2))

if __name__ == "__main__": main()
