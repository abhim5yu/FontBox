# FontBox

Android font manager — import TTF/OTF/WOFF/WOFF2 files, preview them live at any size, favorite, rename, delete and search your library. A native Kotlin/Compose port of a "Font Keeper" PWA.

## Stack

| Layer | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose (Material 3) |
| Architecture | MVVM |
| Navigation | Jetpack Navigation Compose |
| Async / state | Coroutines + StateFlow |
| Local data | Room (font metadata) + app-internal file storage (font binaries) |
| Background work | WorkManager (daily orphan-file cleanup) |
| DI | Hilt |
| Build | Gradle Kotlin DSL |
| Tests | JUnit4, MockK, Compose UI tests |

## Module layout

```
app/src/main/java/com/abhim5yu/fontbox/
  data/local/        Room entity + DAO + database
  data/repository/    FontRepository: SAF import, rename, favorite, delete
  di/                 Hilt modules
  worker/             FontMaintenanceWorker (WorkManager)
  ui/theme/           Material 3 color/type/shape tokens (flat Bento style)
  ui/components/      Shared BentoCard
  ui/navigation/      NavHost + routes
  ui/fontlist/        Main screen: hero stats, live preview, search/sort/filter, font grid
  ui/detail/          Full glyph-sheet preview for one font
```

Fonts are picked with `ACTION_OPEN_DOCUMENT` (no storage permission needed on API 26+), copied into app-private storage, and rendered with `androidx.compose.ui.text.font.Font(File)`.

## Build & test locally

```
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew connectedAndroidTest   # needs a device/emulator
```

(No Gradle wrapper jar is committed — CI provisions Gradle directly via `gradle/actions/setup-gradle`. If you don't have Gradle installed locally, run `gradle wrapper --gradle-version 8.9` once to generate one.)

## CI/CD

- **`.github/workflows/build.yml`** — runs on every push/PR to `main`: unit tests + debug APK, uploaded as a build artifact.
- **`.github/workflows/release.yml`** — runs on every push to `main`: builds a debug APK always, and a release APK (signed if `KEYSTORE_BASE64` / `KEYSTORE_PASSWORD` / `KEY_ALIAS` / `KEY_PASSWORD` repo secrets are set, unsigned otherwise), then publishes both as a new GitHub Release (tag `v1.0.<run number>`).

Grab the latest APK from the repo's **Releases** page, or from the **Actions** tab (build artifact) for a specific run.

## Status

v1.0.0 — initial scaffold: full import/preview/favorite/rename/delete/search/sort/filter flow, Room-backed persistence, Hilt DI, WorkManager cleanup job, Navigation Compose (list ↔ detail), unit tests for UI-state filtering/sorting and repository logic, one Compose UI smoke test, CI build workflow and release workflow. Not yet verified on a physical device — first CI run will be the first real compile check.

## AI handover notes

If you're an AI picking this project back up: read this README first, it's the source of truth for current state. Check the most recent Actions run (Build & Test, and Release) before assuming the project compiles — nothing has been verified on-device yet. When you ship a change, bump `versionCode`/`versionName` in `app/build.gradle.kts`, update the **Status** section above, and keep this file in sync with what's actually in the repo.
