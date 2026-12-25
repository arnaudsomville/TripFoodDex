# TripFoodDex Android

TripFoodDex is an offline-first Android food-travel collection app. The visual language is an original creature-collection / Pokédex-inspired design; it does not use Pokémon artwork, names, or trademarks. The app identity is **Carnet Explorer**, an illustrated red field journal for collecting food discoveries around the world.

## Project status

**Source snapshot: 0.4.0.** This is a substantial starter implementation, not a Play Store-certified release. It has not been compiled in this environment because Android SDK / Gradle are not installed here. The included GitHub Actions workflow compiles and runs unit tests on a hosted Android build runner. Review the build result before installing or distributing an APK.

## Included functionality

- Native Kotlin + Jetpack Compose application.
- Offline catalogue with 498 specialties across 13 countries, including 69 Portuguese entries.
- Search and category filters.
- Street-find (`SF`) marker.
- Suggested editorial price ceiling, paid price and tasting notes.
- Camera capture stored in app-private storage, linked to a specialty.
- Local persistence using SharedPreferences.
- Collection and country progress screen.
- Real food photography for every catalogue entry (498 specialties, 487 unique image files) sourced from Wikimedia Commons with licence attribution in `assets/ASSET_SOURCES.md` and packed for offline use.
- Photo credits also bundled inside the APK (`assets/PHOTO_CREDITS.txt`, generated from `data/photo_sources.json`).

## Portugal catalogue coverage

Portugal now has 69 entries covering main dishes, seafood, street food, dedicated petiscos / aperitif plates, charcuterie, cheeses, pastries, soft drinks, coffee, beer, wine and spirits. Regional labels are included in `data/catalog.json`. Price ceilings are editorial guideposts, not live verified prices.

## Requested country coverage

- **Peru:** Anticuchos, Ceviche, Picarones, Lomo Saltado, Causa Limeña, Papa a la Huancaína, Chicha Morada, Suspiro a la Limeña, Rocoto Relleno.
- **Finland:** Karjalanpiirakka, Korvapuusti, Lohikeitto, Poronkäristys, Leipäjuusto, Salmiakki, Lihapiirakka, Runebergintorttu.
- **Italy:** Arancini, Supplì, Cacio e Pepe, Pizza al Taglio, Cannoli Siciliani, Gelato Artigianale, Espresso, Porchetta, Focaccia Genovese.

The machine-readable catalogue is `data/catalog.json`; the current Android app runtime catalogue is compiled from `app/src/main/java/com/tripfooddex/app/MainActivity.kt`. Both are synchronized in this release. The complete country-by-country list is in `docs/COUNTRY_CATALOGUE.md`.

## Build requirements

- JDK 17
- Gradle 8.9
- Android SDK Platform 35 and Build Tools 35.0.0
- Android Gradle Plugin 8.7.3 / Kotlin 2.0.21 (pinned in Gradle files)

### Local build

```bash
sdkmanager 'platform-tools' 'platforms;android-35' 'build-tools;35.0.0'
export ANDROID_HOME="$HOME/Android/Sdk" # adjust to your SDK path
make build
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

To run tests: `gradle --no-daemon testDebugUnitTest`.

### Build using GitHub Actions

1. Create a GitHub repository and push the contents of this folder.
2. Open **Actions → Build Android APK → Run workflow**.
3. Wait for `testDebugUnitTest` and `assembleDebug` to complete.
4. Download the `TripFoodDex-debug-apk` artifact from the workflow run.

The workflow uses a hosted Ubuntu runner, JDK 17, Android SDK 35 and Gradle 8.9.

## Important limitations / production work remaining

1. **Images:** all 498 entries now have real Wikimedia Commons photos. They are free/open-licensed (mostly CC BY / CC BY-SA) and require the bundled attribution; verify any share-alike obligations before a public store release.
2. **Prices:** all price ceilings are rough editorial starter values, not verified live prices. Every country now uses its local currency symbol (€, ¥, MX$, S/, ₺, ₹, ฿ or ₩). The ceilings still require local verification and regional calibration before a public release.
3. **Persistence:** user data is currently stored in SharedPreferences. A production release should migrate to Room, add export/import and robust photo lifecycle management.
4. **Photo capture:** camera intent capture is implemented; add tests on a range of OEM camera apps and handle interrupted capture / disk cleanup.
5. **Map, trips, favourites, localization, accessibility, analytics and crash reporting** are not implemented yet.
6. **Release signing:** no keystore is included. Configure a private signing key through CI secrets; never commit a keystore or passwords.
7. **QA:** run unit tests, physical-device tests, accessibility checks, privacy review and Play Console policy checks before publishing.

## Repository layout

```text
app/                 Android application source and resources
data/catalog.json    Human-/machine-readable catalogue mirror
docs/                Architecture and release notes
assets/              Asset provenance notes
scripts/             Local build helper
.github/workflows/   Hosted APK build
```


## Expanded international catalogue (v0.5)

The catalogue now contains 498 entries across 13 countries.

- Finland: 39 specialties
- France: 35 specialties
- Greece: 35 specialties
- India: 35 specialties
- Italy: 43 specialties
- Japan: 34 specialties
- Mexico: 36 specialties
- Peru: 35 specialties
- Portugal: 69 specialties
- South Korea: 34 specialties
- Spain: 35 specialties
- Thailand: 33 specialties
- Türkiye: 35 specialties

Price ceilings are editorial orientation values, not live verified market prices. Currency is stored per item.

## Category conventions

- Portugal uses Petiscos for its shared small plates.
- Spain uses Tapas; Italy uses Aperitivo; Greece and Türkiye use Meze; Japan uses Izakaya for bar-style small plates.
- Street food, snacks, main dishes, desserts, drinks, cheese and charcuterie remain separately filterable where represented.
- Countries are not forced to have a category that is not culturally representative.
