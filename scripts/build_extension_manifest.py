#!/usr/bin/env python3
"""Create a complete CloudStream plugin-list entry for UnifiedStream."""
import hashlib
import json
import sys
from pathlib import Path

package = Path(sys.argv[1])
jar = Path(sys.argv[2])
output = Path(sys.argv[3])
data = package.read_bytes()
jar_data = jar.read_bytes()
entry = {
    "iconUrl": "https://www.google.com/s2/favicons?domain=archive.org&sz=%size%",
    "jarFileSize": len(jar_data),
    "fileHash": "sha256-" + hashlib.sha256(data).hexdigest(),
    "apiVersion": 1,
    "repositoryUrl": "https://github.com/Manmeet07/UnifiedStream",
    "fileSize": len(data),
    "status": 1,
    "authors": ["Manmeet Singh"],
    "tvTypes": ["Movie"],
    "version": 1,
    "internalName": "UnifiedStream",
    "jarUrl": "https://raw.githubusercontent.com/Manmeet07/UnifiedStream/refs/heads/extension-releases/UnifiedStream.jar",
    "description": "Lightweight multi-provider CloudStream extension. First source: license-filtered Prelinger public-domain films.",
    "url": "https://raw.githubusercontent.com/Manmeet07/UnifiedStream/refs/heads/extension-releases/UnifiedStream.cs3",
    "name": "UnifiedStream",
    "jarHash": "sha256-" + hashlib.sha256(jar_data).hexdigest(),
}
output.write_text(json.dumps([entry], indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
print(f"Wrote {output} for {package.name} ({len(data)} bytes) and {jar.name} ({len(jar_data)} bytes)")
