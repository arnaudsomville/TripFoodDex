# Changelog

## 0.7.1
- Made gallery photo import more robust with the system GetContent picker, ImageDecoder (handles HEIC/EXIF orientation on Android 9+) and a clear error toast if an image cannot be imported.
- Show the installed app version in the header and profile screen, and confirm successful photo imports with a toast.

## 0.7.0
- Added real food and drink photographs for all 498 catalogue entries (487 unique offline images sourced from Wikimedia Commons / Wikipedia).
- Replaced the nine generated Peru images with real photographs.
- Added per-image author, licence and source metadata: `assets/ASSET_SOURCES.md`, `data/photo_sources.json` and in-APK `PHOTO_CREDITS.txt`.
- Added unit-test coverage that every catalogue entry has artwork.

## 0.6.1
- Added gallery photo selection (system photo picker) with downscaling and automatic EXIF rotation.
- Improved readability: larger text, stronger contrast, clearer cards/navigation/dialog and system-bar insets handling.
- CI builds now use a persistent signing key stored in GitHub Actions secrets, so local data (collection, prices, notes and photos) is preserved across app updates.

## 0.6.0
- Adopted the Carnet Explorer visual identity: illustrated red field journal, culinary discovery pages and world map.
- Replaced the Android launcher icon and in-app header mark with the new TripFoodDex artwork.


## 0.3.0
- Added nine generated Peru food photographs and in-app artwork rendering.
- Personal tasting photos now appear in cards and detail screens.
- Corrected Peru price display to PEN (`S/`) with starter ceiling values.
- Added JSON catalogue mirror, unit tests, architecture and release documentation.
- Added Java 17 compile settings, release minification config and CI unit-test step.
- Disabled automatic backup to avoid backing up photo paths without their private photo files.

## 0.2.0
- Added Peru, Finland and Italy catalogue entries.
- Added CI build workflow and local build helper.

## 0.4.0
- Expanded Portugal from 4 to 69 specialties.
- Added petiscos, seafood, street food, charcuterie, cheeses, regional pastries, coffee, soft drinks, beer, wines and spirits.
- Added regional metadata and explicit price-ceiling caveat.

## 0.5.0 - International catalogue expansion

- Expanded all 12 non-Portuguese countries to at least 30 specialties each.
- Added regional street food, snacks/petiscos, main dishes, desserts, drinks, cheeses and charcuterie where culturally relevant.
- Added local currency and editorial price ceiling fields.
- Synchronized JSON catalogue and Kotlin runtime catalogue.

- Added culture-specific browse filters: Tapas, Aperitivo, Meze and Izakaya.
- Updated Android app version to 0.5.0 / versionCode 5.
