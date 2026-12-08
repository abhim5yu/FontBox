# FontBox

Android font manager — import TTF/OTF/WOFF/WOFF2 files (individually or from a zip), move them into a folder you choose, auto-import new downloads, preview them live, favorite, rename, delete, search, and clean up duplicates. A native Kotlin/Compose port of a "Font Keeper" PWA.

> **Read `CLAUDE.md` first** — it's the locked tech-stack/workflow contract for this repo. This README is the state-of-the-project handover doc.

## Stack

| Layer | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose (Material 3) |
| Architecture | MVVM |
| Navigation | Jetpack Navigation Compose — type-safe `@Serializable` routes |
| Async / state | Coroutines + StateFlow |
| Local data | Room (font metadata, v2 schema) + DataStore (settings: picked folder, auto-import toggle) + app-internal cache (font binaries for rendering) + user-picked SAF folder (canonical copies) |
| Background work | WorkManager: daily orphan-file cleanup, ~15 min Downloads watcher (auto-import) |
| DI | Hilt |
| Build | Gradle Kotlin DSL |
| Tests | JUnit4, MockK, Compose UI tests |

## Module layout

```
app/src/main/java/com/abhim5yu/fontbox/
  data/local/        Room entity + DAO + database (v2: contentHash, folderUri)
  data/repository/    FontRepository (import incl. zip, move-to-folder, duplicate detection), SettingsRepository (DataStore)
  di/                 Hilt modules
  worker/             FontMaintenanceWorker (orphan cleanup), DownloadsWatcherWorker (auto-import)
  ui/theme/           Material 3 color/type/shape tokens (flat Bento style)
  ui/components/      Shared BentoCard
  ui/navigation/      NavHost + type-safe routes (FontList, FontDetail, Settings)
  ui/fontlist/        Main screen: hero stats, live preview, search/sort/filter, font grid
  ui/detail/          Full glyph-sheet preview for one font
  ui/settings/         Folder picker, zip import, auto-import toggle, duplicate scan/remove
```

Fonts are picked with `ACTION_OPEN_DOCUMENT` (no storage permission needed on API 26+), hashed (SHA-256) for duplicate detection, cached in app-private storage for rendering via `androidx.compose.ui.text.font.Font(File)`, and — if a folder has been chosen in Settings — also written there as the canonical, user-browsable copy.

**Known scoped-storage limit:** the Downloads auto-import worker can only see other apps' downloads on Android 12L and below (`READ_EXTERNAL_STORAGE`, `maxSdkVersion=32`). Android 13+ has no non-sensitive permission for that; see the doc comment on `DownloadsWatcherWorker`.

## Build & test locally

```
gradle assembleDebug
gradle testDebugUnitTest
gradle connectedAndroidTest   # needs a device/emulator
```

(No Gradle wrapper jar is committed — CI provisions Gradle directly via `gradle/actions/setup-gradle`. Run `gradle wrapper --gradle-version 8.9` once locally to generate `./gradlew` if you prefer it.)

## CI/CD

- **`.github/workflows/build.yml`** — runs on every push/PR to `main`: unit tests + debug APK, uploaded as a build artifact.
- **`.github/workflows/release.yml`** — runs on every push to `main`: builds a debug APK always, and a release APK (signed if `KEYSTORE_BASE64` / `KEYSTORE_PASSWORD` / `KEY_ALIAS` / `KEY_PASSWORD` repo secrets are set, unsigned otherwise), then publishes both as a new GitHub Release.

Grab the latest APK from the repo's **Releases** page, or from the **Actions** tab (build artifact) for a specific run.

## Status

v1.1.0 — added: zip import (`FontRepository.importZip`), move-to-picked-folder on import (SAF tree, `SettingsRepository`), content-hash duplicate detection + one-tap removal, a `DownloadsWatcherWorker` that auto-imports new font downloads roughly every 15 min (with the Android 13+ scoped-storage caveat noted above), and a new Settings screen wiring all of it together. Room bumped to schema v2 with `fallbackToDestructiveMigration()` (pre-release, no user data yet — **replace with a real migration before this ships with existing installs**). v1.0.1's core flow (import/preview/favorite/rename/delete/search/sort/filter), type-safe nav routes, Hilt DI, CI build + release workflows all still in place. **Not yet built**: Backup & Restore (SAF export/import of the whole library), in-app GitHub update checker (CLAUDE.md §6–7). Nothing verified on a physical device yet — this is the first change shipped without a prior CI green run to build on (see note below).

**Outstanding from last session:** before this change, the project had a real compile bug (a broken `Modifier` chain calling `Box()` without content) that was fixed in a follow-up commit, but no one has confirmed a subsequent CI run went green. This session's changes are built on top of that fix without a confirmed-green baseline — **check the Actions tab before assuming either this or the prior fix compiles.**

## AI handover notes

If you're an AI picking this project back up: **read `CLAUDE.md` first** (stack rules, workflow rules — confirm-before-editing, one-file-at-a-time, no unsolicited tests), then this README for current state. Check the most recent Actions run (Build & Test, and Release) before assuming the project compiles — nothing has been verified on-device yet. When you ship a change, bump `versionCode`/`versionName` in `app/build.gradle.kts`, update the **Status** section above, and keep this file in sync with what's actually in the repo.
