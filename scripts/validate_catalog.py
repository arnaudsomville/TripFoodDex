#!/usr/bin/env python3
"""Validate the human-maintained JSON catalogue and its local image assets."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CATALOG = ROOT / "data" / "catalog.json"
ASSETS = ROOT / "app" / "src" / "main" / "res" / "drawable-nodpi"

payload = json.loads(CATALOG.read_text(encoding="utf-8"))
items = payload.get("specialties", [])
ids = [item.get("id") for item in items]
assert len(items) >= 40, f"Catalogue too small: {len(items)}"
assert len(ids) == len(set(ids)), "Duplicate specialty IDs"
assert all(item.get("name") and item.get("country") for item in items), "Missing name/country"
assert all(float(item.get("price_ceiling", -1)) >= 0 for item in items), "Invalid price ceiling"
for country in ("Peru", "Finland", "Italy"):
    assert country in {item["country"] for item in items}, f"Missing requested country: {country}"
for item in items:
    artwork = item.get("artwork")
    if artwork:
        path = ASSETS / f"{artwork}.webp"
        assert path.is_file(), f"Missing artwork for {item['id']}: {path}"
print(f"OK: {len(items)} specialties, {len(set(item['country'] for item in items))} countries")
