# Architecture notes

## Current implementation

- Single-activity Compose UI in `MainActivity.kt`.
- Static starter catalogue compiled into the app. `data/catalog.json` is a mirrored export for review and future migration.
- `SharedPreferences` stores captured IDs, image paths, paid prices and tasting notes.
- User photos are stored in `filesDir/photos` and shared with the camera app via AndroidX `FileProvider`.
- All catalogue and collection operations work offline.

## Recommended production evolution

1. Move catalogue models and repository into `data/` package.
2. Use Room for foods, tasting events, trips, saved prices and photo metadata.
3. Store photos as app-private files with UUID filenames; add thumbnail generation and deletion.
4. Introduce a migration from SharedPreferences to Room.
5. Add a country/currency data model and localized price ranges with source + last-reviewed date.
6. Add OpenStreetMap-based map screen only after location consent and manual place editing are implemented.
7. Add import/export (JSON + photo archive) so users own their collection.
8. Add UI tests and screenshot tests on API 26, 29, 33 and 35.
