# FontBox

Android font manager — import TTF/OTF/WOFF/WOFF2 files (individually or from a zip), move them into a folder you choose, auto-import new downloads, preview them live as colorful specimen cards, pair fonts in a Playground sandbox, organize them into Collections, and clean up duplicates. A native Kotlin/Compose port of a "Font Keeper" web app.

> **Read `CLAUDE.md` first** — it's the locked tech-stack/workflow contract for this repo. This README is the state-of-the-project handover doc.

## Stack

| Layer | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose (Material 3) |
| Architecture | MVVM |
| Navigation | Jetpack Navigation Compose — type-safe `@Serializable` routes, persistent bottom nav (Library / Playground / Collections / Settings) |
| Async / state | Coroutines + StateFlow |
| Local data | Room (font + collection metadata, v3 schema) + DataStore (folder, auto-import, theme mode, default specimen text) + app-internal cache (font binaries for rendering) + user-picked SAF folder (canonical copies) |
| Background work | WorkManager: daily orphan-file cleanup, ~15 min Downloads watcher (auto-import) |
| DI | Hilt |
| Build | Gradle Kotlin DSL |
| Tests | JUnit4, MockK, Compose UI tests |

## Module layout

```
app/src/main/java/com/abhim5yu/fontbox/
  data/local/        Room entities (Font, Collection) + DAOs + database (v3)
  data/repository/    FontRepository, CollectionRepository, SettingsRepository (DataStore: folder, auto-import, theme, default text)
  di/                 Hilt modules
  worker/             FontMaintenanceWorker (orphan cleanup), DownloadsWatcherWorker (auto-import)
  ui/theme/           Material 3 tokens, rotating pastel card-hue palette (CardPalette.kt), ThemeViewModel (light/dark/system)
  ui/components/      Shared BentoCard
  ui/navigation/      NavHost with persistent bottom bar + type-safe routes
  ui/fontlist/        Library tab: specimen-card grid (rotating pastel colors, live font rendering), specimen text/size controls, +Add (files or zip), search, sort/favorites via plain dropdown (no pill filters)
  ui/detail/          Full glyph-sheet preview for one font
  ui/playground/      Font-pairing sandbox: heading/body font pickers, line-height/letter-spacing/variable-weight sliders
  ui/collections/     Collections list + detail (add/remove fonts via checklist dialog)
  ui/settings/        Theme mode, default specimen text, storage total, folder picker, zip import, auto-import toggle, duplicate scan/remove
```

Fonts are picked with `ACTION_OPEN_DOCUMENT` (no storage permission needed on API 26+), hashed (SHA-256) for duplicate detection, cached in app-private storage for rendering via `androidx.compose.ui.text.font.Font(File)`, and — if a folder has been chosen in Settings — also written there as the canonical, user-browsable copy. Collections store font IDs denormalized as a comma-joined string on the collection row (v1 tradeoff for simplicity; normalize into a proper cross-ref table if collections need to scale or query from the font side later).

**Known scoped-storage limit:** the Downloads auto-import worker sees other apps' downloads on Android 12L and below via `READ_EXTERNAL_STORAGE`, and on Android 11+ only once the user grants "All files access" (`MANAGE_EXTERNAL_STORAGE`) in Settings — a sensitive permission, fine for GitHub Releases distribution but a Play Store blocker without a qualifying use case.

## Build & test locally

```
gradle assembleDebug
gradle testDebugUnitTest
gradle connectedAndroidTest   # needs a device/emulator
```

(No Gradle wrapper jar is committed — CI provisions Gradle directly via `gradle/actions/setup-gradle`.)

## CI/CD

- **`.github/workflows/build.yml`** — unit tests + debug APK on every push/PR to `main`.
- **`.github/workflows/release.yml`** — on every push to `main`: builds debug + release APKs (release is signed if `KEYSTORE_BASE64`/`KEYSTORE_PASSWORD`/`KEY_ALIAS`/`KEY_PASSWORD` secrets are set, unsigned otherwise — never hard-fails the run over missing secrets) and publishes both to a new GitHub Release.

## Status

v1.3.0 — major UI/feature pass:
- **Library** redesigned to match a specimen-card mockup: rotating pastel card colors (dark-mode aware, 6-hue palette keyed by font ID), live per-card font rendering, specimen text + size stepper controls, `+Add` button (font files or zip) and search icon in the top bar, pill-style category filters removed in favor of a plain sort/favorites dropdown.
- New persistent bottom navigation: **Library / Playground / Collections / Settings**, hidden on detail screens.
- New **Playground** screen: pick a heading font and a body font from your library, adjust line height / letter spacing / variable weight sliders, see a live paired preview.
- New **Collections** feature: create named collections, add/remove fonts via a checklist dialog. Room bumped to v3 (`CollectionEntity`, `fallbackToDestructiveMigration()` — still pre-release, no shipped data to preserve).
- **Settings** gained: theme mode (System/Light/Dark, applied app-wide via `ThemeViewModel`), a default specimen text field (seeds Library's specimen text), and a storage-used total. Folder picker, zip import, auto-import toggle (incl. All-files-access flow), and duplicate scan/remove all carried over unchanged.
- Everything from v1.2.0 (zip import, move-to-folder, duplicate detection, Downloads watcher, type-safe nav, CI/release workflows) still in place.

**Not yet built**: Backup & Restore (SAF export/import of the whole library) — CLAUDE.md §6. Nothing verified on a physical device yet; this is a large change (7 pushes) with no confirmed-green run underneath it — **check the Actions tab before assuming it compiles**, and send the log/error from whichever step is red rather than a screenshot of the run list, so the exact line can be fixed instead of guessed at.

## AI handover notes

If you're an AI picking this project back up: **read `CLAUDE.md` first**, then this README. Check the most recent Actions run before assuming the project compiles. When you ship a change, bump `versionCode`/`versionName` in `app/build.gradle.kts`, update the **Status** section above, and keep this file in sync with what's actually in the repo.
