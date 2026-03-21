#!/usr/bin/env python3
"""
Verify API markdown docs under docs/api stay in sync with _registry.json.

Usage (from repository root):
    python docs/api/scripts/verify_api_docs.py

Exit code 0 = all checks passed; non-zero = missing file or missing token in doc.
"""
from __future__ import annotations

import json
import sys
from pathlib import Path


def main() -> int:
    script_path = Path(__file__).resolve()
    docs_api = script_path.parent.parent
    registry_path = docs_api / "_registry.json"

    if not registry_path.is_file():
        print(f"ERROR: registry not found: {registry_path}", file=sys.stderr)
        return 2

    data = json.loads(registry_path.read_text(encoding="utf-8"))
    entries = data.get("entries", [])
    errors: list[str] = []

    for entry in entries:
        rel = entry.get("doc")
        tokens = entry.get("tokens", [])
        if not rel or not tokens:
            errors.append(f"Invalid registry entry (missing doc/tokens): {entry!r}")
            continue
        doc_path = docs_api / rel
        if not doc_path.is_file():
            errors.append(f"Missing doc file: {rel}")
            continue
        text = doc_path.read_text(encoding="utf-8")
        for t in tokens:
            if t not in text:
                errors.append(f"{rel}: missing token {t!r}")

    if errors:
        print("API docs verification FAILED:\n", file=sys.stderr)
        for e in errors:
            print(f"  - {e}", file=sys.stderr)
        return 1

    print(f"OK: {len(entries)} registry entries verified under {docs_api}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
