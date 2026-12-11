#!/usr/bin/env python3
"""Create a CloudStream plugin-list entry for the built UnifiedStream package."""
import hashlib
import json
import sys
from pathlib import Path

package = Path(sys.argv[1])
output = Path(sys.argv[2])
data = package.read_bytes()
entry = {
    "url": "https://raw.githubusercontent.com/Manmeet07/UnifiedStream/refs/heads/extension-releases/UnifiedStream.cs3",
    "status": 3,
    "version": 1,
    "name": "UnifiedStream",
    "internalName": "UnifiedStream",
    "authors": ["Manmeet Singh"],
    "description": "Lightweight multi-provider CloudStream extension. First source: license-filtered Prelinger public-domain films.",
    "fileSize": len(data),
    "repositoryUrl": "https://github.com/Manmeet07/UnifiedStream",
    "language": "en",
    "tvTypes": ["Movie"],
    "apiVersion": 1,
    "fileHash": "sha256-" + hashlib.sha256(data).hexdigest(),
}
output.write_text(json.dumps([entry], indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
print(f"Wrote {output} for {package.name} ({len(data)} bytes)")
