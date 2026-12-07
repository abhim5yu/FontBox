# FontBox

Android font manager — import TTF/OTF/WOFF/WOFF2 files, preview them live at any size, favorite, rename, delete and search your library. A native Kotlin/Compose port of a "Font Keeper" PWA.

> **Read `CLAUDE.md` first** — it's the locked tech-stack/workflow contract for this repo. This README is the state-of-the-project handover doc.

## Stack

| Layer | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose (Material 3) |
| Architecture | MVVM |
| Navigation | Jetpack Navigation Compose — type-safe `@Serializable` routes |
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
  ui/navigation/      NavHost + type-safe routes (FontList, FontDetail)
  ui/fontlist/        Main screen: hero stats, live preview, search/sort/filter, font grid
  ui/detail/          Full glyph-sheet preview for one font
```

Fonts are picked with `ACTION_OPEN_DOCUMENT` (no storage permission needed on API 26+), copied into app-private storage, and rendered with `androidx.compose.ui.text.font.Font(File)`.

## Build & test locally

```
gradle assembleDebug
gradle testDebugUnitTest
gradle connectedAndroidTest   # needs a device/emulator
```

(No Gradle wrapper jar is committed — CI provisions Gradle directly via `gradle/actions/setup-gradle`. Run `gradle wrapper --gradle-version 8.9` once locally to generate `./gradlew` if you prefer it.)

## CI/CD

- **`.github/workflows/build.yml`** — runs on every push/PR to `main`: unit tests + debug APK, uploaded as a build artifact.
- **`.github/workflows/release.yml`** — runs on every push to `main`: builds a debug APK always, and a release APK (signed if `KEYSTORE_BASE64` / `KEYSTORE_PASSWORD` / `KEY_ALIAS` / `KEY_PASSWORD` repo secrets are set, unsigned otherwise), then publishes both as a new GitHub Release (tag `v1.0.<run number>`).

Grab the latest APK from the repo's **Releases** page, or from the **Actions** tab (build artifact) for a specific run.

## Status

v1.0.1 — type-safe Navigation Compose routes (`FontList` / `FontDetail` as `@Serializable` objects/data classes, replacing string paths), `CLAUDE.md` added as the locked workflow/stack contract. Core flow (import/preview/favorite/rename/delete/search/sort/filter), Room persistence, Hilt DI, WorkManager cleanup job, unit + one Compose UI test, CI build + release workflows all still in place from v1.0.0. **Not yet built**: Settings screen, Backup & Restore (SAF), in-app GitHub update checker (CLAUDE.md §6–7) — next task. Nothing verified on a physical device yet.

## AI handover notes

If you're an AI picking this project back up: **read `CLAUDE.md` first** (stack rules, workflow rules — confirm-before-editing, one-file-at-a-time, no unsolicited tests), then this README for current state. Check the most recent Actions run (Build & Test, and Release) before assuming the project compiles — nothing has been verified on-device yet. When you ship a change, bump `versionCode`/`versionName` in `app/build.gradle.kts`, update the **Status** section above, and keep this file in sync with what's actually in the repo.
